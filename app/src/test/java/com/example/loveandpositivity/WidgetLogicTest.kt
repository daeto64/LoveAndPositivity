package com.example.loveandpositivity

import com.example.loveandpositivity.data.MessageEntity
import com.example.loveandpositivity.data.WidgetLogic
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WidgetLogicTest {
    private fun m(id: Long, cat: String, widget: Boolean = true) = MessageEntity(id = id, text = "m$id", category = cat, inWidget = widget)
    private val all = listOf(m(1, "LOVE"), m(2, "MOTIVATION"), m(3, "LOVE", widget = false), m(4, "GOOD_DAY"))

    @Test fun eligible_excludesCategoriesAndDisabledMessages() {
        val e = WidgetLogic.eligible(all, setOf("MOTIVATION"))
        assertEquals(listOf(1L, 4L), e.map { it.id })
    }
    @Test fun pick_wrapsAround_andHandlesNegativeIndex() {
        val e = WidgetLogic.eligible(all, emptySet())
        assertEquals(1L, WidgetLogic.pick(e, 0)?.id)
        assertEquals(1L, WidgetLogic.pick(e, e.size)?.id)
        assertEquals(4L, WidgetLogic.pick(e, -1)?.id)
    }
    @Test fun pick_onEmptyList_returnsNull() {
        assertNull(WidgetLogic.pick(emptyList(), 3))
        assertNull(WidgetLogic.daily(emptyList(), 100))
    }
    @Test fun next_advancesKeepsAndWraps() {
        val e = WidgetLogic.eligible(all, emptySet())
        assertEquals(2L, WidgetLogic.next(e, 1, advance = true)?.id)
        assertEquals(2L, WidgetLogic.next(e, 2, advance = false)?.id)
        assertEquals(1L, WidgetLogic.next(e, 4, advance = true)?.id)
        assertEquals(4L, WidgetLogic.next(e, 3, advance = false)?.id)
        assertNull(WidgetLogic.next(emptyList(), 1, advance = true))
    }
    @Test fun daily_isStableForAGivenDay() {
        assertEquals(WidgetLogic.daily(all, 20000)?.id, WidgetLogic.daily(all, 20000)?.id)
    }
}
