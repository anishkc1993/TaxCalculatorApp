package com.taxcalculator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.taxcalculator.data.RetirementFundDeduction
import com.taxcalculator.ui.components.*
import com.taxcalculator.ui.theme.*
import com.taxcalculator.viewmodel.TaxViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaxCalculatorScreen(
    viewModel: TaxViewModel = viewModel(),
    onNavigateToBreakdown: () -> Unit = {},
    onNavigateToComparison: () -> Unit = {},
    onNavigateToScenarios: () -> Unit = {}
) {
    val isLoading by viewModel.isLoading.collectAsState()
    val income by viewModel.income.collectAsState()
    val retirementFund by viewModel.retirementFund.collectAsState()
    val hasInsurance by viewModel.hasInsurance.collectAsState()
    val isMarried by viewModel.isMarried.collectAsState()
    val taxResult by viewModel.taxResult.collectAsState()
    val scrollState = rememberScrollState()

    var incomeText by remember(income) { mutableStateOf(income.toLong().toString()) }
    var retirementText by remember(retirementFund) { mutableStateOf(retirementFund.toLong().toString()) }

    GradientBackground {
        if (isLoading) {
            LoadingScreen()
        } else {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(scrollState)
                .padding(16.dp)
        ) {
            // Header
            HeaderSection()

            Spacer(modifier = Modifier.height(24.dp))

            // Marital Status Card
            MaritalStatusCard(
                isMarried = isMarried,
                onMaritalStatusChange = { viewModel.updateMaritalStatus(it) }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Income Input Card
            IncomeInputCard(
                incomeText = incomeText,
                income = income,
                onIncomeTextChange = { newText ->
                    incomeText = newText
                    newText.toDoubleOrNull()?.let { viewModel.updateIncome(it) }
                },
                onSliderChange = { newValue ->
                    viewModel.updateIncome(newValue.toDouble())
                    incomeText = newValue.toLong().toString()
                }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Deductions Card
            DeductionsCard(
                retirementText = retirementText,
                hasInsurance = hasInsurance,
                retirementFundLimit = viewModel.retirementFundLimit.collectAsState().value,
                onRetirementChange = { newText ->
                    retirementText = newText
                    newText.toDoubleOrNull()?.let { viewModel.updateRetirementFund(it) }
                },
                onInsuranceChange = { viewModel.updateInsurance(it) },
                onOptimizeClick = {
                    val optimum = viewModel.calculateOptimumRetirementFund()
                    retirementText = optimum.toLong().toString()
                    viewModel.updateRetirementFund(optimum)
                },
                retirementDeduction = taxResult.retirementDeduction,
                insuranceDeduction = taxResult.insuranceDeduction,
                totalDeductions = taxResult.totalDeductions
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Summary Cards
            SummaryCardsSection(
                totalTax = taxResult.totalTax,
                netIncome = taxResult.netIncome,
                effectiveRate = taxResult.effectiveRate,
                taxableIncome = taxResult.taxableIncome
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Navigation Buttons
            Button(
                onClick = onNavigateToBreakdown,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Purple80
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "📊", fontSize = 24.sp)
                    Text(
                        text = "View Detailed Tax Breakdown",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tax Comparison Button
            Button(
                onClick = onNavigateToComparison,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Pink80
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "⚖️", fontSize = 24.sp)
                    Text(
                        text = "Compare Single vs Married",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onNavigateToScenarios,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Purple40
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "📊", fontSize = 24.sp)
                    Text(
                        text = "Income Scenarios Analysis",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Footer
            Text(
                text = "Tax calculations are based on provided slab rates",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.4f),
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
        }
    }
}

@Composable
private fun LoadingScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Custom animated circular progress bar
            AnimatedCircularProgressBar(
                size = 120.dp,
                strokeWidth = 8.dp,
                animationDuration = 2000
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Animated text with dots
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Loading tax calculator",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.9f),
                    fontWeight = FontWeight.Medium
                )
                Spacer(modifier = Modifier.width(8.dp))
                AnimatedDotsProgressBar(
                    dotSize = 8.dp,
                    spacing = 4.dp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Linear progress bar
            AnimatedLinearProgressBar(
                height = 6.dp,
                animationDuration = 1500
            )
        }
    }
}

@Composable
private fun MaritalStatusCard(
    isMarried: Boolean,
    onMaritalStatusChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (isMarried) "💑" else "👤",
                    fontSize = 28.sp
                )
                Column {
                    Text(
                        text = "Filing Status",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                    Text(
                        text = if (isMarried) "Married (Joint Filing)" else "Single Individual",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            Switch(
                checked = isMarried,
                onCheckedChange = onMaritalStatusChange,
                colors = SwitchDefaults.colors(
                    checkedThumbColor = Color.White,
                    checkedTrackColor = Purple80,
                    uncheckedThumbColor = Color.White.copy(alpha = 0.6f),
                    uncheckedTrackColor = Color.White.copy(alpha = 0.2f)
                )
            )
        }
    }
}

@Composable
private fun HeaderSection() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Badge
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(Color.White.copy(alpha = 0.1f))
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "🧮", fontSize = 20.sp)
                Text(
                    text = "Tax Calculator",
                    color = Color.White.copy(alpha = 0.8f),
                    style = MaterialTheme.typography.labelMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Income Tax Calculator",
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White,
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Calculate your tax based on income slabs",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.6f)
        )
    }
}

@Composable
private fun IncomeInputCard(
    incomeText: String,
    income: Double,
    onIncomeTextChange: (String) -> Unit,
    onSliderChange: (Float) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Enter Your Annual Income",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = incomeText,
                onValueChange = { newValue ->
                    if (newValue.isEmpty() || newValue.all { it.isDigit() }) {
                        onIncomeTextChange(newValue)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                ),
                prefix = {
                    Text(
                        text = "NPR ",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Purple80,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                    cursorColor = Purple80
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Slider(
                value = income.toFloat().coerceIn(0f, 5000000f),
                onValueChange = onSliderChange,
                valueRange = 0f..5000000f,
                modifier = Modifier.fillMaxWidth(),
                colors = SliderDefaults.colors(
                    thumbColor = Purple80,
                    activeTrackColor = Purple80,
                    inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "₹0",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.4f)
                )
                Text(
                    text = "₹50,00,000",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.4f)
                )
            }
        }
    }
}

@Composable
private fun DeductionsCard(
    retirementText: String,
    hasInsurance: Boolean,
    retirementFundLimit: Double,
    onRetirementChange: (String) -> Unit,
    onInsuranceChange: (Boolean) -> Unit,
    onOptimizeClick: () -> Unit,
    retirementDeduction: com.taxcalculator.data.RetirementFundDeduction,
    insuranceDeduction: Double,
    totalDeductions: Double
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "💼", fontSize = 24.sp)
                Text(
                    text = "Deductions",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Retirement Fund Input with Optimize Button
                Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Retirement Fund",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.8f)
                )
                Button(
                    onClick = onOptimizeClick,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Purple80
                    ),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text("🎯 Optimize", fontSize = 12.sp)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = retirementText,
                onValueChange = { newValue ->
                    if (newValue.isEmpty() || newValue.all { it.isDigit() }) {
                        onRetirementChange(newValue)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                textStyle = TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                ),
                prefix = {
                    Text(
                        text = "NPR ",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Purple80,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                    cursorColor = Purple80
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Retirement Fund Details
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.05f))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📊 Retirement Fund Optimization Details",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White.copy(alpha = 0.9f),
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    DeductionDetailRow("Total Contribution", formatCurrency(retirementDeduction.total))
                    DeductionDetailRow("One-third of Income", formatCurrency(retirementDeduction.oneThirdTaxable))
                    DeductionDetailRow("Maximum Limit", formatCurrency(retirementFundLimit))

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Deductible Amount",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = formatCurrency(retirementDeduction.deductibleAmount),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF10B981)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            HorizontalDivider(color = Color.White.copy(alpha = 0.2f))

            Spacer(modifier = Modifier.height(16.dp))

            // Insurance Section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.05f))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = "🏥", fontSize = 24.sp)
                    Column {
                        Text(
                            text = "Insurance Available",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (hasInsurance) "Deduction: NPR 40,000" else "No deduction",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (hasInsurance) Color(0xFF10B981) else Color.White.copy(alpha = 0.5f)
                        )
                    }
                }
                Switch(
                    checked = hasInsurance,
                    onCheckedChange = onInsuranceChange,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Purple80,
                        uncheckedThumbColor = Color.White.copy(alpha = 0.6f),
                        uncheckedTrackColor = Color.White.copy(alpha = 0.2f)
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            HorizontalDivider(color = Color.White.copy(alpha = 0.2f))

            Spacer(modifier = Modifier.height(16.dp))

            // Deduction Calculation Summary
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Deduction Summary",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.8f),
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(4.dp))

                DeductionRow("Retirement Fund", formatCurrency(retirementDeduction.deductibleAmount))
                DeductionRow("Insurance", formatCurrency(insuranceDeduction))

                Spacer(modifier = Modifier.height(4.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total Deductions",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = formatCurrency(totalDeductions),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF10B981)
                    )
                }
            }
        }
    }
}

@Composable
private fun DeductionRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.6f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun DeductionDetailRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.7f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun SummaryCardsSection(
    totalTax: Double,
    netIncome: Double,
    effectiveRate: Double,
    taxableIncome: Double
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SummaryCard(
            title = "Taxable Income",
            value = formatCurrency(taxableIncome),
            icon = "📝",
            backgroundColor = Color(0xFF3B82F6).copy(alpha = 0.2f),
            borderColor = Color(0xFF3B82F6)
        )

        SummaryCard(
            title = "Total Tax",
            value = formatCurrency(totalTax),
            icon = "📊",
            backgroundColor = RedCard,
            borderColor = RedBorder
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SummaryCard(
                title = "Net Income",
                value = formatCurrency(netIncome),
                icon = "💰",
                backgroundColor = GreenCard,
                borderColor = GreenBorder,
                modifier = Modifier.weight(1f)
            )

            SummaryCard(
                title = "Effective Rate",
                value = String.format("%.2f%%", effectiveRate),
                icon = "📈",
                backgroundColor = PurpleCard,
                borderColor = PurpleBorder,
                modifier = Modifier.weight(1f)
            )
        }
    }
}



// ==================== PREVIEWS ====================

@Preview(showBackground = true, backgroundColor = 0xFF0F172A)
@Composable
private fun HeaderSectionPreview() {
    TaxCalculatorTheme {
        HeaderSection()
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F172A)
@Composable
private fun IncomeInputCardPreview() {
    TaxCalculatorTheme {
        IncomeInputCard(
            incomeText = "1000000",
            income = 1000000.0,
            onIncomeTextChange = {},
            onSliderChange = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F172A)
@Composable
private fun DeductionsCardPreview() {
    TaxCalculatorTheme {
        DeductionsCard(
            retirementText = "500000",
            hasInsurance = true,
            retirementFundLimit = 500000.0,
            onRetirementChange = {},
            onInsuranceChange = {},
            onOptimizeClick = {},
            retirementDeduction = RetirementFundDeduction(
                providentFund = 0.0,
                cit = 0.0,
                total = 500000.0,
                eligible = 500000.0,
                oneThirdTaxable = 333333.0,
                deductibleAmount = 333333.0
            ),
            insuranceDeduction = 40000.0,
            totalDeductions = 373333.0
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F172A)
@Composable
private fun SummaryCardsSectionPreview() {
    TaxCalculatorTheme {
        SummaryCardsSection(
            totalTax = 95000.0,
            netIncome = 905000.0,
            effectiveRate = 9.5,
            taxableIncome = 460000.0
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F172A, heightDp = 800)
@Composable
private fun TaxCalculatorScreenPreview() {
    TaxCalculatorTheme {
        TaxCalculatorScreen()
    }
}

