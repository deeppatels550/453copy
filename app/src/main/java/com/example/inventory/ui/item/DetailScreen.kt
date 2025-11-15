package com.example.inventory.ui.item

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.inventory.ui.AppViewModelProvider

@Composable
fun DetailScreen(
    navController: NavController,
    viewModel: ItemDetailsViewModel = viewModel(factory = AppViewModelProvider.Factory),
    itemId: Int
) {
    val uiState by viewModel.uiState.collectAsState()

    // Load item
    LaunchedEffect(itemId) {
        viewModel.loadItem(itemId)
    }

    val item = uiState.itemDetails.toItem()
    var qty by remember { mutableStateOf("") }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Product: ${item.name}", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text("Price: $${item.price}")
        Text("In stock: ${item.quantity}")
        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = qty,
            onValueChange = { qty = it },
            label = { Text("Quantity to order") }
        )

        Spacer(Modifier.height(16.dp))

        Button(onClick = {
            if (qty.isNotEmpty()) {
                viewModel.setOrder(item, qty.toInt())
                navController.navigate(OrderSummaryDestination.route)
            }
        }) {
            Text("Submit Order")
        }
    }
}
