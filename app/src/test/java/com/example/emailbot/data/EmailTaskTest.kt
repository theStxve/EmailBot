package com.example.emailbot.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class EmailTaskTest {

    @Test fun pendingEnabledTask_isActive() {
        assertTrue(EmailTask(status = EmailStatus.PENDING).isActive)
    }

    @Test fun disabledTask_isNotActive() {
        assertFalse(EmailTask(isEnabled = false).isActive)
    }

    @Test fun sentOneTimeTask_isNotActive() {
        assertFalse(EmailTask(scheduleType = ScheduleType.ONCE, status = EmailStatus.SENT).isActive)
    }

    @Test fun failedOneTimeTask_isNotActive_soItIsNotResentOnReboot() {
        assertFalse(EmailTask(scheduleType = ScheduleType.ONCE, status = EmailStatus.FAILED).isActive)
    }

    @Test fun failedRecurringTask_staysActive() {
        assertTrue(EmailTask(scheduleType = ScheduleType.PERIODIC, status = EmailStatus.FAILED).isActive)
        assertTrue(EmailTask(scheduleType = ScheduleType.CRON, status = EmailStatus.FAILED).isActive)
    }

    @Test fun sameMail_ignoresStateLabelAndAccount() {
        val task = EmailTask(id = 1, recipientTo = "a@example.org", subject = "S", scheduledTimeMs = 5L)
        val sent = task.copy(id = 7, label = "Neu", status = EmailStatus.SENT, isEnabled = false, lastSentTimeMs = 9L, smtpAccountId = 3)
        assertTrue(task.isSameMailAs(sent))
        assertFalse(task.isSameMailAs(task.copy(body = "anders")))
        assertFalse(task.isSameMailAs(task.copy(scheduledTimeMs = 6L)))
        assertFalse(task.isSameMailAs(task.copy(scheduleType = ScheduleType.CRON)))
    }

    @Test fun sameSchedule_comparesOnlyTheFieldsOfItsType() {
        val weekly = EmailTask(scheduleType = ScheduleType.CRON, cronDayOfWeek = 0, scheduledTimeMs = 1L)
        assertTrue(weekly.hasSameScheduleAs(weekly.copy(scheduledTimeMs = 2L)))
        assertFalse(weekly.hasSameScheduleAs(weekly.copy(cronMinute = 30)))
    }

    @Test fun displayTitle_prefersLabel_thenSubject() {
        assertEquals("Label", EmailTask(label = "Label", subject = "Betreff").displayTitle)
        assertEquals("Betreff", EmailTask(subject = "Betreff").displayTitle)
        assertEquals("(kein Betreff)", EmailTask().displayTitle)
    }
}
