package com.taxcalculator.data

data class InitialDataResponse(
    val defaultIncome: Double,
    val retirementFundLimit: Double,
    val insuranceDeductionAmount: Double,
    val taxYear: Int
)
