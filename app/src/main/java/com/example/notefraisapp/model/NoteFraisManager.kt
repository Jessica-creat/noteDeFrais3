package com.example.notefraisapp.model


import com.example.notefraisapp.model.NoteFraisManager

object NoteFraisManager {
    private val notes = mutableListOf<NoteFrais>()
    private var nextId = 1

    fun ajouterNote(note: NoteFrais): Int {
        note.id = nextId++
        note.dateCreation = getCurrentDate()
        notes.add(note)
        return note.id
    }

    fun getNote(id: Int): NoteFrais? {
        return notes.find { it.id == id }
    }

    fun updateNote(note: NoteFrais) {
        val index = notes.indexOfFirst { it.id == note.id }
        if (index != -1) notes[index] = note
    }

    fun getToutesLesNotes(): List<NoteFrais> = notes.toList()

    fun supprimerNote(id: Int): Boolean {
        return notes.removeIf { it.id == id }
    }

    fun getNotesParStatut(statut: String): List<NoteFrais> {
        return if (statut == "Tous") notes else notes.filter { it.statut == statut }
    }

    private fun getCurrentDate(): String {
        return "23/09/2025" // Tu peux utiliser SimpleDateFormat pour la vraie date
    }
}
