package com.taxcalculator.api

import com.taxcalculator.data.InitialDataResponse
import kotlinx.coroutines.delay

class TaxApiService {

    /**
     * Simulates fetching initial data from a remote API
     * In production, this would be replaced with actual network calls
     */
    suspend fun fetchInitialData(): Result<InitialDataResponse> {
        return try {
            // Simulate network delay
            delay(2000) // 2 seconds

            // Simulate API response
            val response = InitialDataResponse(
                defaultIncome = 1000000.0,
                retirementFundLimit = 500000.0,
                insuranceDeductionAmount = 40000.0,
                taxYear = 2025
            )

            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        @Volatile
        private var instance: TaxApiService? = null

        fun getInstance(): TaxApiService {
            return instance ?: synchronized(this) {
                instance ?: TaxApiService().also { instance = it }
            }
        }
    }
}
