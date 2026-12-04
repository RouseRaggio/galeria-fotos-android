package co.edu.iub.galeriaapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import co.edu.iub.galeriaapp.ui.screens.CompartirScreen
import co.edu.iub.galeriaapp.ui.screens.DetalleFotoScreen
import co.edu.iub.galeriaapp.ui.screens.EditarFotoScreen
import co.edu.iub.galeriaapp.ui.screens.FotosScreen
import co.edu.iub.galeriaapp.viewModel.CompartirViewModel
import co.edu.iub.galeriaapp.viewModel.GaleriaViewModel

@Composable
fun AppNavigation(
    galeriaViewModel: GaleriaViewModel,
    compartirViewModel: CompartirViewModel
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "fotos"
    ) {
        composable("fotos") {
            FotosScreen(
                viewModel = galeriaViewModel,
                onAbrirFoto = { id ->
                    galeriaViewModel.limpiarMensaje()
                    galeriaViewModel.cargarDetalle(id)
                    navController.navigate("detalle/$id")
                }
            )
        }

        // El id de la foto (id de MediaStore) viaja en la ruta
        composable(
            route = "detalle/{fotoId}",
            arguments = listOf(navArgument("fotoId") { type = NavType.LongType })
        ) {
            DetalleFotoScreen(
                viewModel = galeriaViewModel,
                onBack = { navController.popBackStack() },
                onCompartir = { id ->
                    compartirViewModel.iniciar()
                    navController.navigate("compartir/$id")
                },
                onEditar = {
                    galeriaViewModel.iniciarEdicion()
                    val id = galeriaViewModel.uiState.fotoDetalle?.id
                    if (id != null) navController.navigate("editar/$id")
                }
            )
        }

        composable(
            route = "compartir/{fotoId}",
            arguments = listOf(navArgument("fotoId") { type = NavType.LongType })
        ) { backStackEntry ->
            val fotoId = backStackEntry.arguments?.getLong("fotoId") ?: 0L
            CompartirScreen(
                galeriaViewModel = galeriaViewModel,
                compartirViewModel = compartirViewModel,
                fotoId = fotoId,
                onCerrar = { navController.popBackStack() }
            )
        }

        composable(
            route = "editar/{fotoId}",
            arguments = listOf(navArgument("fotoId") { type = NavType.LongType })
        ) {
            EditarFotoScreen(
                viewModel = galeriaViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
