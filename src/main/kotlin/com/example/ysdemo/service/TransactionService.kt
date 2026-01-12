package com.example.ysdemo.service

import com.example.ysdemo.entity.Transaction
import com.example.ysdemo.repository.TransactionRepository
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.Instant

@Service
class TransactionService(private val repository: TransactionRepository) {

    fun saveTransactions(csvContent: String) {
        val lines = csvContent.trim().split("\n")
        if (lines.size <= 1) return

        val transactions = lines.drop(1).map { line ->
            val parts = line.split(",")
            Transaction(
                reference = parts.getOrNull(0)?.trim() ?: "",
                timestamp = Instant.parse(parts.getOrNull(1)?.trim() ?: ""),
                amount = BigDecimal(parts.getOrNull(2)?.trim() ?: "0"),
                currency = parts.getOrNull(3)?.trim() ?: "CZK",
                description = parts.getOrNull(4)?.trim() ?: ""
            )
        }
        repository.saveAll(transactions)
    }

    fun getAllTransactions(): List<Transaction> {
        return repository.findAll().sortedByDescending { it.timestamp }
    }

    fun getMaxIncome(): BigDecimal? {
        return getAllTransactions()
            .filter { it.amount > BigDecimal.ZERO }
            .maxByOrNull { it.amount }?.amount
    }
}

