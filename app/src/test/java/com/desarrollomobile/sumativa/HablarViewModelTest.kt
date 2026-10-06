package com.desarrollomobile.sumativa

import com.desarrollomobile.sumativa.data.FraseRepository
import com.desarrollomobile.sumativa.data.Resultado
import com.desarrollomobile.sumativa.data.service.FraseService
import com.desarrollomobile.sumativa.data.service.MensajeService
import com.desarrollomobile.sumativa.model.FraseRapida
import com.desarrollomobile.sumativa.model.Mensaje
import com.desarrollomobile.sumativa.viewmodel.HablarViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.stub
import org.mockito.kotlin.verify

/**
 * Pruebas unitarias de la view Hablar. La síntesis de voz pertenece a la capa de
 * interfaz; aquí se verifica la lógica que la alimenta: catálogo de frases, filtrado
 * por categoría y registro del historial de lo que se reprodujo.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HablarViewModelTest {

    @get:Rule
    val reglaDispatcher = ReglaDispatcherPrincipal()

    private val frases: FraseService = mock()
    private val mensajes: MensajeService = mock()

    private val uid = "uid-001"

    private val catalogo = listOf(
        FraseRapida("f01", "Hola, tengo discapacidad auditiva", "Presentación"),
        FraseRapida("f04", "Necesito ayuda, por favor", "Emergencia"),
        FraseRapida("f05", "Llama a una ambulancia", "Emergencia")
    )

    private fun crearViewModel(): HablarViewModel {
        frases.stub { onBlocking { listar() }.thenReturn(Resultado.Exito(catalogo)) }
        return HablarViewModel(uid, frases, mensajes)
    }

    @Test
    fun cargarFrases_exponeElCatalogoYSusCategorias() = runTest {
        val viewModel = crearViewModel()

        viewModel.cargarFrases()

        val estado = viewModel.estado.value
        assertEquals(catalogo, estado.frases)
        assertEquals(FraseRepository.CATEGORIA_TODAS, estado.categorias.first())
        assertTrue(estado.categorias.containsAll(listOf("Emergencia", "Presentación")))
    }

    @Test
    fun onCategoriaCambia_filtraLasFrasesVisibles() = runTest {
        val viewModel = crearViewModel()
        viewModel.cargarFrases()

        viewModel.onCategoriaCambia("Emergencia")

        val visibles = viewModel.estado.value.frasesVisibles
        assertEquals(2, visibles.size)
        assertTrue(visibles.all { it.categoria == "Emergencia" })
    }

    @Test
    fun cargarFrases_cuandoFirebaseFalla_usaElCatalogoLocalComoRespaldo() = runTest {
        frases.stub { onBlocking { listar() }.thenReturn(Resultado.Error("Sin conexión")) }
        val viewModel = HablarViewModel(uid, frases, mensajes)

        viewModel.cargarFrases()

        assertEquals(FraseRepository.frases, viewModel.estado.value.frases)
        assertEquals("Sin conexión", viewModel.estado.value.mensajeError)
    }

    @Test
    fun seleccionarFrase_dejaElTextoListoParaReproducir() = runTest {
        val viewModel = crearViewModel()
        viewModel.cargarFrases()

        viewModel.seleccionarFrase(catalogo[1])

        assertEquals("Necesito ayuda, por favor", viewModel.estado.value.texto)
    }

    @Test
    fun registrarReproduccion_conTextoVacio_noGuardaHistorial() = runTest {
        val viewModel = crearViewModel()

        viewModel.registrarReproduccion()

        verify(mensajes, never()).crear(any())
    }

    @Test
    fun registrarReproduccion_conTexto_guardaElMensajeEnLaCategoriaHablar() = runTest {
        val guardado = Mensaje(
            id = "msg-1",
            uidUsuario = uid,
            texto = "Necesito ayuda, por favor",
            categoria = HablarViewModel.CATEGORIA_HISTORIAL
        )
        mensajes.stub { onBlocking { crear(any()) }.thenReturn(Resultado.Exito(guardado)) }
        val viewModel = crearViewModel()
        viewModel.cargarFrases()
        viewModel.seleccionarFrase(catalogo[1])

        viewModel.registrarReproduccion()

        verify(mensajes).crear(any())
        assertTrue(viewModel.estado.value.historial.contains(guardado))
    }
}
