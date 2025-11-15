package com.example.inventory.ui.item

import com.example.inventory.R
import com.example.inventory.ui.navigation.NavigationDestination

object OrderDetailDestination : NavigationDestination {
    override val route = "order_detail"
    override val titleRes = R.string.app_name
    const val itemIdArg = "itemId"
    val routeWithArgs = "$route/{$itemIdArg}"
}

object OrderSummaryDestination : NavigationDestination {
    override val route = "order_summary"
    override val titleRes = R.string.app_name
}
