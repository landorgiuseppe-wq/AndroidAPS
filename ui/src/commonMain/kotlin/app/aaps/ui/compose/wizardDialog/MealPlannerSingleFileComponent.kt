package app.aaps.ui.compose.wizardDialog

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import app.aaps.core.interfaces.utils.DecimalFormatter

/**
 * Modello Dati Singolo Alimento del Pasto
 */
data class FoodItemData(
    val id: Long = 0L,
    val name: String,
    val carbsPer100g: Double,
    val proteinPer100g: Double,
    val fatPer100g: Double,
    val weightGrams: Double,
) {
    val totalCarbs: Double get() = (carbsPer100g * weightGrams) / 100.0
    val totalProtein: Double get() = (proteinPer100g * weightGrams) / 100.0
    val totalFat: Double get() = (fatPer100g * weightGrams) / 100.0
    
    // Formula FPU (Fat-Protein Unit): 1 FPU = 100 kcal da grassi/proteine = 10g eCarbs equivalenti
    val fpu: Double get() = ((totalFat * 9.0) + (totalProtein * 4.0)) / 100.0
    val eCarbs: Double get() = fpu * 10.0
    val eCarbsDurationHours: Int get() = fpuDurationHours(fpu)
}

/**
 * Durata stimata degli eCarbs in ore secondo il metodo di Varsavia basato sulle FPU.
 */
private fun fpuDurationHours(fpu: Double): Int = when {
    fpu < 1.0 -> 0
    fpu < 2.0 -> 3
    fpu < 3.0 -> 4
    fpu < 4.0 -> 5
    else      -> 8
}

/**
 * Componente UI autonomo (Single File) per il calcolatore di bolo AAPS.
 */
@Composable
fun MealPlannerSingleFileComponent(
    decimalFormatter: DecimalFormatter,
    modifier: Modifier = Modifier,
    onApplyToWizard: (totalCarbs: Double, totalECarbs: Double) -> Unit = { _, _ -> },
) {
    var nextId by remember { mutableLongStateOf(1L) }
    var searchQuery by remember { mutableStateOf("") }
    var foodNameInput by remember { mutableStateOf("") }
    var carbsInput by remember { mutableStateOf("") }
    var proteinInput by remember { mutableStateOf("") }
    var fatInput by remember { mutableStateOf("") }
    var weightInput by remember { mutableStateOf("100") }

    val foodList = remember { mutableStateListOf<FoodItemData>() }

    // Database di ricerca (Barcode o ricerca per nome)
    val mockDb = remember {
        mapOf(
            "8001234567890" to FoodItemData(name = "Pasta Barilla", carbsPer100g = 73.0, proteinPer100g = 12.5, fatPer100g = 2.0, weightGrams = 100.0),
            "8009876543210" to FoodItemData(name = "Pizza Margherita", carbsPer100g = 28.0, proteinPer100g = 9.0, fatPer100g = 10.0, weightGrams = 100.0),
            "pane" to FoodItemData(name = "Pane Bianco", carbsPer100g = 49.0, proteinPer100g = 8.0, fatPer100g = 3.0, weightGrams = 100.0),
            "mela" to FoodItemData(name = "Mela", carbsPer100g = 14.0, proteinPer100g = 0.3, fatPer100g = 0.2, weightGrams = 100.0)
        )
    }

    val totalCarbs = foodList.sumOf { it.totalCarbs }
    val totalProtein = foodList.sumOf { it.totalProtein }
    val totalFat = foodList.sumOf { it.totalFat }
    val totalFpu = foodList.sumOf { it.fpu }
    val totalECarbs = foodList.sumOf { it.eCarbs }
    val totalECarbsDurationHours = fpuDurationHours(totalFpu)
    val eCarbsPerHour = if (totalECarbsDurationHours > 0) totalECarbs / totalECarbsDurationHours else 0.0

    Card(
        modifier = modifier.fillMaxWidth().padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "🥗 Calcolatore Nutrizionale Pasto & eCarbs",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(8.dp))

            // 1. Campo Ricerca per Testo o Barcode
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { query ->
                        searchQuery = query
                        val found = mockDb[query.lowercase().trim()]
                        if (found != null) {
                            foodNameInput = found.name
                            carbsInput = found.carbsPer100g.toString()
                            proteinInput = found.proteinPer100g.toString()
                            fatInput = found.fatPer100g.toString()
                        }
                    },
                    modifier = Modifier.weight(1f),
                    label = { Text("Cerca alimento o Barcode") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Cerca") },
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(6.dp))
                IconButton(
                    onClick = {
                        // Simula scansione codice a barre da fotocamera
                        val scannedBarcode = "8009876543210"
                        searchQuery = scannedBarcode
                        val found = mockDb[scannedBarcode]
                        if (found != null) {
                            foodNameInput = found.name
                            carbsInput = found.carbsPer100g.toString()
                            proteinInput = found.proteinPer100g.toString()
                            fatInput = found.fatPer100g.toString()
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.QrCodeScanner,
                        contentDescription = "Scansiona Codice a Barre",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 2. Input Dettagli Alimento
            OutlinedTextField(
                value = foodNameInput,
                onValueChange = { foodNameInput = it },
                label = { Text("Nome Alimento") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                OutlinedTextField(
                    value = carbsInput,
                    onValueChange = { carbsInput = it },
                    label = { Text("CHO/100g") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = proteinInput,
                    onValueChange = { proteinInput = it },
                    label = { Text("PROT/100g") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = fatInput,
                    onValueChange = { fatInput = it },
                    label = { Text("FAT/100g") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { weightInput = it },
                    label = { Text("Grammi") },
                    modifier = Modifier.weight(1f),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 3. Pulsante Aggiunta all'Elenco Pasto
            Button(
                onClick = {
                    val carbs = carbsInput.parseDecimal() ?: 0.0
                    val prot = proteinInput.parseDecimal() ?: 0.0
                    val fat = fatInput.parseDecimal() ?: 0.0
                    val grams = weightInput.parseDecimal() ?: 100.0
                    if (foodNameInput.isNotBlank() && (grams > 0)) {
                        foodList.add(
                            FoodItemData(
                                id = nextId++,
                                name = foodNameInput,
                                carbsPer100g = carbs,
                                proteinPer100g = prot,
                                fatPer100g = fat,
                                weightGrams = grams
                            )
                        )
                        foodNameInput = ""
                        carbsInput = ""
                        proteinInput = ""
                        fatInput = ""
                        searchQuery = ""
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Aggiungi all'elenco pasto")
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 4. Elenco Alimenti con Rimozione Singola
            if (foodList.isNotEmpty()) {
                Text(
                    text = "Alimenti Selezionati (${foodList.size}):",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))

                foodList.forEach { item ->
                    key(item.id) {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${item.name} (${item.weightGrams.toInt()}g)",
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "CHO: ${decimalFormatter.to1Decimal(item.totalCarbs)}g | " +
                                            "PROT: ${decimalFormatter.to1Decimal(item.totalProtein)}g | " +
                                            "FAT: ${decimalFormatter.to1Decimal(item.totalFat)}g",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = if (item.eCarbsDurationHours > 0) {
                                            "FPU: ${decimalFormatter.to2Decimal(item.fpu)} | " +
                                                "eCarbs: ${decimalFormatter.to1Decimal(item.eCarbs)}g in ${item.eCarbsDurationHours}h"
                                        } else {
                                            "FPU: ${decimalFormatter.to2Decimal(item.fpu)} | " +
                                                "eCarbs: ${decimalFormatter.to1Decimal(item.eCarbs)}g (0h)"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { foodList.remove(item) }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Elimina",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 5. Scheda Riepilogo Totali Pasto & eCarbs
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(text = "📊 Totale Pasto Calcolato:", fontWeight = FontWeight.Bold)
                    Text(text = "• Carboidrati Totali: ${decimalFormatter.to1Decimal(totalCarbs)} g")
                    Text(text = "• Proteine: ${decimalFormatter.to1Decimal(totalProtein)} g | Grassi: ${decimalFormatter.to1Decimal(totalFat)} g")
                    Text(
                        text = "• Unità FPU (Grassi/Proteine): ${decimalFormatter.to2Decimal(totalFpu)} FPU",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "• eCarbs (Carboidrati Estesi): ${decimalFormatter.to1Decimal(totalECarbs)} g",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = if (totalECarbsDurationHours > 0) {
                            "• Durata eCarbs: $totalECarbsDurationHours h (~${decimalFormatter.to1Decimal(eCarbsPerHour)} g/h)"
                        } else {
                            "• Durata eCarbs: 0 h (< 1 FPU)"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 6. Azione: Compilazione Automatica nel Calcolatore Bolo
            Button(
                onClick = { onApplyToWizard(totalCarbs, totalECarbs) },
                enabled = foodList.isNotEmpty(),
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary)
            ) {
                val eCarbsLabel = if (totalECarbsDurationHours > 0) {
                    "${decimalFormatter.to1Decimal(totalECarbs)}g eCarbs / ${totalECarbsDurationHours}h"
                } else {
                    "${decimalFormatter.to1Decimal(totalECarbs)}g eCarbs"
                }
                Text("✅ Compila Calcolatore Bolo (${decimalFormatter.to1Decimal(totalCarbs)}g CHO + $eCarbsLabel)")
            }
        }
    }
}

private fun String.parseDecimal(): Double? = replace(',', '.').trim().toDoubleOrNull()
