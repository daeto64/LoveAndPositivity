package com.example.loveandpositivity

import com.example.loveandpositivity.data.MessageLibrary
import com.example.loveandpositivity.data.MsgCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MessageLibraryTest {
    @Test fun library_hasAtLeast150Messages() {
        assertTrue(MessageLibrary.seed().size >= 150)
    }
    @Test fun library_coversTwelveRequiredCategories() {
        val required = MsgCategory.values().filter { it != MsgCategory.CUSTOM }
        assertEquals(15, required.size)
        required.forEach { assertTrue("catégorie vide : $it", (MessageLibrary.data[it]?.size ?: 0) >= 10) }
    }
    @Test fun messages_areNonBlankAndUnique() {
        val texts = MessageLibrary.seed().map { it.text }
        assertTrue(texts.all { it.isNotBlank() })
        assertEquals(texts.size, texts.toSet().size)
    }
}
