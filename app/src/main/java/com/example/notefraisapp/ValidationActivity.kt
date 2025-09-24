package com.example.notefraisapp

import com.example.notefraisapp.R
import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.notefraisapp.model.NoteFraisManager
import com.example.notefraisapp.model.NoteFrais
import java.text.SimpleDateFormat
import java.util.*


class ValidationActivity : AppCompatActivity() {

    private lateinit var commentaireEditText: EditText
    private lateinit var remboursementCheckBox: CheckBox
    private lateinit var delaiSpinner: Spinner
    private lateinit var radioGroup: RadioGroup
    private lateinit var btnValider: Button
    private lateinit var btnModifier: Button
    private lateinit var btnAnnuler: Button
    private lateinit var tvResume: TextView

    private var note: NoteFrais? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_validation)

        commentaireEditText = findViewById(R.id.commentaireEditText)
        remboursementCheckBox = findViewById(R.id.remboursementCheckBox)
        delaiSpinner = findViewById(R.id.delaiSpinner)
        radioGroup = findViewById(R.id.radioGroup)
        btnValider = findViewById(R.id.btnValider)
        btnModifier = findViewById(R.id.btnModifier)
        btnAnnuler = findViewById(R.id.btnAnnuler)
        tvResume = findViewById(R.id.tvResume)

        // Spinner
        val delais = listOf("24h", "48h", "1 semaine", "2 semaines")
        delaiSpinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, delais)

        // Récupération de la note
        val idNote = intent.getIntExtra("note_id", -1)
        note = NoteFraisManager.getNote(idNote)

        note?.let {
            val resume = """
                Employé : ${it.nomEmploye}
                Numéro : ${it.numeroEmploye}
                Département : ${it.departement}
                Type de frais : ${it.typeFrais}
                Montant : ${it.montant} €
                TVA : ${if (it.avecTVA) "Oui" else "Non"}
                Urgence : ${it.urgence}
            """.trimIndent()
            tvResume.text = resume
        }

        btnValider.setOnClickListener {
            note?.let {
                it.commentairesManager = commentaireEditText.text.toString()
                it.remboursementPrioritaire = remboursementCheckBox.isChecked
                it.delaiTraitement = delaiSpinner.selectedItem.toString()
                it.statut = when (radioGroup.checkedRadioButtonId) {
                    R.id.radioApprouve -> "Approuvé"
                    R.id.radioRefuse -> "Refusé"
                    else -> "En attente"
                }
                it.dateValidation = getCurrentDate()

                NoteFraisManager.updateNote(it)

                val resultIntent = Intent()
                resultIntent.putExtra("statut_validation", it.statut)
                resultIntent.putExtra("commentaires", it.commentairesManager)
                setResult(Activity.RESULT_OK, resultIntent)
                finish()
            }
        }

        btnModifier.setOnClickListener {
            finish()
        }

        btnAnnuler.setOnClickListener {
            setResult(Activity.RESULT_CANCELED)
            finish()
        }
    }

    private fun getCurrentDate(): String {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        return sdf.format(Date())
    }
}
