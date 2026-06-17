package com.example.trabalho_n2

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import java.util.concurrent.Executors

class ScannerActivity : AppCompatActivity() {

    private lateinit var previewView: PreviewView
    private val executor = Executors.newSingleThreadExecutor()
    private val leitor = BarcodeScanning.getClient()
    private var jaLeu = false

    private val pedirPermissaoCamera = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedida ->
        if (concedida) {
            iniciarCamera()
        } else {
            Toast.makeText(
                this,
                "Permissão de câmera negada. Você pode digitar o código manualmente.",
                Toast.LENGTH_LONG
            ).show()
            finish()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_scanner)
        previewView = findViewById(R.id.previewView)

        val jaTemPermissao = ContextCompat.checkSelfPermission(
            this, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (jaTemPermissao) {
            iniciarCamera()
        } else {
            pedirPermissaoCamera.launch(Manifest.permission.CAMERA)
        }
    }

    private fun iniciarCamera() {
        val provedorFuturo = ProcessCameraProvider.getInstance(this)
        provedorFuturo.addListener({
            val cameraProvider = provedorFuturo.get()

            val preview = Preview.Builder().build().also {
                it.surfaceProvider = previewView.surfaceProvider
            }

            val analise = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build()
            analise.setAnalyzer(executor) { frame -> analisarFrame(frame) }

            val seletorCamera = CameraSelector.DEFAULT_BACK_CAMERA

            try {
                cameraProvider.unbindAll()
                cameraProvider.bindToLifecycle(this, seletorCamera, preview, analise)
            } catch (e: Exception) {
                Toast.makeText(this, "Erro ao abrir a câmera.", Toast.LENGTH_SHORT).show()
                finish()
            }
        }, ContextCompat.getMainExecutor(this))
    }

    @OptIn(ExperimentalGetImage::class)
    private fun analisarFrame(frame: ImageProxy) {
        if (jaLeu) {
            frame.close()
            return
        }

        val imagemInterna = frame.image
        if (imagemInterna == null) {
            frame.close()
            return
        }

        val imagem = InputImage.fromMediaImage(
            imagemInterna, frame.imageInfo.rotationDegrees
        )

        leitor.process(imagem)
            .addOnSuccessListener { codigosEncontrados ->
                val codigo = codigosEncontrados.firstOrNull()?.rawValue
                if (!codigo.isNullOrBlank() && !jaLeu) {
                    jaLeu = true
                    devolverCodigo(codigo)
                }
            }
            .addOnFailureListener {
                Log.e("ScannerActivity", "Falha ao processar o frame", it)
            }
            .addOnCompleteListener {
                frame.close()
            }
    }

    private fun devolverCodigo(codigo: String) {
        val resultado = Intent().putExtra("codigo_barras", codigo)
        setResult(Activity.RESULT_OK, resultado)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        executor.shutdown()
        leitor.close()
    }
}