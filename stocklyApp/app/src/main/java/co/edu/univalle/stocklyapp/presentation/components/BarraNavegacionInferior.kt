package co.edu.univalle.stocklyapp.presentation.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import co.edu.univalle.stocklyapp.presentation.navigation.Routes
import co.edu.univalle.stocklyapp.presentation.theme.ColoresApp

enum class DestinoInferior(val ruta: String, val etiqueta: String, val icono: ImageVector) {
    INICIO(Routes.INICIO, "Inicio", Icons.Default.Home),
    INVENTARIO(Routes.INVENTARIO, "Inventario", Icons.Default.Inventory2),
    MOVIMIENTOS(Routes.MOVIMIENTOS, "Movimientos", Icons.Default.SwapHoriz),
    AJUSTES(Routes.AJUSTES, "Ajustes", Icons.Default.Settings)
}

@Composable
fun BarraNavegacionInferior(
    rutaActual: String,
    onNavegar: (String) -> Unit
) {
    NavigationBar {
        DestinoInferior.entries.forEach { destino ->
            NavigationBarItem(
                selected = destino.ruta == rutaActual,
                onClick = { onNavegar(destino.ruta) },
                icon = { Icon(destino.icono, contentDescription = destino.etiqueta) },
                label = { Text(destino.etiqueta) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = ColoresApp.AzulEnlace,
                    selectedTextColor = ColoresApp.AzulEnlace,
                    indicatorColor = ColoresApp.AzulClaro,
                    unselectedIconColor = ColoresApp.TextoSecundario,
                    unselectedTextColor = ColoresApp.TextoSecundario
                )
            )
        }
    }
}
