package in.thinktek.aayaa.ui.activity;

import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.PorterDuff;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.transition.Fade;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountGuardian;
import in.thinktek.aayaa.tools.AnimationHelper;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.tools.Utils;

public class StudentActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView textViewAppTitle;
    private boolean pendingIntroAnimation;
    CoordinatorLayout coordinatorLayout;
    AppBarLayout appBarLayout;
    Snackbar snackbar;
    FloatingActionButton fabSend;
    private SharedPreferences sharedPreferences;
    int currentTheme = 1;
    public static final String TAG = StudentActivity.class.getSimpleName();

    CardView cardViewImage;
    SquareLayout squareLayoutImage;
    ImageView imageViewImage;

    CardView cardViewDetails;
    TextInputLayout textInputLayoutName;
    EditText editTextName;
    TextInputLayout textInputLayoutRollNumber;
    EditText editTextRollNumber;
    TextInputLayout textInputLayoutAbb;
    EditText editTextAbb;
    TextInputLayout textInputLayoutClassTeacher;
    EditText editTextClassTeacher;
    TextInputLayout textInputLayoutDivision;
    EditText editTextDivision;
    TextInputLayout textInputLayoutClass;
    EditText editTextClass;
    TextInputLayout textInputLayoutPhoneNumber;
    EditText editTextPhoneNumber;
    FloatingActionButton fabPhoneNumber;
    TextInputLayout textInputLayoutEmailAddress;
    EditText editTextEmailAddress;
    FloatingActionButton fabEmailAddress;
    TextInputLayout textInputLayoutSkypeId;
    EditText editTextSkypeId;
    FloatingActionButton fabSkypeId;

    String studentName;
    String studentRollNumber;
    String schoolDivName;
    String schoolClassName;
    int hasClassTeacher;
    String classTeacherName;
    int studentHasImage;
    String studentImageLink;
    String studentAbb;
    String studentUserAccountType;
    String studentPhoneNumber;
    String studentEmailId;
    String studentSkypeId;

    RegistrationAccountGuardian registrationAccountGuardian;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        switch (USER_ACCOUNT_TYPE.toLowerCase()) {
            case "guardian": {
                setTheme(R.style.GuardianTheme);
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
        if (Utils.hasLollipop()) {
            getWindow().setEnterTransition(new Fade());
        }

        // Configuration in Android API below 21 to set window to full screen.
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE);

        /*View decorView = getWindow().getDecorView();
        int uiOptions = View.SYSTEM_UI_FLAG_HIDE_NAVIGATION;
        decorView.setSystemUiVisibility(uiOptions);*/

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        currentTheme = settingTheme;
        Log.d(TAG, "settingTheme " + String.valueOf(settingTheme));

        /*if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            if (settingTheme == 2) {
                getWindow().setStatusBarColor(ContextCompat.getColor(this,
                 ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
                Log.d(TAG, "setStatusBarColor USER_SUB_ACCOUNT_TYPE");
            } else {
                getWindow().setStatusBarColor(Color.TRANSPARENT);
                Log.d(TAG, "setStatusBarColor TRANSPARENT");
            }
        }*/

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP){
            getWindow().setStatusBarColor(ContextCompat.getColor(this,
                    ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
        }

        super.onCreate(savedInstanceState);
        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
        setContentView(R.layout.activity_student);

        toolbar = findViewById(R.id.toolbar);
        textViewAppTitle = null;
        coordinatorLayout = findViewById(R.id.root_layout);
        appBarLayout = findViewById(R.id.app_bar_layout);

        cardViewImage = findViewById(R.id.card_view_image);
        squareLayoutImage = findViewById(R.id.square_layout_image);
        imageViewImage = findViewById(R.id.image_view_image);

        cardViewDetails = findViewById(R.id.card_view_details);
        textInputLayoutName = findViewById(R.id.text_input_layout_name);
        editTextName = findViewById(R.id.edit_text_name);
        textInputLayoutRollNumber = findViewById(R.id.text_input_layout_roll_number);
        editTextRollNumber = findViewById(R.id.edit_text_roll_number);
        textInputLayoutAbb = findViewById(R.id.text_input_layout_abb);
        editTextAbb = findViewById(R.id.edit_text_abb);
        textInputLayoutClassTeacher = findViewById(R.id.text_input_layout_class_teacher);
        editTextClassTeacher = findViewById(R.id.edit_text_class_teacher);
        textInputLayoutDivision = findViewById(R.id.text_input_layout_division);
        editTextDivision = findViewById(R.id.edit_text_division);
        textInputLayoutClass = findViewById(R.id.text_input_layout_class);
        editTextClass = findViewById(R.id.edit_text_class);
        textInputLayoutPhoneNumber = findViewById(R.id.text_input_layout_phone_number);
        editTextPhoneNumber = findViewById(R.id.edit_text_phone_number);
        fabPhoneNumber = findViewById(R.id.fab_call);
        textInputLayoutEmailAddress = findViewById(R.id.text_input_layout_email_address);
        editTextEmailAddress = findViewById(R.id.edit_text_email_address);
        fabEmailAddress = findViewById(R.id.fab_email);
        textInputLayoutSkypeId = findViewById(R.id.text_input_layout_skype_id);
        editTextSkypeId = findViewById(R.id.edit_text_skype_id);
        fabSkypeId = findViewById(R.id.fab_skype);

        fabSend = findViewById(R.id.fab_send);

        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false); // Remove default App Title in Appbar
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Back Button
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            //final Drawable upArrow = getResources().getDrawable(R.drawable.abc_ic_ab_back_material);
            final Drawable upArrow = ContextCompat.getDrawable(this, R.drawable.back_arrow_home);
            upArrow.setColorFilter(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)), PorterDuff.Mode.SRC_ATOP);
            getSupportActionBar().setHomeAsUpIndicator(upArrow);
        }

        toolbar.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        appBarLayout.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        coordinatorLayout.setBackground(ContextCompat.getDrawable(this,
                ColorProvider.DrawableRootLayoutBackground(USER_SUB_ACCOUNT_TYPE)));


        cardViewImage.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));

        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));

        textInputLayoutName.setTypeface(mTypefaceHeading);
        textInputLayoutName.setEnabled(false);

        editTextName.setEnabled(false);
        editTextName.setTypeface(mTypefaceSubHeading);
        editTextName.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutName.setHint("");
            editTextName.setHint("Student name");
            editTextName.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextName.setHint("");
            textInputLayoutName.setHint("Student name");
        }

        textInputLayoutRollNumber.setTypeface(mTypefaceHeading);
        textInputLayoutRollNumber.setEnabled(false);

        editTextRollNumber.setEnabled(false);
        editTextRollNumber.setTypeface(mTypefaceSubHeading);
        editTextRollNumber.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutRollNumber.setHint("");
            editTextRollNumber.setHint("Roll number");
            editTextRollNumber.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextRollNumber.setHint("");
            textInputLayoutRollNumber.setHint("Roll number");
        }

        textInputLayoutAbb.setTypeface(mTypefaceHeading);
        textInputLayoutAbb.setEnabled(false);

        editTextAbb.setEnabled(false);
        editTextAbb.setTypeface(mTypefaceSubHeading);
        editTextAbb.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAbb.setHint("");
            editTextAbb.setHint("Student abbreviation");
            editTextAbb.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextAbb.setHint("");
            textInputLayoutAbb.setHint("Student abbreviation");
        }

        textInputLayoutClassTeacher.setTypeface(mTypefaceHeading);
        textInputLayoutClassTeacher.setEnabled(false);

        editTextClassTeacher.setEnabled(false);
        editTextClassTeacher.setTypeface(mTypefaceSubHeading);
        editTextClassTeacher.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutClassTeacher.setHint("");
            editTextClassTeacher.setHint("Class teacher");
            editTextClassTeacher.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextClassTeacher.setHint("");
            textInputLayoutClassTeacher.setHint("Class teacher");
        }

        textInputLayoutDivision.setTypeface(mTypefaceHeading);
        textInputLayoutDivision.setEnabled(false);

        editTextDivision.setEnabled(false);
        editTextDivision.setTypeface(mTypefaceSubHeading);
        editTextDivision.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDivision.setHint("");
            editTextDivision.setHint("Division");
            editTextDivision.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextDivision.setHint("");
            textInputLayoutDivision.setHint("Division");
        }

        textInputLayoutClass.setTypeface(mTypefaceHeading);
        textInputLayoutClass.setEnabled(false);

        editTextClass.setEnabled(false);
        editTextClass.setTypeface(mTypefaceSubHeading);
        editTextClass.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutClass.setHint("");
            editTextClass.setHint("Class");
            editTextClass.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextClass.setHint("");
            textInputLayoutClass.setHint("Class");
        }

        textInputLayoutPhoneNumber.setTypeface(mTypefaceHeading);
        textInputLayoutPhoneNumber.setEnabled(false);

        editTextPhoneNumber.setEnabled(false);
        editTextPhoneNumber.setTypeface(mTypefaceSubHeading);
        editTextPhoneNumber.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutPhoneNumber.setHint("");
            editTextPhoneNumber.setHint("Phone number");
            editTextPhoneNumber.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextPhoneNumber.setHint("");
            textInputLayoutPhoneNumber.setHint("Phone number");
        }

        fabPhoneNumber.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabPhoneNumber.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                /*Normal call*/
                Uri call = Uri.parse("tel:" + studentPhoneNumber);
                Intent surf = new Intent(Intent.ACTION_CALL, call);
                if (ActivityCompat.checkSelfPermission(view.getContext(), Manifest.permission.CALL_PHONE)
                        != PackageManager.PERMISSION_GRANTED) {
                    // TODO: Consider calling
                    //    ActivityCompat#requestPermissions
                    // here to request the missing permissions, and then overriding
                    //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                    //                                          int[] grantResults)
                    // to handle the case where the user grants the permission. See the documentation
                    // for ActivityCompat#requestPermissions for more details.
                    return;
                }
                startActivity(surf);
            }
        });

        textInputLayoutEmailAddress.setTypeface(mTypefaceHeading);
        textInputLayoutEmailAddress.setEnabled(false);

        editTextEmailAddress.setEnabled(false);
        editTextEmailAddress.setTypeface(mTypefaceSubHeading);
        editTextEmailAddress.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutEmailAddress.setHint("");
            editTextEmailAddress.setHint("Email address");
            editTextEmailAddress.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextEmailAddress.setHint("");
            textInputLayoutEmailAddress.setHint("Email address");
        }

        fabEmailAddress.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabEmailAddress.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(Intent.ACTION_SEND);
                intent.setData(Uri.parse("mailto:"));
                intent.setType("text/plain");
                intent.putExtra(Intent.EXTRA_EMAIL, new String[]{studentEmailId});
                intent.putExtra(Intent.EXTRA_SUBJECT, "Hi there !");
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);//Min SDK 15
                view.getContext().startActivity(Intent.createChooser(intent, "Send mail..."));
            }
        });

        textInputLayoutSkypeId.setTypeface(mTypefaceHeading);
        textInputLayoutSkypeId.setEnabled(false);

        editTextSkypeId.setEnabled(false);
        editTextSkypeId.setTypeface(mTypefaceSubHeading);
        editTextSkypeId.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSkypeId.setHint("");
            editTextSkypeId.setHint("Skype id");
            editTextSkypeId.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextSkypeId.setHint("");
            textInputLayoutSkypeId.setHint("Skype id");
        }

        fabSkypeId.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSkypeId.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(studentSkypeId.equalsIgnoreCase("none")){
                    setSnackbar("Student has not uploaded skype id","alert");
                }else{
                    General.initiateSkypeUri(view.getContext(),studentSkypeId);
                }
            }
        });


        fabSend.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
               finish();
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }

        setViews();
    }

    private void setViews() {
        Gson gson = new Gson();
        String registrationAccountGuardianString = sharedPreferences.getString("registration_account_guardian", "default");
        registrationAccountGuardian = gson.fromJson(registrationAccountGuardianString, RegistrationAccountGuardian.class);

        studentName = registrationAccountGuardian.getStudentName();
        studentRollNumber = registrationAccountGuardian.getStudentRollNumber();
        schoolDivName = registrationAccountGuardian.getSchoolDivName();
        schoolClassName = registrationAccountGuardian.getSchoolClassName();
        hasClassTeacher = registrationAccountGuardian.getHasClassTeacher();
        classTeacherName = registrationAccountGuardian.getClassTeacherName();
        studentHasImage = registrationAccountGuardian.getStudentHasImage();
        studentImageLink = registrationAccountGuardian.getStudentImageLink();
        studentAbb = registrationAccountGuardian.getStudentAbb();
        studentUserAccountType = registrationAccountGuardian.getStudentUserAccountType();
        studentPhoneNumber = registrationAccountGuardian.getStudentPhoneNumber();
        studentEmailId = registrationAccountGuardian.getStudentEmailId();
        studentSkypeId = registrationAccountGuardian.getStudentSkypeId();

        editTextName.setText(studentName);
        editTextRollNumber.setText(studentRollNumber);
        editTextAbb.setText(studentAbb);
        if(hasClassTeacher > 0){
            AnimationHelper.expand(textInputLayoutClassTeacher);
            editTextClassTeacher.setText(classTeacherName);
        }else{
            AnimationHelper.collapse(textInputLayoutClassTeacher);
        }

        editTextDivision.setText(schoolDivName);
        editTextClass.setText(schoolClassName);
        editTextPhoneNumber.setText(studentPhoneNumber);
        editTextEmailAddress.setText(studentEmailId);
        editTextSkypeId.setText(studentSkypeId);

        if(studentHasImage > 0){
            cardViewImage.setVisibility(View.VISIBLE);
            if (studentImageLink != null) {
                if (studentImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(studentImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                                    .fitCenter())
                            .into(imageViewImage);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(studentImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(imageViewImage);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(imageViewImage.getContext()).clear(
                        imageViewImage.getRootView());
            }
        }else{
            cardViewImage.setVisibility(View.GONE);
        }

    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        switch (item.getItemId()) {
            case android.R.id.home:
                // this takes the user 'back', as if they pressed the left-facing triangle icon on the main android toolbar.
                // if this doesn't work as desired, another possibility is to call `finish()` here.
                this.onBackPressed();
                return true;
            default:
                return super.onOptionsItemSelected(item);
        }
    }

    private void startIntroAnimation() {
        int actionbarSize = Utils.dpToPx(56);
        toolbar.setTranslationY(-actionbarSize);
        toolbar.animate()
                .translationY(0)
                .setDuration(AppConstants.ANIM_DURATION_TOOLBAR)
                .setStartDelay(300);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (pendingIntroAnimation) {
            pendingIntroAnimation = false;
            startIntroAnimation();
        }
        return true;
    }

    public void setSnackbar(final String message, String type) {
        switch (type) {
            case "alert":
                Snackbar snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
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
