package com.example.easy_dealership.model


data class Veiculo(
    val id: String,
    val placa: String,
    val modelo: String,
    val cor: String,
    val ano: Int?,
    val vaga: String,
    val dataChegada: String,
    val diasNoPatio: Int,
    val status: String
)


data class TipoServico(val id: String, val nome: String)

const val STATUS_PENDENTE = "Pendente de vistoria"
const val STATUS_ANDAMENTO = "Em andamento"
const val STATUS_PRONTO = "Pronto para venda"
const val DIAS_ALERTA = 5


val ETAPAS = listOf(
    "Chegada ao pátio",
    "Vistoria",
    "Preparação",
    "Pronto para venda",
    "Entregue ao cliente"
)


fun statusDaApi(codigo: String): String {
    if (codigo == "pendente") return STATUS_PENDENTE
    if (codigo == "andamento") return STATUS_ANDAMENTO
    return STATUS_PRONTO
}


fun etapaDoStatus(status: String): Int {
    if (status == STATUS_PENDENTE) return 1
    if (status == STATUS_ANDAMENTO) return 2
    return 3
}

fun textoVaga(vaga: String): String {
    if (vaga.isEmpty()) return "Sem vaga"
    return "Vaga $vaga"
}
