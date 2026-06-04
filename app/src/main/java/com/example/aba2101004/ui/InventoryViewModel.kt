package com.example.aba2101004.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.aba2101004.data.InventoryItemEntity
import com.example.aba2101004.data.InventoryRepository
import com.example.aba2101004.data.ProductEntity
import com.example.aba2101004.data.StorageLocationEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

data class ProductWithQuantity(
    val product: ProductEntity,
    val totalQuantity: Int,
    val status: ExpirationStatus
)

enum class ExpirationStatus {
    NORMAL, WARNING, EXPIRED
}

class InventoryViewModel(private val repository: InventoryRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()
    
    val allStorageLocations: StateFlow<List<StorageLocationEntity>> = repository.getAllStorageLocations()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val productList: StateFlow<List<ProductWithQuantity>> = _searchQuery
        .flatMapLatest { query ->
            if (query.isBlank()) {
                repository.getAllProducts()
            } else {
                repository.searchProductsByName(query)
            }
        }.map { products ->
            // In a real app, you might want to join in SQL, but for simplicity we can fetch total quantity here
            // Note: This is an N+1 query problem in a real scenario, but okay for this prototype scale.
            // A better way is writing a JOIN query in Room.
            products.map { product ->
                ProductWithQuantity(product, 0, ExpirationStatus.NORMAL) // Placeholder, ideally use a Custom Data Class in DAO
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // To avoid N+1, let's just expose a basic flow for now. We will improve UI fetching later.

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addProduct(
        name: String,
        barcode: String?,
        quantity: Int,
        expirationDate: String?,
        memo: String?,
        storageLocationName: String?
    ) {
        viewModelScope.launch {
            repository.addProductWithInitialInventory(
                name = name,
                barcode = barcode,
                quantity = quantity,
                expirationDate = expirationDate,
                memo = memo,
                storageLocationName = storageLocationName
            )
        }
    }
    
    fun addInventoryToExistingProduct(
        productId: Int,
        quantity: Int,
        expirationDate: String?,
        memo: String?,
        storageLocationName: String?
    ) {
        viewModelScope.launch {
            repository.addInventoryToProduct(
                productId = productId,
                quantity = quantity,
                expirationDate = expirationDate,
                memo = memo,
                storageLocationName = storageLocationName
            )
        }
    }
    
    fun updateInventoryItemQuantity(item: InventoryItemEntity, newQuantity: Int) {
        if (newQuantity < 0) return
        viewModelScope.launch {
            repository.updateInventoryItem(item.copy(quantity = newQuantity, updatedAt = getCurrentIso8601String()))
        }
    }
    
    fun deleteInventoryItem(item: InventoryItemEntity) {
        viewModelScope.launch {
            repository.deleteInventoryItem(item)
        }
    }
    
    fun deleteProduct(product: ProductEntity) {
        viewModelScope.launch {
            repository.deleteProduct(product)
        }
    }
    
    private fun getCurrentIso8601String(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }
}

class InventoryViewModelFactory(private val repository: InventoryRepository) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(InventoryViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return InventoryViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
