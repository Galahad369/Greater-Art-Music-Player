package com.local.listentomusic.ui

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import com.local.listentomusic.data.AppLanguage
import org.junit.Rule
import org.junit.Test

class LibraryFamilyTabsTest {
    @get:Rule val compose = createComposeRule()

    @Test fun halfSwipeKeepsOneSelectedTabAndAllDestinationsStayClickable() {
        val page = mutableIntStateOf(1)
        compose.setContent {
            LibraryFamilyNavigationBar(page.intValue, .5f, AppLanguage.ENGLISH) { page.intValue = it }
        }
        val stack = compose.onNodeWithContentDescription("Stack")
        val songs = compose.onNodeWithContentDescription("All songs")
        val nodes = compose.onNodeWithContentDescription("Nodes")
        songs.assertIsSelected()
        stack.assertIsNotSelected()
        nodes.assertIsNotSelected().performClick().assertIsSelected()
        stack.performClick().assertIsSelected()
        songs.performClick().assertIsSelected()
        nodes.assertIsNotSelected()
    }
}
