package in.thinktek.aayaa.ui.fragment.examSection.questionPaper;


import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.EXAMS_QUESTION_PAPER_QUESTION_SHEET_DOWNLOAD;
import static in.thinktek.aayaa.tools.AppConstants.GOOGLE_DOCS_URL_PATH;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;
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
import android.widget.RelativeLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.browser.customtabs.CustomTabsIntent;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.File;
import java.io.IOException;
import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.response.ResponseLinkObjectModel;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.FileDownloader;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;

/**
 * A simple {@link Fragment} subclass.
 */
public class QuestionPaperQuestionPaperFragment extends Fragment {

    public static final String TAG = QuestionPaperQuestionPaperFragment.class.getSimpleName();

    View layout;
    FloatingActionButton fabDownload;
    RelativeLayout relativeLayoutRootLayout;
    TextView textViewTag;
    WebView webView;
    private ProgressDialog progressDialog;
    public SwipeRefreshLayout swipeRefreshLayout;
    View coordinatorLayout;
    public Snackbar snackbar;
    String questionPaperLink = "";
    int questionPaperUploaded = 0;

    int isPracticeExam = 0;
    int questionPaperIsSet = 0;
    int selectId = 0;

    public QuestionPaperQuestionPaperFragment() {
        // Required empty public constructor
    }

    public static QuestionPaperQuestionPaperFragment newInstance(int isPracticeExam, int selectId, int questionPaperIsSet) {
        Bundle bundle = new Bundle();
        bundle.putInt("is_practice_exam", isPracticeExam);
        bundle.putInt("select_id", selectId);
        bundle.putInt("question_paper_is_set", questionPaperIsSet);
        QuestionPaperQuestionPaperFragment fragment = new QuestionPaperQuestionPaperFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    private void readBundle(Bundle bundle) {
        if (bundle != null) {
            isPracticeExam = bundle.getInt("is_practice_exam");
            selectId = bundle.getInt("select_id");
            questionPaperIsSet = bundle.getInt("question_paper_is_set");
            Log.v(TAG, "is_practice_exam is "+String.valueOf(isPracticeExam));
            Log.v(TAG, "select_id is "+String.valueOf(selectId));
            Log.v(TAG, "question_paper_is_set is "+String.valueOf(questionPaperIsSet));

            getQuestionPaperQuestionSheet();
        }
    }

    private void getQuestionPaperQuestionSheet() {
        String url = URL_API + EXAMS_QUESTION_PAPER_QUESTION_SHEET_DOWNLOAD;
        VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
        if (IS_COMPRESSED > 0) {
            GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Response register " + response);
                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error;
                    String errorMessage;
                    if(snackbar != null){
                        snackbar.dismiss();
                    }
                    if (!response.isEmpty()) {
                        ResponseLinkObjectModel responseLinkObjectModel = mGson.fromJson(response, ResponseLinkObjectModel.class);
                        error = responseLinkObjectModel.isError();
                        errorMessage = responseLinkObjectModel.getErrorMessage();
                        if (error) {
                            setSnackbar("Question paper not yet generated !", "alert");
                            Log.d(TAG, "Response Error " + errorMessage);
                        } else {
                            questionPaperLink = responseLinkObjectModel.getLink();
                            questionPaperUploaded = 1;
                            setViews(getActivity());
                        }
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    if(snackbar != null){
                        snackbar.dismiss();
                    }
                    setSnackbar("Question paper not yet generated !", "alert");
                    Log.d(TAG, "Response Error " + error);
                    error.printStackTrace();
                }
            }) {

                @Override
                protected Map<String, String> getParams() throws AuthFailureError {
                    Map<String, String> params = new HashMap<String, String>();
                    params.put("user_id", USER_ID);
                    params.put("user_prime_id", String.valueOf(USER_PRIME_ID));
                    params.put("user_account_id", String.valueOf(USER_ACCOUNT_ID));
                    params.put("user_sub_account_type", USER_SUB_ACCOUNT_TYPE);
                    params.put("public_api_token", PUBLIC_API_TOKEN);
                    params.put("is_prime", IS_PRIME_STRING);
                    params.put("is_compressed", String.valueOf(IS_COMPRESSED));
                    params.put("school_id", String.valueOf(SCHOOL_ID));

                    Log.d(TAG, "user_id " + USER_ID);
                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    params.put("select_id", String.valueOf(selectId));
                    Log.d(TAG, "select_id " + String.valueOf(selectId));
                    params.put("is_practice_exam", String.valueOf(isPracticeExam));
                    Log.d(TAG, "is_practice_exam " + String.valueOf(isPracticeExam));
                    return params;
                }
            };

            gZipRequest.setRetryPolicy(new RetryPolicy() {
                @Override
                public int getCurrentTimeout() {
                    Log.d(TAG, "getCurrentTimeout called");
                    return VOLLEY_TIME_OUT_15_SECONDS;
                }

                @Override
                public int getCurrentRetryCount() {
                    Log.d(TAG, "getCurrentRetryCount called");
                    return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                }

                @Override
                public void retry(VolleyError error) throws VolleyError {
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                    Log.d(TAG, "retry called");
                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
                        /* Restart app maybe */
                        throw error;
                    }
                }
            });
            MySingleton.getInstance(getActivity()).addToRequestQueue(gZipRequest);
        } else {
            StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                @Override
                public void onResponse(String response) {
                    Log.d(TAG, "Response register " + response);
                    GsonBuilder builder = new GsonBuilder();
                    Gson mGson = builder.create();
                    boolean error;
                    String errorMessage;
                    if(snackbar != null){
                        snackbar.dismiss();
                    }
                    if (!response.isEmpty()) {
                        ResponseLinkObjectModel responseLinkObjectModel = mGson.fromJson(response, ResponseLinkObjectModel.class);
                        error = responseLinkObjectModel.isError();
                        errorMessage = responseLinkObjectModel.getErrorMessage();
                        if (error) {
                            setSnackbar("Question paper not yet generated !", "alert");
                            Log.d(TAG, "Response Error " + errorMessage);
                        } else {
                            questionPaperLink = responseLinkObjectModel.getLink();
                            questionPaperUploaded = 1;
                            setViews(getActivity());
                        }
                    }
                }
            }, new Response.ErrorListener() {
                @Override
                public void onErrorResponse(VolleyError error) {
                    
                    if(snackbar != null){
                        snackbar.dismiss();
                    }
                    setSnackbar("Question paper not yet generated !", "alert");
                    Log.d(TAG, "Response Error " + error);
                    error.printStackTrace();
                }
            }) {

                @Override
                protected Map<String, String> getParams() throws AuthFailureError {
                    Map<String, String> params = new HashMap<String, String>();
                    params.put("user_id", USER_ID);
                    params.put("user_prime_id", String.valueOf(USER_PRIME_ID));
                    params.put("user_account_id", String.valueOf(USER_ACCOUNT_ID));
                    params.put("user_sub_account_type", USER_SUB_ACCOUNT_TYPE);
                    params.put("public_api_token", PUBLIC_API_TOKEN);
                    params.put("is_prime", IS_PRIME_STRING);
                    params.put("is_compressed", String.valueOf(IS_COMPRESSED));
                    params.put("school_id", String.valueOf(SCHOOL_ID));

                    Log.d(TAG, "user_id " + USER_ID);
                    Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                    Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                    Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                    Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                    Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                    Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                    Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                    params.put("select_id", String.valueOf(selectId));
                    Log.d(TAG, "select_id " + String.valueOf(selectId));
                    params.put("is_practice_exam", String.valueOf(isPracticeExam));
                    Log.d(TAG, "is_practice_exam " + String.valueOf(isPracticeExam));
                    return params;
                }
            };

            stringRequest.setRetryPolicy(new RetryPolicy() {
                @Override
                public int getCurrentTimeout() {
                    Log.d(TAG, "getCurrentTimeout called");
                    return VOLLEY_TIME_OUT_15_SECONDS;
                }

                @Override
                public int getCurrentRetryCount() {
                    Log.d(TAG, "getCurrentRetryCount called");
                    return VOLLEY_CONNECTION_ATTEMPT_NUMBER;
                }

                @Override
                public void retry(VolleyError error) throws VolleyError {
                    VOLLEY_CONNECTION_ATTEMPT_NUMBER++;
                    Log.d(TAG, "retry called");
                    Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                    if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS) {
                        /* Restart app maybe */
                        throw error;
                    }
                }
            });
            MySingleton.getInstance(getActivity()).addToRequestQueue(stringRequest);
        }
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        layout = inflater.inflate(R.layout.fragment_question_paper_link, container, false);
        Log.d(TAG, "onCreateView of fragment");

        swipeRefreshLayout = layout.findViewById(R.id.swipe_refresh_layout);

        coordinatorLayout = getActivity().findViewById(android.R.id.content);

        relativeLayoutRootLayout = layout.findViewById(R.id.root_layout);
        webView = layout.findViewById(R.id.web_view);
        textViewTag = layout.findViewById(R.id.text_view_title);

        readBundle(getArguments());

        relativeLayoutRootLayout.setBackgroundColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorBackground()));

        fabDownload = layout.findViewById(R.id.fab_button_1);
        fabDownload.setSize(FloatingActionButton.SIZE_MINI);
        fabDownload.setBackgroundColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabDownload.show();
        fabDownload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(questionPaperIsSet > 0){
                    if(questionPaperUploaded > 0){
                        String url = questionPaperLink;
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
                    }else{
                        setSnackbar("Question sheet not yet generated","info");
                    }
                }else{
                    setSnackbar("Question paper not yet set","info");
                }
            }
        });

        setViews(getActivity());
        return layout;
    }

    private void setViews(final Context context) {
        fabDownload.setImageResource(R.drawable.ic_file_download_white_24dp);
        fabDownload.show();

        if(questionPaperIsSet > 0){
            textViewTag.setText("Question sheet -\nQuestion paper set !");
        }else{
            textViewTag.setText("Question sheet -\nQuestion paper not yet set !");
        }

        textViewTag.setTypeface(mTypefaceHeading);
        textViewTag.setTextColor(ContextCompat.getColor(textViewTag.getContext(),ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        if(questionPaperUploaded > 0){
            Log.i(TAG, "Opening PDF: " + questionPaperLink);
            webView.setVisibility(View.VISIBLE);
            webView.getSettings().setJavaScriptEnabled(true);
            webView.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
            String url = null;
            try {
                url = URLEncoder.encode(questionPaperLink, "utf-8");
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
            File folder = new File(extStorageDirectory, APP_NAME);
            folder.mkdir();
            File subFolder = new File(folder, "QuestionPaper");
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
            File pdfFile = new File(Environment.getExternalStorageDirectory()+"/" +APP_NAME+ "/QuestionPaper/" + fileName);  // -> filename = maven.pdf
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
            url = URLEncoder.encode(questionPaperLink, "utf-8");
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
