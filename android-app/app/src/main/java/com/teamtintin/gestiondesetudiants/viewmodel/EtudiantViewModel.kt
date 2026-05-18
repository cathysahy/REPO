package com.teamtintin.gestiondesetudiants.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.teamtintin.gestiondesetudiants.api.RetrofitInstance
import com.teamtintin.gestiondesetudiants.model.Etudiant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class EtudiantViewModel : ViewModel() {

    private val api = RetrofitInstance.api

    private val _etudiants = MutableStateFlow<List<Etudiant>>(emptyList())
    val etudiants: StateFlow<List<Etudiant>> = _etudiants

    private val _loading = MutableStateFlow(false)
    val loading: StateFlow<Boolean> = _loading

    private val _erreur = MutableStateFlow<String?>(null)
    val erreur: StateFlow<String?> = _erreur

    init {
        charger()
    }

    fun charger() {
        viewModelScope.launch {
            _loading.value = true
            _erreur.value = null
            try {
                _etudiants.value = api.getEtudiants()
            } catch (e: Exception) {
                _erreur.value = "Erreur de chargement : ${e.message}"
            } finally {
                _loading.value = false
            }
        }
    }

    fun ajouter(etudiant: Etudiant) {
        viewModelScope.launch {
            _loading.value = true
            _erreur.value = null
            try {
                api.createEtudiant(etudiant)
                charger()
            } catch (e: Exception) {
                _erreur.value = "Erreur d'ajout : ${e.message}"
                _loading.value = false
            }
        }
    }

    fun modifier(id: Int, etudiant: Etudiant) {
        viewModelScope.launch {
            _loading.value = true
            _erreur.value = null
            try {
                api.updateEtudiant(id, etudiant)
                charger()
            } catch (e: Exception) {
                _erreur.value = "Erreur de modification : ${e.message}"
                _loading.value = false
            }
        }
    }

    fun supprimer(id: Int) {
        viewModelScope.launch {
            _erreur.value = null
            try {
                api.deleteEtudiant(id)
                _etudiants.value = _etudiants.value.filter { it.id != id }
            } catch (e: Exception) {
                _erreur.value = "Erreur de suppression : ${e.message}"
            }
        }
    }

    fun effacerErreur() {
        _erreur.value = null
    }
}