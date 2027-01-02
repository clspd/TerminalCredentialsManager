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

    @Query("SELECT * FROM templates ORDER BY type ASC, `order` ASC, id ASC")
    suspend fun getTemplates(): List<CredentialTemplateEntity>

    @Query("SELECT * FROM templates WHERE type = 1 ORDER BY `order` ASC, id ASC")
    suspend fun getCustomTemplates(): List<CredentialTemplateEntity>

    @Query("SELECT COALESCE(MAX(`order`), -1) + 1 FROM templates WHERE type = 1")
    suspend fun getNextCustomOrder(): Int

    @Query("SELECT * FROM templates WHERE id = :id LIMIT 1")
    suspend fun getTemplate(id: String): CredentialTemplateEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTemplate(template: CredentialTemplateEntity)

    @Query(
        "UPDATE templates SET name = :name, fields = :fields, default_field = :defaultField " +
            "WHERE id = :id AND type = 1",
    )
    suspend fun updateCustomTemplate(
        id: String,
        name: String,
        fields: String,
        defaultField: String,
    ): Int

    @Query("DELETE FROM templates WHERE id = :id AND type = 1")
    suspend fun deleteCustomTemplate(id: String): Int

    @Query("UPDATE templates SET `order` = :order WHERE id = :id AND type = 1")
    suspend fun updateCustomOrder(id: String, order: Int): Int
}
