package com.example.budgetpulse.data.repository

import android.util.Log
import com.example.budgetpulse.data.local.db.TransactionDao
import com.example.budgetpulse.data.local.db.toEntity
import com.example.budgetpulse.data.local.db.toModel
import com.example.budgetpulse.domain.model.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * The screens talk to this, not to the database directly.
 * If we change where data comes from later, the screens stay the same.
 */
interface TransactionRepository {
    fun observeAll(): Flow<List<Transaction>>
    fun observeBetween(start: Long, end: Long): Flow<List<Transaction>>
    suspend fun getById(id: Long): Transaction?
    suspend fun add(transaction: Transaction): Long
    suspend fun update(transaction: Transaction)
    suspend fun delete(id: Long)
}

class OfflineTransactionRepository(
    private val dao: TransactionDao
) : TransactionRepository {

    override fun observeAll(): Flow<List<Transaction>> =
        dao.observeAll().map { rows -> rows.map { it.toModel() } }

    override fun observeBetween(start: Long, end: Long): Flow<List<Transaction>> =
        dao.observeBetween(start, end).map { rows -> rows.map { it.toModel() } }

    override suspend fun getById(id: Long): Transaction? =
        dao.getById(id)?.toModel()

    override suspend fun add(transaction: Transaction): Long {
        val id = dao.insert(transaction.toEntity())
        Log.d(TAG, "Added transaction id=$id, ${transaction.type} ${transaction.amount}")
        return id
    }

    override suspend fun update(transaction: Transaction) {
        dao.update(transaction.toEntity())
        Log.d(TAG, "Updated transaction id=${transaction.id}")
    }

    override suspend fun delete(id: Long) {
        dao.deleteById(id)
        Log.d(TAG, "Deleted transaction id=$id")
    }

    private companion object {
        const val TAG = "TransactionRepo"
    }
}
