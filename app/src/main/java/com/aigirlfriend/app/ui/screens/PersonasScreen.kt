package com.aigirlfriend.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aigirlfriend.app.data.Persona
import com.aigirlfriend.app.ui.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonasScreen(viewModel: MainViewModel) {
    val personas by viewModel.personas.collectAsState()
    val selectedPersona by viewModel.selectedPersona.collectAsState()

    var showDialog by remember { mutableStateOf(false) }
    var editingPersona by remember { mutableStateOf<Persona?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Girlfriends", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    editingPersona = null
                    showDialog = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(Icons.Default.Add, contentDescription = "Add Persona")
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(personas) { persona ->
                val isSelected = persona.id == selectedPersona?.id
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectPersona(persona) }
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.size(44.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = persona.avatarEmoji, fontSize = 24.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = persona.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = persona.language,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Selected",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = persona.bio,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                persona.traits.take(3).forEach { trait ->
                                    SuggestionChip(
                                        onClick = {},
                                        label = { Text(trait, fontSize = 10.sp) },
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                }
                            }

                            if (persona.isCustom) {
                                Row {
                                    IconButton(onClick = {
                                        editingPersona = persona
                                        showDialog = true
                                    }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.primary)
                                    }
                                    IconButton(onClick = {
                                        viewModel.deletePersona(persona.id)
                                    }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        PersonaEditDialog(
            personaToEdit = editingPersona,
            onDismiss = { showDialog = false },
            onSave = { savedPersona ->
                if (editingPersona == null) {
                    viewModel.addCustomPersona(savedPersona)
                } else {
                    viewModel.updatePersona(savedPersona)
                }
                showDialog = false
            }
        )
    }
}

@Composable
fun PersonaEditDialog(
    personaToEdit: Persona?,
    onDismiss: () -> Unit,
    onSave: (Persona) -> Unit
) {
    var name by remember { mutableStateOf(personaToEdit?.name ?: "") }
    var avatarEmoji by remember { mutableStateOf(personaToEdit?.avatarEmoji ?: "❤️") }
    var language by remember { mutableStateOf(personaToEdit?.language ?: "Hinglish") }
    var bio by remember { mutableStateOf(personaToEdit?.bio ?: "") }
    var systemPrompt by remember { mutableStateOf(personaToEdit?.systemPrompt ?: "") }
    var traitsText by remember { mutableStateOf(personaToEdit?.traits?.joinToString(", ") ?: "Affectionate, Unrestricted") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (personaToEdit == null) "Create Custom Girlfriend" else "Edit Girlfriend") },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.fillMaxWidth()) {
                    OutlinedTextField(
                        value = avatarEmoji,
                        onValueChange = { avatarEmoji = it },
                        label = { Text("Emoji Avatar") },
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    OutlinedTextField(
                        value = language,
                        onValueChange = { language = it },
                        label = { Text("Language (e.g. Hinglish)") },
                        modifier = Modifier.weight(2f)
                    )
                }
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Short Bio") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = systemPrompt,
                    onValueChange = { systemPrompt = it },
                    label = { Text("System Prompt (Personality & Rules)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5
                )
                OutlinedTextField(
                    value = traitsText,
                    onValueChange = { traitsText = it },
                    label = { Text("Traits (comma separated)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val traitsList = traitsText.split(",").map { it.trim() }.filter { it.isNotBlank() }
                    val newPersona = Persona(
                        id = personaToEdit?.id ?: java.util.UUID.randomUUID().toString(),
                        name = name.ifBlank { "My Girlfriend" },
                        avatarEmoji = avatarEmoji.ifBlank { "❤️" },
                        language = language.ifBlank { "Hinglish" },
                        bio = bio,
                        systemPrompt = systemPrompt,
                        traits = traitsList,
                        isCustom = true
                    )
                    onSave(newPersona)
                }
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
