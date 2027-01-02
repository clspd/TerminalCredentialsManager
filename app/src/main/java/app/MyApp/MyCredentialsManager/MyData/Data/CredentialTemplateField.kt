package app.MyApp.MyCredentialsManager.MyData.Data

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import com.google.gson.reflect.TypeToken

data class CredentialTemplateField(
    @SerializedName("id")
    val id: String,
    @SerializedName("display_name")
    val displayName: String,
    @SerializedName("type")
    val type: String,
    @SerializedName("protected")
    val isProtected: Boolean = false,
)

private val fieldGson = Gson()
private val fieldListType = object : TypeToken<List<CredentialTemplateField>>() {}.type

fun parseCredentialTemplateFields(json: String): List<CredentialTemplateField> {
    val fields: List<CredentialTemplateField>? = fieldGson.fromJson(json, fieldListType)
    return fields ?: emptyList()
}

fun serializeCredentialTemplateFields(fields: List<CredentialTemplateField>): String =
    fieldGson.toJson(fields)
