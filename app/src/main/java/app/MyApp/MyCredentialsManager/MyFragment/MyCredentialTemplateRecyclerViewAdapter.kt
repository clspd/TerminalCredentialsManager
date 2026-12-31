package app.MyApp.MyCredentialsManager.MyFragment

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.recyclerview.widget.RecyclerView
import top.clspd.terminalcredentialsmanager.R

internal sealed interface CredentialTemplateListItem {
    data class Header(@StringRes val titleRes: Int) : CredentialTemplateListItem

    data class Empty(@StringRes val messageRes: Int) : CredentialTemplateListItem

    data class Template(val name: String, val id: String) : CredentialTemplateListItem
}

internal class MyCredentialTemplateRecyclerViewAdapter(
    private val onTemplateClick: () -> Unit,
) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var items: List<CredentialTemplateListItem> = emptyList()
    private var expertModeEnabled: Boolean = false

    fun submitList(newItems: List<CredentialTemplateListItem>, expertModeEnabled: Boolean) {
        items = newItems
        this.expertModeEnabled = expertModeEnabled
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return when (items[position]) {
            is CredentialTemplateListItem.Header -> TYPE_HEADER
            is CredentialTemplateListItem.Empty -> TYPE_EMPTY
            is CredentialTemplateListItem.Template -> TYPE_TEMPLATE
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return when (viewType) {
            TYPE_HEADER -> HeaderViewHolder(
                inflater.inflate(R.layout.item_credential_template_header, parent, false),
            )

            TYPE_EMPTY -> EmptyViewHolder(
                inflater.inflate(R.layout.item_credential_template_empty, parent, false),
            )

            TYPE_TEMPLATE -> TemplateViewHolder(
                inflater.inflate(R.layout.item_credential_template, parent, false),
                onTemplateClick,
            )

            else -> throw IllegalArgumentException("Unknown view type: $viewType")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = items[position]) {
            is CredentialTemplateListItem.Header -> (holder as HeaderViewHolder).bind(item)
            is CredentialTemplateListItem.Empty -> (holder as EmptyViewHolder).bind(item)
            is CredentialTemplateListItem.Template ->
                (holder as TemplateViewHolder).bind(item, expertModeEnabled)
        }
    }

    override fun getItemCount(): Int = items.size

    private class HeaderViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val title: TextView = view.findViewById(R.id.section_title)

        fun bind(item: CredentialTemplateListItem.Header) {
            title.setText(item.titleRes)
        }
    }

    private class TemplateViewHolder(
        view: View,
        onTemplateClick: () -> Unit,
    ) : RecyclerView.ViewHolder(view) {
        private val templateName: TextView = view.findViewById(R.id.template_name)
        private val templateId: TextView = view.findViewById(R.id.template_id)

        init {
            view.setOnClickListener { onTemplateClick() }
        }

        fun bind(item: CredentialTemplateListItem.Template, expertModeEnabled: Boolean) {
            templateName.text = item.name
            templateId.text = item.id
            templateId.visibility = if (expertModeEnabled) View.VISIBLE else View.GONE
        }
    }

    private class EmptyViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        private val message: TextView = view.findViewById(R.id.empty_message)

        fun bind(item: CredentialTemplateListItem.Empty) {
            message.setText(item.messageRes)
        }
    }

    private companion object {
        const val TYPE_HEADER = 0
        const val TYPE_EMPTY = 1
        const val TYPE_TEMPLATE = 2
    }
}
