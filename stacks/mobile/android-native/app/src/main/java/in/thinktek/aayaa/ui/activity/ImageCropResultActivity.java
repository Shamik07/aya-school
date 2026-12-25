package in.thinktek.aayaa.ui.activity;

import static in.thinktek.aayaa.tools.AppConstants.APP_NAME;
import static in.thinktek.aayaa.tools.AppConstants.GUEST_SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.IMAGE_SIZE_LIMIT;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.transition.Fade;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.tasks.Continuation;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.storage.FirebaseStorage;
import in.thinktek.aayaa.tools.firebase.FirebaseServiceAdapter;
import com.google.firebase.storage.OnProgressListener;
import com.google.firebase.storage.StorageReference;
import com.google.firebase.storage.UploadTask;
import com.yalantis.ucrop.view.UCropView;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.channels.FileChannel;
import java.util.Calendar;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.Utils;

public class ImageCropResultActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView textViewAppTitle;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private AppBarLayout appBarLayout;
    private Snackbar snackbar;
    private com.github.clans.fab.FloatingActionButton fab;

    protected static final int REQUEST_STORAGE_READ_ACCESS_PERMISSION = 101;
    protected static final int REQUEST_STORAGE_WRITE_ACCESS_PERMISSION = 102;

    private AlertDialog mAlertDialog;

    public static final String TAG = ImageCropResultActivity.class.getSimpleName();

    //a Uri object to store file path
    private Uri filePath;
    private String callingClass, fileName, generatedFilePath, aspectRatioType;

    //firebase storage reference
    private StorageReference storageReference;
    private String schoolId = "school_id_" + String.valueOf(SCHOOL_ID);
    private int id = 0;

    private ProgressDialog progressDialog;

    public static void startWithUri(@NonNull Context context, @NonNull Uri uri) {
        Intent intent = new Intent(context, ImageCropResultActivity.class);
        intent.setData(uri);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        switch (USER_SUB_ACCOUNT_TYPE) {
            case "MaleStudent":
            case "Student":
            case "MaleStudentSr": {
                setTheme(R.style.MaleStudentTheme);
            }
            break;
            case "FemaleStudent":
            case "FemaleStudentSr": {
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
            case "Main": {
                setTheme(R.style.MainTheme);
            }
            break;
            case "Trustee": {
                setTheme(R.style.Trustee);
            }
            break;
            case "Restart": {
                //setTheme(R.style.GuestTheme);
                Intent i = getBaseContext().getPackageManager()
                        .getLaunchIntentForPackage(getBaseContext().getPackageName());
                if (i != null) {
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                }
                startActivity(i);
            }
            break;
            default: {
                //setTheme(R.style.GuestTheme);
                Intent i = getBaseContext().getPackageManager()
                        .getLaunchIntentForPackage(getBaseContext().getPackageName());
                if (i != null) {
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                }
                startActivity(i);
            }
            break;
        }

        if (Utils.hasLollipop()) requestWindowFeature(Window.FEATURE_CONTENT_TRANSITIONS);
        super.onCreate(savedInstanceState);
        if (Utils.hasLollipop()) {
            getWindow().setEnterTransition(new Fade());
        }

        setContentView(R.layout.activity_image_crop_result);

        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(AppConstants.DAY_NIGHT_MODE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(ContextCompat.getColor(this, ColorProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
        }

        toolbar = (Toolbar) findViewById(R.id.toolbar);
        textViewAppTitle = (TextView) findViewById(R.id.text_view_app_title);
        textViewAppTitle.setTypeface(mTypefaceHeading);
        coordinatorLayout = (CoordinatorLayout) findViewById(R.id.root_layout);
        appBarLayout = (AppBarLayout) findViewById(R.id.app_bar_layout);
        fab = (com.github.clans.fab.FloatingActionButton) findViewById(R.id.fab);
        fab.setColorNormal(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        fab.setColorPressed(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fab.setImageResource(R.drawable.ic_check_white_24dp);

        filePath = getIntent().getData();
        callingClass = getIntent().getStringExtra("calling_class");
        fileName = getIntent().getStringExtra("file_name");
        aspectRatioType = getIntent().getStringExtra("aspect_ratio_type");
        id = getIntent().getIntExtra("id",0);

        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false); // Remove default App Title in Appbar
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Back Button
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        toolbar.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        fab.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        // Toolbar will now take on default Action Bar characteristics

        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                progressDialog = new ProgressDialog(ImageCropResultActivity.this);
                progressDialog.setTitle("Upload image");
                progressDialog.setMessage("Uploading ....");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();
                uploadFile(view.getContext());
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }

        try {
            UCropView uCropView = (UCropView) findViewById(R.id.ucrop);
            uCropView.getCropImageView().setImageUri(filePath, null);
            uCropView.getOverlayView().setShowCropFrame(false);
            uCropView.getOverlayView().setShowCropGrid(false);
            uCropView.getOverlayView().setDimmedColor(Color.TRANSPARENT);
        } catch (Exception e) {
            Log.e(TAG, "setImageUri", e);
            Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show();
        }

        final BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        BitmapFactory.decodeFile(new File(getIntent().getData().getPath()).getAbsolutePath(), options);

        storageReference = FirebaseServiceAdapter.getStorageReference(this);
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
    public boolean onCreateOptionsMenu(Menu menu) {
        if (pendingIntroAnimation) {
            pendingIntroAnimation = false;
            startIntroAnimation();
        }
        getMenuInflater().inflate(R.menu.menu_result, menu);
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

    /**
     * Hide alert dialog if any.
     */
    @Override
    protected void onStop() {
        super.onStop();
        if (mAlertDialog != null && mAlertDialog.isShowing()) {
            mAlertDialog.dismiss();
        }
    }


    /**
     * Requests given permission.
     * If the permission has been denied previously, a Dialog will prompt the user to grant the
     * permission, otherwise it is requested directly.
     */
    protected void requestPermission(final String permission, String rationale, final int requestCode) {
        if (ActivityCompat.shouldShowRequestPermissionRationale(this, permission)) {
            showAlertDialog(getString(R.string.permission_title_rationale), rationale,
                    new DialogInterface.OnClickListener() {
                        @Override
                        public void onClick(DialogInterface dialog, int which) {
                            ActivityCompat.requestPermissions(ImageCropResultActivity.this,
                                    new String[]{permission}, requestCode);
                        }
                    }, getString(R.string.label_ok), null, getString(R.string.label_cancel));
        } else {
            ActivityCompat.requestPermissions(this, new String[]{permission}, requestCode);
        }
    }

    /**
     * This method shows dialog with given title & message.
     * Also there is an option to pass onClickListener for positive & negative button.
     *
     * @param title                         - dialog title
     * @param message                       - dialog message
     * @param onPositiveButtonClickListener - listener for positive button
     * @param positiveText                  - positive button text
     * @param onNegativeButtonClickListener - listener for negative button
     * @param negativeText                  - negative button text
     */
    protected void showAlertDialog(@Nullable String title, @Nullable String message,
                                   @Nullable DialogInterface.OnClickListener onPositiveButtonClickListener,
                                   @NonNull String positiveText,
                                   @Nullable DialogInterface.OnClickListener onNegativeButtonClickListener,
                                   @NonNull String negativeText) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(title);
        builder.setMessage(message);
        builder.setPositiveButton(positiveText, onPositiveButtonClickListener);
        builder.setNegativeButton(negativeText, onNegativeButtonClickListener);
        mAlertDialog = builder.show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_download) {
            saveCroppedImage();
        } else if (item.getItemId() == android.R.id.home) {
            onBackPressed();
        }
        return super.onOptionsItemSelected(item);
    }


    /**
     * Callback received when a permissions request has been completed.
     */
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        switch (requestCode) {
            case REQUEST_STORAGE_WRITE_ACCESS_PERMISSION:
                if (grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    saveCroppedImage();
                }
                break;
            default:
                super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        }
    }

    private void saveCroppedImage() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE,
                    getString(R.string.permission_write_storage_rationale),
                    REQUEST_STORAGE_WRITE_ACCESS_PERMISSION);
        } else {
            Uri imageUri = getIntent().getData();
            if (imageUri != null && imageUri.getScheme().equals("file")) {
                try {
                    copyFileToDownloads(getIntent().getData());
                } catch (Exception e) {
                    Toast.makeText(ImageCropResultActivity.this, e.getMessage(), Toast.LENGTH_SHORT).show();
                    Log.e(TAG, imageUri.toString(), e);
                }
            } else {
                //  Toast.makeText(ImageCropResultActivity.this, getString(R.string.toast_unexpected_error), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void uploadFile(Context context) {
        filePath = getIntent().getData();
        if (filePath != null) {
            File f = new File(filePath.getPath());
            long size = f.length();
            Log.d(TAG, "File size is "+String.valueOf(size));
            if (IMAGE_SIZE_LIMIT >= size) {
                General.setFirebaseStorageSize(context,size);
                StorageReference riversRef = storageReference.child("images");
                if (filePath != null) {
                    switch (callingClass) {
                        case "CreateEditViewDivisionImageActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("division_image").child(fileName);
                        }break;

                        case "CreateEditViewExStudentDivisionActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("ex_student_division").child(fileName);
                        }break;

                        case "CreateEditViewExStudentClassActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("ex_student_class").child(fileName);
                        }break;

                        case "CreateEditViewExStudentApplicationActivity": {
                            riversRef = storageReference.child("images").child("guest_school_id_"+String.valueOf(GUEST_SCHOOL_ID)).child(fileName);
                        }break;

                        case "CreateEditViewConversationGameQuestionActivity": {
                            riversRef = storageReference.child("images").child("conversation_questions").child(fileName);
                        }break;

                        case "CreateEditViewGuestSchoolFounderActivity": {
                            riversRef = storageReference.child("images").child("guest_school_id_"+String.valueOf(GUEST_SCHOOL_ID)).child(fileName);
                        }break;

                        case "CreateEditViewGuestSchoolHomeActivity": {
                            riversRef = storageReference.child("images").child("guest_school_id_"+String.valueOf(GUEST_SCHOOL_ID)).child(fileName);
                        }break;

                        case "CreateEditViewGuestSchoolGalleryImageActivity": {
                            riversRef = storageReference.child("images").child("guest_school_id_"+String.valueOf(GUEST_SCHOOL_ID)).child(fileName);
                        }break;

                        case "CreateEditViewHelpActivity": {
                            riversRef = storageReference.child("images").child("help").child(fileName);
                        }break;

                        case "CreateEditViewEnquiryActivity": {
                            riversRef = storageReference.child("images").child("enquiries").child("guest_school_id_" + String.valueOf(GUEST_SCHOOL_ID)).child(USER_ACCOUNT_TYPE).child(fileName);
                        }break;

                        case "CreateEditViewSchoolBusActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("school_bus").child(fileName);
                        }break;

                        case "CreateEditViewDiscussActivity": {
                            if(IS_PRIME){
                                riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("discuss").child(fileName);
                            }else{
                                riversRef = storageReference.child("images").child("discuss").child(fileName);
                            }
                        }break;

                        case "SessionChatActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("session").child("chat").child(fileName);
                        }break;

                        case "AssignChatActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("assign").child("chat").child(fileName);
                        }break;

                        case "PlanChatActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("plan").child("chat").child(fileName);
                        }break;

                        case "CreateEditViewChatActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("chat").child(fileName);
                        }break;

                        case "CreateEditViewEventItineraryActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("event").child("itinerary").child(fileName);
                        }break;

                        case "CreateEditViewEventImageActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("event").child(fileName);
                        }break;

                        case "CreateEditViewEventActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("event").child(fileName);
                        }break;

                        case "CreateEditViewClubImageActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("club").child(fileName);
                        }break;

                        case "CreateEditViewClubActivityTitle": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("club").child("title").child(fileName);
                        }break;

                        case "CreateEditViewClubActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("club").child(fileName);
                        }break;

                        case "CreateEditViewPlanActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("plan").child(fileName);
                        }break;

                        case "CreateEditViewAssignActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("assign").child(fileName);
                        }break;

                        case "CreateEditViewNewsPageActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("news").child("pages").child(fileName);
                        }break;

                        case "CreateEditViewNewsActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("news").child(fileName);
                        }break;

                        case "CreateEditViewExamActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("exam").child(fileName);
                        }break;

                        case "CreateEditViewExamMainActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("main_exam").child(fileName);
                        }break;

                        case "CreateEditViewNoticeActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("notice").child(fileName);
                        }break;

                        case "CreateEditViewHolidayActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("holiday").child(fileName);
                        }break;

                        case "CreateEditViewQuestionBankQuestionActivity": {
                            riversRef = storageReference.child("images").child("question_bank");
                        }break;

                        case "CreateEditViewManageContentReviewActivity": {
                            riversRef = storageReference.child("images").child("review");
                        }break;

                        case "CreateEditViewManageContentQuizActivity": {
                            riversRef = storageReference.child("images").child("quiz");
                        }break;

                        case "CreateEditViewManageContentVideosActivity": {
                            riversRef = storageReference.child("_school_id_"+String.valueOf(SCHOOL_ID)).child("library").child("video");
                        }break;

                        case "CreateEditViewManageContentGamesActivity": {
                            riversRef = storageReference.child("_school_id_"+String.valueOf(SCHOOL_ID)).child("library").child("game");
                        }break;

                        case "CreateEditViewManageContentBooksActivity": {
                            riversRef = storageReference.child("_school_id_"+String.valueOf(SCHOOL_ID)).child("library").child("book");
                        }break;

                        case "CreateEditViewManageContentAppsActivity": {
                            riversRef = storageReference.child("_school_id_"+String.valueOf(SCHOOL_ID)).child("library").child("app");
                        }break;

                        case "CreateEditViewManageUsersStudentActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("student").child(fileName);
                        }break;

                        case "CreateEditViewManageUsersGuardianActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("guardian").child(fileName);
                        }break;

                        case "CreateEditViewManageUsersTeacherActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("teacher").child(fileName);
                        }break;

                        case "CreateEditViewManageUsersStaffActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("staff").child(fileName);
                        }break;

                        case "CreateEditViewManageUsersPrincipalActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("principal").child(fileName);
                        }break;

                        case "CreateEditViewManageUsersTrusteeActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("trustee").child(fileName);
                        }break;

                        case "CreateEditViewManageUsersExStudentActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("exStudent").child(fileName);
                        }break;

                        case "CreateEditViewDivisionActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("division").child(fileName);
                        }break;

                        case "CreateEditViewClassActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("class").child(fileName);
                        }break;

                        case "CreateEditManageSubscriptionsClientActivity": {
                            riversRef = storageReference.child("primary_school_admin_image").child("guest_school_"+String.valueOf(id)).child(fileName);
                        }break;

                        case "VacanciesChatActivity": {
                            riversRef = storageReference.child("images").child("vacancy").child("chat").child(fileName);
                        }break;

                        case "CreateEditJobPostingActivity": {
                            riversRef = storageReference.child("app").child("images").child("vacancy").child(fileName);
                        }break;

                        case "CreateEditViewManageSchoolsGuestSchoolActivity": {
                            riversRef = storageReference.child("app").child("images").child("school").child("guest").child(fileName);
                        }break;

                        case "ChatActivity": {
                            riversRef = storageReference.child("images").child("school_id_"+String.valueOf(SCHOOL_ID)).child("chat").child(fileName);
                        }break;

                        case "ClientShamikChatActivity": {
                            riversRef = storageReference.child("images").child("client_support").child("chat").child(fileName);
                        }break;

                        case "CreateEditClientShamikActivity": {
                            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("Guest")) {
                                riversRef = storageReference.child("images").child("client_support").child(fileName);
                            }else{
                                riversRef = storageReference.child("images").child("school_id_" + String.valueOf(SCHOOL_ID)).child("client_support").child(USER_ACCOUNT_TYPE).child(fileName);//fileName
                            }
                        }break;

                        case "CreateEditViewManageContentGifCategoriesActivity": {
                            riversRef = storageReference.child("app").child("images").child("gifCategory").child(fileName);
                        }break;

                        case "CreateEditManageSubscriptionsPlanActivity": {
                            riversRef = storageReference.child("app").child("images").child("subscriptionPlan").child(fileName);
                        }break;

                        case "CreateEditAppStructureStreamActivity": {
                            riversRef = storageReference.child("app").child("images").child("stream").child(fileName);
                        }break;

                        case "CreateEditAppStructureCoursesActivity": {
                            riversRef = storageReference.child("app").child("images").child("course").child(fileName);
                        }break;

                        case "CreateEditAppStructureCourseSemActivity": {
                            riversRef = storageReference.child("app").child("images").child("courseSem").child(fileName);
                        }break;

                        case "CreateEditAppStructureCourseUnitActivity": {
                            riversRef = storageReference.child("app").child("images").child("courseUnit").child(fileName);
                        }break;

                        case "CreateEditAppStructureCourseYearActivity": {
                            riversRef = storageReference.child("app").child("images").child("courseYear").child(fileName);
                        }break;

                        case "CreateEditAppStructureSubjectActivity": {
                            riversRef = storageReference.child("app").child("images").child("subject").child(fileName);
                        }break;

                        case "CreateEditAppStructureChaptersActivity": {
                            riversRef = storageReference.child("app").child("images").child("chapter").child(fileName);
                        }break;

                        case "CreateEditBatchActivity": {
                            riversRef = storageReference.child("images").child(schoolId).child("records").child("batch").child(fileName);
                        }break;

                        case "SelfUserProfileActivity": {
                            Log.d(TAG, "Upload aspectRatioType " + aspectRatioType);
                            if (aspectRatioType.equalsIgnoreCase("Square")) {
                                riversRef = storageReference.child("images").child(schoolId).child("profile").child("square").child(fileName);
                            } else {
                                riversRef = storageReference.child("images").child(schoolId).child("profile").child("rectangle").child(fileName);
                            }
                        }break;
                    }

                    final StorageReference riversRefTemp = riversRef;

                    riversRefTemp.putFile(filePath)
                            .addOnProgressListener(new OnProgressListener<UploadTask.TaskSnapshot>() {
                                @Override
                                public void onProgress(UploadTask.TaskSnapshot taskSnapshot) {
                                    double progress = (100.0 * taskSnapshot.getBytesTransferred()) / taskSnapshot.getTotalByteCount();
                                    fab.setProgress((int) progress, true);
                                }
                            })
                            .continueWithTask(new Continuation<UploadTask.TaskSnapshot, Task<Uri>>() {
                                @Override
                                public Task<Uri> then(@NonNull Task<UploadTask.TaskSnapshot> task) throws Exception {
                                    // Forward any exceptions
                                    if (!task.isSuccessful()) {
                                        throw task.getException();
                                    }
                                    Log.d(TAG, "uploadFromUri: upload success");
                                    // Request the public download URL
                                    return riversRefTemp.getDownloadUrl();
                                }
                            })
                            .addOnSuccessListener(new OnSuccessListener<Uri>() {
                                @Override
                                public void onSuccess(@NonNull Uri downloadUri) {
                                    fab.hideProgress();

                                    generatedFilePath = downloadUri.toString();
                                    Log.d(TAG, "File path is " + generatedFilePath);

                                    if(progressDialog != null){
                                        progressDialog.dismiss();
                                    }

                                    Intent intent = new Intent();
                                    intent.putExtra("file_path", generatedFilePath);
                                    Log.d(TAG, "Upload path ImageCropResultActivity " + generatedFilePath);
                                    setResult(RESULT_OK, intent);
                                    finish();
                                }
                            })
                            .addOnFailureListener(new OnFailureListener() {
                                @Override
                                public void onFailure(@NonNull Exception exception) {
                                    Toast.makeText(getApplicationContext(), exception.getMessage(), Toast.LENGTH_LONG).show();
                                    if(progressDialog != null){
                                        progressDialog.dismiss();
                                    }
                                }
                            });

                } else {
                    setSnackbar("Something went wrong while uploading the image. Please try again", "alert");
                }
            }else {
                setSnackbar("Image size limit. Please select a smaller image.", "alert");
            }
        }
    }

    private void copyFileToDownloads(Uri croppedFileUri) throws Exception {
        String downloadsDirectoryPath = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS).getAbsolutePath() +"/"+APP_NAME+"/Images/";
        String filename = String.format("%d_%s", Calendar.getInstance().getTimeInMillis(), croppedFileUri.getLastPathSegment());

        File saveFile = new File(downloadsDirectoryPath, filename);

        FileInputStream inStream = new FileInputStream(new File(croppedFileUri.getPath()));
        FileOutputStream outStream = new FileOutputStream(saveFile);
        FileChannel inChannel = inStream.getChannel();
        FileChannel outChannel = outStream.getChannel();
        inChannel.transferTo(0, inChannel.size(), outChannel);
        inStream.close();
        outStream.close();

        //showNotification(saveFile);

    }
}
