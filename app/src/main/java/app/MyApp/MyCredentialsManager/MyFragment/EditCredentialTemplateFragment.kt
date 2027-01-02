package app.MyApp.MyCredentialsManager.MyFragment

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import app.MyApp.MyCredentialsManager.MyData.Data.CredentialTemplateField
import app.MyApp.MyCredentialsManager.MyData.Data.CredentialTemplatesData
import app.MyApp.MyCredentialsManager.MyData.Data.parseCredentialTemplateFields
import app.MyApp.MyCredentialsManager.MyData.Data.serializeCredentialTemplateFields
import kotlinx.coroutines.launch
import top.clspd.terminalcredentialsmanager.R

class EditCredentialTemplateFragment : Fragment() {
    private var templateId: String? = null
    private var isNew = true
    private var isReadOnly = false

    private lateinit var nameInput: EditText
    private lateinit var idView: TextView
    private lateinit var builtinNotice: TextView
    private lateinit var fieldsContainer: LinearLayout
    private lateinit var addFieldButton: Button
    private lateinit var defaultFieldSpinner: Spinner
    private lateinit var defaultFieldAdapter: ArrayAdapter<String>
    private lateinit var deleteButton: Button
    private lateinit var cancelButton: Button
    private lateinit var saveButton: Button

    private val fieldRows = mutableListOf<FieldEditorRow>()
    private val fieldTypeValues = mutableListOf(FIELD_TYPE_TEXT, FIELD_TYPE_NUMBER)
    private val defaultFieldValues = mutableListOf<String>()
    private var selectedDefaultValue = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        templateId = arguments?.getString(ARG_TEMPLATE_ID)?.takeIf { it.isNotEmpty() }
        isNew = templateId == null
        isReadOnly = !isNew
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        return inflater.inflate(R.layout.fragment_edit_credential_template, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        nameInput = view.findViewById(R.id.editTextTemplateName)
        idView = view.findViewById(R.id.textViewTemplateId)
        builtinNotice = view.findViewById(R.id.textViewBuiltinNotice)
        fieldsContainer = view.findViewById(R.id.fieldsContainer)
        addFieldButton = view.findViewById(R.id.buttonAddField)
        defaultFieldSpinner = view.findViewById(R.id.spinnerDefaultField)
        deleteButton = view.findViewById(R.id.button_delete)
        cancelButton = view.findViewById(R.id.button_cancel)
        saveButton = view.findViewById(R.id.button_save)

        defaultFieldAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            mutableListOf(getString(R.string.credential_template_default_placeholder)),
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        defaultFieldSpinner.adapter = defaultFieldAdapter
        defaultFieldSpinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long,
            ) {
                if (position in defaultFieldValues.indices) {
                    selectedDefaultValue = defaultFieldValues[position]
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
            }
        }

        cancelButton.setOnClickListener { requireActivity().finish() }
        saveButton.setOnClickListener { save() }
        deleteButton.setOnClickListener { confirmDelete() }
        addFieldButton.setOnClickListener { addFieldRow() }

        if (isNew) {
            idView.setText(R.string.credential_template_id_auto)
        }

        if (savedInstanceState != null && savedInstanceState.containsKey(STATE_FIELDS)) {
            nameInput.setText(savedInstanceState.getString(STATE_NAME).orEmpty())
            restoreFieldRows(savedInstanceState.getString(STATE_FIELDS).orEmpty())
            refreshDefaultFieldOptions(savedInstanceState.getString(STATE_DEFAULT).orEmpty())
            if (!isNew) {
                loadTemplate(populateInputs = false)
            }
        } else if (isNew) {
            addFieldRow()
        } else {
            loadTemplate(populateInputs = true)
        }
        applyReadOnlyState()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        if (::nameInput.isInitialized && ::fieldsContainer.isInitialized) {
            outState.putString(STATE_NAME, nameInput.text?.toString().orEmpty())
            outState.putString(
                STATE_FIELDS,
                serializeCredentialTemplateFields(collectFieldsUnvalidated()),
            )
            outState.putString(STATE_DEFAULT, selectedDefaultValue)
        }
    }

    private fun loadTemplate(populateInputs: Boolean) {
        val id = templateId ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            val loaded = try {
                CredentialTemplatesData(requireContext()).getTemplate(id)
            } catch (_: Exception) {
                null
            }
            if (!isAdded) return@launch
            if (loaded == null) {
                Toast.makeText(
                    requireContext(),
                    R.string.credential_template_load_failed,
                    Toast.LENGTH_LONG,
                ).show()
                requireActivity().finish()
                return@launch
            }

            isReadOnly = loaded.type != CredentialTemplatesData.TYPE_CUSTOM
            idView.text = loaded.id
            if (populateInputs) {
                nameInput.setText(loaded.name)
                val fields = try {
                    parseCredentialTemplateFields(loaded.fields)
                } catch (_: Exception) {
                    null
                }
                if (fields == null) {
                    Toast.makeText(
                        requireContext(),
                        R.string.credential_template_fields_load_failed,
                        Toast.LENGTH_LONG,
                    ).show()
                    requireActivity().finish()
                    return@launch
                }
                restoreFieldRows(fields)
                refreshDefaultFieldOptions(loaded.defaultValue)
            }
            applyReadOnlyState()
        }
    }

    private fun restoreFieldRows(fields: List<CredentialTemplateField>) {
        fieldsContainer.removeAllViews()
        fieldRows.clear()
        fields.forEach { addFieldRow(it) }
        refreshDefaultFieldOptions()
    }

    private fun restoreFieldRows(json: String) {
        val fields = try {
            parseCredentialTemplateFields(json)
        } catch (_: Exception) {
            emptyList()
        }
        restoreFieldRows(fields)
    }

    private fun addFieldRow(
        field: CredentialTemplateField = CredentialTemplateField(
            id = "",
            displayName = "",
            type = FIELD_TYPE_TEXT,
            isProtected = false,
        ),
    ) {
        if (!fieldTypeValues.contains(field.type)) {
            fieldTypeValues += field.type
        }
        val view = layoutInflater.inflate(
            R.layout.item_edit_credential_template_field,
            fieldsContainer,
            false,
        )
        val idInput = view.findViewById<EditText>(R.id.editTextFieldId)
        val displayNameInput = view.findViewById<EditText>(R.id.editTextFieldDisplayName)
        val typeSpinner = view.findViewById<Spinner>(R.id.spinnerFieldType)
        val protectedCheck = view.findViewById<CheckBox>(R.id.checkBoxFieldProtected)
        val removeButton = view.findViewById<Button>(R.id.buttonRemoveField)

        val typeAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            fieldTypeValues.map { fieldTypeLabel(it) },
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        typeSpinner.adapter = typeAdapter
        typeSpinner.setSelection(fieldTypeValues.indexOf(field.type).coerceAtLeast(0), false)
        protectedCheck.isChecked = field.isProtected
        idInput.setText(field.id)
        displayNameInput.setText(field.displayName)

        val row = FieldEditorRow(
            view = view,
            idInput = idInput,
            displayNameInput = displayNameInput,
            typeSpinner = typeSpinner,
            protectedCheck = protectedCheck,
            removeButton = removeButton,
        )
        row.removeButton.setOnClickListener {
            fieldsContainer.removeView(row.view)
            fieldRows.remove(row)
            refreshDefaultFieldOptions()
        }
        row.idInput.doAfterTextChanged { refreshDefaultFieldOptions() }
        fieldsContainer.addView(view)
        fieldRows += row
        applyFieldRowState(row)
        refreshDefaultFieldOptions()
    }

    private fun refreshDefaultFieldOptions(preferredValue: String = selectedDefaultValue) {
        val ids = fieldRows
            .map { it.idInput.text?.toString()?.trim().orEmpty() }
            .filter { it.isNotEmpty() }
            .distinct()
        defaultFieldValues.clear()
        defaultFieldValues.addAll(ids)

        val labels = if (ids.isEmpty()) {
            listOf(getString(R.string.credential_template_default_placeholder))
        } else {
            ids
        }
        defaultFieldAdapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            labels,
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        defaultFieldSpinner.adapter = defaultFieldAdapter

        val target = if (preferredValue in ids) {
            preferredValue
        } else {
            ids.firstOrNull().orEmpty()
        }
        selectedDefaultValue = target
        val position = if (ids.isEmpty()) 0 else ids.indexOf(target).coerceAtLeast(0)
        defaultFieldSpinner.setSelection(position, false)
    }

    private fun applyReadOnlyState() {
        val editable = isNew || !isReadOnly
        builtinNotice.visibility = if (!isNew && isReadOnly) View.VISIBLE else View.GONE
        nameInput.isEnabled = editable
        addFieldButton.visibility = if (editable) View.VISIBLE else View.GONE
        defaultFieldSpinner.isEnabled = editable
        deleteButton.visibility = if (!isNew && !isReadOnly) View.VISIBLE else View.GONE
        saveButton.visibility = if (isReadOnly) View.GONE else View.VISIBLE
        cancelButton.setText(
            if (!isNew && isReadOnly) R.string.Close else R.string.Cancel,
        )
        fieldRows.forEach { applyFieldRowState(it) }
    }

    private fun applyFieldRowState(row: FieldEditorRow) {
        val editable = isNew || !isReadOnly
        row.idInput.isEnabled = editable
        row.displayNameInput.isEnabled = editable
        row.typeSpinner.isEnabled = editable
        row.protectedCheck.isEnabled = editable
        row.removeButton.visibility = if (editable) View.VISIBLE else View.GONE
    }

    private fun fieldTypeLabel(type: String): String {
        return when (type) {
            FIELD_TYPE_TEXT -> getString(R.string.credential_template_type_text)
            FIELD_TYPE_NUMBER -> getString(R.string.credential_template_type_number)
            else -> type
        }
    }

    private fun selectedFieldType(spinner: Spinner): String {
        return fieldTypeValues.getOrElse(spinner.selectedItemPosition) { FIELD_TYPE_TEXT }
    }

    private fun collectFieldsUnvalidated(): List<CredentialTemplateField> {
        return fieldRows.map { row ->
            CredentialTemplateField(
                id = row.idInput.text?.toString()?.trim().orEmpty(),
                displayName = row.displayNameInput.text?.toString()?.trim().orEmpty(),
                type = selectedFieldType(row.typeSpinner),
                isProtected = row.protectedCheck.isChecked,
            )
        }
    }

    private fun save() {
        val name = nameInput.text?.toString()?.trim().orEmpty()
        if (name.isEmpty()) {
            nameInput.error = getString(R.string.credential_template_name_required)
            return
        }
        nameInput.error = null

        if (fieldRows.isEmpty()) {
            Toast.makeText(
                requireContext(),
                R.string.credential_template_fields_required,
                Toast.LENGTH_SHORT,
            ).show()
            return
        }

        val fields = mutableListOf<CredentialTemplateField>()
        val seenIds = mutableSetOf<String>()
        for (row in fieldRows) {
            row.idInput.error = null
            row.displayNameInput.error = null
            val id = row.idInput.text?.toString()?.trim().orEmpty()
            if (id.isEmpty()) {
                row.idInput.error = getString(R.string.credential_template_field_id_required)
                return
            }
            if (!seenIds.add(id)) {
                row.idInput.error = getString(R.string.credential_template_field_id_duplicate)
                return
            }
            val displayName = row.displayNameInput.text?.toString()?.trim().orEmpty()
            if (displayName.isEmpty()) {
                row.displayNameInput.error =
                    getString(R.string.credential_template_field_display_required)
                return
            }
            fields += CredentialTemplateField(
                id = id,
                displayName = displayName,
                type = selectedFieldType(row.typeSpinner),
                isProtected = row.protectedCheck.isChecked,
            )
        }

        if (selectedDefaultValue.isEmpty() || fields.none { it.id == selectedDefaultValue }) {
            Toast.makeText(
                requireContext(),
                R.string.credential_template_default_required,
                Toast.LENGTH_SHORT,
            ).show()
            return
        }
        val fieldsJson = serializeCredentialTemplateFields(fields)

        viewLifecycleOwner.lifecycleScope.launch {
            val data = CredentialTemplatesData(requireContext())
            val success = try {
                if (isNew) {
                    data.createCustomTemplate(name, fieldsJson, selectedDefaultValue)
                } else {
                    data.updateCustomTemplate(
                        templateId ?: return@launch,
                        name,
                        fieldsJson,
                        selectedDefaultValue,
                    )
                }
            } catch (_: Exception) {
                false
            }
            if (!isAdded) return@launch
            if (success) {
                requireActivity().finish()
            } else {
                Toast.makeText(
                    requireContext(),
                    R.string.credential_template_save_failed,
                    Toast.LENGTH_LONG,
                ).show()
            }
        }
    }

    private fun confirmDelete() {
        if (isNew || isReadOnly) return
        AlertDialog.Builder(requireContext())
            .setMessage(R.string.credential_template_delete_confirm)
            .setPositiveButton(R.string.Yes) { _, _ -> deleteTemplate() }
            .setNegativeButton(R.string.No, null)
            .show()
    }

    private fun deleteTemplate() {
        val id = templateId ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            val success = try {
                CredentialTemplatesData(requireContext()).deleteCustomTemplate(id)
            } catch (_: Exception) {
                false
            }
            if (!isAdded) return@launch
            if (success) {
                requireActivity().finish()
            } else {
                Toast.makeText(
                    requireContext(),
                    R.string.credential_template_delete_failed,
                    Toast.LENGTH_LONG,
                ).show()
            }
        }
    }

    private data class FieldEditorRow(
        val view: View,
        val idInput: EditText,
        val displayNameInput: EditText,
        val typeSpinner: Spinner,
        val protectedCheck: CheckBox,
        val removeButton: Button,
    )

    companion object {
        const val ARG_TEMPLATE_ID = "template_id"
        private const val FIELD_TYPE_TEXT = "text"
        private const val FIELD_TYPE_NUMBER = "number"
        private const val STATE_NAME = "editor_name"
        private const val STATE_FIELDS = "editor_fields"
        private const val STATE_DEFAULT = "editor_default"

        @JvmStatic
        fun newInstance(args: Bundle): EditCredentialTemplateFragment {
            return EditCredentialTemplateFragment().apply {
                arguments = args
            }
        }

        @JvmStatic
        fun getTitle(context: Context, readOnly: Boolean, isNew: Boolean): String {
            val titleRes = when {
                isNew -> R.string.fragment_create_credential_template_title
                readOnly -> R.string.fragment_view_credential_template_title
                else -> R.string.fragment_edit_credential_template_title
            }
            return context.getString(titleRes)
        }
    }
}
