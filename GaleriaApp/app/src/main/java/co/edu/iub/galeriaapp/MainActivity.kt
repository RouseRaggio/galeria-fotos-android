package co.edu.iub.galeriaapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import co.edu.iub.galeriaapp.navigation.AppNavigation
import co.edu.iub.galeriaapp.ui.permisos.accesoGaleria
import co.edu.iub.galeriaapp.ui.theme.GaleriaAppTheme
import co.edu.iub.galeriaapp.viewModel.CompartirViewModel
import co.edu.iub.galeriaapp.viewModel.GaleriaViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // Hilt crea el ViewModel con sus casos de uso; vive mientras viva la Activity
    private val galeriaViewModel: GaleriaViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            GaleriaAppTheme {
                val compartirViewModel: CompartirViewModel = hiltViewModel()
                AppNavigation(
                    galeriaViewModel = galeriaViewModel,
                    compartirViewModel = compartirViewModel
                )
            }
        }
    }

    // Cada vez que la app vuelve al frente se revisa el permiso: el usuario pudo cambiarlo en
    // Ajustes, o pudo tomar o borrar fotos con otra app mientras tanto
    override fun onResume() {
        super.onResume()
        galeriaViewModel.revisarPermiso(accesoGaleria(this))
    }
}
