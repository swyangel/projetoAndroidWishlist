package com.example.listadedesejosapp

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore by preferencesDataStore(name = "preferencias_wishlist")

val CHAVE_MODO_ESCURO = booleanPreferencesKey("modo_escuro")

fun lerModoEscuro(context: Context, padrao: Boolean): Flow<Boolean> {
    return context.dataStore.data.map { preferencias ->
        preferencias[CHAVE_MODO_ESCURO] ?: padrao
    }
}

suspend fun salvarModoEscuro(context: Context, ativo: Boolean) {
    context.dataStore.edit { preferencias ->
        preferencias[CHAVE_MODO_ESCURO] = ativo
    }
}