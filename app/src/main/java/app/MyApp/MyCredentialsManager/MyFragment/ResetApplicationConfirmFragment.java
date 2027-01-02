package app.MyApp.MyCredentialsManager.MyFragment;

import android.annotation.SuppressLint;
import android.app.ActivityManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;

import app.AppLogic.MainAppLogic.MyCredentialsManager.MyNative.DataDestroyer;
import app.AppLogic.MainAppLogic.MyCredentialsManager.MyNative.SignalSender;
import app.MyApp.MyCommon.MyUtilities.RawResourceReader;
import top.clspd.terminalcredentialsmanager.R;

/**
 * A simple {@link Fragment} subclass.
 * Use the {@link ResetApplicationConfirmFragment#newInstance} factory method to
 * create an instance of this fragment.
 */
public class ResetApplicationConfirmFragment extends Fragment {

    public ResetApplicationConfirmFragment() {
        // Required empty public constructor
    }

    public static String getTitle(Context ctx) {
        return ctx.getString(R.string.fragment_reset_application_confirm_title);
    }

    public static ResetApplicationConfirmFragment newInstance(Bundle args) {
        ResetApplicationConfirmFragment fragment = new ResetApplicationConfirmFragment();
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_reset_application_confirm, container, false);
    }

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        WebView w = view.findViewById(R.id.webview);
        w.getSettings().setJavaScriptEnabled(true);
        w.getSettings().setDomStorageEnabled(true);
        w.getSettings().setAllowFileAccess(true);
        w.getSettings().setMediaPlaybackRequiresUserGesture(false);
        w.getSettings().setAllowContentAccess(true);
        w.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (url.startsWith("https://close-page.com/")) {
                    requireActivity().finish();
                    return true;
                }
                if (url.startsWith("captcha://pass.com/")) {
                    w.reload();
                    new AlertDialog.Builder(requireContext()).setTitle(R.string.Confirm).setMessage(R.string.settings_reset_app_confirm_dialog2_content)
                            .setPositiveButton(R.string.Continue, (a,b)->{
                                PackageManager pm = requireContext().getPackageManager();
                                ApplicationInfo app;
                                try {
                                    app = pm.getApplicationInfo(requireContext().getPackageName(), 0);
                                } catch (PackageManager.NameNotFoundException e) {
                                    throw new RuntimeException(e);
                                }
                                int ret = DataDestroyer.DestroyAllData(app.dataDir);
                                if (ret != 0) {
                                    new AlertDialog.Builder(requireContext()).setTitle(R.string.Error)
                                            .setMessage("Error code: " + ret)
                                            .setNegativeButton(R.string.Cancel, null)
                                            .show();
                                    return;
                                }
                                requireActivity().finishAffinity();
                                SignalSender.SendSignal(android.os.Process.myPid(), 9);
                                android.os.Process.killProcess(android.os.Process.myPid());
                            })
                            .setNegativeButton(R.string.Cancel, null)
                            .show();
                    return true;
                }
                return false;
            }
        });
        w.loadDataWithBaseURL("http://localhost/", RawResourceReader.readRawResource(requireContext(), R.raw.captcha), "text/html", "UTF-8", null);

        Button btn = view.findViewById(R.id.button5);
        btn.setOnClickListener(v -> {
            requireActivity().startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + requireActivity().getPackageName())));
        });
    }
}