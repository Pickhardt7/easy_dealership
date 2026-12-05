package com.example.easy_dealership.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.easy_dealership.components.BotaoPrincipal
import com.example.easy_dealership.components.Cabecalho
import com.example.easy_dealership.data.ApiException
import com.example.easy_dealership.data.PatioRepository
import com.example.easy_dealership.model.Dados
import kotlinx.coroutines.launch

@Composable
fun LoginScreen(navController: NavController) {
    var email by rememberSaveable { mutableStateOf("") }
    var senha by remember { mutableStateOf("") } // senha não é guardada no estado salvo
    var mensagem by remember { mutableStateOf<String?>(null) }
    var entrando by remember { mutableStateOf(false) }
    val escopo = rememberCoroutineScope()

    Column(modifier = Modifier.fillMaxSize()) {
        Cabecalho("Entrar")
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            TextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("E-mail") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                modifier = Modifier.fillMaxWidth()
            )
            TextField(
                value = senha,
                onValueChange = { senha = it },
                label = { Text("Senha") },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                modifier = Modifier.fillMaxWidth()
            )
            mensagem?.let { Text(it, fontSize = 13.sp, color = Color(0xFFB3261E)) }
            BotaoPrincipal(
                texto = if (entrando) "Entrando..." else "Entrar",
                onClick = {
                    if (!entrando) {
                        entrando = true
                        mensagem = null
                        escopo.launch {
                            try {
                                PatioRepository.login(email.trim(), senha)
                                Dados.sessaoExpirada = false
                                navController.navigate("home") {
                                    popUpTo("login") { inclusive = true }
                                }
                            } catch (e: ApiException) {
                                mensagem = e.message
                            } finally {
                                entrando = false
                            }
                        }
                    }
                }
            )
        }
    }
}
