package com.KevinVicente.brainstormcards.ui.screens

import android.view.SoundEffectConstants
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.KevinVicente.brainstormcards.R
import com.KevinVicente.brainstormcards.data.DataManager
import com.KevinVicente.brainstormcards.model.GameRecord
import com.KevinVicente.brainstormcards.util.Constants

// Colores y utilidades
private val CardContainerColor = Color(0xFFEFEFEF)
private val ButtonColor = Color(0xFFC4E0F9)
private val TitleButtonColor = Color(0xFFC4E0F9)
private val TextColor = Color.Black

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DropdownStatsSelector(
    label: String,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val CardBgColor = Color(0xFFEFEFEF)

    Column(modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(bottom = 4.dp))
        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it },
        ) {
            OutlinedTextField(
                readOnly = true,
                value = selectedOption,
                onValueChange = { },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                modifier = Modifier.menuAnchor().fillMaxWidth().height(48.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = CardBgColor,
                    unfocusedContainerColor = CardBgColor,
                    disabledTrailingIconColor = TextColor,
                    focusedBorderColor = Color.Gray,
                    unfocusedBorderColor = Color.Gray
                ),
                textStyle = MaterialTheme.typography.bodySmall,
                singleLine = true
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.heightIn(max = 180.dp) // Altura máxima para la lista
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option, fontSize = 12.sp) },
                        onClick = {
                            onOptionSelected(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun StatsRow(record: GameRecord) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val scoreColor = if (record.puntaje >= record.totalPreguntas / 2) Color(0xFF4CAF50) else Color(0xFFF44336)

        TableCell(text = record.nombre, weight = 0.25f)
        TableCell(text = record.categoria, weight = 0.25f)
        TableCell(text = record.dificultad, weight = 0.25f)
        TableCell(text = "${record.puntaje}/${record.totalPreguntas}", weight = 0.25f, isScore = true, scoreColor = scoreColor, textAlign = Alignment.End)
    }
}

@Composable
fun RowScope.TableCell(
    text: String,
    weight: Float,
    isHeader: Boolean = false,
    isScore: Boolean = false,
    scoreColor: Color = Color.Black,
    textAlign: Alignment.Horizontal = Alignment.Start
) {
    Text(
        text = text,
        modifier = Modifier.weight(weight),
        fontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal,
        fontSize = if (isHeader) 14.sp else 12.sp, // Tamaño de texto reducido
        color = if (isScore) scoreColor else TextColor,
        textAlign = when (textAlign) {
            Alignment.End -> androidx.compose.ui.text.style.TextAlign.End
            else -> androidx.compose.ui.text.style.TextAlign.Start
        },
        maxLines = 1,
        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlobalStatsScreen(
    onBackToMenu: () -> Unit,
    onSettings: () -> Unit,
    onResetData: () -> Unit
) {
    val allRecords = remember { DataManager.obtenerTodasLasPartidas() }
    val allUsers = remember { allRecords.map { it.nombre }.distinct().sorted() }
    val allCategories = Constants.CATEGORIAS
    val allDifficulties = Constants.DIFICULTADES

    var selectedCategory by remember { mutableStateOf("Todas") }
    var selectedUser by remember { mutableStateOf("Todos") }
    var selectedDifficulty by remember { mutableStateOf("Todas") }

    val playSound = rememberSoundPlayer()

    val filteredRecords = remember(allRecords, selectedCategory, selectedUser, selectedDifficulty) {
        allRecords
            .filter { record -> selectedCategory == "Todas" || record.categoria == selectedCategory }
            .filter { record -> selectedUser == "Todos" || record.nombre == selectedUser }
            .filter { record -> selectedDifficulty == "Todas" || record.dificultad == selectedDifficulty }
            .sortedByDescending { it.puntaje } // FIX: Ordenado por puntaje descendente
    }

    val categoriesWithAll = remember { listOf("Todas") + allCategories.sorted() }
    val usersWithAll = remember { listOf("Todos") + allUsers }
    val difficultiesWithAll = remember { listOf("Todas") + allDifficulties }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.juego),
            contentDescription = "Fondo de Estadísticas Globales",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                TopAppBar(
                    title = { /* Vacío */ },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent),
                    navigationIcon = {
                        IconButton(onClick = { playSound(SoundEffectConstants.CLICK); onBackToMenu() }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", tint = TextColor)
                        }
                    },
                    actions = {
                        IconButton(onClick = { playSound(SoundEffectConstants.CLICK); onSettings() }) {
                            Icon(Icons.Default.Settings, contentDescription = "Configuración", tint = TextColor, modifier = Modifier.size(35.dp))
                        }
                    }
                )
            }
        ) { paddingValues ->
            Column(
                modifier = Modifier.fillMaxSize().padding(paddingValues),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Button(
                    onClick = { /* No hay acción principal */ },
                    enabled = false,
                    modifier = Modifier.padding(top = 20.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = TitleButtonColor, disabledContainerColor = TitleButtonColor),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.BarChart, contentDescription = "Progreso", tint = TextColor)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("PROGRESO TOTAL", color = TextColor, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    }
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth(0.95f)
                        .padding(top = 20.dp),
                    colors = CardDefaults.cardColors(containerColor = CardContainerColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.Start
                    ) {
                        // --- FILTROS ---
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DropdownStatsSelector(
                                label = "Categoría",
                                options = categoriesWithAll,
                                selectedOption = selectedCategory,
                                onOptionSelected = { selectedCategory = it; playSound(SoundEffectConstants.CLICK) },
                                modifier = Modifier.weight(1f)
                            )
                            DropdownStatsSelector(
                                label = "Usuario",
                                options = usersWithAll,
                                selectedOption = selectedUser,
                                onOptionSelected = { selectedUser = it; playSound(SoundEffectConstants.CLICK) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                             DropdownStatsSelector(
                                label = "Dificultad",
                                options = difficultiesWithAll,
                                selectedOption = selectedDifficulty,
                                onOptionSelected = { selectedDifficulty = it; playSound(SoundEffectConstants.CLICK) },
                                modifier = Modifier.fillMaxWidth(0.5f)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // --- RESULTADOS ---
                        Text("Resultados Generales", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            TableCell(text = "Usuario", weight = 0.25f, isHeader = true)
                            TableCell(text = "Categoría", weight = 0.25f, isHeader = true)
                            TableCell(text = "Dificultad", weight = 0.25f, isHeader = true)
                            TableCell(text = "Aciertos", weight = 0.25f, isHeader = true, textAlign = Alignment.End)
                        }
                        Divider(color = TextColor, thickness = 1.dp)
                        LazyColumn(modifier = Modifier.heightIn(max = 150.dp)) { // Altura fija para la lista
                            itemsIndexed(filteredRecords) { _, record ->
                                StatsRow(record = record)
                                Divider()
                            }
                        }
                        Spacer(modifier = Modifier.height(24.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Button(
                                onClick = { playSound(SoundEffectConstants.CLICK); onBackToMenu() },
                                modifier = Modifier.fillMaxWidth(0.7f).height(45.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = ButtonColor)
                            ) {
                                Text("VOLVER", color = TextColor, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
