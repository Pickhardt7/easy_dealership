package com.example.easy_dealership.model

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.easy_dealership.data.ApiException
import com.example.easy_dealership.data.PatioRepository


object Dados {
    var veiculos by mutableStateOf<List<Veiculo>>(emptyList())
        private set
    var vagas by mutableStateOf<List<String>>(emptyList())
        private set
    var tipos by mutableStateOf<List<TipoServico>>(emptyList())
        private set
    var carregando by mutableStateOf(false)
        private set
    var erro by mutableStateOf<String?>(null)
        private set


    var sessaoExpirada by mutableStateOf(false)


    suspend fun atualizar() {
        carregando = true
        erro = null
        try {
            val dados = PatioRepository.carregarDados()
            veiculos = dados.veiculos
            vagas = dados.vagas
            tipos = dados.tipos
        } catch (e: ApiException) {
            erro = tratarErro(e)
        } finally {
            carregando = false
        }
    }


    fun tratarErro(e: ApiException): String {
        if (e.codigo == 401) sessaoExpirada = true
        return e.message ?: "Erro desconhecido."
    }

    fun limpar() {
        veiculos = emptyList()
        vagas = emptyList()
        tipos = emptyList()
        erro = null
    }
}



fun buscarVeiculo(id: String): Veiculo? {
    for (v in Dados.veiculos) {
        if (v.id == id) return v
    }
    return null
}

fun veiculoNaVaga(vaga: String): Veiculo? {
    for (v in Dados.veiculos) {
        if (v.vaga == vaga) return v
    }
    return null
}

fun contarPorStatus(status: String): Int {
    var total = 0
    for (v in Dados.veiculos) {
        if (v.status == status) total = total + 1
    }
    return total
}

fun veiculosChegadosHoje(): List<Veiculo> {
    val resultado = mutableListOf<Veiculo>()
    for (v in Dados.veiculos) {
        if (v.diasNoPatio == 0) resultado.add(v)
    }
    return resultado
}


fun veiculosParados(): List<Veiculo> {
    val resultado = mutableListOf<Veiculo>()
    for (v in Dados.veiculos) {
        if (v.diasNoPatio > DIAS_ALERTA && v.status != STATUS_PRONTO) resultado.add(v)
    }
    return resultado
}


fun filtrarVeiculos(busca: String, filtro: String): List<Veiculo> {
    val resultado = mutableListOf<Veiculo>()
    for (v in Dados.veiculos) {
        val combinaBusca = v.modelo.contains(busca, ignoreCase = true) ||
            v.placa.contains(busca, ignoreCase = true) ||
            v.vaga.contains(busca, ignoreCase = true)
        val combinaStatus = filtro == "Todos" || v.status == filtro
        if (combinaBusca && combinaStatus) resultado.add(v)
    }
    return resultado
}
