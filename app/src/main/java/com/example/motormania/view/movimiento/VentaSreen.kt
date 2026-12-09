package com.example.motormania.view.movimiento

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.motormania.sesion.getTipoUsuarioOnce
import com.example.motormania.viewmodel.ProductoViewModel
import com.example.motormania.viewmodel.VentaViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VentaScreen (
    navController: NavController,
    viewModel: VentaViewModel,
    productoViewModel: ProductoViewModel
) {
    val estado by viewModel.estado.collectAsState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var tipoUsuario by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        tipoUsuario = getTipoUsuarioOnce(context)
        if (tipoUsuario == "ADMIN" || tipoUsuario == "MODERADOR") {
            productoViewModel.obtenerProductos()
        }
    }

    val esAdmin = tipoUsuario == "ADMIN"
    val esModerador = tipoUsuario == "MODERADOR"
    val tieneAcceso = esAdmin || esModerador

    if (tipoUsuario != null && !tieneAcceso) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "No tienes permiso para acceder a esta pantalla",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.height(16.dp))

                Button(
                    onClick = {
                        navController.navigate("inicio") {
                            popUpTo("inicio") { inclusive = true }
                            launchSingleTop = true
                        }
                    }
                ) {
                    Text("Volver al inicio")
                }
            }
        }
        return
    }

    if (tipoUsuario == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                navigationIcon = {
                    IconButton(
                        onClick = {
                            navController.navigate("inicio") {
                                popUpTo("inicio") { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Inicio"
                        )
                    }
                },

                title = {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "MotorMania - Movimientos")
                    }
                },

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),

                actions = {
                    IconButton(
                        onClick = {
                            navController.navigate("inicio-sesion") {
                                popUpTo(navController.graph.id) { inclusive = true }
                                launchSingleTop = true
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Cerrar sesión"
                        )
                    }
                }
            )
        },

        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = false,
                    onClick = { navController.navigate("lista-movimientos") },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = "Movimientos"
                        )
                    },
                    label = { Text("Movimientos") }
                )

                if (esAdmin || esModerador) {
                    NavigationBarItem(
                        selected = true,
                        onClick = { navController.navigate("registrar-movimiento") },
                        icon = { Icon(Icons.Default.AddBox, contentDescription = "Agregar") },
                        label = { Text("Agregar") }
                    )
                }

                if (esAdmin) {
                    NavigationBarItem(
                        selected = false,
                        onClick = { navController.navigate("lista-movimientos-editar") },
                        icon = { Icon(Icons.Default.Edit, contentDescription = "Editar") },
                        label = { Text("Editar") }
                    )
                }
            }
        }

    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Text(
                text = "Registro Venta",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp, bottom = 24.dp)
            )

            OutlinedTextField(
                value = estado.codigo,
                onValueChange = viewModel::onCodigoChange,
                label = { Text(text = "Código (ej: 123):") },
                isError = estado.errores.codigo != null,
                supportingText = {
                    estado.errores.codigo?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.usuario,
                onValueChange = viewModel::onUsuarioChange,
                label = { Text(text = "Usuario (ej: 123):") },
                isError = estado.errores.usuario != null,
                supportingText = {
                    estado.errores.usuario?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.boleta,
                onValueChange = viewModel::onBoletaChange,
                label = { Text(text = "Boleta (ej: 123):") },
                isError = estado.errores.boleta != null,
                supportingText = {
                    estado.errores.boleta?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.producto,
                onValueChange = viewModel::onProductoChange,
                label = { Text(text = "Producto (ej: 123):") },
                isError = estado.errores.producto != null,
                supportingText = {
                    estado.errores.producto?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.cantidad,
                onValueChange = viewModel::onCantidadChange,
                label = { Text(text = "Cantidad:") },
                isError = estado.errores.cantidad != null,
                supportingText = {
                    estado.errores.cantidad?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = estado.estado,
                onValueChange = viewModel::onEstadoChange,
                label = { Text(text = "Estado:") },
                isError = estado.errores.estado != null,
                supportingText = {
                    estado.errores.estado?.let {
                        Text(it, color = MaterialTheme.colorScheme.error)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    scope.launch {
                        if (viewModel.validarFormulario()) {
                            viewModel.calcularTotal()
                            viewModel.guardar()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Text(text = "Crear Venta")
            }

            if (estado.guardadoExitosamente) {
                AlertDialog(
                    onDismissRequest = {
                        viewModel.onUpdateGuardadoExitoso(false)
                    },
                    title = {
                        Text("¡Venta guardada!")
                    },
                    text = {
                        Text("La venta se ha guardado exitosamente.")
                    },
                    confirmButton = {
                        TextButton(
                            onClick = {
                                viewModel.onUpdateGuardadoExitoso(false)
                                navController.navigate("lista-movimientos")
                                viewModel.limpiarCampos()
                            }
                        ) {
                            Text("Aceptar")
                        }
                    }
                )
            }
        }
    }
}