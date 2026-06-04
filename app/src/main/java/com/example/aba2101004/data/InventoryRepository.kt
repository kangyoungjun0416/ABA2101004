package com.example.aba2101004.data

import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class InventoryRepository(private val dao: InventoryDao) {

    // --- Products ---
    fun getAllProducts(): Flow<List<ProductEntity>> = dao.getAllProducts()

    fun searchProductsByName(query: String): Flow<List<ProductEntity>> = dao.searchProductsByName(query)

    suspend fun getProductByBarcode(barcode: String): ProductEntity? = dao.getProductByBarcode(barcode)
    
    suspend fun getProductById(id: Int): ProductEntity? = dao.getProductById(id)

    suspend fun insertProduct(product: ProductEntity): Long = dao.insertProduct(product)

    suspend fun updateProduct(product: ProductEntity) = dao.updateProduct(product)

    suspend fun deleteProduct(product: ProductEntity) = dao.deleteProduct(product)

    // --- Inventory Items ---
    fun getInventoryItemsForProduct(productId: Int): Flow<List<InventoryItemEntity>> = dao.getInventoryItemsForProduct(productId)

    fun getTotalQuantityForProduct(productId: Int): Flow<Int?> = dao.getTotalQuantityForProduct(productId)
    
    fun getItemsWithExpirationDate(): Flow<List<InventoryItemEntity>> = dao.getItemsWithExpirationDate()

    suspend fun insertInventoryItem(item: InventoryItemEntity): Long = dao.insertInventoryItem(item)

    suspend fun updateInventoryItem(item: InventoryItemEntity) = dao.updateInventoryItem(item)

    suspend fun deleteInventoryItem(item: InventoryItemEntity) = dao.deleteInventoryItem(item)

    // --- Storage Locations ---
    fun getAllStorageLocations(): Flow<List<StorageLocationEntity>> = dao.getAllStorageLocations()
    
    suspend fun getStorageLocationByName(name: String): StorageLocationEntity? = dao.getStorageLocationByName(name)
    
    suspend fun insertStorageLocation(name: String): Long {
        return dao.insertStorageLocation(
            StorageLocationEntity(name = name, createdAt = getCurrentIso8601String())
        )
    }

    // --- Settings ---
    fun getAppSetting(key: String): Flow<String?> = dao.getAppSetting(key)
    
    suspend fun getAppSettingSync(key: String): String? = dao.getAppSettingSync(key)

    suspend fun setAppSetting(key: String, value: String) {
        dao.setAppSetting(AppSettingEntity(key, value))
    }

    // --- Complex / Transactional Operations ---
    
    /**
     * Helper to create a new product and its first inventory item at once.
     * In a real app, you might use @Transaction in Dao, but here we can just call them sequentially.
     */
    suspend fun addProductWithInitialInventory(
        name: String,
        barcode: String?,
        quantity: Int,
        expirationDate: String?,
        memo: String?,
        storageLocationName: String?
    ) {
        val now = getCurrentIso8601String()
        
        // Ensure storage location exists
        var locationId: Int? = null
        if (!storageLocationName.isNullOrBlank()) {
            val existingLoc = getStorageLocationByName(storageLocationName)
            locationId = if (existingLoc != null) {
                existingLoc.id
            } else {
                insertStorageLocation(storageLocationName).toInt()
            }
        }

        val productId = insertProduct(
            ProductEntity(
                name = name,
                barcode = barcode,
                createdAt = now,
                updatedAt = now
            )
        )

        insertInventoryItem(
            InventoryItemEntity(
                productId = productId.toInt(),
                quantity = quantity,
                expirationDate = expirationDate,
                memo = memo,
                storageLocationId = locationId,
                createdAt = now,
                updatedAt = now
            )
        )
    }
    
    /**
     * Add stock to an existing product
     */
    suspend fun addInventoryToProduct(
        productId: Int,
        quantity: Int,
        expirationDate: String?,
        memo: String?,
        storageLocationName: String?
    ) {
        val now = getCurrentIso8601String()
        
        // Ensure storage location exists
        var locationId: Int? = null
        if (!storageLocationName.isNullOrBlank()) {
            val existingLoc = getStorageLocationByName(storageLocationName)
            locationId = if (existingLoc != null) {
                existingLoc.id
            } else {
                insertStorageLocation(storageLocationName).toInt()
            }
        }
        
        insertInventoryItem(
            InventoryItemEntity(
                productId = productId,
                quantity = quantity,
                expirationDate = expirationDate,
                memo = memo,
                storageLocationId = locationId,
                createdAt = now,
                updatedAt = now
            )
        )
    }

    private fun getCurrentIso8601String(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }
}
