package com.example.listadedesejosapp

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import retrofit2.HttpException
import java.io.File
import java.io.IOException
import java.util.Locale

sealed class EstadoCotacao {
    object Carregando : EstadoCotacao()
    data class Pronto(val valorDolar: Double) : EstadoCotacao()
    data class Erro(val mensagem: String) : EstadoCotacao()
}

@Composable
fun DetalhesScreen(
    itemNome: String,
    itemPreco: String,
    itemLink: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val uriHandler = LocalUriHandler.current

    // Estado da API (Encontro 15)
    var estadoCotacao by remember { mutableStateOf<EstadoCotacao>(EstadoCotacao.Carregando) }
    var tentativa by remember { mutableStateOf(0) }

    LaunchedEffect(tentativa) {
        estadoCotacao = EstadoCotacao.Carregando
        estadoCotacao = try {
            val resposta = RetrofitClient.api.buscarDolar()
            val bid = resposta.usdBrl?.bid?.toDoubleOrNull()
            if (bid != null && bid > 0) {
                EstadoCotacao.Pronto(bid)
            } else {
                EstadoCotacao.Erro("Não foi possível ler a cotação do dólar.")
            }
        } catch (e: IOException) {
            EstadoCotacao.Erro("Sem conexão com a internet. Desligue o modo avião e tente de novo.")
        } catch (e: HttpException) {
            EstadoCotacao.Erro("O servidor de cotações retornou erro (${e.code()}). Tente novamente.")
        } catch (e: Exception) {
            EstadoCotacao.Erro("Erro inesperado ao buscar cotação.")
        }
    }

    val nomeArquivo = "foto_${itemNome.replace(" ", "_")}.png"
    val arquivoImagem = File(context.filesDir, nomeArquivo)

    var fotoBitmap by remember {
        mutableStateOf(if (arquivoImagem.exists()) BitmapFactory.decodeFile(arquivoImagem.absolutePath) else null)
    }

    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) {
            fotoBitmap = bitmap
            context.openFileOutput(nomeArquivo, Context.MODE_PRIVATE).use { stream ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)
            }
        }
    }

    Column(
        modifier = Modifier
            .padding(16.dp)
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Detalhes do Item", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
        Text(itemNome, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text("Preço salvo: R$ $itemPreco", style = MaterialTheme.typography.titleMedium)

        // Bloco da API de Cotação (Encontro 15)
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(
                modifier = Modifier.padding(16.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Estimativa em Dólar (USD)", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)

                when (val estado = estadoCotacao) {
                    is EstadoCotacao.Carregando -> {
                        CircularProgressIndicator(modifier = Modifier.size(28.dp))
                        Text("Buscando cotação atual...", style = MaterialTheme.typography.bodySmall)
                    }
                    is EstadoCotacao.Pronto -> {
                        val precoReais = itemPreco.replace(",", ".").toDoubleOrNull() ?: 0.0
                        val precoDolares = precoReais / estado.valorDolar
                        Text(
                            text = String.format(Locale.US, "US$ %.2f", precoDolares),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = String.format(Locale.US, "Cotação hoje: R$ %.2f", estado.valorDolar),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    is EstadoCotacao.Erro -> {
                        Text(
                            text = estado.mensagem,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error
                        )
                        OutlinedButton(onClick = { tentativa++ }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Tentar de novo")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Tentar de novo")
                        }
                    }
                }
            }
        }

        if (itemLink.isNotBlank()) {
            OutlinedButton(
                onClick = {
                    try {
                        val linkFinal = if (itemLink.startsWith("http")) itemLink else "http://$itemLink"
                        uriHandler.openUri(linkFinal)
                    } catch (_: Exception) { }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.OpenInNew, contentDescription = "Abrir Site")
                Spacer(modifier = Modifier.width(8.dp))
                Text("Visitar Loja")
            }
        }

        Button(
            onClick = { cameraLauncher.launch(null) },
            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp)
        ) {
            Icon(Icons.Default.CameraAlt, contentDescription = "Câmera")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Fotografar o Produto")
        }

        fotoBitmap?.let {
            Image(
                bitmap = it.asImageBitmap(),
                contentDescription = "Foto capturada",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
            )
        }

        OutlinedButton(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Voltar para Wishlist")
        }
    }
}