package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val nameEn: String,
    val nameHi: String,
    val descriptionEn: String,
    val descriptionHi: String,
    val categoryId: String,
    val categoryName: String,
    val imageKeysJson: String,
    val mrp: Double,
    val sellingPrice: Double,
    val allowPriceAboveMrp: Boolean,
    val weightLabel: String,
    val stock: Int,
    val salesCount: Int,
    val variantsJson: String,
    val featured: Boolean,
    val bestSeller: Boolean,
    val todayDeal: Boolean,
    val newArrival: Boolean,
    val specialFiftyOff: Boolean,
    val hidden: Boolean,
    val createdAtMillis: Long
)

@Entity(tableName = "wishlist")
data class WishlistEntity(
    @PrimaryKey val productId: String,
    val addedAtMillis: Long
)

@Entity(tableName = "cart_items", primaryKeys = ["productId", "variantLabel"])
data class CartEntity(
    val productId: String,
    val variantLabel: String,
    val mrp: Double,
    val sellingPrice: Double,
    val quantity: Int
)

@Entity(tableName = "saved_addresses")
data class LocalAddressEntity(
    @PrimaryKey val id: String,
    val label: String,
    val fullName: String,
    val mobileNumber: String,
    val fullAddress: String,
    val locality: String,
    val landmark: String,
    val latitude: Double,
    val longitude: Double
)

@Entity(tableName = "local_orders")
data class LocalOrderEntity(
    @PrimaryKey val id: String,
    val orderNumber: String,
    val mobileNumber: String,
    val payloadJson: String,
    val status: String,
    val createdAtMillis: Long
)

@Dao
interface ProductDao {
    @Query("SELECT COUNT(*) FROM products")
    suspend fun getProductCount(): Int

    @Query("SELECT * FROM products ORDER BY salesCount DESC, createdAtMillis DESC")
    fun observeAllProducts(): Flow<List<ProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<ProductEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(item: ProductEntity)

    @Query("DELETE FROM products WHERE id = :productId")
    suspend fun deleteProduct(productId: String)

    @Query("UPDATE products SET stock = MAX(0, stock - :qty), salesCount = salesCount + :qty WHERE id = :productId")
    suspend fun decrementStock(productId: String, qty: Int)

    @Query("SELECT * FROM wishlist ORDER BY addedAtMillis DESC")
    fun observeWishlist(): Flow<List<WishlistEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToWishlist(item: WishlistEntity)

    @Query("DELETE FROM wishlist WHERE productId = :productId")
    suspend fun removeFromWishlist(productId: String)

    @Query("SELECT * FROM cart_items")
    fun observeCart(): Flow<List<CartEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCartItem(item: CartEntity)

    @Query("DELETE FROM cart_items WHERE productId = :productId AND variantLabel = :variantLabel")
    suspend fun removeCartItem(productId: String, variantLabel: String)

    @Query("DELETE FROM cart_items")
    suspend fun clearCart()

    @Query("SELECT * FROM saved_addresses")
    fun observeAddresses(): Flow<List<LocalAddressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAddress(item: LocalAddressEntity)

    @Query("DELETE FROM saved_addresses WHERE id = :addressId")
    suspend fun deleteAddress(addressId: String)

    @Query("SELECT * FROM local_orders ORDER BY createdAtMillis DESC")
    fun observeLocalOrders(): Flow<List<LocalOrderEntity>>

    @Query("SELECT COUNT(*) FROM local_orders WHERE mobileNumber = :mobile AND status != 'CANCELLED'")
    suspend fun countActiveLocalOrdersForMobile(mobile: String): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLocalOrder(order: LocalOrderEntity)
}

@Database(
    entities = [
        ProductEntity::class,
        WishlistEntity::class,
        CartEntity::class,
        LocalAddressEntity::class,
        LocalOrderEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class CatalogDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao

    companion object {
        @Volatile
        private var INSTANCE: CatalogDatabase? = null

        fun getInstance(context: Context): CatalogDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CatalogDatabase::class.java,
                    "apna_kirana_catalog.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
