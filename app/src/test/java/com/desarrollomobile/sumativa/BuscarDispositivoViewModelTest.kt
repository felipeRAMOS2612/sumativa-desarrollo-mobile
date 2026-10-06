package com.desarrollomobile.sumativa

import com.desarrollomobile.sumativa.data.Resultado
import com.desarrollomobile.sumativa.data.service.Coordenadas
import com.desarrollomobile.sumativa.data.service.DispositivoService
import com.desarrollomobile.sumativa.data.service.UbicacionService
import com.desarrollomobile.sumativa.model.Dispositivo
import com.desarrollomobile.sumativa.viewmodel.BuscarDispositivoViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.stub
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever

/**
 * Pruebas unitarias de la view BuscarDispositivo. Comprueban que la geolocalización
 * solo se consulte con el permiso concedido y que la posición obtenida se persista
 * en Firebase asociada al usuario autenticado.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class BuscarDispositivoViewModelTest {

    @get:Rule
    val reglaDispatcher = ReglaDispatcherPrincipal()

    private val ubicaciones: UbicacionService = mock()
    private val dispositivos: DispositivoService = mock()

    private val uid = "uid-001"

    private fun crearViewModel(registrados: List<Dispositivo> = emptyList()): BuscarDispositivoViewModel {
        dispositivos.stub {
            onBlocking { listar(uid) }.thenReturn(Resultado.Exito(registrados))
        }
        return BuscarDispositivoViewModel(uid, ubicaciones, dispositivos)
    }

    @Test
    fun buscarYRegistrar_sinPermisoDeUbicacion_noConsultaLaPosicion() = runTest {
        whenever(ubicaciones.tienePermisoDeUbicacion()).thenReturn(false)
        val viewModel = crearViewModel()

        viewModel.buscarYRegistrar()

        assertEquals(
            "Concede el permiso de ubicación para buscar tu dispositivo",
            viewModel.estado.value.mensajeError
        )
        verify(ubicaciones, never()).ubicacionActual()
        verify(dispositivos, never()).registrar(any())
    }

    @Test
    fun buscarYRegistrar_conPermiso_persisteLaUbicacionObtenida() = runTest {
        whenever(ubicaciones.tienePermisoDeUbicacion()).thenReturn(true)
        ubicaciones.stub {
            onBlocking { ubicacionActual() }
                .thenReturn(Resultado.Exito(Coordenadas(-33.4489, -70.6693, 12.5f)))
        }
        val esperado = Dispositivo(
            id = "disp-1",
            uidUsuario = uid,
            nombre = "Mi teléfono",
            latitud = -33.4489,
            longitud = -70.6693,
            precisionMetros = 12.5f,
            fechaRegistro = 1_700_000_000_000
        )
        dispositivos.stub {
            onBlocking { registrar(any()) }.thenReturn(Resultado.Exito(esperado))
        }
        val viewModel = crearViewModel()
        viewModel.onNombreCambia("Mi teléfono")

        viewModel.buscarYRegistrar()

        val capturado = argumentCaptor<Dispositivo>()
        verify(dispositivos).registrar(capturado.capture())
        assertEquals(-33.4489, capturado.firstValue.latitud, 0.00001)
        assertEquals(-70.6693, capturado.firstValue.longitud, 0.00001)
        assertEquals(uid, capturado.firstValue.uidUsuario)
        assertEquals("Mi teléfono", capturado.firstValue.nombre)

        val estado = viewModel.estado.value
        assertTrue(estado.ubicaciones.contains(esperado))
        assertEquals("Ubicación registrada correctamente", estado.mensajeExito)
    }

    @Test
    fun buscarYRegistrar_cuandoFallaLaGeolocalizacion_informaElErrorYNoPersiste() = runTest {
        whenever(ubicaciones.tienePermisoDeUbicacion()).thenReturn(true)
        ubicaciones.stub {
            onBlocking { ubicacionActual() }
                .thenReturn(Resultado.Error("No se pudo obtener la ubicación. Revisa el GPS del dispositivo."))
        }
        val viewModel = crearViewModel()

        viewModel.buscarYRegistrar()

        assertEquals(
            "No se pudo obtener la ubicación. Revisa el GPS del dispositivo.",
            viewModel.estado.value.mensajeError
        )
        verify(dispositivos, never()).registrar(any())
    }

    @Test
    fun buscarYRegistrar_sinNombre_usaElNombrePorDefecto() = runTest {
        whenever(ubicaciones.tienePermisoDeUbicacion()).thenReturn(true)
        ubicaciones.stub {
            onBlocking { ubicacionActual() }
                .thenReturn(Resultado.Exito(Coordenadas(1.0, 2.0, 5f)))
        }
        dispositivos.stub {
            onBlocking { registrar(any()) }.thenReturn(Resultado.Exito(Dispositivo(id = "d")))
        }
        val viewModel = crearViewModel()

        viewModel.buscarYRegistrar()

        val capturado = argumentCaptor<Dispositivo>()
        verify(dispositivos).registrar(capturado.capture())
        assertEquals(BuscarDispositivoViewModel.NOMBRE_POR_DEFECTO, capturado.firstValue.nombre)
    }

    @Test
    fun eliminar_quitaLaUbicacionDeLaLista() = runTest {
        val registrado = Dispositivo(id = "disp-1", uidUsuario = uid, nombre = "Mi teléfono")
        dispositivos.stub {
            onBlocking { eliminar(uid, registrado.id) }.thenReturn(Resultado.Exito(Unit))
        }
        val viewModel = crearViewModel(registrados = listOf(registrado))
        viewModel.cargarUbicaciones()
        assertEquals(1, viewModel.estado.value.ubicaciones.size)

        viewModel.eliminar(registrado)

        assertTrue(viewModel.estado.value.ubicaciones.isEmpty())
    }
}
