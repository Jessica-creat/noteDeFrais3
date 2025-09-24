package com.example.notefraisapp

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.Button
import androidx.compose.material.Card
import androidx.compose.material.Divider
import androidx.compose.material.FloatingActionButton
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Scaffold
import androidx.compose.material.Text
import androidx.compose.material.TopAppBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.notefraisapp.model.NoteFrais
import com.example.notefraisapp.model.NoteFraisManager
import androidx.compose.foundation.lazy.items


class HistoriqueActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            HistoriqueScreen(
                onNoteClick = { id ->
                    val intent = Intent(this, DetailActivity::class.java)
                    intent.putExtra("note_id", id)
                    startActivity(intent)
                },
                onNouvelleNote = {
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                }
            )
        }
    }
}



@Composable
fun HistoriqueScreen(
    onNoteClick: (Int) -> Unit,
    onNouvelleNote: () -> Unit
) {
    val notes = NoteFraisManager.getToutesLesNotes()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("Historique") })
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onNouvelleNote) {
                Icon(Icons.Default.Add, contentDescription = "Ajouter")
            }
        }
    ) {
        LazyColumn(
            modifier = Modifier.Companion
                .padding(it)
                .fillMaxSize()
        ) {
            items(notes) { note ->
                ItemNoteFrais(note = note, onClick = { onNoteClick(note.id) })
                Divider()
            }
        }
    }
}

@Composable
fun ItemNoteFrais(note: NoteFrais, onClick: () -> Unit) {
    Column(
        modifier = Modifier.Companion
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Text(
            text = "${note.nomEmploye} (${note.typeFrais})",
            style = MaterialTheme.typography.subtitle1
        )
        Text(text = "Montant : ${note.montant}€", style = MaterialTheme.typography.body1)
        Text(text = "Statut : ${note.statut}", style = MaterialTheme.typography.body2)
    }
}

class DetailActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val noteId = intent.getIntExtra("note_id", -1)
        val note = NoteFraisManager.getNote(noteId)
        setContent {
            note?.let {
                DetailScreen(note = it, onRetour = { finish() })
            }
        }
    }
}

@Composable
fun DetailScreen(note: NoteFrais, onRetour: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Détail Note #${note.id}") },
                navigationIcon = {
                    IconButton(onClick = onRetour) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) {
        Column(modifier = Modifier.padding(it).padding(16.dp)) {
            InfoSection(note)

            Spacer(modifier = Modifier.Companion.height(16.dp))

            if (note.statut == "En attente") {
                ActionButtons(note = note, onRetour = onRetour)
            } else {
                Text("Aucune action possible pour le statut actuel.")
            }
        }
    }
}

@Composable
fun InfoSection(note: NoteFrais) {
    Card(elevation = 4.dp, modifier = Modifier.Companion.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Employé : ${note.nomEmploye}")
            Text("Département : ${note.departement}")
            Text("Type de frais : ${note.typeFrais}")
            Text("Montant : ${note.montant} €")
            Text("Statut : ${note.statut}")
            Text("Date : ${note.dateCreation}")
            Text("Urgence : ${note.urgence}")
            if (note.commentairesManager.isNotBlank()) {
                Text("Commentaire : ${note.commentairesManager}")
            }
        }
    }
}

@Composable
fun ActionButtons(note: NoteFrais, onRetour: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Button(onClick = {
            // Ouvrir MainActivity en modification (bonus à implémenter)
            onRetour()
        }) {
            Text("Modifier")
        }

        Button(onClick = {
            NoteFraisManager.supprimerNote(note.id)
            onRetour()
        }) {
            Text("Supprimer")
        }
    }
}