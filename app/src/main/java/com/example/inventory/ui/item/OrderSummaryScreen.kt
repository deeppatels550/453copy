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
fun OrderSummaryScreen(
    navController: NavController,
    viewModel: ItemDetailsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val item = uiState.orderedItem
    val qty = uiState.orderedQty

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Order Summary", style = MaterialTheme.typography.headlineLarge)
        Spacer(Modifier.height(12.dp))

        Text("Product: ${item?.name}")
        Text("Price: $${item?.price}")
        Text("Quantity ordered: $qty")
        Text("Total cost: ${item?.price?.times(qty) ?: 0}")
        Spacer(Modifier.height(20.dp))

        Button(onClick = { navController.popBackStack() }) {
            Text("Back")
        }
    }
}
