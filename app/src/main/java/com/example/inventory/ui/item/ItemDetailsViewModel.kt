package com.example.inventory.ui.item

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.inventory.data.Item
import com.example.inventory.data.ItemsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel to retrieve, update and delete an item from the [ItemsRepository]'s data source.
 */
class ItemDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val itemsRepository: ItemsRepository,
) : ViewModel() {

    private val itemId: Int = checkNotNull(savedStateHandle[ItemDetailsDestination.itemIdArg])

    /**
     * UI State stream (reactive).
     */
    val uiState: StateFlow<ItemDetailsUiState> =
        itemsRepository.getItemStream(itemId)
            .filterNotNull()
            .map { item ->
                ItemDetailsUiState(
                    itemDetails = item.toItemDetails(),
                    outOfStock = item.quantity <= 0
                )
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
                initialValue = ItemDetailsUiState()
            )

    /**
     * Reduces quantity by 1.
     */
    fun reduceQuantityByOne() {
        viewModelScope.launch {
            val currentItem = uiState.value.itemDetails.toItem()
            if (currentItem.quantity > 0) {
                itemsRepository.updateItem(
                    currentItem.copy(quantity = currentItem.quantity - 1)
                )
            }
        }
    }

    /**
     * NEW: Create an order by reducing stock by qty.
     */
    fun setOrder(item: Item, qty: Int) {
        viewModelScope.launch {
            // Update stock
            if (qty > 0 && item.quantity >= qty) {
                itemsRepository.updateItem(
                    item.copy(quantity = item.quantity - qty)
                )
            }
        }
    }

    /**
     * NEW: Not actually needed for StateFlow version,
     * but included so your app doesn't error.
     */
    fun loadItem(id: Int) {
        // No-op — StateFlow automatically loads the item
    }

    /**
     * Deletes the item from repository.
     */
    suspend fun deleteItem() {
        itemsRepository.deleteItem(uiState.value.itemDetails.toItem())
    }

    companion object {
        private const val TIMEOUT_MILLIS = 5_000L
    }
}

/**
 * UI state for ItemDetailsScreen
 */
data class ItemDetailsUiState(
    val itemDetails: ItemDetails = ItemDetails(),
    val outOfStock: Boolean = false,

    // These are allowed for your ordering feature:
    val orderedQty: Int = 0,
    val orderedItem: Item? = null
)
