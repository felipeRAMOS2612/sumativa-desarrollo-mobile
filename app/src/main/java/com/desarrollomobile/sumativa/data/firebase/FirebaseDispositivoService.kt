package com.desarrollomobile.sumativa.data.firebase

import com.desarrollomobile.sumativa.data.Resultado
import com.desarrollomobile.sumativa.data.service.DispositivoService
import com.desarrollomobile.sumativa.model.Dispositivo
import com.google.firebase.database.DatabaseReference
import kotlinx.coroutines.tasks.await

/**
 * CRUD de las ubicaciones registradas por la view BuscarDispositivo sobre el nodo
 * `/dispositivos/{uid}`.
 */
class FirebaseDispositivoService(
    private val referenciaPorUsuario: (String) -> DatabaseReference = FirebaseReferencias::dispositivosDe
) : DispositivoService {

    override suspend fun registrar(dispositivo: Dispositivo): Resultado<Dispositivo> = try {
        val nodo = referenciaPorUsuario(dispositivo.uidUsuario).push()
        val registrado = dispositivo.copy(
            id = nodo.key.orEmpty(),
            fechaRegistro = if (dispositivo.fechaRegistro == 0L) {
                System.currentTimeMillis()
            } else {
                dispositivo.fechaRegistro
            }
        )
        nodo.setValue(registrado).await()
        Resultado.Exito(registrado)
    } catch (error: Exception) {
        Resultado.Error(error.message ?: "Error al registrar la ubicación del dispositivo", error)
    }

    override suspend fun listar(uidUsuario: String): Resultado<List<Dispositivo>> = try {
        val snapshot = referenciaPorUsuario(uidUsuario).get().await()
        val dispositivos = snapshot.children
            .mapNotNull { it.getValue(Dispositivo::class.java) }
            .sortedByDescending { it.fechaRegistro }
        Resultado.Exito(dispositivos)
    } catch (error: Exception) {
        Resultado.Error(error.message ?: "Error al listar los dispositivos", error)
    }

    override suspend fun actualizar(dispositivo: Dispositivo): Resultado<Unit> = try {
        val campos = mapOf(
            "nombre" to dispositivo.nombre,
            "latitud" to dispositivo.latitud,
            "longitud" to dispositivo.longitud,
            "precisionMetros" to dispositivo.precisionMetros,
            "fechaRegistro" to dispositivo.fechaRegistro
        )
        referenciaPorUsuario(dispositivo.uidUsuario)
            .child(dispositivo.id)
            .updateChildren(campos)
            .await()
        Resultado.Exito(Unit)
    } catch (error: Exception) {
        Resultado.Error(error.message ?: "Error al actualizar el dispositivo", error)
    }

    override suspend fun eliminar(uidUsuario: String, idDispositivo: String): Resultado<Unit> = try {
        referenciaPorUsuario(uidUsuario).child(idDispositivo).removeValue().await()
        Resultado.Exito(Unit)
    } catch (error: Exception) {
        Resultado.Error(error.message ?: "Error al eliminar el dispositivo", error)
    }
}
