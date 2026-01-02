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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taxcalculator.ui.components.*
import com.taxcalculator.ui.theme.*
import com.taxcalculator.viewmodel.TaxViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaxComparisonScreen(
    viewModel: TaxViewModel,
    onNavigateBack: () -> Unit
) {
    val income by viewModel.income.collectAsState()
    val retirementFund by viewModel.retirementFund.collectAsState()
    val hasInsurance by viewModel.hasInsurance.collectAsState()
    val currentMaritalStatus by viewModel.isMarried.collectAsState()
    val scrollState = rememberScrollState()

    // Calculate both scenarios
    val singleResult = remember(income, retirementFund, hasInsurance) {
        calculateTaxForComparison(viewModel, income, retirementFund, hasInsurance, false)
    }

    val marriedResult = remember(income, retirementFund, hasInsurance) {
        calculateTaxForComparison(viewModel, income, retirementFund, hasInsurance, true)
    }

    val savings = marriedResult.totalTax - singleResult.totalTax
    val savingsPercentage = if (singleResult.totalTax > 0) {
        (savings / singleResult.totalTax) * 100
    } else 0.0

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
                            text = "Tax Comparison",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Single vs Married Filing",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(16.dp)) {
                Spacer(modifier = Modifier.height(16.dp))

                // Current Income Display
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = "💰", fontSize = 24.sp)
                            Text(
                                text = "Annual Income",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                        Text(
                            text = formatCurrency(income),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Savings Summary Card
                SavingsSummaryCard(
                    savings = savings,
                    savingsPercentage = savingsPercentage,
                    isSavings = savings < 0
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Comparison Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Single Filing Card
                    FilingStatusCard(
                        modifier = Modifier.weight(1f),
                        title = "Single",
                        icon = "👤",
                        totalTax = singleResult.totalTax,
                        netIncome = singleResult.netIncome,
                        effectiveRate = singleResult.effectiveRate,
                        isActive = !currentMaritalStatus,
                        accentColor = Color(0xFF3B82F6)
                    )

                    // Married Filing Card
                    FilingStatusCard(
                        modifier = Modifier.weight(1f),
                        title = "Married",
                        icon = "💑",
                        totalTax = marriedResult.totalTax,
                        netIncome = marriedResult.netIncome,
                        effectiveRate = marriedResult.effectiveRate,
                        isActive = currentMaritalStatus,
                        accentColor = Color(0xFFE11D48)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Detailed Comparison Table
                DetailedComparisonCard(
                    singleResult = singleResult,
                    marriedResult = marriedResult
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Switch Filing Status Button
                val recommendedStatus = savings < 0
                if (currentMaritalStatus != recommendedStatus) {
                    Button(
                        onClick = { viewModel.updateMaritalStatus(recommendedStatus) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (savings < 0) Color(0xFF10B981) else Color(0xFFEF4444)
                        ),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (savings < 0) "💰" else "ℹ️",
                                fontSize = 24.sp
                            )
                            Column(horizontalAlignment = Alignment.Start) {
                                Text(
                                    text = if (savings < 0) "Switch to Married Filing" else "Consider Single Filing",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (savings < 0)
                                        "Save ${formatCurrency(kotlin.math.abs(savings))}"
                                    else
                                        "Reduce tax by ${formatCurrency(kotlin.math.abs(savings))}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Footer
                Text(
                    text = "Comparison based on current income and deductions",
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
private fun SavingsSummaryCard(
    savings: Double,
    savingsPercentage: Double,
    isSavings: Boolean
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                2.dp,
                if (isSavings) Color(0xFF10B981) else Color(0xFFEF4444),
                RoundedCornerShape(24.dp)
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSavings)
                Color(0xFF10B981).copy(alpha = 0.1f)
            else
                Color(0xFFEF4444).copy(alpha = 0.1f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = if (isSavings) "💰 Potential Savings" else "⚠️ Additional Tax",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = formatCurrency(kotlin.math.abs(savings)),
                style = MaterialTheme.typography.displaySmall,
                color = if (isSavings) Color(0xFF10B981) else Color(0xFFEF4444),
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isSavings) "▼" else "▲",
                    fontSize = 20.sp,
                    color = if (isSavings) Color(0xFF10B981) else Color(0xFFEF4444)
                )
                Text(
                    text = "${String.format("%.1f", kotlin.math.abs(savingsPercentage))}% ${if (isSavings) "savings" else "increase"}",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White.copy(alpha = 0.8f),
                    fontWeight = FontWeight.Medium
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = if (isSavings)
                    "Married filing saves you money!"
                else
                    "Single filing is more beneficial",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun FilingStatusCard(
    modifier: Modifier = Modifier,
    title: String,
    icon: String,
    totalTax: Double,
    netIncome: Double,
    effectiveRate: Double,
    isActive: Boolean,
    accentColor: Color
) {
    Card(
        modifier = modifier
            .border(
                2.dp,
                if (isActive) accentColor else Color.White.copy(alpha = 0.2f),
                RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive)
                accentColor.copy(alpha = 0.15f)
            else
                Color.White.copy(alpha = 0.05f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Icon and Title
            Text(text = icon, fontSize = 32.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )

            if (isActive) {
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(accentColor.copy(alpha = 0.3f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "CURRENT",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 10.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(16.dp))

            // Metrics
            MetricRow("Tax", formatCurrency(totalTax), accentColor)
            Spacer(modifier = Modifier.height(12.dp))
            MetricRow("Net Income", formatCurrency(netIncome), Color(0xFF10B981))
            Spacer(modifier = Modifier.height(12.dp))
            MetricRow("Rate", "${String.format("%.2f", effectiveRate)}%", Color(0xFFF59E0B))
        }
    }
}

@Composable
private fun MetricRow(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.6f),
            fontSize = 11.sp
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = color,
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun DetailedComparisonCard(
    singleResult: ComparisonResult,
    marriedResult: ComparisonResult
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "📊", fontSize = 24.sp)
                Text(
                    text = "Detailed Comparison",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            ComparisonRow("Total Tax", formatCurrency(singleResult.totalTax), formatCurrency(marriedResult.totalTax))
            Spacer(modifier = Modifier.height(12.dp))
            ComparisonRow("Net Income", formatCurrency(singleResult.netIncome), formatCurrency(marriedResult.netIncome))
            Spacer(modifier = Modifier.height(12.dp))
            ComparisonRow("Effective Rate", "${String.format("%.2f", singleResult.effectiveRate)}%", "${String.format("%.2f", marriedResult.effectiveRate)}%")
            Spacer(modifier = Modifier.height(12.dp))
            ComparisonRow("Taxable Income", formatCurrency(singleResult.taxableIncome), formatCurrency(marriedResult.taxableIncome))
            Spacer(modifier = Modifier.height(12.dp))
            ComparisonRow("Total Deductions", formatCurrency(singleResult.totalDeductions), formatCurrency(marriedResult.totalDeductions))
        }
    }
}

@Composable
private fun ComparisonRow(label: String, singleValue: String, marriedValue: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White.copy(alpha = 0.7f),
            fontSize = 12.sp
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF3B82F6).copy(alpha = 0.15f))
                    .padding(12.dp)
            ) {
                Text(
                    text = singleValue,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFE11D48).copy(alpha = 0.15f))
                    .padding(12.dp)
            ) {
                Text(
                    text = marriedValue,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.sp
                )
            }
        }
    }
}

// Data class for comparison results
data class ComparisonResult(
    val totalTax: Double,
    val netIncome: Double,
    val effectiveRate: Double,
    val taxableIncome: Double,
    val totalDeductions: Double
)

// Helper function to calculate tax for comparison
private fun calculateTaxForComparison(
    viewModel: TaxViewModel,
    income: Double,
    retirementFund: Double,
    hasInsurance: Boolean,
    isMarried: Boolean
): ComparisonResult {
    // Temporarily calculate with different marital status
    val originalStatus = viewModel.isMarried.value
    viewModel.updateMaritalStatus(isMarried)
    val result = viewModel.taxResult.value
    viewModel.updateMaritalStatus(originalStatus)

    return ComparisonResult(
        totalTax = result.totalTax,
        netIncome = result.netIncome,
        effectiveRate = result.effectiveRate,
        taxableIncome = result.taxableIncome,
        totalDeductions = result.totalDeductions
    )
}
