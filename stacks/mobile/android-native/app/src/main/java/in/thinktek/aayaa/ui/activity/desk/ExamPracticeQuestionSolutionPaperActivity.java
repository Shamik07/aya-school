package in.thinktek.aayaa.ui.activity.desk;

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
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.transition.Fade;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.webkit.SslErrorHandler;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.io.File;
import java.io.IOException;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.FileDownloader;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.Utils;

public class ExamPracticeQuestionSolutionPaperActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView textViewAppTitle;
    private boolean pendingIntroAnimation;
    private ProgressDialog mProgressDialog;
    CoordinatorLayout coordinatorLayout;
    AppBarLayout appBarLayout;
    Snackbar snackbar;
    FloatingActionButton fabDownload;
    WebView webView;
    String url = "0B0TWwThhXQHUNnIyTDNJTkxzX0U";
    private ProgressDialog progressDialog;
    String paperLink = "", activityTitle = "", examPracticeName = "";
    int isQuestionPaper = 0;

    private static final int REQUEST_CODE = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        switch (USER_SUB_ACCOUNT_TYPE) {
            case "MaleStudent":
            case "Student":
            case "MaleStudentSr":{
                setTheme(R.style.MaleStudentTheme);
            }
            break;
            case "FemaleStudent":
            case "FemaleStudentSr":{
                setTheme(R.style.FemaleStudentTheme);
            }
            break;
            case "Teacher":
            case "TeacherTypeA":
            case "TeacherTypeB": {
                setTheme(R.style.TeacherTheme);
            }
            break;
            case "GuardianTypeA":
            case "GuardianTypeB": {
                setTheme(R.style.GuardianTheme);
            }
            break;
            case "StaffTypeA":
            case "StaffTypeB":
            case "StaffTypeC":
            case "StaffTypeD": {
                setTheme(R.style.StaffTheme);
            }
            break;
            case "Principal": {
                setTheme(R.style.PrincipalTheme);
            }
            break;
            case "ExStudentMale": {
                setTheme(R.style.ExStudentMaleTheme);
            }
            break;
            case "ExStudentFemale": {
                setTheme(R.style.ExStudentFemaleTheme);
            }
            break;
            case "SchoolAdmin": {
                setTheme(R.style.SchoolAdmin);
            }
            break;
            case "Guest": {
                setTheme(R.style.GuestTheme);
            }
            break;
            default: {
                setTheme(R.style.GuestTheme);
            }
            break;
        }

        if (Utils.hasLollipop()) requestWindowFeature(Window.FEATURE_CONTENT_TRANSITIONS);
        super.onCreate(savedInstanceState);
        if (Utils.hasLollipop()) {
            getWindow().setEnterTransition(new Fade());
        }

        setContentView(R.layout.activity_assignment_view_student_submission);
        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(ContextCompat.getColor(this, ColorProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
        }

        paperLink = getIntent().getStringExtra("paper_link");
        activityTitle = getIntent().getStringExtra("activity_title");
        examPracticeName = getIntent().getStringExtra("exam_practice_name");
        isQuestionPaper = getIntent().getIntExtra("is_question_paper",0);

        toolbar = (Toolbar) findViewById(R.id.toolbar);
        textViewAppTitle = (TextView) findViewById(R.id.text_view_app_title);
        coordinatorLayout = (CoordinatorLayout) findViewById(R.id.root_layout);
        appBarLayout = (AppBarLayout) findViewById(R.id.app_bar_layout);
        fabDownload = (FloatingActionButton) findViewById(R.id.fab_download);

        toolbar.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        appBarLayout.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        coordinatorLayout.setBackground(ContextCompat.getDrawable(this,
                ColorProvider.DrawableRootLayoutBackground(USER_SUB_ACCOUNT_TYPE)));

        textViewAppTitle.setText(activityTitle);
        textViewAppTitle.setTypeface(mTypefaceHeading);
        textViewAppTitle.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));

        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false); // Remove default App Title in Appbar
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Back Button
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        toolbar.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        fabDownload.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        // Toolbar will now take on default Action Bar characteristics

        fabDownload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                //Snackbar.make(view, "Replace with your own action", Snackbar.LENGTH_LONG)
                //       .setAction("Action", null).show();
                String title = "";
                if(isQuestionPaper > 0){
                    title = examPracticeName.replaceAll(" ", "_").toLowerCase();
                    title = title+"_question_paper.pdf";
                }else{
                    title = examPracticeName.replaceAll(" ", "_").toLowerCase();
                    title = title+"_answer_paper.pdf";
                }

                new ExamPracticeQuestionSolutionPaperActivity.DownloadFile().execute("https://drive.google.com/uc?export=download&id="+paperLink, title);
                /*
                File pdfFile = new File(Environment.getExternalStorageDirectory() + "/Aayaa/" + "test.doc");  // -> filename = maven.pdf
                Uri path = Uri.fromFile(pdfFile);
                Intent pdfIntent = new Intent(Intent.ACTION_VIEW);
                pdfIntent.setDataAndType(path, "application/msword");
                pdfIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

                try{
                    startActivity(pdfIntent);
                }catch(ActivityNotFoundException e){
                    Toast.makeText(ViewAssignmentActivity.this, "No Application available to view file", Toast.LENGTH_SHORT).show();
                }
                */
                //finish();//finishing activity
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }

        // http://www4.ncsu.edu/~tsmorril/papers/AAA-Dur-Morrill.pdf
        // http://www.collinsed.com/PDFs/225-B_TOC_preview.pdf
        // http://www.scenichudson.org/sites/default/files/sh_climate_change.pdf
        // http://www-tc.pbs.org/now/classroom/global-warming-lesson-plan.pdf

        // xlsx https://drive.google.com/open?id=0B0TWwThhXQHUalp5T19wNVdGMmc
        // pdf https://drive.google.com/open?id=0B0TWwThhXQHUY2hsNS1GTW1reDA
        // pdf https://drive.google.com/open?id=0B0TWwThhXQHUUlRHNGRwR0pYYjA
        // pdf https://drive.google.com/open?id=0B0TWwThhXQHUTWRQZGdSay03d1E
        // doc https://drive.google.com/open?id=0B0TWwThhXQHUQk9XbVpJRUJrYms
        // pdf https://drive.google.com/open?id=0B0TWwThhXQHUYmctTWhGV0JFek0
        // doc https://drive.google.com/open?id=0B0TWwThhXQHUb0Q1cnFfZXh2aVU  //
        // pdf https://drive.google.com/open?id=0B0TWwThhXQHUSUpQR21ZdW9YTjg
        // pdf https://drive.google.com/open?id=0B0TWwThhXQHUQTN1eWcyMUNzSDg
        // ppt https://drive.google.com/open?id=0B0TWwThhXQHUNnIyTDNJTkxzX0U
        // ppt https://drive.google.com/open?id=0B0TWwThhXQHUaUVYMHFNX1doR2M


        webView = (WebView) findViewById(R.id.web_view);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.loadUrl("https://drive.google.com/open?id="+paperLink);  // https://docs.google.com/viewer?embedded=true&url=http://www.runfreeordie.com/right_to_know.pdf
        //webView.loadUrl("https://docs.google.com/viewer?embedded=true&url=https://drive.google.com/open?id=0B0TWwThhXQHUb0Q1cnFfZXh2aVU");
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

    private void showProgressDialog() {
        if (mProgressDialog == null) {
            mProgressDialog = new ProgressDialog(this);
            mProgressDialog.setMessage(getString(R.string.downloading));
            mProgressDialog.setIndeterminate(true);
        }
        mProgressDialog.show();
    }

    private void hideProgressDialog() {
        if (mProgressDialog != null && mProgressDialog.isShowing()) {
            mProgressDialog.hide();
        }
    }

    private class DownloadFile extends AsyncTask<String, Void, Void> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            showProgressDialog();
        }

        @Override
        protected Void doInBackground(String... strings) {
            String fileUrl = strings[0];   // -> http://maven.apache.org/maven-1.x/maven.pdf
            String fileName = strings[1];  // -> maven.pdf
            String extStorageDirectory = Environment.getExternalStorageDirectory().toString();
            File folder = new File(extStorageDirectory, "Aya");
            folder.mkdir();
            File subFolder = new File(folder, "PracticeExams");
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
            String title = "";
            if(isQuestionPaper > 0){
                title = examPracticeName.replaceAll(" ", "_").toLowerCase();
                title = title+"_question_paper.pdf";
            }else{
                title = examPracticeName.replaceAll(" ", "_").toLowerCase();
                title = title+"_answer_paper.pdf";
            }

            File pdfFile = new File(Environment.getExternalStorageDirectory() + "/Aya/PracticeExams/" + title);  // -> filename = maven.pdf
            Uri path = Uri.fromFile(pdfFile);
            Intent pdfIntent = new Intent(Intent.ACTION_VIEW);
            //pdfIntent.setDataAndType(path, "application/msword");
            //pdfIntent.setDataAndType(path, "application/vnd.ms-powerpoint");
            pdfIntent.setDataAndType(path, "application/pdf");
            //pdfIntent.setDataAndType(path, "image/jpeg");
            //pdfIntent.setDataAndType(path, "text/plain"); // txt
            //pdfIntent.setDataAndType(path, "application/vnd.ms-excel");
            //pdfIntent.setDataAndType(path, "application/x-wav"); // mp3
            //pdfIntent.setDataAndType(path, "video/*"); // 3gp and mpg
            pdfIntent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);

            try{
                startActivity(pdfIntent);
            }catch(ActivityNotFoundException e){
                Toast.makeText(ExamPracticeQuestionSolutionPaperActivity.this, "No Application available to view file", Toast.LENGTH_SHORT).show();
            }

            hideProgressDialog();
        }
    }

    private void startIntroAnimation() {

        int actionbarSize = Utils.dpToPx(56);
        toolbar.setTranslationY(-actionbarSize);
        textViewAppTitle.setTranslationY(-actionbarSize);

        toolbar.animate()
                .translationY(0)
                .setDuration(AppConstants.ANIM_DURATION_TOOLBAR)
                .setStartDelay(300);
        textViewAppTitle.animate()
                .translationY(0)
                .setDuration(AppConstants.ANIM_DURATION_TOOLBAR)
                .setStartDelay(400);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            // Respond to the action bar's Up/Home button
            case android.R.id.home:
                finish();
                return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (pendingIntroAnimation) {
            pendingIntroAnimation = false;
            startIntroAnimation();
        }
        return true;
    }

    public void setSnackbar(String message, String type) {
        snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                .setAction("Action", null);
        switch (type) {
            case "alert":
                General.ColoredSnackbar.alert(snackbar).show();
                break;
            case "info":
                General.ColoredSnackbar.info(snackbar).show();
                break;
            case "warning":
                General.ColoredSnackbar.warning(snackbar).show();
                break;
            case "confirm":
                General.ColoredSnackbar.confirm(snackbar).show();
                break;
            default:
                General.ColoredSnackbar.info(snackbar).show();
                break;
        }
    }

    @Override
    public void onBackPressed() {
        finish();//finishing activity
    }

}
