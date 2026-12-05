package com.example.easy_dealership.data

import com.example.easy_dealership.model.TipoServico
import com.example.easy_dealership.model.Veiculo
import com.example.easy_dealership.model.statusDaApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.CookieHandler
import java.net.CookieManager
import java.net.HttpURLConnection
import java.net.URL


class ApiException(mensagem: String, val codigo: Int = 0) : Exception(mensagem)


class DadosDoPatio(
    val veiculos: List<Veiculo>,
    val vagas: List<String>,
    val tipos: List<TipoServico>
)

object PatioRepository {

    private const val BASE_URL = "http://localhost:8080/patio/api/"

    init {

        CookieHandler.setDefault(CookieManager())
    }


    private suspend fun chamar(arquivo: String, corpo: JSONObject? = null): JSONObject =
        withContext(Dispatchers.IO) {
            val conexao = URL(BASE_URL + arquivo).openConnection() as HttpURLConnection
            try {
                conexao.connectTimeout = 10000
                conexao.readTimeout = 10000

                if (corpo == null) {
                    conexao.requestMethod = "GET"
                } else {
                    conexao.requestMethod = "POST"
                    conexao.doOutput = true
                    conexao.setRequestProperty("Content-Type", "application/json; charset=utf-8")
                    conexao.outputStream.use { it.write(corpo.toString().toByteArray(Charsets.UTF_8)) }
                }

                val codigo = conexao.responseCode

                val fluxo = if (codigo == HttpURLConnection.HTTP_OK) conexao.inputStream else conexao.errorStream
                val texto = fluxo?.bufferedReader()?.use { it.readText() } ?: ""

                val json = try {
                    JSONObject(texto)
                } catch (e: JSONException) {
                    throw ApiException("Resposta inesperada do servidor (HTTP $codigo).", codigo)
                }
                if (codigo != HttpURLConnection.HTTP_OK) {
                    throw ApiException(json.optString("erro", "Erro HTTP $codigo"), codigo)
                }
                json
            } catch (e: IOException) {
                throw ApiException(
                    "Não foi possível conectar ao servidor. Verifique a internet e o endereço em PatioRepository.kt.\n" +
                        "Endereço usado: $BASE_URL\nDetalhe: ${e.javaClass.simpleName}: ${e.message}"
                )
            } finally {
                conexao.disconnect()
            }
        }


    private inline fun <T> interpretar(bloco: () -> T): T =
        try {
            bloco()
        } catch (e: JSONException) {
            throw ApiException("Dados inesperados vindos do servidor.")
        }

    suspend fun login(email: String, senha: String): String {
        val corpo = JSONObject()
        corpo.put("email", email)
        corpo.put("senha", senha)
        val json = chamar("login.php", corpo)
        return interpretar { json.getString("nome") }
    }

    suspend fun sair() {
        try {
            chamar("logout.php", JSONObject())
        } catch (e: ApiException) {

        }
    }

    suspend fun carregarDados(): DadosDoPatio {
        val json = chamar("dados.php")
        return interpretar {
            val listaVeiculos = json.getJSONArray("veiculos")
            val veiculos = mutableListOf<Veiculo>()
            for (i in 0 until listaVeiculos.length()) {
                veiculos.add(lerVeiculo(listaVeiculos.getJSONObject(i)))
            }
            val listaVagas = json.getJSONArray("vagas")
            val vagas = mutableListOf<String>()
            for (i in 0 until listaVagas.length()) {
                vagas.add(listaVagas.getString(i))
            }
            val listaTipos = json.getJSONArray("tipos")
            val tipos = mutableListOf<TipoServico>()
            for (i in 0 until listaTipos.length()) {
                val t = listaTipos.getJSONObject(i)
                tipos.add(TipoServico(t.getString("id"), t.getString("nome")))
            }
            DadosDoPatio(veiculos, vagas, tipos)
        }
    }


    suspend fun salvarVeiculo(
        placa: String, modelo: String, cor: String, ano: String, vaga: String, id: String = ""
    ): String {
        val corpo = JSONObject()
        corpo.put("id", id)
        corpo.put("placa", placa)
        corpo.put("modelo", modelo)
        corpo.put("cor", cor)
        corpo.put("ano", ano)
        corpo.put("vaga", vaga)
        val json = chamar("veiculo_salvar.php", corpo)
        return interpretar { json.getString("msg") }
    }


    suspend fun acaoServico(id: String, acao: String, etapa: String = ""): String {
        val corpo = JSONObject()
        corpo.put("id", id)
        corpo.put("acao", acao)
        corpo.put("etapa", etapa)
        val json = chamar("servico.php", corpo)
        return interpretar { json.getString("msg") }
    }


    private fun JSONObject.textoOuVazio(chave: String): String =
        if (isNull(chave)) "" else getString(chave)

    private fun lerVeiculo(o: JSONObject): Veiculo =
        Veiculo(
            id = o.getString("id"),
            placa = o.getString("placa"),
            modelo = o.getString("modelo"),
            cor = o.textoOuVazio("cor"),
            ano = if (o.isNull("ano")) null else o.getInt("ano"),
            vaga = o.textoOuVazio("vaga"),
            dataChegada = o.getString("entrada"),
            diasNoPatio = o.getInt("dias"),
            status = statusDaApi(o.getString("status"))
        )
}
