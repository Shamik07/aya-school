package in.thinktek.aayaa.ui.activity.start;

import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;

public class UpdateCheckActivity extends AppCompatActivity {

    String appUpdate,appUpdateImageLink;
    ImageView imageViewUpdateBackground;
    Button buttonUpdateNow,buttonUpdateLater;
    LinearLayout linearLayoutButtons;
    TextView textViewUpdateTitle,textViewUpdateDescription;


    private final String TAG = UpdateCheckActivity.class.getSimpleName();

    String  guestMoveTo,trusteeAccountPic,trusteeMoveTo,mainAccountPic,
            mainMoveTo,guestUserSubAccountType,guestAccountPic,schoolAdminMoveTo,schoolAdminAccountPic,exStudentMoveTo,
            exStudentAccountPic,principalMoveTo,principalAccountPic,staffMoveTo,staffAccountPic,guardianAccountPic,
            guardianMoveTo,teacherMoveTo,teacherAccountPic,studentMoveTo,studentAccountPic;
    Boolean trusteeAccountValid,schoolAdminAccountValid,mainAccountValid,guestAccountValid,exStudentAccountValid,
            principalAccountValid,staffAccountValid,guardianAccountValid,teacherAccountValid,studentAccountValid;

    String registrationAccountStudentString, registrationAccountTeacherString, registrationAccountGuardianString,
            registrationAccountStaffString, registrationAccountPrincipalString, registrationAccountExStudentString,
            registrationAccountSchoolAdminString, registrationAccountMainString, registrationAccountTrusteeString;

    private boolean switchAccounts = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Configuration in Android API below 21 to set window to full screen.
        supportRequestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        super.onCreate(savedInstanceState);

        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);

        setContentView(R.layout.activity_update_check);

        appUpdate = getIntent().getStringExtra("app_update");
        appUpdateImageLink = getIntent().getStringExtra("app_update_image_link");
        switchAccounts = getIntent().getBooleanExtra("switch_accounts", false);

        imageViewUpdateBackground = (ImageView) findViewById(R.id.image_view_update_background);
        buttonUpdateNow = (Button) findViewById(R.id.button_update_now);
        buttonUpdateNow.setTypeface(AppConstants.mTypefaceHeading);
        buttonUpdateLater = (Button) findViewById(R.id.button_update_later);
        buttonUpdateLater.setTypeface(AppConstants.mTypefaceHeading);
        linearLayoutButtons = (LinearLayout) findViewById(R.id.linear_layout_buttons);

        textViewUpdateTitle = (TextView) findViewById(R.id.text_view_update_title);
        textViewUpdateTitle.setTypeface(AppConstants.mTypefaceHeading);

        textViewUpdateDescription = (TextView) findViewById(R.id.text_view_update_description);
        textViewUpdateDescription.setTypeface(AppConstants.mTypefaceSubHeading);

        if (appUpdateImageLink != null) {

            if (appUpdateImageLink.endsWith("gif")) {
                Glide.with(this)
                        .load(appUpdateImageLink)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.img_login_background)
                                .diskCacheStrategy(DiskCacheStrategy.ALL)
                                .fitCenter())
                        .into(imageViewUpdateBackground);
                imageViewUpdateBackground.setLayoutParams(new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT,
                        RelativeLayout.LayoutParams.MATCH_PARENT));
            } else {
                Glide.with(this)
                        .asBitmap()
                        .load(appUpdateImageLink)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.img_login_background)
                                .fitCenter())
                        .into(imageViewUpdateBackground);
                imageViewUpdateBackground.setLayoutParams(new RelativeLayout.LayoutParams(RelativeLayout.LayoutParams.MATCH_PARENT,
                        RelativeLayout.LayoutParams.MATCH_PARENT));
            }
        } else {
            // make sure Glide doesn't load anything into this view until told otherwise
            Glide.with(imageViewUpdateBackground.getContext()).clear(
                    imageViewUpdateBackground.getRootView());
            // remove the placeholder (optional); read comments below
            imageViewUpdateBackground.setImageResource(R.drawable.img_login_background);
        }

        switch (appUpdate) {
            case "compulsory": {
                buttonUpdateNow.setVisibility(View.VISIBLE);
                buttonUpdateLater.setVisibility(View.GONE);
                linearLayoutButtons.setWeightSum(1);
                Log.d(TAG, "appUpdate is: " + appUpdate);
            }
            break;

            case "optional": {
                buttonUpdateNow.setVisibility(View.VISIBLE);
                buttonUpdateLater.setVisibility(View.VISIBLE);
                linearLayoutButtons.setWeightSum(2);
                Log.d(TAG, "appUpdate is: " + appUpdate);
            }
            break;

            default: {
                buttonUpdateNow.setVisibility(View.VISIBLE);
                buttonUpdateLater.setVisibility(View.GONE);
                linearLayoutButtons.setWeightSum(1);
                Log.d(TAG, "appUpdate is: " + appUpdate);
            }
            break;
        }

        buttonUpdateNow.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + "in.thinktek.aayaa")));
                } catch (android.content.ActivityNotFoundException anfe) {
                    startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/games/details?id=" + "in.thinktek.aayaa")));
                }
            }
        });

        Bundle bundel = getIntent().getExtras();

        //Student
        studentAccountValid = bundel.getBoolean("student_account_valid", false);
        studentAccountPic = bundel.getString("student_account_pic", "http://52.29.164.171/Aayaa/app/images/app_elements/accounts_available/img_account_available_male_student_0.jpg");
        studentMoveTo = bundel.getString("student_move_to");
        if (studentAccountValid) {
            registrationAccountStudentString = bundel.getString("registration_account_student");
        }

        //Teacher
        teacherAccountValid = bundel.getBoolean("teacher_account_valid", false);
        teacherAccountPic = bundel.getString("teacher_account_pic", "http://52.29.164.171/Aayaa/app/images/app_elements/accounts_available/img_account_available_teacher_0.jpg");
        teacherMoveTo = bundel.getString("teacher_move_to");
        if (teacherAccountValid) {
            registrationAccountTeacherString = bundel.getString("registration_account_teacher");
        }

        //Guardian
        guardianAccountValid = bundel.getBoolean("guardian_account_valid", false);
        guardianAccountPic = bundel.getString("guardian_account_pic", "http://52.29.164.171/Aayaa/app/images/app_elements/accounts_available/img_account_available_guardian_0.jpg");
        guardianMoveTo = bundel.getString("guardian_move_to");
        if (guardianAccountValid) {
            registrationAccountGuardianString = bundel.getString("registration_account_guardian");
        }

        //Staff
        staffAccountValid = bundel.getBoolean("staff_account_valid", false);
        staffAccountPic = bundel.getString("staff_account_pic", "http://52.29.164.171/Aayaa/app/images/app_elements/accounts_available/img_account_available_staff_0.jpg");
        staffMoveTo = bundel.getString("staff_move_to");
        if (staffAccountValid) {
            registrationAccountStaffString = bundel.getString("registration_account_staff");
        }

        //Principal
        principalAccountValid = bundel.getBoolean("principal_account_valid", false);
        principalAccountPic = bundel.getString("principal_account_pic", "http://52.29.164.171/Aayaa/app/images/app_elements/accounts_available/img_account_available_principal_0.jpg");
        principalMoveTo = bundel.getString("principal_move_to");
        if (principalAccountValid) {
            registrationAccountPrincipalString = bundel.getString("registration_account_principal");
        }

        //ExStudent
        exStudentAccountValid = bundel.getBoolean("ex_student_account_valid", false);
        exStudentAccountPic = bundel.getString("ex_student_account_pic", "http://52.29.164.171/Aayaa/app/images/app_elements/accounts_available/img_account_available_ex_student_0.jpg");
        exStudentMoveTo = bundel.getString("ex_student_move_to");
        if (exStudentAccountValid) {
            registrationAccountExStudentString = bundel.getString("registration_account_ex_student");
        }

        //SchoolAdmin
        schoolAdminAccountValid = bundel.getBoolean("school_admin_account_valid", false);
        schoolAdminAccountPic = bundel.getString("school_admin_account_pic", "http://52.29.164.171/Aayaa/app/images/app_elements/accounts_available/img_account_available_school_admin_0.jpg");
        schoolAdminMoveTo = bundel.getString("school_admin_move_to");
        if (schoolAdminAccountValid) {
            registrationAccountSchoolAdminString = bundel.getString("registration_account_school_admin");
        }

        //Guest
        guestAccountValid = bundel.getBoolean("guest_account_valid", true);
        guestAccountPic = bundel.getString("guest_account_pic", "http://52.29.164.171/Aayaa/app/images/app_elements/accounts_available/img_account_available_guest_1.jpg");
        guestUserSubAccountType = bundel.getString("guest_user_sub_account_type", "Guest");
        guestMoveTo = bundel.getString("guest_move_to");

        //Main
        mainAccountValid = bundel.getBoolean("main_account_valid", false);
        mainAccountPic = bundel.getString("main_account_pic", "http://52.29.164.171/Aayaa/app/images/app_elements/accounts_available/img_account_available_main_0.jpg");
        mainMoveTo = bundel.getString("main_move_to");
        if (mainAccountValid) {
            registrationAccountMainString = bundel.getString("registration_account_main");
        }

        //Trustee
        trusteeAccountValid = bundel.getBoolean("trustee_account_valid", false);
        trusteeAccountPic = bundel.getString("trustee_account_pic", "http://52.29.164.171/Aayaa/app/images/app_elements/accounts_available/img_account_available_trustee_0.jpg");
        trusteeMoveTo = bundel.getString("trustee_move_to");
        if (trusteeAccountValid) {
            registrationAccountTrusteeString = bundel.getString("registration_account_trustee");
        }


        buttonUpdateLater.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getApplicationContext(), AccountSelectionActivity.class);
                intent.putExtra("switch_accounts", switchAccounts);
                if (studentAccountValid) {
                    intent.putExtra("registration_account_student", registrationAccountStudentString);
                }
                intent.putExtra("student_account_valid", studentAccountValid);
                intent.putExtra("student_account_pic", studentAccountPic);
                intent.putExtra("student_move_to", studentMoveTo);


                if (teacherAccountValid) {
                    intent.putExtra("registration_account_teacher", registrationAccountTeacherString);
                }
                intent.putExtra("teacher_account_valid", teacherAccountValid);
                intent.putExtra("teacher_account_pic", teacherAccountPic);
                intent.putExtra("teacher_move_to", teacherMoveTo);

                if (guardianAccountValid) {
                    intent.putExtra("registration_account_guardian", registrationAccountGuardianString);
                }
                intent.putExtra("guardian_account_valid", guardianAccountValid);
                intent.putExtra("guardian_account_pic", guardianAccountPic);
                intent.putExtra("guardian_move_to", guardianMoveTo);

                if (staffAccountValid) {
                    intent.putExtra("registration_account_staff", registrationAccountStaffString);
                }
                intent.putExtra("staff_account_valid", staffAccountValid);
                intent.putExtra("staff_account_pic", staffAccountPic);
                intent.putExtra("staff_move_to", staffMoveTo);

                if (principalAccountValid) {
                    intent.putExtra("registration_account_principal", registrationAccountPrincipalString);
                }
                intent.putExtra("principal_account_valid", principalAccountValid);
                intent.putExtra("principal_account_pic", principalAccountPic);
                intent.putExtra("principal_move_to", principalMoveTo);

                if (exStudentAccountValid) {
                    intent.putExtra("registration_account_ex_student", registrationAccountExStudentString);
                }
                intent.putExtra("ex_student_account_valid", exStudentAccountValid);
                intent.putExtra("ex_student_account_pic", exStudentAccountPic);
                intent.putExtra("ex_student_move_to", exStudentMoveTo);

                if (schoolAdminAccountValid) {
                    intent.putExtra("registration_account_school_admin", registrationAccountSchoolAdminString);
                }
                intent.putExtra("school_admin_account_valid", schoolAdminAccountValid);
                intent.putExtra("school_admin_account_pic", schoolAdminAccountPic);
                intent.putExtra("school_admin_move_to", schoolAdminMoveTo);

                if (mainAccountValid) {
                    intent.putExtra("registration_account_main", registrationAccountMainString);
                }
                intent.putExtra("main_account_valid", mainAccountValid);
                intent.putExtra("main_account_pic", mainAccountPic);
                intent.putExtra("main_move_to", mainMoveTo);

                if (trusteeAccountValid) {
                    intent.putExtra("registration_account_trustee", registrationAccountTrusteeString);
                }
                intent.putExtra("trustee_account_valid", trusteeAccountValid);
                intent.putExtra("trustee_account_pic", trusteeAccountPic);
                intent.putExtra("trustee_move_to", trusteeMoveTo);

                intent.putExtra("guest_account_valid", guestAccountValid);
                intent.putExtra("guest_account_pic", guestAccountPic);
                intent.putExtra("guest_user_sub_account_type", guestUserSubAccountType);
                intent.putExtra("guest_move_to", guestMoveTo);
                startActivity(intent);
                finish();
            }
        });
    }

    // Configuration in Android API 21 to set window to full screen.
    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.KITKAT) {
            if (hasFocus) {
                getWindow().getDecorView()
                        .setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                                | View.SYSTEM_UI_FLAG_FULLSCREEN
                                | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
            }
        }
    }
}
