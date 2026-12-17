package com.example.loveandpositivity

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.loveandpositivity.data.AppDb
import com.example.loveandpositivity.data.MessageEntity
import com.example.loveandpositivity.data.ScheduledEntity
import com.example.loveandpositivity.data.SendStatus
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseTest {
    private lateinit var db: AppDb

    @Before fun setUp() {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(ctx, AppDb::class.java).build()
    }
    @After fun tearDown() = db.close()

    @Test fun messages_persistAndUpdate() = runBlocking {
        val id = db.messages().insert(MessageEntity(text = "Bonjour", category = "GOOD_DAY", custom = true))
        db.messages().update(db.messages().all().first { it.id == id }.copy(favorite = true))
        assertEquals(true, db.messages().all().first().favorite)
    }

    @Test fun scheduled_persist_cancel_andListActive() = runBlocking {
        val dao = db.scheduled()
        val id = dao.upsert(ScheduledEntity(contactName = "Marie", phone = "+237699123456", channel = "SMS", text = "Salut", triggerAt = 10, status = SendStatus.SCHEDULED.name, updatedAt = 1))
        assertEquals(1, dao.active().size)
        dao.upsert(dao.get(id)!!.copy(status = SendStatus.CANCELLED.name))
        assertEquals(0, dao.active().size)
        dao.delete(dao.get(id)!!)
        assertNull(dao.get(id))
    }
}
