package com.example.trabalho_n2

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.android.volley.Request
import com.android.volley.toolbox.JsonObjectRequest
import com.android.volley.toolbox.Volley
import org.json.JSONObject

class MainActivity : AppCompatActivity() {

    private lateinit var inputCodigo: EditText
    private lateinit var botaoConsultar: Button
    private lateinit var botaoEscanear: Button
    private lateinit var areaResultado: TextView
    private lateinit var progresso: ProgressBar
    // Abre a tela da câmera e recebe de volta o código lido.
    private val abrirScanner = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { resultado ->
        if (resultado.resultCode == Activity.RESULT_OK) {
            val codigo = resultado.data?.getStringExtra("codigo_barras")
            if (!codigo.isNullOrBlank()) {
                inputCodigo.setText(codigo)
                consultarProduto(codigo)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        inputCodigo = findViewById(R.id.inputCodigo)
        botaoConsultar = findViewById(R.id.botaoConsultar)
        botaoEscanear = findViewById(R.id.botaoEscanear)
        areaResultado = findViewById(R.id.areaResultado)
        progresso = findViewById(R.id.progresso)

        botaoConsultar.setOnClickListener {
            val codigo = inputCodigo.text.toString().trim()

            if (codigo.isEmpty()) {
                inputCodigo.error = "Digite um código de barras"
                return@setOnClickListener
            }

            consultarProduto(codigo)
        }

        botaoEscanear.setOnClickListener {
            abrirScanner.launch(Intent(this, ScannerActivity::class.java))
        }
    }

    private fun consultarProduto(codigo: String) {
        progresso.visibility = View.VISIBLE
        areaResultado.text = ""

        val url = "https://world.openfoodfacts.org/api/v2/product/$codigo" +
                "?fields=product_name,brands,quantity,nutrition_grades,ingredients_text"

        val requisicao = JsonObjectRequest(
            Request.Method.GET, url, null,
            { resposta ->
                progresso.visibility = View.GONE
                tratarResposta(resposta)
            },
            { erro ->
                progresso.visibility = View.GONE

                val resposta = erro.networkResponse
                if (resposta == null) {
                    areaResultado.text =
                        "Não foi possível conectar. Verifique sua internet e tente novamente."
                } else {
                    areaResultado.text = when (resposta.statusCode) {
                        404 -> "Produto não encontrado para este código de barras."
                        429, 503 -> "Serviço indisponível no momento. Tente novamente em instantes."
                        else -> "Não foi possível obter os dados (erro ${resposta.statusCode})."
                    }
                }
            }
        )

        Volley.newRequestQueue(this).add(requisicao)
    }

    private fun tratarResposta(resposta: JSONObject) {
        val status = resposta.optInt("status", 0)
        if (status != 1) {
            areaResultado.text = "Produto não encontrado para este código de barras."
            return
        }

        val produto = resposta.optJSONObject("product")
        if (produto == null) {
            areaResultado.text = "Resposta inesperada da API."
            return
        }

        val nome = produto.optString("product_name", "").ifBlank { "Não informado" }
        val marca = produto.optString("brands", "").ifBlank { "Não informada" }
        val quantidade = produto.optString("quantity", "").ifBlank { "Não informada" }
        val nutriscore = produto.optString("nutrition_grades", "")
            .ifBlank { "Não disponível" }
            .uppercase()
        val ingredientes = produto.optString("ingredients_text", "")
            .ifBlank { "Não informados" }

        val resultado = buildString {
            append("Produto: ").append(nome).append("\n\n")
            append("Marca: ").append(marca).append("\n\n")
            append("Quantidade: ").append(quantidade).append("\n\n")
            append("Nutri-Score: ").append(nutriscore).append("\n\n")
            append("Ingredientes: ").append(ingredientes)
        }

        areaResultado.text = resultado
    }
}