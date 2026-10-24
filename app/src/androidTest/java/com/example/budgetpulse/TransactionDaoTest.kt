package com.example.budgetpulse

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.budgetpulse.data.local.db.BudgetPulseDatabase
import com.example.budgetpulse.data.local.db.TransactionDao
import com.example.budgetpulse.data.local.db.TransactionEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Checks that the database can add, read, edit and delete transactions. */
@RunWith(AndroidJUnit4::class)
class TransactionDaoTest {

    private lateinit var db: BudgetPulseDatabase
    private lateinit var dao: TransactionDao

    @Before
    fun setUp() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        // In-memory = a temporary database. It disappears after each test.
        db = Room.inMemoryDatabaseBuilder(context, BudgetPulseDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.transactionDao()
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun sample(
        title: String = "Lunch",
        amount: Double = 12.5,
        type: String = "EXPENSE",
        date: Long = 1_000L
    ) = TransactionEntity(
        title = title, amount = amount, type = type,
        category = "Food", date = date
    )

    @Test
    fun insert_thenReadBack() = runTest {
        val id = dao.insert(sample())

        val saved = dao.getById(id)

        assertEquals("Lunch", saved?.title)
        assertEquals(12.5, saved?.amount ?: 0.0, 0.001)
    }

    @Test
    fun update_changesTheSavedRow() = runTest {
        val id = dao.insert(sample())

        dao.update(sample(title = "Dinner", amount = 30.0).copy(id = id))

        val saved = dao.getById(id)
        assertEquals("Dinner", saved?.title)
        assertEquals(30.0, saved?.amount ?: 0.0, 0.001)
    }

    @Test
    fun delete_removesTheRow() = runTest {
        val id = dao.insert(sample())

        dao.deleteById(id)

        assertNull(dao.getById(id))
        assertEquals(0, dao.observeAll().first().size)
    }

    @Test
    fun observeBetween_onlyReturnsDatesInsideTheRange() = runTest {
        dao.insert(sample(title = "Old", date = 100L))
        dao.insert(sample(title = "Inside", date = 500L))
        dao.insert(sample(title = "Future", date = 900L))

        val result = dao.observeBetween(start = 300L, end = 700L).first()

        assertEquals(listOf("Inside"), result.map { it.title })
    }

    @Test
    fun observeAll_newestFirst() = runTest {
        dao.insert(sample(title = "First", date = 100L))
        dao.insert(sample(title = "Second", date = 200L))

        val result = dao.observeAll().first()

        assertEquals(listOf("Second", "First"), result.map { it.title })
    }
}
