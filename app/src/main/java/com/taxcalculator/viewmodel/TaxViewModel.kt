package com.taxcalculator.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.taxcalculator.api.TaxApiService
import com.taxcalculator.data.RetirementFundDeduction
import com.taxcalculator.data.TaxBreakdownItem
import com.taxcalculator.data.TaxCalculationResult
import com.taxcalculator.data.TaxSlabs
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.min

class TaxViewModel : ViewModel() {

    private val apiService = TaxApiService.getInstance()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Initialize limit values first (needed by calculateTax)
    private val _retirementFundLimit = MutableStateFlow(500000.0)
    val retirementFundLimit: StateFlow<Double> = _retirementFundLimit.asStateFlow()

    private val _insuranceDeductionAmount = MutableStateFlow(40000.0)
    val insuranceDeductionAmount: StateFlow<Double> = _insuranceDeductionAmount.asStateFlow()

    private val _income = MutableStateFlow(0.0)
    val income: StateFlow<Double> = _income.asStateFlow()

    private val _retirementFund = MutableStateFlow(0.0)
    val retirementFund: StateFlow<Double> = _retirementFund.asStateFlow()

    private val _hasInsurance = MutableStateFlow(false)
    val hasInsurance: StateFlow<Boolean> = _hasInsurance.asStateFlow()

    private val _isMarried = MutableStateFlow(false)
    val isMarried: StateFlow<Boolean> = _isMarried.asStateFlow()

    private val _taxResult = MutableStateFlow(calculateTax(0.0, 0.0, false, false))
    val taxResult: StateFlow<TaxCalculationResult> = _taxResult.asStateFlow()

    init {
        loadInitialData()
    }

    private fun loadInitialData() {
        viewModelScope.launch {
            _isLoading.value = true

            apiService.fetchInitialData()
                .onSuccess { data ->
                    _income.value = data.defaultIncome
                    _retirementFundLimit.value = data.retirementFundLimit
                    _insuranceDeductionAmount.value = data.insuranceDeductionAmount
                    recalculateTax()
                    _isLoading.value = false
                }
                .onFailure {
                    // Handle error - use default values
                    _income.value = 1000000.0
                    _retirementFundLimit.value = 500000.0
                    _insuranceDeductionAmount.value = 40000.0
                    recalculateTax()
                    _isLoading.value = false
                }
        }
    }

    fun updateIncome(newIncome: Double) {
        _income.value = newIncome.coerceAtLeast(0.0)
        recalculateTax()
    }

    fun updateRetirementFund(amount: Double) {
        _retirementFund.value = amount.coerceAtLeast(0.0)
        recalculateTax()
    }

    fun updateInsurance(hasInsurance: Boolean) {
        _hasInsurance.value = hasInsurance
        recalculateTax()
    }

    fun updateMaritalStatus(isMarried: Boolean) {
        _isMarried.value = isMarried
        recalculateTax()
    }

    fun calculateOptimumRetirementFund(): Double {
        val income = _income.value
        val oneThirdTaxable = income / 3.0
        val maxLimit = _retirementFundLimit.value

        // Calculate optimum retirement fund to maximize deduction
        val optimum = min(maxLimit, oneThirdTaxable).coerceAtLeast(0.0)
        return optimum
    }

    private fun recalculateTax() {
        _taxResult.value = calculateTax(_income.value, _retirementFund.value, _hasInsurance.value, _isMarried.value)
    }

    private fun calculateTax(income: Double, retirementFund: Double, hasInsurance: Boolean, isMarried: Boolean): TaxCalculationResult {
        // Calculate retirement fund deduction
        val oneThirdTaxable = income / 3.0
        val maxLimit = _retirementFundLimit.value

        val eligibleAmount = retirementFund.coerceAtMost(maxLimit)
        val deductibleAmount = min(eligibleAmount, min(retirementFund, oneThirdTaxable))

        val retirementDeduction = RetirementFundDeduction(
            providentFund = 0.0,
            cit = 0.0,
            total = retirementFund,
            eligible = eligibleAmount,
            oneThirdTaxable = oneThirdTaxable,
            deductibleAmount = deductibleAmount
        )

        // Calculate insurance deduction
        val insuranceDeduction = if (hasInsurance) _insuranceDeductionAmount.value else 0.0

        // Calculate total deductions and taxable income
        val totalDeductions = deductibleAmount + insuranceDeduction
        val taxableIncome = (income - totalDeductions).coerceAtLeast(0.0)
        var remainingIncome = taxableIncome
        val breakdown = mutableListOf<TaxBreakdownItem>()

        // Get appropriate tax slabs based on marital status
        val applicableSlabs = TaxSlabs.getSlabs(isMarried)

        for (slab in applicableSlabs) {
            if (remainingIncome <= 0) break

            val taxableInSlab = min(remainingIncome, slab.limit)
            val tax = taxableInSlab * slab.rate

            if (taxableInSlab > 0) {
                breakdown.add(
                    TaxBreakdownItem(
                        slab = slab,
                        taxableAmount = taxableInSlab,
                        taxAmount = tax
                    )
                )
            }

            remainingIncome -= taxableInSlab
        }

        val totalTax = breakdown.sumOf { it.taxAmount }
        val effectiveRate = if (income > 0) (totalTax / income) * 100 else 0.0

        return TaxCalculationResult(
            income = income,
            retirementDeduction = retirementDeduction,
            insuranceDeduction = insuranceDeduction,
            totalDeductions = totalDeductions,
            taxableIncome = taxableIncome,
            breakdown = breakdown,
            totalTax = totalTax,
            netIncome = income - totalTax,
            effectiveRate = effectiveRate
        )
    }
}
