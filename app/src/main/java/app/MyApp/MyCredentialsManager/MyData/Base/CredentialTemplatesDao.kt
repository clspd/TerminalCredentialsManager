package app.MyApp.MyCredentialsManager.MyData.Base

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Upsert

@Dao
internal interface CredentialTemplatesDao {
    @Query("SELECT value FROM meta WHERE `key` = :key LIMIT 1")
    suspend fun getMeta(key: String): String?

    @Upsert
    suspend fun setMeta(item: CredentialTemplateMetaEntity)

    @Query("DELETE FROM templates WHERE type = 0")
    suspend fun deleteBuiltinTemplates()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplates(templates: List<CredentialTemplateEntity>)

    @Query("SELECT * FROM templates ORDER BY type ASC, id ASC")
    suspend fun getTemplates(): List<CredentialTemplateEntity>
}
