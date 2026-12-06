package com.example.listadedesejosapp

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "desejos")
data class DesejoItem(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nome: String,
    val preco: String,
    val link: String,
    val isComprado: Boolean = false
)

@Dao
interface DesejoDao {
    @Query("SELECT * FROM desejos ORDER BY id DESC")
    fun listarTodos(): Flow<List<DesejoItem>>

    @Insert
    suspend fun inserir(item: DesejoItem)

    @Update
    suspend fun atualizar(item: DesejoItem)

    @Delete
    suspend fun apagar(item: DesejoItem)
}

@Database(entities = [DesejoItem::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun desejoDao(): DesejoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "wishlist_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}