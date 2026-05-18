package com.teamtintin.gestiondesetudiants.api

import com.teamtintin.gestiondesetudiants.model.Etudiant
import retrofit2.http.*

interface ApiService {

    /** GET /api/etudiants — récupère tous les étudiants */
    @GET("etudiants")
    suspend fun getEtudiants(): List<Etudiant>

    /** GET /api/etudiants/{id} — récupère un seul étudiant */
    @GET("etudiants/{id}")
    suspend fun getEtudiant(@Path("id") id: Int): Etudiant

    /** POST /api/etudiants — crée un étudiant */
    @POST("etudiants")
    suspend fun createEtudiant(@Body etudiant: Etudiant): Etudiant

    /** PUT /api/etudiants/{id} — met à jour un étudiant */
    @PUT("etudiants/{id}")
    suspend fun updateEtudiant(@Path("id") id: Int, @Body etudiant: Etudiant): Etudiant

    /** DELETE /api/etudiants/{id} — supprime un étudiant */
    @DELETE("etudiants/{id}")
    suspend fun deleteEtudiant(@Path("id") id: Int)
}