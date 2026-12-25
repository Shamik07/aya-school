package in.thinktek.aayaa.ui.fragment.desk.assignment.submission;


import static in.thinktek.aayaa.tools.AppConstants.GOOGLE_DOCS_URL_PATH;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.net.http.SslError;
import android.os.AsyncTask;
import android.os.Bundle;
import android.os.Environment;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.SslErrorHandler;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.AdapterView;
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.browser.customtabs.CustomTabsIntent;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.FileDownloader;
import in.thinktek.aayaa.tools.General;

/**
 * A simple {@link Fragment} subclass.
 */
public class AssignmentSubmissionQuestionPaperFragment extends Fragment {

    public static final String TAG = AssignmentSubmissionQuestionPaperFragment.class.getSimpleName();

    View layout;
    FloatingActionButton fabDownload;
    RelativeLayout relativeLayoutRootLayout;
    TextView textViewResumeTag;
    WebView webView;
    private ProgressDialog progressDialog;
    public SwipeRefreshLayout swipeRefreshLayout;
    View coordinatorLayout;
    public Snackbar snackbar;
    String assignmentLink;

    public AssignmentSubmissionQuestionPaperFragment() {
        // Required empty public constructor
    }

    public static AssignmentSubmissionQuestionPaperFragment newInstance(String assignmentLink) {
        Bundle bundle = new Bundle();
        bundle.putString("assignment_link", assignmentLink);
        AssignmentSubmissionQuestionPaperFragment fragment = new AssignmentSubmissionQuestionPaperFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    private void readBundle(Bundle bundle) {
        if (bundle != null) {
            assignmentLink = bundle.getString("assignment_link",assignmentLink);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        layout = inflater.inflate(R.layout.fragment_assignment_link, container, false);
        Log.d("FragmentLifecycleTest", "onCreateView of fragment "+TAG);

        swipeRefreshLayout = layout.findViewById(R.id.swipe_refresh_layout);

        coordinatorLayout = getActivity().findViewById(android.R.id.content);

        relativeLayoutRootLayout = layout.findViewById(R.id.root_layout);
        webView = layout.findViewById(R.id.web_view);
        textViewResumeTag = layout.findViewById(R.id.text_view_resume_title);

        readBundle(getArguments());

        relativeLayoutRootLayout.setBackgroundColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorBackground()));
        textViewResumeTag.setTypeface(mTypefaceHeading);
        textViewResumeTag.setTextColor(ContextCompat.getColor(textViewResumeTag.getContext(),ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        Log.i(TAG, "Opening PDF: " + assignmentLink);

        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
        String url = null;
        try {
            url = URLEncoder.encode(assignmentLink, "utf-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        String path = GOOGLE_DOCS_URL_PATH + url;
        webView.loadUrl(path);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                view.loadUrl(url);
                return false;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                if (progressDialog == null) {
                    progressDialog = new ProgressDialog(view.getContext());
                    progressDialog.setMessage("Loading...");
                    progressDialog.show();
                }
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                try {
                    if (progressDialog.isShowing()) {
                        progressDialog.dismiss();
                        progressDialog = null;
                    }
                } catch (Exception exception) {
                    exception.printStackTrace();
                }
            }

            @Override
            public void onReceivedSslError(WebView view, final SslErrorHandler handler, SslError error) {
                in.thinktek.aayaa.tools.WebViewSecurityHelper.handleSslError(view != null ? view.getContext() : null, handler);
            }
        });

        /* Old code .. didn't work
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
        //webView.loadUrl("https://docs.google.com/viewer?embedded=true&url="+url);
        webView.loadUrl("https://docs.google.com/viewer?embedded=true&url="+RESUME_LINK); //
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                view.loadUrl(url);
                return false;
            }
        });
        */

        fabDownload = layout.findViewById(R.id.fab_button_1);
        fabDownload.setSize(FloatingActionButton.SIZE_MINI);
        fabDownload.setBackgroundColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabDownload.show();
        fabDownload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String url = assignmentLink; // "http://52.29.164.171/Aayaa/public/api/plan";
                Uri uri = Uri.parse(url);
                // create an intent builder
                CustomTabsIntent.Builder intentBuilder = new CustomTabsIntent.Builder();
                // Begin customizing
                // set toolbar colors
                intentBuilder.enableUrlBarHiding();
                intentBuilder.setToolbarColor(ContextCompat.getColor(view.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                intentBuilder.setSecondaryToolbarColor(ContextCompat.getColor(view.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                // set start and exit animations
                intentBuilder.setStartAnimations(view.getContext(), android.R.anim.slide_out_right, android.R.anim.slide_in_left);
                intentBuilder.setExitAnimations(view.getContext(), android.R.anim.slide_in_left,
                        android.R.anim.slide_out_right);

                // build custom tabs intent
                CustomTabsIntent customTabsIntent = intentBuilder.build();

                // launch the url
                customTabsIntent.launchUrl(view.getContext(), uri);
            }
        });

        setViews();
        // Inflate the layout for this fragment
        return layout;
    }

    private void setViews() {
        fabDownload.setImageResource(R.drawable.ic_file_download_white_24dp);
        textViewResumeTag.setText("Assignment - ");
        webView.setVisibility(View.VISIBLE);
        fabDownload.show();
    }

    private void showProgressDialog() {
        if (progressDialog == null) {
            progressDialog = new ProgressDialog(getActivity());
            progressDialog.setMessage(getString(R.string.downloading));
            progressDialog.setIndeterminate(true);
        }
        progressDialog.show();
    }

    private void hideProgressDialog() {
        if (progressDialog != null && progressDialog.isShowing()) {
            progressDialog.hide();
        }
    }

    private class downloadFile extends AsyncTask<String, Void, Void> {
        String fileName;

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            showProgressDialog();
        }

        @Override
        protected Void doInBackground(String... strings) {
            String fileUrl = strings[0];   // -> http://maven.apache.org/maven-1.x/maven.pdf
            fileName = strings[1];  // -> maven.pdf
            String extStorageDirectory = Environment.getExternalStorageDirectory().toString();
            File folder = new File(extStorageDirectory, "Aayaa");
            folder.mkdir();
            File subFolder = new File(folder, "Resume");
            subFolder.mkdir();

            File pdfFile = new File(subFolder, fileName);

            try{
                pdfFile.createNewFile();
            }catch (IOException e){
                e.printStackTrace();
            }
            FileDownloader.downloadFile(fileUrl, pdfFile);
            return null;
        }

        @Override
        protected void onPostExecute(Void aVoid) {
            super.onPostExecute(aVoid);
            File pdfFile = new File(Environment.getExternalStorageDirectory() + "/Aayaa/Resume/" + fileName);  // -> filename = maven.pdf
            Uri path = Uri.fromFile(pdfFile);
            Intent pdfIntent = new Intent(Intent.ACTION_VIEW);
            pdfIntent.setDataAndType(path, "application/pdf");
            pdfIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

            try{
                startActivity(pdfIntent);
            }catch(ActivityNotFoundException e){
                Toast.makeText(getActivity(), "No Application available to view file", Toast.LENGTH_SHORT).show();
            }

            hideProgressDialog();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d("FragmentLifecycleTest", "onResume of fragment "+TAG);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
        String url = null;
        try {
            url = URLEncoder.encode(assignmentLink, "utf-8");
        } catch (UnsupportedEncodingException e) {
            e.printStackTrace();
        }
        String path = "http://docs.google.com/gview?embedded=true&url=" + url;
        webView.loadUrl(path);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                view.loadUrl(url);
                return false;
            }

            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                if (progressDialog == null) {
                    progressDialog = new ProgressDialog(view.getContext());
                    progressDialog.setMessage("Loading...");
                    progressDialog.show();
                }
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                try {
                    if (progressDialog.isShowing()) {
                        progressDialog.dismiss();
                        progressDialog = null;
                    }
                } catch (Exception exception) {
                    exception.printStackTrace();
                }
            }

            @Override
            public void onReceivedSslError(WebView view, final SslErrorHandler handler, SslError error) {
                in.thinktek.aayaa.tools.WebViewSecurityHelper.handleSslError(view != null ? view.getContext() : null, handler);
            }
        });
    }

    @Override
    public void onPause() {
        super.onPause();
        Log.d("FragmentLifecycleTest", "onPause of fragment "+TAG);
    }

    @Override
    public void onStop() {
        super.onStop();
        Log.d("FragmentLifecycleTest", "onStop of fragment "+TAG);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d("FragmentLifecycleTest", "onDestroy of fragment "+TAG);
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        unbindDrawables(layout);
        freeMemory();
        Log.d("FragmentLifecycleTest", "onDestroyView of fragment "+TAG);
    }

    @Override
    public void onDetach() {
        super.onDetach();
        Log.d("FragmentLifecycleTest", "onDetach of fragment "+TAG);
    }

    public void freeMemory(){
        System.runFinalization();
        Runtime.getRuntime().gc();
        System.gc();
    }

    private void unbindDrawables(View view)
    {
        if (view != null) {
            if (view.getBackground() != null) {
                view.getBackground().setCallback(null);
            }
            if (view instanceof ViewGroup && !(view instanceof AdapterView)) {
                for (int i = 0; i < ((ViewGroup) view).getChildCount(); i++) {
                    unbindDrawables(((ViewGroup) view).getChildAt(i));
                }
                ((ViewGroup) view).removeAllViews();
            }
        }
    }

    public void setSnackbar(final String message, String type) {
        switch (type) {
            case "alert":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.alert(snackbar).show();
                break;
            case "info":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.info(snackbar).show();
                break;
            case "warning":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.warning(snackbar).show();
                break;
            case "confirm":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.confirm(snackbar).show();
                break;
            case "undo":
                Snackbar snackbarLeaveApplied = Snackbar
                        .make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("UNDO", new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                Snackbar snackbarLeaveCancelled = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_SHORT);
                                General.ColoredSnackbar.alert(snackbarLeaveCancelled).show();
                            }
                        });
                General.ColoredSnackbar.confirm(snackbarLeaveApplied).show();
                break;
            default:
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.info(snackbar).show();
                break;
        }
    }
}
