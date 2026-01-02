package com.taxcalculator.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.taxcalculator.ui.components.*
import com.taxcalculator.ui.theme.*
import com.taxcalculator.viewmodel.TaxViewModel
import kotlin.math.max

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncomeScenariosScreen(
    viewModel: TaxViewModel,
    onNavigateBack: () -> Unit
) {
    val currentIncome by viewModel.income.collectAsState()
    val retirementFund by viewModel.retirementFund.collectAsState()
    val hasInsurance by viewModel.hasInsurance.collectAsState()
    val isMarried by viewModel.isMarried.collectAsState()
    val scrollState = rememberScrollState()

    var customIncome by remember { mutableStateOf(currentIncome) }
    var sliderValue by remember { mutableStateOf(0f) }

    // Predefined scenarios
    val scenarios = remember(currentIncome) {
        listOf(
            ScenarioData("Very Low", currentIncome * 0.5, "📉"),
            ScenarioData("Low", currentIncome * 0.75, "📊"),
            ScenarioData("Current", currentIncome, "🎯"),
            ScenarioData("Moderate", currentIncome * 1.25, "📈"),
            ScenarioData("High", currentIncome * 1.5, "🚀"),
            ScenarioData("Very High", currentIncome * 2.0, "💰")
        )
    }

    // Calculate tax for all scenarios
    val scenarioResults = remember(scenarios, retirementFund, hasInsurance, isMarried) {
        scenarios.map { scenario ->
            val result = calculateScenarioTax(viewModel, scenario.income, retirementFund, hasInsurance, isMarried)
            ScenarioResult(
                label = scenario.label,
                icon = scenario.icon,
                income = scenario.income,
                totalTax = result.totalTax,
                netIncome = result.netIncome,
                effectiveRate = result.effectiveRate
            )
        }
    }

    // Find best and worst scenarios
    val bestScenario = scenarioResults.maxByOrNull { it.netIncome }
    val worstScenario = scenarioResults.minByOrNull { it.netIncome }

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
                            text = "Income Scenarios",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "What-if Analysis",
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
                        .border(1.dp, Purple80, RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Purple80.copy(alpha = 0.2f))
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
                            Text(text = "🎯", fontSize = 24.sp)
                            Text(
                                text = "Current Income",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                        }
                        Text(
                            text = formatCurrency(currentIncome),
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Tax Progression Chart
                TaxProgressionChart(
                    scenarios = scenarioResults,
                    currentIncome = currentIncome
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Best & Worst Scenarios
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    bestScenario?.let {
                        HighlightScenarioCard(
                            modifier = Modifier.weight(1f),
                            title = "Best Case",
                            icon = "🏆",
                            scenario = it,
                            color = Color(0xFF10B981)
                        )
                    }
                    worstScenario?.let {
                        HighlightScenarioCard(
                            modifier = Modifier.weight(1f),
                            title = "Worst Case",
                            icon = "⚠️",
                            scenario = it,
                            color = Color(0xFFEF4444)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Scenario Comparison Table
                ScenariosComparisonTable(
                    scenarios = scenarioResults,
                    currentIncome = currentIncome
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Custom Income Slider
                CustomIncomeSlider(
                    currentIncome = currentIncome,
                    customIncome = customIncome,
                    onIncomeChange = { customIncome = it },
                    viewModel = viewModel,
                    retirementFund = retirementFund,
                    hasInsurance = hasInsurance,
                    isMarried = isMarried
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Footer
                Text(
                    text = "All scenarios maintain your current deductions",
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
private fun TaxProgressionChart(
    scenarios: List<ScenarioResult>,
    currentIncome: Double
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
                Text(text = "📈", fontSize = 24.sp)
                Text(
                    text = "Tax Progression",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Bar chart
            val maxTax = scenarios.maxOfOrNull { it.totalTax } ?: 1.0

            scenarios.forEach { scenario ->
                val isCurrent = scenario.income == currentIncome
                val barProgress = (scenario.totalTax / maxTax).toFloat()

                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(text = scenario.icon, fontSize = 16.sp)
                            Text(
                                text = scenario.label,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isCurrent) Purple80 else Color.White.copy(alpha = 0.8f),
                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
                            )
                        }
                        Text(
                            text = formatCurrency(scenario.totalTax),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Animated bar
                    AnimatedProgressBar(
                        progress = barProgress,
                        isCurrent = isCurrent
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
private fun AnimatedProgressBar(
    progress: Float,
    isCurrent: Boolean
) {
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 800, easing = FastOutSlowInEasing),
        label = "progress"
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(Color.White.copy(alpha = 0.1f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animatedProgress)
                .clip(RoundedCornerShape(6.dp))
                .background(
                    if (isCurrent)
                        Brush.horizontalGradient(listOf(Purple80, Pink80))
                    else
                        Brush.horizontalGradient(listOf(Color(0xFF3B82F6), Color(0xFF8B5CF6)))
                )
        )
    }
}

@Composable
private fun HighlightScenarioCard(
    modifier: Modifier = Modifier,
    title: String,
    icon: String,
    scenario: ScenarioResult,
    color: Color
) {
    Card(
        modifier = modifier
            .border(2.dp, color, RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.1f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = icon, fontSize = 28.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White.copy(alpha = 0.8f),
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = scenario.label,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = formatCurrency(scenario.income),
                style = MaterialTheme.typography.titleMedium,
                color = color,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Net: ${formatCurrency(scenario.netIncome)}",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.9f)
            )
        }
    }
}

@Composable
private fun ScenariosComparisonTable(
    scenarios: List<ScenarioResult>,
    currentIncome: Double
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

            Spacer(modifier = Modifier.height(16.dp))

            // Table Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Scenario",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.weight(1.2f)
                )
                Text(
                    text = "Tax",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End
                )
                Text(
                    text = "Net",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.End
                )
                Text(
                    text = "Rate",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.6f),
                    modifier = Modifier.weight(0.8f),
                    textAlign = TextAlign.End
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(12.dp))

            // Table Rows
            scenarios.forEach { scenario ->
                val isCurrent = scenario.income == currentIncome

                ScenarioTableRow(
                    scenario = scenario,
                    isCurrent = isCurrent
                )

                Spacer(modifier = Modifier.height(12.dp))
            }
        }
    }
}

@Composable
private fun ScenarioTableRow(
    scenario: ScenarioResult,
    isCurrent: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (isCurrent)
                    Purple80.copy(alpha = 0.2f)
                else
                    Color.Transparent
            )
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(1.2f),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(text = scenario.icon, fontSize = 14.sp)
            Text(
                text = scenario.label,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White,
                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
            )
        }
        Text(
            text = formatCurrency(scenario.totalTax),
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFEF4444),
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End,
            fontSize = 12.sp
        )
        Text(
            text = formatCurrency(scenario.netIncome),
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF10B981),
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End,
            fontSize = 12.sp
        )
        Text(
            text = "${String.format("%.1f", scenario.effectiveRate)}%",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFFF59E0B),
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(0.8f),
            textAlign = TextAlign.End,
            fontSize = 12.sp
        )
    }
}

@Composable
private fun CustomIncomeSlider(
    currentIncome: Double,
    customIncome: Double,
    onIncomeChange: (Double) -> Unit,
    viewModel: TaxViewModel,
    retirementFund: Double,
    hasInsurance: Boolean,
    isMarried: Boolean
) {
    val minIncome = currentIncome * 0.5
    val maxIncome = currentIncome * 2.5

    val customResult = remember(customIncome, retirementFund, hasInsurance, isMarried) {
        calculateScenarioTax(viewModel, customIncome, retirementFund, hasInsurance, isMarried)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Pink80, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Pink80.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(text = "🎚️", fontSize = 24.sp)
                Text(
                    text = "Custom Income Analysis",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Income Display
            Text(
                text = formatCurrency(customIncome),
                style = MaterialTheme.typography.displaySmall,
                color = Pink80,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Slider
            Slider(
                value = customIncome.toFloat(),
                onValueChange = { onIncomeChange(it.toDouble()) },
                valueRange = minIncome.toFloat()..maxIncome.toFloat(),
                colors = SliderDefaults.colors(
                    thumbColor = Pink80,
                    activeTrackColor = Pink80,
                    inactiveTrackColor = Color.White.copy(alpha = 0.2f)
                )
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = formatCurrency(minIncome),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.6f)
                )
                Text(
                    text = formatCurrency(maxIncome),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.6f)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(20.dp))

            // Results
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                CustomResultMetric("Tax", formatCurrency(customResult.totalTax), Color(0xFFEF4444))
                CustomResultMetric("Net", formatCurrency(customResult.netIncome), Color(0xFF10B981))
                CustomResultMetric("Rate", "${String.format("%.2f", customResult.effectiveRate)}%", Color(0xFFF59E0B))
            }
        }
    }
}

@Composable
private fun CustomResultMetric(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.6f)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

// Data classes
data class ScenarioData(
    val label: String,
    val income: Double,
    val icon: String
)

data class ScenarioResult(
    val label: String,
    val icon: String,
    val income: Double,
    val totalTax: Double,
    val netIncome: Double,
    val effectiveRate: Double
)

data class ScenarioTaxResult(
    val totalTax: Double,
    val netIncome: Double,
    val effectiveRate: Double
)

// Helper function
private fun calculateScenarioTax(
    viewModel: TaxViewModel,
    income: Double,
    retirementFund: Double,
    hasInsurance: Boolean,
    isMarried: Boolean
): ScenarioTaxResult {
    val originalIncome = viewModel.income.value
    viewModel.updateIncome(income)
    val result = viewModel.taxResult.value
    viewModel.updateIncome(originalIncome)

    return ScenarioTaxResult(
        totalTax = result.totalTax,
        netIncome = result.netIncome,
        effectiveRate = result.effectiveRate
    )
}
