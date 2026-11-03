package co.edu.univalle.stocklyapp.presentation.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import co.edu.univalle.stocklyapp.presentation.navigation.Routes
import co.edu.univalle.stocklyapp.presentation.theme.ColoresApp
import co.edu.univalle.stocklyapp.ui.theme.StocklyAppTheme

enum class DestinoInferior(
    val ruta: String,
    val etiqueta: String,
    val icono: ImageVector
) {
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
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        color = ColoresApp.FondoBlanco,
        shadowElevation = 5.dp
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Spacer(modifier = Modifier.weight(1f))

            NavigationBar(
                containerColor = ColoresApp.FondoBlanco,
                tonalElevation = 0.dp
            ) {
                DestinoInferior.entries.forEach { destino ->
                    NavigationBarItem(
                        selected = destino.ruta == rutaActual,
                        onClick = { onNavegar(destino.ruta) },
                        icon = {
                            Icon(
                                imageVector = destino.icono,
                                contentDescription = destino.etiqueta
                            )
                        },
                        label = {
                            Text(destino.etiqueta)
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = ColoresApp.AzulEnlace,
                            selectedTextColor = ColoresApp.AzulEnlace,
                            indicatorColor = ColoresApp.AzulClaro,
                            unselectedIconColor = ColoresApp.VerdeFondo,
                            unselectedTextColor = ColoresApp.VerdeFondoOscuro
                        )
                    )
                }
            }
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "Preview - Barra inferior"
)
@Composable
fun BarraNavegacionInferiorPreview() {
    StocklyAppTheme {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = ColoresApp.FondoBlanco
        ) {
            BarraNavegacionInferior(
                rutaActual = Routes.INICIO,
                onNavegar = {}
            )
        }
    }
}