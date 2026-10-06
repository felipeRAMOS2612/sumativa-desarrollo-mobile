package com.desarrollomobile.sumativa.data.service

import com.desarrollomobile.sumativa.data.Resultado
import com.desarrollomobile.sumativa.model.Dispositivo

/** CRUD de las ubicaciones registradas en el nodo `/dispositivos/{uid}`. */
interface DispositivoService {

    suspend fun registrar(dispositivo: Dispositivo): Resultado<Dispositivo>

    suspend fun listar(uidUsuario: String): Resultado<List<Dispositivo>>

    suspend fun actualizar(dispositivo: Dispositivo): Resultado<Unit>

    suspend fun eliminar(uidUsuario: String, idDispositivo: String): Resultado<Unit>
}
