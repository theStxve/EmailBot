package com.example.emailbot.data

import androidx.datastore.preferences.core.mutablePreferencesOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EmailTaskRepositoryTest {

    @Test fun readableListIsChangedWithoutACopy() {
        val prefs = mutablePreferencesOf()
        prefs.editTaskList { it + EmailTask(id = 1, subject = "A") }
        prefs.editTaskList { it + EmailTask(id = 2, subject = "B") }
        prefs.editTaskList { list ->
            assertEquals(listOf("A", "B"), list.map { it.subject })
            list
        }
        assertNull(prefs[UNREADABLE_TASKS_KEY])
    }

    @Test fun unreadableListIsKeptBeforeItIsOverwritten() {
        val broken = """[{"id":1,"subject":"A","status":"NEW_STATUS"}]"""
        val prefs = mutablePreferencesOf(TASKS_KEY to broken)
        prefs.editTaskList { it + EmailTask(id = 1, subject = "Neu") }
        assertEquals(broken, prefs[UNREADABLE_TASKS_KEY])
        // The next change works on the readable list again and leaves the copy alone.
        prefs.editTaskList { it + EmailTask(id = 2, subject = "Neu 2") }
        assertEquals(broken, prefs[UNREADABLE_TASKS_KEY])
        assertTrue("Neu 2" in prefs[TASKS_KEY]!!)
    }
}
