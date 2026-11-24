package com.local.listentomusic.data

import org.junit.Assert.*
import org.junit.Test

class OwnedDocumentGrantsTest {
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
