package app.MyApp.MyCredentialsManager.MyFragment

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.annotation.StringRes
import androidx.appcompat.widget.PopupMenu
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import app.MyApp.MyCredentialsManager.MyData.Data.CredentialTemplatesData
import top.clspd.terminalcredentialsmanager.R

internal sealed interface CredentialTemplateListItem {
    data class Header(@StringRes val titleRes: Int) : CredentialTemplateListItem

    data class Empty(@StringRes val messageRes: Int) : CredentialTemplateListItem

    data class Template(
        val name: String,
        val id: String,
        val type: Int,
        val expertModeEnabled: Boolean,
    ) : CredentialTemplateListItem
}

internal enum class CredentialTemplateAction {
    EDIT,
    MOVE_TO_TOP,
    MOVE_UP,
    MOVE_DOWN,
    MOVE_TO_BOTTOM,
    DELETE,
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
    private val onTemplateClick: (CredentialTemplateListItem.Template) -> Unit,
    private val onTemplateAction: (
        CredentialTemplateListItem.Template,
        CredentialTemplateAction,
    ) -> Unit,
) : ListAdapter<CredentialTemplateListItem, RecyclerView.ViewHolder>(
    CredentialTemplateDiffCallback,
) {

    override fun getItemViewType(position: Int): Int {
        val item = getItem(position)
            ?: throw IllegalStateException("No item at position $position")
        return when (item) {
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
                onTemplateAction,
            )

            else -> throw IllegalArgumentException("Unknown view type: $viewType")
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = getItem(position)
            ?: throw IllegalStateException("No item at position $position")
        when (item) {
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
        private val onTemplateClick: (CredentialTemplateListItem.Template) -> Unit,
        private val onTemplateAction: (
            CredentialTemplateListItem.Template,
            CredentialTemplateAction,
        ) -> Unit,
    ) : RecyclerView.ViewHolder(view) {
        private val templateName: TextView = view.findViewById(R.id.template_name)
        private val templateId: TextView = view.findViewById(R.id.template_id)

        fun bind(item: CredentialTemplateListItem.Template) {
            templateName.text = item.name
            templateId.text = item.id
            templateId.visibility = if (item.expertModeEnabled) View.VISIBLE else View.GONE
            itemView.setOnClickListener { onTemplateClick(item) }
            itemView.setOnLongClickListener { anchor ->
                showTemplateMenu(anchor, item)
                true
            }
        }

        private fun showTemplateMenu(
            anchor: View,
            item: CredentialTemplateListItem.Template,
        ) {
            val popup = PopupMenu(anchor.context, anchor)
            popup.menuInflater.inflate(R.menu.credential_template_actions, popup.menu)
            val menu = popup.menu
            val isCustom = item.type == CredentialTemplatesData.TYPE_CUSTOM
            menu.findItem(R.id.credential_template_menu_edit).setTitle(
                if (isCustom) {
                    R.string.credential_template_menu_edit
                } else {
                    R.string.credential_template_menu_view
                },
            )
            listOf(
                R.id.credential_template_menu_move_top,
                R.id.credential_template_menu_move_up,
                R.id.credential_template_menu_move_down,
                R.id.credential_template_menu_move_bottom,
                R.id.credential_template_menu_delete,
            ).forEach { itemId ->
                menu.findItem(itemId).isEnabled = isCustom
            }
            menu.setGroupDividerEnabled(true)
            popup.setOnMenuItemClickListener { menuItem ->
                val action = when (menuItem.itemId) {
                    R.id.credential_template_menu_edit -> CredentialTemplateAction.EDIT
                    R.id.credential_template_menu_move_top ->
                        CredentialTemplateAction.MOVE_TO_TOP

                    R.id.credential_template_menu_move_up -> CredentialTemplateAction.MOVE_UP
                    R.id.credential_template_menu_move_down ->
                        CredentialTemplateAction.MOVE_DOWN

                    R.id.credential_template_menu_move_bottom ->
                        CredentialTemplateAction.MOVE_TO_BOTTOM

                    R.id.credential_template_menu_delete -> CredentialTemplateAction.DELETE
                    else -> return@setOnMenuItemClickListener false
                }
                onTemplateAction(item, action)
                true
            }
            popup.show()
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
