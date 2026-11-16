package co.edu.univalle.stocklyapp.features.inventario.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import co.edu.univalle.stocklyapp.core.session.SesionManager
import co.edu.univalle.stocklyapp.features.inventario.domain.model.Etiqueta
import co.edu.univalle.stocklyapp.features.inventario.domain.model.Producto
import co.edu.univalle.stocklyapp.features.inventario.domain.model.UnidadMedida
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class InventarioViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(InventarioUiState())
    val uiState: StateFlow<InventarioUiState> = _uiState.asStateFlow()

    init {
        cargarDatos()
    }

    fun cargarDatos() {
        val usuario = SesionManager.usuario.value
        val negocio = usuario?.negocioActual
        if (usuario == null || negocio == null) {
            _uiState.update { it.copy(sinSesion = true, cargando = false) }
            return
        }

        _uiState.update {
            it.copy(
                nombreNegocio = negocio.nombre,
                rolActual = negocio.rol.lowercase(),
                cargando = true
            )
        }

        viewModelScope.launch {
            val etiquetasMock = listOf(
                Etiqueta(1, "Bebidas", "Jugos, refrescos y aguas"),
                Etiqueta(2, "Gaseosas", "Bebidas carbonatadas", idPadre = 1, nombrePadre = "Bebidas"),
                Etiqueta(3, "Comida", "Alimentos preparados y snacks"),
                Etiqueta(4, "Snacks", "Mecato y papas", idPadre = 3, nombrePadre = "Comida"),
                Etiqueta(5, "Lácteos", "Leche, quesos y yogur"),
                Etiqueta(6, "Aseo", "Productos de limpieza")
            )

            val unidadesMock = listOf(
                UnidadMedida(1, "Unidades", "und"),
                UnidadMedida(2, "Cajas", "cj"),
                UnidadMedida(3, "Kilogramos", "kg"),
                UnidadMedida(4, "Litros", "lt")
            )

            val productosMock = listOf(
                Producto(1, negocio.negocioId, "Coca Cola 1.5L", "770123456789", null, etiquetasMock[1], unidadesMock[0], 24f, 10f, 3500.0, 5000.0, "2025-01-10"),
                Producto(2, negocio.negocioId, "Agua Mineral 500ml", "770123456790", null, etiquetasMock[0], unidadesMock[0], 5f, 15f, 1200.0, 2000.0, "2025-01-12"),
                Producto(3, negocio.negocioId, "Papas Margaritas Limón 45g", "770123456791", null, etiquetasMock[3], unidadesMock[0], 8f, 12f, 1800.0, 2500.0, "2025-01-14"),
                Producto(4, negocio.negocioId, "Leche Entera 1L", "770123456792", null, etiquetasMock[4], unidadesMock[3], 30f, 10f, 3200.0, 4200.0, "2025-01-15"),
                Producto(5, negocio.negocioId, "Detergente Multiusos 1Kg", "770123456793", null, etiquetasMock[5], unidadesMock[2], 2f, 5f, 6000.0, 8500.0, "2025-01-16")
            )

            _uiState.update {
                it.copy(
                    cargando = false,
                    etiquetas = etiquetasMock,
                    unidadesMedida = unidadesMock,
                    productos = productosMock
                )
            }
        }
    }

    fun onBusquedaChange(texto: String) {
        _uiState.update { it.copy(busquedaTexto = texto) }
    }

    fun seleccionarEtiqueta(id: Long?) {
        _uiState.update {
            it.copy(etiquetaSeleccionadaId = if (it.etiquetaSeleccionadaId == id) null else id)
        }
    }

    fun toggleSoloBajoStock() {
        _uiState.update { it.copy(soloBajoStock = !it.soloBajoStock) }
    }

    fun abrirCrearProducto() {
        _uiState.update { it.copy(dialogo = DialogoInventario.CrearProducto) }
    }

    fun abrirEditarProducto(producto: Producto) {
        _uiState.update { it.copy(dialogo = DialogoInventario.EditarProducto(producto)) }
    }

    fun abrirGestionarEtiquetas() {
        _uiState.update { it.copy(dialogo = DialogoInventario.GestionarEtiquetas) }
    }

    fun abrirReabastecerRapido(producto: Producto) {
        _uiState.update { it.copy(dialogo = DialogoInventario.ReabastecerRapido(producto)) }
    }

    fun abrirVentaRapida(producto: Producto) {
        _uiState.update { it.copy(dialogo = DialogoInventario.VentaRapida(producto)) }
    }

    fun cerrarDialogo() {
        _uiState.update { it.copy(dialogo = null) }
    }

    fun guardarProducto(
        id: Long?,
        nombre: String,
        codigoBarras: String,
        etiquetaId: Long?,
        unidadId: Long,
        cantidadMinima: Float,
        costo: Double,
        precio: Double,
        cantidadInicial: Float
    ) {
        if (nombre.isBlank()) {
            _uiState.update { it.copy(mensaje = "El nombre del producto no puede estar vacío") }
            return
        }

        val state = _uiState.value
        val etiquetaObj = state.etiquetas.firstOrNull { it.id == etiquetaId }
        val unidadObj = state.unidadesMedida.firstOrNull { it.id == unidadId } ?: state.unidadesMedida.first()

        val actual = state.productos.toMutableList()
        if (id == null) {
            val nuevo = Producto(
                id = (actual.maxOfOrNull { it.id } ?: 0) + 1,
                negocioId = 1,
                nombre = nombre.trim(),
                codigoBarras = codigoBarras.ifBlank { null },
                imagenUrl = null,
                etiqueta = etiquetaObj,
                unidadMedida = unidadObj,
                cantidadDisponible = cantidadInicial,
                cantidadMinima = cantidadMinima,
                costoActual = costo,
                precioVenta = precio,
                fechaIngreso = "2025-02-01"
            )
            actual.add(0, nuevo)
            _uiState.update { it.copy(productos = actual, dialogo = null, mensaje = "Producto registrado con éxito") }
        } else {
            val idx = actual.indexOfFirst { it.id == id }
            if (idx != -1) {
                val editado = actual[idx].copy(
                    nombre = nombre.trim(),
                    codigoBarras = codigoBarras.ifBlank { null },
                    etiqueta = etiquetaObj,
                    unidadMedida = unidadObj,
                    cantidadMinima = cantidadMinima,
                    costoActual = costo,
                    precioVenta = precio
                )
                actual[idx] = editado
                _uiState.update { it.copy(productos = actual, dialogo = null, mensaje = "Producto actualizado") }
            }
        }
    }

    fun procesarReabastecimientoRapido(productoId: Long, cantidadAumentar: Float, costoNuevo: Double) {
        if (cantidadAumentar <= 0) {
            _uiState.update { it.copy(mensaje = "Ingresa una cantidad mayor a 0") }
            return
        }
        val lista = _uiState.value.productos.map { p ->
            if (p.id == productoId) {
                p.copy(
                    cantidadDisponible = p.cantidadDisponible + cantidadAumentar,
                    costoActual = if (costoNuevo > 0) costoNuevo else p.costoActual
                )
            } else p
        }
        _uiState.update {
            it.copy(
                productos = lista,
                dialogo = null,
                mensaje = "Reabastecimiento registrado. Nuevo stock cargado."
            )
        }
    }

    fun procesarVentaRapida(productoId: Long, cantidadVender: Float) {
        val prod = _uiState.value.productos.firstOrNull { it.id == productoId } ?: return
        if (cantidadVender <= 0) {
            _uiState.update { it.copy(mensaje = "La cantidad debe ser mayor a 0") }
            return
        }
        if (cantidadVender > prod.cantidadDisponible) {
            _uiState.update { it.copy(mensaje = "No hay suficiente stock. Disponible: ${prod.cantidadDisponible}") }
            return
        }
        val lista = _uiState.value.productos.map { p ->
            if (p.id == productoId) {
                p.copy(cantidadDisponible = p.cantidadDisponible - cantidadVender)
            } else p
        }
        _uiState.update {
            it.copy(
                productos = lista,
                dialogo = null,
                mensaje = "Venta registrada con éxito. Stock descontado."
            )
        }
    }

    fun crearEtiqueta(nombre: String, descripcion: String, idPadre: Long?) {
        if (nombre.isBlank()) return
        val lista = _uiState.value.etiquetas.toMutableList()
        val padreNombre = lista.firstOrNull { it.id == idPadre }?.nombre
        val nueva = Etiqueta(
            id = (lista.maxOfOrNull { it.id } ?: 0) + 1,
            nombre = nombre.trim(),
            descripcion = descripcion.ifBlank { null },
            idPadre = idPadre,
            nombrePadre = padreNombre
        )
        lista.add(nueva)
        _uiState.update { it.copy(etiquetas = lista, mensaje = "Etiqueta '${nombre}' creada") }
    }

    fun mensajeMostrado() {
        _uiState.update { it.copy(mensaje = null) }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { InventarioViewModel() }
        }
    }
}
