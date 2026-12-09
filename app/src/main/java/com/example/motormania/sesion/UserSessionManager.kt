package com.example.motormania.sesion

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.guia_22.model.UsuarioUiState
import kotlinx.coroutines.flow.first

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_session")
private val USER_NOMBRE = stringPreferencesKey("user_nombre")
private val USER_APELLIDO = stringPreferencesKey("user_apellido")
private val USER_NICKNAME = stringPreferencesKey("user_nickname")
private val USER_FECHA_NACIMIENTO = stringPreferencesKey("user_fecha_nacimiento")
private val USER_CORREO = stringPreferencesKey("user_correo")
private val USER_CLAVE = stringPreferencesKey("user_clave")
private val USER_DIRECCION = stringPreferencesKey("user_direccion")
private val USER_PROMOCIONES = booleanPreferencesKey("user_promociones")
private val USER_TIPO_USUARIO = stringPreferencesKey("user_tipo_usuario")

suspend fun saveUserData(context: Context, user: UsuarioUiState) {
    context.dataStore.edit { preferences ->
        preferences[USER_NOMBRE] = user.nombre
        preferences[USER_APELLIDO] = user.apellido
        preferences[USER_NICKNAME] = user.nickname
        preferences[USER_FECHA_NACIMIENTO] = user.fechaNacimiento
        preferences[USER_CORREO] = user.correo
        preferences[USER_CLAVE] = user.clave
        preferences[USER_DIRECCION] = user.direccion
        preferences[USER_PROMOCIONES] = user.promociones
        preferences[USER_TIPO_USUARIO] = user.tipo_usuario
    }
}

suspend fun getUsuarioUiStateOnce(context: Context): UsuarioUiState? {
    return context.dataStore.data.first().let { prefs ->
        val correo = prefs[USER_CORREO] ?: return@let null

        UsuarioUiState(
            nombre = prefs[USER_NOMBRE] ?: "",
            apellido = prefs[USER_APELLIDO] ?: "",
            nickname = prefs[USER_NICKNAME] ?: "",
            fechaNacimiento = prefs[USER_FECHA_NACIMIENTO] ?: "",
            correo = correo,
            clave = prefs[USER_CLAVE] ?: "",
            direccion = prefs[USER_DIRECCION] ?: "",
            promociones = prefs[USER_PROMOCIONES] ?: false,
            tipo_usuario = prefs[USER_TIPO_USUARIO] ?: ""
        )
    }
}

suspend fun clearLoginInfo(context: Context) {
    context.dataStore.edit { preferences ->
        preferences.clear()
    }
}

suspend fun getTipoUsuarioOnce(context: Context): String? {
    return context.dataStore.data.first().let { prefs ->
        prefs[USER_TIPO_USUARIO]
    }
}