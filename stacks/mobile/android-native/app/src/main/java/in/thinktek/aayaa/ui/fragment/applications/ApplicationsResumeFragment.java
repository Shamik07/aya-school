package in.thinktek.aayaa.ui.fragment.applications;


import static in.thinktek.aayaa.tools.AppConstants.CANDIDATE_HAS_JOB_PROFILE;
import static in.thinktek.aayaa.tools.AppConstants.CANDIDATE_HAS_RESUME;
import static in.thinktek.aayaa.tools.AppConstants.CANDIDATE_RESUME_LINK;
import static in.thinktek.aayaa.tools.AppConstants.GOOGLE_DOCS_URL_PATH;
import static in.thinktek.aayaa.tools.AppConstants.IS_VIEWING_CANDIDATE;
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
import androidx.cardview.widget.CardView;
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
import in.thinktek.aayaa.ui.activity.createEditView.applications.CreateEditApplicationResumeActivity;

/**
 * A simple {@link Fragment} subclass.
 */
public class ApplicationsResumeFragment extends Fragment {

    public static final String TAG = ApplicationsResumeFragment.class.getSimpleName();

    View layout;
    FloatingActionButton fabDownload, fabResume;
    RelativeLayout relativeLayoutRootLayout;
    TextView textViewResumeTag;
    WebView webView;
    private ProgressDialog progressDialog;
    public SwipeRefreshLayout swipeRefreshLayout;
    String currentCandidateResumeLink = "";
    View coordinatorLayout;
    public Snackbar snackbar;
    private CardView cardViewDetails;

    public ApplicationsResumeFragment() {
        // Required empty public constructor
    }

    
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        layout = inflater.inflate(R.layout.fragment_applications_resume, container, false);
        Log.d("FragmentLifecycleTest", "onCreateView of fragment "+TAG);

        cardViewDetails = layout.findViewById(R.id.card_view_details);
        
        swipeRefreshLayout = layout.findViewById(R.id.swipe_refresh_layout);

        coordinatorLayout = getActivity().findViewById(android.R.id.content);

        relativeLayoutRootLayout = layout.findViewById(R.id.root_layout);
        webView = layout.findViewById(R.id.web_view);
        textViewResumeTag = layout.findViewById(R.id.text_view_resume_title);

        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(cardViewDetails.getContext(),
                ColorProvider.ColorCardBackground()));
        cardViewDetails.setRadius(cardViewDetails.getContext().getResources().getDimension(
                R.dimen.card_elevation));
        cardViewDetails.setCardElevation(cardViewDetails.getContext().getResources().getDimension(
                R.dimen.card_radius));
        cardViewDetails.setUseCompatPadding(false);

        relativeLayoutRootLayout.setBackgroundColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorBackground()));
        textViewResumeTag.setTypeface(mTypefaceHeading);
        textViewResumeTag.setTextColor(ContextCompat.getColor(textViewResumeTag.getContext(),ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        Log.i(TAG, "Opening PDF: " + CANDIDATE_RESUME_LINK);

        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
        String url = null;
        try {
            url = URLEncoder.encode(CANDIDATE_RESUME_LINK, "utf-8");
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

        currentCandidateResumeLink = CANDIDATE_RESUME_LINK;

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

        fabResume = layout.findViewById(R.id.fab_button_1);
        fabResume.setBackgroundColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabResume.show();
        fabResume.setSize(FloatingActionButton.SIZE_MINI);
        fabResume.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(CANDIDATE_HAS_JOB_PROFILE > 0){
                    Intent intent = new Intent(view.getContext(), CreateEditApplicationResumeActivity.class);
                    if(CANDIDATE_HAS_RESUME > 0){
                        intent.putExtra("type","update");
                    }else{
                        intent.putExtra("type","create");
                    }
                    getActivity().overridePendingTransition(R.anim.open_next, R.anim.close_main);
                    startActivity(intent);
                }else{
                    setSnackbar("Please create your bio before uploading your resume !","info");
                }
            }
        });


        fabDownload = layout.findViewById(R.id.fab_button_2);
        fabDownload.setSize(FloatingActionButton.SIZE_MINI);
        fabDownload.setBackgroundColor(ContextCompat.getColor(getActivity(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabDownload.show();
        fabDownload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                /*DateFormat df = new SimpleDateFormat("yyyy-MM-dd_hh:mm:ss");
                df.setTimeZone(TimeZone.getTimeZone("IST"));
                String filename = "aya_your_resume"+"_"+USER_ID+"_"+df.format(new Date())+".pdf";
                new downloadFile().execute(url, filename);*/

                /*DateFormat df = new SimpleDateFormat("yyyy-MM-dd_hh:mm:ss");
                String prefix = "aya_your_resume"+"_"+USER_ID+"_"+df.format(new Date());
                String suffix = ".pdf";
                FirebaseStorage storage = FirebaseStorage.getInstance();
                StorageReference httpsReference = storage.getReferenceFromUrl(RESUME_LINK);
                File localFile = null;
                try {
                    localFile = File.createTempFile(prefix, suffix);
                    httpsReference.getFile(localFile).addOnSuccessListener(new OnSuccessListener<FileDownloadTask.TaskSnapshot>() {
                        @Override
                        public void onSuccess(FileDownloadTask.TaskSnapshot taskSnapshot) {
                            // Local temp file has been created
                            setSnackbar("Resume downloaded successfully !","confirm");
                        }
                    }).addOnFailureListener(new OnFailureListener() {
                        @Override
                        public void onFailure(@NonNull Exception exception) {
                            // Handle any errors
                            setSnackbar("Resume downloaded failed !","alert");
                        }
                    });
                } catch (IOException e) {
                    e.printStackTrace();
                }*/

                String url = CANDIDATE_RESUME_LINK; // "http://52.29.164.171/Aayaa/public/api/plan";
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
        if(CANDIDATE_HAS_RESUME > 0){
            fabResume.setImageResource(R.drawable.ic_edit_white_24dp);

            fabDownload.setImageResource(R.drawable.ic_file_download_white_24dp);
            textViewResumeTag.setText("Your resume - ");
            webView.setVisibility(View.VISIBLE);
            if(IS_VIEWING_CANDIDATE){
                fabDownload.hide();
            }else{
                fabDownload.show();
            }
        }else{
            fabResume.setImageResource(R.drawable.ic_add_white_24dp);
            fabDownload.hide();
            webView.setVisibility(View.GONE);
            textViewResumeTag.setText("Your resume - Not uploaded yet. Please click the add button to upload your resume");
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
        Log.d("FragmentLifecycleTest", "onResume of fragment "+TAG);
        if(!currentCandidateResumeLink.equalsIgnoreCase(CANDIDATE_RESUME_LINK)){
            currentCandidateResumeLink = CANDIDATE_RESUME_LINK;
            webView.getSettings().setJavaScriptEnabled(true);
            webView.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
            String url = null;
            try {
                url = URLEncoder.encode(CANDIDATE_RESUME_LINK, "utf-8");
            } catch (UnsupportedEncodingException e) {
                e.printStackTrace();
            }
          //  String path = "http://docs.google.com/gview?embedded=true&url=" + url;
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
        }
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
