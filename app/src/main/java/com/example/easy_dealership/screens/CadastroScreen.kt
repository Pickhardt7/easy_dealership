package com.example.easy_dealership.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.easy_dealership.components.AvisoDeRede
import com.example.easy_dealership.components.BotaoPrincipal
import com.example.easy_dealership.components.Cabecalho
import com.example.easy_dealership.components.SeletorOpcoes
import com.example.easy_dealership.data.ApiException
import com.example.easy_dealership.data.PatioRepository
import com.example.easy_dealership.model.Dados
import com.example.easy_dealership.model.veiculoNaVaga
import kotlinx.coroutines.launch

@Composable
fun CadastroScreen(navController: NavController) {
    var placa by rememberSaveable { mutableStateOf("") }
    var modelo by rememberSaveable { mutableStateOf("") }
    var cor by rememberSaveable { mutableStateOf("") }
    var ano by rememberSaveable { mutableStateOf("") }
    var vaga by rememberSaveable { mutableStateOf("") }
    var mensagem by remember { mutableStateOf<String?>(null) }
    var salvando by remember { mutableStateOf(false) }
    val escopo = rememberCoroutineScope()


    LaunchedEffect(Unit) { if (Dados.vagas.isEmpty()) Dados.atualizar() }

    val opcoesVaga = mutableListOf("Sem vaga")
    for (v in Dados.vagas) {
        if (veiculoNaVaga(v) == null) opcoesVaga.add(v)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Cabecalho("Registrar chegada")
        AvisoDeRede()
        Column(
            modifier = Modifier.padding(16.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextField(
                value = placa,
                onValueChange = { placa = it },
                label = { Text("Placa") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            TextField(
                value = modelo,
                onValueChange = { modelo = it },
                label = { Text("Modelo") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            TextField(
                value = cor,
                onValueChange = { cor = it },
                label = { Text("Cor") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            TextField(
                value = ano,
                onValueChange = { ano = it },
                label = { Text("Ano de fabricação") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )
            Text("Vaga", fontWeight = FontWeight.Bold)
            SeletorOpcoes(
                opcoes = opcoesVaga,
                selecionada = if (vaga == "") "Sem vaga" else vaga,
                onSelecionar = { vaga = if (it == "Sem vaga") "" else it }
            )
            mensagem?.let { Text(it, fontSize = 13.sp, color = Color(0xFFB3261E)) }
            BotaoPrincipal(
                texto = if (salvando) "Salvando..." else "Salvar",
                onClick = {
                    if (!salvando) {
                        salvando = true
                        mensagem = null
                        escopo.launch {
                            try {
                                PatioRepository.salvarVeiculo(
                                    placa.trim(), modelo.trim(), cor.trim(), ano.trim(), vaga
                                )
                                // A tela anterior recarrega os dados ao reaparecer
                                navController.popBackStack()
                            } catch (e: ApiException) {
                                mensagem = Dados.tratarErro(e)
                            } finally {
                                salvando = false
                            }
                        }
                    }
                }
            )
            BotaoPrincipal(texto = "Voltar", onClick = { navController.popBackStack() })
        }
    }
}
