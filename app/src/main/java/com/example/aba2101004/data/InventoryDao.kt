package com.example.aba2101004.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface InventoryDao {
    // --- Product Operations ---
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertProduct(product: ProductEntity): Long

    @Update
    suspend fun updateProduct(product: ProductEntity)

    @Delete
    suspend fun deleteProduct(product: ProductEntity)

    @Query("SELECT * FROM products WHERE barcode = :barcode LIMIT 1")
    suspend fun getProductByBarcode(barcode: String): ProductEntity?

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    suspend fun getProductById(id: Int): ProductEntity?

    @Query("SELECT * FROM products ORDER BY name ASC")
    fun getAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE name LIKE '%' || :query || '%' ORDER BY name ASC")
    fun searchProductsByName(query: String): Flow<List<ProductEntity>>

    // --- InventoryItem Operations ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventoryItem(item: InventoryItemEntity): Long

    @Update
    suspend fun updateInventoryItem(item: InventoryItemEntity)

    @Delete
    suspend fun deleteInventoryItem(item: InventoryItemEntity)

    @Query("SELECT * FROM inventory_items WHERE product_id = :productId ORDER BY expiration_date ASC")
    fun getInventoryItemsForProduct(productId: Int): Flow<List<InventoryItemEntity>>

    @Query("SELECT SUM(quantity) FROM inventory_items WHERE product_id = :productId")
    fun getTotalQuantityForProduct(productId: Int): Flow<Int?>

    // Retrieve all inventory items grouped/ordered for expiration alerts
    @Query("SELECT * FROM inventory_items WHERE expiration_date IS NOT NULL AND expiration_date != '' ORDER BY expiration_date ASC")
    fun getItemsWithExpirationDate(): Flow<List<InventoryItemEntity>>

    // --- StorageLocation Operations ---
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertStorageLocation(location: StorageLocationEntity): Long

    @Query("SELECT * FROM storage_locations ORDER BY name ASC")
    fun getAllStorageLocations(): Flow<List<StorageLocationEntity>>

    @Query("SELECT * FROM storage_locations WHERE name = :name LIMIT 1")
    suspend fun getStorageLocationByName(name: String): StorageLocationEntity?

    @Query("SELECT * FROM storage_locations WHERE id = :id LIMIT 1")
    suspend fun getStorageLocationById(id: Int): StorageLocationEntity?

    // --- AppSettings Operations ---
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun setAppSetting(setting: AppSettingEntity)

    @Query("SELECT value FROM app_settings WHERE `key` = :key LIMIT 1")
    fun getAppSetting(key: String): Flow<String?>
    
    @Query("SELECT value FROM app_settings WHERE `key` = :key LIMIT 1")
    suspend fun getAppSettingSync(key: String): String?
    
    // --- Complex Queries using POJOs (Optional but good) ---
    // If we need joined results, we can define them later.
}
