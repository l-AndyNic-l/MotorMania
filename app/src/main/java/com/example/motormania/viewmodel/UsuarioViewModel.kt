package com.example.motormania.viewmodel

import android.app.Application
import androidx.compose.ui.text.toUpperCase
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.guia_22.model.UsuarioErrores
import com.example.guia_22.model.UsuarioUiState
import com.example.motormania.data.local.AppDataBase
import com.example.motormania.model.ProductoUiState
import com.example.motormania.repository.ProductoRepository
import com.example.motormania.repository.UsuarioRepository
import com.example.motormania.sesion.getUsuarioUiStateOnce
import com.example.motormania.sesion.saveUserData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class UsuarioViewModel(app: Application): AndroidViewModel(app) {

    private val dao = AppDataBase.getDataBase(app).usuarioDao()
    private val _estado = MutableStateFlow(UsuarioUiState())
    val estado: StateFlow<UsuarioUiState> = _estado

    private val _usuarios = MutableStateFlow<List<UsuarioUiState>>(emptyList())
    val usuarios: StateFlow<List<UsuarioUiState>> = _usuarios

    fun onNombreChange(valor: String) {
        _estado.update {
            it.copy(
                nombre = valor,
                errores = it.errores.copy(nombre = null)
            )
        }
    }

    fun onApellidoChange(valor: String) {
        _estado.update {
            it.copy(
                apellido = valor,
                errores = it.errores.copy(apellido = null)
            )
        }
    }

    fun onNicknameChange(valor: String) {
        _estado.update {
            it.copy(
                nickname = valor,
                errores = it.errores.copy(nickname = null)
            )
        }
    }

    fun onFechaNacimientoChange(valor: String) {
        _estado.update {
            it.copy(
                fechaNacimiento = valor,
                errores = it.errores.copy(fechaNacimiento = null)
            )
        }
    }

    fun onCorreoChange(valor: String) {
        _estado.update {
            it.copy(
                correo = valor,
                errores = it.errores.copy(correo = null)
            )
        }
    }

    fun onClaveChange(valor: String) {
        _estado.update {
            it.copy(
                clave = valor,
                errores = it.errores.copy(clave = null)
            )
        }
    }

    fun onDireccionChange(valor: String) {
        _estado.update {
            it.copy(
                direccion = valor,
                errores = it.errores.copy(direccion = null)
            )
        }
    }

    fun onPromociones(valor: Boolean) {
        _estado.update {
            it.copy(
                promociones = valor
            )
        }
    }
    fun onTipoUsuarioChange(valor: String) {
        _estado.update {
            it.copy(
                tipo_usuario = valor,
                errores = it.errores.copy(tipo_usuario = null)
            )
        }
    }


    fun onUpdateGuardadoExitoso(valor: Boolean) {
        _estado.update {
            it.copy(
                guardadoExitosamente = valor,
            )

        }
    }

    fun validarFormulario(): Boolean {
        val estadoActual = _estado.value

        val errores = UsuarioErrores(
            nombre = if (estadoActual.nombre.isBlank()) "Campo obligatorio" else null,
            apellido = if (estadoActual.apellido.isBlank()) "Campo obligatorio" else null,
            nickname = if (estadoActual.nickname.length <= 3) "Debe tener al menos 3 caracteres" else null,
            correo = if (!estadoActual.correo.contains("@motormania.com") && !estadoActual.correo.contains("@duocuc.cl") && !estadoActual.correo.contains("@gmail.com")) "Correo inválido" else null,
            fechaNacimiento = if (estadoActual.fechaNacimiento.isBlank()) "Campo obligatorio" else null,
            clave = if (estadoActual.clave.length < 6) "Debe tener al menos 6 caracteres" else null,
            direccion = if (estadoActual.direccion.isBlank()) "Campo obligatorio" else null,
        )

        _estado.update {
            it.copy(
                errores = errores
            )
        }

        val hayErrores = listOfNotNull(
            errores.nombre,
            errores.apellido,
            errores.nickname,
            errores.fechaNacimiento,
            errores.correo,
            errores.clave,
            errores.direccion
        ).isNotEmpty()

        return !hayErrores
    }

    fun limpiarCampos() {
        _estado.update {
            it.copy(
                nombre = "",
                apellido = "",
                nickname = "",
                fechaNacimiento = "",
                correo = "",
                clave = "",
                direccion = "",
                promociones = false,
                tipo_usuario = "CLIENTE"
            )
        }
    }

    fun guardar(onListo: () -> Unit) {
        _estado.update {
            it.copy(
                tipo_usuario = "CLIENTE"
            )
        }

        val a = _estado.value

        viewModelScope.launch {
            try {
                UsuarioRepository(dao).guardar(a)
                saveUserData(getApplication(),a)
                onListo()

            } catch (e: Exception) {
                println("Error de Ejecución: ${e.message}")
            }
        }
    }

    fun actualizarUsuario() {
        val a = _estado.value

        viewModelScope.launch {
            try {
                UsuarioRepository(dao).actualizar(a)
                saveUserData(getApplication(),a)
                onUpdateGuardadoExitoso(true)

            } catch (e: Exception) {
                println("Error de Ejecución: ${e.message}")
            }
        }
    }

    fun actualizarPerfil() {
        val a = _estado.value

        viewModelScope.launch {
            try {
                UsuarioRepository(dao).actualizar(a)
                onUpdateGuardadoExitoso(true)

            } catch (e: Exception) {
                println("Error de Ejecución: ${e.message}")
            }
        }
    }


    fun obtenerUsuarios() {
        viewModelScope.launch {
            try {
                _usuarios.value = UsuarioRepository(dao).obtenerTodos()

            } catch (e: Exception) {
                println("Error al obtener usuarios: ${e.message}")
            }
        }
    }

    fun obtenerUsuario(correo: String) {
        viewModelScope.launch {
            try {
                val usuario = UsuarioRepository(dao).obtenerPorCorreo(correo)

                if (usuario != null) {
                    _estado.value = usuario.copy()

                } else {
                    println("Usuario ${correo} no encontrado")
                }

            } catch (e: Exception) {
                println("Error al obtener usuario: ${e.message}")
            }
        }
    }

    fun eliminar(correo: String) {
        viewModelScope.launch {
            try {
                UsuarioRepository(dao).eliminar(correo)
                obtenerUsuarios()

            } catch (e: Exception) {
                println("Error al eliminar usuario: ${e.message}")
            }
        }
    }

    fun cargarDesdeSesion() {
        viewModelScope.launch {
            val estadoSesion = getUsuarioUiStateOnce(getApplication())
            if (estadoSesion != null) {
                _estado.update {
                    it.copy(
                        nombre = estadoSesion.nombre,
                        apellido = estadoSesion.apellido,
                        nickname = estadoSesion.nickname,
                        fechaNacimiento = estadoSesion.fechaNacimiento,
                        correo = estadoSesion.correo,
                        clave = estadoSesion.clave,
                        direccion = estadoSesion.direccion,
                        promociones = estadoSesion.promociones,
                        tipo_usuario = estadoSesion.tipo_usuario
                    )
                }
            }
        }
    }
}