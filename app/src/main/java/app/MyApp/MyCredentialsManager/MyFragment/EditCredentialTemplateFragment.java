package app.MyApp.MyCredentialsManager.MyFragment;

import android.content.Context;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import org.jetbrains.annotations.NotNull;

import top.clspd.terminalcredentialsmanager.R;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link EditCredentialTemplateFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class EditCredentialTemplateFragment extends Fragment {

    public EditCredentialTemplateFragment() {
        // Required empty public constructor
    }

    /**
     * Use this factory method to create a new instance of
     * this fragment using the provided parameters.
     *
     * @return A new instance of fragment EditCredentialTemplateFragment.
     */
    public static EditCredentialTemplateFragment newInstance(Bundle args) {
        EditCredentialTemplateFragment fragment = new EditCredentialTemplateFragment();
        fragment.setArguments(args);
        return fragment;
    }

    public static @NotNull String getTitle(@NotNull Context requireContext) {
        return requireContext.getString(R.string.fragment_edit_credential_template_title);
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            // TODO: implement
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_edit_credential_template, container, false);
    }
}