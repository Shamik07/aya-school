package in.thinktek.aayaa.ui.fragment.desk.assignment.submission;


import static in.thinktek.aayaa.tools.AppConstants.GOOGLE_DOCS_URL_PATH;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.app.ProgressDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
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
import android.widget.Button;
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
import com.google.gson.Gson;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.lists.assignment.AssignmentReceiveModel;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.FileDownloader;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.ui.activity.single.AssignmentViewActivity;

/**
 * A simple {@link Fragment} subclass.
 */
public class AssignmentSubmissionStudentSubmissionFragment extends Fragment {

    public static final String TAG = AssignmentSubmissionStudentSubmissionFragment.class.getSimpleName();

    View layout;
    FloatingActionButton fabDownload;
    RelativeLayout relativeLayoutRootLayout;
    TextView textViewResumeTag;
    WebView webView;
    private ProgressDialog progressDialog;
    public SwipeRefreshLayout swipeRefreshLayout;
    View coordinatorLayout;
    public Snackbar snackbar;
    String assignmentClass;
    AssignmentReceiveModel assignmentReceiveModel;
    String studentSubmissionLink;
    int completedByStudent = 0,checkedByTeacher = 0,isExpired,isClosed,isResubmission,hasOnlineStudentSubmission,
    assignmentResultId, canEdit = 0;
    String assignmentTitle = "";

    Button buttonViewAssignment;

    public AssignmentSubmissionStudentSubmissionFragment() {
        // Required empty public constructor
    }

    public static AssignmentSubmissionStudentSubmissionFragment newInstance(String assignmentClass) {
        Bundle bundle = new Bundle();
        bundle.putString("assignment_class", assignmentClass);
        AssignmentSubmissionStudentSubmissionFragment fragment = new AssignmentSubmissionStudentSubmissionFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    private void readBundle(Bundle bundle) {
        if (bundle != null) {
            assignmentClass = bundle.getString("assignment_class",assignmentClass);
            Gson gson = new Gson();
            assignmentReceiveModel = gson.fromJson(assignmentClass, AssignmentReceiveModel.class);
            assignmentTitle = assignmentReceiveModel.getAssignmentTitle();
            completedByStudent = assignmentReceiveModel.getCompletedByStudent();
            checkedByTeacher = assignmentReceiveModel.getCheckedByTeacher();
            isExpired = assignmentReceiveModel.getAssignmentIsExpired();
            isClosed = assignmentReceiveModel.getAssignmentIsClosed();
            isResubmission = assignmentReceiveModel.getIsResubmission();
            studentSubmissionLink = assignmentReceiveModel.getStudentSubmissionLink();
            assignmentResultId = assignmentReceiveModel.getAssignmentResultId();
            hasOnlineStudentSubmission = assignmentReceiveModel.getAssignmentHasStudentOnlineSubmission();
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        layout = inflater.inflate(R.layout.fragment_assignment_submission_link, container, false);
        Log.d(TAG, "onCreateView of fragment");

        swipeRefreshLayout = layout.findViewById(R.id.swipe_refresh_layout);

        coordinatorLayout = getActivity().findViewById(android.R.id.content);

        relativeLayoutRootLayout = layout.findViewById(R.id.root_layout);
        webView = layout.findViewById(R.id.web_view);
        textViewResumeTag = layout.findViewById(R.id.text_view_resume_title);
        buttonViewAssignment = layout.findViewById(R.id.button_view_assignment);

        readBundle(getArguments());

        relativeLayoutRootLayout.setBackgroundColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorBackground()));

        fabDownload = layout.findViewById(R.id.fab_button_1);
        fabDownload.setSize(FloatingActionButton.SIZE_MINI);
        fabDownload.setBackgroundColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabDownload.show();
        fabDownload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String url = studentSubmissionLink; // "http://52.29.164.171/Aayaa/public/api/plan";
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

        setViews(getActivity());
        return layout;
    }

    private void setViews(final Context context) {
        fabDownload.setImageResource(R.drawable.ic_file_download_white_24dp);
        textViewResumeTag.setText("Assignment -");

        fabDownload.show();

        buttonViewAssignment.setTypeface(mTypefaceHeading);
        buttonViewAssignment.setBackgroundColor(ContextCompat.getColor(buttonViewAssignment.getContext(),
                R.color.ColorButtonSelect));
        buttonViewAssignment.setTextColor(ContextCompat.getColor(buttonViewAssignment.getContext(),
                R.color.ColorWhite));
        buttonViewAssignment.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), AssignmentViewActivity.class);
                launchNewIntent.putExtra("activity_title", "Your submission of assignment - "+assignmentTitle);
                launchNewIntent.putExtra("assignment_result_id", assignmentResultId);
                launchNewIntent.putExtra("can_edit", canEdit);
                startActivity(launchNewIntent);
            }
        });

        textViewResumeTag.setTypeface(mTypefaceHeading);
        textViewResumeTag.setTextColor(ContextCompat.getColor(textViewResumeTag.getContext(),ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        if(completedByStudent > 0){
            textViewResumeTag.setText("Your submission");
            buttonViewAssignment.setText("View your submission");
            Log.i(TAG, "Opening PDF: " + studentSubmissionLink);
            webView.setVisibility(View.VISIBLE);
            webView.getSettings().setJavaScriptEnabled(true);
            webView.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
            String url = null;
            try {
                url = URLEncoder.encode(studentSubmissionLink, "utf-8");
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
                        progressDialog = new ProgressDialog(context);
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
        }else{
            textViewResumeTag.setText("Assignment not submitted");
            buttonViewAssignment.setText("Submit assignment");
            webView.setVisibility(View.GONE);
        }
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
        Log.d(TAG, "onResume of fragment");
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
        String url = null;
        try {
            url = URLEncoder.encode(studentSubmissionLink, "utf-8");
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
        Log.d(TAG, "onPause of fragment");
    }

    @Override
    public void onStop() {
        super.onStop();
        Log.d(TAG, "onStop of fragment");
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy of fragment");
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        unbindDrawables(layout);
        freeMemory();
        Log.d(TAG, "onDestroyView of fragment");
    }

    @Override
    public void onDetach() {
        super.onDetach();
        Log.d(TAG, "onDetach of fragment");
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
