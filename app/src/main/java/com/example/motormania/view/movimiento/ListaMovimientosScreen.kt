package com.example.motormania.view.movimiento

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddBox
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.motormania.sesion.getTipoUsuarioOnce
import com.example.motormania.viewmodel.ConsumoViewModel
import com.example.motormania.viewmodel.ReposicionViewModel
import com.example.motormania.viewmodel.VentaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListaMovimientosScreen(
    navController: NavController,
    viewModelVentas: VentaViewModel,
    viewModelReposiciones: ReposicionViewModel,
    viewModelConsumos: ConsumoViewModel
) {
    val ventas by viewModelVentas.ventas.collectAsState()
    val reposiciones by viewModelReposiciones.reposiciones.collectAsState()
    val consumos by viewModelConsumos.consumos.collectAsState()

    val context = LocalContext.current

    var tipoUsuario by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        viewModelVentas.obtenerVentas()
        viewModelReposiciones.obtenerReposiciones()
        viewModelConsumos.obtenerConsumos()
        tipoUsuario = getTipoUsuarioOnce(context)
    }

    val esAdmin = tipoUsuario == "ADMIN"
    val esModerador = tipoUsuario == "MODERADOR"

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
                    selected = true,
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
                        selected = false,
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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(vertical = 16.dp)
        ) {
            item {
                Text(
                    text = "Ventas",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            items(ventas) { venta ->
                VentaCard(venta)
            }

            item {
                SpacerSection()
                Text(
                    text = "Reposiciones",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            items(reposiciones) { reposicion ->
                ReposicionCard(reposicion)
            }

            item {
                SpacerSection()
                Text(
                    text = "Consumos",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            items(consumos) { consumo ->
                ConsumoCard(consumo)
            }
        }
    }
}

@Composable
private fun SpacerSection() {
    Box(modifier = Modifier.padding(top = 12.dp))
}