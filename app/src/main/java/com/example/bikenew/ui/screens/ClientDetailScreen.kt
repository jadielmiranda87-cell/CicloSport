package com.example.bikenew.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.bikenew.data.entities.Client
import com.example.bikenew.data.entities.ServiceOrder
import com.example.bikenew.ui.viewmodel.BikenewViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientDetailScreen(
    clientId: Long,
    viewModel: BikenewViewModel,
    onBack: () -> Unit
) {
    val clients by viewModel.allClients.collectAsState()
    val client = clients.find { it.id == clientId }
    val orders by viewModel.getServiceOrdersForClient(clientId).collectAsState(initial = emptyList())
    var showAddOSDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(client?.name ?: "Detalhes do Cliente") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddOSDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Novo Orçamento")
            }
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            if (client != null) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Informações de Contato", style = MaterialTheme.typography.titleMedium)
                        Text(text = "Telefone: ${client.phone}")
                        client.email?.let { Text(text = "E-mail: $it") }
                    }
                }
            }

            Text(
                text = "Histórico de Serviços/Orçamentos",
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.padding(16.dp)
            )

            if (orders.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
                    Text(text = "Nenhum serviço registrado.")
                }
            } else {
                LazyColumn {
                    items(orders) { order ->
                        ServiceOrderItemMini(order)
                    }
                }
            }
        }

        if (showAddOSDialog) {
            AddServiceOrderDialog(
                onDismiss = { showAddOSDialog = false },
                onConfirm = { description, price ->
                    viewModel.insertServiceOrder(clientId, description, price)
                    showAddOSDialog = false
                }
            )
        }
    }
}

@Composable
fun ServiceOrderItemMini(order: ServiceOrder) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(text = "OS #${order.id}", style = MaterialTheme.typography.titleMedium)
                StatusBadge(order.status)
            }
            Text(text = order.description, style = MaterialTheme.typography.bodyMedium)
            Text(text = "R$ ${String.format("%.2f", order.price)}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
fun AddServiceOrderDialog(onDismiss: () -> Unit, onConfirm: (String, Double) -> Unit) {
    var description by remember { mutableStateOf("") }
    var price by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Novo Orçamento") },
        text = {
            Column {
                TextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Descrição do Problema/Serviço") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = price,
                    onValueChange = { if (it.isEmpty() || it.toDoubleOrNull() != null) price = it },
                    label = { Text("Preço Estimado (R$)") },
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal)
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val priceValue = price.toDoubleOrNull() ?: 0.0
                    onConfirm(description, priceValue)
                },
                enabled = description.isNotBlank()
            ) {
                Text("Criar Orçamento")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
