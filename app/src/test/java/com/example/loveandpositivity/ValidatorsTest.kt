package com.example.loveandpositivity

import com.example.loveandpositivity.data.Validators
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidatorsTest {
    @Test fun normalizePhone_keepsLeadingPlusAndDigits() {
        assertEquals("+237699123456", Validators.normalizePhone("+237 6 99-12 34 56"))
        assertEquals("0612345678", Validators.normalizePhone("06 12 34 56 78"))
    }
    @Test fun validPhone_acceptsReasonableLengths() {
        assertTrue(Validators.isValidPhone("+237699123456"))
        assertTrue(Validators.isValidPhone("699123456"))
    }
    @Test fun invalidPhone_rejectsEmptyOrTooShortOrTooLong() {
        assertFalse(Validators.isValidPhone(""))
        assertFalse(Validators.isValidPhone("123"))
        assertFalse(Validators.isValidPhone("+1234567890123456"))
        assertFalse(Validators.isValidPhone("abc"))
    }
    @Test fun whatsappDigits_removesPlus() {
        assertEquals("237699123456", Validators.whatsappDigits("+237 699 12 34 56"))
        assertTrue(Validators.hasInternationalPrefix("+237699123456"))
        assertFalse(Validators.hasInternationalPrefix("699123456"))
    }
    @Test fun message_validation() {
        assertTrue(Validators.isValidMessage("Bonjour ❤️"))
        assertFalse(Validators.isValidMessage("   "))
        assertFalse(Validators.isValidMessage("a".repeat(Validators.MAX_MESSAGE_LENGTH + 1)))
    }
    @Test fun dates_futureRule() {
        val now = 1_000_000L
        assertTrue(Validators.isFuture(now + 60_000, now))
        assertFalse(Validators.isFuture(now + 10_000, now))
        assertFalse(Validators.isFuture(now - 1, now))
    }
    @Test fun defaultTrigger_isInTheFutureOnTheHour() {
        val now = System.currentTimeMillis()
        val t = Validators.defaultTrigger(now)
        assertTrue(t > now)
        assertEquals(0L, t % 60_000L)
    }
}
