package com.taxcalculator.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taxcalculator.data.TaxBreakdownItem
import com.taxcalculator.data.TaxSlab
import com.taxcalculator.ui.components.*
import com.taxcalculator.ui.theme.*
import com.taxcalculator.viewmodel.TaxViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaxBreakdownDetailScreen(
    viewModel: TaxViewModel,
    onNavigateBack: () -> Unit
) {
    val taxResult by viewModel.taxResult.collectAsState()
    val income by viewModel.income.collectAsState()
    val isMarried by viewModel.isMarried.collectAsState()
    val scrollState = rememberScrollState()

    GradientBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(scrollState)
        ) {
            // Top App Bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White.copy(alpha = 0.1f))
                    .padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(
                        onClick = onNavigateBack,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.2f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = Color.White
                        )
                    }
                    Column {
                        Text(
                            text = "Tax Breakdown",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Detailed analysis",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Spacer(modifier = Modifier.height(16.dp))

                // Deductions Summary Card
                DeductionsSummaryCard(
                    retirementDeduction = taxResult.retirementDeduction.deductibleAmount,
                    insuranceDeduction = taxResult.insuranceDeduction,
                    totalDeductions = taxResult.totalDeductions
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Tax Breakdown Section
                TaxBreakdownCard(
                    breakdown = taxResult.breakdown,
                    totalIncome = income,
                    totalTax = taxResult.totalTax,
                    taxableIncome = taxResult.taxableIncome
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Tax Slab Reference
                TaxSlabReferenceCard(isMarried = isMarried)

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
private fun DeductionsSummaryCard(
    retirementDeduction: Double,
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
                    text = "Total Deductions",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Retirement Fund",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.6f)
                )
                Text(
                    text = formatCurrency(retirementDeduction),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Insurance",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.6f)
                )
                Text(
                    text = formatCurrency(insuranceDeduction),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            HorizontalDivider(color = Color.White.copy(alpha = 0.2f))

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total",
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

@Composable
private fun TaxBreakdownCard(
    breakdown: List<com.taxcalculator.data.TaxBreakdownItem>,
    totalIncome: Double,
    totalTax: Double,
    taxableIncome: Double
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
                Text(text = "📋", fontSize = 24.sp)
                Text(
                    text = "Tax Slab Breakdown",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                breakdown.forEach { item ->
                    TaxSlabCard(
                        item = item,
                        totalIncome = totalIncome
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            HorizontalDivider(color = Color.White.copy(alpha = 0.2f))

            Spacer(modifier = Modifier.height(16.dp))

            // Total Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                brush = Brush.linearGradient(
                                    colors = listOf(Purple80, Pink80)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "💵", fontSize = 24.sp)
                    }
                    Column {
                        Text(
                            text = "Total Tax Payable",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "On taxable income of ${formatCurrency(taxableIncome)}",
                            style = MaterialTheme.typography.bodySmall,
                            fontSize = 10.sp,
                            color = Color.White.copy(alpha = 0.5f)
                        )
                    }
                }

                Text(
                    text = formatCurrency(totalTax),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Purple80
                )
            }
        }
    }
}

@Composable
private fun TaxSlabReferenceCard(isMarried: Boolean) {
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
                Text(text = "📊", fontSize = 24.sp)
                Column {
                    Text(
                        text = "Tax Slab Reference",
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isMarried) "Married (Joint Filing)" else "Single Individual",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (isMarried) {
                    // Married tax slabs
                    TaxReferenceItem(
                        range = "Up to ₹6,00,000",
                        rate = "1%",
                        color = Color(0xFF10B981)
                    )
                    TaxReferenceItem(
                        range = "₹6,00,001 - ₹8,00,000",
                        rate = "10%",
                        color = Color(0xFF3B82F6)
                    )
                    TaxReferenceItem(
                        range = "₹8,00,001 - ₹11,00,000",
                        rate = "20%",
                        color = Color(0xFFF59E0B)
                    )
                    TaxReferenceItem(
                        range = "₹11,00,001 - ₹20,00,000",
                        rate = "30%",
                        color = Color(0xFFEF4444)
                    )
                    TaxReferenceItem(
                        range = "₹20,00,001 - ₹50,00,000",
                        rate = "36%",
                        color = Color(0xFFE11D48)
                    )
                    TaxReferenceItem(
                        range = "Above ₹50,00,000",
                        rate = "39%",
                        color = Color(0xFF991B1B)
                    )
                } else {
                    // Single tax slabs
                    TaxReferenceItem(
                        range = "Up to ₹5,00,000",
                        rate = "1%",
                        color = Color(0xFF10B981)
                    )
                    TaxReferenceItem(
                        range = "₹5,00,001 - ₹7,00,000",
                        rate = "10%",
                        color = Color(0xFF3B82F6)
                    )
                    TaxReferenceItem(
                        range = "₹7,00,001 - ₹10,00,000",
                        rate = "20%",
                        color = Color(0xFFF59E0B)
                    )
                    TaxReferenceItem(
                        range = "₹10,00,001 - ₹20,00,000",
                        rate = "30%",
                        color = Color(0xFFEF4444)
                    )
                    TaxReferenceItem(
                        range = "₹20,00,001 - ₹50,00,000",
                        rate = "36%",
                        color = Color(0xFFE11D48)
                    )
                    TaxReferenceItem(
                        range = "Above ₹50,00,000",
                        rate = "39%",
                        color = Color(0xFF991B1B)
                    )
                }
            }
        }
    }
}

@Composable
private fun TaxReferenceItem(
    range: String,
    rate: String,
    color: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(color)
            )
            Text(
                text = range,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White
            )
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(color.copy(alpha = 0.2f))
                .padding(horizontal = 12.dp, vertical = 4.dp)
        ) {
            Text(
                text = rate,
                style = MaterialTheme.typography.bodyMedium,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}


// ==================== PREVIEWS ====================

@Preview(showBackground = true, backgroundColor = 0xFF0F172A)
@Composable
private fun DeductionsSummaryCardPreview() {
    TaxCalculatorTheme {
        DeductionsSummaryCard(
            retirementDeduction = 500000.0,
            insuranceDeduction = 40000.0,
            totalDeductions = 540000.0
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F172A)
@Composable
private fun TaxBreakdownCardPreview() {
    TaxCalculatorTheme {
        val sampleBreakdown = listOf(
            TaxBreakdownItem(
                slab = TaxSlab(500000.0, 0.01, "First ₹5,00,000", Color(0xFF10B981)),
                taxableAmount = 460000.0,
                taxAmount = 4600.0
            ),
            TaxBreakdownItem(
                slab = TaxSlab(200000.0, 0.10, "Next ₹2,00,000", Color(0xFF3B82F6)),
                taxableAmount = 0.0,
                taxAmount = 0.0
            )
        )
        TaxBreakdownCard(
            breakdown = sampleBreakdown,
            totalIncome = 1000000.0,
            totalTax = 4600.0,
            taxableIncome = 460000.0
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0F172A)
@Composable
private fun TaxSlabReferenceCardPreview() {
    TaxCalculatorTheme {
        TaxSlabReferenceCard(isMarried = false)
    }
}

