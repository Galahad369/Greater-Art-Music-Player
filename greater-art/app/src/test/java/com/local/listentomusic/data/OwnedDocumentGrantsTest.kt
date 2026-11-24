package com.local.listentomusic.data

import org.junit.Assert.*
import org.junit.Test
import kotlinx.coroutines.runBlocking

class OwnedDocumentGrantsTest {
    @Test fun failedSaveRollsBackOnlyTheAcquiredGrantAndKeepsPriorSelection() = runBlocking {
        val held = mutableSetOf("original", "other")
        var journal = emptySet<String>()
        val failure = runCatching {
            replaceOwnedDocument("candidate", held::contains, { journal = journal + it }, {
                assertEquals(setOf(it), journal)
                held.add(it)
            }, {
                assertTrue("must still be readable before the save commits", "original" in held)
                throw java.io.IOException("synthetic interrupted write")
            }, {
                journal = remainingReadReleases(journal, setOf("original"), held::remove)
                journal.isEmpty()
            })
        }
        assertTrue(failure.exceptionOrNull() is java.io.IOException)
        assertEquals(setOf("original", "other"), held)
        assertTrue(journal.isEmpty())
    }

    @Test fun interruptedAcquisitionCanBeRecoveredFromJournalWithoutReleasingOtherGrants() = runBlocking {
        val held = mutableSetOf("original", "other")
        var journal = emptySet<String>()
        val stop = java.util.concurrent.CancellationException("simulated stop before commit")
        val result = runCatching { replaceOwnedDocument("candidate", held::contains, { journal = journal + it },
            held::add, { throw stop }, { error("interrupted path cannot depend on finally") }) }
        assertSame(stop, result.exceptionOrNull())
        assertEquals(setOf("candidate"), journal)
        assertTrue(remainingReadReleases(journal.toSet(), setOf("original"), held::remove).isEmpty())
        assertEquals(setOf("original", "other"), held)
    }

    @Test fun sameOrPreexistingGrantIsNotStagedAndFailedReleaseCanRetry() = runBlocking {
        val held = mutableSetOf("old", "already-held", "unrelated")
        var saved = "old"
        var journal = emptySet<String>()
        val result = replaceOwnedDocument("already-held", held::contains, { error("do not stage a preexisting grant") },
            { error("already held") }, { journal = journal + saved; saved = "already-held" }, {
                journal = remainingReadReleases(journal, setOf(saved)) { false }
                journal.isEmpty()
            })
        assertEquals(DocumentChange.SAVED_WITH_PENDING_RELEASE, result)
        assertEquals("already-held", saved)
        assertEquals(setOf("old"), journal)
        assertTrue(remainingReadReleases(journal, setOf(saved), held::remove).isEmpty())
        assertEquals(setOf("already-held", "unrelated"), held)
    }

    @Test fun deniedAcquisitionDoesNotReplaceThePreviousOwner() = runBlocking {
        var staged = false
        assertEquals(DocumentChange.NOT_SAVED, replaceOwnedDocument("denied", { false }, { staged = true },
            { false }, { error("must not save on denial") }, { assertTrue(staged); true }))
    }
    @Test fun failedRevokeKeepsOnlyItsSavedReferenceAndCanRetryAfterReopen() {
        val saved = mutableMapOf("tree" to "A", "image" to "B", "video" to "B")
        val held = mutableSetOf("A", "B", "unrelated")
        val calls = mutableListOf<String>()
        assertFalse(clearOwnedDocumentRefs(saved, saved.keys.toSet(), emptySet(), { uri ->
            calls.add(uri)
            uri != "A" && held.remove(uri)
        }, { saved.remove(it) }))
        assertEquals(mapOf("tree" to "A"), saved)
        assertEquals(setOf("A", "unrelated"), held)
        assertEquals(listOf("A", "B"), calls)
        val reopened = saved.toMutableMap()
        assertTrue(clearOwnedDocumentRefs(reopened, setOf("tree"), emptySet(), held::remove, { reopened.remove(it) }))
        assertTrue(reopened.isEmpty())
        assertEquals(setOf("unrelated"), held)
    }

    @Test fun removingTreeOrResetDoesNotRevokeAnotherOwnersCover() {
        val saved = mutableMapOf("tree" to "same", "image" to "same", "video" to "cover")
        val released = mutableListOf<String>()
        assertTrue(clearOwnedDocumentRefs(saved, setOf("tree"), emptySet(), released::add, { saved.remove(it) }))
        assertTrue(released.isEmpty())
        assertTrue(clearOwnedDocumentRefs(saved, saved.keys.toSet(), setOf("cover"), released::add, { saved.remove(it) }))
        assertEquals(listOf("same"), released)
        assertTrue(saved.isEmpty())
    }
}
