package com.example.notefraisapp.model

data class NoteFrais(
    var id: Int = 0,
    var nomEmploye: String = "",
    var numeroEmploye: String = "",
    var departement: String = "",
    var typeFrais: String = "",
    var montant: Double = 10.0,
    var avecTVA: Boolean = false,
    var fraisRecurrent: Boolean = false,
    var justificatifFourni: Boolean = false,
    var urgence: String = "Normal",

    // Champs validation manager
    var statut: String = "En attente", // Approuvé / Refusé / En attente
    var commentairesManager: String = "",
    var remboursementPrioritaire: Boolean = false,
    var delaiTraitement: String = "48h",
    var dateCreation: String = "",
    var dateValidation: String = "",

    // Champs supplémentaires utiles pour Compose
    var montantTVA: Double = 0.0 // calcul automatique si besoin
) {
    // Fonctions utilitaires
    fun afficherMontantAvecTVA(): String {
        return if (avecTVA) {
            val total = montant + montantTVA
            "%.2f € (TVA incluse)".format(total)
        } else {
            "%.2f €".format(montant)
        }
    }

    fun resume(): String {
        return "Employé : $nomEmploye ($numeroEmploye)\n" +
                "Département : $departement\n" +
                "Type : $typeFrais\n" +
                "Montant : ${afficherMontantAvecTVA()}\n" +
                "Statut : $statut\n" +
                "Urgence : $urgence\n" +
                "Commentaires : $commentairesManager"
    }
}