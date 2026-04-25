package com.example.desafiodesperte

import android.Manifest
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

class MainActivity : ComponentActivity() {

    private val pedirPermissaoNotificacao =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) {}

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pedirPermissaoNotificacao.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            MaterialTheme {
                DesafioDesperteApp()
            }
        }
    }
}

@Composable
fun DesafioDesperteApp() {
    val context = LocalContext.current
    val notificationService = NotificationService(context)

    var mensagem by remember { mutableStateOf("") }
    var hora by remember { mutableFloatStateOf(0f) }
    var minuto by remember { mutableFloatStateOf(0f) }
    var repetirDiariamente by remember { mutableStateOf(false) }

    val alarmes = remember { mutableStateListOf<String>() }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold { paddingValues ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(24.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {

                Text(
                    text = "Desperte",
                    style = MaterialTheme.typography.headlineLarge
                )

                Text(
                    text = "Agende um alarme com mensagem e horário.",
                    style = MaterialTheme.typography.bodyMedium
                )

                OutlinedTextField(
                    value = mensagem,
                    onValueChange = { mensagem = it },
                    label = { Text("Mensagem do alarme") },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Hora: ${hora.toInt().toString().padStart(2, '0')}")
                Slider(
                    value = hora,
                    onValueChange = { hora = it },
                    valueRange = 0f..23f,
                    steps = 22,
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Minuto: ${minuto.toInt().toString().padStart(2, '0')}")
                Slider(
                    value = minuto,
                    onValueChange = { minuto = it },
                    valueRange = 0f..59f,
                    steps = 58,
                    modifier = Modifier.fillMaxWidth()
                )

                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Repetir diariamente")
                        Switch(
                            checked = repetirDiariamente,
                            onCheckedChange = { repetirDiariamente = it }
                        )
                    }
                }

                Button(
                    onClick = {
                        if (mensagem.isBlank()) {
                            Toast.makeText(context, "Digite uma mensagem", Toast.LENGTH_SHORT).show()
                            return@Button
                        }

                        val horaSelecionada = hora.toInt()
                        val minutoSelecionado = minuto.toInt()

                        notificationService.agendarAlarme(
                            mensagem,
                            horaSelecionada,
                            minutoSelecionado
                        )

                        val horarioFormatado =
                            "${horaSelecionada.toString().padStart(2, '0')}:${
                                minutoSelecionado.toString().padStart(2, '0')
                            }"

                        val textoAlarme = if (repetirDiariamente) {
                            "$horarioFormatado - $mensagem - repete diariamente"
                        } else {
                            "$horarioFormatado - $mensagem"
                        }

                        alarmes.add(textoAlarme)

                        Toast.makeText(
                            context,
                            "Alarme agendado",
                            Toast.LENGTH_SHORT
                        ).show()

                        mensagem = ""
                        hora = 0f
                        minuto = 0f
                        repetirDiariamente = false
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Agendar Alarme")
                }

                Button(
                    onClick = {
                        notificationService.mostrarNotificacao("Teste imediato")
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Testar Notificação")
                }

                Text("Alarmes agendados")

                if (alarmes.isEmpty()) {
                    Text("Nenhum alarme.")
                } else {
                    alarmes.forEach {
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Text(it, modifier = Modifier.padding(16.dp))
                        }
                    }
                }
            }
        }
    }
}