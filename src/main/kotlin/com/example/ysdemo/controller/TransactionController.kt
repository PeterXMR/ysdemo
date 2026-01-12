package com.example.ysdemo.controller

import com.example.ysdemo.entity.Transaction
import com.example.ysdemo.service.TransactionService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.parameters.RequestBody as OpenAPIRequestBody
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController

@RestController
@Tag(name = "Transactions", description = "API pro správu bankovních transakcí")
class TransactionController(private val transactionService: TransactionService) {

    @PostMapping("/transactions", consumes = ["text/csv"])
    @Operation(
        summary = "Upload CSV file with transactions",
        description = "Nahraje bankovní transakce z CSV souboru",
        requestBody = OpenAPIRequestBody(
            content = [Content(
                mediaType = "text/csv",
                schema = Schema(
                    type = "string",
                    format = "binary",
                    description = "CSV file to upload"
                )
            )],
            description = "CSV file with transactions"
        ),
        responses = [
            ApiResponse(
                responseCode = "200",
                description = "Transactions loaded successfully",
                content = [Content(mediaType = "application/json")]
            )
        ]
    )
    fun uploadTransactions(@RequestBody csvContent: String): Map<String, String> {
        transactionService.saveTransactions(csvContent)
        return mapOf("status" to "success", "message" to "Transactions was loaded successfully")
    }

    @GetMapping("/transactions")
    @Operation(
        summary = "Get all transactions",
        description = "Vrátí seznam všech nahranych transakcí seřazených od nejnovější po nejstarší",
        responses = [
            ApiResponse(
                responseCode = "200",
                description = "List of transactions",
                content = [Content(mediaType = "application/json")]
            )
        ]
    )
    fun getTransactions(): List<Transaction> {
        return transactionService.getAllTransactions()
    }
}

