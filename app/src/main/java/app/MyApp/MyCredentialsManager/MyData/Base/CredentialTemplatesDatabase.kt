package app.MyApp.MyCredentialsManager.MyData.Base

import android.content.Context
import androidx.room.ColumnInfo
import androidx.room.Database
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Room
import androidx.room.RoomDatabase

@Entity(tableName = "meta")
data class CredentialTemplateMetaEntity(
    @PrimaryKey
    @ColumnInfo(name = "key")
    val key: String,
    @ColumnInfo(name = "value")
    val value: String?,
)

@Entity(tableName = "templates")
data class CredentialTemplateEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "order")
    val order: Int,
    @ColumnInfo(name = "type")
    val type: Int,
    @ColumnInfo(name = "fields")
    val fields: String,
    @ColumnInfo(name = "default_value")
    val defaultValue: String,
)

@Database(
    entities = [CredentialTemplateMetaEntity::class, CredentialTemplateEntity::class],
    version = 1,
    exportSchema = false,
)
internal abstract class CredentialTemplatesDatabase : RoomDatabase() {
    abstract fun credentialTemplatesDao(): CredentialTemplatesDao

    companion object {
        private const val DATABASE_NAME = "credentialtemplates.db"

        @Volatile
        private var instance: CredentialTemplatesDatabase? = null

        fun getInstance(context: Context): CredentialTemplatesDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    CredentialTemplatesDatabase::class.java,
                    DATABASE_NAME,
                ).build().also { instance = it }
            }
        }
    }
}
