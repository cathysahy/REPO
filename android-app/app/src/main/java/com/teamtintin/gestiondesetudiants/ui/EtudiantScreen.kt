package com.teamtintin.gestiondesetudiants.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.teamtintin.gestiondesetudiants.model.Etudiant
import com.teamtintin.gestiondesetudiants.viewmodel.EtudiantViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EtudiantScreen(viewModel: EtudiantViewModel = viewModel()) {
    val etudiants by viewModel.etudiants.collectAsStateWithLifecycle()
    val loading by viewModel.loading.collectAsStateWithLifecycle()
    val error by viewModel.erreur.collectAsStateWithLifecycle()
    
    val snackbarHostState = remember { SnackbarHostState() }
    
    var showDialog by remember { mutableStateOf(false) }
    var selectedEtudiant by remember { mutableStateOf<Etudiant?>(null) }

    // Afficher les erreurs via Snackbar
    LaunchedEffect(error) {
        error?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.effacerErreur()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { 
                    Text(
                        "Gestion des Étudiants", 
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    ) 
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                actions = {
                    IconButton(onClick = { viewModel.charger() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "Actualiser")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { 
                    selectedEtudiant = null
                    showDialog = true 
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Ajouter un étudiant")
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            if (etudiants.isEmpty() && !loading) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        Icons.Default.Person, 
                        contentDescription = null, 
                        modifier = Modifier.size(64.dp),
                        tint = Color.LightGray
                    )
                    Text("Aucun étudiant trouvé", color = Color.Gray)
                    Button(onClick = { viewModel.charger() }, modifier = Modifier.padding(16.dp)) {
                        Text("Recharger")
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(etudiants, key = { it.id ?: 0 }) { etudiant ->
                        EtudiantItem(
                            etudiant = etudiant,
                            onDelete = { etudiant.id?.let { viewModel.supprimer(it) } },
                            onEdit = {
                                selectedEtudiant = etudiant
                                showDialog = true
                            }
                        )
                    }
                }
            }

            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }

    if (showDialog) {
        EtudiantDialog(
            etudiant = selectedEtudiant,
            onDismiss = { showDialog = false },
            onConfirm = { updatedEtudiant ->
                val id = selectedEtudiant?.id
                if (id == null) {
                    viewModel.ajouter(updatedEtudiant)
                } else {
                    viewModel.modifier(id, updatedEtudiant)
                }
                showDialog = false
            }
        )
    }
}

@Composable
fun EtudiantItem(
    etudiant: Etudiant,
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.secondaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = (etudiant.prenom.take(1) + etudiant.nom.take(1)).uppercase(),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${etudiant.prenom} ${etudiant.nom}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = etudiant.email,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.Gray
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        color = if (etudiant.note >= 10) Color(0xFFE8F5E9) else Color(0xFFFFEBEE),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = "Note: ${etudiant.note}/20",
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (etudiant.note >= 10) Color(0xFF2E7D32) else Color(0xFFC62828),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Modifier", tint = MaterialTheme.colorScheme.primary)
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Supprimer", tint = Color(0xFFC62828))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EtudiantDialog(
    etudiant: Etudiant?,
    onDismiss: () -> Unit,
    onConfirm: (Etudiant) -> Unit
) {
    var prenom by remember { mutableStateOf(etudiant?.prenom ?: "") }
    var nom by remember { mutableStateOf(etudiant?.nom ?: "") }
    var email by remember { mutableStateOf(etudiant?.email ?: "") }
    var note by remember { mutableStateOf(etudiant?.note?.toString() ?: "") }
    var dateNaissance by remember { mutableStateOf(etudiant?.dateNaissance ?: "2000-01-01") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (etudiant == null) "Ajouter un étudiant" else "Modifier l'étudiant") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = prenom,
                    onValueChange = { prenom = it },
                    label = { Text("Prénom") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = nom,
                    onValueChange = { nom = it },
                    label = { Text("Nom") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note / 20") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val noteFloat = note.toFloatOrNull() ?: 0f
                    onConfirm(
                        Etudiant(
                            id = etudiant?.id,
                            prenom = prenom,
                            nom = nom,
                            email = email,
                            note = noteFloat,
                            dateNaissance = dateNaissance
                        )
                    )
                },
                enabled = prenom.isNotBlank() && nom.isNotBlank() && email.isNotBlank()
            ) {
                Text("Valider")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}
