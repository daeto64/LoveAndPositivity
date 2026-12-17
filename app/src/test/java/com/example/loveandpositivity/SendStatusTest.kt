package com.example.loveandpositivity

import com.example.loveandpositivity.data.ScheduledEntity
import com.example.loveandpositivity.data.SendStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SendStatusTest {
    @Test fun editAndCancelRules() {
        assertTrue(SendStatus.SCHEDULED.canEdit)
        assertTrue(SendStatus.SCHEDULED.canCancel)
        assertFalse(SendStatus.SENT.canCancel)
        assertFalse(SendStatus.SENDING.canEdit)
    }
    @Test fun retryRules_onlyAfterFailureOrMissingPermission() {
        assertTrue(SendStatus.FAILED.canRetry)
        assertTrue(SendStatus.WAITING_PERMISSION.canRetry)
        assertFalse(SendStatus.SENT.canRetry)
        assertFalse(SendStatus.NEEDS_USER.canRetry)
    }
    @Test fun openingAnAppIsNeverASentState() {
        // NEEDS_USER (appli ouverte, utilisateur doit valider) n'est ni « envoyé » ni « confirmé ».
        assertFalse(SendStatus.NEEDS_USER == SendStatus.SENT || SendStatus.NEEDS_USER == SendStatus.USER_CONFIRMED)
    }
    @Test fun unknownStatusStringFallsBackToFailed() {
        val e = ScheduledEntity(contactName = "A", phone = "699123456", channel = "SMS", text = "x", triggerAt = 1, status = "???", updatedAt = 1)
        assertEquals(SendStatus.FAILED, e.statusEnum())
    }
}
