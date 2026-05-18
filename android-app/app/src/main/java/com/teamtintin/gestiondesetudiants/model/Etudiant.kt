package com.teamtintin.gestiondesetudiants.model

import com.google.gson.annotations.SerializedName

data class Etudiant(
    val id: Int? = null,
    val prenom: String,
    val nom: String,
    val email: String,

    @SerializedName("date_naissance")
    val dateNaissance: String,

    val note: Float
)