package app.MyApp.MyCredentialsManager.MyData.Data

import android.content.Context
import androidx.room.withTransaction
import app.MyApp.MyCredentialsManager.MyData.Base.CredentialTemplateEntity
import app.MyApp.MyCredentialsManager.MyData.Base.CredentialTemplateMetaEntity
import app.MyApp.MyCredentialsManager.MyData.Base.CredentialTemplatesDatabase
import com.google.gson.Gson
import com.google.gson.JsonParser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import top.clspd.terminalcredentialsmanager.R

class CredentialTemplatesData(context: Context) {
    private val appContext = context.applicationContext
    private val database = CredentialTemplatesDatabase.getInstance(appContext)
    private val dao = database.credentialTemplatesDao()
    private val gson = Gson()

    suspend fun syncBuiltinTemplates() {
        syncMutex.withLock {
            withContext(Dispatchers.IO) {
                val bundled = readBuiltinTemplateBundle()
                database.withTransaction {
                    val storedVersion =
                        dao.getMeta(BUILTIN_TEMPLATE_VERSION_KEY)?.toIntOrNull()
                    if (storedVersion != null && storedVersion >= bundled.version) {
                        return@withTransaction
                    }

                    dao.deleteBuiltinTemplates()
                    dao.insertTemplates(bundled.templates)
                    dao.setMeta(
                        CredentialTemplateMetaEntity(
                            key = BUILTIN_TEMPLATE_VERSION_KEY,
                            value = bundled.version.toString(),
                        ),
                    )
                }
            }
        }
    }

    suspend fun getTemplates(): List<CredentialTemplateEntity> {
        syncBuiltinTemplates()
        return withContext(Dispatchers.IO) {
            dao.getTemplates()
        }
    }

    private fun readBuiltinTemplateBundle(): BuiltinTemplateBundle {
        val json = appContext.resources.openRawResource(R.raw.default_credentials_templates)
            .bufferedReader(Charsets.UTF_8)
            .use { it.readText() }
        val data = JsonParser.parseString(json).asJsonObject
            .getAsJsonObject("data")
        val version = data.get("version").asInt
        val templates = data.getAsJsonArray("data").map { element ->
            val template = element.asJsonObject
            val name = template.get("name")
            val defaultField = template.get("default_field")
            CredentialTemplateEntity(
                id = template.get("id").asString,
                name = if (name == null || name.isJsonNull) "" else name.asString,
                type = TYPE_BUILTIN,
                fields = gson.toJson(template.get("fields")),
                defaultValue = if (defaultField == null || defaultField.isJsonNull) {
                    ""
                } else {
                    defaultField.asString
                },
            )
        }
        return BuiltinTemplateBundle(version = version, templates = templates)
    }

    private data class BuiltinTemplateBundle(
        val version: Int,
        val templates: List<CredentialTemplateEntity>,
    )

    companion object {
        const val TYPE_BUILTIN = 0
        const val TYPE_CUSTOM = 1

        private const val BUILTIN_TEMPLATE_VERSION_KEY = "builtin_template_version"
        private val syncMutex = Mutex()
    }
}
