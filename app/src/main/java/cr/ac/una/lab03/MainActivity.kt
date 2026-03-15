package cr.ac.una.lab03

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cr.ac.una.lab03.core.di.AppContainer
import cr.ac.una.lab03.ui.theme.LAB03Theme
import cr.ac.una.lab03.presentation.navigation.AppNavGraph

class MainActivity : ComponentActivity() {
    private val container = AppContainer()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            LAB03Theme{ AppNavGraph(container) }
        }
    }
}