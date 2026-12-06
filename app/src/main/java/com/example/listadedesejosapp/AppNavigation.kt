package com.example.listadedesejosapp

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import kotlinx.coroutines.launch

private val TemaClaro = lightColorScheme(
    primary = Color(0xFF9C2758),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFD9E3),
    onPrimaryContainer = Color(0xFF3E001E),
    surfaceVariant = Color(0xFFF3E4E8)
)

private val TemaEscuro = darkColorScheme(
    primary = Color(0xFFFFB0C9),
    onPrimary = Color(0xFF5E1133),
    primaryContainer = Color(0xFF7B1D45),
    onPrimaryContainer = Color(0xFFFFD9E3),
    surfaceVariant = Color(0xFF3A2D31)
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val context = LocalContext.current
    val escopo = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val sistemaEscuro = isSystemInDarkTheme()

    val isDarkTheme by remember {
        lerModoEscuro(context, sistemaEscuro)
    }.collectAsState(initial = sistemaEscuro)

    val dao = remember { AppDatabase.getDatabase(context).desejoDao() }
    val listaDesejos by remember {
        dao.listarTodos()
    }.collectAsState(initial = emptyList())

    MaterialTheme(
        colorScheme = if (isDarkTheme) TemaEscuro else TemaClaro
    ) {
        val navController = rememberNavController()
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val rotaAtual = navBackStackEntry?.destination?.route

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = { Text("Minha Wishlist") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                )
            },
            bottomBar = {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surfaceVariant) {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.List, contentDescription = "Lista") },
                        label = { Text("Desejos") },
                        selected = rotaAtual == "home",
                        onClick = { if (rotaAtual != "home") navController.navigate("home") }
                    )
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
                        label = { Text("Perfil") },
                        selected = rotaAtual == "perfil",
                        onClick = { if (rotaAtual != "perfil") navController.navigate("perfil") }
                    )
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = "home",
                modifier = Modifier.padding(innerPadding)
            ) {
                composable("home") {
                    WishlistScreen(
                        listaDesejos = listaDesejos,
                        onAdicionarItem = { novoItem ->
                            escopo.launch {
                                dao.inserir(novoItem)
                                snackbarHostState.showSnackbar("Desejo salvo na lista!")
                            }
                        },
                        onNavigateToDetails = { itemId ->
                            navController.navigate("detalhes/$itemId")
                        },
                        onToggleComprado = { item ->
                            escopo.launch {
                                dao.atualizar(item.copy(isComprado = !item.isComprado))
                            }
                        },
                        onApagarItem = { item ->
                            escopo.launch {
                                dao.apagar(item)
                                val resultado = snackbarHostState.showSnackbar(
                                    message = "\"${item.nome}\" removido",
                                    actionLabel = "Desfazer",
                                    duration = SnackbarDuration.Short
                                )
                                if (resultado == SnackbarResult.ActionPerformed) {
                                    dao.inserir(item)
                                }
                            }
                        }
                    )
                }
                composable("detalhes/{itemId}") { backStackEntry ->
                    val itemId = backStackEntry.arguments?.getString("itemId")?.toIntOrNull()
                    val item = listaDesejos.find { it.id == itemId }

                    if (item != null) {
                        DetalhesScreen(
                            itemNome = item.nome,
                            itemPreco = item.preco,
                            itemLink = item.link,
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
                composable("perfil") {
                    val totalComprados = listaDesejos.count { it.isComprado }
                    PerfilScreen(
                        totalDesejos = listaDesejos.size,
                        totalComprados = totalComprados,
                        isDarkTheme = isDarkTheme,
                        onThemeChange = { novoValor ->
                            escopo.launch { salvarModoEscuro(context, novoValor) }
                        }
                    )
                }
            }
        }
    }
}