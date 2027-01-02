package app.MyApp.MyCredentialsManager.MyFragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import app.MyApp.MyCommon.MySupport.MyFragmentContainer.FragmentDialogContainerActivity
import app.MyApp.MyCredentialsManager.MyConstants.MyDirectories
import app.MyApp.MyCredentialsManager.MyData.Base.CredentialTemplateEntity
import app.MyApp.MyCredentialsManager.MyData.Data.CredentialTemplateMove
import app.MyApp.MyCredentialsManager.MyData.Data.CredentialTemplatesData
import kotlinx.coroutines.launch
import top.clspd.terminalcredentialsmanager.R

class CredentialTemplatesManagementFragment : Fragment() {
    private lateinit var templatesAdapter: MyCredentialTemplateRecyclerViewAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        return inflater.inflate(
            R.layout.fragment_credential_templates_management_list,
            container,
            false,
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerView = view.findViewById<RecyclerView>(R.id.list)
        templatesAdapter = MyCredentialTemplateRecyclerViewAdapter(
            onTemplateClick = { template -> openTemplateEditor(template) },
            onTemplateAction = { template, action ->
                handleTemplateAction(template, action)
            },
        )
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = templatesAdapter

        view.findViewById<Button>(R.id.create_credential_template).setOnClickListener {
            openTemplateEditor(null)
        }
        view.findViewById<Button>(R.id.button4).setOnClickListener {
            requireActivity().finish()
        }
    }

    override fun onResume() {
        super.onResume()
        loadTemplates()
    }

    private fun loadTemplates() {
        val expertModeEnabled = MyDirectories.isExpertModeEnabled()
        viewLifecycleOwner.lifecycleScope.launch {
            val templates = CredentialTemplatesData(requireContext()).getTemplates()
            templatesAdapter.submitList(buildTemplateItems(templates, expertModeEnabled))
        }
    }

    private fun openTemplateEditor(template: CredentialTemplateListItem.Template?) {
        val isNew = template == null
        val args = Bundle().apply {
            if (template != null) {
                putString(EditCredentialTemplateFragment.ARG_TEMPLATE_ID, template.id)
            }
        }
        val readOnly =
            template != null && template.type != CredentialTemplatesData.TYPE_CUSTOM
        val title = EditCredentialTemplateFragment.getTitle(
            requireContext(),
            readOnly,
            isNew,
        )
        startActivity(
            FragmentDialogContainerActivity.createIntent(
                requireContext(),
                EditCredentialTemplateFragment::class.java,
                args,
                title,
                false,
            ),
        )
    }

    private fun handleTemplateAction(
        template: CredentialTemplateListItem.Template,
        action: CredentialTemplateAction,
    ) {
        when (action) {
            CredentialTemplateAction.EDIT -> openTemplateEditor(template)
            CredentialTemplateAction.MOVE_TO_TOP ->
                moveTemplate(template, CredentialTemplateMove.TO_TOP)

            CredentialTemplateAction.MOVE_UP ->
                moveTemplate(template, CredentialTemplateMove.UP)

            CredentialTemplateAction.MOVE_DOWN ->
                moveTemplate(template, CredentialTemplateMove.DOWN)

            CredentialTemplateAction.MOVE_TO_BOTTOM ->
                moveTemplate(template, CredentialTemplateMove.TO_BOTTOM)

            CredentialTemplateAction.DELETE -> confirmDeleteTemplate(template)
        }
    }

    private fun moveTemplate(
        template: CredentialTemplateListItem.Template,
        move: CredentialTemplateMove,
    ) {
        viewLifecycleOwner.lifecycleScope.launch {
            val success = try {
                CredentialTemplatesData(requireContext()).moveCustomTemplate(template.id, move)
            } catch (_: Exception) {
                false
            }
            if (!isAdded) return@launch
            if (success) {
                loadTemplates()
            } else {
                Toast.makeText(
                    requireContext(),
                    R.string.credential_template_save_failed,
                    Toast.LENGTH_LONG,
                ).show()
            }
        }
    }

    private fun confirmDeleteTemplate(template: CredentialTemplateListItem.Template) {
        AlertDialog.Builder(requireContext())
            .setMessage(R.string.credential_template_delete_confirm)
            .setPositiveButton(R.string.Yes) { _, _ -> deleteTemplate(template) }
            .setNegativeButton(R.string.No, null)
            .show()
    }

    private fun deleteTemplate(template: CredentialTemplateListItem.Template) {
        viewLifecycleOwner.lifecycleScope.launch {
            val success = try {
                CredentialTemplatesData(requireContext()).deleteCustomTemplate(template.id)
            } catch (_: Exception) {
                false
            }
            if (!isAdded) return@launch
            if (success) {
                loadTemplates()
            } else {
                Toast.makeText(
                    requireContext(),
                    R.string.credential_template_delete_failed,
                    Toast.LENGTH_LONG,
                ).show()
            }
        }
    }

    companion object {
        @JvmStatic
        fun newInstance(args: Bundle): CredentialTemplatesManagementFragment {
            return CredentialTemplatesManagementFragment().apply {
                arguments = args
            }
        }
    }
}

private fun buildTemplateItems(
    templates: List<CredentialTemplateEntity>,
    expertModeEnabled: Boolean,
): List<CredentialTemplateListItem> {
    val items = mutableListOf<CredentialTemplateListItem>()
    items += CredentialTemplateListItem.Header(R.string.credential_templates_builtin_section)
    val builtinTemplates = templates.filter { it.type == CredentialTemplatesData.TYPE_BUILTIN }
    if (builtinTemplates.isEmpty()) {
        items += CredentialTemplateListItem.Empty(R.string.credential_templates_builtin_empty)
    } else {
        builtinTemplates.forEach {
            items += CredentialTemplateListItem.Template(
                name = it.name.ifBlank { it.id },
                id = it.id,
                type = it.type,
                expertModeEnabled = expertModeEnabled,
            )
        }
    }

    items += CredentialTemplateListItem.Header(R.string.credential_templates_custom_section)
    val customTemplates = templates.filter { it.type == CredentialTemplatesData.TYPE_CUSTOM }
    if (customTemplates.isEmpty()) {
        items += CredentialTemplateListItem.Empty(R.string.credential_templates_custom_empty)
    } else {
        customTemplates.forEach {
            items += CredentialTemplateListItem.Template(
                name = it.name.ifBlank { it.id },
                id = it.id,
                type = it.type,
                expertModeEnabled = expertModeEnabled,
            )
        }
    }
    return items
}
