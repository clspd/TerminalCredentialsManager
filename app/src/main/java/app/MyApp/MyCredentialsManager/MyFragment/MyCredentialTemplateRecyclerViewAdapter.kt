package app.MyApp.MyCredentialsManager.MyFragment

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import top.clspd.terminalcredentialsmanager.R

internal sealed interface CredentialTemplateListItem {
    data class Header(@StringRes val titleRes: Int) : CredentialTemplateListItem

    data class Empty(@StringRes val messageRes: Int) : CredentialTemplateListItem

    data class Template(
        val name: String,
        val id: String,
        val expertModeEnabled: Boolean,
    ) : CredentialTemplateListItem
}

private object CredentialTemplateDiffCallback :
    DiffUtil.ItemCallback<CredentialTemplateListItem>() {
    override fun areItemsTheSame(
        oldItem: CredentialTemplateListItem,
        newItem: CredentialTemplateListItem,
    ): Boolean {
        return when (oldItem) {
            is CredentialTemplateListItem.Header ->
                newItem is CredentialTemplateListItem.Header &&
                    oldItem.titleRes == newItem.titleRes

            is CredentialTemplateListItem.Empty ->
                newItem is CredentialTemplateListItem.Empty &&
                    oldItem.messageRes == newItem.messageRes

            is CredentialTemplateListItem.Template ->
                newItem is CredentialTemplateListItem.Template && oldItem.id == newItem.id
        }
    }

    override fun areContentsTheSame(
        oldItem: CredentialTemplateListItem,
        newItem: CredentialTemplateListItem,
    ): Boolean = oldItem == newItem
}

internal class MyCredentialTemplateRecyclerViewAdapter(
    private val onTemplateClick: () -> Unit,
) : ListAdapter<CredentialTemplateListItem, RecyclerView.ViewHolder>(
    CredentialTemplateDiffCallback,
) {

    override fun getItemViewType(position: Int): Int {
        return when (getItem(position)) {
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
        when (val item = getItem(position)) {
            is CredentialTemplateListItem.Header -> (holder as HeaderViewHolder).bind(item)
            is CredentialTemplateListItem.Empty -> (holder as EmptyViewHolder).bind(item)
            is CredentialTemplateListItem.Template ->
                (holder as TemplateViewHolder).bind(item)
        }
    }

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

        fun bind(item: CredentialTemplateListItem.Template) {
            templateName.text = item.name
            templateId.text = item.id
            templateId.visibility = if (item.expertModeEnabled) View.VISIBLE else View.GONE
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
