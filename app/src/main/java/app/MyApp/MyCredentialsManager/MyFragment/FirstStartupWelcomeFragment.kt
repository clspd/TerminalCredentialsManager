package app.MyApp.MyCredentialsManager.MyFragment

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.webkit.WebView
import androidx.fragment.app.Fragment
import app.MyApp.MyCommon.MyUtilities.RawResourceReader
import top.clspd.terminalcredentialsmanager.R

// TODO: Rename parameter arguments, choose names that match
// the fragment initialization parameters, e.g. ARG_ITEM_NUMBER
private const val ARG_PARAM1 = "param1"
private const val ARG_PARAM2 = "param2"

/**
 * A simple [Fragment] subclass.
 * Use the [FirstStartupWelcomeFragment.newInstance] factory method to
 * create an instance of this fragment.
 */
class FirstStartupWelcomeFragment : Fragment() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_first_startup_welcome, container, false)
    }

    @SuppressLint("SetJavaScriptEnabled")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val w: WebView = view.findViewById<WebView?>(R.id.webview) ?: return
        w.settings.javaScriptEnabled = true
        w.settings.domStorageEnabled = true
        w.settings.allowFileAccess = true
        w.settings.mediaPlaybackRequiresUserGesture = false
        w.settings.allowContentAccess = true
        w.loadDataWithBaseURL("http://localhost/", RawResourceReader.readRawResource(requireContext(), R.raw.welcome_page), "text/html", "UTF-8", null)

    }

    companion object {
        /**
         * Use this factory method to create a new instance of
         * this fragment using the provided parameters.
         *
         * @return A new instance of fragment FirstStartupWelcomeFragment.
         */
        @JvmStatic
        fun newInstance(args: Bundle) =
            FirstStartupWelcomeFragment().apply {
                arguments = args
            }
    }
}