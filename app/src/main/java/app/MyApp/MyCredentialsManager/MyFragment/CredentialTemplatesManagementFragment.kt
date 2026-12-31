package app.MyApp.MyCredentialsManager.MyFragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import app.MyApp.MyCommon.MySupport.MyFragmentContainer.FragmentDialogContainerActivity
import app.MyApp.MyCredentialsManager.MyConstants.MyDirectories
import app.MyApp.MyCredentialsManager.MyData.Base.CredentialTemplateEntity
import app.MyApp.MyCredentialsManager.MyData.Data.CredentialTemplatesData
import kotlinx.coroutines.launch
import top.clspd.terminalcredentialsmanager.R

class CredentialTemplatesManagementFragment : Fragment() {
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
        val showStubToast = {
            val args = Bundle()
            startActivity(
                FragmentDialogContainerActivity.createIntent(
                    requireContext(),
                    EditCredentialTemplateFragment::class.java, args,
                    EditCredentialTemplateFragment.getTitle(requireContext()), false
                )
            )
        }
        val adapter = MyCredentialTemplateRecyclerViewAdapter(showStubToast)
        recyclerView.layoutManager = LinearLayoutManager(requireContext())
        recyclerView.adapter = adapter

        view.findViewById<Button>(R.id.create_credential_template).setOnClickListener {
            showStubToast()
        }
        view.findViewById<Button>(R.id.button4).setOnClickListener {
            requireActivity().finish()
        }

        val expertModeEnabled = MyDirectories.isExpertModeEnabled()
        viewLifecycleOwner.lifecycleScope.launch {
            val templates = CredentialTemplatesData(requireContext()).getTemplates()
            adapter.submitList(buildTemplateItems(templates, expertModeEnabled))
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
                expertModeEnabled = expertModeEnabled,
            )
        }
    }
    return items
}
