package app.MyApp.MyCredentialsManager.MyData.Data

import android.content.Context
import app.MyApp.MyCredentialsManager.MyData.Base.AppDatabase
import app.MyApp.MyCredentialsManager.MyData.Base.AppDataEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppData(context: Context) {
    private val dao = AppDatabase.getInstance(context.applicationContext).appDao()

    suspend fun getItem(key: String): String? {
        requireValidKey(key)
        return withContext(Dispatchers.IO) {
            dao.getItem(key)
        }
    }

    suspend fun setItem(key: String, value: String?) {
        requireValidKey(key)
        withContext(Dispatchers.IO) {
            dao.setItem(AppDataEntity(key = key, value = value))
        }
    }

    suspend fun hasItem(key: String): Boolean {
        requireValidKey(key)
        return withContext(Dispatchers.IO) {
            dao.hasItem(key)
        }
    }

    suspend fun deleteItem(key: String): Boolean {
        requireValidKey(key)
        return withContext(Dispatchers.IO) {
            dao.deleteItem(key) > 0
        }
    }

    suspend fun listItems(): Map<String, String?> {
        return withContext(Dispatchers.IO) {
            dao.listItems().associateTo(LinkedHashMap()) { item ->
                item.key to item.value
            }
        }
    }

    private fun requireValidKey(key: String) {
        require(key.isNotBlank()) { "key must not be blank" }
    }
}
