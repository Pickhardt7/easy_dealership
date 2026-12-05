package com.example.easy_dealership.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.easy_dealership.components.AvisoDeRede
import com.example.easy_dealership.components.BotaoPrincipal
import com.example.easy_dealership.components.Cabecalho
import com.example.easy_dealership.components.CinzaTexto
import com.example.easy_dealership.components.FundoCard
import com.example.easy_dealership.components.SeletorOpcoes
import com.example.easy_dealership.components.StatusTag
import com.example.easy_dealership.data.ApiException
import com.example.easy_dealership.data.PatioRepository
import com.example.easy_dealership.model.Dados
import com.example.easy_dealership.model.ETAPAS
import com.example.easy_dealership.model.STATUS_ANDAMENTO
import com.example.easy_dealership.model.STATUS_PENDENTE
import com.example.easy_dealership.model.buscarVeiculo
import com.example.easy_dealership.model.etapaDoStatus
import com.example.easy_dealership.model.textoVaga
import kotlinx.coroutines.launch

@Composable
fun DetalhesScreen(navController: NavController, id: String?) {

    val veiculo = buscarVeiculo(id ?: "")
    val escopo = rememberCoroutineScope()
    var mensagem by remember { mutableStateOf<String?>(null) }
    var ocupado by remember { mutableStateOf(false) }
    var tipoEscolhido by remember { mutableStateOf("") }
    var confirmarExclusao by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { if (Dados.veiculos.isEmpty()) Dados.atualizar() }


    val nomesTipos = Dados.tipos.map { it.nome }
    val tipoAtual = if (tipoEscolhido in nomesTipos) tipoEscolhido else (nomesTipos.firstOrNull() ?: "")
    val idDoTipo = Dados.tipos.firstOrNull { it.nome == tipoAtual }?.id ?: ""


    fun executar(acao: String, etapa: String = "") {
        if (veiculo == null || ocupado) return
        ocupado = true
        mensagem = null
        escopo.launch {
            try {
                val resposta = PatioRepository.acaoServico(veiculo.id, acao, etapa)
                if (acao == "saida" || acao == "excluir") {

                    navController.popBackStack()
                } else {
                    mensagem = resposta
                    Dados.atualizar() // traz o novo status
                }
            } catch (e: ApiException) {
                mensagem = Dados.tratarErro(e)
            } finally {
                ocupado = false
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Cabecalho("Detalhe do veículo")
        AvisoDeRede()
        if (veiculo == null) {
            Text("Veículo não encontrado.", modifier = Modifier.padding(16.dp))
        } else {
            val etapa = etapaDoStatus(veiculo.status)
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = FundoCard)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(veiculo.modelo, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                StatusTag(veiculo.status)
                            }
                            Text(
                                "Placa ${veiculo.placa} · ${textoVaga(veiculo.vaga)} · Chegada ${veiculo.dataChegada}",
                                fontSize = 13.sp,
                                color = CinzaTexto
                            )
                            if (veiculo.cor != "" || veiculo.ano != null) {
                                Text(
                                    "Cor: ${if (veiculo.cor == "") "—" else veiculo.cor} · Ano: ${veiculo.ano ?: "—"}",
                                    fontSize = 13.sp,
                                    color = CinzaTexto
                                )
                            }
                        }
                    }
                }
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = FundoCard)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("Histórico do workflow", fontWeight = FontWeight.Bold)
                            for (i in ETAPAS.indices) {
                                val situacao = if (i < etapa) "Concluída"
                                else if (i == etapa) "Etapa atual"
                                else "Pendente"
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = i < etapa, onCheckedChange = null)
                                    Column {
                                        Text(
                                            ETAPAS[i],
                                            fontWeight = if (i == etapa) FontWeight.Bold else FontWeight.Normal
                                        )
                                        Text(situacao, fontSize = 12.sp, color = CinzaTexto)
                                    }
                                }
                            }
                        }
                    }
                }
                mensagem?.let { texto ->
                    item { Text(texto, fontSize = 13.sp, color = Color(0xFFB3261E)) }
                }
                item {
                    // O botão depende do status que o servidor calculou
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        if (veiculo.status == STATUS_PENDENTE) {
                            Text("Tipo de serviço", fontWeight = FontWeight.Bold)
                            SeletorOpcoes(
                                opcoes = nomesTipos,
                                selecionada = tipoAtual,
                                onSelecionar = { tipoEscolhido = it }
                            )
                            BotaoPrincipal(
                                texto = "Iniciar serviço",
                                onClick = { executar("iniciar", idDoTipo) }
                            )
                        } else if (veiculo.status == STATUS_ANDAMENTO) {
                            BotaoPrincipal(
                                texto = "Concluir serviço",
                                onClick = { executar("concluir") }
                            )
                        } else {
                            BotaoPrincipal(
                                texto = "Registrar saída do pátio",
                                onClick = { executar("saida") }
                            )
                        }
                        BotaoPrincipal(
                            texto = "Excluir veículo",
                            onClick = { confirmarExclusao = true }
                        )
                    }
                }
            }
        }
        Column(modifier = Modifier.padding(16.dp)) {
            BotaoPrincipal(texto = "Voltar", onClick = { navController.popBackStack() })
        }
    }

    if (confirmarExclusao) {
        AlertDialog(
            onDismissRequest = { confirmarExclusao = false },
            title = { Text("Excluir veículo") },
            text = { Text("Excluir este veículo?") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarExclusao = false
                    executar("excluir")
                }) { Text("Excluir") }
            },
            dismissButton = {
                TextButton(onClick = { confirmarExclusao = false }) { Text("Cancelar") }
            }
        )
    }
}
