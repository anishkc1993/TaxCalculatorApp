package com.taxcalculator.data

import androidx.compose.ui.graphics.Color

data class TaxSlab(
    val limit: Double,
    val rate: Double,
    val label: String,
    val color: Color
)

data class TaxBreakdownItem(
    val slab: TaxSlab,
    val taxableAmount: Double,
    val taxAmount: Double
)

data class RetirementFundDeduction(
    val providentFund: Double,
    val cit: Double,
    val total: Double,
    val eligible: Double,
    val oneThirdTaxable: Double,
    val deductibleAmount: Double
)

data class TaxCalculationResult(
    val income: Double,
    val retirementDeduction: RetirementFundDeduction,
    val insuranceDeduction: Double,
    val totalDeductions: Double,
    val taxableIncome: Double,
    val breakdown: List<TaxBreakdownItem>,
    val totalTax: Double,
    val netIncome: Double,
    val effectiveRate: Double
)

object TaxSlabs {
    // Single Individual Tax Slabs
    val singleSlabs = listOf(
        TaxSlab(500000.0, 0.01, "Up to ₹5,00,000", Color(0xFF10B981)),
        TaxSlab(200000.0, 0.10, "₹5,00,001 - ₹7,00,000", Color(0xFF3B82F6)),
        TaxSlab(300000.0, 0.20, "₹7,00,001 - ₹10,00,000", Color(0xFFF59E0B)),
        TaxSlab(1000000.0, 0.30, "₹10,00,001 - ₹20,00,000", Color(0xFFEF4444)),
        TaxSlab(3000000.0, 0.36, "₹20,00,001 - ₹50,00,000", Color(0xFFE11D48)),
        TaxSlab(Double.MAX_VALUE, 0.39, "Above ₹50,00,000", Color(0xFF991B1B))
    )

    // Married Couple Tax Slabs (Joint Filing)
    val marriedSlabs = listOf(
        TaxSlab(600000.0, 0.01, "Up to ₹6,00,000", Color(0xFF10B981)),
        TaxSlab(200000.0, 0.10, "₹6,00,001 - ₹8,00,000", Color(0xFF3B82F6)),
        TaxSlab(300000.0, 0.20, "₹8,00,001 - ₹11,00,000", Color(0xFFF59E0B)),
        TaxSlab(900000.0, 0.30, "₹11,00,001 - ₹20,00,000", Color(0xFFEF4444)),
        TaxSlab(3000000.0, 0.36, "₹20,00,001 - ₹50,00,000", Color(0xFFE11D48)),
        TaxSlab(Double.MAX_VALUE, 0.39, "Above ₹50,00,000", Color(0xFF991B1B))
    )

    fun getSlabs(isMarried: Boolean): List<TaxSlab> {
        return if (isMarried) marriedSlabs else singleSlabs
    }
}
