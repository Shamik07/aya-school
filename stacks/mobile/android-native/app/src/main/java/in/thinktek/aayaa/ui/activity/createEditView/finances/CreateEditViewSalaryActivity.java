package in.thinktek.aayaa.ui.activity.createEditView.finances;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SALARY_CREATE_UPDATE_SALARY;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_25_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.transition.Fade;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewTreeObserver;
import android.view.Window;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.ContextCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.lists.finances.SalaryModel;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
import in.thinktek.aayaa.tools.AnimationHelper;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.Utils;

public class CreateEditViewSalaryActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewSalaryActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private LinearLayout linearLayoutMain;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit;
    private ScrollView scrollView;
    private boolean changesMade = false, canEdit = false;
    private String activityTitle;
    private ProgressDialog progressDialog;
    int salaryId = 0, isCreator = 1, employeeUserHasImage = 0, showEmployee = 1;
    String employeeUserName = "", employeeUserImageLink = "",
            employeeUserAbb = "", employeeUserSubAccountType = "", employeeJobTitle = "";

    private CardView cardViewEarningsOne;
    private LinearLayout linearLayoutEarningsOne;
    private CheckBox checkBoxHasEarningsOne;
    private LinearLayout linearLayoutDetailsEarningsOne;
    private TextInputLayout textInputLayoutTitleEarningsOne;
    private EditText editTextTitleEarningsOne;
    private TextInputLayout textInputLayoutAmountEarningsOne;
    private EditText editTextAmountEarningsOne;

    private CardView cardViewEarningsTwo;
    private LinearLayout linearLayoutEarningsTwo;
    private CheckBox checkBoxHasEarningsTwo;
    private LinearLayout linearLayoutDetailsEarningsTwo;
    private TextInputLayout textInputLayoutTitleEarningsTwo;
    private EditText editTextTitleEarningsTwo;
    private TextInputLayout textInputLayoutAmountEarningsTwo;
    private EditText editTextAmountEarningsTwo;

    private CardView cardViewEarningsThree;
    private LinearLayout linearLayoutEarningsThree;
    private CheckBox checkBoxHasEarningsThree;
    private LinearLayout linearLayoutDetailsEarningsThree;
    private TextInputLayout textInputLayoutTitleEarningsThree;
    private EditText editTextTitleEarningsThree;
    private TextInputLayout textInputLayoutAmountEarningsThree;
    private EditText editTextAmountEarningsThree;

    private CardView cardViewEarningsFour;
    private LinearLayout linearLayoutEarningsFour;
    private CheckBox checkBoxHasEarningsFour;
    private LinearLayout linearLayoutDetailsEarningsFour;
    private TextInputLayout textInputLayoutTitleEarningsFour;
    private EditText editTextTitleEarningsFour;
    private TextInputLayout textInputLayoutAmountEarningsFour;
    private EditText editTextAmountEarningsFour;

    private CardView cardViewEarningsFive;
    private LinearLayout linearLayoutEarningsFive;
    private CheckBox checkBoxHasEarningsFive;
    private LinearLayout linearLayoutDetailsEarningsFive;
    private TextInputLayout textInputLayoutTitleEarningsFive;
    private EditText editTextTitleEarningsFive;
    private TextInputLayout textInputLayoutAmountEarningsFive;
    private EditText editTextAmountEarningsFive;

    private CardView cardViewEarningsSix;
    private LinearLayout linearLayoutEarningsSix;
    private CheckBox checkBoxHasEarningsSix;
    private LinearLayout linearLayoutDetailsEarningsSix;
    private TextInputLayout textInputLayoutTitleEarningsSix;
    private EditText editTextTitleEarningsSix;
    private TextInputLayout textInputLayoutAmountEarningsSix;
    private EditText editTextAmountEarningsSix;

    private CardView cardViewEarningsSeven;
    private LinearLayout linearLayoutEarningsSeven;
    private CheckBox checkBoxHasEarningsSeven;
    private LinearLayout linearLayoutDetailsEarningsSeven;
    private TextInputLayout textInputLayoutTitleEarningsSeven;
    private EditText editTextTitleEarningsSeven;
    private TextInputLayout textInputLayoutAmountEarningsSeven;
    private EditText editTextAmountEarningsSeven;

    private CardView cardViewEarningsEight;
    private LinearLayout linearLayoutEarningsEight;
    private CheckBox checkBoxHasEarningsEight;
    private LinearLayout linearLayoutDetailsEarningsEight;
    private TextInputLayout textInputLayoutTitleEarningsEight;
    private EditText editTextTitleEarningsEight;
    private TextInputLayout textInputLayoutAmountEarningsEight;
    private EditText editTextAmountEarningsEight;

    private CardView cardViewEarningsNine;
    private LinearLayout linearLayoutEarningsNine;
    private CheckBox checkBoxHasEarningsNine;
    private LinearLayout linearLayoutDetailsEarningsNine;
    private TextInputLayout textInputLayoutTitleEarningsNine;
    private EditText editTextTitleEarningsNine;
    private TextInputLayout textInputLayoutAmountEarningsNine;
    private EditText editTextAmountEarningsNine;

    private CardView cardViewEarningsTen;
    private LinearLayout linearLayoutEarningsTen;
    private CheckBox checkBoxHasEarningsTen;
    private LinearLayout linearLayoutDetailsEarningsTen;
    private TextInputLayout textInputLayoutTitleEarningsTen;
    private EditText editTextTitleEarningsTen;
    private TextInputLayout textInputLayoutAmountEarningsTen;
    private EditText editTextAmountEarningsTen;

    private CardView cardViewDeductionsOne;
    private LinearLayout linearLayoutDeductionsOne;
    private CheckBox checkBoxHasDeductionsOne;
    private LinearLayout linearLayoutDetailsDeductionsOne;
    private TextInputLayout textInputLayoutTitleDeductionsOne;
    private EditText editTextTitleDeductionsOne;
    private TextInputLayout textInputLayoutAmountDeductionsOne;
    private EditText editTextAmountDeductionsOne;

    private CardView cardViewDeductionsTwo;
    private LinearLayout linearLayoutDeductionsTwo;
    private CheckBox checkBoxHasDeductionsTwo;
    private LinearLayout linearLayoutDetailsDeductionsTwo;
    private TextInputLayout textInputLayoutTitleDeductionsTwo;
    private EditText editTextTitleDeductionsTwo;
    private TextInputLayout textInputLayoutAmountDeductionsTwo;
    private EditText editTextAmountDeductionsTwo;

    private CardView cardViewDeductionsThree;
    private LinearLayout linearLayoutDeductionsThree;
    private CheckBox checkBoxHasDeductionsThree;
    private LinearLayout linearLayoutDetailsDeductionsThree;
    private TextInputLayout textInputLayoutTitleDeductionsThree;
    private EditText editTextTitleDeductionsThree;
    private TextInputLayout textInputLayoutAmountDeductionsThree;
    private EditText editTextAmountDeductionsThree;

    private CardView cardViewDeductionsFour;
    private LinearLayout linearLayoutDeductionsFour;
    private CheckBox checkBoxHasDeductionsFour;
    private LinearLayout linearLayoutDetailsDeductionsFour;
    private TextInputLayout textInputLayoutTitleDeductionsFour;
    private EditText editTextTitleDeductionsFour;
    private TextInputLayout textInputLayoutAmountDeductionsFour;
    private EditText editTextAmountDeductionsFour;

    private CardView cardViewDeductionsFive;
    private LinearLayout linearLayoutDeductionsFive;
    private CheckBox checkBoxHasDeductionsFive;
    private LinearLayout linearLayoutDetailsDeductionsFive;
    private TextInputLayout textInputLayoutTitleDeductionsFive;
    private EditText editTextTitleDeductionsFive;
    private TextInputLayout textInputLayoutAmountDeductionsFive;
    private EditText editTextAmountDeductionsFive;

    private CardView cardViewDeductionsSix;
    private LinearLayout linearLayoutDeductionsSix;
    private CheckBox checkBoxHasDeductionsSix;
    private LinearLayout linearLayoutDetailsDeductionsSix;
    private TextInputLayout textInputLayoutTitleDeductionsSix;
    private EditText editTextTitleDeductionsSix;
    private TextInputLayout textInputLayoutAmountDeductionsSix;
    private EditText editTextAmountDeductionsSix;

    private CardView cardViewDeductionsSeven;
    private LinearLayout linearLayoutDeductionsSeven;
    private CheckBox checkBoxHasDeductionsSeven;
    private LinearLayout linearLayoutDetailsDeductionsSeven;
    private TextInputLayout textInputLayoutTitleDeductionsSeven;
    private EditText editTextTitleDeductionsSeven;
    private TextInputLayout textInputLayoutAmountDeductionsSeven;
    private EditText editTextAmountDeductionsSeven;

    private CardView cardViewDeductionsEight;
    private LinearLayout linearLayoutDeductionsEight;
    private CheckBox checkBoxHasDeductionsEight;
    private LinearLayout linearLayoutDetailsDeductionsEight;
    private TextInputLayout textInputLayoutTitleDeductionsEight;
    private EditText editTextTitleDeductionsEight;
    private TextInputLayout textInputLayoutAmountDeductionsEight;
    private EditText editTextAmountDeductionsEight;

    private CardView cardViewDeductionsNine;
    private LinearLayout linearLayoutDeductionsNine;
    private CheckBox checkBoxHasDeductionsNine;
    private LinearLayout linearLayoutDetailsDeductionsNine;
    private TextInputLayout textInputLayoutTitleDeductionsNine;
    private EditText editTextTitleDeductionsNine;
    private TextInputLayout textInputLayoutAmountDeductionsNine;
    private EditText editTextAmountDeductionsNine;

    private CardView cardViewDeductionsTen;
    private LinearLayout linearLayoutDeductionsTen;
    private CheckBox checkBoxHasDeductionsTen;
    private LinearLayout linearLayoutDetailsDeductionsTen;
    private TextInputLayout textInputLayoutTitleDeductionsTen;
    private EditText editTextTitleDeductionsTen;
    private TextInputLayout textInputLayoutAmountDeductionsTen;
    private EditText editTextAmountDeductionsTen;

    private CardView cardViewEmployee;
    private LinearLayout linearLayoutMainEmployee;
    private RelativeLayout relativeLayoutImageMainEmployee, relativeLayoutOuterCircleImageViewEmployee,
            relativeLayoutInnerTextViewEmployee;
    private CircleImageView circleImageViewPicEmployee;
    private TextView textViewEmployeeTitle, textViewAbbEmployee, textViewEmployeeName,
            textViewEmployeeJobTitle;



    String titleEarningsComponentOne = "",
            titleEarningsComponentTwo = "",
            titleEarningsComponentThree = "",
            titleEarningsComponentFour = "",
            titleEarningsComponentFive = "",
            titleEarningsComponentSix = "",
            titleEarningsComponentSeven = "",
            titleEarningsComponentEight = "",
            titleEarningsComponentNine = "",
            titleEarningsComponentTen = "",

    titleDeductionsComponentOne = "",
            titleDeductionsComponentTwo = "",
            titleDeductionsComponentThree = "",
            titleDeductionsComponentFour = "",
            titleDeductionsComponentFive = "",
            titleDeductionsComponentSix = "",
            titleDeductionsComponentSeven = "",
            titleDeductionsComponentEight = "",
            titleDeductionsComponentNine = "",
            titleDeductionsComponentTen = "";

    double amountEarningsComponentOne = 0,
            amountEarningsComponentTwo = 0,
            amountEarningsComponentThree = 0,
            amountEarningsComponentFour = 0,
            amountEarningsComponentFive = 0,
            amountEarningsComponentSix = 0,
            amountEarningsComponentSeven = 0,
            amountEarningsComponentEight = 0,
            amountEarningsComponentNine = 0,
            amountEarningsComponentTen = 0,

    amountDeductionsComponentOne = 0,
            amountDeductionsComponentTwo = 0,
            amountDeductionsComponentThree = 0,
            amountDeductionsComponentFour = 0,
            amountDeductionsComponentFive = 0,
            amountDeductionsComponentSix = 0,
            amountDeductionsComponentSeven = 0,
            amountDeductionsComponentEight = 0,
            amountDeductionsComponentNine = 0,
            amountDeductionsComponentTen = 0;

    double earnings = 0, deductions = 0;

    int numberOfEarningsComponent = 0,
            numberOfDeductionsComponent = 0;

    String responseSalaryModel = "";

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

        setContentView(R.layout.activity_create_edit_view_salary);

        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(DAY_NIGHT_MODE);

        sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        Log.d(TAG, "settingTheme " + String.valueOf(settingTheme));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            if (settingTheme == 2) {
                getWindow().setStatusBarColor(ContextCompat.getColor(this, ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
                Log.d(TAG, "setStatusBarColor USER_SUB_ACCOUNT_TYPE");
            } else {
                getWindow().setStatusBarColor(Color.TRANSPARENT);
                Log.d(TAG, "setStatusBarColor TRANSPARENT");
            }
        }

        coordinatorLayout = findViewById(R.id.root_layout);
        toolbar = findViewById(R.id.toolbar);
        appBarLayout = findViewById(R.id.app_bar_layout);
        textViewActivityTitle = findViewById(R.id.text_view_activity_title);

        scrollView = findViewById(R.id.scroll_view);
        linearLayoutMain = findViewById(R.id.linear_layout_main);


        cardViewEarningsOne = findViewById(R.id.card_view_earnings_one);
        linearLayoutEarningsOne = findViewById(R.id.linear_layout_earnings_one);
        checkBoxHasEarningsOne = findViewById(R.id.check_box_has_earnings_one);
        linearLayoutDetailsEarningsOne = findViewById(R.id.linear_layout_details_earnings_one);
        textInputLayoutTitleEarningsOne = findViewById(R.id.text_input_layout_title_earnings_one);
        editTextTitleEarningsOne = findViewById(R.id.edit_text_title_earnings_one);
        textInputLayoutAmountEarningsOne = findViewById(R.id.text_input_layout_amount_earnings_one);
        editTextAmountEarningsOne = findViewById(R.id.edit_text_amount_earnings_one);


        cardViewEarningsTwo = findViewById(R.id.card_view_earnings_two);
        linearLayoutEarningsTwo = findViewById(R.id.linear_layout_earnings_two);
        checkBoxHasEarningsTwo = findViewById(R.id.check_box_has_earnings_two);
        linearLayoutDetailsEarningsTwo = findViewById(R.id.linear_layout_details_earnings_two);
        textInputLayoutTitleEarningsTwo = findViewById(R.id.text_input_layout_title_earnings_two);
        editTextTitleEarningsTwo = findViewById(R.id.edit_text_title_earnings_two);
        textInputLayoutAmountEarningsTwo = findViewById(R.id.text_input_layout_amount_earnings_two);
        editTextAmountEarningsTwo = findViewById(R.id.edit_text_amount_earnings_two);


        cardViewEarningsThree = findViewById(R.id.card_view_earnings_three);
        linearLayoutEarningsThree = findViewById(R.id.linear_layout_earnings_three);
        checkBoxHasEarningsThree = findViewById(R.id.check_box_has_earnings_three);
        linearLayoutDetailsEarningsThree = findViewById(R.id.linear_layout_details_earnings_three);
        textInputLayoutTitleEarningsThree = findViewById(R.id.text_input_layout_title_earnings_three);
        editTextTitleEarningsThree = findViewById(R.id.edit_text_title_earnings_three);
        textInputLayoutAmountEarningsThree = findViewById(R.id.text_input_layout_amount_earnings_three);
        editTextAmountEarningsThree = findViewById(R.id.edit_text_amount_earnings_three);


        cardViewEarningsFour = findViewById(R.id.card_view_earnings_four);
        linearLayoutEarningsFour = findViewById(R.id.linear_layout_earnings_four);
        checkBoxHasEarningsFour = findViewById(R.id.check_box_has_earnings_four);
        linearLayoutDetailsEarningsFour = findViewById(R.id.linear_layout_details_earnings_four);
        textInputLayoutTitleEarningsFour = findViewById(R.id.text_input_layout_title_earnings_four);
        editTextTitleEarningsFour = findViewById(R.id.edit_text_title_earnings_four);
        textInputLayoutAmountEarningsFour = findViewById(R.id.text_input_layout_amount_earnings_four);
        editTextAmountEarningsFour = findViewById(R.id.edit_text_amount_earnings_four);


        cardViewEarningsFive = findViewById(R.id.card_view_earnings_five);
        linearLayoutEarningsFive = findViewById(R.id.linear_layout_earnings_five);
        checkBoxHasEarningsFive = findViewById(R.id.check_box_has_earnings_five);
        linearLayoutDetailsEarningsFive = findViewById(R.id.linear_layout_details_earnings_five);
        textInputLayoutTitleEarningsFive = findViewById(R.id.text_input_layout_title_earnings_five);
        editTextTitleEarningsFive = findViewById(R.id.edit_text_title_earnings_five);
        textInputLayoutAmountEarningsFive = findViewById(R.id.text_input_layout_amount_earnings_five);
        editTextAmountEarningsFive = findViewById(R.id.edit_text_amount_earnings_five);


        cardViewEarningsSix = findViewById(R.id.card_view_earnings_six);
        linearLayoutEarningsSix = findViewById(R.id.linear_layout_earnings_six);
        checkBoxHasEarningsSix = findViewById(R.id.check_box_has_earnings_six);
        linearLayoutDetailsEarningsSix = findViewById(R.id.linear_layout_details_earnings_six);
        textInputLayoutTitleEarningsSix = findViewById(R.id.text_input_layout_title_earnings_six);
        editTextTitleEarningsSix = findViewById(R.id.edit_text_title_earnings_six);
        textInputLayoutAmountEarningsSix = findViewById(R.id.text_input_layout_amount_earnings_six);
        editTextAmountEarningsSix = findViewById(R.id.edit_text_amount_earnings_six);


        cardViewEarningsSeven = findViewById(R.id.card_view_earnings_seven);
        linearLayoutEarningsSeven = findViewById(R.id.linear_layout_earnings_seven);
        checkBoxHasEarningsSeven = findViewById(R.id.check_box_has_earnings_seven);
        linearLayoutDetailsEarningsSeven = findViewById(R.id.linear_layout_details_earnings_seven);
        textInputLayoutTitleEarningsSeven = findViewById(R.id.text_input_layout_title_earnings_seven);
        editTextTitleEarningsSeven = findViewById(R.id.edit_text_title_earnings_seven);
        textInputLayoutAmountEarningsSeven = findViewById(R.id.text_input_layout_amount_earnings_seven);
        editTextAmountEarningsSeven = findViewById(R.id.edit_text_amount_earnings_seven);


        cardViewEarningsEight = findViewById(R.id.card_view_earnings_eight);
        linearLayoutEarningsEight = findViewById(R.id.linear_layout_earnings_eight);
        checkBoxHasEarningsEight = findViewById(R.id.check_box_has_earnings_eight);
        linearLayoutDetailsEarningsEight = findViewById(R.id.linear_layout_details_earnings_eight);
        textInputLayoutTitleEarningsEight = findViewById(R.id.text_input_layout_title_earnings_eight);
        editTextTitleEarningsEight = findViewById(R.id.edit_text_title_earnings_eight);
        textInputLayoutAmountEarningsEight = findViewById(R.id.text_input_layout_amount_earnings_eight);
        editTextAmountEarningsEight = findViewById(R.id.edit_text_amount_earnings_eight);


        cardViewEarningsNine = findViewById(R.id.card_view_earnings_nine);
        linearLayoutEarningsNine = findViewById(R.id.linear_layout_earnings_nine);
        checkBoxHasEarningsNine = findViewById(R.id.check_box_has_earnings_nine);
        linearLayoutDetailsEarningsNine = findViewById(R.id.linear_layout_details_earnings_nine);
        textInputLayoutTitleEarningsNine = findViewById(R.id.text_input_layout_title_earnings_nine);
        editTextTitleEarningsNine = findViewById(R.id.edit_text_title_earnings_nine);
        textInputLayoutAmountEarningsNine = findViewById(R.id.text_input_layout_amount_earnings_nine);
        editTextAmountEarningsNine = findViewById(R.id.edit_text_amount_earnings_nine);


        cardViewEarningsTen = findViewById(R.id.card_view_earnings_ten);
        linearLayoutEarningsTen = findViewById(R.id.linear_layout_earnings_ten);
        checkBoxHasEarningsTen = findViewById(R.id.check_box_has_earnings_ten);
        linearLayoutDetailsEarningsTen = findViewById(R.id.linear_layout_details_earnings_ten);
        textInputLayoutTitleEarningsTen = findViewById(R.id.text_input_layout_title_earnings_ten);
        editTextTitleEarningsTen = findViewById(R.id.edit_text_title_earnings_ten);
        textInputLayoutAmountEarningsTen = findViewById(R.id.text_input_layout_amount_earnings_ten);
        editTextAmountEarningsTen = findViewById(R.id.edit_text_amount_earnings_ten);


        cardViewDeductionsOne = findViewById(R.id.card_view_deductions_one);
        linearLayoutDeductionsOne = findViewById(R.id.linear_layout_deductions_one);
        checkBoxHasDeductionsOne = findViewById(R.id.check_box_has_deductions_one);
        linearLayoutDetailsDeductionsOne = findViewById(R.id.linear_layout_details_deductions_one);
        textInputLayoutTitleDeductionsOne = findViewById(R.id.text_input_layout_title_deductions_one);
        editTextTitleDeductionsOne = findViewById(R.id.edit_text_title_deductions_one);
        textInputLayoutAmountDeductionsOne = findViewById(R.id.text_input_layout_amount_deductions_one);
        editTextAmountDeductionsOne = findViewById(R.id.edit_text_amount_deductions_one);


        cardViewDeductionsTwo = findViewById(R.id.card_view_deductions_two);
        linearLayoutDeductionsTwo = findViewById(R.id.linear_layout_deductions_two);
        checkBoxHasDeductionsTwo = findViewById(R.id.check_box_has_deductions_two);
        linearLayoutDetailsDeductionsTwo = findViewById(R.id.linear_layout_details_deductions_two);
        textInputLayoutTitleDeductionsTwo = findViewById(R.id.text_input_layout_title_deductions_two);
        editTextTitleDeductionsTwo = findViewById(R.id.edit_text_title_deductions_two);
        textInputLayoutAmountDeductionsTwo = findViewById(R.id.text_input_layout_amount_deductions_two);
        editTextAmountDeductionsTwo = findViewById(R.id.edit_text_amount_deductions_two);


        cardViewDeductionsThree = findViewById(R.id.card_view_deductions_three);
        linearLayoutDeductionsThree = findViewById(R.id.linear_layout_deductions_three);
        checkBoxHasDeductionsThree = findViewById(R.id.check_box_has_deductions_three);
        linearLayoutDetailsDeductionsThree = findViewById(R.id.linear_layout_details_deductions_three);
        textInputLayoutTitleDeductionsThree = findViewById(R.id.text_input_layout_title_deductions_three);
        editTextTitleDeductionsThree = findViewById(R.id.edit_text_title_deductions_three);
        textInputLayoutAmountDeductionsThree = findViewById(R.id.text_input_layout_amount_deductions_three);
        editTextAmountDeductionsThree = findViewById(R.id.edit_text_amount_deductions_three);


        cardViewDeductionsFour = findViewById(R.id.card_view_deductions_four);
        linearLayoutDeductionsFour = findViewById(R.id.linear_layout_deductions_four);
        checkBoxHasDeductionsFour = findViewById(R.id.check_box_has_deductions_four);
        linearLayoutDetailsDeductionsFour = findViewById(R.id.linear_layout_details_deductions_four);
        textInputLayoutTitleDeductionsFour = findViewById(R.id.text_input_layout_title_deductions_four);
        editTextTitleDeductionsFour = findViewById(R.id.edit_text_title_deductions_four);
        textInputLayoutAmountDeductionsFour = findViewById(R.id.text_input_layout_amount_deductions_four);
        editTextAmountDeductionsFour = findViewById(R.id.edit_text_amount_deductions_four);


        cardViewDeductionsFive = findViewById(R.id.card_view_deductions_five);
        linearLayoutDeductionsFive = findViewById(R.id.linear_layout_deductions_five);
        checkBoxHasDeductionsFive = findViewById(R.id.check_box_has_deductions_five);
        linearLayoutDetailsDeductionsFive = findViewById(R.id.linear_layout_details_deductions_five);
        textInputLayoutTitleDeductionsFive = findViewById(R.id.text_input_layout_title_deductions_five);
        editTextTitleDeductionsFive = findViewById(R.id.edit_text_title_deductions_five);
        textInputLayoutAmountDeductionsFive = findViewById(R.id.text_input_layout_amount_deductions_five);
        editTextAmountDeductionsFive = findViewById(R.id.edit_text_amount_deductions_five);


        cardViewDeductionsSix = findViewById(R.id.card_view_deductions_six);
        linearLayoutDeductionsSix = findViewById(R.id.linear_layout_deductions_six);
        checkBoxHasDeductionsSix = findViewById(R.id.check_box_has_deductions_six);
        linearLayoutDetailsDeductionsSix = findViewById(R.id.linear_layout_details_deductions_six);
        textInputLayoutTitleDeductionsSix = findViewById(R.id.text_input_layout_title_deductions_six);
        editTextTitleDeductionsSix = findViewById(R.id.edit_text_title_deductions_six);
        textInputLayoutAmountDeductionsSix = findViewById(R.id.text_input_layout_amount_deductions_six);
        editTextAmountDeductionsSix = findViewById(R.id.edit_text_amount_deductions_six);


        cardViewDeductionsSeven = findViewById(R.id.card_view_deductions_seven);
        linearLayoutDeductionsSeven = findViewById(R.id.linear_layout_deductions_seven);
        checkBoxHasDeductionsSeven = findViewById(R.id.check_box_has_deductions_seven);
        linearLayoutDetailsDeductionsSeven = findViewById(R.id.linear_layout_details_deductions_seven);
        textInputLayoutTitleDeductionsSeven = findViewById(R.id.text_input_layout_title_deductions_seven);
        editTextTitleDeductionsSeven = findViewById(R.id.edit_text_title_deductions_seven);
        textInputLayoutAmountDeductionsSeven = findViewById(R.id.text_input_layout_amount_deductions_seven);
        editTextAmountDeductionsSeven = findViewById(R.id.edit_text_amount_deductions_seven);


        cardViewDeductionsEight = findViewById(R.id.card_view_deductions_eight);
        linearLayoutDeductionsEight = findViewById(R.id.linear_layout_deductions_eight);
        checkBoxHasDeductionsEight = findViewById(R.id.check_box_has_deductions_eight);
        linearLayoutDetailsDeductionsEight = findViewById(R.id.linear_layout_details_deductions_eight);
        textInputLayoutTitleDeductionsEight = findViewById(R.id.text_input_layout_title_deductions_eight);
        editTextTitleDeductionsEight = findViewById(R.id.edit_text_title_deductions_eight);
        textInputLayoutAmountDeductionsEight = findViewById(R.id.text_input_layout_amount_deductions_eight);
        editTextAmountDeductionsEight = findViewById(R.id.edit_text_amount_deductions_eight);


        cardViewDeductionsNine = findViewById(R.id.card_view_deductions_nine);
        linearLayoutDeductionsNine = findViewById(R.id.linear_layout_deductions_nine);
        checkBoxHasDeductionsNine = findViewById(R.id.check_box_has_deductions_nine);
        linearLayoutDetailsDeductionsNine = findViewById(R.id.linear_layout_details_deductions_nine);
        textInputLayoutTitleDeductionsNine = findViewById(R.id.text_input_layout_title_deductions_nine);
        editTextTitleDeductionsNine = findViewById(R.id.edit_text_title_deductions_nine);
        textInputLayoutAmountDeductionsNine = findViewById(R.id.text_input_layout_amount_deductions_nine);
        editTextAmountDeductionsNine = findViewById(R.id.edit_text_amount_deductions_nine);


        cardViewDeductionsTen = findViewById(R.id.card_view_deductions_ten);
        linearLayoutDeductionsTen = findViewById(R.id.linear_layout_deductions_ten);
        checkBoxHasDeductionsTen = findViewById(R.id.check_box_has_deductions_ten);
        linearLayoutDetailsDeductionsTen = findViewById(R.id.linear_layout_details_deductions_ten);
        textInputLayoutTitleDeductionsTen = findViewById(R.id.text_input_layout_title_deductions_ten);
        editTextTitleDeductionsTen = findViewById(R.id.edit_text_title_deductions_ten);
        textInputLayoutAmountDeductionsTen = findViewById(R.id.text_input_layout_amount_deductions_ten);
        editTextAmountDeductionsTen = findViewById(R.id.edit_text_amount_deductions_ten);


        cardViewEmployee = findViewById(R.id.card_view_employee);
        textViewEmployeeTitle = findViewById(R.id.text_view_employee_title);
        linearLayoutMainEmployee = findViewById(R.id.linear_layout_main_employee);
        relativeLayoutImageMainEmployee = findViewById(R.id.relative_layout_image_main_employee);
        relativeLayoutOuterCircleImageViewEmployee = findViewById(R.id.relative_layout_outer_circle_image_view_employee);
        circleImageViewPicEmployee = findViewById(R.id.circle_image_view_pic_employee);
        relativeLayoutInnerTextViewEmployee = findViewById(R.id.relative_layout_inner_text_view_employee);
        textViewAbbEmployee = findViewById(R.id.text_view_abb_employee);
        textViewEmployeeName = findViewById(R.id.text_view_employee_name);
        textViewEmployeeJobTitle = findViewById(R.id.text_view_employee_job_title);


        fabSend = findViewById(R.id.fab_send);
        fabEdit = findViewById(R.id.fab_edit);

        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);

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

        toolbar.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        appBarLayout.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        coordinatorLayout.setBackground(ContextCompat.getDrawable(this, ColorProvider.DrawableRootLayoutBackground(USER_SUB_ACCOUNT_TYPE)));

        textViewActivityTitle.setText(activityTitle);
        textViewActivityTitle.setVisibility(View.VISIBLE);
        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));

        cardViewEmployee.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        if (USER_SUB_ACCOUNT_TYPE.equalsIgnoreCase("StaffTypeB") ||
                USER_SUB_ACCOUNT_TYPE.equalsIgnoreCase("SchoolAdmin")) {
            if(showEmployee > 0){
                cardViewEmployee.setVisibility(View.VISIBLE);
            }else{
                cardViewEmployee.setVisibility(View.GONE);
            }
            isCreator = 1;
        } else {
            isCreator = 0;
            cardViewEmployee.setVisibility(View.GONE);
        }


        cardViewEarningsOne.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        checkBoxHasEarningsOne.setText("Has earning component one");
        checkBoxHasEarningsOne.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxHasEarningsOne.setTypeface(mTypefaceHeading);
        checkBoxHasEarningsOne.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(linearLayoutDetailsEarningsOne);
                } else {
                    AnimationHelper.collapse(linearLayoutDetailsEarningsOne);
                }
            }
        });

        textInputLayoutTitleEarningsOne.setCounterEnabled(true);
        textInputLayoutTitleEarningsOne.setErrorEnabled(true);
        textInputLayoutTitleEarningsOne.setCounterMaxLength(150);
        textInputLayoutTitleEarningsOne.setTypeface(mTypefaceHeading);

        editTextTitleEarningsOne.setTypeface(mTypefaceSubHeading);
        editTextTitleEarningsOne.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitleEarningsOne.setHint("");
            editTextTitleEarningsOne.setHint("Earnings component one title");
            editTextTitleEarningsOne.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitleEarningsOne.setHint("");
            textInputLayoutTitleEarningsOne.setHint("Earnings component one title");
        }

        textInputLayoutAmountEarningsOne.setCounterEnabled(true);
        textInputLayoutAmountEarningsOne.setErrorEnabled(true);
        textInputLayoutAmountEarningsOne.setCounterMaxLength(10);
        textInputLayoutAmountEarningsOne.setTypeface(mTypefaceHeading);

        editTextAmountEarningsOne.setTypeface(mTypefaceSubHeading);
        editTextAmountEarningsOne.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAmountEarningsOne.setHint("");
            editTextAmountEarningsOne.setHint("Earnings component one amount");
            editTextAmountEarningsOne.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextAmountEarningsOne.setHint("");
            textInputLayoutAmountEarningsOne.setHint("Earnings component one amount");
        }


        cardViewEarningsTwo.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        checkBoxHasEarningsTwo.setText("Has earning component two");
        checkBoxHasEarningsTwo.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxHasEarningsTwo.setTypeface(mTypefaceHeading);
        checkBoxHasEarningsTwo.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    checkBoxHasEarningsThree.setEnabled(true);
                    AnimationHelper.expand(linearLayoutDetailsEarningsTwo);
                } else {
                    checkBoxHasEarningsThree.setEnabled(false);
                    AnimationHelper.collapse(linearLayoutDetailsEarningsTwo);
                }
            }
        });

        textInputLayoutTitleEarningsTwo.setCounterEnabled(true);
        textInputLayoutTitleEarningsTwo.setErrorEnabled(true);
        textInputLayoutTitleEarningsTwo.setCounterMaxLength(150);
        textInputLayoutTitleEarningsTwo.setTypeface(mTypefaceHeading);

        editTextTitleEarningsTwo.setTypeface(mTypefaceSubHeading);
        editTextTitleEarningsTwo.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitleEarningsTwo.setHint("");
            editTextTitleEarningsTwo.setHint("Earnings component two title");
            editTextTitleEarningsTwo.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitleEarningsTwo.setHint("");
            textInputLayoutTitleEarningsTwo.setHint("Earnings component two title");
        }

        textInputLayoutAmountEarningsTwo.setCounterEnabled(true);
        textInputLayoutAmountEarningsTwo.setErrorEnabled(true);
        textInputLayoutAmountEarningsTwo.setCounterMaxLength(10);
        textInputLayoutAmountEarningsTwo.setTypeface(mTypefaceHeading);

        editTextAmountEarningsTwo.setTypeface(mTypefaceSubHeading);
        editTextAmountEarningsTwo.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAmountEarningsTwo.setHint("");
            editTextAmountEarningsTwo.setHint("Earnings component two amount");
            editTextAmountEarningsTwo.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextAmountEarningsTwo.setHint("");
            textInputLayoutAmountEarningsTwo.setHint("Earnings component two amount");
        }


        cardViewEarningsThree.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        checkBoxHasEarningsThree.setText("Has earning component three");
        checkBoxHasEarningsThree.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxHasEarningsThree.setTypeface(mTypefaceHeading);
        checkBoxHasEarningsThree.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    checkBoxHasEarningsFour.setEnabled(true);
                    AnimationHelper.expand(linearLayoutDetailsEarningsThree);
                } else {
                    checkBoxHasEarningsFour.setEnabled(false);
                    AnimationHelper.collapse(linearLayoutDetailsEarningsThree);
                }
            }
        });

        textInputLayoutTitleEarningsThree.setCounterEnabled(true);
        textInputLayoutTitleEarningsThree.setErrorEnabled(true);
        textInputLayoutTitleEarningsThree.setCounterMaxLength(150);
        textInputLayoutTitleEarningsThree.setTypeface(mTypefaceHeading);

        editTextTitleEarningsThree.setTypeface(mTypefaceSubHeading);
        editTextTitleEarningsThree.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitleEarningsThree.setHint("");
            editTextTitleEarningsThree.setHint("Earnings component three title");
            editTextTitleEarningsThree.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitleEarningsThree.setHint("");
            textInputLayoutTitleEarningsThree.setHint("Earnings component three title");
        }

        textInputLayoutAmountEarningsThree.setCounterEnabled(true);
        textInputLayoutAmountEarningsThree.setErrorEnabled(true);
        textInputLayoutAmountEarningsThree.setCounterMaxLength(10);
        textInputLayoutAmountEarningsThree.setTypeface(mTypefaceHeading);

        editTextAmountEarningsThree.setTypeface(mTypefaceSubHeading);
        editTextAmountEarningsThree.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAmountEarningsThree.setHint("");
            editTextAmountEarningsThree.setHint("Earnings component three amount");
            editTextAmountEarningsThree.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextAmountEarningsThree.setHint("");
            textInputLayoutAmountEarningsThree.setHint("Earnings component three amount");
        }


        cardViewEarningsFour.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        checkBoxHasEarningsFour.setText("Has earning component four");
        checkBoxHasEarningsFour.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxHasEarningsFour.setTypeface(mTypefaceHeading);
        checkBoxHasEarningsFour.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    checkBoxHasEarningsFive.setEnabled(true);
                    AnimationHelper.expand(linearLayoutDetailsEarningsFour);
                } else {
                    checkBoxHasEarningsFive.setEnabled(false);
                    AnimationHelper.collapse(linearLayoutDetailsEarningsFour);
                }
            }
        });

        textInputLayoutTitleEarningsFour.setCounterEnabled(true);
        textInputLayoutTitleEarningsFour.setErrorEnabled(true);
        textInputLayoutTitleEarningsFour.setCounterMaxLength(150);
        textInputLayoutTitleEarningsFour.setTypeface(mTypefaceHeading);

        editTextTitleEarningsFour.setTypeface(mTypefaceSubHeading);
        editTextTitleEarningsFour.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitleEarningsFour.setHint("");
            editTextTitleEarningsFour.setHint("Earnings component four title");
            editTextTitleEarningsFour.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitleEarningsFour.setHint("");
            textInputLayoutTitleEarningsFour.setHint("Earnings component four title");
        }

        textInputLayoutAmountEarningsFour.setCounterEnabled(true);
        textInputLayoutAmountEarningsFour.setErrorEnabled(true);
        textInputLayoutAmountEarningsFour.setCounterMaxLength(10);
        textInputLayoutAmountEarningsFour.setTypeface(mTypefaceHeading);

        editTextAmountEarningsFour.setTypeface(mTypefaceSubHeading);
        editTextAmountEarningsFour.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAmountEarningsFour.setHint("");
            editTextAmountEarningsFour.setHint("Earnings component four amount");
            editTextAmountEarningsFour.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextAmountEarningsFour.setHint("");
            textInputLayoutAmountEarningsFour.setHint("Earnings component four amount");
        }


        cardViewEarningsFive.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        checkBoxHasEarningsFive.setText("Has earning component five");
        checkBoxHasEarningsFive.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxHasEarningsFive.setTypeface(mTypefaceHeading);
        checkBoxHasEarningsFive.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    checkBoxHasEarningsSix.setEnabled(true);
                    AnimationHelper.expand(linearLayoutDetailsEarningsFive);
                } else {
                    checkBoxHasEarningsSix.setEnabled(false);
                    AnimationHelper.collapse(linearLayoutDetailsEarningsFive);
                }
            }
        });

        textInputLayoutTitleEarningsFive.setCounterEnabled(true);
        textInputLayoutTitleEarningsFive.setErrorEnabled(true);
        textInputLayoutTitleEarningsFive.setCounterMaxLength(150);
        textInputLayoutTitleEarningsFive.setTypeface(mTypefaceHeading);

        editTextTitleEarningsFive.setTypeface(mTypefaceSubHeading);
        editTextTitleEarningsFive.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitleEarningsFive.setHint("");
            editTextTitleEarningsFive.setHint("Earnings component five title");
            editTextTitleEarningsFive.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitleEarningsFive.setHint("");
            textInputLayoutTitleEarningsFive.setHint("Earnings component five title");
        }

        textInputLayoutAmountEarningsFive.setCounterEnabled(true);
        textInputLayoutAmountEarningsFive.setErrorEnabled(true);
        textInputLayoutAmountEarningsFive.setCounterMaxLength(10);
        textInputLayoutAmountEarningsFive.setTypeface(mTypefaceHeading);

        editTextAmountEarningsFive.setTypeface(mTypefaceSubHeading);
        editTextAmountEarningsFive.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAmountEarningsFive.setHint("");
            editTextAmountEarningsFive.setHint("Earnings component five amount");
            editTextAmountEarningsFive.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextAmountEarningsFive.setHint("");
            textInputLayoutAmountEarningsFive.setHint("Earnings component five amount");
        }


        cardViewEarningsSix.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        checkBoxHasEarningsSix.setText("Has earning component six");
        checkBoxHasEarningsSix.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxHasEarningsSix.setTypeface(mTypefaceHeading);
        checkBoxHasEarningsSix.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    checkBoxHasEarningsSeven.setEnabled(true);
                    AnimationHelper.expand(linearLayoutDetailsEarningsSix);
                } else {
                    checkBoxHasEarningsSeven.setEnabled(false);
                    AnimationHelper.collapse(linearLayoutDetailsEarningsSix);
                }
            }
        });

        textInputLayoutTitleEarningsSix.setCounterEnabled(true);
        textInputLayoutTitleEarningsSix.setErrorEnabled(true);
        textInputLayoutTitleEarningsSix.setCounterMaxLength(150);
        textInputLayoutTitleEarningsSix.setTypeface(mTypefaceHeading);

        editTextTitleEarningsSix.setTypeface(mTypefaceSubHeading);
        editTextTitleEarningsSix.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitleEarningsSix.setHint("");
            editTextTitleEarningsSix.setHint("Earnings component six title");
            editTextTitleEarningsSix.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitleEarningsSix.setHint("");
            textInputLayoutTitleEarningsSix.setHint("Earnings component six title");
        }

        textInputLayoutAmountEarningsSix.setCounterEnabled(true);
        textInputLayoutAmountEarningsSix.setErrorEnabled(true);
        textInputLayoutAmountEarningsSix.setCounterMaxLength(10);
        textInputLayoutAmountEarningsSix.setTypeface(mTypefaceHeading);

        editTextAmountEarningsSix.setTypeface(mTypefaceSubHeading);
        editTextAmountEarningsSix.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAmountEarningsSix.setHint("");
            editTextAmountEarningsSix.setHint("Earnings component six amount");
            editTextAmountEarningsSix.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextAmountEarningsSix.setHint("");
            textInputLayoutAmountEarningsSix.setHint("Earnings component six amount");
        }


        cardViewEarningsSeven.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        checkBoxHasEarningsSeven.setText("Has earning component seven");
        checkBoxHasEarningsSeven.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxHasEarningsSeven.setTypeface(mTypefaceHeading);
        checkBoxHasEarningsSeven.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    checkBoxHasEarningsEight.setEnabled(true);
                    AnimationHelper.expand(linearLayoutDetailsEarningsSeven);
                } else {
                    checkBoxHasEarningsEight.setEnabled(false);
                    AnimationHelper.collapse(linearLayoutDetailsEarningsSeven);

                }
            }
        });

        textInputLayoutTitleEarningsSeven.setCounterEnabled(true);
        textInputLayoutTitleEarningsSeven.setErrorEnabled(true);
        textInputLayoutTitleEarningsSeven.setCounterMaxLength(150);
        textInputLayoutTitleEarningsSeven.setTypeface(mTypefaceHeading);

        editTextTitleEarningsSeven.setTypeface(mTypefaceSubHeading);
        editTextTitleEarningsSeven.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitleEarningsSeven.setHint("");
            editTextTitleEarningsSeven.setHint("Earnings component seven title");
            editTextTitleEarningsSeven.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitleEarningsSeven.setHint("");
            textInputLayoutTitleEarningsSeven.setHint("Earnings component seven title");
        }

        textInputLayoutAmountEarningsSeven.setCounterEnabled(true);
        textInputLayoutAmountEarningsSeven.setErrorEnabled(true);
        textInputLayoutAmountEarningsSeven.setCounterMaxLength(10);
        textInputLayoutAmountEarningsSeven.setTypeface(mTypefaceHeading);

        editTextAmountEarningsSeven.setTypeface(mTypefaceSubHeading);
        editTextAmountEarningsSeven.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAmountEarningsSeven.setHint("");
            editTextAmountEarningsSeven.setHint("Earnings component seven amount");
            editTextAmountEarningsSeven.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextAmountEarningsSeven.setHint("");
            textInputLayoutAmountEarningsSeven.setHint("Earnings component seven amount");
        }


        cardViewEarningsEight.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        checkBoxHasEarningsEight.setText("Has earning component eight");
        checkBoxHasEarningsEight.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxHasEarningsEight.setTypeface(mTypefaceHeading);
        checkBoxHasEarningsEight.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    checkBoxHasEarningsNine.setEnabled(true);
                    AnimationHelper.expand(linearLayoutDetailsEarningsEight);
                } else {
                    checkBoxHasEarningsNine.setEnabled(false);
                    AnimationHelper.collapse(linearLayoutDetailsEarningsEight);
                }
            }
        });

        textInputLayoutTitleEarningsEight.setCounterEnabled(true);
        textInputLayoutTitleEarningsEight.setErrorEnabled(true);
        textInputLayoutTitleEarningsEight.setCounterMaxLength(150);
        textInputLayoutTitleEarningsEight.setTypeface(mTypefaceHeading);

        editTextTitleEarningsEight.setTypeface(mTypefaceSubHeading);
        editTextTitleEarningsEight.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitleEarningsEight.setHint("");
            editTextTitleEarningsEight.setHint("Earnings component eight title");
            editTextTitleEarningsEight.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitleEarningsEight.setHint("");
            textInputLayoutTitleEarningsEight.setHint("Earnings component eight title");
        }

        textInputLayoutAmountEarningsEight.setCounterEnabled(true);
        textInputLayoutAmountEarningsEight.setErrorEnabled(true);
        textInputLayoutAmountEarningsEight.setCounterMaxLength(10);
        textInputLayoutAmountEarningsEight.setTypeface(mTypefaceHeading);

        editTextAmountEarningsEight.setTypeface(mTypefaceSubHeading);
        editTextAmountEarningsEight.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAmountEarningsEight.setHint("");
            editTextAmountEarningsEight.setHint("Earnings component eight amount");
            editTextAmountEarningsEight.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextAmountEarningsEight.setHint("");
            textInputLayoutAmountEarningsEight.setHint("Earnings component eight amount");
        }


        cardViewEarningsNine.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        checkBoxHasEarningsNine.setText("Has earning component nine");
        checkBoxHasEarningsNine.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxHasEarningsNine.setTypeface(mTypefaceHeading);
        checkBoxHasEarningsNine.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    checkBoxHasEarningsTen.setEnabled(true);
                    AnimationHelper.expand(linearLayoutDetailsEarningsNine);
                } else {
                    checkBoxHasEarningsTen.setEnabled(false);
                    AnimationHelper.collapse(linearLayoutDetailsEarningsNine);
                }
            }
        });

        textInputLayoutTitleEarningsNine.setCounterEnabled(true);
        textInputLayoutTitleEarningsNine.setErrorEnabled(true);
        textInputLayoutTitleEarningsNine.setCounterMaxLength(150);
        textInputLayoutTitleEarningsNine.setTypeface(mTypefaceHeading);

        editTextTitleEarningsNine.setTypeface(mTypefaceSubHeading);
        editTextTitleEarningsNine.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitleEarningsNine.setHint("");
            editTextTitleEarningsNine.setHint("Earnings component nine title");
            editTextTitleEarningsNine.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitleEarningsNine.setHint("");
            textInputLayoutTitleEarningsNine.setHint("Earnings component nine title");
        }

        textInputLayoutAmountEarningsNine.setCounterEnabled(true);
        textInputLayoutAmountEarningsNine.setErrorEnabled(true);
        textInputLayoutAmountEarningsNine.setCounterMaxLength(10);
        textInputLayoutAmountEarningsNine.setTypeface(mTypefaceHeading);

        editTextAmountEarningsNine.setTypeface(mTypefaceSubHeading);
        editTextAmountEarningsNine.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAmountEarningsNine.setHint("");
            editTextAmountEarningsNine.setHint("Earnings component nine amount");
            editTextAmountEarningsNine.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextAmountEarningsNine.setHint("");
            textInputLayoutAmountEarningsNine.setHint("Earnings component nine amount");
        }


        cardViewEarningsTen.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        checkBoxHasEarningsTen.setText("Has earning component ten");
        checkBoxHasEarningsTen.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxHasEarningsTen.setTypeface(mTypefaceHeading);
        checkBoxHasEarningsTen.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(linearLayoutDetailsEarningsTen);
                } else {
                    AnimationHelper.collapse(linearLayoutDetailsEarningsTen);
                }
            }
        });

        textInputLayoutTitleEarningsTen.setCounterEnabled(true);
        textInputLayoutTitleEarningsTen.setErrorEnabled(true);
        textInputLayoutTitleEarningsTen.setCounterMaxLength(150);
        textInputLayoutTitleEarningsTen.setTypeface(mTypefaceHeading);

        editTextTitleEarningsTen.setTypeface(mTypefaceSubHeading);
        editTextTitleEarningsTen.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitleEarningsTen.setHint("");
            editTextTitleEarningsTen.setHint("Earnings component ten title");
            editTextTitleEarningsTen.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitleEarningsTen.setHint("");
            textInputLayoutTitleEarningsTen.setHint("Earnings component ten title");
        }

        textInputLayoutAmountEarningsTen.setCounterEnabled(true);
        textInputLayoutAmountEarningsTen.setErrorEnabled(true);
        textInputLayoutAmountEarningsTen.setCounterMaxLength(10);
        textInputLayoutAmountEarningsTen.setTypeface(mTypefaceHeading);

        editTextAmountEarningsTen.setTypeface(mTypefaceSubHeading);
        editTextAmountEarningsTen.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAmountEarningsTen.setHint("");
            editTextAmountEarningsTen.setHint("Earnings component ten amount");
            editTextAmountEarningsTen.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextAmountEarningsTen.setHint("");
            textInputLayoutAmountEarningsTen.setHint("Earnings component ten amount");
        }


        cardViewDeductionsOne.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        checkBoxHasDeductionsOne.setText("Has deduction component one");
        checkBoxHasDeductionsOne.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxHasDeductionsOne.setTypeface(mTypefaceHeading);
        checkBoxHasDeductionsOne.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    checkBoxHasDeductionsTwo.setEnabled(true);
                    AnimationHelper.expand(linearLayoutDetailsDeductionsOne);
                } else {
                    checkBoxHasDeductionsTwo.setEnabled(false);
                    AnimationHelper.collapse(linearLayoutDetailsDeductionsOne);
                }
            }
        });

        textInputLayoutTitleDeductionsOne.setCounterEnabled(true);
        textInputLayoutTitleDeductionsOne.setErrorEnabled(true);
        textInputLayoutTitleDeductionsOne.setCounterMaxLength(150);
        textInputLayoutTitleDeductionsOne.setTypeface(mTypefaceHeading);

        editTextTitleDeductionsOne.setTypeface(mTypefaceSubHeading);
        editTextTitleDeductionsOne.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitleDeductionsOne.setHint("");
            editTextTitleDeductionsOne.setHint("Deductions component one title");
            editTextTitleDeductionsOne.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitleDeductionsOne.setHint("");
            textInputLayoutTitleDeductionsOne.setHint("Deductions component one title");
        }

        textInputLayoutAmountDeductionsOne.setCounterEnabled(true);
        textInputLayoutAmountDeductionsOne.setErrorEnabled(true);
        textInputLayoutAmountDeductionsOne.setCounterMaxLength(10);
        textInputLayoutAmountDeductionsOne.setTypeface(mTypefaceHeading);

        editTextAmountDeductionsOne.setTypeface(mTypefaceSubHeading);
        editTextAmountDeductionsOne.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAmountDeductionsOne.setHint("");
            editTextAmountDeductionsOne.setHint("Deductions component one amount");
            editTextAmountDeductionsOne.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextAmountDeductionsOne.setHint("");
            textInputLayoutAmountDeductionsOne.setHint("Deductions component one amount");
        }


        cardViewDeductionsTwo.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        checkBoxHasDeductionsTwo.setText("Has deduction component two");
        checkBoxHasDeductionsTwo.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxHasDeductionsTwo.setTypeface(mTypefaceHeading);
        checkBoxHasDeductionsTwo.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    checkBoxHasDeductionsThree.setEnabled(true);
                    AnimationHelper.expand(linearLayoutDetailsDeductionsTwo);
                } else {
                    checkBoxHasDeductionsThree.setEnabled(false);
                    AnimationHelper.collapse(linearLayoutDetailsDeductionsTwo);
                }
            }
        });

        textInputLayoutTitleDeductionsTwo.setCounterEnabled(true);
        textInputLayoutTitleDeductionsTwo.setErrorEnabled(true);
        textInputLayoutTitleDeductionsTwo.setCounterMaxLength(150);
        textInputLayoutTitleDeductionsTwo.setTypeface(mTypefaceHeading);

        editTextTitleDeductionsTwo.setTypeface(mTypefaceSubHeading);
        editTextTitleDeductionsTwo.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitleDeductionsTwo.setHint("");
            editTextTitleDeductionsTwo.setHint("Deductions component two title");
            editTextTitleDeductionsTwo.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitleDeductionsTwo.setHint("");
            textInputLayoutTitleDeductionsTwo.setHint("Deductions component two title");
        }

        textInputLayoutAmountDeductionsTwo.setCounterEnabled(true);
        textInputLayoutAmountDeductionsTwo.setErrorEnabled(true);
        textInputLayoutAmountDeductionsTwo.setCounterMaxLength(10);
        textInputLayoutAmountDeductionsTwo.setTypeface(mTypefaceHeading);

        editTextAmountDeductionsTwo.setTypeface(mTypefaceSubHeading);
        editTextAmountDeductionsTwo.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAmountDeductionsTwo.setHint("");
            editTextAmountDeductionsTwo.setHint("Deductions component two amount");
            editTextAmountDeductionsTwo.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextAmountDeductionsTwo.setHint("");
            textInputLayoutAmountDeductionsTwo.setHint("Deductions component two amount");
        }


        cardViewDeductionsThree.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        checkBoxHasDeductionsThree.setText("Has deduction component three");
        checkBoxHasDeductionsThree.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxHasDeductionsThree.setTypeface(mTypefaceHeading);
        checkBoxHasDeductionsThree.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    checkBoxHasDeductionsFour.setEnabled(true);
                    AnimationHelper.expand(linearLayoutDetailsDeductionsThree);
                } else {
                    checkBoxHasDeductionsFour.setEnabled(false);
                    AnimationHelper.collapse(linearLayoutDetailsDeductionsThree);
                }
            }
        });

        textInputLayoutTitleDeductionsThree.setCounterEnabled(true);
        textInputLayoutTitleDeductionsThree.setErrorEnabled(true);
        textInputLayoutTitleDeductionsThree.setCounterMaxLength(150);
        textInputLayoutTitleDeductionsThree.setTypeface(mTypefaceHeading);

        editTextTitleDeductionsThree.setTypeface(mTypefaceSubHeading);
        editTextTitleDeductionsThree.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitleDeductionsThree.setHint("");
            editTextTitleDeductionsThree.setHint("Deductions component three title");
            editTextTitleDeductionsThree.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitleDeductionsThree.setHint("");
            textInputLayoutTitleDeductionsThree.setHint("Deductions component three title");
        }

        textInputLayoutAmountDeductionsThree.setCounterEnabled(true);
        textInputLayoutAmountDeductionsThree.setErrorEnabled(true);
        textInputLayoutAmountDeductionsThree.setCounterMaxLength(10);
        textInputLayoutAmountDeductionsThree.setTypeface(mTypefaceHeading);

        editTextAmountDeductionsThree.setTypeface(mTypefaceSubHeading);
        editTextAmountDeductionsThree.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAmountDeductionsThree.setHint("");
            editTextAmountDeductionsThree.setHint("Deductions component three amount");
            editTextAmountDeductionsThree.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextAmountDeductionsThree.setHint("");
            textInputLayoutAmountDeductionsThree.setHint("Deductions component three amount");
        }


        cardViewDeductionsFour.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        checkBoxHasDeductionsFour.setText("Has deduction component four");
        checkBoxHasDeductionsFour.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxHasDeductionsFour.setTypeface(mTypefaceHeading);
        checkBoxHasDeductionsFour.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    checkBoxHasDeductionsFive.setEnabled(true);
                    AnimationHelper.expand(linearLayoutDetailsDeductionsFour);
                } else {
                    checkBoxHasDeductionsFive.setEnabled(false);
                    AnimationHelper.collapse(linearLayoutDetailsDeductionsFour);
                }
            }
        });

        textInputLayoutTitleDeductionsFour.setCounterEnabled(true);
        textInputLayoutTitleDeductionsFour.setErrorEnabled(true);
        textInputLayoutTitleDeductionsFour.setCounterMaxLength(150);
        textInputLayoutTitleDeductionsFour.setTypeface(mTypefaceHeading);

        editTextTitleDeductionsFour.setTypeface(mTypefaceSubHeading);
        editTextTitleDeductionsFour.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitleDeductionsFour.setHint("");
            editTextTitleDeductionsFour.setHint("Deductions component four title");
            editTextTitleDeductionsFour.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitleDeductionsFour.setHint("");
            textInputLayoutTitleDeductionsFour.setHint("Deductions component four title");
        }

        textInputLayoutAmountDeductionsFour.setCounterEnabled(true);
        textInputLayoutAmountDeductionsFour.setErrorEnabled(true);
        textInputLayoutAmountDeductionsFour.setCounterMaxLength(10);
        textInputLayoutAmountDeductionsFour.setTypeface(mTypefaceHeading);

        editTextAmountDeductionsFour.setTypeface(mTypefaceSubHeading);
        editTextAmountDeductionsFour.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAmountDeductionsFour.setHint("");
            editTextAmountDeductionsFour.setHint("Deductions component four amount");
            editTextAmountDeductionsFour.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextAmountDeductionsFour.setHint("");
            textInputLayoutAmountDeductionsFour.setHint("Deductions component four amount");
        }


        cardViewDeductionsFive.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        checkBoxHasDeductionsFive.setText("Has deduction component five");
        checkBoxHasDeductionsFive.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxHasDeductionsFive.setTypeface(mTypefaceHeading);
        checkBoxHasDeductionsFive.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    checkBoxHasDeductionsSix.setEnabled(true);
                    AnimationHelper.expand(linearLayoutDetailsDeductionsFive);
                } else {
                    checkBoxHasDeductionsSix.setEnabled(false);
                    AnimationHelper.collapse(linearLayoutDetailsDeductionsFive);
                }
            }
        });

        textInputLayoutTitleDeductionsFive.setCounterEnabled(true);
        textInputLayoutTitleDeductionsFive.setErrorEnabled(true);
        textInputLayoutTitleDeductionsFive.setCounterMaxLength(150);
        textInputLayoutTitleDeductionsFive.setTypeface(mTypefaceHeading);

        editTextTitleDeductionsFive.setTypeface(mTypefaceSubHeading);
        editTextTitleDeductionsFive.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitleDeductionsFive.setHint("");
            editTextTitleDeductionsFive.setHint("Deductions component five title");
            editTextTitleDeductionsFive.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitleDeductionsFive.setHint("");
            textInputLayoutTitleDeductionsFive.setHint("Deductions component five title");
        }

        textInputLayoutAmountDeductionsFive.setCounterEnabled(true);
        textInputLayoutAmountDeductionsFive.setErrorEnabled(true);
        textInputLayoutAmountDeductionsFive.setCounterMaxLength(10);
        textInputLayoutAmountDeductionsFive.setTypeface(mTypefaceHeading);

        editTextAmountDeductionsFive.setTypeface(mTypefaceSubHeading);
        editTextAmountDeductionsFive.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAmountDeductionsFive.setHint("");
            editTextAmountDeductionsFive.setHint("Deductions component five amount");
            editTextAmountDeductionsFive.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextAmountDeductionsFive.setHint("");
            textInputLayoutAmountDeductionsFive.setHint("Deductions component five amount");
        }


        cardViewDeductionsSix.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        checkBoxHasDeductionsSix.setText("Has deduction component six");
        checkBoxHasDeductionsSix.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxHasDeductionsSix.setTypeface(mTypefaceHeading);
        checkBoxHasDeductionsSix.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    checkBoxHasDeductionsSeven.setEnabled(true);
                    AnimationHelper.expand(linearLayoutDetailsDeductionsSix);
                } else {
                    checkBoxHasDeductionsSeven.setEnabled(false);
                    AnimationHelper.collapse(linearLayoutDetailsDeductionsSix);

                }
            }
        });

        textInputLayoutTitleDeductionsSix.setCounterEnabled(true);
        textInputLayoutTitleDeductionsSix.setErrorEnabled(true);
        textInputLayoutTitleDeductionsSix.setCounterMaxLength(150);
        textInputLayoutTitleDeductionsSix.setTypeface(mTypefaceHeading);

        editTextTitleDeductionsSix.setTypeface(mTypefaceSubHeading);
        editTextTitleDeductionsSix.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitleDeductionsSix.setHint("");
            editTextTitleDeductionsSix.setHint("Deductions component six title");
            editTextTitleDeductionsSix.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitleDeductionsSix.setHint("");
            textInputLayoutTitleDeductionsSix.setHint("Deductions component six title");
        }

        textInputLayoutAmountDeductionsSix.setCounterEnabled(true);
        textInputLayoutAmountDeductionsSix.setErrorEnabled(true);
        textInputLayoutAmountDeductionsSix.setCounterMaxLength(10);
        textInputLayoutAmountDeductionsSix.setTypeface(mTypefaceHeading);

        editTextAmountDeductionsSix.setTypeface(mTypefaceSubHeading);
        editTextAmountDeductionsSix.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAmountDeductionsSix.setHint("");
            editTextAmountDeductionsSix.setHint("Deductions component six amount");
            editTextAmountDeductionsSix.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextAmountDeductionsSix.setHint("");
            textInputLayoutAmountDeductionsSix.setHint("Deductions component six amount");
        }


        cardViewDeductionsSeven.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        checkBoxHasDeductionsSeven.setText("Has deduction component seven");
        checkBoxHasDeductionsSeven.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxHasDeductionsSeven.setTypeface(mTypefaceHeading);
        checkBoxHasDeductionsSeven.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    checkBoxHasDeductionsEight.setEnabled(true);
                    AnimationHelper.expand(linearLayoutDetailsDeductionsSeven);
                } else {
                    checkBoxHasDeductionsEight.setEnabled(false);
                    AnimationHelper.collapse(linearLayoutDetailsDeductionsSeven);
                }
            }
        });

        textInputLayoutTitleDeductionsSeven.setCounterEnabled(true);
        textInputLayoutTitleDeductionsSeven.setErrorEnabled(true);
        textInputLayoutTitleDeductionsSeven.setCounterMaxLength(150);
        textInputLayoutTitleDeductionsSeven.setTypeface(mTypefaceHeading);

        editTextTitleDeductionsSeven.setTypeface(mTypefaceSubHeading);
        editTextTitleDeductionsSeven.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitleDeductionsSeven.setHint("");
            editTextTitleDeductionsSeven.setHint("Deductions component seven title");
            editTextTitleDeductionsSeven.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitleDeductionsSeven.setHint("");
            textInputLayoutTitleDeductionsSeven.setHint("Deductions component seven title");
        }

        textInputLayoutAmountDeductionsSeven.setCounterEnabled(true);
        textInputLayoutAmountDeductionsSeven.setErrorEnabled(true);
        textInputLayoutAmountDeductionsSeven.setCounterMaxLength(10);
        textInputLayoutAmountDeductionsSeven.setTypeface(mTypefaceHeading);

        editTextAmountDeductionsSeven.setTypeface(mTypefaceSubHeading);
        editTextAmountDeductionsSeven.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAmountDeductionsSeven.setHint("");
            editTextAmountDeductionsSeven.setHint("Deductions component seven amount");
            editTextAmountDeductionsSeven.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextAmountDeductionsSeven.setHint("");
            textInputLayoutAmountDeductionsSeven.setHint("Deductions component seven amount");
        }


        cardViewDeductionsEight.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        checkBoxHasDeductionsEight.setText("Has deduction component eight");
        checkBoxHasDeductionsEight.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxHasDeductionsEight.setTypeface(mTypefaceHeading);
        checkBoxHasDeductionsEight.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    checkBoxHasDeductionsNine.setEnabled(true);
                    AnimationHelper.expand(linearLayoutDetailsDeductionsEight);
                } else {
                    checkBoxHasDeductionsNine.setEnabled(false);
                    AnimationHelper.collapse(linearLayoutDetailsDeductionsEight);
                }
            }
        });

        textInputLayoutTitleDeductionsEight.setCounterEnabled(true);
        textInputLayoutTitleDeductionsEight.setErrorEnabled(true);
        textInputLayoutTitleDeductionsEight.setCounterMaxLength(150);
        textInputLayoutTitleDeductionsEight.setTypeface(mTypefaceHeading);

        editTextTitleDeductionsEight.setTypeface(mTypefaceSubHeading);
        editTextTitleDeductionsEight.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitleDeductionsEight.setHint("");
            editTextTitleDeductionsEight.setHint("Deductions component eight title");
            editTextTitleDeductionsEight.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitleDeductionsEight.setHint("");
            textInputLayoutTitleDeductionsEight.setHint("Deductions component eight title");
        }

        textInputLayoutAmountDeductionsEight.setCounterEnabled(true);
        textInputLayoutAmountDeductionsEight.setErrorEnabled(true);
        textInputLayoutAmountDeductionsEight.setCounterMaxLength(10);
        textInputLayoutAmountDeductionsEight.setTypeface(mTypefaceHeading);

        editTextAmountDeductionsEight.setTypeface(mTypefaceSubHeading);
        editTextAmountDeductionsEight.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAmountDeductionsEight.setHint("");
            editTextAmountDeductionsEight.setHint("Deductions component eight amount");
            editTextAmountDeductionsEight.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextAmountDeductionsEight.setHint("");
            textInputLayoutAmountDeductionsEight.setHint("Deductions component eight amount");
        }


        cardViewDeductionsNine.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        checkBoxHasDeductionsNine.setText("Has deduction component nine");
        checkBoxHasDeductionsNine.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxHasDeductionsNine.setTypeface(mTypefaceHeading);
        checkBoxHasDeductionsNine.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    checkBoxHasDeductionsTen.setEnabled(true);
                    AnimationHelper.expand(linearLayoutDetailsDeductionsNine);
                } else {
                    checkBoxHasDeductionsTen.setEnabled(false);
                    AnimationHelper.collapse(linearLayoutDetailsDeductionsNine);
                }
            }
        });

        textInputLayoutTitleDeductionsNine.setCounterEnabled(true);
        textInputLayoutTitleDeductionsNine.setErrorEnabled(true);
        textInputLayoutTitleDeductionsNine.setCounterMaxLength(150);
        textInputLayoutTitleDeductionsNine.setTypeface(mTypefaceHeading);

        editTextTitleDeductionsNine.setTypeface(mTypefaceSubHeading);
        editTextTitleDeductionsNine.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitleDeductionsNine.setHint("");
            editTextTitleDeductionsNine.setHint("Deductions component nine title");
            editTextTitleDeductionsNine.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitleDeductionsNine.setHint("");
            textInputLayoutTitleDeductionsNine.setHint("Deductions component nine title");
        }

        textInputLayoutAmountDeductionsNine.setCounterEnabled(true);
        textInputLayoutAmountDeductionsNine.setErrorEnabled(true);
        textInputLayoutAmountDeductionsNine.setCounterMaxLength(10);
        textInputLayoutAmountDeductionsNine.setTypeface(mTypefaceHeading);

        editTextAmountDeductionsNine.setTypeface(mTypefaceSubHeading);
        editTextAmountDeductionsNine.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAmountDeductionsNine.setHint("");
            editTextAmountDeductionsNine.setHint("Deductions component nine amount");
            editTextAmountDeductionsNine.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextAmountDeductionsNine.setHint("");
            textInputLayoutAmountDeductionsNine.setHint("Deductions component nine amount");
        }


        cardViewDeductionsTen.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        checkBoxHasDeductionsTen.setText("Has deduction component ten");
        checkBoxHasDeductionsTen.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorSecondaryText()));
        checkBoxHasDeductionsTen.setTypeface(mTypefaceHeading);
        checkBoxHasDeductionsTen.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(linearLayoutDetailsDeductionsTen);
                } else {
                    AnimationHelper.collapse(linearLayoutDetailsDeductionsTen);
                }
            }
        });

        textInputLayoutTitleDeductionsTen.setCounterEnabled(true);
        textInputLayoutTitleDeductionsTen.setErrorEnabled(true);
        textInputLayoutTitleDeductionsTen.setCounterMaxLength(150);
        textInputLayoutTitleDeductionsTen.setTypeface(mTypefaceHeading);

        editTextTitleDeductionsTen.setTypeface(mTypefaceSubHeading);
        editTextTitleDeductionsTen.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitleDeductionsTen.setHint("");
            editTextTitleDeductionsTen.setHint("Deductions component ten title");
            editTextTitleDeductionsTen.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitleDeductionsTen.setHint("");
            textInputLayoutTitleDeductionsTen.setHint("Deductions component ten title");
        }

        textInputLayoutAmountDeductionsTen.setCounterEnabled(true);
        textInputLayoutAmountDeductionsTen.setErrorEnabled(true);
        textInputLayoutAmountDeductionsTen.setCounterMaxLength(10);
        textInputLayoutAmountDeductionsTen.setTypeface(mTypefaceHeading);

        editTextAmountDeductionsTen.setTypeface(mTypefaceSubHeading);
        editTextAmountDeductionsTen.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAmountDeductionsTen.setHint("");
            editTextAmountDeductionsTen.setHint("Deductions component ten amount");
            editTextAmountDeductionsTen.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextAmountDeductionsTen.setHint("");
            textInputLayoutAmountDeductionsTen.setHint("Deductions component ten amount");
        }


        cardViewEmployee.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewEmployeeName.setTypeface(mTypefaceHeading);
        textViewEmployeeName.setTextColor(ContextCompat.getColor(textViewEmployeeName.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewEmployeeTitle.setTypeface(mTypefaceSubHeading);
        textViewEmployeeTitle.setTextColor(ContextCompat.getColor(textViewEmployeeTitle.getContext(),
                ColorProvider.ColorSecondaryText()));

        textViewEmployeeJobTitle.setTypeface(mTypefaceSubHeading);
        textViewEmployeeJobTitle.setTextColor(ContextCompat.getColor(textViewEmployeeJobTitle.getContext(),
                ColorProvider.ColorSecondaryText()));

        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(final View view) {
                if (changesMade) {

                    if (numberOfEarningsComponent > 0 && editTextTitleEarningsOne.getText().length() > 150) {
                        setSnackbar("Earnings component one title has to be less than 150 characters", "alert");
                    } else if (numberOfEarningsComponent > 0 && editTextTitleEarningsOne.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Earnings component one title cannot be blank ", "alert");
                    } else if (numberOfEarningsComponent > 0 && editTextAmountEarningsOne.getText().length() > 10) {
                        setSnackbar("Earnings component one amount has to be less than 10 digits", "alert");
                    } else if (numberOfEarningsComponent > 0 && editTextAmountEarningsOne.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Earnings component two amount cannot be blank ", "alert");

                    } else if (numberOfEarningsComponent > 1 && editTextTitleEarningsTwo.getText().length() > 150) {
                        setSnackbar("Earnings component two title has to be less than 150 characters", "alert");
                    } else if (numberOfEarningsComponent > 1 && editTextTitleEarningsTwo.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Earnings component two title cannot be blank ", "alert");
                    } else if (numberOfEarningsComponent > 1 && editTextAmountEarningsTwo.getText().length() > 10) {
                        setSnackbar("Earnings component two amount has to be less than 10 digits", "alert");
                    } else if (numberOfEarningsComponent > 1 && editTextAmountEarningsTwo.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Earnings component two amount cannot be blank ", "alert");

                    } else if (numberOfEarningsComponent > 2 && editTextTitleEarningsThree.getText().length() > 150) {
                        setSnackbar("Earnings component three title has to be less than 150 characters", "alert");
                    } else if (numberOfEarningsComponent > 2 && editTextTitleEarningsThree.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Earnings component three title cannot be blank ", "alert");
                    } else if (numberOfEarningsComponent > 2 && editTextAmountEarningsThree.getText().length() > 10) {
                        setSnackbar("Earnings component three amount has to be less than 10 digits", "alert");
                    } else if (numberOfEarningsComponent > 2 && editTextAmountEarningsThree.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Earnings component three amount cannot be blank ", "alert");

                    } else if (numberOfEarningsComponent > 2 && editTextTitleEarningsThree.getText().length() > 150) {
                        setSnackbar("Earnings component three title has to be less than 150 characters", "alert");
                    } else if (numberOfEarningsComponent > 2 && editTextTitleEarningsThree.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Earnings component three title cannot be blank ", "alert");
                    } else if (numberOfEarningsComponent > 2 && editTextAmountEarningsThree.getText().length() > 10) {
                        setSnackbar("Earnings component three amount has to be less than 10 digits", "alert");
                    } else if (numberOfEarningsComponent > 2 && editTextAmountEarningsThree.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Earnings component three amount cannot be blank ", "alert");

                    } else if (numberOfEarningsComponent > 3 && editTextTitleEarningsFour.getText().length() > 150) {
                        setSnackbar("Earnings component four title has to be less than 150 characters", "alert");
                    } else if (numberOfEarningsComponent > 3 && editTextTitleEarningsFour.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Earnings component four title cannot be blank ", "alert");
                    } else if (numberOfEarningsComponent > 3 && editTextAmountEarningsFour.getText().length() > 10) {
                        setSnackbar("Earnings component four amount has to be less than 10 digits", "alert");
                    } else if (numberOfEarningsComponent > 3 && editTextAmountEarningsFour.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Earnings component four amount cannot be blank ", "alert");

                    } else if (numberOfEarningsComponent > 4 && editTextTitleEarningsFive.getText().length() > 150) {
                        setSnackbar("Earnings component five title has to be less than 150 characters", "alert");
                    } else if (numberOfEarningsComponent > 4 && editTextTitleEarningsFive.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Earnings component five title cannot be blank ", "alert");
                    } else if (numberOfEarningsComponent > 4 && editTextAmountEarningsFive.getText().length() > 10) {
                        setSnackbar("Earnings component five amount has to be less than 10 digits", "alert");
                    } else if (numberOfEarningsComponent > 4 && editTextAmountEarningsFive.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Earnings component five amount cannot be blank ", "alert");

                    } else if (numberOfEarningsComponent > 5 && editTextTitleEarningsSix.getText().length() > 150) {
                        setSnackbar("Earnings component six title has to be less than 150 characters", "alert");
                    } else if (numberOfEarningsComponent > 5 && editTextTitleEarningsSix.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Earnings component six title cannot be blank ", "alert");
                    } else if (numberOfEarningsComponent > 5 && editTextAmountEarningsSix.getText().length() > 10) {
                        setSnackbar("Earnings component six amount has to be less than 10 digits", "alert");
                    } else if (numberOfEarningsComponent > 5 && editTextAmountEarningsSix.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Earnings component six amount cannot be blank ", "alert");

                    } else if (numberOfEarningsComponent > 6 && editTextTitleEarningsSeven.getText().length() > 150) {
                        setSnackbar("Earnings component seven title has to be less than 150 characters", "alert");
                    } else if (numberOfEarningsComponent > 6 && editTextTitleEarningsSeven.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Earnings component seven title cannot be blank ", "alert");
                    } else if (numberOfEarningsComponent > 6 && editTextAmountEarningsSeven.getText().length() > 10) {
                        setSnackbar("Earnings component seven amount has to be less than 10 digits", "alert");
                    } else if (numberOfEarningsComponent > 6 && editTextAmountEarningsSeven.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Earnings component seven amount cannot be blank ", "alert");

                    } else if (numberOfEarningsComponent > 7 && editTextTitleEarningsEight.getText().length() > 150) {
                        setSnackbar("Earnings component eight title has to be less than 150 characters", "alert");
                    } else if (numberOfEarningsComponent > 7 && editTextTitleEarningsEight.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Earnings component eight title cannot be blank ", "alert");
                    } else if (numberOfEarningsComponent > 7 && editTextAmountEarningsEight.getText().length() > 10) {
                        setSnackbar("Earnings component eight amount has to be less than 10 digits", "alert");
                    } else if (numberOfEarningsComponent > 7 && editTextAmountEarningsEight.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Earnings component eight amount cannot be blank ", "alert");

                    } else if (numberOfEarningsComponent > 8 && editTextTitleEarningsNine.getText().length() > 150) {
                        setSnackbar("Earnings component nine title has to be less than 150 characters", "alert");
                    } else if (numberOfEarningsComponent > 8 && editTextTitleEarningsNine.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Earnings component nine title cannot be blank ", "alert");
                    } else if (numberOfEarningsComponent > 8 && editTextAmountEarningsNine.getText().length() > 10) {
                        setSnackbar("Earnings component nine amount has to be less than 10 digits", "alert");
                    } else if (numberOfEarningsComponent > 8 && editTextAmountEarningsNine.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Earnings component nine amount cannot be blank ", "alert");

                    } else if (numberOfEarningsComponent > 9 && editTextTitleEarningsTen.getText().length() > 150) {
                        setSnackbar("Earnings component ten title has to be less than 150 characters", "alert");
                    } else if (numberOfEarningsComponent > 9 && editTextTitleEarningsTen.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Earnings component ten title cannot be blank ", "alert");
                    } else if (numberOfEarningsComponent > 9 && editTextAmountEarningsTen.getText().length() > 10) {
                        setSnackbar("Earnings component ten amount has to be less than 10 digits", "alert");
                    } else if (numberOfEarningsComponent > 9 && editTextAmountEarningsTen.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Earnings component ten amount cannot be blank ", "alert");
                    }

                    else if (numberOfDeductionsComponent > 0 && editTextTitleDeductionsOne.getText().length() > 150) {
                        setSnackbar("Deductions component one title has to be less than 150 characters", "alert");
                    } else if (numberOfDeductionsComponent > 0 && editTextTitleDeductionsOne.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Deductions component one title cannot be blank ", "alert");
                    } else if (numberOfDeductionsComponent > 0 && editTextAmountDeductionsOne.getText().length() > 10) {
                        setSnackbar("Deductions component one amount has to be less than 10 digits", "alert");
                    } else if (numberOfDeductionsComponent > 0 && editTextAmountDeductionsOne.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Deductions component two amount cannot be blank ", "alert");

                    } else if (numberOfDeductionsComponent > 1 && editTextTitleDeductionsTwo.getText().length() > 150) {
                        setSnackbar("Deductions component two title has to be less than 150 characters", "alert");
                    } else if (numberOfDeductionsComponent > 1 && editTextTitleDeductionsTwo.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Deductions component two title cannot be blank ", "alert");
                    } else if (numberOfDeductionsComponent > 1 && editTextAmountDeductionsTwo.getText().length() > 10) {
                        setSnackbar("Deductions component two amount has to be less than 10 digits", "alert");
                    } else if (numberOfDeductionsComponent > 1 && editTextAmountDeductionsTwo.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Deductions component two amount cannot be blank ", "alert");

                    } else if (numberOfDeductionsComponent > 2 && editTextTitleDeductionsThree.getText().length() > 150) {
                        setSnackbar("Deductions component three title has to be less than 150 characters", "alert");
                    } else if (numberOfDeductionsComponent > 2 && editTextTitleDeductionsThree.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Deductions component three title cannot be blank ", "alert");
                    } else if (numberOfDeductionsComponent > 2 && editTextAmountDeductionsThree.getText().length() > 10) {
                        setSnackbar("Deductions component three amount has to be less than 10 digits", "alert");
                    } else if (numberOfDeductionsComponent > 2 && editTextAmountDeductionsThree.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Deductions component three amount cannot be blank ", "alert");

                    } else if (numberOfDeductionsComponent > 2 && editTextTitleDeductionsThree.getText().length() > 150) {
                        setSnackbar("Deductions component three title has to be less than 150 characters", "alert");
                    } else if (numberOfDeductionsComponent > 2 && editTextTitleDeductionsThree.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Deductions component three title cannot be blank ", "alert");
                    } else if (numberOfDeductionsComponent > 2 && editTextAmountDeductionsThree.getText().length() > 10) {
                        setSnackbar("Deductions component three amount has to be less than 10 digits", "alert");
                    } else if (numberOfDeductionsComponent > 2 && editTextAmountDeductionsThree.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Deductions component three amount cannot be blank ", "alert");

                    } else if (numberOfDeductionsComponent > 3 && editTextTitleDeductionsFour.getText().length() > 150) {
                        setSnackbar("Deductions component four title has to be less than 150 characters", "alert");
                    } else if (numberOfDeductionsComponent > 3 && editTextTitleDeductionsFour.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Deductions component four title cannot be blank ", "alert");
                    } else if (numberOfDeductionsComponent > 3 && editTextAmountDeductionsFour.getText().length() > 10) {
                        setSnackbar("Deductions component four amount has to be less than 10 digits", "alert");
                    } else if (numberOfDeductionsComponent > 3 && editTextAmountDeductionsFour.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Deductions component four amount cannot be blank ", "alert");

                    } else if (numberOfDeductionsComponent > 4 && editTextTitleDeductionsFive.getText().length() > 150) {
                        setSnackbar("Deductions component five title has to be less than 150 characters", "alert");
                    } else if (numberOfDeductionsComponent > 4 && editTextTitleDeductionsFive.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Deductions component five title cannot be blank ", "alert");
                    } else if (numberOfDeductionsComponent > 4 && editTextAmountDeductionsFive.getText().length() > 10) {
                        setSnackbar("Deductions component five amount has to be less than 10 digits", "alert");
                    } else if (numberOfDeductionsComponent > 4 && editTextAmountDeductionsFive.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Deductions component five amount cannot be blank ", "alert");

                    } else if (numberOfDeductionsComponent > 5 && editTextTitleDeductionsSix.getText().length() > 150) {
                        setSnackbar("Deductions component six title has to be less than 150 characters", "alert");
                    } else if (numberOfDeductionsComponent > 5 && editTextTitleDeductionsSix.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Deductions component six title cannot be blank ", "alert");
                    } else if (numberOfDeductionsComponent > 5 && editTextAmountDeductionsSix.getText().length() > 10) {
                        setSnackbar("Deductions component six amount has to be less than 10 digits", "alert");
                    } else if (numberOfDeductionsComponent > 5 && editTextAmountDeductionsSix.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Deductions component six amount cannot be blank ", "alert");

                    } else if (numberOfDeductionsComponent > 6 && editTextTitleDeductionsSeven.getText().length() > 150) {
                        setSnackbar("Deductions component seven title has to be less than 150 characters", "alert");
                    } else if (numberOfDeductionsComponent > 6 && editTextTitleDeductionsSeven.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Deductions component seven title cannot be blank ", "alert");
                    } else if (numberOfDeductionsComponent > 6 && editTextAmountDeductionsSeven.getText().length() > 10) {
                        setSnackbar("Deductions component seven amount has to be less than 10 digits", "alert");
                    } else if (numberOfDeductionsComponent > 6 && editTextAmountDeductionsSeven.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Deductions component seven amount cannot be blank ", "alert");

                    } else if (numberOfDeductionsComponent > 7 && editTextTitleDeductionsEight.getText().length() > 150) {
                        setSnackbar("Deductions component eight title has to be less than 150 characters", "alert");
                    } else if (numberOfDeductionsComponent > 7 && editTextTitleDeductionsEight.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Deductions component eight title cannot be blank ", "alert");
                    } else if (numberOfDeductionsComponent > 7 && editTextAmountDeductionsEight.getText().length() > 10) {
                        setSnackbar("Deductions component eight amount has to be less than 10 digits", "alert");
                    } else if (numberOfDeductionsComponent > 7 && editTextAmountDeductionsEight.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Deductions component eight amount cannot be blank ", "alert");

                    } else if (numberOfDeductionsComponent > 8 && editTextTitleDeductionsNine.getText().length() > 150) {
                        setSnackbar("Deductions component nine title has to be less than 150 characters", "alert");
                    } else if (numberOfDeductionsComponent > 8 && editTextTitleDeductionsNine.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Deductions component nine title cannot be blank ", "alert");
                    } else if (numberOfDeductionsComponent > 8 && editTextAmountDeductionsNine.getText().length() > 10) {
                        setSnackbar("Deductions component nine amount has to be less than 10 digits", "alert");
                    } else if (numberOfDeductionsComponent > 8 && editTextAmountDeductionsNine.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Deductions component nine amount cannot be blank ", "alert");

                    } else if (numberOfDeductionsComponent > 9 && editTextTitleDeductionsTen.getText().length() > 150) {
                        setSnackbar("Deductions component ten title has to be less than 150 characters", "alert");
                    } else if (numberOfDeductionsComponent > 9 && editTextTitleDeductionsTen.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Deductions component ten title cannot be blank ", "alert");
                    } else if (numberOfDeductionsComponent > 9 && editTextAmountDeductionsTen.getText().length() > 10) {
                        setSnackbar("Deductions component ten amount has to be less than 10 digits", "alert");
                    } else if (numberOfDeductionsComponent > 9 && editTextAmountDeductionsTen.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Deductions component ten amount cannot be blank ", "alert");
                    }

                    else {
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewSalaryActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            progressDialog.setTitle("Updating salary");
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            titleEarningsComponentOne = editTextTitleEarningsOne.getText().toString();
                            titleEarningsComponentTwo = editTextTitleEarningsTwo.getText().toString();
                            titleEarningsComponentThree = editTextTitleEarningsThree.getText().toString();
                            titleEarningsComponentFour = editTextTitleEarningsFour.getText().toString();
                            titleEarningsComponentFive = editTextTitleEarningsFive.getText().toString();
                            titleEarningsComponentSix = editTextTitleEarningsSix.getText().toString();
                            titleEarningsComponentSeven = editTextTitleEarningsSeven.getText().toString();
                            titleEarningsComponentEight = editTextTitleEarningsEight.getText().toString();
                            titleEarningsComponentNine = editTextTitleEarningsNine.getText().toString();
                            titleEarningsComponentTen = editTextTitleEarningsTen.getText().toString();

                            titleDeductionsComponentOne = editTextTitleDeductionsOne.getText().toString();
                            titleDeductionsComponentTwo = editTextTitleDeductionsTwo.getText().toString();
                            titleDeductionsComponentThree = editTextTitleDeductionsThree.getText().toString();
                            titleDeductionsComponentFour = editTextTitleDeductionsFour.getText().toString();
                            titleDeductionsComponentFive = editTextTitleDeductionsFive.getText().toString();
                            titleDeductionsComponentSix = editTextTitleDeductionsSix.getText().toString();
                            titleDeductionsComponentSeven = editTextTitleDeductionsSeven.getText().toString();
                            titleDeductionsComponentEight = editTextTitleDeductionsEight.getText().toString();
                            titleDeductionsComponentNine = editTextTitleDeductionsNine.getText().toString();
                            titleDeductionsComponentTen = editTextTitleDeductionsTen.getText().toString();

                            amountEarningsComponentOne = Double.parseDouble(editTextAmountEarningsOne.getText().toString());
                            amountEarningsComponentTwo = Double.parseDouble(editTextAmountEarningsTwo.getText().toString());
                            amountEarningsComponentThree = Double.parseDouble(editTextAmountEarningsThree.getText().toString());
                            amountEarningsComponentFour = Double.parseDouble(editTextAmountEarningsFour.getText().toString());
                            amountEarningsComponentFive = Double.parseDouble(editTextAmountEarningsFive.getText().toString());
                            amountEarningsComponentSix = Double.parseDouble(editTextAmountEarningsSix.getText().toString());
                            amountEarningsComponentSeven = Double.parseDouble(editTextAmountEarningsSeven.getText().toString());
                            amountEarningsComponentEight = Double.parseDouble(editTextAmountEarningsEight.getText().toString());
                            amountEarningsComponentNine = Double.parseDouble(editTextAmountEarningsNine.getText().toString());
                            amountEarningsComponentTen = Double.parseDouble(editTextAmountEarningsTen.getText().toString());

                            amountDeductionsComponentOne = Double.parseDouble(editTextAmountDeductionsOne.getText().toString());
                            amountDeductionsComponentTwo = Double.parseDouble(editTextAmountDeductionsTwo.getText().toString());
                            amountDeductionsComponentThree = Double.parseDouble(editTextAmountDeductionsThree.getText().toString());
                            amountDeductionsComponentFour = Double.parseDouble(editTextAmountDeductionsFour.getText().toString());
                            amountDeductionsComponentFive = Double.parseDouble(editTextAmountDeductionsFive.getText().toString());
                            amountDeductionsComponentSix = Double.parseDouble(editTextAmountDeductionsSix.getText().toString());
                            amountDeductionsComponentSeven = Double.parseDouble(editTextAmountDeductionsSeven.getText().toString());
                            amountDeductionsComponentEight = Double.parseDouble(editTextAmountDeductionsEight.getText().toString());
                            amountDeductionsComponentNine = Double.parseDouble(editTextAmountDeductionsNine.getText().toString());
                            amountDeductionsComponentTen = Double.parseDouble(editTextAmountDeductionsTen.getText().toString());

                            checkEarningsAndDeductionsComponentNumber();

                            fabSend.setEnabled(false);
                            final Context context = view.getContext();
                            String url = URL_API + SALARY_CREATE_UPDATE_SALARY;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if (IS_COMPRESSED > 0) {
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response SALARY_CREATE_UPDATE_SALARY " + response);
                                        fabSend.setEnabled(true);
                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result;
                                        String errorMessage;

                                        if (!response.isEmpty()) {
                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                            error = responseObjectModel.isError();
                                            errorMessage = responseObjectModel.getErrorMessage();
                                            result = responseObjectModel.getResponse();
                                            if (error) {
                                                setSnackbar(errorMessage, "alert");
                                                progressDialog.dismiss();
                                            } else {
                                                if (result) {
                                                    setSnackbar("Salary has been update", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                } else {
                                                    setSnackbar("Unable to update salary. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to update salary. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to create salary. Please try again", "alert");
                                        progressDialog.dismiss();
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

                                        params.put("number_of_earnings_components", String.valueOf(numberOfEarningsComponent));
                                        params.put("number_of_deductions_components", String.valueOf(numberOfDeductionsComponent));

                                        params.put("earnings_amount_one", String.valueOf(amountEarningsComponentOne));
                                        params.put("earnings_amount_two", String.valueOf(amountEarningsComponentTwo));
                                        params.put("earnings_amount_three", String.valueOf(amountEarningsComponentThree));
                                        params.put("earnings_amount_four", String.valueOf(amountEarningsComponentFour));
                                        params.put("earnings_amount_five", String.valueOf(amountEarningsComponentFive));
                                        params.put("earnings_amount_six", String.valueOf(amountEarningsComponentSix));
                                        params.put("earnings_amount_seven", String.valueOf(amountEarningsComponentSeven));
                                        params.put("earnings_amount_eight", String.valueOf(amountEarningsComponentEight));
                                        params.put("earnings_amount_nine", String.valueOf(amountEarningsComponentNine));
                                        params.put("earnings_amount_ten", String.valueOf(amountEarningsComponentTen));

                                        params.put("earnings_title_one", titleEarningsComponentOne);
                                        params.put("earnings_title_two", titleEarningsComponentTwo);
                                        params.put("earnings_title_three", titleEarningsComponentThree);
                                        params.put("earnings_title_four", titleEarningsComponentFour);
                                        params.put("earnings_title_five", titleEarningsComponentFive);
                                        params.put("earnings_title_six", titleEarningsComponentSix);
                                        params.put("earnings_title_seven", titleEarningsComponentSeven);
                                        params.put("earnings_title_eight", titleEarningsComponentEight);
                                        params.put("earnings_title_nine", titleEarningsComponentNine);
                                        params.put("earnings_title_ten", titleEarningsComponentTen);

                                        params.put("deductions_amount_one", String.valueOf(amountDeductionsComponentOne));
                                        params.put("deductions_amount_two", String.valueOf(amountDeductionsComponentTwo));
                                        params.put("deductions_amount_three", String.valueOf(amountDeductionsComponentThree));
                                        params.put("deductions_amount_four", String.valueOf(amountDeductionsComponentFour));
                                        params.put("deductions_amount_five", String.valueOf(amountDeductionsComponentFive));
                                        params.put("deductions_amount_six", String.valueOf(amountDeductionsComponentSix));
                                        params.put("deductions_amount_seven", String.valueOf(amountDeductionsComponentSeven));
                                        params.put("deductions_amount_eight", String.valueOf(amountDeductionsComponentEight));
                                        params.put("deductions_amount_nine", String.valueOf(amountDeductionsComponentNine));
                                        params.put("deductions_amount_ten", String.valueOf(amountDeductionsComponentTen));

                                        params.put("deductions_title_one", titleDeductionsComponentOne);
                                        params.put("deductions_title_two", titleDeductionsComponentTwo);
                                        params.put("deductions_title_three", titleDeductionsComponentThree);
                                        params.put("deductions_title_four", titleDeductionsComponentFour);
                                        params.put("deductions_title_five", titleDeductionsComponentFive);
                                        params.put("deductions_title_six", titleDeductionsComponentSix);
                                        params.put("deductions_title_seven", titleDeductionsComponentSeven);
                                        params.put("deductions_title_eight", titleDeductionsComponentEight);
                                        params.put("deductions_title_nine", titleDeductionsComponentNine);
                                        params.put("deductions_title_ten", titleDeductionsComponentTen);

                                        params.put("salary_id", String.valueOf(salaryId));

                                        Log.d(TAG, "number_of_earnings_components " + String.valueOf(numberOfEarningsComponent));
                                        Log.d(TAG, "number_of_deductions_components " + String.valueOf(numberOfDeductionsComponent));

                                        Log.d(TAG, "earnings_amount_one " + String.valueOf(amountEarningsComponentOne));
                                        Log.d(TAG, "earnings_amount_two " + String.valueOf(amountEarningsComponentTwo));
                                        Log.d(TAG, "earnings_amount_three " + String.valueOf(amountEarningsComponentThree));
                                        Log.d(TAG, "earnings_amount_four " + String.valueOf(amountEarningsComponentFour));
                                        Log.d(TAG, "earnings_amount_five " + String.valueOf(amountEarningsComponentFive));
                                        Log.d(TAG, "earnings_amount_six " + String.valueOf(amountEarningsComponentSix));
                                        Log.d(TAG, "earnings_amount_seven " + String.valueOf(amountEarningsComponentSeven));
                                        Log.d(TAG, "earnings_amount_eight " + String.valueOf(amountEarningsComponentEight));
                                        Log.d(TAG, "earnings_amount_nine " + String.valueOf(amountEarningsComponentNine));
                                        Log.d(TAG, "earnings_amount_ten " + String.valueOf(amountEarningsComponentTen));

                                        Log.d(TAG, "earnings_title_one " + titleEarningsComponentOne);
                                        Log.d(TAG, "earnings_title_two " + titleEarningsComponentTwo);
                                        Log.d(TAG, "earnings_title_three " + titleEarningsComponentThree);
                                        Log.d(TAG, "earnings_title_four " + titleEarningsComponentFour);
                                        Log.d(TAG, "earnings_title_five " + titleEarningsComponentFive);
                                        Log.d(TAG, "earnings_title_six " + titleEarningsComponentSix);
                                        Log.d(TAG, "earnings_title_seven " + titleEarningsComponentSeven);
                                        Log.d(TAG, "earnings_title_eight " + titleEarningsComponentEight);
                                        Log.d(TAG, "earnings_title_nine " + titleEarningsComponentNine);
                                        Log.d(TAG, "earnings_title_ten " + titleEarningsComponentTen);

                                        Log.d(TAG, "deductions_amount_one " + String.valueOf(amountDeductionsComponentOne));
                                        Log.d(TAG, "deductions_amount_two " + String.valueOf(amountDeductionsComponentTwo));
                                        Log.d(TAG, "deductions_amount_three " + String.valueOf(amountDeductionsComponentThree));
                                        Log.d(TAG, "deductions_amount_four " + String.valueOf(amountDeductionsComponentFour));
                                        Log.d(TAG, "deductions_amount_five " + String.valueOf(amountDeductionsComponentFive));
                                        Log.d(TAG, "deductions_amount_six " + String.valueOf(amountDeductionsComponentSix));
                                        Log.d(TAG, "deductions_amount_seven " + String.valueOf(amountDeductionsComponentSeven));
                                        Log.d(TAG, "deductions_amount_eight " + String.valueOf(amountDeductionsComponentEight));
                                        Log.d(TAG, "deductions_amount_nine " + String.valueOf(amountDeductionsComponentNine));
                                        Log.d(TAG, "deductions_amount_ten " + String.valueOf(amountDeductionsComponentTen));

                                        Log.d(TAG, "deductions_title_one " + titleDeductionsComponentOne);
                                        Log.d(TAG, "deductions_title_two " + titleDeductionsComponentTwo);
                                        Log.d(TAG, "deductions_title_three " + titleDeductionsComponentThree);
                                        Log.d(TAG, "deductions_title_four " + titleDeductionsComponentFour);
                                        Log.d(TAG, "deductions_title_five " + titleDeductionsComponentFive);
                                        Log.d(TAG, "deductions_title_six " + titleDeductionsComponentSix);
                                        Log.d(TAG, "deductions_title_seven " + titleDeductionsComponentSeven);
                                        Log.d(TAG, "deductions_title_eight " + titleDeductionsComponentEight);
                                        Log.d(TAG, "deductions_title_nine " + titleDeductionsComponentNine);
                                        Log.d(TAG, "deductions_title_ten " + titleDeductionsComponentTen);

                                        Log.d(TAG, "salary_id " + String.valueOf(salaryId));
                                        return params;
                                    }
                                };

                                gZipRequest.setRetryPolicy(new RetryPolicy() {
                                    @Override
                                    public int getCurrentTimeout() {
                                        Log.d(TAG, "getCurrentTimeout called");
                                        return VOLLEY_TIME_OUT_25_SECONDS;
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
                                        if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0) {
                                            /* Restart app maybe */
                                            setSnackbar("Something went wrong here ", "info");
                                            throw error;
                                        }
                                    }
                                });
                                MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
                            } else {
                                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response SALARY_CREATE_UPDATE_SALARY " + response);
                                        fabSend.setEnabled(true);
                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result;
                                        String errorMessage;

                                        if (!response.isEmpty()) {
                                            ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                            error = responseObjectModel.isError();
                                            errorMessage = responseObjectModel.getErrorMessage();
                                            result = responseObjectModel.getResponse();
                                            if (error) {
                                                setSnackbar(errorMessage, "alert");
                                                progressDialog.dismiss();
                                            } else {
                                                if (result) {
                                                    setSnackbar("Salary has been update", "info");
                                                    progressDialog.dismiss();
                                                    finish();
                                                } else {
                                                    setSnackbar("Unable to update salary. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to update salary. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        setSnackbar("Unable to update salary. Please try again", "alert");
                                        progressDialog.dismiss();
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

                                        params.put("number_of_earnings_components", String.valueOf(numberOfEarningsComponent));
                                        params.put("number_of_deductions_components", String.valueOf(numberOfDeductionsComponent));

                                        params.put("earnings_amount_one", String.valueOf(amountEarningsComponentOne));
                                        params.put("earnings_amount_two", String.valueOf(amountEarningsComponentTwo));
                                        params.put("earnings_amount_three", String.valueOf(amountEarningsComponentThree));
                                        params.put("earnings_amount_four", String.valueOf(amountEarningsComponentFour));
                                        params.put("earnings_amount_five", String.valueOf(amountEarningsComponentFive));
                                        params.put("earnings_amount_six", String.valueOf(amountEarningsComponentSix));
                                        params.put("earnings_amount_seven", String.valueOf(amountEarningsComponentSeven));
                                        params.put("earnings_amount_eight", String.valueOf(amountEarningsComponentEight));
                                        params.put("earnings_amount_nine", String.valueOf(amountEarningsComponentNine));
                                        params.put("earnings_amount_ten", String.valueOf(amountEarningsComponentTen));

                                        params.put("earnings_title_one", titleEarningsComponentOne);
                                        params.put("earnings_title_two", titleEarningsComponentTwo);
                                        params.put("earnings_title_three", titleEarningsComponentThree);
                                        params.put("earnings_title_four", titleEarningsComponentFour);
                                        params.put("earnings_title_five", titleEarningsComponentFive);
                                        params.put("earnings_title_six", titleEarningsComponentSix);
                                        params.put("earnings_title_seven", titleEarningsComponentSeven);
                                        params.put("earnings_title_eight", titleEarningsComponentEight);
                                        params.put("earnings_title_nine", titleEarningsComponentNine);
                                        params.put("earnings_title_ten", titleEarningsComponentTen);

                                        params.put("deductions_amount_one", String.valueOf(amountDeductionsComponentOne));
                                        params.put("deductions_amount_two", String.valueOf(amountDeductionsComponentTwo));
                                        params.put("deductions_amount_three", String.valueOf(amountDeductionsComponentThree));
                                        params.put("deductions_amount_four", String.valueOf(amountDeductionsComponentFour));
                                        params.put("deductions_amount_five", String.valueOf(amountDeductionsComponentFive));
                                        params.put("deductions_amount_six", String.valueOf(amountDeductionsComponentSix));
                                        params.put("deductions_amount_seven", String.valueOf(amountDeductionsComponentSeven));
                                        params.put("deductions_amount_eight", String.valueOf(amountDeductionsComponentEight));
                                        params.put("deductions_amount_nine", String.valueOf(amountDeductionsComponentNine));
                                        params.put("deductions_amount_ten", String.valueOf(amountDeductionsComponentTen));

                                        params.put("deductions_title_one", titleDeductionsComponentOne);
                                        params.put("deductions_title_two", titleDeductionsComponentTwo);
                                        params.put("deductions_title_three", titleDeductionsComponentThree);
                                        params.put("deductions_title_four", titleDeductionsComponentFour);
                                        params.put("deductions_title_five", titleDeductionsComponentFive);
                                        params.put("deductions_title_six", titleDeductionsComponentSix);
                                        params.put("deductions_title_seven", titleDeductionsComponentSeven);
                                        params.put("deductions_title_eight", titleDeductionsComponentEight);
                                        params.put("deductions_title_nine", titleDeductionsComponentNine);
                                        params.put("deductions_title_ten", titleDeductionsComponentTen);

                                        params.put("salary_id", String.valueOf(salaryId));

                                        Log.d(TAG, "number_of_earnings_components " + String.valueOf(numberOfEarningsComponent));
                                        Log.d(TAG, "number_of_deductions_components " + String.valueOf(numberOfDeductionsComponent));

                                        Log.d(TAG, "earnings_amount_one " + String.valueOf(amountEarningsComponentOne));
                                        Log.d(TAG, "earnings_amount_two " + String.valueOf(amountEarningsComponentTwo));
                                        Log.d(TAG, "earnings_amount_three " + String.valueOf(amountEarningsComponentThree));
                                        Log.d(TAG, "earnings_amount_four " + String.valueOf(amountEarningsComponentFour));
                                        Log.d(TAG, "earnings_amount_five " + String.valueOf(amountEarningsComponentFive));
                                        Log.d(TAG, "earnings_amount_six " + String.valueOf(amountEarningsComponentSix));
                                        Log.d(TAG, "earnings_amount_seven " + String.valueOf(amountEarningsComponentSeven));
                                        Log.d(TAG, "earnings_amount_eight " + String.valueOf(amountEarningsComponentEight));
                                        Log.d(TAG, "earnings_amount_nine " + String.valueOf(amountEarningsComponentNine));
                                        Log.d(TAG, "earnings_amount_ten " + String.valueOf(amountEarningsComponentTen));

                                        Log.d(TAG, "earnings_title_one " + titleEarningsComponentOne);
                                        Log.d(TAG, "earnings_title_two " + titleEarningsComponentTwo);
                                        Log.d(TAG, "earnings_title_three " + titleEarningsComponentThree);
                                        Log.d(TAG, "earnings_title_four " + titleEarningsComponentFour);
                                        Log.d(TAG, "earnings_title_five " + titleEarningsComponentFive);
                                        Log.d(TAG, "earnings_title_six " + titleEarningsComponentSix);
                                        Log.d(TAG, "earnings_title_seven " + titleEarningsComponentSeven);
                                        Log.d(TAG, "earnings_title_eight " + titleEarningsComponentEight);
                                        Log.d(TAG, "earnings_title_nine " + titleEarningsComponentNine);
                                        Log.d(TAG, "earnings_title_ten " + titleEarningsComponentTen);

                                        Log.d(TAG, "deductions_amount_one " + String.valueOf(amountDeductionsComponentOne));
                                        Log.d(TAG, "deductions_amount_two " + String.valueOf(amountDeductionsComponentTwo));
                                        Log.d(TAG, "deductions_amount_three " + String.valueOf(amountDeductionsComponentThree));
                                        Log.d(TAG, "deductions_amount_four " + String.valueOf(amountDeductionsComponentFour));
                                        Log.d(TAG, "deductions_amount_five " + String.valueOf(amountDeductionsComponentFive));
                                        Log.d(TAG, "deductions_amount_six " + String.valueOf(amountDeductionsComponentSix));
                                        Log.d(TAG, "deductions_amount_seven " + String.valueOf(amountDeductionsComponentSeven));
                                        Log.d(TAG, "deductions_amount_eight " + String.valueOf(amountDeductionsComponentEight));
                                        Log.d(TAG, "deductions_amount_nine " + String.valueOf(amountDeductionsComponentNine));
                                        Log.d(TAG, "deductions_amount_ten " + String.valueOf(amountDeductionsComponentTen));

                                        Log.d(TAG, "deductions_title_one " + titleDeductionsComponentOne);
                                        Log.d(TAG, "deductions_title_two " + titleDeductionsComponentTwo);
                                        Log.d(TAG, "deductions_title_three " + titleDeductionsComponentThree);
                                        Log.d(TAG, "deductions_title_four " + titleDeductionsComponentFour);
                                        Log.d(TAG, "deductions_title_five " + titleDeductionsComponentFive);
                                        Log.d(TAG, "deductions_title_six " + titleDeductionsComponentSix);
                                        Log.d(TAG, "deductions_title_seven " + titleDeductionsComponentSeven);
                                        Log.d(TAG, "deductions_title_eight " + titleDeductionsComponentEight);
                                        Log.d(TAG, "deductions_title_nine " + titleDeductionsComponentNine);
                                        Log.d(TAG, "deductions_title_ten " + titleDeductionsComponentTen);

                                        Log.d(TAG, "salary_id " + String.valueOf(salaryId));
                                        return params;
                                    }
                                };

                                stringRequest.setRetryPolicy(new RetryPolicy() {
                                    @Override
                                    public int getCurrentTimeout() {
                                        Log.d(TAG, "getCurrentTimeout called");
                                        return VOLLEY_TIME_OUT_25_SECONDS;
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
                                        if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0) {
                                            /* Restart app maybe */
                                            setSnackbar("Something went wrong here ", "info");
                                            throw error;
                                        }
                                    }
                                });
                                MySingleton.getInstance(context).addToRequestQueue(stringRequest);
                            }
                        } else {
                            noInternetError();
                        }
                    }
                }
            }
        });

        fabEdit.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (canEdit) {
                    canEdit = false;
                    setSnackbar("Editing disabled", "info");
                } else {
                    canEdit = true;
                    setSnackbar("Editing enabled", "warning");
                }
                changesMade = true;
                setViews(view.getContext());
            }
        });

        cardViewEmployee.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));

        if (isCreator > 0) {
            if(showEmployee > 0){
                cardViewEmployee.setVisibility(View.VISIBLE);
            }else{
                cardViewEmployee.setVisibility(View.GONE);
            }
        } else {
            cardViewEmployee.setVisibility(View.GONE);
        }

        /*Get Salary*/
        salaryId = getIntent().getIntExtra("salary_id", 0);
        activityTitle = getIntent().getStringExtra("activity_title");
        responseSalaryModel = getIntent().getStringExtra("salary_model");
        showEmployee = getIntent().getIntExtra("show_employee", 1);

        Log.d(TAG, "showEmployee = " + String.valueOf(showEmployee));
        Log.d(TAG, "salaryId = " + String.valueOf(salaryId));

        if (isCreator > 0) {
            activityTitle = "Edit - " + activityTitle;
        }

        performOnResponseMethod(responseSalaryModel, this);

        coordinatorLayout.getViewTreeObserver().addOnGlobalLayoutListener(new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                Rect r = new Rect();
                CoordinatorLayout contentView = findViewById(R.id.root_layout);
                contentView.getWindowVisibleDisplayFrame(r);
                int screenHeight = contentView.getRootView().getHeight();

                // r.bottom is the position above soft keypad or device button.
                // if keypad is shown, the r.bottom is smaller than that before.
                int keypadHeight = screenHeight - r.bottom;

                Log.d(TAG, "keypadHeight = " + keypadHeight);

                if (keypadHeight > screenHeight * 0.15) { // 0.15 ratio is perhaps enough to determine keypad height.
                    // keyboard is open
                    fabSend.hide();
                    fabEdit.setVisibility(GONE);
                } else {
                    // keyboard is closed
                    fabSend.show();
                    if (isCreator == 0) {
                        fabEdit.setVisibility(GONE);
                    } else {
                        Log.d(TAG, "keyboard is closed");
                        if (isCreator > 0) {
                            fabEdit.setVisibility(VISIBLE);
                        } else {
                            fabEdit.setVisibility(GONE);
                        }
                    }
                }
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }

        setViews(this);
    }

    private void checkEarningsAndDeductionsComponentNumber() {
        numberOfEarningsComponent = 0;
        numberOfDeductionsComponent = 0;

        if(checkBoxHasEarningsOne.isChecked()){
            numberOfEarningsComponent++;
        }

        if(checkBoxHasEarningsTwo.isChecked()){
            numberOfEarningsComponent++;
        }

        if(checkBoxHasEarningsThree.isChecked()){
            numberOfEarningsComponent++;
        }

        if(checkBoxHasEarningsFour.isChecked()){
            numberOfEarningsComponent++;
        }

        if(checkBoxHasEarningsFive.isChecked()){
            numberOfEarningsComponent++;
        }

        if(checkBoxHasEarningsSix.isChecked()){
            numberOfEarningsComponent++;
        }

        if(checkBoxHasEarningsSeven.isChecked()){
            numberOfEarningsComponent++;
        }

        if(checkBoxHasEarningsEight.isChecked()){
            numberOfEarningsComponent++;
        }

        if(checkBoxHasEarningsNine.isChecked()){
            numberOfEarningsComponent++;
        }

        if(checkBoxHasEarningsTen.isChecked()){
            numberOfEarningsComponent++;
        }

        if(checkBoxHasDeductionsOne.isChecked()){
            numberOfDeductionsComponent++;
        }

        if(checkBoxHasDeductionsTwo.isChecked()){
            numberOfDeductionsComponent++;
        }

        if(checkBoxHasDeductionsThree.isChecked()){
            numberOfDeductionsComponent++;
        }

        if(checkBoxHasDeductionsFour.isChecked()){
            numberOfDeductionsComponent++;
        }

        if(checkBoxHasDeductionsFive.isChecked()){
            numberOfDeductionsComponent++;
        }

        if(checkBoxHasDeductionsSix.isChecked()){
            numberOfDeductionsComponent++;
        }

        if(checkBoxHasDeductionsSeven.isChecked()){
            numberOfDeductionsComponent++;
        }

        if(checkBoxHasDeductionsEight.isChecked()){
            numberOfDeductionsComponent++;
        }

        if(checkBoxHasDeductionsNine.isChecked()){
            numberOfDeductionsComponent++;
        }

        if(checkBoxHasDeductionsTen.isChecked()){
            numberOfDeductionsComponent++;
        }
    }

    private void performOnResponseMethod(String response, Context context) {
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        SalaryModel salaryModel;

        if (!response.isEmpty()) {
            salaryModel = mGson.fromJson(response, SalaryModel.class);
            Log.d(TAG, "performOnResponseMethod response - "+response);
            if (salaryModel != null) {
                /*Set model variables and call setView*/
                salaryId = salaryModel.getSalaryId();
                earnings = salaryModel.getEarnings();
                deductions = salaryModel.getDeductions();
                numberOfEarningsComponent = salaryModel.getNumberOfEarningsComponent();
                numberOfDeductionsComponent = salaryModel.getNumberOfDeductionsComponent();

                employeeUserSubAccountType = salaryModel.getUserSubAccountType();
                employeeUserName = salaryModel.getUserName();
                employeeUserHasImage = salaryModel.getUserHasImage();
                employeeUserAbb = salaryModel.getUserAbb();
                employeeUserImageLink = salaryModel.getUserImageLink();
                employeeJobTitle = salaryModel.getJobTitle();

                titleEarningsComponentOne = salaryModel.getEarningsTitleOne();
                amountEarningsComponentOne = salaryModel.getEarningsAmountOne();
                titleEarningsComponentTwo = salaryModel.getEarningsTitleTwo();
                amountEarningsComponentTwo = salaryModel.getEarningsAmountTwo();
                titleEarningsComponentThree = salaryModel.getEarningsTitleThree();
                amountEarningsComponentThree = salaryModel.getEarningsAmountThree();
                titleEarningsComponentFour = salaryModel.getEarningsTitleFour();
                amountEarningsComponentFour = salaryModel.getEarningsAmountFour();
                titleEarningsComponentFive = salaryModel.getEarningsTitleFive();
                amountEarningsComponentFive = salaryModel.getEarningsAmountFive();
                titleEarningsComponentSix = salaryModel.getEarningsTitleSix();
                amountEarningsComponentSix = salaryModel.getEarningsAmountSix();
                titleEarningsComponentSeven = salaryModel.getEarningsTitleSeven();
                amountEarningsComponentSeven = salaryModel.getEarningsAmountSeven();
                titleEarningsComponentEight = salaryModel.getEarningsTitleEight();
                amountEarningsComponentEight = salaryModel.getEarningsAmountEight();
                titleEarningsComponentNine = salaryModel.getEarningsTitleNine();
                amountEarningsComponentNine = salaryModel.getEarningsAmountNine();
                titleEarningsComponentTen = salaryModel.getEarningsTitleTen();
                amountEarningsComponentTen = salaryModel.getEarningsAmountTen();

                titleDeductionsComponentOne = salaryModel.getDeductionsTitleOne();
                amountDeductionsComponentOne = salaryModel.getDeductionsAmountOne();
                titleDeductionsComponentTwo = salaryModel.getDeductionsTitleTwo();
                amountDeductionsComponentTwo = salaryModel.getDeductionsAmountTwo();
                titleDeductionsComponentThree = salaryModel.getDeductionsTitleThree();
                amountDeductionsComponentThree = salaryModel.getDeductionsAmountThree();
                titleDeductionsComponentFour = salaryModel.getDeductionsTitleFour();
                amountDeductionsComponentFour = salaryModel.getDeductionsAmountFour();
                titleDeductionsComponentFive = salaryModel.getDeductionsTitleFive();
                amountDeductionsComponentFive = salaryModel.getDeductionsAmountFive();
                titleDeductionsComponentSix = salaryModel.getDeductionsTitleSix();
                amountDeductionsComponentSix = salaryModel.getDeductionsAmountSix();
                titleDeductionsComponentSeven = salaryModel.getDeductionsTitleSeven();
                amountDeductionsComponentSeven = salaryModel.getDeductionsAmountSeven();
                titleDeductionsComponentEight = salaryModel.getDeductionsTitleEight();
                amountDeductionsComponentEight = salaryModel.getDeductionsAmountEight();
                titleDeductionsComponentNine = salaryModel.getDeductionsTitleNine();
                amountDeductionsComponentNine = salaryModel.getDeductionsAmountNine();
                titleDeductionsComponentTen = salaryModel.getDeductionsTitleTen();
                amountDeductionsComponentTen = salaryModel.getDeductionsAmountTen();

                setViews(context);
            } else {
                setSnackbar("Unable to get salary details. Please try again", "info");
                finish();
            }
        } else {
            setSnackbar("Unable to get salary details. Please try again", "info");
            finish();
        }
    }

    public void noInternetError() {
        setSnackbar("Please check your internet connection", "alert");
    }
	
public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            Utils utils = new Utils();
            utils.hideSystemUI(getWindow(),this);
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
        textViewActivityTitle.setTranslationY(-actionbarSize);

        toolbar.animate()
                .translationY(0)
                .setDuration(AppConstants.ANIM_DURATION_TOOLBAR)
                .setStartDelay(300);
        textViewActivityTitle.animate()
                .translationY(0)
                .setDuration(AppConstants.ANIM_DURATION_TOOLBAR)
                .setStartDelay(400);
    }

    // Initiating Menu XML file (menu.xml)
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (pendingIntroAnimation) {
            pendingIntroAnimation = false;
            startIntroAnimation();
        }

        /*MenuInflater menuInflater = getMenuInflater();
        menuInflater.inflate(R.menu.menu_template, menu);*/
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

    public void setViews(Context context) {
        if (isCreator > 0) {
            fabEdit.setVisibility(VISIBLE);
        } else {
            fabEdit.setVisibility(GONE);
        }

        if (canEdit) {
            checkBoxHasEarningsOne.setEnabled(true);

            if(checkBoxHasEarningsOne.isChecked()){
                checkBoxHasEarningsTwo.setEnabled(true);
            }

            if(checkBoxHasEarningsTwo.isChecked()){
                checkBoxHasEarningsThree.setEnabled(true);
            }

            if(checkBoxHasEarningsThree.isChecked()){
                checkBoxHasEarningsFour.setEnabled(true);
            }

            if(checkBoxHasEarningsFour.isChecked()){
                checkBoxHasEarningsFive.setEnabled(true);
            }

            if(checkBoxHasEarningsFive.isChecked()){
                checkBoxHasEarningsSix.setEnabled(true);
            }

            if(checkBoxHasEarningsSix.isChecked()){
                checkBoxHasEarningsSeven.setEnabled(true);
            }

            if(checkBoxHasEarningsSeven.isChecked()){
                checkBoxHasEarningsEight.setEnabled(true);
            }

            if(checkBoxHasEarningsEight.isChecked()){
                checkBoxHasEarningsNine.setEnabled(true);
            }

            if(checkBoxHasEarningsNine.isChecked()){
                checkBoxHasEarningsTen.setEnabled(true);
            }

            textInputLayoutAmountEarningsOne.setEnabled(true);
            textInputLayoutAmountEarningsTwo.setEnabled(true);
            textInputLayoutAmountEarningsThree.setEnabled(true);
            textInputLayoutAmountEarningsFour.setEnabled(true);
            textInputLayoutAmountEarningsFive.setEnabled(true);
            textInputLayoutAmountEarningsSix.setEnabled(true);
            textInputLayoutAmountEarningsSeven.setEnabled(true);
            textInputLayoutAmountEarningsEight.setEnabled(true);
            textInputLayoutAmountEarningsNine.setEnabled(true);
            textInputLayoutAmountEarningsTen.setEnabled(true);

            editTextAmountEarningsOne.setEnabled(true);
            editTextAmountEarningsTwo.setEnabled(true);
            editTextAmountEarningsThree.setEnabled(true);
            editTextAmountEarningsFour.setEnabled(true);
            editTextAmountEarningsFive.setEnabled(true);
            editTextAmountEarningsSix.setEnabled(true);
            editTextAmountEarningsSeven.setEnabled(true);
            editTextAmountEarningsEight.setEnabled(true);
            editTextAmountEarningsNine.setEnabled(true);
            editTextAmountEarningsTen.setEnabled(true);

            textInputLayoutTitleEarningsOne.setEnabled(true);
            textInputLayoutTitleEarningsTwo.setEnabled(true);
            textInputLayoutTitleEarningsThree.setEnabled(true);
            textInputLayoutTitleEarningsFour.setEnabled(true);
            textInputLayoutTitleEarningsFive.setEnabled(true);
            textInputLayoutTitleEarningsSix.setEnabled(true);
            textInputLayoutTitleEarningsSeven.setEnabled(true);
            textInputLayoutTitleEarningsEight.setEnabled(true);
            textInputLayoutTitleEarningsNine.setEnabled(true);
            textInputLayoutTitleEarningsTen.setEnabled(true);

            editTextTitleEarningsOne.setEnabled(true);
            editTextTitleEarningsTwo.setEnabled(true);
            editTextTitleEarningsThree.setEnabled(true);
            editTextTitleEarningsFour.setEnabled(true);
            editTextTitleEarningsFive.setEnabled(true);
            editTextTitleEarningsSix.setEnabled(true);
            editTextTitleEarningsSeven.setEnabled(true);
            editTextTitleEarningsEight.setEnabled(true);
            editTextTitleEarningsNine.setEnabled(true);
            editTextTitleEarningsTen.setEnabled(true);

            checkBoxHasDeductionsOne.setEnabled(true);

            if(checkBoxHasDeductionsOne.isChecked()){
                checkBoxHasDeductionsTwo.setEnabled(true);
            }

            if(checkBoxHasDeductionsTwo.isChecked()){
                checkBoxHasDeductionsThree.setEnabled(true);
            }

            if(checkBoxHasDeductionsThree.isChecked()){
                checkBoxHasDeductionsFour.setEnabled(true);
            }

            if(checkBoxHasDeductionsFour.isChecked()){
                checkBoxHasDeductionsFive.setEnabled(true);
            }

            if(checkBoxHasDeductionsFive.isChecked()){
                checkBoxHasDeductionsSix.setEnabled(true);
            }

            if(checkBoxHasDeductionsSix.isChecked()){
                checkBoxHasDeductionsSeven.setEnabled(true);
            }

            if(checkBoxHasDeductionsSeven.isChecked()){
                checkBoxHasDeductionsEight.setEnabled(true);
            }

            if(checkBoxHasDeductionsEight.isChecked()){
                checkBoxHasDeductionsNine.setEnabled(true);
            }

            if(checkBoxHasDeductionsNine.isChecked()){
                checkBoxHasDeductionsTen.setEnabled(true);
            }

            textInputLayoutAmountDeductionsOne.setEnabled(true);
            textInputLayoutAmountDeductionsTwo.setEnabled(true);
            textInputLayoutAmountDeductionsThree.setEnabled(true);
            textInputLayoutAmountDeductionsFour.setEnabled(true);
            textInputLayoutAmountDeductionsFive.setEnabled(true);
            textInputLayoutAmountDeductionsSix.setEnabled(true);
            textInputLayoutAmountDeductionsSeven.setEnabled(true);
            textInputLayoutAmountDeductionsEight.setEnabled(true);
            textInputLayoutAmountDeductionsNine.setEnabled(true);
            textInputLayoutAmountDeductionsTen.setEnabled(true);

            editTextAmountDeductionsOne.setEnabled(true);
            editTextAmountDeductionsTwo.setEnabled(true);
            editTextAmountDeductionsThree.setEnabled(true);
            editTextAmountDeductionsFour.setEnabled(true);
            editTextAmountDeductionsFive.setEnabled(true);
            editTextAmountDeductionsSix.setEnabled(true);
            editTextAmountDeductionsSeven.setEnabled(true);
            editTextAmountDeductionsEight.setEnabled(true);
            editTextAmountDeductionsNine.setEnabled(true);
            editTextAmountDeductionsTen.setEnabled(true);

            textInputLayoutTitleDeductionsOne.setEnabled(true);
            textInputLayoutTitleDeductionsTwo.setEnabled(true);
            textInputLayoutTitleDeductionsThree.setEnabled(true);
            textInputLayoutTitleDeductionsFour.setEnabled(true);
            textInputLayoutTitleDeductionsFive.setEnabled(true);
            textInputLayoutTitleDeductionsSix.setEnabled(true);
            textInputLayoutTitleDeductionsSeven.setEnabled(true);
            textInputLayoutTitleDeductionsEight.setEnabled(true);
            textInputLayoutTitleDeductionsNine.setEnabled(true);
            textInputLayoutTitleDeductionsTen.setEnabled(true);

            editTextTitleDeductionsOne.setEnabled(true);
            editTextTitleDeductionsTwo.setEnabled(true);
            editTextTitleDeductionsThree.setEnabled(true);
            editTextTitleDeductionsFour.setEnabled(true);
            editTextTitleDeductionsFive.setEnabled(true);
            editTextTitleDeductionsSix.setEnabled(true);
            editTextTitleDeductionsSeven.setEnabled(true);
            editTextTitleDeductionsEight.setEnabled(true);
            editTextTitleDeductionsNine.setEnabled(true);
            editTextTitleDeductionsTen.setEnabled(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxHasEarningsOne.setEnabled(false);
            checkBoxHasEarningsTwo.setEnabled(false);
            checkBoxHasEarningsThree.setEnabled(false);
            checkBoxHasEarningsFour.setEnabled(false);
            checkBoxHasEarningsFive.setEnabled(false);
            checkBoxHasEarningsSix.setEnabled(false);
            checkBoxHasEarningsSeven.setEnabled(false);
            checkBoxHasEarningsEight.setEnabled(false);
            checkBoxHasEarningsNine.setEnabled(false);
            checkBoxHasEarningsTen.setEnabled(false);

            textInputLayoutAmountEarningsOne.setEnabled(false);
            textInputLayoutAmountEarningsTwo.setEnabled(false);
            textInputLayoutAmountEarningsThree.setEnabled(false);
            textInputLayoutAmountEarningsFour.setEnabled(false);
            textInputLayoutAmountEarningsFive.setEnabled(false);
            textInputLayoutAmountEarningsSix.setEnabled(false);
            textInputLayoutAmountEarningsSeven.setEnabled(false);
            textInputLayoutAmountEarningsEight.setEnabled(false);
            textInputLayoutAmountEarningsNine.setEnabled(false);
            textInputLayoutAmountEarningsTen.setEnabled(false);

            editTextAmountEarningsOne.setEnabled(false);
            editTextAmountEarningsTwo.setEnabled(false);
            editTextAmountEarningsThree.setEnabled(false);
            editTextAmountEarningsFour.setEnabled(false);
            editTextAmountEarningsFive.setEnabled(false);
            editTextAmountEarningsSix.setEnabled(false);
            editTextAmountEarningsSeven.setEnabled(false);
            editTextAmountEarningsEight.setEnabled(false);
            editTextAmountEarningsNine.setEnabled(false);
            editTextAmountEarningsTen.setEnabled(false);

            textInputLayoutTitleEarningsOne.setEnabled(false);
            textInputLayoutTitleEarningsTwo.setEnabled(false);
            textInputLayoutTitleEarningsThree.setEnabled(false);
            textInputLayoutTitleEarningsFour.setEnabled(false);
            textInputLayoutTitleEarningsFive.setEnabled(false);
            textInputLayoutTitleEarningsSix.setEnabled(false);
            textInputLayoutTitleEarningsSeven.setEnabled(false);
            textInputLayoutTitleEarningsEight.setEnabled(false);
            textInputLayoutTitleEarningsNine.setEnabled(false);
            textInputLayoutTitleEarningsTen.setEnabled(false);

            editTextTitleEarningsOne.setEnabled(false);
            editTextTitleEarningsTwo.setEnabled(false);
            editTextTitleEarningsThree.setEnabled(false);
            editTextTitleEarningsFour.setEnabled(false);
            editTextTitleEarningsFive.setEnabled(false);
            editTextTitleEarningsSix.setEnabled(false);
            editTextTitleEarningsSeven.setEnabled(false);
            editTextTitleEarningsEight.setEnabled(false);
            editTextTitleEarningsNine.setEnabled(false);
            editTextTitleEarningsTen.setEnabled(false);

            checkBoxHasDeductionsOne.setEnabled(false);
            checkBoxHasDeductionsTwo.setEnabled(false);
            checkBoxHasDeductionsThree.setEnabled(false);
            checkBoxHasDeductionsFour.setEnabled(false);
            checkBoxHasDeductionsFive.setEnabled(false);
            checkBoxHasDeductionsSix.setEnabled(false);
            checkBoxHasDeductionsSeven.setEnabled(false);
            checkBoxHasDeductionsEight.setEnabled(false);
            checkBoxHasDeductionsNine.setEnabled(false);
            checkBoxHasDeductionsTen.setEnabled(false);

            textInputLayoutAmountDeductionsOne.setEnabled(false);
            textInputLayoutAmountDeductionsTwo.setEnabled(false);
            textInputLayoutAmountDeductionsThree.setEnabled(false);
            textInputLayoutAmountDeductionsFour.setEnabled(false);
            textInputLayoutAmountDeductionsFive.setEnabled(false);
            textInputLayoutAmountDeductionsSix.setEnabled(false);
            textInputLayoutAmountDeductionsSeven.setEnabled(false);
            textInputLayoutAmountDeductionsEight.setEnabled(false);
            textInputLayoutAmountDeductionsNine.setEnabled(false);
            textInputLayoutAmountDeductionsTen.setEnabled(false);

            editTextAmountDeductionsOne.setEnabled(false);
            editTextAmountDeductionsTwo.setEnabled(false);
            editTextAmountDeductionsThree.setEnabled(false);
            editTextAmountDeductionsFour.setEnabled(false);
            editTextAmountDeductionsFive.setEnabled(false);
            editTextAmountDeductionsSix.setEnabled(false);
            editTextAmountDeductionsSeven.setEnabled(false);
            editTextAmountDeductionsEight.setEnabled(false);
            editTextAmountDeductionsNine.setEnabled(false);
            editTextAmountDeductionsTen.setEnabled(false);

            textInputLayoutTitleDeductionsOne.setEnabled(false);
            textInputLayoutTitleDeductionsTwo.setEnabled(false);
            textInputLayoutTitleDeductionsThree.setEnabled(false);
            textInputLayoutTitleDeductionsFour.setEnabled(false);
            textInputLayoutTitleDeductionsFive.setEnabled(false);
            textInputLayoutTitleDeductionsSix.setEnabled(false);
            textInputLayoutTitleDeductionsSeven.setEnabled(false);
            textInputLayoutTitleDeductionsEight.setEnabled(false);
            textInputLayoutTitleDeductionsNine.setEnabled(false);
            textInputLayoutTitleDeductionsTen.setEnabled(false);

            editTextTitleDeductionsOne.setEnabled(false);
            editTextTitleDeductionsTwo.setEnabled(false);
            editTextTitleDeductionsThree.setEnabled(false);
            editTextTitleDeductionsFour.setEnabled(false);
            editTextTitleDeductionsFive.setEnabled(false);
            editTextTitleDeductionsSix.setEnabled(false);
            editTextTitleDeductionsSeven.setEnabled(false);
            editTextTitleDeductionsEight.setEnabled(false);
            editTextTitleDeductionsNine.setEnabled(false);
            editTextTitleDeductionsTen.setEnabled(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context,
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        if(showEmployee > 0){
            cardViewEmployee.setVisibility(VISIBLE);
        }else{
            cardViewEmployee.setVisibility(GONE);
        }

        textViewActivityTitle.setText(activityTitle);

        if (!titleEarningsComponentOne.equalsIgnoreCase("")) {
            editTextTitleEarningsOne.setText(titleEarningsComponentOne);
        }

        if (!titleEarningsComponentTwo.equalsIgnoreCase("")) {
            editTextTitleEarningsTwo.setText(titleEarningsComponentTwo);
        }

        if (!titleEarningsComponentThree.equalsIgnoreCase("")) {
            editTextTitleEarningsThree.setText(titleEarningsComponentThree);
        }

        if (!titleEarningsComponentFour.equalsIgnoreCase("")) {
            editTextTitleEarningsFour.setText(titleEarningsComponentFour);
        }

        if (!titleEarningsComponentFive.equalsIgnoreCase("")) {
            editTextTitleEarningsFive.setText(titleEarningsComponentFive);
        }

        if (!titleEarningsComponentSix.equalsIgnoreCase("")) {
            editTextTitleEarningsSix.setText(titleEarningsComponentSix);
        }

        if (!titleEarningsComponentSeven.equalsIgnoreCase("")) {
            editTextTitleEarningsSeven.setText(titleEarningsComponentSeven);
        }

        if (!titleEarningsComponentEight.equalsIgnoreCase("")) {
            editTextTitleEarningsEight.setText(titleEarningsComponentEight);
        }

        if (!titleEarningsComponentNine.equalsIgnoreCase("")) {
            editTextTitleEarningsNine.setText(titleEarningsComponentNine);
        }

        if (!titleEarningsComponentTen.equalsIgnoreCase("")) {
            editTextTitleEarningsTen.setText(titleEarningsComponentTen);
        }

        if (!titleDeductionsComponentOne.equalsIgnoreCase("")) {
            editTextTitleDeductionsOne.setText(titleDeductionsComponentOne);
        }

        if (!titleDeductionsComponentTwo.equalsIgnoreCase("")) {
            editTextTitleDeductionsTwo.setText(titleDeductionsComponentTwo);
        }

        if (!titleDeductionsComponentThree.equalsIgnoreCase("")) {
            editTextTitleDeductionsThree.setText(titleDeductionsComponentThree);
        }

        if (!titleDeductionsComponentFour.equalsIgnoreCase("")) {
            editTextTitleDeductionsFour.setText(titleDeductionsComponentFour);
        }

        if (!titleDeductionsComponentFive.equalsIgnoreCase("")) {
            editTextTitleDeductionsFive.setText(titleDeductionsComponentFive);
        }

        if (!titleDeductionsComponentSix.equalsIgnoreCase("")) {
            editTextTitleDeductionsSix.setText(titleDeductionsComponentSix);
        }

        if (!titleDeductionsComponentSeven.equalsIgnoreCase("")) {
            editTextTitleDeductionsSeven.setText(titleDeductionsComponentSeven);
        }

        if (!titleDeductionsComponentEight.equalsIgnoreCase("")) {
            editTextTitleDeductionsEight.setText(titleDeductionsComponentEight);
        }

        if (!titleDeductionsComponentNine.equalsIgnoreCase("")) {
            editTextTitleDeductionsNine.setText(titleDeductionsComponentNine);
        }

        if (!titleDeductionsComponentTen.equalsIgnoreCase("")) {
            editTextTitleDeductionsTen.setText(titleDeductionsComponentTen);
        }

        editTextAmountEarningsOne.setText(String.valueOf(amountEarningsComponentOne));
        editTextAmountEarningsTwo.setText(String.valueOf(amountEarningsComponentTwo));
        editTextAmountEarningsThree.setText(String.valueOf(amountEarningsComponentThree));
        editTextAmountEarningsFour.setText(String.valueOf(amountEarningsComponentFour));
        editTextAmountEarningsFive.setText(String.valueOf(amountEarningsComponentFive));
        editTextAmountEarningsSix.setText(String.valueOf(amountEarningsComponentSix));
        editTextAmountEarningsSeven.setText(String.valueOf(amountEarningsComponentSeven));
        editTextAmountEarningsEight.setText(String.valueOf(amountEarningsComponentEight));
        editTextAmountEarningsNine.setText(String.valueOf(amountEarningsComponentNine));
        editTextAmountEarningsTen.setText(String.valueOf(amountEarningsComponentTen));

        editTextAmountDeductionsOne.setText(String.valueOf(amountDeductionsComponentOne));
        editTextAmountDeductionsTwo.setText(String.valueOf(amountDeductionsComponentTwo));
        editTextAmountDeductionsThree.setText(String.valueOf(amountDeductionsComponentThree));
        editTextAmountDeductionsFour.setText(String.valueOf(amountDeductionsComponentFour));
        editTextAmountDeductionsFive.setText(String.valueOf(amountDeductionsComponentFive));
        editTextAmountDeductionsSix.setText(String.valueOf(amountDeductionsComponentSix));
        editTextAmountDeductionsSeven.setText(String.valueOf(amountDeductionsComponentSeven));
        editTextAmountDeductionsEight.setText(String.valueOf(amountDeductionsComponentEight));
        editTextAmountDeductionsNine.setText(String.valueOf(amountDeductionsComponentNine));
        editTextAmountDeductionsTen.setText(String.valueOf(amountDeductionsComponentTen));

        if (numberOfEarningsComponent > 0) {
            checkBoxHasEarningsOne.setChecked(true);
            AnimationHelper.expand(linearLayoutDetailsEarningsOne);
        } else {
            checkBoxHasEarningsOne.setChecked(false);
            AnimationHelper.collapse(linearLayoutDetailsEarningsOne);
        }

        if (numberOfEarningsComponent > 1) {
            checkBoxHasEarningsTwo.setChecked(true);
            AnimationHelper.expand(linearLayoutDetailsEarningsTwo);
            Log.d(TAG, " checkBoxHasEarningsTwo.setChecked(true) - "+numberOfEarningsComponent);
        } else {
            Log.d(TAG, " checkBoxHasEarningsTwo.setChecked(false) - "+numberOfEarningsComponent);
            checkBoxHasEarningsTwo.setChecked(false);
            AnimationHelper.collapse(linearLayoutDetailsEarningsTwo);
        }

        if (numberOfEarningsComponent > 2) {
            checkBoxHasEarningsThree.setChecked(true);
            AnimationHelper.expand(linearLayoutDetailsEarningsThree);
        } else {
            checkBoxHasEarningsThree.setChecked(false);
            AnimationHelper.collapse(linearLayoutDetailsEarningsThree);
        }

        if (numberOfEarningsComponent > 3) {
            checkBoxHasEarningsFour.setChecked(true);
            AnimationHelper.expand(linearLayoutDetailsEarningsFour);
        } else {
            checkBoxHasEarningsFour.setChecked(false);
            AnimationHelper.collapse(linearLayoutDetailsEarningsFour);
        }

        if (numberOfEarningsComponent > 4) {
            checkBoxHasEarningsFive.setChecked(true);
            AnimationHelper.expand(linearLayoutDetailsEarningsFive);
        } else {
            checkBoxHasEarningsFive.setChecked(false);
            AnimationHelper.collapse(linearLayoutDetailsEarningsFive);
        }

        if (numberOfEarningsComponent > 5) {
            checkBoxHasEarningsSix.setChecked(true);
            AnimationHelper.expand(linearLayoutDetailsEarningsSix);
        } else {
            checkBoxHasEarningsSix.setChecked(false);
            AnimationHelper.collapse(linearLayoutDetailsEarningsSix);
        }

        if (numberOfEarningsComponent > 6) {
            checkBoxHasEarningsSeven.setChecked(true);
            AnimationHelper.expand(linearLayoutDetailsEarningsSeven);
        } else {
            checkBoxHasEarningsSeven.setChecked(false);
            AnimationHelper.collapse(linearLayoutDetailsEarningsSeven);
        }

        if (numberOfEarningsComponent > 7) {
            checkBoxHasEarningsEight.setChecked(true);
            AnimationHelper.expand(linearLayoutDetailsEarningsEight);
        } else {
            checkBoxHasEarningsEight.setChecked(false);
            AnimationHelper.collapse(linearLayoutDetailsEarningsEight);
        }

        if (numberOfEarningsComponent > 8) {
            checkBoxHasEarningsNine.setChecked(true);
            AnimationHelper.expand(linearLayoutDetailsEarningsNine);
        } else {
            checkBoxHasEarningsNine.setChecked(false);
            AnimationHelper.collapse(linearLayoutDetailsEarningsNine);
        }

        if (numberOfEarningsComponent > 9) {
            checkBoxHasEarningsTen.setChecked(true);
            AnimationHelper.expand(linearLayoutDetailsEarningsTen);
        } else {
            checkBoxHasEarningsTen.setChecked(false);
            AnimationHelper.collapse(linearLayoutDetailsEarningsTen);
        }

        if (numberOfDeductionsComponent > 0) {
            checkBoxHasDeductionsOne.setChecked(true);
            AnimationHelper.expand(linearLayoutDetailsDeductionsOne);
        } else {
            checkBoxHasDeductionsOne.setChecked(false);
            AnimationHelper.collapse(linearLayoutDetailsDeductionsOne);
        }

        if (numberOfDeductionsComponent > 1) {
            checkBoxHasDeductionsTwo.setChecked(true);
            AnimationHelper.expand(linearLayoutDetailsDeductionsTwo);
        } else {
            checkBoxHasDeductionsTwo.setChecked(false);
            AnimationHelper.collapse(linearLayoutDetailsDeductionsTwo);
        }

        if (numberOfDeductionsComponent > 2) {
            checkBoxHasDeductionsThree.setChecked(true);
            AnimationHelper.expand(linearLayoutDetailsDeductionsThree);
        } else {
            checkBoxHasDeductionsThree.setChecked(false);
            AnimationHelper.collapse(linearLayoutDetailsDeductionsThree);
        }

        if (numberOfDeductionsComponent > 3) {
            checkBoxHasDeductionsFour.setChecked(true);
            AnimationHelper.expand(linearLayoutDetailsDeductionsFour);
        } else {
            checkBoxHasDeductionsFour.setChecked(false);
            AnimationHelper.collapse(linearLayoutDetailsDeductionsFour);
        }

        if (numberOfDeductionsComponent > 4) {
            checkBoxHasDeductionsFive.setChecked(true);
            AnimationHelper.expand(linearLayoutDetailsDeductionsFive);
        } else {
            checkBoxHasDeductionsFive.setChecked(false);
            AnimationHelper.collapse(linearLayoutDetailsDeductionsFive);
        }

        if (numberOfDeductionsComponent > 5) {
            checkBoxHasDeductionsSix.setChecked(true);
            AnimationHelper.expand(linearLayoutDetailsDeductionsSix);
        } else {
            checkBoxHasDeductionsSix.setChecked(false);
            AnimationHelper.collapse(linearLayoutDetailsDeductionsSix);
        }

        if (numberOfDeductionsComponent > 6) {
            checkBoxHasDeductionsSeven.setChecked(true);
            AnimationHelper.expand(linearLayoutDetailsDeductionsSeven);
        } else {
            checkBoxHasDeductionsSeven.setChecked(false);
            AnimationHelper.collapse(linearLayoutDetailsDeductionsSeven);
        }

        if (numberOfDeductionsComponent > 7) {
            checkBoxHasDeductionsEight.setChecked(true);
            AnimationHelper.expand(linearLayoutDetailsDeductionsEight);
        } else {
            checkBoxHasDeductionsEight.setChecked(false);
            AnimationHelper.collapse(linearLayoutDetailsDeductionsEight);
        }

        if (numberOfDeductionsComponent > 8) {
            checkBoxHasDeductionsNine.setChecked(true);
            AnimationHelper.expand(linearLayoutDetailsDeductionsNine);
        } else {
            checkBoxHasDeductionsNine.setChecked(false);
            AnimationHelper.collapse(linearLayoutDetailsDeductionsNine);
        }

        if (numberOfDeductionsComponent > 9) {
            checkBoxHasDeductionsTen.setChecked(true);
            AnimationHelper.expand(linearLayoutDetailsDeductionsTen);
        } else {
            checkBoxHasDeductionsTen.setChecked(false);
            AnimationHelper.collapse(linearLayoutDetailsDeductionsTen);
        }

        checkEarningsAndDeductionsComponentNumber();

        if (employeeUserHasImage > 0) {
            relativeLayoutOuterCircleImageViewEmployee.setVisibility(View.VISIBLE);
            circleImageViewPicEmployee.setVisibility(View.VISIBLE);

            relativeLayoutInnerTextViewEmployee.setVisibility(View.GONE);
            textViewAbbEmployee.setVisibility(View.GONE);

            if (employeeUserImageLink != null) {
                if (employeeUserImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(employeeUserImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .diskCacheStrategy(DiskCacheStrategy.ALL)
                                    .fitCenter())
                            .into(circleImageViewPicEmployee);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(employeeUserImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicEmployee);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewPicEmployee.getContext()).clear(
                        circleImageViewPicEmployee.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewPicEmployee.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewPicEmployee.setBorderColor(ContextCompat.getColor(this,
                    ColorProvider.ColorPrimary(employeeUserSubAccountType)));
            circleImageViewPicEmployee.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        } else {
            relativeLayoutOuterCircleImageViewEmployee.setVisibility(View.GONE);
            circleImageViewPicEmployee.setVisibility(View.GONE);

            relativeLayoutInnerTextViewEmployee.setVisibility(View.VISIBLE);
            textViewAbbEmployee.setVisibility(View.VISIBLE);

            textViewAbbEmployee.setText(employeeUserAbb);
            textViewAbbEmployee.setTypeface(mTypefaceHeading);
            textViewAbbEmployee.setTextColor(ContextCompat.getColor(textViewAbbEmployee.getContext(), R.color.ColorWhite));
            relativeLayoutInnerTextViewEmployee.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewEmployee.getContext(),
                    CircleProvider.ColorDark(employeeUserSubAccountType)));
            textViewAbbEmployee.setBackground(ContextCompat.getDrawable(textViewAbbEmployee.getContext(),
                    CircleProvider.ColorPrimary(employeeUserSubAccountType)));
        }

        textViewEmployeeJobTitle.setText(employeeJobTitle);
        textViewEmployeeJobTitle.setTypeface(mTypefaceHeading);
        textViewEmployeeJobTitle.setTextColor(ContextCompat.getColor(textViewEmployeeJobTitle.getContext(),
                ColorProvider.ColorPrimaryText()));

        textViewEmployeeName.setText(employeeUserName);
        textViewEmployeeName.setTypeface(mTypefaceHeading);
        textViewEmployeeName.setTextColor(ContextCompat.getColor(textViewEmployeeName.getContext(),
                ColorProvider.ColorPrimary(employeeUserSubAccountType)));

        textViewEmployeeTitle.setText("Job title - ");
        textViewEmployeeTitle.setTypeface(mTypefaceSubHeading);
        textViewEmployeeTitle.setTextColor(ContextCompat.getColor(textViewEmployeeTitle.getContext(),
                ColorProvider.ColorSecondaryText()));
    }
}
