package com.smarttrainer.app

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.smarttrainer.app.data.db.AppDatabase
import com.smarttrainer.app.data.db.SessionEntity
import com.smarttrainer.app.data.db.SetLogEntity
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseTest {
    private lateinit var db: AppDatabase

    @Before fun setUp() {
        db = Room.inMemoryDatabaseBuilder(ApplicationProvider.getApplicationContext(), AppDatabase::class.java).build()
    }

    @After fun tearDown() = db.close()

    @Test fun recentSetsOnlyFromCompletedSessions() = runBlocking {
        val dao = db.dao()
        val done = dao.insertSession(SessionEntity(dayIndex = 0, dayName = "FULL_A", startedAt = 1, status = "DONE"))
        val active = dao.insertSession(SessionEntity(dayIndex = 1, dayName = "FULL_B", startedAt = 2))
        dao.insertSet(SetLogEntity(sessionId = done, exerciseId = "leg_press", setIndex = 1, reps = 10, weightKg = 100.0, rir = 2, completedAt = 10))
        dao.insertSet(SetLogEntity(sessionId = active, exerciseId = "leg_press", setIndex = 1, reps = 8, weightKg = 110.0, rir = 1, completedAt = 20))
        val recent = dao.recentSetsForExercise("leg_press")
        assertEquals(1, recent.size)
        assertEquals(100.0, recent.first().weightKg, 0.0)
        assertEquals(active, dao.activeSession()?.id)
    }
}
