package com.example.notefraisapp

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.notefraisapp.model.NoteFrais
import com.example.notefraisapp.model.NoteFraisManager

class MainActivity : AppCompatActivity() {

    private lateinit var etNom: EditText
    private lateinit var etNumero: EditText
    private lateinit var spinnerTypeFrais: Spinner
    private lateinit var cbFraisRecurrent: CheckBox
    private lateinit var switchTVA: Switch
    private lateinit var seekBarMontant: SeekBar
    private lateinit var tvMontant: TextView
    private lateinit var cbJustificatif: CheckBox
    private lateinit var rgUrgence: RadioGroup
    private lateinit var progressBudget: ProgressBar
    private lateinit var tvTicket: TextView

    private val REQUEST_CODE_VALIDATION = 1
    private var montant = 10  // montant de départ

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialisation des vues
        etNom = findViewById(R.id.etNom)
        etNumero = findViewById(R.id.etNumero)
        spinnerTypeFrais = findViewById(R.id.spinnerTypeFrais)
        cbFraisRecurrent = findViewById(R.id.cbFraisRecurrent)
        switchTVA = findViewById(R.id.switchTVA)
        seekBarMontant = findViewById(R.id.seekBarMontant)
        tvMontant = findViewById(R.id.tvMontant)
        cbJustificatif = findViewById(R.id.cbJustificatif)
        rgUrgence = findViewById(R.id.rgUrgence)
        progressBudget = findViewById(R.id.progressBudget)
        tvTicket = findViewById(R.id.tvTicket)

        val btnSoumettre = findViewById<Button>(R.id.btnSoumettre)
        val btnReset = findViewById<Button>(R.id.btnReset)
        val btnCalculer = findViewById<Button>(R.id.btnCalculer)
        val btnHistorique = findViewById<Button>(R.id.btnHistorique)

        // Initialiser Spinner
        val types = listOf("Transport", "Hébergement", "Repas", "Matériel")
        spinnerTypeFrais.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, types)

        // Initialiser SeekBar
        tvMontant.text = "Montant : ${montant}€"
        seekBarMontant.progress = montant
        seekBarMontant.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                montant = progress + 10
                tvMontant.text = "Montant : ${montant}€"
                progressBudget.progress = montant.coerceAtMost(100)
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        btnCalculer.setOnClickListener {
            val type = spinnerTypeFrais.selectedItem.toString()
            val urgence = when (rgUrgence.checkedRadioButtonId) {
                R.id.rbUrgent -> "Urgent"
                R.id.rbTresUrgent -> "Très urgent"
                else -> "Normal"
            }

            val ticket = """
                Nom: ${etNom.text}
                Numéro: ${etNumero.text}
                Type: $type
                Montant: ${montant}€
                TVA: ${if (switchTVA.isChecked) "Oui" else "Non"}
                Justificatif: ${if (cbJustificatif.isChecked) "Oui" else "Non"}
                Urgence: $urgence
            """.trimIndent()

            tvTicket.text = ticket
        }

        btnSoumettre.setOnClickListener {
            if (validerChamps()) {
                val type = spinnerTypeFrais.selectedItem.toString()
                val urgence = when (rgUrgence.checkedRadioButtonId) {
                    R.id.rbUrgent -> "Urgent"
                    R.id.rbTresUrgent -> "Très urgent"
                    else -> "Normal"
                }

                val note = NoteFrais(
                    nomEmploye = etNom.text.toString(),
                    numeroEmploye = etNumero.text.toString(),
                    departement = getDepartement(),
                    typeFrais = type,
                    montant = montant.toDouble(),
                    avecTVA = switchTVA.isChecked,
                    fraisRecurrent = cbFraisRecurrent.isChecked,
                    justificatifFourni = cbJustificatif.isChecked,
                    urgence = urgence
                )

                val idNote = NoteFraisManager.ajouterNote(note)

                val intent = Intent(this, ValidationActivity::class.java)
                intent.putExtra("note_id", idNote)
                startActivityForResult(intent, REQUEST_CODE_VALIDATION)
            }
        }

        btnReset.setOnClickListener {
            etNom.setText("")
            etNumero.setText("")
            cbFraisRecurrent.isChecked = false
            switchTVA.isChecked = false
            seekBarMontant.progress = 0
            cbJustificatif.isChecked = false
            rgUrgence.check(R.id.rbNormal)
            tvTicket.text = ""
            progressBudget.progress = 0
        }

        btnHistorique.setOnClickListener {
            val intent = Intent(this, HistoriqueActivity::class.java)
            startActivity(intent)
        }
    }

    private fun getDepartement(): String {
        return when (findViewById<RadioGroup>(R.id.rgDepartement).checkedRadioButtonId) {
            R.id.rbCommercial -> "Commercial"
            R.id.rbMarketing -> "Marketing"
            R.id.rbIT -> "IT"
            R.id.rbRH -> "RH"
            else -> "Inconnu"
        }
    }

    private fun validerChamps(): Boolean {
        if (etNom.text.isBlank() || etNumero.text.isBlank()) {
            Toast.makeText(this, "Veuillez remplir tous les champs obligatoires.", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == REQUEST_CODE_VALIDATION && resultCode == Activity.RESULT_OK) {
            val statut = data?.getStringExtra("statut_validation") ?: "En attente"
            val commentaires = data?.getStringExtra("commentaires") ?: ""
            Toast.makeText(this, "Statut: $statut\nCommentaires: $commentaires", Toast.LENGTH_LONG).show()
        }
    }
}
