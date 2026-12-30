package app.MyApp.MyCredentialsManager.MyData.Base

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
internal interface AppDao {
    @Query("SELECT value FROM data WHERE `key` = :key LIMIT 1")
    suspend fun getItem(key: String): String?

    @Upsert
    suspend fun setItem(item: AppDataEntity)

    @Query("SELECT EXISTS(SELECT 1 FROM data WHERE `key` = :key)")
    suspend fun hasItem(key: String): Boolean

    @Query("DELETE FROM data WHERE `key` = :key")
    suspend fun deleteItem(key: String): Int

    @Query("SELECT * FROM data ORDER BY `key` ASC")
    suspend fun listItems(): List<AppDataEntity>
}
