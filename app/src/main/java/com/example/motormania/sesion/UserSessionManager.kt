package com.example.motormania.sesion

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import com.example.motormania.model.UsuarioUiState
import kotlinx.coroutines.flow.first

private object UserPrefsKeys {
    val NOMBRE by lazy { stringPreferencesKey("user_nombre") }
    val APELLIDO by lazy { stringPreferencesKey("user_apellido") }
    val NICKNAME by lazy { stringPreferencesKey("user_nickname") }
    val FECHA_NACIMIENTO by lazy { stringPreferencesKey("user_fecha_nacimiento") }
    val CORREO by lazy { stringPreferencesKey("user_correo") }
    val CLAVE by lazy { stringPreferencesKey("user_clave") }
    val DIRECCION by lazy { stringPreferencesKey("user_direccion") }
    val PROMOCIONES by lazy { booleanPreferencesKey("user_promociones") }
    val TIPO_USUARIO by lazy { stringPreferencesKey("user_tipo_usuario") }
}

suspend fun saveUserData(context: Context, user: UsuarioUiState) {
    context.dataStore.edit { preferences ->
        preferences[UserPrefsKeys.NOMBRE] = user.nombre
        preferences[UserPrefsKeys.APELLIDO] = user.apellido
        preferences[UserPrefsKeys.NICKNAME] = user.nickname
        preferences[UserPrefsKeys.FECHA_NACIMIENTO] = user.fechaNacimiento
        preferences[UserPrefsKeys.CORREO] = user.correo
        preferences[UserPrefsKeys.CLAVE] = user.clave
        preferences[UserPrefsKeys.DIRECCION] = user.direccion
        preferences[UserPrefsKeys.PROMOCIONES] = user.promociones
        preferences[UserPrefsKeys.TIPO_USUARIO] = user.tipo_usuario
    }
}

suspend fun getUsuarioUiStateOnce(context: Context): UsuarioUiState? {
    return context.dataStore.data.first().let { prefs ->
        val correo = prefs[UserPrefsKeys.CORREO] ?: return@let null
        UsuarioUiState(
            nombre = prefs[UserPrefsKeys.NOMBRE] ?: "",
            apellido = prefs[UserPrefsKeys.APELLIDO] ?: "",
            nickname = prefs[UserPrefsKeys.NICKNAME] ?: "",
            fechaNacimiento = prefs[UserPrefsKeys.FECHA_NACIMIENTO] ?: "",
            correo = correo,
            clave = prefs[UserPrefsKeys.CLAVE] ?: "",
            direccion = prefs[UserPrefsKeys.DIRECCION] ?: "",
            promociones = prefs[UserPrefsKeys.PROMOCIONES] ?: false,
            tipo_usuario = prefs[UserPrefsKeys.TIPO_USUARIO] ?: ""
        )
    }
}

suspend fun clearLoginInfo(context: Context) {
    context.dataStore.edit { it.clear() }
}

suspend fun getTipoUsuarioOnce(context: Context): String? {
    return context.dataStore.data.first().let { prefs ->
        prefs[UserPrefsKeys.TIPO_USUARIO]
    }
}