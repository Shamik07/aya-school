package in.thinktek.aayaa.ui.activity.createEditView.manageUsers;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_LARGE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.STUDENT_CREATE_UPDATE_STUDENT_GUARDIAN_MEDICAL_INFORMATION;
import static in.thinktek.aayaa.tools.AppConstants.STUDENT_GET_INDIVIDUAL_STUDENT;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_CONNECTION_ATTEMPT_NUMBER;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_MAX_ATTEMPTS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_15_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.VOLLEY_TIME_OUT_20_SECONDS;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.Manifest;
import android.app.DatePickerDialog;
import android.app.ProgressDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.net.Uri;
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
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.android.volley.AuthFailureError;
import com.android.volley.NetworkError;
import com.android.volley.NoConnectionError;
import com.android.volley.ParseError;
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.ServerError;
import com.android.volley.TimeoutError;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import in.thinktek.aayaa.tools.firebase.AyaRealtimeNode;
import in.thinktek.aayaa.tools.firebase.FirebaseRealtimeAdapter;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.adapter.customSpinnerAdapter.CustomSpinnerBloodGroupAdapter;
import in.thinktek.aayaa.adapter.customSpinnerAdapter.CustomSpinnerSexAdapter;
import in.thinktek.aayaa.model.individual.manageUsers.IndividualStudentModel;
import in.thinktek.aayaa.model.individual.manageUsers.IndividualStudentObjectModel;
import in.thinktek.aayaa.model.response.ResponseObjectLimitModel;
import in.thinktek.aayaa.tools.AnimationHelper;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.GZipRequest;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.MySingleton;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.tools.Utils;
import in.thinktek.aayaa.ui.activity.ImageCropResultActivity;
import in.thinktek.aayaa.ui.activity.createEditView.CreateEditClientShamikActivity;
import in.thinktek.aayaa.ui.activity.list.EmployeeStudentDocumentsListActivity;
import in.thinktek.aayaa.ui.activity.list.SelectActivity;
import in.thinktek.aayaa.ui.activity.list.StudentSubjectsListActivity;

public class CreateEditViewManageUsersStudentActivity extends AppCompatActivity {
    private static final String TAG = CreateEditViewManageUsersStudentActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle, textViewCreatedByTitle, textViewAbbCreatedBy, textViewCreatedByName,
            textViewCreatedByDate, textViewCreatedByDateTag;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    private SharedPreferences sharedPreferences;
    private CardView cardViewDelete, cardViewCreatedBy;
    private LinearLayout linearLayoutMain, linearLayoutMainCreatedBy;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit, fabStudentSubjects, fabDocuments;
    private CheckBox checkBoxDelete;
    private RelativeLayout relativeLayoutImageMainCreateBy, relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy;
    private CircleImageView circleImageViewPicCreatedBy;
    private ScrollView scrollView;
    private int isDeleted = 0;
    private boolean changesMade = false, canEdit = false;
    private static final int REQUEST_SELECT_CLASS = 911;
    private static final int REQUEST_SELECT_DIVISION = 912;
    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;

    private static final int REQUEST_SQUARE_GUARDIAN_ONE_PICTURE_SELECTED = 211;
    private static final int REQUEST_SQUARE_GUARDIAN_TWO_PICTURE_SELECTED = 222;
    private static final int REQUEST_SQUARE_GUARDIAN_THREE_PICTURE_SELECTED = 232;
    private static final int REQUEST_SQUARE_GUARDIAN_FOUR_PICTURE_SELECTED = 242;

    private static final int REQUEST_SQUARE_GUARDIAN_ONE_SELECT_PICTURE = 111;
    private static final int REQUEST_SQUARE_GUARDIAN_TWO_SELECT_PICTURE = 121;
    private static final int REQUEST_SQUARE_GUARDIAN_THREE_SELECT_PICTURE = 131;
    private static final int REQUEST_SQUARE_GUARDIAN_FOUR_SELECT_PICTURE = 141;

    private String type = "create", activityTitle = "", guardianTwoImageLink = "", guardianOneImageLink = "",
            guardianThreeImageLink = "", guardianFourImageLink = "";
    private ProgressDialog progressDialog;
    private AlertDialog mAlertDialog;
    String createdByName = "", createdByAbb = "", createdByUserSubAccountType = "", createdByDate = "",
            createdByDateTag = "", createdByUserImageLink = "", studentImageLink = "",
            studentFirstName = "", studentMiddleName = "", studentLastName = "",
            studentAbb = "", studentDateOfBirth = "", studentRegId = "",
            studentPhoneNumber = "", studentEmailAddress = "", studentLocalAddress = "",
            studentSex = "", bloodGroup = "NA", doctorName = "",
            doctorPhoneNumber = "", allergies = "", specialNeeds = "",
            guardianOneFirstName = "", guardianOneMiddleName = "", guardianOneLastName = "",
            guardianOneAbb = "", guardianOneDateOfBirth = "", guardianOnePhoneNumber = "",
            guardianOneEmailAddress = "", guardianOneLocalAddress = "", guardianOneSex = "",
            guardianTwoFirstName = "", guardianTwoMiddleName = "", guardianTwoLastName = "",
            guardianTwoAbb = "", guardianTwoDateOfBirth = "", guardianTwoPhoneNumber = "",
            guardianTwoEmailAddress = "", guardianTwoLocalAddress = "", guardianTwoSex = "",
            guardianThreeFirstName = "", guardianThreeMiddleName = "", guardianThreeLastName = "",
            guardianThreeAbb = "", guardianThreeDateOfBirth = "", guardianThreePhoneNumber = "",
            guardianThreeEmailAddress = "", guardianThreeLocalAddress = "", guardianThreeSex = "",
            guardianFourFirstName = "", guardianFourMiddleName = "", guardianFourLastName = "",
            guardianFourAbb = "", guardianFourDateOfBirth = "", guardianFourPhoneNumber = "",
            guardianFourEmailAddress = "", guardianFourLocalAddress = "", guardianFourSex = "",
            studentUserSubAccountType = "Student", guardianOneUserSubAccountType = "", guardianTwoUserSubAccountType = "",
            guardianThreeUserSubAccountType = "", guardianFourUserSubAccountType = "", studentName = "",
            classTitle = "", classAbb = "", classImageLink = "",
            divisionName = "", divisionAbb = "", divisionImageLink = "",
            schoolName = "", schoolAbb = "", schoolImageLink = "",
            courseName = "", courseAbb = "", courseImageLink = "",
            courseYearName = "", courseYearAbb = "", courseYearImageLink = "";
    int createdByHasImage = 0, studentHasImage = 0, studentId = 0,
            classHasImage = 0,divisionHasImage = 0,isMonitor = 0,schoolId = 0,
            schoolHasImage = 0,courseId = 0,courseHasImage = 0,
            courseYearId = 0,courseYearHasImage = 0, rollNumber = 0,imageSelectionTypeSquare = 0;
    private boolean schoolClassSelected = false,
            schoolDivSelected = false,imageGuardianOneSelectionTypeSquare = true;
    private int levelStudentSex[] = {0, 1};
    private int levelGuardianOneSex[] = {0, 1};
    private int levelGuardianTwoSex[] = {0, 1};
    private int levelGuardianThreeSex[] = {0, 1};
    private int levelGuardianFourSex[] = {0, 1};
    private int levelBloodGroup[] = {0, 1, 2, 3, 4, 5, 6, 7, 8};
    private int schoolClassId = 0, enableLocationTrackingDuringSchoolHours = 0, isJunior = 0,
            studentReceiveSmsNotification = 0, studentActivateApp = 0, studentCanLeaveFeedback = 0,
            studentMedicalInformationIsUploaded = 0, hasGuardianOne = 0, guardianOneReceiveSmsNotification = 0,
            guardianOneActivateApp = 0, guardianOneCanLeaveFeedback = 0, hasGuardianTwo = 0, guardianTwoReceiveSmsNotification = 0,
            guardianTwoActivateApp = 0, guardianTwoCanLeaveFeedback = 0, hasGuardianThree = 0, guardianThreeReceiveSmsNotification = 0,
            guardianThreeActivateApp = 0, guardianThreeCanLeaveFeedback = 0, hasGuardianFour = 0,
            guardianFourReceiveSmsNotification = 0, guardianFourActivateApp = 0, guardianFourCanLeaveFeedback = 0,
            schoolDivId = 0, guardianTwoHasImage = 0, guardianOneHasImage = 0,
            guardianThreeHasImage = 0, guardianFourHasImage = 0;

    private AyaRealtimeNode databaseReferenceMain, databaseReference,
            databaseReferenceSquareProfile;

    String skypeId = "", guardianOneSkypeId = "", guardianOneRelationship = "", guardianTwoSkypeId = "", guardianTwoRelationship = "",
            guardianThreeSkypeId = "", guardianThreeRelationship = "", guardianFourSkypeId = "", guardianFourRelationship = "";

    private CardView cardViewImage;
    private LinearLayout linearLayoutImage;
    private CheckBox checkBoxHasImage;
    private RelativeLayout relativeLayoutImage;
    private SquareLayout squareLayoutImage;
    private CircleImageView circleImageView;

    private CardView cardViewDetails;
    private LinearLayout linearLayoutDetails;
    private TextInputLayout textInputLayoutFirstName;
    private EditText editTextFirstName;
    private TextInputLayout textInputLayoutMiddleName;
    private EditText editTextMiddleName;
    private TextInputLayout textInputLayoutLastName;
    private EditText editTextLastName;
    private TextInputLayout textInputLayoutAbb;
    private EditText editTextAbb;
    private TextInputLayout textInputLayoutStudentDateOfBirth;
    private EditText editTextStudentDateOfBirth;
    private TextView textViewStudentSexTag;
    private Spinner spinnerStudentSex;
    private CustomSpinnerSexAdapter customSpinnerStudentSexAdapter;
    private TextInputLayout textInputLayoutStudentRegId;
    private EditText editTextStudentRegId;
    private TextInputLayout textInputLayoutPhoneNumber;
    private EditText editTextPhoneNumber;
    private TextInputLayout textInputLayoutEmailAddress;
    private EditText editTextEmailAddress;
    private TextInputLayout textInputLayoutLocalAddress;
    private EditText editTextLocalAddress;
    private TextInputLayout textInputLayoutSkypeId;
    private EditText editTextSkypeId;

    private CardView cardViewClass;
    private TextView textViewClassTag;
    private LinearLayout linearLayoutMainClass;
    private RelativeLayout relativeLayoutImageMainClass, relativeLayoutOuterCircleImageViewClass,
            relativeLayoutInnerTextViewClass;
    private CircleImageView circleImageViewPicClass;
    private TextView textViewAbbClass, textViewClassTitle;
    private Button buttonSelectClass;

    private CardView cardViewDivision;
    private TextView textViewDivisionTag,textViewIsMonitor,textViewRollNumber;
    private LinearLayout linearLayoutMainDivision;
    private RelativeLayout relativeLayoutImageMainDivision, relativeLayoutOuterCircleImageViewDivision,
            relativeLayoutInnerTextViewDivision;
    private CircleImageView circleImageViewPicDivision;
    private TextView textViewAbbDivision, textViewDivisionTitle;
    private Button buttonSelectDivision;

    private CardView cardViewSchool;
    private TextView textViewSchoolTag;
    private LinearLayout linearLayoutMainSchool;
    private RelativeLayout relativeLayoutImageMainSchool, relativeLayoutOuterCircleImageViewSchool,
            relativeLayoutInnerTextViewSchool;
    private CircleImageView circleImageViewPicSchool;
    private TextView textViewAbbSchool, textViewSchoolTitle;

    private CardView cardViewCourse;
    private TextView textViewCourseTag;
    private LinearLayout linearLayoutMainCourse;
    private RelativeLayout relativeLayoutImageMainCourse, relativeLayoutOuterCircleImageViewCourse,
            relativeLayoutInnerTextViewCourse;
    private CircleImageView circleImageViewPicCourse;
    private TextView textViewAbbCourse, textViewCourseTitle;

    private CardView cardViewCourseYear;
    private TextView textViewCourseYearTag;
    private LinearLayout linearLayoutMainCourseYear;
    private RelativeLayout relativeLayoutImageMainCourseYear, relativeLayoutOuterCircleImageViewCourseYear,
            relativeLayoutInnerTextViewCourseYear;
    private CircleImageView circleImageViewPicCourseYear;
    private TextView textViewAbbCourseYear, textViewCourseYearTitle;

    private CardView cardViewProfileSettings;
    private CheckBox checkBoxEnableLocationTracking;
    private CheckBox checkBoxIsJunior;
    private CheckBox checkBoxStudentReceiveSmsNotification;
    private CheckBox checkBoxStudentActivateApp;
    private CheckBox checkBoxStudentCanLeaveFeedback;

    private CardView cardViewMedicalInformation;
    private LinearLayout linearLayoutMainMedicalInformation;
    private CheckBox checkBoxMedicalInformationIsUploaded;
    private LinearLayout linearLayoutMedicalInformation;
    private TextView textViewBloodGroupTag;
    private Spinner spinnerBloodGroup;
    private CustomSpinnerBloodGroupAdapter customSpinnerBloodGroupAdapter;
    private TextInputLayout textInputLayoutDoctorName;
    private EditText editTextDoctorName;
    private TextInputLayout textInputLayoutDoctorPhoneNumber;
    private EditText editTextDoctorPhoneNumber;
    private TextInputLayout textInputLayoutAllergies;
    private EditText editTextAllergies;
    private TextInputLayout textInputLayoutSpecialNeeds;
    private EditText editTextSpecialNeeds;

    private CardView cardViewGuardianOne;
    private LinearLayout linearLayoutMainGuardianOne;
    private CheckBox checkBoxHasGuardianOne;
    private LinearLayout linearLayoutGuardianOne;
    private LinearLayout linearLayoutGuardianOneImage;
    private CheckBox checkBoxGuardianOneHasImage;
    private RelativeLayout relativeLayoutGuardianOneImage;
    private SquareLayout squareLayoutGuardianOneImage;
    private CircleImageView circleImageViewGuardianOneImage;
    private TextInputLayout textInputLayoutGuardianOneFirstName;
    private EditText editTextGuardianOneFirstName;
    private TextInputLayout textInputLayoutGuardianOneMiddleName;
    private EditText editTextGuardianOneMiddleName;
    private TextInputLayout textInputLayoutGuardianOneLastName;
    private EditText editTextGuardianOneLastName;
    private TextInputLayout textInputLayoutGuardianOneAbb;
    private EditText editTextGuardianOneAbb;
    private TextInputLayout textInputLayoutGuardianOneDateOfBirth;
    private EditText editTextGuardianOneDateOfBirth;
    private TextView textViewGuardianOneSexTag;
    private Spinner spinnerGuardianOneSex;
    private CustomSpinnerSexAdapter customSpinnerGuardianOneSexAdapter;
    private TextInputLayout textInputLayoutGuardianOnePhoneNumber;
    private EditText editTextGuardianOnePhoneNumber;
    private TextInputLayout textInputLayoutGuardianOneEmailAddress;
    private EditText editTextGuardianOneEmailAddress;
    private TextInputLayout textInputLayoutGuardianOneLocalAddress;
    private EditText editTextGuardianOneLocalAddress;
    private TextInputLayout textInputLayoutGuardianOneSkypeId;
    private EditText editTextGuardianOneSkypeId;
    private TextInputLayout textInputLayoutGuardianOneRelationship;
    private EditText editTextGuardianOneRelationship;
    private CheckBox checkBoxGuardianOneCanLeaveFeedback;
    private CheckBox checkBoxGuardianOneReceiveSmsNotification;
    private CheckBox checkBoxGuardianOneActivateApp;


    private CardView cardViewGuardianTwo;
    private LinearLayout linearLayoutMainGuardianTwo;
    private CheckBox checkBoxHasGuardianTwo;
    private LinearLayout linearLayoutGuardianTwo;
    private LinearLayout linearLayoutGuardianTwoImage;
    private CheckBox checkBoxGuardianTwoHasImage;
    private RelativeLayout relativeLayoutGuardianTwoImage;
    private SquareLayout squareLayoutGuardianTwoImage;
    private CircleImageView circleImageViewGuardianTwoImage;
    private TextInputLayout textInputLayoutGuardianTwoFirstName;
    private EditText editTextGuardianTwoFirstName;
    private TextInputLayout textInputLayoutGuardianTwoMiddleName;
    private EditText editTextGuardianTwoMiddleName;
    private TextInputLayout textInputLayoutGuardianTwoLastName;
    private EditText editTextGuardianTwoLastName;
    private TextInputLayout textInputLayoutGuardianTwoAbb;
    private EditText editTextGuardianTwoAbb;
    private TextInputLayout textInputLayoutGuardianTwoDateOfBirth;
    private EditText editTextGuardianTwoDateOfBirth;
    private TextView textViewGuardianTwoSexTag;
    private Spinner spinnerGuardianTwoSex;
    private CustomSpinnerSexAdapter customSpinnerGuardianTwoSexAdapter;
    private TextInputLayout textInputLayoutGuardianTwoPhoneNumber;
    private EditText editTextGuardianTwoPhoneNumber;
    private TextInputLayout textInputLayoutGuardianTwoEmailAddress;
    private EditText editTextGuardianTwoEmailAddress;
    private TextInputLayout textInputLayoutGuardianTwoLocalAddress;
    private EditText editTextGuardianTwoLocalAddress;
    private TextInputLayout textInputLayoutGuardianTwoSkypeId;
    private EditText editTextGuardianTwoSkypeId;
    private TextInputLayout textInputLayoutGuardianTwoRelationship;
    private EditText editTextGuardianTwoRelationship;
    private CheckBox checkBoxGuardianTwoCanLeaveFeedback;
    private CheckBox checkBoxGuardianTwoReceiveSmsNotification;
    private CheckBox checkBoxGuardianTwoActivateApp;

    private CardView cardViewGuardianThree;
    private LinearLayout linearLayoutMainGuardianThree;
    private CheckBox checkBoxHasGuardianThree;
    private LinearLayout linearLayoutGuardianThree;
    private LinearLayout linearLayoutGuardianThreeImage;
    private CheckBox checkBoxGuardianThreeHasImage;
    private RelativeLayout relativeLayoutGuardianThreeImage;
    private SquareLayout squareLayoutGuardianThreeImage;
    private CircleImageView circleImageViewGuardianThreeImage;
    private TextInputLayout textInputLayoutGuardianThreeFirstName;
    private EditText editTextGuardianThreeFirstName;
    private TextInputLayout textInputLayoutGuardianThreeMiddleName;
    private EditText editTextGuardianThreeMiddleName;
    private TextInputLayout textInputLayoutGuardianThreeLastName;
    private EditText editTextGuardianThreeLastName;
    private TextInputLayout textInputLayoutGuardianThreeAbb;
    private EditText editTextGuardianThreeAbb;
    private TextInputLayout textInputLayoutGuardianThreeDateOfBirth;
    private EditText editTextGuardianThreeDateOfBirth;
    private TextView textViewGuardianThreeSexTag;
    private Spinner spinnerGuardianThreeSex;
    private CustomSpinnerSexAdapter customSpinnerGuardianThreeSexAdapter;
    private TextInputLayout textInputLayoutGuardianThreePhoneNumber;
    private EditText editTextGuardianThreePhoneNumber;
    private TextInputLayout textInputLayoutGuardianThreeEmailAddress;
    private EditText editTextGuardianThreeEmailAddress;
    private TextInputLayout textInputLayoutGuardianThreeLocalAddress;
    private EditText editTextGuardianThreeLocalAddress;
    private TextInputLayout textInputLayoutGuardianThreeSkypeId;
    private EditText editTextGuardianThreeSkypeId;
    private TextInputLayout textInputLayoutGuardianThreeRelationship;
    private EditText editTextGuardianThreeRelationship;
    private CheckBox checkBoxGuardianThreeCanLeaveFeedback;
    private CheckBox checkBoxGuardianThreeReceiveSmsNotification;
    private CheckBox checkBoxGuardianThreeActivateApp;

    private CardView cardViewGuardianFour;
    private LinearLayout linearLayoutMainGuardianFour;
    private CheckBox checkBoxHasGuardianFour;
    private LinearLayout linearLayoutGuardianFour;
    private LinearLayout linearLayoutGuardianFourImage;
    private CheckBox checkBoxGuardianFourHasImage;
    private RelativeLayout relativeLayoutGuardianFourImage;
    private SquareLayout squareLayoutGuardianFourImage;
    private CircleImageView circleImageViewGuardianFourImage;
    private TextInputLayout textInputLayoutGuardianFourFirstName;
    private EditText editTextGuardianFourFirstName;
    private TextInputLayout textInputLayoutGuardianFourMiddleName;
    private EditText editTextGuardianFourMiddleName;
    private TextInputLayout textInputLayoutGuardianFourLastName;
    private EditText editTextGuardianFourLastName;
    private TextInputLayout textInputLayoutGuardianFourAbb;
    private EditText editTextGuardianFourAbb;
    private TextInputLayout textInputLayoutGuardianFourDateOfBirth;
    private EditText editTextGuardianFourDateOfBirth;
    private TextView textViewGuardianFourSexTag;
    private Spinner spinnerGuardianFourSex;
    private CustomSpinnerSexAdapter customSpinnerGuardianFourSexAdapter;
    private TextInputLayout textInputLayoutGuardianFourPhoneNumber;
    private EditText editTextGuardianFourPhoneNumber;
    private TextInputLayout textInputLayoutGuardianFourEmailAddress;
    private EditText editTextGuardianFourEmailAddress;
    private TextInputLayout textInputLayoutGuardianFourLocalAddress;
    private EditText editTextGuardianFourLocalAddress;
    private TextInputLayout textInputLayoutGuardianFourSkypeId;
    private EditText editTextGuardianFourSkypeId;
    private TextInputLayout textInputLayoutGuardianFourRelationship;
    private EditText editTextGuardianFourRelationship;
    private CheckBox checkBoxGuardianFourCanLeaveFeedback;
    private CheckBox checkBoxGuardianFourReceiveSmsNotification;
    private CheckBox checkBoxGuardianFourActivateApp;

    Snackbar snackbar;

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

        setContentView(R.layout.activity_create_edit_view_manage_users_student);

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

        databaseReferenceMain = FirebaseRealtimeAdapter.getReference();
        databaseReference = databaseReferenceMain.child("images");

        coordinatorLayout = findViewById(R.id.root_layout);
        toolbar = findViewById(R.id.toolbar);
        appBarLayout = findViewById(R.id.app_bar_layout);
        textViewActivityTitle = findViewById(R.id.text_view_activity_title);

        scrollView = findViewById(R.id.scroll_view);
        linearLayoutMain = findViewById(R.id.linear_layout_main);

        cardViewImage = findViewById(R.id.card_view_image);
        linearLayoutImage = findViewById(R.id.linear_layout_image);
        checkBoxHasImage = findViewById(R.id.check_box_has_image);
        relativeLayoutImage = findViewById(R.id.relative_layout_image);
        squareLayoutImage = findViewById(R.id.square_layout_image);
        circleImageView = findViewById(R.id.circle_image_view_image);

        cardViewDetails = findViewById(R.id.card_view_details);
        linearLayoutDetails = findViewById(R.id.linear_layout_details);
        textInputLayoutFirstName = findViewById(R.id.text_input_layout_first_name);
        editTextFirstName = findViewById(R.id.edit_text_first_name);
        textInputLayoutMiddleName = findViewById(R.id.text_input_layout_middle_name);
        editTextMiddleName = findViewById(R.id.edit_text_middle_name);
        textInputLayoutLastName = findViewById(R.id.text_input_layout_last_name);
        editTextLastName = findViewById(R.id.edit_text_last_name);
        textInputLayoutAbb = findViewById(R.id.text_input_layout_abb);
        editTextAbb = findViewById(R.id.edit_text_abb);
        textInputLayoutStudentDateOfBirth = findViewById(R.id.text_input_layout_student_date_of_birth);
        editTextStudentDateOfBirth = findViewById(R.id.edit_text_student_date_of_birth);
        textViewStudentSexTag = findViewById(R.id.text_view_student_sex_tag);
        spinnerStudentSex = findViewById(R.id.spinner_student_sex);
        customSpinnerStudentSexAdapter = new CustomSpinnerSexAdapter(this, levelStudentSex);
        spinnerStudentSex.setAdapter(customSpinnerStudentSexAdapter);
        textInputLayoutStudentRegId = findViewById(R.id.text_input_layout_student_reg_id);
        editTextStudentRegId = findViewById(R.id.edit_text_student_reg_id);
        textInputLayoutPhoneNumber = findViewById(R.id.text_input_layout_phone_number);
        editTextPhoneNumber = findViewById(R.id.edit_text_phone_number);
        textInputLayoutEmailAddress = findViewById(R.id.text_input_layout_email_address);
        editTextEmailAddress = findViewById(R.id.edit_text_email_address);
        textInputLayoutLocalAddress = findViewById(R.id.text_input_layout_local_address);
        editTextLocalAddress = findViewById(R.id.edit_text_local_address);
        textInputLayoutSkypeId = findViewById(R.id.text_input_layout_skype_id);
        editTextSkypeId = findViewById(R.id.edit_text_skype_id);

        cardViewSchool = findViewById(R.id.card_view_school);
        textViewSchoolTag = findViewById(R.id.text_view_school_tag);
        linearLayoutMainSchool = findViewById(R.id.linear_layout_main_school);
        relativeLayoutImageMainSchool = findViewById(R.id.relative_layout_image_main_school);
        relativeLayoutOuterCircleImageViewSchool = findViewById(R.id.relative_layout_outer_circle_image_view_school);
        relativeLayoutInnerTextViewSchool = findViewById(R.id.relative_layout_inner_text_view_school);
        circleImageViewPicSchool = findViewById(R.id.circle_image_view_pic_school);
        textViewAbbSchool = findViewById(R.id.text_view_abb_school);
        textViewSchoolTitle = findViewById(R.id.text_view_school_title);

        cardViewCourse = findViewById(R.id.card_view_course);
        textViewCourseTag = findViewById(R.id.text_view_course_tag);
        linearLayoutMainCourse = findViewById(R.id.linear_layout_main_course);
        relativeLayoutImageMainCourse = findViewById(R.id.relative_layout_image_main_course);
        relativeLayoutOuterCircleImageViewCourse = findViewById(R.id.relative_layout_outer_circle_image_view_course);
        relativeLayoutInnerTextViewCourse = findViewById(R.id.relative_layout_inner_text_view_course);
        circleImageViewPicCourse = findViewById(R.id.circle_image_view_pic_course);
        textViewAbbCourse = findViewById(R.id.text_view_abb_course);
        textViewCourseTitle = findViewById(R.id.text_view_course_title);

        cardViewCourseYear = findViewById(R.id.card_view_course_year);
        textViewCourseYearTag = findViewById(R.id.text_view_course_year_tag);
        linearLayoutMainCourseYear = findViewById(R.id.linear_layout_main_course_year);
        relativeLayoutImageMainCourseYear = findViewById(R.id.relative_layout_image_main_course_year);
        relativeLayoutOuterCircleImageViewCourseYear = findViewById(R.id.relative_layout_outer_circle_image_view_course_year);
        relativeLayoutInnerTextViewCourseYear = findViewById(R.id.relative_layout_inner_text_view_course_year);
        circleImageViewPicCourseYear = findViewById(R.id.circle_image_view_pic_course_year);
        textViewAbbCourseYear = findViewById(R.id.text_view_abb_course_year);
        textViewCourseYearTitle = findViewById(R.id.text_view_course_year_title);
        
        cardViewClass = findViewById(R.id.card_view_class);
        textViewClassTag = findViewById(R.id.text_view_class_tag);
        linearLayoutMainClass = findViewById(R.id.linear_layout_main_class);
        relativeLayoutImageMainClass = findViewById(R.id.relative_layout_image_main_class);
        relativeLayoutOuterCircleImageViewClass = findViewById(R.id.relative_layout_outer_circle_image_view_class);
        relativeLayoutInnerTextViewClass = findViewById(R.id.relative_layout_inner_text_view_class);
        circleImageViewPicClass = findViewById(R.id.circle_image_view_pic_class);
        textViewAbbClass = findViewById(R.id.text_view_abb_class);
        textViewClassTitle = findViewById(R.id.text_view_class_title);
        buttonSelectClass = findViewById(R.id.button_select_class);

        cardViewDivision = findViewById(R.id.card_view_division);
        textViewIsMonitor = findViewById(R.id.text_view_is_monitor);
        textViewRollNumber = findViewById(R.id.text_view_roll_number);
        textViewDivisionTag = findViewById(R.id.text_view_division_tag);
        linearLayoutMainDivision = findViewById(R.id.linear_layout_main_division);
        relativeLayoutImageMainDivision = findViewById(R.id.relative_layout_image_main_division);
        relativeLayoutOuterCircleImageViewDivision = findViewById(R.id.relative_layout_outer_circle_image_view_division);
        relativeLayoutInnerTextViewDivision = findViewById(R.id.relative_layout_inner_text_view_division);
        circleImageViewPicDivision = findViewById(R.id.circle_image_view_pic_division);
        textViewAbbDivision = findViewById(R.id.text_view_abb_division);
        textViewDivisionTitle = findViewById(R.id.text_view_division_title);
        buttonSelectDivision = findViewById(R.id.button_select_division);

        cardViewProfileSettings = findViewById(R.id.card_view_profile_settings);
        checkBoxEnableLocationTracking = findViewById(R.id.check_box_enable_location_tracking);
        checkBoxIsJunior = findViewById(R.id.check_box_is_junior);
        checkBoxStudentReceiveSmsNotification = findViewById(R.id.check_box_student_receive_sms_notification);
        checkBoxStudentActivateApp = findViewById(R.id.check_box_student_activate_app);
        checkBoxStudentCanLeaveFeedback = findViewById(R.id.check_box_student_can_leave_feedback);

        cardViewMedicalInformation = findViewById(R.id.card_view_medical_information);
        linearLayoutMainMedicalInformation = findViewById(R.id.linear_layout_main_medical_information);
        checkBoxMedicalInformationIsUploaded = findViewById(R.id.check_box_medical_information_is_uploaded);
        linearLayoutMedicalInformation = findViewById(R.id.linear_layout_medical_information);
        textViewBloodGroupTag = findViewById(R.id.text_view_blood_group_tag);
        spinnerBloodGroup = findViewById(R.id.spinner_blood_group);
        customSpinnerBloodGroupAdapter = new CustomSpinnerBloodGroupAdapter(this, levelBloodGroup);
        spinnerBloodGroup.setAdapter(customSpinnerBloodGroupAdapter);
        textInputLayoutDoctorName = findViewById(R.id.text_input_layout_doctor_name);
        editTextDoctorName = findViewById(R.id.edit_text_doctor_name);
        textInputLayoutDoctorPhoneNumber = findViewById(R.id.text_input_layout_doctor_phone_number);
        editTextDoctorPhoneNumber = findViewById(R.id.edit_text_doctor_phone_number);
        textInputLayoutAllergies = findViewById(R.id.text_input_layout_allergies);
        editTextAllergies = findViewById(R.id.edit_text_allergies);
        textInputLayoutSpecialNeeds = findViewById(R.id.text_input_layout_special_needs);
        editTextSpecialNeeds = findViewById(R.id.edit_text_special_needs);

        cardViewGuardianOne = findViewById(R.id.card_view_guardian_one);
        linearLayoutMainGuardianOne = findViewById(R.id.linear_layout_main_guardian_one);
        checkBoxHasGuardianOne = findViewById(R.id.check_box_has_guardian_one);
        linearLayoutGuardianOne = findViewById(R.id.linear_layout_guardian_one);
        linearLayoutGuardianOneImage = findViewById(R.id.linear_layout_guardian_one_image);
        checkBoxGuardianOneHasImage = findViewById(R.id.check_box_guardian_one_has_image);
        relativeLayoutGuardianOneImage = findViewById(R.id.relative_layout_guardian_one_image);
        squareLayoutGuardianOneImage = findViewById(R.id.square_layout_guardian_one_image);
        circleImageViewGuardianOneImage = findViewById(R.id.circle_image_view_guardian_one_image);
        textInputLayoutGuardianOneFirstName = findViewById(R.id.text_input_layout_guardian_one_first_name);
        editTextGuardianOneFirstName = findViewById(R.id.edit_text_guardian_one_first_name);
        textInputLayoutGuardianOneMiddleName = findViewById(R.id.text_input_layout_guardian_one_middle_name);
        editTextGuardianOneMiddleName = findViewById(R.id.edit_text_guardian_one_middle_name);
        textInputLayoutGuardianOneLastName = findViewById(R.id.text_input_layout_guardian_one_last_name);
        editTextGuardianOneLastName = findViewById(R.id.edit_text_guardian_one_last_name);
        textInputLayoutGuardianOneAbb = findViewById(R.id.text_input_layout_guardian_one_abb);
        editTextGuardianOneAbb = findViewById(R.id.edit_text_guardian_one_abb);
        textInputLayoutGuardianOneDateOfBirth = findViewById(R.id.text_input_layout_guardian_one_date_of_birth);
        editTextGuardianOneDateOfBirth = findViewById(R.id.edit_text_guardian_one_date_of_birth);
        textViewGuardianOneSexTag = findViewById(R.id.text_view_guardian_one_sex_tag);
        spinnerGuardianOneSex = findViewById(R.id.spinner_guardian_one_sex);
        customSpinnerGuardianOneSexAdapter = new CustomSpinnerSexAdapter(this, levelGuardianOneSex);
        spinnerGuardianOneSex.setAdapter(customSpinnerGuardianOneSexAdapter);
        textInputLayoutGuardianOnePhoneNumber = findViewById(R.id.text_input_layout_guardian_one_phone_number);
        editTextGuardianOnePhoneNumber = findViewById(R.id.edit_text_guardian_one_phone_number);
        textInputLayoutGuardianOneEmailAddress = findViewById(R.id.text_input_layout_guardian_one_email_address);
        editTextGuardianOneEmailAddress = findViewById(R.id.edit_text_guardian_one_email_address);
        textInputLayoutGuardianOneLocalAddress = findViewById(R.id.text_input_layout_guardian_one_local_address);
        editTextGuardianOneLocalAddress = findViewById(R.id.edit_text_guardian_one_local_address);
        checkBoxGuardianOneCanLeaveFeedback = findViewById(R.id.check_box_guardian_one_can_leave_feedback);
        checkBoxGuardianOneReceiveSmsNotification = findViewById(R.id.check_box_guardian_one_receive_sms_notification);
        checkBoxGuardianOneActivateApp = findViewById(R.id.check_box_guardian_one_activate_app);
        textInputLayoutGuardianOneSkypeId = findViewById(R.id.text_input_layout_guardian_one_skype_id);
        editTextGuardianOneSkypeId = findViewById(R.id.edit_text_guardian_one_skype_id);
        textInputLayoutGuardianOneRelationship = findViewById(R.id.text_input_layout_guardian_one_relationship);
        editTextGuardianOneRelationship = findViewById(R.id.edit_text_guardian_one_relationship);

        cardViewGuardianTwo = findViewById(R.id.card_view_guardian_two);
        linearLayoutMainGuardianTwo = findViewById(R.id.linear_layout_main_guardian_two);
        checkBoxHasGuardianTwo = findViewById(R.id.check_box_has_guardian_two);
        linearLayoutGuardianTwo = findViewById(R.id.linear_layout_guardian_two);
        linearLayoutGuardianTwoImage = findViewById(R.id.linear_layout_guardian_two_image);
        checkBoxGuardianTwoHasImage = findViewById(R.id.check_box_guardian_two_has_image);
        relativeLayoutGuardianTwoImage = findViewById(R.id.relative_layout_guardian_two_image);
        squareLayoutGuardianTwoImage = findViewById(R.id.square_layout_guardian_two_image);
        circleImageViewGuardianTwoImage = findViewById(R.id.circle_image_view_guardian_two_image);
        textInputLayoutGuardianTwoFirstName = findViewById(R.id.text_input_layout_guardian_two_first_name);
        editTextGuardianTwoFirstName = findViewById(R.id.edit_text_guardian_two_first_name);
        textInputLayoutGuardianTwoMiddleName = findViewById(R.id.text_input_layout_guardian_two_middle_name);
        editTextGuardianTwoMiddleName = findViewById(R.id.edit_text_guardian_two_middle_name);
        textInputLayoutGuardianTwoLastName = findViewById(R.id.text_input_layout_guardian_two_last_name);
        editTextGuardianTwoLastName = findViewById(R.id.edit_text_guardian_two_last_name);
        textInputLayoutGuardianTwoAbb = findViewById(R.id.text_input_layout_guardian_two_abb);
        editTextGuardianTwoAbb = findViewById(R.id.edit_text_guardian_two_abb);
        textInputLayoutGuardianTwoDateOfBirth = findViewById(R.id.text_input_layout_guardian_two_date_of_birth);
        editTextGuardianTwoDateOfBirth = findViewById(R.id.edit_text_guardian_two_date_of_birth);
        textViewGuardianTwoSexTag = findViewById(R.id.text_view_guardian_two_sex_tag);
        spinnerGuardianTwoSex = findViewById(R.id.spinner_guardian_two_sex);
        customSpinnerGuardianTwoSexAdapter = new CustomSpinnerSexAdapter(this, levelGuardianTwoSex);
        spinnerGuardianTwoSex.setAdapter(customSpinnerGuardianTwoSexAdapter);
        textInputLayoutGuardianTwoPhoneNumber = findViewById(R.id.text_input_layout_guardian_two_phone_number);
        editTextGuardianTwoPhoneNumber = findViewById(R.id.edit_text_guardian_two_phone_number);
        textInputLayoutGuardianTwoEmailAddress = findViewById(R.id.text_input_layout_guardian_two_email_address);
        editTextGuardianTwoEmailAddress = findViewById(R.id.edit_text_guardian_two_email_address);
        textInputLayoutGuardianTwoLocalAddress = findViewById(R.id.text_input_layout_guardian_two_local_address);
        editTextGuardianTwoLocalAddress = findViewById(R.id.edit_text_guardian_two_local_address);
        checkBoxGuardianTwoCanLeaveFeedback = findViewById(R.id.check_box_guardian_two_can_leave_feedback);
        checkBoxGuardianTwoReceiveSmsNotification = findViewById(R.id.check_box_guardian_two_receive_sms_notification);
        checkBoxGuardianTwoActivateApp = findViewById(R.id.check_box_guardian_two_activate_app);
        textInputLayoutGuardianTwoSkypeId = findViewById(R.id.text_input_layout_guardian_two_skype_id);
        editTextGuardianTwoSkypeId = findViewById(R.id.edit_text_guardian_two_skype_id);
        textInputLayoutGuardianTwoRelationship = findViewById(R.id.text_input_layout_guardian_two_relationship);
        editTextGuardianTwoRelationship = findViewById(R.id.edit_text_guardian_two_relationship);

        cardViewGuardianThree = findViewById(R.id.card_view_guardian_three);
        linearLayoutMainGuardianThree = findViewById(R.id.linear_layout_main_guardian_three);
        checkBoxHasGuardianThree = findViewById(R.id.check_box_has_guardian_three);
        linearLayoutGuardianThree = findViewById(R.id.linear_layout_guardian_three);
        linearLayoutGuardianThreeImage = findViewById(R.id.linear_layout_guardian_three_image);
        checkBoxGuardianThreeHasImage = findViewById(R.id.check_box_guardian_three_has_image);
        relativeLayoutGuardianThreeImage = findViewById(R.id.relative_layout_guardian_three_image);
        squareLayoutGuardianThreeImage = findViewById(R.id.square_layout_guardian_three_image);
        circleImageViewGuardianThreeImage = findViewById(R.id.circle_image_view_guardian_three_image);
        textInputLayoutGuardianThreeFirstName = findViewById(R.id.text_input_layout_guardian_three_first_name);
        editTextGuardianThreeFirstName = findViewById(R.id.edit_text_guardian_three_first_name);
        textInputLayoutGuardianThreeMiddleName = findViewById(R.id.text_input_layout_guardian_three_middle_name);
        editTextGuardianThreeMiddleName = findViewById(R.id.edit_text_guardian_three_middle_name);
        textInputLayoutGuardianThreeLastName = findViewById(R.id.text_input_layout_guardian_three_last_name);
        editTextGuardianThreeLastName = findViewById(R.id.edit_text_guardian_three_last_name);
        textInputLayoutGuardianThreeAbb = findViewById(R.id.text_input_layout_guardian_three_abb);
        editTextGuardianThreeAbb = findViewById(R.id.edit_text_guardian_three_abb);
        textInputLayoutGuardianThreeDateOfBirth = findViewById(R.id.text_input_layout_guardian_three_date_of_birth);
        editTextGuardianThreeDateOfBirth = findViewById(R.id.edit_text_guardian_three_date_of_birth);
        textViewGuardianThreeSexTag = findViewById(R.id.text_view_guardian_three_sex_tag);
        spinnerGuardianThreeSex = findViewById(R.id.spinner_guardian_three_sex);
        customSpinnerGuardianThreeSexAdapter = new CustomSpinnerSexAdapter(this, levelGuardianThreeSex);
        spinnerGuardianThreeSex.setAdapter(customSpinnerGuardianThreeSexAdapter);
        textInputLayoutGuardianThreePhoneNumber = findViewById(R.id.text_input_layout_guardian_three_phone_number);
        editTextGuardianThreePhoneNumber = findViewById(R.id.edit_text_guardian_three_phone_number);
        textInputLayoutGuardianThreeEmailAddress = findViewById(R.id.text_input_layout_guardian_three_email_address);
        editTextGuardianThreeEmailAddress = findViewById(R.id.edit_text_guardian_three_email_address);
        textInputLayoutGuardianThreeLocalAddress = findViewById(R.id.text_input_layout_guardian_three_local_address);
        editTextGuardianThreeLocalAddress = findViewById(R.id.edit_text_guardian_three_local_address);
        checkBoxGuardianThreeCanLeaveFeedback = findViewById(R.id.check_box_guardian_three_can_leave_feedback);
        checkBoxGuardianThreeReceiveSmsNotification = findViewById(R.id.check_box_guardian_three_receive_sms_notification);
        checkBoxGuardianThreeActivateApp = findViewById(R.id.check_box_guardian_three_activate_app);
        textInputLayoutGuardianThreeSkypeId = findViewById(R.id.text_input_layout_guardian_three_skype_id);
        editTextGuardianThreeSkypeId = findViewById(R.id.edit_text_guardian_three_skype_id);
        textInputLayoutGuardianThreeRelationship = findViewById(R.id.text_input_layout_guardian_three_relationship);
        editTextGuardianThreeRelationship = findViewById(R.id.edit_text_guardian_three_relationship);

        cardViewGuardianFour = findViewById(R.id.card_view_guardian_four);
        linearLayoutMainGuardianFour = findViewById(R.id.linear_layout_main_guardian_four);
        checkBoxHasGuardianFour = findViewById(R.id.check_box_has_guardian_four);
        linearLayoutGuardianFour = findViewById(R.id.linear_layout_guardian_four);
        linearLayoutGuardianFourImage = findViewById(R.id.linear_layout_guardian_four_image);
        checkBoxGuardianFourHasImage = findViewById(R.id.check_box_guardian_four_has_image);
        relativeLayoutGuardianFourImage = findViewById(R.id.relative_layout_guardian_four_image);
        squareLayoutGuardianFourImage = findViewById(R.id.square_layout_guardian_four_image);
        circleImageViewGuardianFourImage = findViewById(R.id.circle_image_view_guardian_four_image);
        textInputLayoutGuardianFourFirstName = findViewById(R.id.text_input_layout_guardian_four_first_name);
        editTextGuardianFourFirstName = findViewById(R.id.edit_text_guardian_four_first_name);
        textInputLayoutGuardianFourMiddleName = findViewById(R.id.text_input_layout_guardian_four_middle_name);
        editTextGuardianFourMiddleName = findViewById(R.id.edit_text_guardian_four_middle_name);
        textInputLayoutGuardianFourLastName = findViewById(R.id.text_input_layout_guardian_four_last_name);
        editTextGuardianFourLastName = findViewById(R.id.edit_text_guardian_four_last_name);
        textInputLayoutGuardianFourAbb = findViewById(R.id.text_input_layout_guardian_four_abb);
        editTextGuardianFourAbb = findViewById(R.id.edit_text_guardian_four_abb);
        textInputLayoutGuardianFourDateOfBirth = findViewById(R.id.text_input_layout_guardian_four_date_of_birth);
        editTextGuardianFourDateOfBirth = findViewById(R.id.edit_text_guardian_four_date_of_birth);
        textViewGuardianFourSexTag = findViewById(R.id.text_view_guardian_four_sex_tag);
        spinnerGuardianFourSex = findViewById(R.id.spinner_guardian_four_sex);
        customSpinnerGuardianFourSexAdapter = new CustomSpinnerSexAdapter(this, levelGuardianFourSex);
        spinnerGuardianFourSex.setAdapter(customSpinnerGuardianFourSexAdapter);
        textInputLayoutGuardianFourPhoneNumber = findViewById(R.id.text_input_layout_guardian_four_phone_number);
        editTextGuardianFourPhoneNumber = findViewById(R.id.edit_text_guardian_four_phone_number);
        textInputLayoutGuardianFourEmailAddress = findViewById(R.id.text_input_layout_guardian_four_email_address);
        editTextGuardianFourEmailAddress = findViewById(R.id.edit_text_guardian_four_email_address);
        textInputLayoutGuardianFourLocalAddress = findViewById(R.id.text_input_layout_guardian_four_local_address);
        editTextGuardianFourLocalAddress = findViewById(R.id.edit_text_guardian_four_local_address);
        checkBoxGuardianFourCanLeaveFeedback = findViewById(R.id.check_box_guardian_four_can_leave_feedback);
        checkBoxGuardianFourReceiveSmsNotification = findViewById(R.id.check_box_guardian_four_receive_sms_notification);
        checkBoxGuardianFourActivateApp = findViewById(R.id.check_box_guardian_four_activate_app);
        textInputLayoutGuardianFourSkypeId = findViewById(R.id.text_input_layout_guardian_four_skype_id);
        editTextGuardianFourSkypeId = findViewById(R.id.edit_text_guardian_four_skype_id);
        textInputLayoutGuardianFourRelationship = findViewById(R.id.text_input_layout_guardian_four_relationship);
        editTextGuardianFourRelationship = findViewById(R.id.edit_text_guardian_four_relationship);

        cardViewDelete = findViewById(R.id.card_view_delete);
        checkBoxDelete = findViewById(R.id.check_box_delete);

        cardViewCreatedBy = findViewById(R.id.card_view_created_by);
        textViewCreatedByTitle = findViewById(R.id.text_view_created_by_title);
        linearLayoutMainCreatedBy = findViewById(R.id.linear_layout_main_created_by);
        relativeLayoutImageMainCreateBy = findViewById(R.id.relative_layout_image_main_created_by);
        relativeLayoutOuterCircleImageViewCreatedBy = findViewById(R.id.relative_layout_outer_circle_image_view_created_by);
        circleImageViewPicCreatedBy = findViewById(R.id.circle_image_view_pic_created_by);
        relativeLayoutInnerTextViewCreatedBy = findViewById(R.id.relative_layout_inner_text_view_created_by);
        textViewAbbCreatedBy = findViewById(R.id.text_view_abb_created_by);

        textViewCreatedByName = findViewById(R.id.text_view_created_by_name);
        textViewCreatedByDate = findViewById(R.id.text_view_created_by_date);

        textViewCreatedByDateTag = findViewById(R.id.text_view_date_tag);

        fabSend = findViewById(R.id.fab_send);
        fabEdit = findViewById(R.id.fab_edit);
        fabStudentSubjects = findViewById(R.id.fab_student_subjects);
        fabDocuments = findViewById(R.id.fab_documents);

        /*Manage intents here*/
        type = getIntent().getStringExtra("type");
        if (type.equalsIgnoreCase("create")) {
            changesMade = true;
            canEdit = true;
        } else {
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
        }

        setSupportActionBar(toolbar);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false); // Remove default App Title in Appbar
            getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Back Button
            getSupportActionBar().setDisplayShowHomeEnabled(true);
            //final Drawable upArrow = getResources().getDrawable(R.drawable.abc_ic_ab_back_material);
            final Drawable upArrow = ContextCompat.getDrawable(this, R.drawable.back_arrow_home);
            upArrow.setColorFilter(ContextCompat.getColor(this,
                    ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)), PorterDuff.Mode.SRC_ATOP);
            getSupportActionBar().setHomeAsUpIndicator(upArrow);
        }

        toolbar.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        appBarLayout.setBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        coordinatorLayout.setBackground(ContextCompat.getDrawable(this,
                ColorProvider.DrawableRootLayoutBackground(USER_SUB_ACCOUNT_TYPE)));

        textViewActivityTitle.setText(activityTitle);
        textViewActivityTitle.setVisibility(View.VISIBLE);
        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));


        cardViewImage.setCardBackgroundColor(ContextCompat.getColor(this,
                ColorProvider.ColorCardBackground()));
        if (studentHasImage == 0) {
            AnimationHelper.collapse(squareLayoutImage);
            checkBoxHasImage.setChecked(false);
        } else {
            AnimationHelper.expand(squareLayoutImage);
            checkBoxHasImage.setChecked(true);
        }

        checkBoxHasImage.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasImage.setTypeface(mTypefaceSubHeading);
        checkBoxHasImage.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(squareLayoutImage);
                } else {
                    AnimationHelper.collapse(squareLayoutImage);
                }
            }
        });

        circleImageView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageSelectionTypeSquare = 1;
                pickSquareImageFromGallery();
            }
        });


        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textInputLayoutFirstName.setCounterEnabled(true);
        textInputLayoutFirstName.setErrorEnabled(true);
        textInputLayoutFirstName.setCounterMaxLength(150);
        textInputLayoutFirstName.setTypeface(mTypefaceHeading);

        editTextFirstName.setTypeface(mTypefaceSubHeading);
        editTextFirstName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutFirstName.setHint("");
            editTextFirstName.setHint("First name");
            editTextFirstName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextFirstName.setHint("");
            textInputLayoutFirstName.setHint("First name");
        }

        textInputLayoutMiddleName.setCounterEnabled(true);
        textInputLayoutMiddleName.setErrorEnabled(true);
        textInputLayoutMiddleName.setCounterMaxLength(150);
        textInputLayoutMiddleName.setTypeface(mTypefaceHeading);

        editTextMiddleName.setTypeface(mTypefaceSubHeading);
        editTextMiddleName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutMiddleName.setHint("");
            editTextMiddleName.setHint("Middle name");
            editTextMiddleName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextMiddleName.setHint("");
            textInputLayoutMiddleName.setHint("Middle name");
        }

        textInputLayoutLastName.setCounterEnabled(true);
        textInputLayoutLastName.setErrorEnabled(true);
        textInputLayoutLastName.setCounterMaxLength(150);
        textInputLayoutLastName.setTypeface(mTypefaceHeading);

        editTextLastName.setTypeface(mTypefaceSubHeading);
        editTextLastName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutLastName.setHint("");
            editTextLastName.setHint("Last name");
            editTextLastName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextLastName.setHint("");
            textInputLayoutLastName.setHint("Last name");
        }

        textInputLayoutAbb.setCounterEnabled(true);
        textInputLayoutAbb.setErrorEnabled(true);
        textInputLayoutAbb.setCounterMaxLength(3);
        textInputLayoutAbb.setTypeface(mTypefaceHeading);

        editTextAbb.setTypeface(mTypefaceHeading);
        editTextAbb.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAbb.setHint("");
            editTextAbb.setHint("Student abbreviation");
            editTextAbb.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAbb.setHint("");
            textInputLayoutAbb.setHint("Student abbreviation");
        }

        textInputLayoutStudentDateOfBirth.setCounterEnabled(true);
        textInputLayoutStudentDateOfBirth.setErrorEnabled(true);
        textInputLayoutStudentDateOfBirth.setCounterMaxLength(10);
        textInputLayoutStudentDateOfBirth.setTypeface(mTypefaceHeading);

        editTextStudentDateOfBirth.setTypeface(mTypefaceSubHeading);
        editTextStudentDateOfBirth.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutStudentDateOfBirth.setHint("");
            editTextStudentDateOfBirth.setHint("Student date of birth");
            editTextStudentDateOfBirth.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextStudentDateOfBirth.setHint("");
            textInputLayoutStudentDateOfBirth.setHint("Student date of birth");
        }
        editTextStudentDateOfBirth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Current Date
                final Calendar c = Calendar.getInstance();
                int startYear = c.get(Calendar.YEAR);
                int startMonth = c.get(Calendar.MONTH);
                int startDay = c.get(Calendar.DAY_OF_MONTH);

                startYear = 1988;
                DatePickerDialog datePickerDialog = new DatePickerDialog(view.getContext(),
                        new DatePickerDialog.OnDateSetListener() {

                            @Override
                            public void onDateSet(DatePicker view, int year,
                                                  int monthOfYear, int dayOfMonth) {

                                Log.d(TAG, " startDay " + dayOfMonth);
                                Log.d(TAG, " startMonth + 1 " + monthOfYear + 1);
                                Log.d(TAG, " startYear" + year);

                                editTextStudentDateOfBirth.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
                            }
                        }, startYear, startMonth, startDay);
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis() - 1000);
                datePickerDialog.show();
            }
        });

        textViewStudentSexTag.setText("Student sex");
        textViewStudentSexTag.setTypeface(mTypefaceSubHeading);
        textViewStudentSexTag.setTextColor(ContextCompat.getColor(textViewStudentSexTag.getContext(), ColorProvider.ColorSecondaryText()));

        textInputLayoutStudentRegId.setCounterEnabled(true);
        textInputLayoutStudentRegId.setErrorEnabled(true);
        textInputLayoutStudentRegId.setCounterMaxLength(150);
        textInputLayoutStudentRegId.setTypeface(mTypefaceHeading);

        editTextStudentRegId.setTypeface(mTypefaceSubHeading);
        editTextStudentRegId.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutStudentRegId.setHint("");
            editTextStudentRegId.setHint("Student registration id");
            editTextStudentRegId.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextStudentRegId.setHint("");
            textInputLayoutStudentRegId.setHint("Student registration id");
        }

        textInputLayoutPhoneNumber.setCounterEnabled(true);
        textInputLayoutPhoneNumber.setErrorEnabled(true);
        textInputLayoutPhoneNumber.setCounterMaxLength(20);
        textInputLayoutPhoneNumber.setTypeface(mTypefaceHeading);

        editTextPhoneNumber.setTypeface(mTypefaceSubHeading);
        editTextPhoneNumber.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutPhoneNumber.setHint("");
            editTextPhoneNumber.setHint("Phone number");
            editTextPhoneNumber.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextPhoneNumber.setHint("");
            textInputLayoutPhoneNumber.setHint("Phone number");
        }

        textInputLayoutEmailAddress.setCounterEnabled(true);
        textInputLayoutEmailAddress.setErrorEnabled(true);
        textInputLayoutEmailAddress.setCounterMaxLength(150);
        textInputLayoutEmailAddress.setTypeface(mTypefaceHeading);

        editTextEmailAddress.setTypeface(mTypefaceSubHeading);
        editTextEmailAddress.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutEmailAddress.setHint("");
            editTextEmailAddress.setHint("Email address");
            editTextEmailAddress.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextEmailAddress.setHint("");
            textInputLayoutEmailAddress.setHint("Email address");
        }

        textInputLayoutLocalAddress.setCounterEnabled(true);
        textInputLayoutLocalAddress.setErrorEnabled(true);
        textInputLayoutLocalAddress.setCounterMaxLength(500);
        textInputLayoutLocalAddress.setTypeface(mTypefaceHeading);

        editTextLocalAddress.setTypeface(mTypefaceSubHeading);
        editTextLocalAddress.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutLocalAddress.setHint("");
            editTextLocalAddress.setHint("Local address");
            editTextLocalAddress.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextLocalAddress.setHint("");
            textInputLayoutLocalAddress.setHint("Local address");
        }

        textInputLayoutSkypeId.setCounterEnabled(true);
        textInputLayoutSkypeId.setErrorEnabled(true);
        textInputLayoutSkypeId.setCounterMaxLength(250);
        textInputLayoutSkypeId.setTypeface(mTypefaceHeading);

        editTextSkypeId.setTypeface(mTypefaceSubHeading);
        editTextSkypeId.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSkypeId.setHint("");
            editTextSkypeId.setHint("Skype id");
            editTextSkypeId.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextSkypeId.setHint("");
            textInputLayoutSkypeId.setHint("Skype id");
        }

        cardViewSchool.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewSchoolTag.setTypeface(mTypefaceSubHeading);
        textViewSchoolTag.setTextColor(ContextCompat.getColor(textViewSchoolTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewSchoolTitle.setTypeface(mTypefaceHeading);
        textViewSchoolTitle.setTextColor(ContextCompat.getColor(textViewSchoolTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        cardViewCourse.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewCourseTag.setTypeface(mTypefaceSubHeading);
        textViewCourseTag.setTextColor(ContextCompat.getColor(textViewCourseTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewCourseTitle.setTypeface(mTypefaceHeading);
        textViewCourseTitle.setTextColor(ContextCompat.getColor(textViewCourseTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        cardViewCourseYear.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewCourseYearTag.setTypeface(mTypefaceSubHeading);
        textViewCourseYearTag.setTextColor(ContextCompat.getColor(textViewCourseYearTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewCourseYearTitle.setTypeface(mTypefaceHeading);
        textViewCourseYearTitle.setTextColor(ContextCompat.getColor(textViewCourseYearTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        cardViewClass.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewClassTag.setTypeface(mTypefaceSubHeading);
        textViewClassTag.setTextColor(ContextCompat.getColor(textViewClassTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewClassTitle.setTypeface(mTypefaceHeading);
        textViewClassTitle.setTextColor(ContextCompat.getColor(textViewClassTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        buttonSelectClass.setTypeface(mTypefaceHeading);
        buttonSelectClass.setBackgroundColor(ContextCompat.getColor(buttonSelectClass.getContext(), R.color.ColorButtonSelect));
        buttonSelectClass.setTextColor(ContextCompat.getColor(buttonSelectClass.getContext(), R.color.ColorWhite));
        buttonSelectClass.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title", "Select class");
                intent.putExtra("select", "class");
                intent.putExtra("type", "all_school");
                intent.putExtra("id", SCHOOL_ID);
                startActivityForResult(intent, REQUEST_SELECT_CLASS);
            }
        });

        cardViewDivision.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        textViewIsMonitor.setTypeface(mTypefaceHeading);
        textViewIsMonitor.setTextColor(ContextCompat.getColor(textViewIsMonitor.getContext(), ColorProvider.ColorSecondaryText()));

        textViewRollNumber.setTypeface(mTypefaceHeading);
        textViewRollNumber.setTextColor(ContextCompat.getColor(textViewRollNumber.getContext(), ColorProvider.ColorSecondaryText()));

        textViewDivisionTag.setTypeface(mTypefaceSubHeading);
        textViewDivisionTag.setTextColor(ContextCompat.getColor(textViewDivisionTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewDivisionTitle.setTypeface(mTypefaceHeading);
        textViewDivisionTitle.setTextColor(ContextCompat.getColor(textViewDivisionTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        buttonSelectDivision.setTypeface(mTypefaceHeading);
        buttonSelectDivision.setBackgroundColor(ContextCompat.getColor(buttonSelectDivision.getContext(), R.color.ColorButtonSelect));
        buttonSelectDivision.setTextColor(ContextCompat.getColor(buttonSelectDivision.getContext(), R.color.ColorWhite));
        buttonSelectDivision.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(schoolClassSelected){
                    Intent intent = new Intent(v.getContext(), SelectActivity.class);
                    intent.putExtra("activity_title", "Select division");
                    intent.putExtra("select", "division");
                    intent.putExtra("type", "class");
                    intent.putExtra("id", schoolClassId);
                    startActivityForResult(intent, REQUEST_SELECT_DIVISION);
                }else{
                    setSnackbar("Select class before selecting the division", "alert");
                }

            }
        });

        cardViewProfileSettings.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxEnableLocationTracking.setText("Track student location during school hours. This is need for GPS location attendance");
        checkBoxEnableLocationTracking.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxEnableLocationTracking.setTypeface(mTypefaceSubHeading);
        checkBoxEnableLocationTracking.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    enableLocationTrackingDuringSchoolHours = 1;
                } else {
                    enableLocationTrackingDuringSchoolHours = 0;
                }
            }
        });

        checkBoxIsJunior.setText("Student is junior. Basic version of the app will be enabled for student");
        checkBoxIsJunior.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsJunior.setTypeface(mTypefaceSubHeading);
        checkBoxIsJunior.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    isJunior = 1;
                } else {
                    isJunior = 0;
                }
            }
        });

        checkBoxStudentReceiveSmsNotification.setText("Student can receive sms notifications");
        checkBoxStudentReceiveSmsNotification.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxStudentReceiveSmsNotification.setTypeface(mTypefaceSubHeading);
        checkBoxStudentReceiveSmsNotification.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    studentReceiveSmsNotification = 1;
                } else {
                    studentReceiveSmsNotification = 0;
                }
            }
        });

        checkBoxStudentActivateApp.setText("Activate app for student");
        checkBoxStudentActivateApp.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxStudentActivateApp.setTypeface(mTypefaceSubHeading);
        checkBoxStudentActivateApp.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    studentActivateApp = 1;
                } else {
                    studentActivateApp = 0;
                }
            }
        });

        checkBoxStudentCanLeaveFeedback.setText("Student can leave feedback for lectures");
        checkBoxStudentCanLeaveFeedback.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxStudentCanLeaveFeedback.setTypeface(mTypefaceSubHeading);
        checkBoxStudentCanLeaveFeedback.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    studentCanLeaveFeedback = 1;
                } else {
                    studentCanLeaveFeedback = 0;
                }
            }
        });


        cardViewMedicalInformation.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxMedicalInformationIsUploaded.setText("Student medical information is uploaded");
        checkBoxMedicalInformationIsUploaded.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxMedicalInformationIsUploaded.setTypeface(mTypefaceSubHeading);
        checkBoxMedicalInformationIsUploaded.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    studentMedicalInformationIsUploaded = 1;
                    AnimationHelper.expand(linearLayoutMedicalInformation);
                } else {
                    studentMedicalInformationIsUploaded = 0;
                    AnimationHelper.collapse(linearLayoutMedicalInformation);
                }
            }
        });

        textViewBloodGroupTag.setText("Blood group");
        textViewBloodGroupTag.setTypeface(mTypefaceSubHeading);
        textViewBloodGroupTag.setTextColor(ContextCompat.getColor(textViewBloodGroupTag.getContext(), ColorProvider.ColorSecondaryText()));

        textInputLayoutDoctorName.setCounterEnabled(true);
        textInputLayoutDoctorName.setErrorEnabled(true);
        textInputLayoutDoctorName.setCounterMaxLength(150);
        textInputLayoutDoctorName.setTypeface(mTypefaceHeading);

        editTextDoctorName.setTypeface(mTypefaceSubHeading);
        editTextDoctorName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDoctorName.setHint("");
            editTextDoctorName.setHint("School doctor name");
            editTextDoctorName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDoctorName.setHint("");
            textInputLayoutDoctorName.setHint("School doctor name");
        }

        textInputLayoutDoctorPhoneNumber.setCounterEnabled(true);
        textInputLayoutDoctorPhoneNumber.setErrorEnabled(true);
        textInputLayoutDoctorPhoneNumber.setCounterMaxLength(20);
        textInputLayoutDoctorPhoneNumber.setTypeface(mTypefaceHeading);

        editTextDoctorPhoneNumber.setTypeface(mTypefaceSubHeading);
        editTextDoctorPhoneNumber.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDoctorPhoneNumber.setHint("");
            editTextDoctorPhoneNumber.setHint("School doctor phone number");
            editTextDoctorPhoneNumber.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDoctorPhoneNumber.setHint("");
            textInputLayoutDoctorPhoneNumber.setHint("School doctor phone number");
        }

        textInputLayoutAllergies.setCounterEnabled(true);
        textInputLayoutAllergies.setErrorEnabled(true);
        textInputLayoutAllergies.setCounterMaxLength(500);
        textInputLayoutAllergies.setTypeface(mTypefaceHeading);

        editTextAllergies.setTypeface(mTypefaceSubHeading);
        editTextAllergies.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAllergies.setHint("");
            editTextAllergies.setHint("Allergies");
            editTextAllergies.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAllergies.setHint("");
            textInputLayoutAllergies.setHint("Allergies");
        }

        textInputLayoutSpecialNeeds.setCounterEnabled(true);
        textInputLayoutSpecialNeeds.setErrorEnabled(true);
        textInputLayoutSpecialNeeds.setCounterMaxLength(500);
        textInputLayoutSpecialNeeds.setTypeface(mTypefaceHeading);

        editTextSpecialNeeds.setTypeface(mTypefaceSubHeading);
        editTextSpecialNeeds.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSpecialNeeds.setHint("");
            editTextSpecialNeeds.setHint("Special needs");
            editTextSpecialNeeds.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextSpecialNeeds.setHint("");
            textInputLayoutSpecialNeeds.setHint("Special needs");
        }


        cardViewGuardianOne.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        checkBoxHasGuardianOne.setText("Has guardian one");
        checkBoxHasGuardianOne.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasGuardianOne.setTypeface(mTypefaceSubHeading);
        checkBoxHasGuardianOne.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasGuardianOne = 1;
                    AnimationHelper.expand(linearLayoutGuardianOne);
                } else {
                    hasGuardianOne = 0;
                    AnimationHelper.collapse(linearLayoutGuardianOne);
                }
            }
        });

        checkBoxGuardianOneHasImage.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxGuardianOneHasImage.setTypeface(mTypefaceSubHeading);
        checkBoxGuardianOneHasImage.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(squareLayoutGuardianOneImage);
                } else {
                    AnimationHelper.collapse(squareLayoutGuardianOneImage);
                }
            }
        });

        circleImageViewGuardianOneImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageSelectionTypeSquare = 2;
                pickGuardianOneSquareImageFromGallery();
            }
        });

        textInputLayoutGuardianOneFirstName.setCounterEnabled(true);
        textInputLayoutGuardianOneFirstName.setErrorEnabled(true);
        textInputLayoutGuardianOneFirstName.setCounterMaxLength(150);
        textInputLayoutGuardianOneFirstName.setTypeface(mTypefaceHeading);

        editTextGuardianOneFirstName.setTypeface(mTypefaceSubHeading);
        editTextGuardianOneFirstName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianOneFirstName.setHint("");
            editTextGuardianOneFirstName.setHint("Guardian one first name");
            editTextGuardianOneFirstName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianOneFirstName.setHint("");
            textInputLayoutGuardianOneFirstName.setHint("Guardian one first name");
        }

        textInputLayoutGuardianOneMiddleName.setCounterEnabled(true);
        textInputLayoutGuardianOneMiddleName.setErrorEnabled(true);
        textInputLayoutGuardianOneMiddleName.setCounterMaxLength(150);
        textInputLayoutGuardianOneMiddleName.setTypeface(mTypefaceHeading);

        editTextGuardianOneMiddleName.setTypeface(mTypefaceSubHeading);
        editTextGuardianOneMiddleName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianOneMiddleName.setHint("");
            editTextGuardianOneMiddleName.setHint("Guardian one middle name");
            editTextGuardianOneMiddleName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianOneMiddleName.setHint("");
            textInputLayoutGuardianOneMiddleName.setHint("Guardian one middle name");
        }

        textInputLayoutGuardianOneLastName.setCounterEnabled(true);
        textInputLayoutGuardianOneLastName.setErrorEnabled(true);
        textInputLayoutGuardianOneLastName.setCounterMaxLength(150);
        textInputLayoutGuardianOneLastName.setTypeface(mTypefaceHeading);

        editTextGuardianOneLastName.setTypeface(mTypefaceSubHeading);
        editTextGuardianOneLastName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianOneLastName.setHint("");
            editTextGuardianOneLastName.setHint("Guardian one last name");
            editTextGuardianOneLastName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianOneLastName.setHint("");
            textInputLayoutGuardianOneLastName.setHint("Guardian one last name");
        }

        textInputLayoutGuardianOneAbb.setCounterEnabled(true);
        textInputLayoutGuardianOneAbb.setErrorEnabled(true);
        textInputLayoutGuardianOneAbb.setCounterMaxLength(3);
        textInputLayoutGuardianOneAbb.setTypeface(mTypefaceHeading);

        editTextGuardianOneAbb.setTypeface(mTypefaceHeading);
        editTextGuardianOneAbb.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianOneAbb.setHint("");
            editTextGuardianOneAbb.setHint("Guardian one abbreviation");
            editTextGuardianOneAbb.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianOneAbb.setHint("");
            textInputLayoutGuardianOneAbb.setHint("Guardian one abbreviation");
        }

        textInputLayoutGuardianOneDateOfBirth.setCounterEnabled(true);
        textInputLayoutGuardianOneDateOfBirth.setErrorEnabled(true);
        textInputLayoutGuardianOneDateOfBirth.setCounterMaxLength(10);
        textInputLayoutGuardianOneDateOfBirth.setTypeface(mTypefaceHeading);

        editTextGuardianOneDateOfBirth.setTypeface(mTypefaceSubHeading);
        editTextGuardianOneDateOfBirth.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianOneDateOfBirth.setHint("");
            editTextGuardianOneDateOfBirth.setHint("Guardian one date of birth");
            editTextGuardianOneDateOfBirth.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianOneDateOfBirth.setHint("");
            textInputLayoutGuardianOneDateOfBirth.setHint("Guardian one date of birth");
        }
        editTextGuardianOneDateOfBirth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Current Date
                final Calendar c = Calendar.getInstance();
                int startYear = c.get(Calendar.YEAR);
                int startMonth = c.get(Calendar.MONTH);
                int startDay = c.get(Calendar.DAY_OF_MONTH);

                startYear = 1988;


                DatePickerDialog datePickerDialog = new DatePickerDialog(view.getContext(),
                        new DatePickerDialog.OnDateSetListener() {

                            @Override
                            public void onDateSet(DatePicker view, int year,
                                                  int monthOfYear, int dayOfMonth) {

                                Log.d(TAG, " startDay " + dayOfMonth);
                                Log.d(TAG, " startMonth + 1 " + monthOfYear + 1);
                                Log.d(TAG, " startYear" + year);

                                editTextGuardianOneDateOfBirth.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
                            }
                        }, startYear, startMonth, startDay);
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis() - 1000);
                datePickerDialog.show();
            }
        });

        textViewGuardianOneSexTag.setText("Guardian one sex");
        textViewGuardianOneSexTag.setTypeface(mTypefaceSubHeading);
        textViewGuardianOneSexTag.setTextColor(ContextCompat.getColor(textViewGuardianOneSexTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textInputLayoutGuardianOnePhoneNumber.setCounterEnabled(true);
        textInputLayoutGuardianOnePhoneNumber.setErrorEnabled(true);
        textInputLayoutGuardianOnePhoneNumber.setCounterMaxLength(20);
        textInputLayoutGuardianOnePhoneNumber.setTypeface(mTypefaceHeading);

        editTextGuardianOnePhoneNumber.setTypeface(mTypefaceSubHeading);
        editTextGuardianOnePhoneNumber.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianOnePhoneNumber.setHint("");
            editTextGuardianOnePhoneNumber.setHint("Guardian one phone number");
            editTextGuardianOnePhoneNumber.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianOnePhoneNumber.setHint("");
            textInputLayoutGuardianOnePhoneNumber.setHint("Guardian one phone number");
        }

        textInputLayoutGuardianOneEmailAddress.setCounterEnabled(true);
        textInputLayoutGuardianOneEmailAddress.setErrorEnabled(true);
        textInputLayoutGuardianOneEmailAddress.setCounterMaxLength(150);
        textInputLayoutGuardianOneEmailAddress.setTypeface(mTypefaceHeading);

        editTextGuardianOneEmailAddress.setTypeface(mTypefaceSubHeading);
        editTextGuardianOneEmailAddress.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianOneEmailAddress.setHint("");
            editTextGuardianOneEmailAddress.setHint("Guardian one email address");
            editTextGuardianOneEmailAddress.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianOneEmailAddress.setHint("");
            textInputLayoutGuardianOneEmailAddress.setHint("Guardian one email address");
        }

        textInputLayoutGuardianOneSkypeId.setCounterEnabled(true);
        textInputLayoutGuardianOneSkypeId.setErrorEnabled(true);
        textInputLayoutGuardianOneSkypeId.setCounterMaxLength(250);
        textInputLayoutGuardianOneSkypeId.setTypeface(mTypefaceHeading);

        editTextGuardianOneSkypeId.setTypeface(mTypefaceSubHeading);
        editTextGuardianOneSkypeId.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianOneSkypeId.setHint("");
            editTextGuardianOneSkypeId.setHint("Guardian one skype id");
            editTextGuardianOneSkypeId.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianOneSkypeId.setHint("");
            textInputLayoutGuardianOneSkypeId.setHint("Guardian one skype id");
        }

        textInputLayoutGuardianOneRelationship.setCounterEnabled(true);
        textInputLayoutGuardianOneRelationship.setErrorEnabled(true);
        textInputLayoutGuardianOneRelationship.setCounterMaxLength(50);
        textInputLayoutGuardianOneRelationship.setTypeface(mTypefaceHeading);

        editTextGuardianOneRelationship.setTypeface(mTypefaceSubHeading);
        editTextGuardianOneRelationship.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianOneRelationship.setHint("");
            editTextGuardianOneRelationship.setHint("Guardian one relationship");
            editTextGuardianOneRelationship.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianOneRelationship.setHint("");
            textInputLayoutGuardianOneRelationship.setHint("Guardian one relationship");
        }

        textInputLayoutGuardianOneLocalAddress.setCounterEnabled(true);
        textInputLayoutGuardianOneLocalAddress.setErrorEnabled(true);
        textInputLayoutGuardianOneLocalAddress.setCounterMaxLength(500);
        textInputLayoutGuardianOneLocalAddress.setTypeface(mTypefaceHeading);

        editTextGuardianOneLocalAddress.setTypeface(mTypefaceSubHeading);
        editTextGuardianOneLocalAddress.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianOneLocalAddress.setHint("");
            editTextGuardianOneLocalAddress.setHint("Guardian one local address");
            editTextGuardianOneLocalAddress.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianOneLocalAddress.setHint("");
            textInputLayoutGuardianOneLocalAddress.setHint("Guardian one local address");
        }

        checkBoxGuardianOneReceiveSmsNotification.setText("Guardian one can receive sms notifications");
        checkBoxGuardianOneReceiveSmsNotification.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxGuardianOneReceiveSmsNotification.setTypeface(mTypefaceSubHeading);
        checkBoxGuardianOneReceiveSmsNotification.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    guardianOneReceiveSmsNotification = 1;
                } else {
                    guardianOneReceiveSmsNotification = 0;
                }
            }
        });

        checkBoxGuardianOneActivateApp.setText("Activate app for guardian one");
        checkBoxGuardianOneActivateApp.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxGuardianOneActivateApp.setTypeface(mTypefaceSubHeading);
        checkBoxGuardianOneActivateApp.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    guardianOneActivateApp = 1;
                } else {
                    guardianOneActivateApp = 0;
                }
            }
        });

        checkBoxGuardianOneCanLeaveFeedback.setText("Guardian one can leave feedback for lectures");
        checkBoxGuardianOneCanLeaveFeedback.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxGuardianOneCanLeaveFeedback.setTypeface(mTypefaceSubHeading);
        checkBoxGuardianOneCanLeaveFeedback.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    guardianOneCanLeaveFeedback = 1;
                } else {
                    guardianOneCanLeaveFeedback = 0;
                }
            }
        });


        cardViewGuardianTwo.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        checkBoxHasGuardianTwo.setText("Has guardian two");
        checkBoxHasGuardianTwo.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasGuardianTwo.setTypeface(mTypefaceSubHeading);
        checkBoxHasGuardianTwo.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasGuardianTwo = 1;
                    AnimationHelper.expand(linearLayoutGuardianTwo);
                } else {
                    hasGuardianTwo = 0;
                    AnimationHelper.collapse(linearLayoutGuardianTwo);
                }
            }
        });

        checkBoxGuardianTwoHasImage.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxGuardianTwoHasImage.setTypeface(mTypefaceSubHeading);
        checkBoxGuardianTwoHasImage.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(squareLayoutGuardianTwoImage);
                } else {
                    AnimationHelper.collapse(squareLayoutGuardianTwoImage);
                }
            }
        });

        circleImageViewGuardianTwoImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageSelectionTypeSquare = 3;
                pickGuardianTwoSquareImageFromGallery();
            }
        });

        textInputLayoutGuardianTwoFirstName.setCounterEnabled(true);
        textInputLayoutGuardianTwoFirstName.setErrorEnabled(true);
        textInputLayoutGuardianTwoFirstName.setCounterMaxLength(150);
        textInputLayoutGuardianTwoFirstName.setTypeface(mTypefaceHeading);

        editTextGuardianTwoFirstName.setTypeface(mTypefaceSubHeading);
        editTextGuardianTwoFirstName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianTwoFirstName.setHint("");
            editTextGuardianTwoFirstName.setHint("Guardian two first name");
            editTextGuardianTwoFirstName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianTwoFirstName.setHint("");
            textInputLayoutGuardianTwoFirstName.setHint("Guardian two first name");
        }

        textInputLayoutGuardianTwoMiddleName.setCounterEnabled(true);
        textInputLayoutGuardianTwoMiddleName.setErrorEnabled(true);
        textInputLayoutGuardianTwoMiddleName.setCounterMaxLength(150);
        textInputLayoutGuardianTwoMiddleName.setTypeface(mTypefaceHeading);

        editTextGuardianTwoMiddleName.setTypeface(mTypefaceSubHeading);
        editTextGuardianTwoMiddleName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianTwoMiddleName.setHint("");
            editTextGuardianTwoMiddleName.setHint("Guardian two middle name");
            editTextGuardianTwoMiddleName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianTwoMiddleName.setHint("");
            textInputLayoutGuardianTwoMiddleName.setHint("Guardian two middle name");
        }

        textInputLayoutGuardianTwoLastName.setCounterEnabled(true);
        textInputLayoutGuardianTwoLastName.setErrorEnabled(true);
        textInputLayoutGuardianTwoLastName.setCounterMaxLength(150);
        textInputLayoutGuardianTwoLastName.setTypeface(mTypefaceHeading);

        editTextGuardianTwoLastName.setTypeface(mTypefaceSubHeading);
        editTextGuardianTwoLastName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianTwoLastName.setHint("");
            editTextGuardianTwoLastName.setHint("Guardian two last name");
            editTextGuardianTwoLastName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianTwoLastName.setHint("");
            textInputLayoutGuardianTwoLastName.setHint("Guardian two last name");
        }

        textInputLayoutGuardianTwoAbb.setCounterEnabled(true);
        textInputLayoutGuardianTwoAbb.setErrorEnabled(true);
        textInputLayoutGuardianTwoAbb.setCounterMaxLength(3);
        textInputLayoutGuardianTwoAbb.setTypeface(mTypefaceHeading);

        editTextGuardianTwoAbb.setTypeface(mTypefaceHeading);
        editTextGuardianTwoAbb.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianTwoAbb.setHint("");
            editTextGuardianTwoAbb.setHint("Guardian two abbreviation");
            editTextGuardianTwoAbb.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianTwoAbb.setHint("");
            textInputLayoutGuardianTwoAbb.setHint("Guardian two abbreviation");
        }

        textInputLayoutGuardianTwoDateOfBirth.setCounterEnabled(true);
        textInputLayoutGuardianTwoDateOfBirth.setErrorEnabled(true);
        textInputLayoutGuardianTwoDateOfBirth.setCounterMaxLength(10);
        textInputLayoutGuardianTwoDateOfBirth.setTypeface(mTypefaceHeading);

        editTextGuardianTwoDateOfBirth.setTypeface(mTypefaceSubHeading);
        editTextGuardianTwoDateOfBirth.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianTwoDateOfBirth.setHint("");
            editTextGuardianTwoDateOfBirth.setHint("Guardian two date of birth");
            editTextGuardianTwoDateOfBirth.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianTwoDateOfBirth.setHint("");
            textInputLayoutGuardianTwoDateOfBirth.setHint("Guardian two date of birth");
        }
        editTextGuardianTwoDateOfBirth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Current Date
                final Calendar c = Calendar.getInstance();
                int startYear = c.get(Calendar.YEAR);
                int startMonth = c.get(Calendar.MONTH);
                int startDay = c.get(Calendar.DAY_OF_MONTH);
                startYear = 1988;

                DatePickerDialog datePickerDialog = new DatePickerDialog(view.getContext(),
                        new DatePickerDialog.OnDateSetListener() {

                            @Override
                            public void onDateSet(DatePicker view, int year,
                                                  int monthOfYear, int dayOfMonth) {

                                Log.d(TAG, " startDay " + dayOfMonth);
                                Log.d(TAG, " startMonth + 1 " + monthOfYear + 1);
                                Log.d(TAG, " startYear" + year);

                                editTextGuardianTwoDateOfBirth.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
                            }
                        }, startYear, startMonth, startDay);
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis() - 1000);
                datePickerDialog.show();
            }
        });

        textViewGuardianTwoSexTag.setText("Guardian two sex");
        textViewGuardianTwoSexTag.setTypeface(mTypefaceSubHeading);
        textViewGuardianTwoSexTag.setTextColor(ContextCompat.getColor(textViewGuardianTwoSexTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textInputLayoutGuardianTwoPhoneNumber.setCounterEnabled(true);
        textInputLayoutGuardianTwoPhoneNumber.setErrorEnabled(true);
        textInputLayoutGuardianTwoPhoneNumber.setCounterMaxLength(20);
        textInputLayoutGuardianTwoPhoneNumber.setTypeface(mTypefaceHeading);

        editTextGuardianTwoPhoneNumber.setTypeface(mTypefaceSubHeading);
        editTextGuardianTwoPhoneNumber.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianTwoPhoneNumber.setHint("");
            editTextGuardianTwoPhoneNumber.setHint("Guardian two phone number");
            editTextGuardianTwoPhoneNumber.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianTwoPhoneNumber.setHint("");
            textInputLayoutGuardianTwoPhoneNumber.setHint("Guardian two phone number");
        }

        textInputLayoutGuardianTwoEmailAddress.setCounterEnabled(true);
        textInputLayoutGuardianTwoEmailAddress.setErrorEnabled(true);
        textInputLayoutGuardianTwoEmailAddress.setCounterMaxLength(150);
        textInputLayoutGuardianTwoEmailAddress.setTypeface(mTypefaceHeading);

        editTextGuardianTwoEmailAddress.setTypeface(mTypefaceSubHeading);
        editTextGuardianTwoEmailAddress.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianTwoEmailAddress.setHint("");
            editTextGuardianTwoEmailAddress.setHint("Guardian two email address");
            editTextGuardianTwoEmailAddress.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianTwoEmailAddress.setHint("");
            textInputLayoutGuardianTwoEmailAddress.setHint("Guardian two email address");
        }

        textInputLayoutGuardianTwoLocalAddress.setCounterEnabled(true);
        textInputLayoutGuardianTwoLocalAddress.setErrorEnabled(true);
        textInputLayoutGuardianTwoLocalAddress.setCounterMaxLength(500);
        textInputLayoutGuardianTwoLocalAddress.setTypeface(mTypefaceHeading);

        editTextGuardianTwoLocalAddress.setTypeface(mTypefaceSubHeading);
        editTextGuardianTwoLocalAddress.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianTwoLocalAddress.setHint("");
            editTextGuardianTwoLocalAddress.setHint("Guardian two local address");
            editTextGuardianTwoLocalAddress.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianTwoLocalAddress.setHint("");
            textInputLayoutGuardianTwoLocalAddress.setHint("Guardian two local address");
        }

        textInputLayoutGuardianTwoSkypeId.setCounterEnabled(true);
        textInputLayoutGuardianTwoSkypeId.setErrorEnabled(true);
        textInputLayoutGuardianTwoSkypeId.setCounterMaxLength(250);
        textInputLayoutGuardianTwoSkypeId.setTypeface(mTypefaceHeading);

        editTextGuardianTwoSkypeId.setTypeface(mTypefaceSubHeading);
        editTextGuardianTwoSkypeId.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianTwoSkypeId.setHint("");
            editTextGuardianTwoSkypeId.setHint("Guardian two skype id");
            editTextGuardianTwoSkypeId.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianTwoSkypeId.setHint("");
            textInputLayoutGuardianTwoSkypeId.setHint("Guardian two skype id");
        }

        textInputLayoutGuardianTwoRelationship.setCounterEnabled(true);
        textInputLayoutGuardianTwoRelationship.setErrorEnabled(true);
        textInputLayoutGuardianTwoRelationship.setCounterMaxLength(50);
        textInputLayoutGuardianTwoRelationship.setTypeface(mTypefaceHeading);

        editTextGuardianTwoRelationship.setTypeface(mTypefaceSubHeading);
        editTextGuardianTwoRelationship.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianTwoRelationship.setHint("");
            editTextGuardianTwoRelationship.setHint("Guardian two relationship");
            editTextGuardianTwoRelationship.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianTwoRelationship.setHint("");
            textInputLayoutGuardianTwoRelationship.setHint("Guardian two relationship");
        }

        checkBoxGuardianTwoReceiveSmsNotification.setText("Guardian two can receive sms notifications");
        checkBoxGuardianTwoReceiveSmsNotification.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxGuardianTwoReceiveSmsNotification.setTypeface(mTypefaceSubHeading);
        checkBoxGuardianTwoReceiveSmsNotification.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    guardianTwoReceiveSmsNotification = 1;
                } else {
                    guardianTwoReceiveSmsNotification = 0;
                }
            }
        });

        checkBoxGuardianTwoActivateApp.setText("Activate app for guardian one");
        checkBoxGuardianTwoActivateApp.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxGuardianTwoActivateApp.setTypeface(mTypefaceSubHeading);
        checkBoxGuardianTwoActivateApp.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    guardianTwoActivateApp = 1;
                } else {
                    guardianTwoActivateApp = 0;
                }
            }
        });

        checkBoxGuardianTwoCanLeaveFeedback.setText("Guardian two can leave feedback for lectures");
        checkBoxGuardianTwoCanLeaveFeedback.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxGuardianTwoCanLeaveFeedback.setTypeface(mTypefaceSubHeading);
        checkBoxGuardianTwoCanLeaveFeedback.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    guardianTwoCanLeaveFeedback = 1;
                } else {
                    guardianTwoCanLeaveFeedback = 0;
                }
            }
        });


        cardViewGuardianThree.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        checkBoxHasGuardianThree.setText("Has guardian three");
        checkBoxHasGuardianThree.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasGuardianThree.setTypeface(mTypefaceSubHeading);
        checkBoxHasGuardianThree.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasGuardianThree = 1;
                    AnimationHelper.expand(linearLayoutGuardianThree);
                } else {
                    hasGuardianThree = 0;
                    AnimationHelper.collapse(linearLayoutGuardianThree);
                }
            }
        });

        checkBoxGuardianThreeHasImage.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxGuardianThreeHasImage.setTypeface(mTypefaceSubHeading);
        checkBoxGuardianThreeHasImage.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(squareLayoutGuardianThreeImage);
                } else {
                    AnimationHelper.collapse(squareLayoutGuardianThreeImage);
                }
            }
        });

        circleImageViewGuardianThreeImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageSelectionTypeSquare = 4;
                pickGuardianThreeSquareImageFromGallery();
            }
        });

        textInputLayoutGuardianThreeFirstName.setCounterEnabled(true);
        textInputLayoutGuardianThreeFirstName.setErrorEnabled(true);
        textInputLayoutGuardianThreeFirstName.setCounterMaxLength(150);
        textInputLayoutGuardianThreeFirstName.setTypeface(mTypefaceHeading);

        editTextGuardianThreeFirstName.setTypeface(mTypefaceSubHeading);
        editTextGuardianThreeFirstName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianThreeFirstName.setHint("");
            editTextGuardianThreeFirstName.setHint("Guardian three first name");
            editTextGuardianThreeFirstName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianThreeFirstName.setHint("");
            textInputLayoutGuardianThreeFirstName.setHint("Guardian three first name");
        }

        textInputLayoutGuardianThreeMiddleName.setCounterEnabled(true);
        textInputLayoutGuardianThreeMiddleName.setErrorEnabled(true);
        textInputLayoutGuardianThreeMiddleName.setCounterMaxLength(150);
        textInputLayoutGuardianThreeMiddleName.setTypeface(mTypefaceHeading);

        editTextGuardianThreeMiddleName.setTypeface(mTypefaceSubHeading);
        editTextGuardianThreeMiddleName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianThreeMiddleName.setHint("");
            editTextGuardianThreeMiddleName.setHint("Guardian three middle name");
            editTextGuardianThreeMiddleName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianThreeMiddleName.setHint("");
            textInputLayoutGuardianThreeMiddleName.setHint("Guardian three middle name");
        }

        textInputLayoutGuardianThreeLastName.setCounterEnabled(true);
        textInputLayoutGuardianThreeLastName.setErrorEnabled(true);
        textInputLayoutGuardianThreeLastName.setCounterMaxLength(150);
        textInputLayoutGuardianThreeLastName.setTypeface(mTypefaceHeading);

        editTextGuardianThreeLastName.setTypeface(mTypefaceSubHeading);
        editTextGuardianThreeLastName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianThreeLastName.setHint("");
            editTextGuardianThreeLastName.setHint("Guardian three last name");
            editTextGuardianThreeLastName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianThreeLastName.setHint("");
            textInputLayoutGuardianThreeLastName.setHint("Guardian three last name");
        }

        textInputLayoutGuardianThreeAbb.setCounterEnabled(true);
        textInputLayoutGuardianThreeAbb.setErrorEnabled(true);
        textInputLayoutGuardianThreeAbb.setCounterMaxLength(3);
        textInputLayoutGuardianThreeAbb.setTypeface(mTypefaceHeading);

        editTextGuardianThreeAbb.setTypeface(mTypefaceHeading);
        editTextGuardianThreeAbb.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianThreeAbb.setHint("");
            editTextGuardianThreeAbb.setHint("Guardian three abbreviation");
            editTextGuardianThreeAbb.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianThreeAbb.setHint("");
            textInputLayoutGuardianThreeAbb.setHint("Guardian three abbreviation");
        }

        textInputLayoutGuardianThreeDateOfBirth.setCounterEnabled(true);
        textInputLayoutGuardianThreeDateOfBirth.setErrorEnabled(true);
        textInputLayoutGuardianThreeDateOfBirth.setCounterMaxLength(10);
        textInputLayoutGuardianThreeDateOfBirth.setTypeface(mTypefaceHeading);

        editTextGuardianThreeDateOfBirth.setTypeface(mTypefaceSubHeading);
        editTextGuardianThreeDateOfBirth.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianThreeDateOfBirth.setHint("");
            editTextGuardianThreeDateOfBirth.setHint("Guardian three date of birth");
            editTextGuardianThreeDateOfBirth.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianThreeDateOfBirth.setHint("");
            textInputLayoutGuardianThreeDateOfBirth.setHint("Guardian three date of birth");
        }
        editTextGuardianThreeDateOfBirth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Current Date
                final Calendar c = Calendar.getInstance();
                int startYear = c.get(Calendar.YEAR);
                int startMonth = c.get(Calendar.MONTH);
                int startDay = c.get(Calendar.DAY_OF_MONTH);

                startYear = 1988;
                DatePickerDialog datePickerDialog = new DatePickerDialog(view.getContext(),
                        new DatePickerDialog.OnDateSetListener() {

                            @Override
                            public void onDateSet(DatePicker view, int year,
                                                  int monthOfYear, int dayOfMonth) {

                                Log.d(TAG, " startDay " + dayOfMonth);
                                Log.d(TAG, " startMonth + 1 " + monthOfYear + 1);
                                Log.d(TAG, " startYear" + year);

                                editTextGuardianThreeDateOfBirth.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
                            }
                        }, startYear, startMonth, startDay);
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis() - 1000);
                datePickerDialog.show();
            }
        });

        textViewGuardianThreeSexTag.setText("Guardian three sex");
        textViewGuardianThreeSexTag.setTypeface(mTypefaceSubHeading);
        textViewGuardianThreeSexTag.setTextColor(ContextCompat.getColor(textViewGuardianThreeSexTag.getContext(), ColorProvider.ColorSecondaryText()));

        textInputLayoutGuardianThreePhoneNumber.setCounterEnabled(true);
        textInputLayoutGuardianThreePhoneNumber.setErrorEnabled(true);
        textInputLayoutGuardianThreePhoneNumber.setCounterMaxLength(20);
        textInputLayoutGuardianThreePhoneNumber.setTypeface(mTypefaceHeading);

        editTextGuardianThreePhoneNumber.setTypeface(mTypefaceSubHeading);
        editTextGuardianThreePhoneNumber.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianThreePhoneNumber.setHint("");
            editTextGuardianThreePhoneNumber.setHint("Guardian three phone number");
            editTextGuardianThreePhoneNumber.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianThreePhoneNumber.setHint("");
            textInputLayoutGuardianThreePhoneNumber.setHint("Guardian three phone number");
        }

        textInputLayoutGuardianThreeEmailAddress.setCounterEnabled(true);
        textInputLayoutGuardianThreeEmailAddress.setErrorEnabled(true);
        textInputLayoutGuardianThreeEmailAddress.setCounterMaxLength(150);
        textInputLayoutGuardianThreeEmailAddress.setTypeface(mTypefaceHeading);

        editTextGuardianThreeEmailAddress.setTypeface(mTypefaceSubHeading);
        editTextGuardianThreeEmailAddress.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianThreeEmailAddress.setHint("");
            editTextGuardianThreeEmailAddress.setHint("Guardian three email address");
            editTextGuardianThreeEmailAddress.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianThreeEmailAddress.setHint("");
            textInputLayoutGuardianThreeEmailAddress.setHint("Guardian three email address");
        }

        textInputLayoutGuardianThreeSkypeId.setCounterEnabled(true);
        textInputLayoutGuardianThreeSkypeId.setErrorEnabled(true);
        textInputLayoutGuardianThreeSkypeId.setCounterMaxLength(250);
        textInputLayoutGuardianThreeSkypeId.setTypeface(mTypefaceHeading);

        editTextGuardianThreeSkypeId.setTypeface(mTypefaceSubHeading);
        editTextGuardianThreeSkypeId.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianThreeSkypeId.setHint("");
            editTextGuardianThreeSkypeId.setHint("Guardian three skype id");
            editTextGuardianThreeSkypeId.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianThreeSkypeId.setHint("");
            textInputLayoutGuardianThreeSkypeId.setHint("Guardian three skype id");
        }

        textInputLayoutGuardianThreeRelationship.setCounterEnabled(true);
        textInputLayoutGuardianThreeRelationship.setErrorEnabled(true);
        textInputLayoutGuardianThreeRelationship.setCounterMaxLength(50);
        textInputLayoutGuardianThreeRelationship.setTypeface(mTypefaceHeading);

        editTextGuardianThreeRelationship.setTypeface(mTypefaceSubHeading);
        editTextGuardianThreeRelationship.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianThreeRelationship.setHint("");
            editTextGuardianThreeRelationship.setHint("Guardian three relationship");
            editTextGuardianThreeRelationship.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianThreeRelationship.setHint("");
            textInputLayoutGuardianThreeRelationship.setHint("Guardian three relationship");
        }

        textInputLayoutGuardianThreeLocalAddress.setCounterEnabled(true);
        textInputLayoutGuardianThreeLocalAddress.setErrorEnabled(true);
        textInputLayoutGuardianThreeLocalAddress.setCounterMaxLength(500);
        textInputLayoutGuardianThreeLocalAddress.setTypeface(mTypefaceHeading);

        editTextGuardianThreeLocalAddress.setTypeface(mTypefaceSubHeading);
        editTextGuardianThreeLocalAddress.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianThreeLocalAddress.setHint("");
            editTextGuardianThreeLocalAddress.setHint("Guardian three local address");
            editTextGuardianThreeLocalAddress.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianThreeLocalAddress.setHint("");
            textInputLayoutGuardianThreeLocalAddress.setHint("Guardian three local address");
        }

        checkBoxGuardianThreeReceiveSmsNotification.setText("Guardian three can receive sms notifications");
        checkBoxGuardianThreeReceiveSmsNotification.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxGuardianThreeReceiveSmsNotification.setTypeface(mTypefaceSubHeading);
        checkBoxGuardianThreeReceiveSmsNotification.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    guardianThreeReceiveSmsNotification = 1;
                } else {
                    guardianThreeReceiveSmsNotification = 0;
                }
            }
        });

        checkBoxGuardianThreeActivateApp.setText("Activate app for guardian one");
        checkBoxGuardianThreeActivateApp.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxGuardianThreeActivateApp.setTypeface(mTypefaceSubHeading);
        checkBoxGuardianThreeActivateApp.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    guardianThreeActivateApp = 1;
                } else {
                    guardianThreeActivateApp = 0;
                }
            }
        });

        checkBoxGuardianThreeCanLeaveFeedback.setText("Guardian three can leave feedback for lectures");
        checkBoxGuardianThreeCanLeaveFeedback.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxGuardianThreeCanLeaveFeedback.setTypeface(mTypefaceSubHeading);
        checkBoxGuardianThreeCanLeaveFeedback.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    guardianThreeCanLeaveFeedback = 1;
                } else {
                    guardianThreeCanLeaveFeedback = 0;
                }
            }
        });


        cardViewGuardianFour.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        checkBoxHasGuardianFour.setText("Has guardian four");
        checkBoxHasGuardianFour.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasGuardianFour.setTypeface(mTypefaceSubHeading);
        checkBoxHasGuardianFour.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasGuardianFour = 1;
                    AnimationHelper.expand(linearLayoutGuardianFour);
                } else {
                    hasGuardianFour = 0;
                    AnimationHelper.collapse(linearLayoutGuardianFour);
                }
            }
        });

        checkBoxGuardianFourHasImage.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxGuardianFourHasImage.setTypeface(mTypefaceSubHeading);
        checkBoxGuardianFourHasImage.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(squareLayoutGuardianFourImage);
                } else {
                    AnimationHelper.collapse(squareLayoutGuardianFourImage);
                }
            }
        });

        circleImageViewGuardianFourImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageSelectionTypeSquare = 5;
                pickGuardianFourSquareImageFromGallery();
            }
        });

        textInputLayoutGuardianFourFirstName.setCounterEnabled(true);
        textInputLayoutGuardianFourFirstName.setErrorEnabled(true);
        textInputLayoutGuardianFourFirstName.setCounterMaxLength(150);
        textInputLayoutGuardianFourFirstName.setTypeface(mTypefaceHeading);

        editTextGuardianFourFirstName.setTypeface(mTypefaceSubHeading);
        editTextGuardianFourFirstName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianFourFirstName.setHint("");
            editTextGuardianFourFirstName.setHint("Guardian four first name");
            editTextGuardianFourFirstName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianFourFirstName.setHint("");
            textInputLayoutGuardianFourFirstName.setHint("Guardian four first name");
        }

        textInputLayoutGuardianFourMiddleName.setCounterEnabled(true);
        textInputLayoutGuardianFourMiddleName.setErrorEnabled(true);
        textInputLayoutGuardianFourMiddleName.setCounterMaxLength(150);
        textInputLayoutGuardianFourMiddleName.setTypeface(mTypefaceHeading);

        editTextGuardianFourMiddleName.setTypeface(mTypefaceSubHeading);
        editTextGuardianFourMiddleName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianFourMiddleName.setHint("");
            editTextGuardianFourMiddleName.setHint("Guardian four middle name");
            editTextGuardianFourMiddleName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianFourMiddleName.setHint("");
            textInputLayoutGuardianFourMiddleName.setHint("Guardian four middle name");
        }

        textInputLayoutGuardianFourLastName.setCounterEnabled(true);
        textInputLayoutGuardianFourLastName.setErrorEnabled(true);
        textInputLayoutGuardianFourLastName.setCounterMaxLength(150);
        textInputLayoutGuardianFourLastName.setTypeface(mTypefaceHeading);

        editTextGuardianFourLastName.setTypeface(mTypefaceSubHeading);
        editTextGuardianFourLastName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianFourLastName.setHint("");
            editTextGuardianFourLastName.setHint("Guardian four last name");
            editTextGuardianFourLastName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianFourLastName.setHint("");
            textInputLayoutGuardianFourLastName.setHint("Guardian four last name");
        }

        textInputLayoutGuardianFourAbb.setCounterEnabled(true);
        textInputLayoutGuardianFourAbb.setErrorEnabled(true);
        textInputLayoutGuardianFourAbb.setCounterMaxLength(3);
        textInputLayoutGuardianFourAbb.setTypeface(mTypefaceHeading);

        editTextGuardianFourAbb.setTypeface(mTypefaceHeading);
        editTextGuardianFourAbb.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianFourAbb.setHint("");
            editTextGuardianFourAbb.setHint("Guardian four abbreviation");
            editTextGuardianFourAbb.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianFourAbb.setHint("");
            textInputLayoutGuardianFourAbb.setHint("Guardian four abbreviation");
        }

        textInputLayoutGuardianFourDateOfBirth.setCounterEnabled(true);
        textInputLayoutGuardianFourDateOfBirth.setErrorEnabled(true);
        textInputLayoutGuardianFourDateOfBirth.setCounterMaxLength(10);
        textInputLayoutGuardianFourDateOfBirth.setTypeface(mTypefaceHeading);

        editTextGuardianFourDateOfBirth.setTypeface(mTypefaceSubHeading);
        editTextGuardianFourDateOfBirth.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianFourDateOfBirth.setHint("");
            editTextGuardianFourDateOfBirth.setHint("Guardian four date of birth");
            editTextGuardianFourDateOfBirth.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianFourDateOfBirth.setHint("");
            textInputLayoutGuardianFourDateOfBirth.setHint("Guardian four date of birth");
        }
        editTextGuardianFourDateOfBirth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Current Date
                final Calendar c = Calendar.getInstance();
                int startYear = c.get(Calendar.YEAR);
                int startMonth = c.get(Calendar.MONTH);
                int startDay = c.get(Calendar.DAY_OF_MONTH);

                startYear = 1988;
                DatePickerDialog datePickerDialog = new DatePickerDialog(view.getContext(),
                        new DatePickerDialog.OnDateSetListener() {

                            @Override
                            public void onDateSet(DatePicker view, int year,
                                                  int monthOfYear, int dayOfMonth) {

                                Log.d(TAG, " startDay " + dayOfMonth);
                                Log.d(TAG, " startMonth + 1 " + monthOfYear + 1);
                                Log.d(TAG, " startYear" + year);

                                editTextGuardianFourDateOfBirth.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
                            }
                        }, startYear, startMonth, startDay);
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis() - 1000);
                datePickerDialog.show();
            }
        });

        textViewGuardianFourSexTag.setText("Guardian four sex");
        textViewGuardianFourSexTag.setTypeface(mTypefaceSubHeading);
        textViewGuardianFourSexTag.setTextColor(ContextCompat.getColor(textViewGuardianFourSexTag.getContext(), ColorProvider.ColorSecondaryText()));

        textInputLayoutGuardianFourPhoneNumber.setCounterEnabled(true);
        textInputLayoutGuardianFourPhoneNumber.setErrorEnabled(true);
        textInputLayoutGuardianFourPhoneNumber.setCounterMaxLength(20);
        textInputLayoutGuardianFourPhoneNumber.setTypeface(mTypefaceHeading);

        editTextGuardianFourPhoneNumber.setTypeface(mTypefaceSubHeading);
        editTextGuardianFourPhoneNumber.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianFourPhoneNumber.setHint("");
            editTextGuardianFourPhoneNumber.setHint("Guardian four phone number");
            editTextGuardianFourPhoneNumber.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianFourPhoneNumber.setHint("");
            textInputLayoutGuardianFourPhoneNumber.setHint("Guardian four phone number");
        }

        textInputLayoutGuardianFourEmailAddress.setCounterEnabled(true);
        textInputLayoutGuardianFourEmailAddress.setErrorEnabled(true);
        textInputLayoutGuardianFourEmailAddress.setCounterMaxLength(150);
        textInputLayoutGuardianFourEmailAddress.setTypeface(mTypefaceHeading);

        editTextGuardianFourEmailAddress.setTypeface(mTypefaceSubHeading);
        editTextGuardianFourEmailAddress.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianFourEmailAddress.setHint("");
            editTextGuardianFourEmailAddress.setHint("Guardian four email address");
            editTextGuardianFourEmailAddress.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianFourEmailAddress.setHint("");
            textInputLayoutGuardianFourEmailAddress.setHint("Guardian four email address");
        }

        textInputLayoutGuardianFourSkypeId.setCounterEnabled(true);
        textInputLayoutGuardianFourSkypeId.setErrorEnabled(true);
        textInputLayoutGuardianFourSkypeId.setCounterMaxLength(250);
        textInputLayoutGuardianFourSkypeId.setTypeface(mTypefaceHeading);

        editTextGuardianFourSkypeId.setTypeface(mTypefaceSubHeading);
        editTextGuardianFourSkypeId.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianFourSkypeId.setHint("");
            editTextGuardianFourSkypeId.setHint("Guardian four skype id");
            editTextGuardianFourSkypeId.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianFourSkypeId.setHint("");
            textInputLayoutGuardianFourSkypeId.setHint("Guardian four skype id");
        }

        textInputLayoutGuardianFourRelationship.setCounterEnabled(true);
        textInputLayoutGuardianFourRelationship.setErrorEnabled(true);
        textInputLayoutGuardianFourRelationship.setCounterMaxLength(50);
        textInputLayoutGuardianFourRelationship.setTypeface(mTypefaceHeading);

        editTextGuardianFourRelationship.setTypeface(mTypefaceSubHeading);
        editTextGuardianFourRelationship.setTextColor(ContextCompat.getColor(this,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianFourRelationship.setHint("");
            editTextGuardianFourRelationship.setHint("Guardian four relationship");
            editTextGuardianFourRelationship.setHintTextColor(ContextCompat.getColor(this,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianFourRelationship.setHint("");
            textInputLayoutGuardianFourRelationship.setHint("Guardian four relationship");
        }

        textInputLayoutGuardianFourLocalAddress.setCounterEnabled(true);
        textInputLayoutGuardianFourLocalAddress.setErrorEnabled(true);
        textInputLayoutGuardianFourLocalAddress.setCounterMaxLength(500);
        textInputLayoutGuardianFourLocalAddress.setTypeface(mTypefaceHeading);

        editTextGuardianFourLocalAddress.setTypeface(mTypefaceSubHeading);
        editTextGuardianFourLocalAddress.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGuardianFourLocalAddress.setHint("");
            editTextGuardianFourLocalAddress.setHint("Guardian four local address");
            editTextGuardianFourLocalAddress.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGuardianFourLocalAddress.setHint("");
            textInputLayoutGuardianFourLocalAddress.setHint("Guardian four local address");
        }

        checkBoxGuardianFourReceiveSmsNotification.setText("Guardian four can receive sms notifications");
        checkBoxGuardianFourReceiveSmsNotification.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxGuardianFourReceiveSmsNotification.setTypeface(mTypefaceSubHeading);
        checkBoxGuardianFourReceiveSmsNotification.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    guardianFourReceiveSmsNotification = 1;
                } else {
                    guardianFourReceiveSmsNotification = 0;
                }
            }
        });

        checkBoxGuardianFourActivateApp.setText("Activate app for guardian one");
        checkBoxGuardianFourActivateApp.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxGuardianFourActivateApp.setTypeface(mTypefaceSubHeading);
        checkBoxGuardianFourActivateApp.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    guardianFourActivateApp = 1;
                } else {
                    guardianFourActivateApp = 0;
                }
            }
        });

        checkBoxGuardianFourCanLeaveFeedback.setText("Guardian four can leave feedback for lectures");
        checkBoxGuardianFourCanLeaveFeedback.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxGuardianFourCanLeaveFeedback.setTypeface(mTypefaceSubHeading);
        checkBoxGuardianFourCanLeaveFeedback.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    guardianFourCanLeaveFeedback = 1;
                } else {
                    guardianFourCanLeaveFeedback = 0;
                }
            }
        });

        checkBoxDelete.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxDelete.setTypeface(mTypefaceSubHeading);

        cardViewDelete.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        cardViewCreatedBy.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        if (type.equalsIgnoreCase("create")) {
            cardViewDelete.setVisibility(View.GONE);
            cardViewCreatedBy.setVisibility(View.GONE);
        } else {
            cardViewDelete.setVisibility(View.VISIBLE);
            cardViewCreatedBy.setVisibility(View.VISIBLE);
        }

        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if (changesMade) {
                    if (editTextFirstName.getText().length() > 150) {
                        setSnackbar("First name has to be less than 150 characters", "alert");
                    } else if (editTextFirstName.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("First name cannot be blank ", "alert");
                    } else if (editTextMiddleName.getText().length() > 150) {
                        setSnackbar("Middle name cannot be more than 150 characters", "alert");
                    } else if (editTextMiddleName.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Middle name cannot be blank ", "alert");
                    } else if (editTextLastName.getText().length() > 150) {
                        setSnackbar("Last name cannot be more than 150 characters", "alert");
                    } else if (editTextLastName.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Last name cannot be blank", "alert");
                    } else if (editTextAbb.getText().length() > 3) {
                        setSnackbar("Abbreviation cannot be more than 3 characters", "alert");
                    } else if (editTextAbb.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Abbreviation cannot be blank", "alert");
                    } else if (editTextStudentDateOfBirth.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Student date of birth cannot be blank", "alert");
                    } else if (editTextPhoneNumber.getText().length() > 20) {
                        setSnackbar("Phone numbers cannot be more than 20 characters", "alert");
                    } else if (editTextPhoneNumber.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Phone numbers cannot be blank", "alert");
                    } else if (editTextEmailAddress.getText().length() > 150) {
                        setSnackbar("Email addresses cannot be more than 150 characters", "alert");
                    } else if (editTextEmailAddress.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Email addresses cannot be blank", "alert");
                    } else if (!General.isEmailValid(editTextEmailAddress.getText().toString())) {
                        setSnackbar("Please enter a valid email address", "alert");
                    } else if (studentHasImage > 0 && studentImageLink.equalsIgnoreCase("")) {
                        setSnackbar("Please select an image for the student", "alert");
                    } else if (schoolClassId == 0) {
                        setSnackbar("Please select a student's class", "alert");
                    } else if (!schoolClassSelected) {
                        setSnackbar("Please select a student's class", "alert");
                    } else if (schoolDivId == 0) {
                        setSnackbar("Please select a student's division", "alert");
                    } else if (!schoolDivSelected) {
                        setSnackbar("Please select a student's division", "alert");
                    } else if (editTextStudentRegId.getText().length() > 150) {
                        setSnackbar("Student registration id cannot be more than 150 characters", "alert");
                    } else if (editTextStudentRegId.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Student registration id cannot be blank", "alert");
                    } else if (editTextLocalAddress.getText().length() > 500) {
                        setSnackbar("Local address cannot be more than 500 characters", "alert");
                    } else if (editTextLocalAddress.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Local address cannot be blank", "alert");
                    } else if (editTextSkypeId.getText().length() > 250) {
                        setSnackbar("Student skype id cannot be more than 250 characters", "alert");
                    /*}else if(studentMedicalInformationIsUploaded > 0 && editTextDoctorName.getText().length() > 150){
                        setSnackbar("Doctor's name cannot be more than 150 characters", "alert");
                    }else if (studentMedicalInformationIsUploaded > 0 && editTextDoctorName.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Doctor's name cannot be blank", "alert");
                    }else if(studentMedicalInformationIsUploaded > 0 && editTextDoctorPhoneNumber.getText().length() > 20){
                        setSnackbar("Local address cannot be more than 20 characters", "alert");
                    }else if (studentMedicalInformationIsUploaded > 0 && editTextDoctorPhoneNumber.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Local address cannot be blank", "alert");
                    }else if(studentMedicalInformationIsUploaded > 0 && editTextAllergies.getText().length() > 500){
                        setSnackbar("Local address cannot be more than 500 characters", "alert");
                    }else if (studentMedicalInformationIsUploaded > 0 && editTextAllergies.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Local address cannot be blank", "alert");
                    }else if(studentMedicalInformationIsUploaded > 0 && editTextSpecialNeeds.getText().length() > 500){
                        setSnackbar("Local address cannot be more than 500 characters", "alert");
                    }else if (studentMedicalInformationIsUploaded > 0 && editTextSpecialNeeds.getText().toString().equalsIgnoreCase("")){
                        setSnackbar("Local address cannot be blank", "alert");*/
                    } else if (hasGuardianOne > 0 && editTextGuardianOneFirstName.getText().length() > 150) {
                        setSnackbar("Guardian one - First name has to be less than 150 characters", "alert");
                    } else if (hasGuardianOne > 0 && editTextGuardianOneFirstName.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian one - First name cannot be blank ", "alert");
                    } else if (hasGuardianOne > 0 && editTextGuardianOneMiddleName.getText().length() > 150) {
                        setSnackbar("Guardian one - Middle name cannot be more than 150 characters", "alert");
                    } else if (hasGuardianOne > 0 && editTextGuardianOneMiddleName.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian one - Middle name cannot be blank ", "alert");
                    } else if (hasGuardianOne > 0 && editTextGuardianOneLastName.getText().length() > 150) {
                        setSnackbar("Guardian one - Last name cannot be more than 150 characters", "alert");
                    } else if (hasGuardianOne > 0 && editTextGuardianOneLastName.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian one - Last name cannot be blank", "alert");
                    } else if (hasGuardianOne > 0 && editTextGuardianOneAbb.getText().length() > 3) {
                        setSnackbar("Guardian one - Abbreviation cannot be more than 3 characters", "alert");
                    } else if (hasGuardianOne > 0 && editTextGuardianOneAbb.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian one - Abbreviation cannot be blank", "alert");
                    } else if (hasGuardianOne > 0 && editTextGuardianOneDateOfBirth.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian one - Date of birth cannot be blank", "alert");
                    } else if (hasGuardianOne > 0 && editTextGuardianOnePhoneNumber.getText().length() > 20) {
                        setSnackbar("Guardian one - Phone numbers cannot be more than 20 characters", "alert");
                    } else if (hasGuardianOne > 0 && editTextGuardianOnePhoneNumber.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian one - Phone numbers cannot be blank", "alert");
                    } else if (hasGuardianOne > 0 && editTextGuardianOneEmailAddress.getText().length() > 150) {
                        setSnackbar("Guardian one - Email addresses cannot be more than 150 characters", "alert");
                    } else if (hasGuardianOne > 0 && editTextGuardianOneEmailAddress.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian one - Email addresses cannot be blank", "alert");
                    } else if (hasGuardianOne > 0 && !General.isEmailValid(editTextGuardianOneEmailAddress.getText().toString())) {
                        setSnackbar("Guardian one - Please enter a valid email address", "alert");
                    } else if (hasGuardianOne > 0 && guardianOneHasImage > 0 && guardianOneImageLink.equalsIgnoreCase("")) {
                        setSnackbar("Guardian one - Please select an image", "alert");
                    } else if (hasGuardianOne > 0 && editTextGuardianOneSkypeId.getText().length() > 250) {
                        setSnackbar("Guardian one - Skype id cannot be more than 250 characters", "alert");
                    } else if (hasGuardianOne > 0 && editTextGuardianOneRelationship.getText().length() > 50) {
                        setSnackbar("Guardian one - Relationship cannot be more than 50 characters", "alert");
                    } else if (hasGuardianOne > 0 && editTextGuardianOneRelationship.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian one - Relationship cannot be blank", "alert");

                    } else if (hasGuardianTwo > 0 && editTextGuardianTwoFirstName.getText().length() > 150) {
                        setSnackbar("Guardian two - First name has to be less than 150 characters", "alert");
                    } else if (hasGuardianTwo > 0 && editTextGuardianTwoFirstName.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian two - First name cannot be blank ", "alert");
                    } else if (hasGuardianTwo > 0 && editTextGuardianTwoMiddleName.getText().length() > 150) {
                        setSnackbar("Guardian two - Middle name cannot be more than 150 characters", "alert");
                    } else if (hasGuardianTwo > 0 && editTextGuardianTwoMiddleName.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian two - Middle name cannot be blank ", "alert");
                    } else if (hasGuardianTwo > 0 && editTextGuardianTwoLastName.getText().length() > 150) {
                        setSnackbar("Guardian two - Last name cannot be more than 150 characters", "alert");
                    } else if (hasGuardianTwo > 0 && editTextGuardianTwoLastName.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian two - Last name cannot be blank", "alert");
                    } else if (hasGuardianTwo > 0 && editTextGuardianTwoAbb.getText().length() > 3) {
                        setSnackbar("Guardian two - Abbreviation cannot be more than 3 characters", "alert");
                    } else if (hasGuardianTwo > 0 && editTextGuardianTwoAbb.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian two - Abbreviation cannot be blank", "alert");
                    } else if (hasGuardianTwo > 0 && editTextGuardianTwoDateOfBirth.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian two - Date of birth cannot be blank", "alert");
                    } else if (hasGuardianTwo > 0 && editTextGuardianTwoPhoneNumber.getText().length() > 20) {
                        setSnackbar("Guardian two - Phone numbers cannot be more than 20 characters", "alert");
                    } else if (hasGuardianTwo > 0 && editTextGuardianTwoPhoneNumber.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian two - Phone numbers cannot be blank", "alert");
                    } else if (hasGuardianTwo > 0 && editTextGuardianTwoEmailAddress.getText().length() > 150) {
                        setSnackbar("Guardian two - Email addresses cannot be more than 150 characters", "alert");
                    } else if (hasGuardianTwo > 0 && editTextGuardianTwoEmailAddress.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian two - Email addresses cannot be blank", "alert");
                    } else if (hasGuardianTwo > 0 && !General.isEmailValid(editTextGuardianTwoEmailAddress.getText().toString())) {
                        setSnackbar("Guardian two - Please enter a valid email address", "alert");
                    } else if (hasGuardianTwo > 0 && guardianTwoHasImage > 0 && guardianTwoImageLink.equalsIgnoreCase("")) {
                        setSnackbar("Guardian two - Please select an image", "alert");
                    } else if (hasGuardianTwo > 0 && editTextGuardianTwoSkypeId.getText().length() > 250) {
                        setSnackbar("Guardian two - Skype id cannot be more than 250 characters", "alert");
                    } else if (hasGuardianTwo > 0 && editTextGuardianTwoRelationship.getText().length() > 50) {
                        setSnackbar("Guardian two - Relationship cannot be more than 50 characters", "alert");
                    } else if (hasGuardianTwo > 0 && editTextGuardianTwoRelationship.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian two - Relationship cannot be blank", "alert");

                    } else if (hasGuardianThree > 0 && editTextGuardianThreeFirstName.getText().length() > 150) {
                        setSnackbar("Guardian three - First name has to be less than 150 characters", "alert");
                    } else if (hasGuardianThree > 0 && editTextGuardianThreeFirstName.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian three - First name cannot be blank ", "alert");
                    } else if (hasGuardianThree > 0 && editTextGuardianThreeMiddleName.getText().length() > 150) {
                        setSnackbar("Guardian three - Middle name cannot be more than 150 characters", "alert");
                    } else if (hasGuardianThree > 0 && editTextGuardianThreeMiddleName.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian three - Middle name cannot be blank ", "alert");
                    } else if (hasGuardianThree > 0 && editTextGuardianThreeLastName.getText().length() > 150) {
                        setSnackbar("Guardian three - Last name cannot be more than 150 characters", "alert");
                    } else if (hasGuardianThree > 0 && editTextGuardianThreeLastName.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian three - Last name cannot be blank", "alert");
                    } else if (hasGuardianThree > 0 && editTextGuardianThreeAbb.getText().length() > 3) {
                        setSnackbar("Guardian three - Abbreviation cannot be more than 3 characters", "alert");
                    } else if (hasGuardianThree > 0 && editTextGuardianThreeAbb.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian three - Abbreviation cannot be blank", "alert");
                    } else if (hasGuardianThree > 0 && editTextGuardianThreeDateOfBirth.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian three - Date of birth cannot be blank", "alert");
                    } else if (hasGuardianThree > 0 && editTextGuardianThreePhoneNumber.getText().length() > 20) {
                        setSnackbar("Guardian three - Phone numbers cannot be more than 20 characters", "alert");
                    } else if (hasGuardianThree > 0 && editTextGuardianThreePhoneNumber.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian three - Phone numbers cannot be blank", "alert");
                    } else if (hasGuardianThree > 0 && editTextGuardianThreeEmailAddress.getText().length() > 150) {
                        setSnackbar("Guardian three - Email addresses cannot be more than 150 characters", "alert");
                    } else if (hasGuardianThree > 0 && editTextGuardianThreeEmailAddress.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian three - Email addresses cannot be blank", "alert");
                    } else if (hasGuardianThree > 0 && !General.isEmailValid(editTextGuardianThreeEmailAddress.getText().toString())) {
                        setSnackbar("Guardian three - Please enter a valid email address", "alert");
                    } else if (hasGuardianThree > 0 && guardianThreeHasImage > 0 && guardianThreeImageLink.equalsIgnoreCase("")) {
                        setSnackbar("Guardian three - Please select an image", "alert");
                    } else if (hasGuardianThree > 0 && editTextGuardianThreeSkypeId.getText().length() > 250) {
                        setSnackbar("Guardian three - Skype id cannot be more than 250 characters", "alert");
                    } else if (hasGuardianThree > 0 && editTextGuardianThreeRelationship.getText().length() > 50) {
                        setSnackbar("Guardian three - Relationship cannot be more than 50 characters", "alert");
                    } else if (hasGuardianThree > 0 && editTextGuardianThreeRelationship.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian three - Relationship cannot be blank", "alert");

                    } else if (hasGuardianFour > 0 && editTextGuardianFourFirstName.getText().length() > 150) {
                        setSnackbar("Guardian four - First name has to be less than 150 characters", "alert");
                    } else if (hasGuardianFour > 0 && editTextGuardianFourFirstName.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian four - First name cannot be blank ", "alert");
                    } else if (hasGuardianFour > 0 && editTextGuardianFourMiddleName.getText().length() > 150) {
                        setSnackbar("Guardian four - Middle name cannot be more than 150 characters", "alert");
                    } else if (hasGuardianFour > 0 && editTextGuardianFourMiddleName.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian four - Middle name cannot be blank ", "alert");
                    } else if (hasGuardianFour > 0 && editTextGuardianFourLastName.getText().length() > 150) {
                        setSnackbar("Guardian four - Last name cannot be more than 150 characters", "alert");
                    } else if (hasGuardianFour > 0 && editTextGuardianFourLastName.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian four - Last name cannot be blank", "alert");
                    } else if (hasGuardianFour > 0 && editTextGuardianFourAbb.getText().length() > 3) {
                        setSnackbar("Guardian four - Abbreviation cannot be more than 3 characters", "alert");
                    } else if (hasGuardianFour > 0 && editTextGuardianFourAbb.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian four - Abbreviation cannot be blank", "alert");
                    } else if (hasGuardianFour > 0 && editTextGuardianFourDateOfBirth.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian four - Date of birth cannot be blank", "alert");
                    } else if (hasGuardianFour > 0 && editTextGuardianFourPhoneNumber.getText().length() > 20) {
                        setSnackbar("Guardian four - Phone numbers cannot be more than 20 characters", "alert");
                    } else if (hasGuardianFour > 0 && editTextGuardianFourPhoneNumber.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian four - Phone numbers cannot be blank", "alert");
                    } else if (hasGuardianFour > 0 && editTextGuardianFourEmailAddress.getText().length() > 150) {
                        setSnackbar("Guardian four - Email addresses cannot be more than 150 characters", "alert");
                    } else if (hasGuardianFour > 0 && editTextGuardianFourEmailAddress.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian four - Email addresses cannot be blank", "alert");
                    } else if (hasGuardianFour > 0 && !General.isEmailValid(editTextGuardianFourEmailAddress.getText().toString())) {
                        setSnackbar("Guardian four - Please enter a valid email address", "alert");
                    } else if (hasGuardianFour > 0 && guardianFourHasImage > 0 && guardianFourImageLink.equalsIgnoreCase("")) {
                        setSnackbar("Guardian four - Please select an image", "alert");
                    } else if (hasGuardianFour > 0 && editTextGuardianFourSkypeId.getText().length() > 250) {
                        setSnackbar("Guardian four - Skype id cannot be more than 250 characters", "alert");
                    } else if (hasGuardianFour > 0 && editTextGuardianFourRelationship.getText().length() > 50) {
                        setSnackbar("Guardian four - Relationship cannot be more than 50 characters", "alert");
                    } else if (hasGuardianFour > 0 && editTextGuardianFourRelationship.getText().toString().equalsIgnoreCase("")) {
                        setSnackbar("Guardian four - Relationship cannot be blank", "alert");
                    } else {
                        boolean isOnline;
                        isOnline = General.isOnline();
                        if (isOnline) {
                            progressDialog = new ProgressDialog(CreateEditViewManageUsersStudentActivity.this);
                            progressDialog.setMessage("Uploading ....");
                            if (type.equalsIgnoreCase("create")) {
                                progressDialog.setTitle("Creating new student");
                            } else {
                                progressDialog.setTitle("Updating student");
                            }
                            progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                            progressDialog.show();

                            studentFirstName = editTextFirstName.getText().toString();
                            studentMiddleName = editTextMiddleName.getText().toString();
                            studentLastName = editTextLastName.getText().toString();
                            studentAbb = editTextAbb.getText().toString();
                            studentDateOfBirth = editTextStudentDateOfBirth.getText().toString();
                            studentRegId = editTextStudentRegId.getText().toString();
                            studentPhoneNumber = editTextPhoneNumber.getText().toString();
                            studentEmailAddress = editTextEmailAddress.getText().toString();
                            studentLocalAddress = editTextLocalAddress.getText().toString();
                            skypeId = editTextSkypeId.getText().toString();

                            if (checkBoxHasImage.isChecked()) {
                                studentHasImage = 1;
                                studentImageLink = studentImageLink;
                            } else {
                                studentHasImage = 0;
                                studentImageLink = "";
                            }

                            if (checkBoxEnableLocationTracking.isChecked()) {
                                enableLocationTrackingDuringSchoolHours = 1;
                            } else {
                                enableLocationTrackingDuringSchoolHours = 0;
                            }

                            if (checkBoxIsJunior.isChecked()) {
                                isJunior = 1;
                            } else {
                                isJunior = 0;
                            }

                            if (checkBoxStudentReceiveSmsNotification.isChecked()) {
                                studentReceiveSmsNotification = 1;
                            } else {
                                studentReceiveSmsNotification = 0;
                            }

                            if (checkBoxStudentActivateApp.isChecked()) {
                                studentActivateApp = 1;
                            } else {
                                studentActivateApp = 0;
                            }

                            if (checkBoxStudentCanLeaveFeedback.isChecked()) {
                                studentCanLeaveFeedback = 1;
                            } else {
                                studentCanLeaveFeedback = 0;
                            }

                            if (checkBoxDelete.isChecked()) {
                                isDeleted = 1;
                            } else {
                                isDeleted = 0;
                            }

                            if (spinnerStudentSex.getSelectedItemPosition() > 0) {
                                studentSex = "female";
                                if (isJunior > 0) {
                                    studentUserSubAccountType = "FemaleStudentJr";
                                } else {
                                    studentUserSubAccountType = "FemaleStudent";
                                }
                            } else {
                                studentSex = "male";
                                if (isJunior > 0) {
                                    studentUserSubAccountType = "MaleStudentJr";
                                } else {
                                    studentUserSubAccountType = "MaleStudent";
                                }
                            }

                            if (checkBoxMedicalInformationIsUploaded.isChecked()) {
                                bloodGroup = General.getBloodGroupFromAdapterPosition(spinnerBloodGroup.getSelectedItemPosition());
                                doctorName = editTextDoctorName.getText().toString();
                                doctorPhoneNumber = editTextDoctorPhoneNumber.getText().toString();
                                allergies = editTextAllergies.getText().toString();
                                specialNeeds = editTextSpecialNeeds.getText().toString();
                            }

                            if (checkBoxHasGuardianOne.isChecked()) {
                                hasGuardianOne = 1;
                                guardianOneFirstName = editTextGuardianOneFirstName.getText().toString();
                                guardianOneMiddleName = editTextGuardianOneMiddleName.getText().toString();
                                guardianOneLastName = editTextGuardianOneLastName.getText().toString();
                                guardianOneAbb = editTextGuardianOneAbb.getText().toString();
                                guardianOneDateOfBirth = editTextGuardianOneDateOfBirth.getText().toString();
                                guardianOnePhoneNumber = editTextGuardianOnePhoneNumber.getText().toString();
                                guardianOneEmailAddress = editTextGuardianOneEmailAddress.getText().toString();
                                guardianOneLocalAddress = editTextGuardianOneLocalAddress.getText().toString();
                                guardianOneSkypeId = editTextGuardianOneSkypeId.getText().toString();
                                guardianOneRelationship = editTextGuardianOneRelationship.getText().toString();

                                if (spinnerGuardianOneSex.getSelectedItemPosition() > 0) {
                                    guardianOneSex = "female";
                                } else {
                                    guardianOneSex = "male";
                                }

                                if (checkBoxGuardianOneReceiveSmsNotification.isChecked()) {
                                    guardianOneReceiveSmsNotification = 1;
                                } else {
                                    guardianOneReceiveSmsNotification = 0;
                                }

                                if (checkBoxGuardianOneActivateApp.isChecked()) {
                                    guardianOneActivateApp = 1;
                                } else {
                                    guardianOneActivateApp = 0;
                                }

                                if (checkBoxGuardianOneCanLeaveFeedback.isChecked()) {
                                    guardianOneCanLeaveFeedback = 1;
                                    guardianOneUserSubAccountType = "GuardianTypeA";
                                } else {
                                    guardianOneCanLeaveFeedback = 0;
                                    guardianOneUserSubAccountType = "GuardianTypeB";
                                }

                                if (checkBoxGuardianOneHasImage.isChecked()) {
                                    guardianOneHasImage = 1;
                                    guardianOneImageLink = guardianOneImageLink;
                                } else {
                                    guardianOneHasImage = 0;
                                    guardianOneImageLink = "";
                                }
                            } else {
                                hasGuardianOne = 0;
                            }

                            if (checkBoxHasGuardianTwo.isChecked()) {
                                hasGuardianTwo = 1;
                                guardianTwoFirstName = editTextGuardianTwoFirstName.getText().toString();
                                guardianTwoMiddleName = editTextGuardianTwoMiddleName.getText().toString();
                                guardianTwoLastName = editTextGuardianTwoLastName.getText().toString();
                                guardianTwoAbb = editTextGuardianTwoAbb.getText().toString();
                                guardianTwoDateOfBirth = editTextGuardianTwoDateOfBirth.getText().toString();
                                guardianTwoPhoneNumber = editTextGuardianTwoPhoneNumber.getText().toString();
                                guardianTwoEmailAddress = editTextGuardianTwoEmailAddress.getText().toString();
                                guardianTwoLocalAddress = editTextGuardianTwoLocalAddress.getText().toString();
                                guardianTwoSkypeId = editTextGuardianTwoSkypeId.getText().toString();
                                guardianTwoRelationship = editTextGuardianTwoRelationship.getText().toString();

                                if (spinnerGuardianTwoSex.getSelectedItemPosition() > 0) {
                                    guardianTwoSex = "female";
                                } else {
                                    guardianTwoSex = "male";
                                }

                                if (checkBoxGuardianTwoReceiveSmsNotification.isChecked()) {
                                    guardianTwoReceiveSmsNotification = 1;
                                } else {
                                    guardianTwoReceiveSmsNotification = 0;
                                }

                                if (checkBoxGuardianTwoActivateApp.isChecked()) {
                                    guardianTwoActivateApp = 1;
                                } else {
                                    guardianTwoActivateApp = 0;
                                }

                                if (checkBoxGuardianTwoCanLeaveFeedback.isChecked()) {
                                    guardianTwoCanLeaveFeedback = 1;
                                    guardianTwoUserSubAccountType = "GuardianTypeA";
                                } else {
                                    guardianTwoCanLeaveFeedback = 0;
                                    guardianTwoUserSubAccountType = "GuardianTypeB";
                                }

                                if (checkBoxGuardianTwoHasImage.isChecked()) {
                                    guardianTwoHasImage = 1;
                                    guardianTwoImageLink = guardianTwoImageLink;
                                } else {
                                    guardianTwoHasImage = 0;
                                    guardianTwoImageLink = "";
                                }
                            } else {
                                hasGuardianTwo = 0;
                            }

                            if (checkBoxHasGuardianThree.isChecked()) {
                                hasGuardianThree = 1;
                                guardianThreeFirstName = editTextGuardianThreeFirstName.getText().toString();
                                guardianThreeMiddleName = editTextGuardianThreeMiddleName.getText().toString();
                                guardianThreeLastName = editTextGuardianThreeLastName.getText().toString();
                                guardianThreeAbb = editTextGuardianThreeAbb.getText().toString();
                                guardianThreeDateOfBirth = editTextGuardianThreeDateOfBirth.getText().toString();
                                guardianThreePhoneNumber = editTextGuardianThreePhoneNumber.getText().toString();
                                guardianThreeEmailAddress = editTextGuardianThreeEmailAddress.getText().toString();
                                guardianThreeLocalAddress = editTextGuardianThreeLocalAddress.getText().toString();
                                guardianThreeSkypeId = editTextGuardianThreeSkypeId.getText().toString();
                                guardianThreeRelationship = editTextGuardianThreeRelationship.getText().toString();

                                if (spinnerGuardianThreeSex.getSelectedItemPosition() > 0) {
                                    guardianThreeSex = "female";
                                } else {
                                    guardianThreeSex = "male";
                                }

                                if (checkBoxGuardianThreeReceiveSmsNotification.isChecked()) {
                                    guardianThreeReceiveSmsNotification = 1;
                                } else {
                                    guardianThreeReceiveSmsNotification = 0;
                                }

                                if (checkBoxGuardianThreeActivateApp.isChecked()) {
                                    guardianThreeActivateApp = 1;
                                } else {
                                    guardianThreeActivateApp = 0;
                                }

                                if (checkBoxGuardianThreeCanLeaveFeedback.isChecked()) {
                                    guardianThreeCanLeaveFeedback = 1;
                                    guardianThreeUserSubAccountType = "GuardianTypeA";
                                } else {
                                    guardianThreeCanLeaveFeedback = 0;
                                    guardianThreeUserSubAccountType = "GuardianTypeB";
                                }

                                if (checkBoxGuardianThreeHasImage.isChecked()) {
                                    guardianThreeHasImage = 1;
                                    guardianThreeImageLink = guardianThreeImageLink;
                                } else {
                                    guardianThreeHasImage = 0;
                                    guardianThreeImageLink = "";
                                }
                            } else {
                                hasGuardianThree = 0;
                            }

                            if (checkBoxHasGuardianFour.isChecked()) {
                                hasGuardianFour = 1;
                                guardianFourFirstName = editTextGuardianFourFirstName.getText().toString();
                                guardianFourMiddleName = editTextGuardianFourMiddleName.getText().toString();
                                guardianFourLastName = editTextGuardianFourLastName.getText().toString();
                                guardianFourAbb = editTextGuardianFourAbb.getText().toString();
                                guardianFourDateOfBirth = editTextGuardianFourDateOfBirth.getText().toString();
                                guardianFourPhoneNumber = editTextGuardianFourPhoneNumber.getText().toString();
                                guardianFourEmailAddress = editTextGuardianFourEmailAddress.getText().toString();
                                guardianFourLocalAddress = editTextGuardianFourLocalAddress.getText().toString();
                                guardianFourSkypeId = editTextGuardianFourSkypeId.getText().toString();
                                guardianFourRelationship = editTextGuardianFourRelationship.getText().toString();

                                if (spinnerGuardianFourSex.getSelectedItemPosition() > 0) {
                                    guardianFourSex = "female";
                                } else {
                                    guardianFourSex = "male";
                                }

                                if (checkBoxGuardianFourReceiveSmsNotification.isChecked()) {
                                    guardianFourReceiveSmsNotification = 1;
                                } else {
                                    guardianFourReceiveSmsNotification = 0;
                                }

                                if (checkBoxGuardianFourActivateApp.isChecked()) {
                                    guardianFourActivateApp = 1;
                                } else {
                                    guardianFourActivateApp = 0;
                                }

                                if (checkBoxGuardianFourCanLeaveFeedback.isChecked()) {
                                    guardianFourCanLeaveFeedback = 1;
                                    guardianFourUserSubAccountType = "GuardianTypeA";
                                } else {
                                    guardianFourCanLeaveFeedback = 0;
                                    guardianFourUserSubAccountType = "GuardianTypeB";
                                }

                                if (checkBoxGuardianFourHasImage.isChecked()) {
                                    guardianFourHasImage = 1;
                                    guardianFourImageLink = guardianFourImageLink;
                                } else {
                                    guardianFourHasImage = 0;
                                    guardianFourImageLink = "";
                                }
                            } else {
                                hasGuardianFour = 0;
                            }

                            final Context context = view.getContext();
                            fabSend.setEnabled(false);

                            String url = URL_API + STUDENT_CREATE_UPDATE_STUDENT_GUARDIAN_MEDICAL_INFORMATION;
                            VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                            if(IS_COMPRESSED > 0){
                                GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response STUDENT_CREATE_UPDATE_STUDENT_GUARDIAN_MEDICAL_INFORMATION " + response);
                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result, studentLimitReached;
                                        String errorMessage;
                                        fabSend.setEnabled(true);

                                        if (response != null && !response.isEmpty()) {
                                            ResponseObjectLimitModel responseObjectLimitModel = mGson.fromJson(response, ResponseObjectLimitModel.class);
                                            error = responseObjectLimitModel.isError();
                                            errorMessage = responseObjectLimitModel.getErrorMessage();
                                            if (error) {
                                                setSnackbar(errorMessage, "alert");
                                                progressDialog.dismiss();
                                            } else {
                                                result = responseObjectLimitModel.isResponse();
                                                studentLimitReached = responseObjectLimitModel.isStudentLimitReached();
                                                if(result){
                                                    if(studentLimitReached){
                                                        showStudentActivationLimitReachedMessage(context);
                                                    }else{
                                                        setSnackbar("Student has been created", "info");
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }
                                                }else{
                                                    setSnackbar("Unable to create student. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create student. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        if(type.equalsIgnoreCase("create")) {
                                            setSnackbar("Unable to create student. Please try again", "alert");
                                        }else{
                                            setSnackbar("Unable to update student. Please try again", "alert");
                                        }
                                        progressDialog.dismiss();
                                        error.printStackTrace();

                                        if (error instanceof NetworkError) {
                                            Log.d(TAG, "Oops. Network error!");
                                        } else if (error instanceof ServerError) {
                                            Log.d(TAG, "Oops. Server error!");
                                        } else if (error instanceof AuthFailureError) {
                                            Log.d(TAG, "Oops. AuthFailure error!");
                                        } else if (error instanceof ParseError) {
                                            Log.d(TAG, "Oops. Parse error!");
                                        } else if (error instanceof NoConnectionError) {
                                            Log.d(TAG, "Oops. NoConnection error!");
                                        } else if (error instanceof TimeoutError) {
                                            Log.d(TAG, "Oops. Timeout error!");
                                        }else{
                                            Log.d(TAG, "Oops. Other error!");
                                        }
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
                                        params.put("student_id", String.valueOf(studentId));

                                        Log.d(TAG, "user_id " + USER_ID);
                                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));
                                        Log.d(TAG, "student_id " + String.valueOf(studentId));

                                        params.put("type", type);
                                        params.put("student_user_sub_account_type", studentUserSubAccountType);
                                        params.put("school_student_reg_id", studentRegId);
                                        params.put("school_div_id", String.valueOf(schoolDivId));
                                        params.put("school_class_id", String.valueOf(schoolClassId));
                                        params.put("location_tracking", String.valueOf(enableLocationTrackingDuringSchoolHours));
                                        params.put("student_has_image", String.valueOf(studentHasImage));
                                        params.put("student_image_link", studentImageLink);
                                        params.put("student_abb", studentAbb);
                                        params.put("student_first_name", studentFirstName);
                                        params.put("student_middle_name", studentMiddleName);
                                        params.put("student_last_name", studentLastName);
                                        params.put("student_sex", studentSex);
                                        params.put("is_junior", String.valueOf(isJunior));
                                        params.put("student_email_address", studentEmailAddress);
                                        params.put("student_phone_number", studentPhoneNumber);
                                        params.put("student_local_address", studentLocalAddress);
                                        params.put("skype_id", skypeId);
                                        params.put("student_receive_sms_notification", String.valueOf(studentReceiveSmsNotification));
                                        params.put("student_activate_app", String.valueOf(studentActivateApp));
                                        params.put("can_leave_feedback", String.valueOf(studentCanLeaveFeedback));

                                        params.put("medical_information_is_uploaded", String.valueOf(studentMedicalInformationIsUploaded));
                                        params.put("family_doctor_name", doctorName);
                                        params.put("family_doctor_phone_number", doctorPhoneNumber);
                                        params.put("blood_group", bloodGroup);
                                        params.put("allergies", allergies);
                                        params.put("special_needs", specialNeeds);
                                        params.put("date_of_birth", studentDateOfBirth);
                                        params.put("is_deleted", String.valueOf(isDeleted));

                                        params.put("has_guardian_one", String.valueOf(hasGuardianOne));
                                        params.put("guardian_one_app_activate", String.valueOf(guardianOneActivateApp));
                                        params.put("guardian_one_receive_sms_notification", String.valueOf(guardianOneReceiveSmsNotification));
                                        params.put("guardian_one_first_name", guardianOneFirstName);
                                        params.put("guardian_one_middle_name", guardianOneMiddleName);
                                        params.put("guardian_one_last_name", guardianOneLastName);
                                        params.put("guardian_one_abb", guardianOneAbb);
                                        params.put("guardian_one_has_image", String.valueOf(guardianOneHasImage));
                                        params.put("guardian_one_image_link", guardianOneImageLink);
                                        params.put("guardian_one_date_of_birth", guardianOneDateOfBirth);
                                        params.put("guardian_one_sex", guardianOneSex);
                                        params.put("guardian_one_email_address", guardianOneEmailAddress);
                                        params.put("guardian_one_local_address", guardianOneLocalAddress);
                                        params.put("guardian_one_phone_number", guardianOnePhoneNumber);
                                        params.put("guardian_one_user_sub_account_type", guardianOneUserSubAccountType);
                                        params.put("guardian_one_can_leave_feedback", String.valueOf(guardianOneCanLeaveFeedback));
                                        params.put("guardian_one_skype_id", guardianOneSkypeId);
                                        params.put("guardian_one_relationship", guardianOneRelationship);

                                        params.put("has_guardian_two", String.valueOf(hasGuardianTwo));
                                        params.put("guardian_two_app_activate", String.valueOf(guardianTwoActivateApp));
                                        params.put("guardian_two_receive_sms_notification", String.valueOf(guardianTwoReceiveSmsNotification));
                                        params.put("guardian_two_first_name", guardianTwoFirstName);
                                        params.put("guardian_two_middle_name", guardianTwoMiddleName);
                                        params.put("guardian_two_last_name", guardianTwoLastName);
                                        params.put("guardian_two_abb", guardianTwoAbb);
                                        params.put("guardian_two_has_image", String.valueOf(guardianTwoHasImage));
                                        params.put("guardian_two_image_link", guardianTwoImageLink);
                                        params.put("guardian_two_date_of_birth", guardianTwoDateOfBirth);
                                        params.put("guardian_two_sex", guardianTwoSex);
                                        params.put("guardian_two_email_address", guardianTwoEmailAddress);
                                        params.put("guardian_two_local_address", guardianTwoLocalAddress);
                                        params.put("guardian_two_phone_number", guardianTwoPhoneNumber);
                                        params.put("guardian_two_user_sub_account_type", guardianTwoUserSubAccountType);
                                        params.put("guardian_two_can_leave_feedback", String.valueOf(guardianTwoCanLeaveFeedback));
                                        params.put("guardian_two_skype_id", guardianTwoSkypeId);
                                        params.put("guardian_two_relationship", guardianTwoRelationship);

                                        params.put("has_guardian_three", String.valueOf(hasGuardianThree));
                                        params.put("guardian_three_app_activate", String.valueOf(guardianThreeActivateApp));
                                        params.put("guardian_three_receive_sms_notification", String.valueOf(guardianThreeReceiveSmsNotification));
                                        params.put("guardian_three_first_name", guardianThreeFirstName);
                                        params.put("guardian_three_middle_name", guardianThreeMiddleName);
                                        params.put("guardian_three_last_name", guardianThreeLastName);
                                        params.put("guardian_three_abb", guardianThreeAbb);
                                        params.put("guardian_three_has_image", String.valueOf(guardianThreeHasImage));
                                        params.put("guardian_three_image_link", guardianThreeImageLink);
                                        params.put("guardian_three_date_of_birth", guardianThreeDateOfBirth);
                                        params.put("guardian_three_sex", guardianThreeSex);
                                        params.put("guardian_three_email_address", guardianThreeEmailAddress);
                                        params.put("guardian_three_local_address", guardianThreeLocalAddress);
                                        params.put("guardian_three_phone_number", guardianThreePhoneNumber);
                                        params.put("guardian_three_user_sub_account_type", guardianThreeUserSubAccountType);
                                        params.put("guardian_three_can_leave_feedback", String.valueOf(guardianThreeCanLeaveFeedback));
                                        params.put("guardian_three_skype_id", guardianThreeSkypeId);
                                        params.put("guardian_three_relationship", guardianThreeRelationship);

                                        params.put("has_guardian_four", String.valueOf(hasGuardianFour));
                                        params.put("guardian_four_app_activate", String.valueOf(guardianFourActivateApp));
                                        params.put("guardian_four_receive_sms_notification", String.valueOf(guardianFourReceiveSmsNotification));
                                        params.put("guardian_four_first_name", guardianFourFirstName);
                                        params.put("guardian_four_middle_name", guardianFourMiddleName);
                                        params.put("guardian_four_last_name", guardianFourLastName);
                                        params.put("guardian_four_abb", guardianFourAbb);
                                        params.put("guardian_four_has_image", String.valueOf(guardianFourHasImage));
                                        params.put("guardian_four_image_link", guardianFourImageLink);
                                        params.put("guardian_four_date_of_birth", guardianFourDateOfBirth);
                                        params.put("guardian_four_sex", guardianFourSex);
                                        params.put("guardian_four_email_address", guardianFourEmailAddress);
                                        params.put("guardian_four_local_address", guardianFourLocalAddress);
                                        params.put("guardian_four_phone_number", guardianFourPhoneNumber);
                                        params.put("guardian_four_user_sub_account_type", guardianFourUserSubAccountType);
                                        params.put("guardian_four_can_leave_feedback", String.valueOf(guardianFourCanLeaveFeedback));
                                        params.put("guardian_four_skype_id", guardianFourSkypeId);
                                        params.put("guardian_four_relationship", guardianFourRelationship);

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "student_user_sub_account_type " + studentUserSubAccountType);
                                        Log.d(TAG, "school_student_reg_id " + studentRegId);
                                        Log.d(TAG, "school_div_id " + String.valueOf(schoolDivId));
                                        Log.d(TAG, "school_class_id " + String.valueOf(schoolClassId));
                                        Log.d(TAG, "location_tracking " + String.valueOf(enableLocationTrackingDuringSchoolHours));
                                        Log.d(TAG, "student_has_image " + String.valueOf(studentHasImage));
                                        Log.d(TAG, "student_image_link " + studentImageLink);
                                        Log.d(TAG, "student_abb " + studentAbb);
                                        Log.d(TAG, "student_first_name " + studentFirstName);
                                        Log.d(TAG, "student_middle_name " + studentMiddleName);
                                        Log.d(TAG, "student_last_name " + studentLastName);
                                        Log.d(TAG, "student_sex " + studentSex);
                                        Log.d(TAG, "is_junior " + String.valueOf(isJunior));
                                        Log.d(TAG, "student_email_address " + studentEmailAddress);
                                        Log.d(TAG, "student_phone_number " + studentPhoneNumber);
                                        Log.d(TAG, "student_local_address " + studentLocalAddress);
                                        Log.d(TAG, "skype_id " + skypeId);
                                        Log.d(TAG, "student_receive_sms_notification " + String.valueOf(studentReceiveSmsNotification));
                                        Log.d(TAG, "student_activate_app " + String.valueOf(studentActivateApp));
                                        Log.d(TAG, "can_leave_feedback " + String.valueOf(studentCanLeaveFeedback));

                                        Log.d(TAG, "medical_information_is_uploaded " + String.valueOf(studentMedicalInformationIsUploaded));
                                        Log.d(TAG, "family_doctor_name " + doctorName);
                                        Log.d(TAG, "family_doctor_phone_number " + doctorPhoneNumber);
                                        Log.d(TAG, "blood_group " + bloodGroup);
                                        Log.d(TAG, "allergies " + allergies);
                                        Log.d(TAG, "special_needs " + specialNeeds);
                                        Log.d(TAG, "date_of_birth " + studentDateOfBirth);
                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));

                                        Log.d(TAG, "has_guardian_one " + String.valueOf(hasGuardianOne));
                                        Log.d(TAG, "guardian_one_app_activate " + String.valueOf(guardianOneActivateApp));
                                        Log.d(TAG, "guardian_one_receive_sms_notification " + String.valueOf(guardianOneReceiveSmsNotification));
                                        Log.d(TAG, "guardian_one_first_name " + guardianOneFirstName);
                                        Log.d(TAG, "guardian_one_middle_name " + guardianOneMiddleName);
                                        Log.d(TAG, "guardian_one_last_name " + guardianOneLastName);
                                        Log.d(TAG, "guardian_one_abb " + guardianOneAbb);
                                        Log.d(TAG, "guardian_one_has_image " + String.valueOf(guardianOneHasImage));
                                        Log.d(TAG, "guardian_one_image_link " + guardianOneImageLink);
                                        Log.d(TAG, "guardian_one_date_of_birth " + guardianOneDateOfBirth);
                                        Log.d(TAG, "guardian_one_sex " + guardianOneSex);
                                        Log.d(TAG, "guardian_one_email_address " + guardianOneEmailAddress);
                                        Log.d(TAG, "guardian_one_local_address " + guardianOneLocalAddress);
                                        Log.d(TAG, "guardian_one_phone_number " + guardianOnePhoneNumber);
                                        Log.d(TAG, "guardian_one_user_sub_account_type " + guardianOneUserSubAccountType);
                                        Log.d(TAG, "guardian_one_can_leave_feedback " + String.valueOf(guardianOneCanLeaveFeedback));
                                        Log.d(TAG, "guardian_one_skype_id " + guardianOneSkypeId);
                                        Log.d(TAG, "guardian_one_relationship " + guardianOneRelationship);

                                        Log.d(TAG, "has_guardian_two " + String.valueOf(hasGuardianTwo));
                                        Log.d(TAG, "guardian_two_app_activate " + String.valueOf(guardianTwoActivateApp));
                                        Log.d(TAG, "guardian_two_receive_sms_notification " + String.valueOf(guardianTwoReceiveSmsNotification));
                                        Log.d(TAG, "guardian_two_first_name " + guardianTwoFirstName);
                                        Log.d(TAG, "guardian_two_middle_name " + guardianTwoMiddleName);
                                        Log.d(TAG, "guardian_two_last_name " + guardianTwoLastName);
                                        Log.d(TAG, "guardian_two_abb " + guardianTwoAbb);
                                        Log.d(TAG, "guardian_two_has_image " + String.valueOf(guardianTwoHasImage));
                                        Log.d(TAG, "guardian_two_image_link " + guardianTwoImageLink);
                                        Log.d(TAG, "guardian_two_date_of_birth " + guardianTwoDateOfBirth);
                                        Log.d(TAG, "guardian_two_sex " + guardianTwoSex);
                                        Log.d(TAG, "guardian_two_email_address " + guardianTwoEmailAddress);
                                        Log.d(TAG, "guardian_two_local_address " + guardianTwoLocalAddress);
                                        Log.d(TAG, "guardian_two_phone_number " + guardianTwoPhoneNumber);
                                        Log.d(TAG, "guardian_two_user_sub_account_type " + guardianTwoUserSubAccountType);
                                        Log.d(TAG, "guardian_two_can_leave_feedback " + String.valueOf(guardianTwoCanLeaveFeedback));
                                        Log.d(TAG, "guardian_two_skype_id " + guardianTwoSkypeId);
                                        Log.d(TAG, "guardian_two_relationship " + guardianTwoRelationship);

                                        Log.d(TAG, "has_guardian_three " + String.valueOf(hasGuardianThree));
                                        Log.d(TAG, "guardian_three_app_activate " + String.valueOf(guardianThreeActivateApp));
                                        Log.d(TAG, "guardian_three_receive_sms_notification " + String.valueOf(guardianThreeReceiveSmsNotification));
                                        Log.d(TAG, "guardian_three_first_name " + guardianThreeFirstName);
                                        Log.d(TAG, "guardian_three_middle_name " + guardianThreeMiddleName);
                                        Log.d(TAG, "guardian_three_last_name " + guardianThreeLastName);
                                        Log.d(TAG, "guardian_three_abb " + guardianThreeAbb);
                                        Log.d(TAG, "guardian_three_has_image " + String.valueOf(guardianThreeHasImage));
                                        Log.d(TAG, "guardian_three_image_link " + guardianThreeImageLink);
                                        Log.d(TAG, "guardian_three_date_of_birth " + guardianThreeDateOfBirth);
                                        Log.d(TAG, "guardian_three_sex " + guardianThreeSex);
                                        Log.d(TAG, "guardian_three_email_address " + guardianThreeEmailAddress);
                                        Log.d(TAG, "guardian_three_local_address " + guardianThreeLocalAddress);
                                        Log.d(TAG, "guardian_three_phone_number " + guardianThreePhoneNumber);
                                        Log.d(TAG, "guardian_three_user_sub_account_type " + guardianThreeUserSubAccountType);
                                        Log.d(TAG, "guardian_three_can_leave_feedback " + String.valueOf(guardianThreeCanLeaveFeedback));
                                        Log.d(TAG, "guardian_three_skype_id " + guardianThreeSkypeId);
                                        Log.d(TAG, "guardian_three_relationship " + guardianThreeRelationship);

                                        Log.d(TAG, "has_guardian_four " + String.valueOf(hasGuardianFour));
                                        Log.d(TAG, "guardian_four_app_activate " + String.valueOf(guardianFourActivateApp));
                                        Log.d(TAG, "guardian_four_receive_sms_notification " + String.valueOf(guardianFourReceiveSmsNotification));
                                        Log.d(TAG, "guardian_four_first_name " + guardianFourFirstName);
                                        Log.d(TAG, "guardian_four_middle_name " + guardianFourMiddleName);
                                        Log.d(TAG, "guardian_four_last_name " + guardianFourLastName);
                                        Log.d(TAG, "guardian_four_abb " + guardianFourAbb);
                                        Log.d(TAG, "guardian_four_has_image " + String.valueOf(guardianFourHasImage));
                                        Log.d(TAG, "guardian_four_image_link " + guardianFourImageLink);
                                        Log.d(TAG, "guardian_four_date_of_birth " + guardianFourDateOfBirth);
                                        Log.d(TAG, "guardian_four_sex " + guardianFourSex);
                                        Log.d(TAG, "guardian_four_email_address " + guardianFourEmailAddress);
                                        Log.d(TAG, "guardian_four_local_address " + guardianFourLocalAddress);
                                        Log.d(TAG, "guardian_four_phone_number " + guardianFourPhoneNumber);
                                        Log.d(TAG, "guardian_four_user_sub_account_type " + guardianFourUserSubAccountType);
                                        Log.d(TAG, "guardian_four_can_leave_feedback " + String.valueOf(guardianFourCanLeaveFeedback));
                                        Log.d(TAG, "guardian_four_skype_id " + guardianFourSkypeId);
                                        Log.d(TAG, "guardian_four_relationship " + guardianFourRelationship);
                                        return params;
                                    }
                                };

                                gZipRequest.setRetryPolicy(new RetryPolicy() {
                                    @Override
                                    public int getCurrentTimeout() {
                                        Log.d(TAG, "getCurrentTimeout called");
                                        return VOLLEY_TIME_OUT_20_SECONDS;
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
                                        Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                                        if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0){
                                            /* Restart app maybe */
                                            setSnackbar("Something went wrong here ", "info");
                                            throw error;
                                        }
                                    }
                                });
                                MySingleton.getInstance(context).addToRequestQueue(gZipRequest);
                            }else{
                                StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                    @Override
                                    public void onResponse(String response) {
                                        Log.d(TAG, "Response STUDENT_CREATE_UPDATE_STUDENT_GUARDIAN_MEDICAL_INFORMATION " + response);
                                        GsonBuilder builder = new GsonBuilder();
                                        Gson mGson = builder.create();
                                        boolean error, result,studentLimitReached;
                                        String errorMessage;
                                        fabSend.setEnabled(true);

                                        if (response != null && !response.isEmpty()) {
                                            ResponseObjectLimitModel responseObjectLimitModel = mGson.fromJson(response, ResponseObjectLimitModel.class);
                                            error = responseObjectLimitModel.isError();
                                            errorMessage = responseObjectLimitModel.getErrorMessage();
                                            if (error) {
                                                setSnackbar(errorMessage, "alert");
                                                progressDialog.dismiss();
                                            } else {
                                                result = responseObjectLimitModel.isResponse();
                                                studentLimitReached = responseObjectLimitModel.isStudentLimitReached();
                                                if(result){
                                                    if(studentLimitReached){
                                                        showStudentActivationLimitReachedMessage(context);
                                                    }else{
                                                        setSnackbar("Student has been created", "info");
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }
                                                }else{
                                                    setSnackbar("Unable to create student. Please try again", "alert");
                                                    progressDialog.dismiss();
                                                }
                                            }
                                        } else {
                                            setSnackbar("Unable to create student. Please try again", "alert");
                                            progressDialog.dismiss();
                                        }
                                    }
                                }, new Response.ErrorListener() {
                                    @Override
                                    public void onErrorResponse(VolleyError error) {
                                        fabSend.setEnabled(true);
                                        if(type.equalsIgnoreCase("create")) {
                                            setSnackbar("Unable to create student. Please try again", "alert");
                                        }else{
                                            setSnackbar("Unable to update student. Please try again", "alert");
                                        }
                                        progressDialog.dismiss();
                                        error.printStackTrace();

                                        if (error instanceof NetworkError) {
                                            Log.d(TAG, "Oops. Network error!");
                                        } else if (error instanceof ServerError) {
                                            Log.d(TAG, "Oops. Server error!");
                                        } else if (error instanceof AuthFailureError) {
                                            Log.d(TAG, "Oops. AuthFailure error!");
                                        } else if (error instanceof ParseError) {
                                            Log.d(TAG, "Oops. Parse error!");
                                        } else if (error instanceof NoConnectionError) {
                                            Log.d(TAG, "Oops. NoConnection error!");
                                        } else if (error instanceof TimeoutError) {
                                            Log.d(TAG, "Oops. Timeout error!");
                                        }else{
                                            Log.d(TAG, "Oops. Other error!");
                                        }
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
                                        params.put("student_id", String.valueOf(studentId));

                                        Log.d(TAG, "user_id " + USER_ID);
                                        Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                                        Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                                        Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                                        Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                                        Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                                        Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                                        Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));
                                        Log.d(TAG, "student_id " + String.valueOf(studentId));

                                        params.put("type", type);
                                        params.put("student_user_sub_account_type", studentUserSubAccountType);
                                        params.put("school_student_reg_id", studentRegId);
                                        params.put("school_div_id", String.valueOf(schoolDivId));
                                        params.put("school_class_id", String.valueOf(schoolClassId));
                                        params.put("location_tracking", String.valueOf(enableLocationTrackingDuringSchoolHours));
                                        params.put("student_has_image", String.valueOf(studentHasImage));
                                        params.put("student_image_link", studentImageLink);
                                        params.put("student_abb", studentAbb);
                                        params.put("student_first_name", studentFirstName);
                                        params.put("student_middle_name", studentMiddleName);
                                        params.put("student_last_name", studentLastName);
                                        params.put("student_sex", studentSex);
                                        params.put("is_junior", String.valueOf(isJunior));
                                        params.put("student_email_address", studentEmailAddress);
                                        params.put("student_phone_number", studentPhoneNumber);
                                        params.put("student_local_address", studentLocalAddress);
                                        params.put("skype_id", skypeId);
                                        params.put("student_receive_sms_notification", String.valueOf(studentReceiveSmsNotification));
                                        params.put("student_activate_app", String.valueOf(studentActivateApp));
                                        params.put("can_leave_feedback", String.valueOf(studentCanLeaveFeedback));

                                        params.put("medical_information_is_uploaded", String.valueOf(studentMedicalInformationIsUploaded));
                                        params.put("family_doctor_name", doctorName);
                                        params.put("family_doctor_phone_number", doctorPhoneNumber);
                                        params.put("blood_group", bloodGroup);
                                        params.put("allergies", allergies);
                                        params.put("special_needs", specialNeeds);
                                        params.put("date_of_birth", studentDateOfBirth);
                                        params.put("is_deleted", String.valueOf(isDeleted));

                                        params.put("has_guardian_one", String.valueOf(hasGuardianOne));
                                        params.put("guardian_one_app_activate", String.valueOf(guardianOneActivateApp));
                                        params.put("guardian_one_receive_sms_notification", String.valueOf(guardianOneReceiveSmsNotification));
                                        params.put("guardian_one_first_name", guardianOneFirstName);
                                        params.put("guardian_one_middle_name", guardianOneMiddleName);
                                        params.put("guardian_one_last_name", guardianOneLastName);
                                        params.put("guardian_one_abb", guardianOneAbb);
                                        params.put("guardian_one_has_image", String.valueOf(guardianOneHasImage));
                                        params.put("guardian_one_image_link", guardianOneImageLink);
                                        params.put("guardian_one_date_of_birth", guardianOneDateOfBirth);
                                        params.put("guardian_one_sex", guardianOneSex);
                                        params.put("guardian_one_email_address", guardianOneEmailAddress);
                                        params.put("guardian_one_local_address", guardianOneLocalAddress);
                                        params.put("guardian_one_phone_number", guardianOnePhoneNumber);
                                        params.put("guardian_one_user_sub_account_type", guardianOneUserSubAccountType);
                                        params.put("guardian_one_can_leave_feedback", String.valueOf(guardianOneCanLeaveFeedback));
                                        params.put("guardian_one_skype_id", guardianOneSkypeId);
                                        params.put("guardian_one_relationship", guardianOneRelationship);

                                        params.put("has_guardian_two", String.valueOf(hasGuardianTwo));
                                        params.put("guardian_two_app_activate", String.valueOf(guardianTwoActivateApp));
                                        params.put("guardian_two_receive_sms_notification", String.valueOf(guardianTwoReceiveSmsNotification));
                                        params.put("guardian_two_first_name", guardianTwoFirstName);
                                        params.put("guardian_two_middle_name", guardianTwoMiddleName);
                                        params.put("guardian_two_last_name", guardianTwoLastName);
                                        params.put("guardian_two_abb", guardianTwoAbb);
                                        params.put("guardian_two_has_image", String.valueOf(guardianTwoHasImage));
                                        params.put("guardian_two_image_link", guardianTwoImageLink);
                                        params.put("guardian_two_date_of_birth", guardianTwoDateOfBirth);
                                        params.put("guardian_two_sex", guardianTwoSex);
                                        params.put("guardian_two_email_address", guardianTwoEmailAddress);
                                        params.put("guardian_two_local_address", guardianTwoLocalAddress);
                                        params.put("guardian_two_phone_number", guardianTwoPhoneNumber);
                                        params.put("guardian_two_user_sub_account_type", guardianTwoUserSubAccountType);
                                        params.put("guardian_two_can_leave_feedback", String.valueOf(guardianTwoCanLeaveFeedback));
                                        params.put("guardian_two_skype_id", guardianTwoSkypeId);
                                        params.put("guardian_two_relationship", guardianTwoRelationship);

                                        params.put("has_guardian_three", String.valueOf(hasGuardianThree));
                                        params.put("guardian_three_app_activate", String.valueOf(guardianThreeActivateApp));
                                        params.put("guardian_three_receive_sms_notification", String.valueOf(guardianThreeReceiveSmsNotification));
                                        params.put("guardian_three_first_name", guardianThreeFirstName);
                                        params.put("guardian_three_middle_name", guardianThreeMiddleName);
                                        params.put("guardian_three_last_name", guardianThreeLastName);
                                        params.put("guardian_three_abb", guardianThreeAbb);
                                        params.put("guardian_three_has_image", String.valueOf(guardianThreeHasImage));
                                        params.put("guardian_three_image_link", guardianThreeImageLink);
                                        params.put("guardian_three_date_of_birth", guardianThreeDateOfBirth);
                                        params.put("guardian_three_sex", guardianThreeSex);
                                        params.put("guardian_three_email_address", guardianThreeEmailAddress);
                                        params.put("guardian_three_local_address", guardianThreeLocalAddress);
                                        params.put("guardian_three_phone_number", guardianThreePhoneNumber);
                                        params.put("guardian_three_user_sub_account_type", guardianThreeUserSubAccountType);
                                        params.put("guardian_three_can_leave_feedback", String.valueOf(guardianThreeCanLeaveFeedback));
                                        params.put("guardian_three_skype_id", guardianThreeSkypeId);
                                        params.put("guardian_three_relationship", guardianThreeRelationship);

                                        params.put("has_guardian_four", String.valueOf(hasGuardianFour));
                                        params.put("guardian_four_app_activate", String.valueOf(guardianFourActivateApp));
                                        params.put("guardian_four_receive_sms_notification", String.valueOf(guardianFourReceiveSmsNotification));
                                        params.put("guardian_four_first_name", guardianFourFirstName);
                                        params.put("guardian_four_middle_name", guardianFourMiddleName);
                                        params.put("guardian_four_last_name", guardianFourLastName);
                                        params.put("guardian_four_abb", guardianFourAbb);
                                        params.put("guardian_four_has_image", String.valueOf(guardianFourHasImage));
                                        params.put("guardian_four_image_link", guardianFourImageLink);
                                        params.put("guardian_four_date_of_birth", guardianFourDateOfBirth);
                                        params.put("guardian_four_sex", guardianFourSex);
                                        params.put("guardian_four_email_address", guardianFourEmailAddress);
                                        params.put("guardian_four_local_address", guardianFourLocalAddress);
                                        params.put("guardian_four_phone_number", guardianFourPhoneNumber);
                                        params.put("guardian_four_user_sub_account_type", guardianFourUserSubAccountType);
                                        params.put("guardian_four_can_leave_feedback", String.valueOf(guardianFourCanLeaveFeedback));
                                        params.put("guardian_four_skype_id", guardianFourSkypeId);
                                        params.put("guardian_four_relationship", guardianFourRelationship);

                                        Log.d(TAG, "type " + type);
                                        Log.d(TAG, "student_user_sub_account_type " + studentUserSubAccountType);
                                        Log.d(TAG, "school_student_reg_id " + studentRegId);
                                        Log.d(TAG, "school_div_id " + String.valueOf(schoolDivId));
                                        Log.d(TAG, "school_class_id " + String.valueOf(schoolClassId));
                                        Log.d(TAG, "location_tracking " + String.valueOf(enableLocationTrackingDuringSchoolHours));
                                        Log.d(TAG, "student_has_image " + String.valueOf(studentHasImage));
                                        Log.d(TAG, "student_image_link " + studentImageLink);
                                        Log.d(TAG, "student_abb " + studentAbb);
                                        Log.d(TAG, "student_first_name " + studentFirstName);
                                        Log.d(TAG, "student_middle_name " + studentMiddleName);
                                        Log.d(TAG, "student_last_name " + studentLastName);
                                        Log.d(TAG, "student_sex " + studentSex);
                                        Log.d(TAG, "is_junior " + String.valueOf(isJunior));
                                        Log.d(TAG, "student_email_address " + studentEmailAddress);
                                        Log.d(TAG, "student_phone_number " + studentPhoneNumber);
                                        Log.d(TAG, "student_local_address " + studentLocalAddress);
                                        Log.d(TAG, "skype_id " + skypeId);
                                        Log.d(TAG, "student_receive_sms_notification " + String.valueOf(studentReceiveSmsNotification));
                                        Log.d(TAG, "student_activate_app " + String.valueOf(studentActivateApp));
                                        Log.d(TAG, "can_leave_feedback " + String.valueOf(studentCanLeaveFeedback));

                                        Log.d(TAG, "medical_information_is_uploaded " + String.valueOf(studentMedicalInformationIsUploaded));
                                        Log.d(TAG, "family_doctor_name " + doctorName);
                                        Log.d(TAG, "family_doctor_phone_number " + doctorPhoneNumber);
                                        Log.d(TAG, "blood_group " + bloodGroup);
                                        Log.d(TAG, "allergies " + allergies);
                                        Log.d(TAG, "special_needs " + specialNeeds);
                                        Log.d(TAG, "date_of_birth " + studentDateOfBirth);
                                        Log.d(TAG, "is_deleted " + String.valueOf(isDeleted));

                                        Log.d(TAG, "has_guardian_one " + String.valueOf(hasGuardianOne));
                                        Log.d(TAG, "guardian_one_app_activate " + String.valueOf(guardianOneActivateApp));
                                        Log.d(TAG, "guardian_one_receive_sms_notification " + String.valueOf(guardianOneReceiveSmsNotification));
                                        Log.d(TAG, "guardian_one_first_name " + guardianOneFirstName);
                                        Log.d(TAG, "guardian_one_middle_name " + guardianOneMiddleName);
                                        Log.d(TAG, "guardian_one_last_name " + guardianOneLastName);
                                        Log.d(TAG, "guardian_one_abb " + guardianOneAbb);
                                        Log.d(TAG, "guardian_one_has_image " + String.valueOf(guardianOneHasImage));
                                        Log.d(TAG, "guardian_one_image_link " + guardianOneImageLink);
                                        Log.d(TAG, "guardian_one_date_of_birth " + guardianOneDateOfBirth);
                                        Log.d(TAG, "guardian_one_sex " + guardianOneSex);
                                        Log.d(TAG, "guardian_one_email_address " + guardianOneEmailAddress);
                                        Log.d(TAG, "guardian_one_local_address " + guardianOneLocalAddress);
                                        Log.d(TAG, "guardian_one_phone_number " + guardianOnePhoneNumber);
                                        Log.d(TAG, "guardian_one_user_sub_account_type " + guardianOneUserSubAccountType);
                                        Log.d(TAG, "guardian_one_can_leave_feedback " + String.valueOf(guardianOneCanLeaveFeedback));
                                        Log.d(TAG, "guardian_one_skype_id " + guardianOneSkypeId);
                                        Log.d(TAG, "guardian_one_relationship " + guardianOneRelationship);

                                        Log.d(TAG, "has_guardian_two " + String.valueOf(hasGuardianTwo));
                                        Log.d(TAG, "guardian_two_app_activate " + String.valueOf(guardianTwoActivateApp));
                                        Log.d(TAG, "guardian_two_receive_sms_notification " + String.valueOf(guardianTwoReceiveSmsNotification));
                                        Log.d(TAG, "guardian_two_first_name " + guardianTwoFirstName);
                                        Log.d(TAG, "guardian_two_middle_name " + guardianTwoMiddleName);
                                        Log.d(TAG, "guardian_two_last_name " + guardianTwoLastName);
                                        Log.d(TAG, "guardian_two_abb " + guardianTwoAbb);
                                        Log.d(TAG, "guardian_two_has_image " + String.valueOf(guardianTwoHasImage));
                                        Log.d(TAG, "guardian_two_image_link " + guardianTwoImageLink);
                                        Log.d(TAG, "guardian_two_date_of_birth " + guardianTwoDateOfBirth);
                                        Log.d(TAG, "guardian_two_sex " + guardianTwoSex);
                                        Log.d(TAG, "guardian_two_email_address " + guardianTwoEmailAddress);
                                        Log.d(TAG, "guardian_two_local_address " + guardianTwoLocalAddress);
                                        Log.d(TAG, "guardian_two_phone_number " + guardianTwoPhoneNumber);
                                        Log.d(TAG, "guardian_two_user_sub_account_type " + guardianTwoUserSubAccountType);
                                        Log.d(TAG, "guardian_two_can_leave_feedback " + String.valueOf(guardianTwoCanLeaveFeedback));
                                        Log.d(TAG, "guardian_two_skype_id " + guardianTwoSkypeId);
                                        Log.d(TAG, "guardian_two_relationship " + guardianTwoRelationship);

                                        Log.d(TAG, "has_guardian_three " + String.valueOf(hasGuardianThree));
                                        Log.d(TAG, "guardian_three_app_activate " + String.valueOf(guardianThreeActivateApp));
                                        Log.d(TAG, "guardian_three_receive_sms_notification " + String.valueOf(guardianThreeReceiveSmsNotification));
                                        Log.d(TAG, "guardian_three_first_name " + guardianThreeFirstName);
                                        Log.d(TAG, "guardian_three_middle_name " + guardianThreeMiddleName);
                                        Log.d(TAG, "guardian_three_last_name " + guardianThreeLastName);
                                        Log.d(TAG, "guardian_three_abb " + guardianThreeAbb);
                                        Log.d(TAG, "guardian_three_has_image " + String.valueOf(guardianThreeHasImage));
                                        Log.d(TAG, "guardian_three_image_link " + guardianThreeImageLink);
                                        Log.d(TAG, "guardian_three_date_of_birth " + guardianThreeDateOfBirth);
                                        Log.d(TAG, "guardian_three_sex " + guardianThreeSex);
                                        Log.d(TAG, "guardian_three_email_address " + guardianThreeEmailAddress);
                                        Log.d(TAG, "guardian_three_local_address " + guardianThreeLocalAddress);
                                        Log.d(TAG, "guardian_three_phone_number " + guardianThreePhoneNumber);
                                        Log.d(TAG, "guardian_three_user_sub_account_type " + guardianThreeUserSubAccountType);
                                        Log.d(TAG, "guardian_three_can_leave_feedback " + String.valueOf(guardianThreeCanLeaveFeedback));
                                        Log.d(TAG, "guardian_three_skype_id " + guardianThreeSkypeId);
                                        Log.d(TAG, "guardian_three_relationship " + guardianThreeRelationship);

                                        Log.d(TAG, "has_guardian_four " + String.valueOf(hasGuardianFour));
                                        Log.d(TAG, "guardian_four_app_activate " + String.valueOf(guardianFourActivateApp));
                                        Log.d(TAG, "guardian_four_receive_sms_notification " + String.valueOf(guardianFourReceiveSmsNotification));
                                        Log.d(TAG, "guardian_four_first_name " + guardianFourFirstName);
                                        Log.d(TAG, "guardian_four_middle_name " + guardianFourMiddleName);
                                        Log.d(TAG, "guardian_four_last_name " + guardianFourLastName);
                                        Log.d(TAG, "guardian_four_abb " + guardianFourAbb);
                                        Log.d(TAG, "guardian_four_has_image " + String.valueOf(guardianFourHasImage));
                                        Log.d(TAG, "guardian_four_image_link " + guardianFourImageLink);
                                        Log.d(TAG, "guardian_four_date_of_birth " + guardianFourDateOfBirth);
                                        Log.d(TAG, "guardian_four_sex " + guardianFourSex);
                                        Log.d(TAG, "guardian_four_email_address " + guardianFourEmailAddress);
                                        Log.d(TAG, "guardian_four_local_address " + guardianFourLocalAddress);
                                        Log.d(TAG, "guardian_four_phone_number " + guardianFourPhoneNumber);
                                        Log.d(TAG, "guardian_four_user_sub_account_type " + guardianFourUserSubAccountType);
                                        Log.d(TAG, "guardian_four_can_leave_feedback " + String.valueOf(guardianFourCanLeaveFeedback));
                                        Log.d(TAG, "guardian_four_skype_id " + guardianFourSkypeId);
                                        Log.d(TAG, "guardian_four_relationship " + guardianFourRelationship);
                                        return params;
                                    }
                                };

                                stringRequest.setRetryPolicy(new RetryPolicy() {
                                    @Override
                                    public int getCurrentTimeout() {
                                        Log.d(TAG, "getCurrentTimeout called");
                                        return VOLLEY_TIME_OUT_20_SECONDS;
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
                                        Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                                        if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0){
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
                } else {
                    finish();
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
                    fabStudentSubjects.show();
                    fabDocuments.show();
                } else {
                    canEdit = true;
                    setSnackbar("Editing enabled", "warning");
                    fabStudentSubjects.hide();
                    fabDocuments.hide();
                }
                changesMade = true;
                setViews(view.getContext());
            }
        });

        fabStudentSubjects.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), StudentSubjectsListActivity.class);
                launchNewIntent.putExtra("activity_title", studentName + "'s subjects");
                launchNewIntent.putExtra("student_id", studentId);
                view.getContext().startActivity(launchNewIntent);
            }
        });

        fabDocuments.setBackgroundColor(ContextCompat.getColor(this,ColorProvider.ColorPrimary("Student")));
        fabDocuments.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchConnectionDocuments = new Intent(view.getContext(), EmployeeStudentDocumentsListActivity.class);
                launchConnectionDocuments.putExtra("document_user_id", studentId);
                launchConnectionDocuments.putExtra("activity_title", "Documents of "+studentFirstName+" "+studentLastName);
                launchConnectionDocuments.putExtra("is_student", 1);
                launchConnectionDocuments.putExtra("user_name", studentFirstName+" "+studentLastName);
                view.getContext().startActivity(launchConnectionDocuments);
            }
        });

        if (type.equalsIgnoreCase("create")) {
            canEdit = true;
            activityTitle = "Create a student";
        } else {
            /*Get individual division*/
            studentId = getIntent().getIntExtra("student_id", 0);
            studentName = getIntent().getStringExtra("activity_title");
            activityTitle = "Edit - " + studentName;
            if (studentId > 0) {
                progressDialog = new ProgressDialog(CreateEditViewManageUsersStudentActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching student details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + STUDENT_GET_INDIVIDUAL_STUDENT;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response STUDENT_GET_INDIVIDUAL_STUDENT " + response);
                            onResponseCall(context,response);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get student details. Please try again", "info");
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

                            params.put("student_id", String.valueOf(studentId));
                            Log.d(TAG, "student_id " + String.valueOf(studentId));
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
                            Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                            if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS){
                                snackbar.setDuration(10000);
                                setSnackbar("Something went wrong here ", "info");
                                snackbar.setDuration(2000);
                                throw error;
                            }else{
                                setSnackbar("Retrying. Attempt number - "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER), "info");
                            }
                        }
                    });
                    MySingleton.getInstance(this).addToRequestQueue(gZipRequest);
                }else{
                    StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response STUDENT_GET_INDIVIDUAL_STUDENT " + response);
                            onResponseCall(context,response);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get student details. Please try again", "info");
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

                            params.put("student_id", String.valueOf(studentId));
                            Log.d(TAG, "student_id " + String.valueOf(studentId));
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
                            Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                            if(VOLLEY_CONNECTION_ATTEMPT_NUMBER > VOLLEY_MAX_ATTEMPTS){
                                snackbar.setDuration(10000);
                                setSnackbar("Something went wrong here ", "info");
                                snackbar.setDuration(2000);
                                throw error;
                            }else{
                                setSnackbar("Retrying. Attempt number - "+String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER), "info");
                            }
                        }
                    });
                    MySingleton.getInstance(this).addToRequestQueue(stringRequest);
                }
            } else {
                finish();
            }
        }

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
                if (keypadHeight > screenHeight * 0.15) { // 0.15 ratio is perhaps enough to determine keypad height.
                    // keyboard is open
                    fabSend.hide();
                    fabEdit.hide();
                } else {
                    // keyboard is closed
                    fabSend.show();
                    if((USER_ACCOUNT_TYPE.equalsIgnoreCase("main")) ||
                    (USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin"))){
                        if(type.equalsIgnoreCase("create")){
                            fabEdit.hide();
                        }else{
                            fabEdit.show();
                        }
                    }else{
                        fabEdit.hide();
                    }
                }
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }

        setViews(this);
    }

    private void showStudentActivationLimitReachedMessage(final Context context) {
        android.app.AlertDialog.Builder builder = new android.app.AlertDialog.Builder(context);
        builder.setTitle("Student app activation limit reached !");
        builder.setMessage("Your current Aya plan allows for only 25 students with the app activated.\n" +
                "This student has been added to your institute.\n" +
                "But to activate the app for this student you'll have to change your plan" +
                "\n\nDo you want to change your plan right now ?");
        builder.setNegativeButton("NO",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog,
                                        int which) {
                        dialog.dismiss();
                        finish();
                    }
                });
        builder.setPositiveButton("YES",
                new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog,
                                        int which) {
                        dialog.dismiss();
                        Intent intent = new Intent(context, CreateEditClientShamikActivity.class);
                        intent.putExtra("type","create");
                        intent.putExtra("has_subtitle",false);
                        intent.putExtra("has_circle",false);
                        intent.putExtra("has_circle_image",false);
                        intent.putExtra("pre_select_billing",true);
                        intent.putExtra("activity_title","Create new support request");
                        overridePendingTransition(R.anim.open_next, R.anim.close_main);
                        startActivity(intent);
                        finish();
                    }
                });
        builder.show();
    }

    private void pickGuardianFourSquareImageFromGallery() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermission(Manifest.permission.READ_EXTERNAL_STORAGE,
                    getString(R.string.permission_read_storage_rationale),
                    REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION);
        } else {
            Intent intent = new Intent();
            intent.setType("image/*");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(intent, getString(R.string.label_select_picture)), REQUEST_SQUARE_GUARDIAN_FOUR_SELECT_PICTURE);
        }
    }

    private void pickGuardianThreeSquareImageFromGallery() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermission(Manifest.permission.READ_EXTERNAL_STORAGE,
                    getString(R.string.permission_read_storage_rationale),
                    REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION);
        } else {
            Intent intent = new Intent();
            intent.setType("image/*");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(intent, getString(R.string.label_select_picture)), REQUEST_SQUARE_GUARDIAN_THREE_SELECT_PICTURE);
        }
    }

    private void pickGuardianTwoSquareImageFromGallery() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermission(Manifest.permission.READ_EXTERNAL_STORAGE,
                    getString(R.string.permission_read_storage_rationale),
                    REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION);
        } else {
            Intent intent = new Intent();
            intent.setType("image/*");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(intent, getString(R.string.label_select_picture)), REQUEST_SQUARE_GUARDIAN_TWO_SELECT_PICTURE);
        }
    }

    private void pickGuardianOneSquareImageFromGallery() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermission(Manifest.permission.READ_EXTERNAL_STORAGE,
                    getString(R.string.permission_read_storage_rationale),
                    REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION);
        } else {
            Intent intent = new Intent();
            intent.setType("image/*");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(intent, getString(R.string.label_select_picture)), REQUEST_SQUARE_GUARDIAN_ONE_SELECT_PICTURE);
        }
    }

    private void onResponseCall(Context context,String response){
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualStudentModel individualStudentModel;

        if (response != null && !response.isEmpty()) {
            IndividualStudentObjectModel individualStudentObjectModel = mGson.fromJson(response, IndividualStudentObjectModel.class);
            error = individualStudentObjectModel.isError();
            if (error) {
                setSnackbar("Unable to get student details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                individualStudentModel = individualStudentObjectModel.getIndividualStudentModel();
                if (individualStudentModel != null) {
                    /*Set model variables and call setView*/
                    studentUserSubAccountType = individualStudentModel.getStudentUserSubAccountType();
                    studentRegId = individualStudentModel.getSchoolStudentRegId();
                    enableLocationTrackingDuringSchoolHours = individualStudentModel.getLocationTracking();
                    studentHasImage = individualStudentModel.getStudentHasImage();
                    studentImageLink = individualStudentModel.getStudentImageLink();
                    studentAbb = individualStudentModel.getStudentAbb();
                    studentFirstName = individualStudentModel.getStudentFirstName();
                    studentMiddleName = individualStudentModel.getStudentMiddleName();
                    studentLastName = individualStudentModel.getStudentLastName();
                    studentSex = individualStudentModel.getStudentSex();
                    isJunior = individualStudentModel.getIsJunior();
                    studentEmailAddress = individualStudentModel.getStudentEmailAddress();
                    studentPhoneNumber = individualStudentModel.getStudentPhoneNumber();
                    studentLocalAddress = individualStudentModel.getStudentLocalAddress();
                    studentReceiveSmsNotification = individualStudentModel.getStudentReceiveSmsNotification();
                    studentActivateApp = individualStudentModel.getStudentActivateApp();
                    studentCanLeaveFeedback = individualStudentModel.getStudentCanLeaveFeedback();
                    skypeId = individualStudentModel.getSkypeId();

                    studentMedicalInformationIsUploaded = individualStudentModel.getMedicalInformationIsUploaded();
                    doctorName = individualStudentModel.getFamilyDoctorName();
                    doctorPhoneNumber = individualStudentModel.getFamilyDoctorPhoneNumber();
                    bloodGroup = individualStudentModel.getBloodGroup();
                    allergies = individualStudentModel.getAllergies();
                    specialNeeds = individualStudentModel.getSpecialNeeds();
                    studentDateOfBirth = individualStudentModel.getDateOfBirth();
                    isDeleted = individualStudentModel.getIsDeleted();

                    schoolClassId = individualStudentModel.getSchoolClassId();
                    classTitle = individualStudentModel.getClassName();
                    classAbb = individualStudentModel.getClassAbb();
                    classHasImage = individualStudentModel.getClassHasImage();
                    classImageLink = individualStudentModel.getClassImageLink();

                    schoolDivId = individualStudentModel.getSchoolDivId();
                    divisionName = individualStudentModel.getDivisionName();
                    divisionAbb = individualStudentModel.getDivisionAbb();
                    divisionHasImage = individualStudentModel.getDivisionHasImage();
                    divisionImageLink = individualStudentModel.getDivisionImageLink();

                    isMonitor = individualStudentModel.getIsMonitor();

                    schoolId = individualStudentModel.getSchoolId();
                    schoolName = individualStudentModel.getSchoolName();
                    schoolAbb = individualStudentModel.getSchoolAbb();
                    schoolHasImage = individualStudentModel.getSchoolHasImage();
                    schoolImageLink = individualStudentModel.getSchoolImageLink();

                    courseId = individualStudentModel.getCourseId();
                    courseName = individualStudentModel.getCourseName();
                    courseAbb = individualStudentModel.getCourseAbb();
                    courseHasImage = individualStudentModel.getCourseHasImage();
                    courseImageLink = individualStudentModel.getCourseImageLink();

                    courseYearId = individualStudentModel.getCourseYearId();
                    courseYearName = individualStudentModel.getCourseYearName();
                    courseYearAbb = individualStudentModel.getCourseYearAbb();
                    courseYearHasImage = individualStudentModel.getCourseYearHasImage();
                    courseYearImageLink = individualStudentModel.getCourseYearImageLink();

                    hasGuardianOne = individualStudentModel.getHasGuardianOne();
                    guardianOneActivateApp = individualStudentModel.getGuardianOneAppActivate();
                    guardianOneReceiveSmsNotification = individualStudentModel.getGuardianOneReceiveSmsNotification();
                    guardianOneFirstName = individualStudentModel.getGuardianOneFirstName();
                    guardianOneMiddleName = individualStudentModel.getGuardianOneMiddleName();
                    guardianOneLastName = individualStudentModel.getGuardianOneLastName();
                    guardianOneAbb = individualStudentModel.getGuardianOneAbb();
                    guardianOneHasImage = individualStudentModel.getGuardianOneHasImage();
                    guardianOneImageLink = individualStudentModel.getGuardianOneImageLink();
                    guardianOneDateOfBirth = individualStudentModel.getGuardianOneDateOfBirth();
                    guardianOneSex = individualStudentModel.getGuardianOneSex();
                    guardianOneEmailAddress = individualStudentModel.getGuardianOneEmailAddress();
                    guardianOneLocalAddress = individualStudentModel.getGuardianOneLocalAddress();
                    guardianOnePhoneNumber = individualStudentModel.getGuardianOnePhoneNumber();
                    guardianOneUserSubAccountType = individualStudentModel.getGuardianOneUserSubAccountType();
                    guardianOneCanLeaveFeedback = individualStudentModel.getGuardianOneCanLeaveFeedback();
                    guardianOneSkypeId = individualStudentModel.getGuardianOneSkypeId();
                    guardianOneRelationship = individualStudentModel.getGuardianOneRelationship();

                    hasGuardianTwo = individualStudentModel.getHasGuardianTwo();
                    guardianTwoActivateApp = individualStudentModel.getGuardianTwoAppActivate();
                    guardianTwoReceiveSmsNotification = individualStudentModel.getGuardianTwoReceiveSmsNotification();
                    guardianTwoFirstName = individualStudentModel.getGuardianTwoFirstName();
                    guardianTwoMiddleName = individualStudentModel.getGuardianTwoMiddleName();
                    guardianTwoLastName = individualStudentModel.getGuardianTwoLastName();
                    guardianTwoAbb = individualStudentModel.getGuardianTwoAbb();
                    guardianTwoHasImage = individualStudentModel.getGuardianTwoHasImage();
                    guardianTwoImageLink = individualStudentModel.getGuardianTwoImageLink();
                    guardianTwoDateOfBirth = individualStudentModel.getGuardianTwoDateOfBirth();
                    guardianTwoSex = individualStudentModel.getGuardianTwoSex();
                    guardianTwoEmailAddress = individualStudentModel.getGuardianTwoEmailAddress();
                    guardianTwoLocalAddress = individualStudentModel.getGuardianTwoLocalAddress();
                    guardianTwoPhoneNumber = individualStudentModel.getGuardianTwoPhoneNumber();
                    guardianTwoUserSubAccountType = individualStudentModel.getGuardianTwoUserSubAccountType();
                    guardianTwoCanLeaveFeedback = individualStudentModel.getGuardianTwoCanLeaveFeedback();
                    guardianTwoSkypeId = individualStudentModel.getGuardianTwoSkypeId();
                    guardianTwoRelationship = individualStudentModel.getGuardianTwoRelationship();

                    hasGuardianThree = individualStudentModel.getHasGuardianThree();
                    guardianThreeActivateApp = individualStudentModel.getGuardianThreeAppActivate();
                    guardianThreeReceiveSmsNotification = individualStudentModel.getGuardianThreeReceiveSmsNotification();
                    guardianThreeFirstName = individualStudentModel.getGuardianThreeFirstName();
                    guardianThreeMiddleName = individualStudentModel.getGuardianThreeMiddleName();
                    guardianThreeLastName = individualStudentModel.getGuardianThreeLastName();
                    guardianThreeAbb = individualStudentModel.getGuardianThreeAbb();
                    guardianThreeHasImage = individualStudentModel.getGuardianThreeHasImage();
                    guardianThreeImageLink = individualStudentModel.getGuardianThreeImageLink();
                    guardianThreeDateOfBirth = individualStudentModel.getGuardianThreeDateOfBirth();
                    guardianThreeSex = individualStudentModel.getGuardianThreeSex();
                    guardianThreeEmailAddress = individualStudentModel.getGuardianThreeEmailAddress();
                    guardianThreeLocalAddress = individualStudentModel.getGuardianThreeLocalAddress();
                    guardianThreePhoneNumber = individualStudentModel.getGuardianThreePhoneNumber();
                    guardianThreeUserSubAccountType = individualStudentModel.getGuardianThreeUserSubAccountType();
                    guardianThreeCanLeaveFeedback = individualStudentModel.getGuardianThreeCanLeaveFeedback();
                    guardianThreeSkypeId = individualStudentModel.getGuardianThreeSkypeId();
                    guardianThreeRelationship = individualStudentModel.getGuardianThreeRelationship();

                    hasGuardianFour = individualStudentModel.getHasGuardianFour();
                    guardianFourActivateApp = individualStudentModel.getGuardianFourAppActivate();
                    guardianFourReceiveSmsNotification = individualStudentModel.getGuardianFourReceiveSmsNotification();
                    guardianFourFirstName = individualStudentModel.getGuardianFourFirstName();
                    guardianFourMiddleName = individualStudentModel.getGuardianFourMiddleName();
                    guardianFourLastName = individualStudentModel.getGuardianFourLastName();
                    guardianFourAbb = individualStudentModel.getGuardianFourAbb();
                    guardianFourHasImage = individualStudentModel.getGuardianFourHasImage();
                    guardianFourImageLink = individualStudentModel.getGuardianFourImageLink();
                    guardianFourDateOfBirth = individualStudentModel.getGuardianFourDateOfBirth();
                    guardianFourSex = individualStudentModel.getGuardianFourSex();
                    guardianFourEmailAddress = individualStudentModel.getGuardianFourEmailAddress();
                    guardianFourLocalAddress = individualStudentModel.getGuardianFourLocalAddress();
                    guardianFourPhoneNumber = individualStudentModel.getGuardianFourPhoneNumber();
                    guardianFourUserSubAccountType = individualStudentModel.getGuardianFourUserSubAccountType();
                    guardianFourCanLeaveFeedback = individualStudentModel.getGuardianFourCanLeaveFeedback();
                    guardianFourSkypeId = individualStudentModel.getGuardianFourSkypeId();
                    guardianFourRelationship = individualStudentModel.getGuardianFourRelationship();

                    rollNumber = individualStudentModel.getRollNumber();

                    isDeleted = individualStudentModel.getIsDeleted();
                    createdByName = individualStudentModel.getCreatedByUserName();
                    createdByHasImage = individualStudentModel.getCreatedByUserHasImage();
                    createdByUserImageLink = individualStudentModel.getCreatedByUserImageLink();
                    createdByAbb = individualStudentModel.getCreatedByUserAbb();
                    createdByUserSubAccountType = individualStudentModel.getCreatedByUserSubAccountType();
                    createdByDate = individualStudentModel.getDateCreated();
                    createdByDateTag = individualStudentModel.getDateModified();

                    if (schoolClassId != 0) {
                        schoolClassSelected = true;
                    } else {
                        schoolClassSelected = false;
                    }

                    if (schoolDivId != 0) {
                        schoolDivSelected = true;
                    } else {
                        schoolDivSelected = false;
                    }

                    setViews(context);
                    progressDialog.dismiss();
                } else {
                    setSnackbar("Unable to get student details. Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get student details. Please try again", "info");
            progressDialog.dismiss();
            finish();
        }
    }

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewClass.setVisibility(VISIBLE);
            cardViewDivision.setVisibility(VISIBLE);

            cardViewSchool.setVisibility(GONE);
            cardViewCourse.setVisibility(GONE);
            cardViewCourseYear.setVisibility(GONE);
            cardViewProfileSettings.setVisibility(VISIBLE);
            cardViewMedicalInformation.setVisibility(VISIBLE);
            cardViewGuardianOne.setVisibility(VISIBLE);
            cardViewGuardianTwo.setVisibility(VISIBLE);
            cardViewGuardianThree.setVisibility(VISIBLE);
            cardViewGuardianFour.setVisibility(VISIBLE);

            cardViewDelete.setVisibility(GONE);
            cardViewCreatedBy.setVisibility(GONE);

            fabEdit.hide();
            fabStudentSubjects.hide();
            fabDocuments.hide();

            textViewIsMonitor.setVisibility(GONE);
            textViewRollNumber.setVisibility(GONE);
        } else {
            cardViewImage.setVisibility(VISIBLE);
            cardViewDetails.setVisibility(VISIBLE);
            cardViewClass.setVisibility(VISIBLE);
            cardViewDivision.setVisibility(VISIBLE);

            cardViewSchool.setVisibility(VISIBLE);
            cardViewCourse.setVisibility(VISIBLE);
            cardViewCourseYear.setVisibility(VISIBLE);
            cardViewProfileSettings.setVisibility(VISIBLE);
            cardViewMedicalInformation.setVisibility(VISIBLE);
            cardViewGuardianOne.setVisibility(VISIBLE);
            cardViewGuardianTwo.setVisibility(VISIBLE);
            cardViewGuardianThree.setVisibility(VISIBLE);
            cardViewGuardianFour.setVisibility(VISIBLE);

            cardViewDelete.setVisibility(VISIBLE);
            cardViewCreatedBy.setVisibility(VISIBLE);

            fabEdit.show();

            textViewRollNumber.setVisibility(VISIBLE);
            textViewIsMonitor.setVisibility(VISIBLE);
        }

        if (canEdit) {
            checkBoxHasImage.setEnabled(true);
            checkBoxDelete.setEnabled(true);
            checkBoxEnableLocationTracking.setEnabled(true);
            checkBoxIsJunior.setEnabled(true);
            checkBoxStudentReceiveSmsNotification.setEnabled(true);
            checkBoxStudentActivateApp.setEnabled(true);
            checkBoxStudentCanLeaveFeedback.setEnabled(true);
            checkBoxMedicalInformationIsUploaded.setEnabled(true);
            checkBoxHasGuardianOne.setEnabled(true);
            checkBoxGuardianOneHasImage.setEnabled(true);
            checkBoxGuardianOneCanLeaveFeedback.setEnabled(true);
            checkBoxGuardianOneReceiveSmsNotification.setEnabled(true);
            checkBoxGuardianOneActivateApp.setEnabled(true);
            checkBoxHasGuardianTwo.setEnabled(true);
            checkBoxGuardianTwoHasImage.setEnabled(true);
            checkBoxGuardianTwoCanLeaveFeedback.setEnabled(true);
            checkBoxGuardianTwoReceiveSmsNotification.setEnabled(true);
            checkBoxGuardianTwoActivateApp.setEnabled(true);
            checkBoxHasGuardianThree.setEnabled(true);
            checkBoxGuardianThreeHasImage.setEnabled(true);
            checkBoxGuardianThreeCanLeaveFeedback.setEnabled(true);
            checkBoxGuardianThreeReceiveSmsNotification.setEnabled(true);
            checkBoxGuardianThreeActivateApp.setEnabled(true);
            checkBoxHasGuardianFour.setEnabled(true);
            checkBoxGuardianFourHasImage.setEnabled(true);
            checkBoxGuardianFourCanLeaveFeedback.setEnabled(true);
            checkBoxGuardianFourReceiveSmsNotification.setEnabled(true);
            checkBoxGuardianFourActivateApp.setEnabled(true);

            textInputLayoutFirstName.setEnabled(true);
            textInputLayoutMiddleName.setEnabled(true);
            textInputLayoutLastName.setEnabled(true);
            textInputLayoutAbb.setEnabled(true);
            textInputLayoutStudentDateOfBirth.setEnabled(true);
            textInputLayoutStudentRegId.setEnabled(true);
            textInputLayoutPhoneNumber.setEnabled(true);
            textInputLayoutEmailAddress.setEnabled(true);
            textInputLayoutLocalAddress.setEnabled(true);
            textInputLayoutSkypeId.setEnabled(true);

            textInputLayoutDoctorName.setEnabled(true);
            textInputLayoutDoctorPhoneNumber.setEnabled(true);
            textInputLayoutAllergies.setEnabled(true);
            textInputLayoutSpecialNeeds.setEnabled(true);

            textInputLayoutGuardianOneFirstName.setEnabled(true);
            textInputLayoutGuardianOneMiddleName.setEnabled(true);
            textInputLayoutGuardianOneLastName.setEnabled(true);
            textInputLayoutGuardianOneAbb.setEnabled(true);
            textInputLayoutGuardianOneDateOfBirth.setEnabled(true);
            textInputLayoutGuardianOnePhoneNumber.setEnabled(true);
            textInputLayoutGuardianOneEmailAddress.setEnabled(true);
            textInputLayoutGuardianOneLocalAddress.setEnabled(true);
            textInputLayoutGuardianOneSkypeId.setEnabled(true);
            textInputLayoutGuardianOneRelationship.setEnabled(true);

            textInputLayoutGuardianTwoFirstName.setEnabled(true);
            textInputLayoutGuardianTwoMiddleName.setEnabled(true);
            textInputLayoutGuardianTwoLastName.setEnabled(true);
            textInputLayoutGuardianTwoAbb.setEnabled(true);
            textInputLayoutGuardianTwoDateOfBirth.setEnabled(true);
            textInputLayoutGuardianTwoPhoneNumber.setEnabled(true);
            textInputLayoutGuardianTwoEmailAddress.setEnabled(true);
            textInputLayoutGuardianTwoLocalAddress.setEnabled(true);
            textInputLayoutGuardianTwoSkypeId.setEnabled(true);
            textInputLayoutGuardianTwoRelationship.setEnabled(true);

            textInputLayoutGuardianThreeFirstName.setEnabled(true);
            textInputLayoutGuardianThreeMiddleName.setEnabled(true);
            textInputLayoutGuardianThreeLastName.setEnabled(true);
            textInputLayoutGuardianThreeAbb.setEnabled(true);
            textInputLayoutGuardianThreeDateOfBirth.setEnabled(true);
            textInputLayoutGuardianThreePhoneNumber.setEnabled(true);
            textInputLayoutGuardianThreeEmailAddress.setEnabled(true);
            textInputLayoutGuardianThreeLocalAddress.setEnabled(true);
            textInputLayoutGuardianThreeSkypeId.setEnabled(true);
            textInputLayoutGuardianThreeRelationship.setEnabled(true);

            textInputLayoutGuardianFourFirstName.setEnabled(true);
            textInputLayoutGuardianFourMiddleName.setEnabled(true);
            textInputLayoutGuardianFourLastName.setEnabled(true);
            textInputLayoutGuardianFourAbb.setEnabled(true);
            textInputLayoutGuardianFourDateOfBirth.setEnabled(true);
            textInputLayoutGuardianFourPhoneNumber.setEnabled(true);
            textInputLayoutGuardianFourEmailAddress.setEnabled(true);
            textInputLayoutGuardianFourLocalAddress.setEnabled(true);
            textInputLayoutGuardianFourSkypeId.setEnabled(true);
            textInputLayoutGuardianFourRelationship.setEnabled(true);

            AnimationHelper.expand(buttonSelectClass);
            buttonSelectClass.setEnabled(true);

            AnimationHelper.expand(buttonSelectDivision);
            buttonSelectDivision.setEnabled(true);

            editTextFirstName.setEnabled(true);
            editTextMiddleName.setEnabled(true);
            editTextLastName.setEnabled(true);
            editTextAbb.setEnabled(true);
            editTextStudentDateOfBirth.setEnabled(true);
            editTextStudentRegId.setEnabled(true);
            editTextPhoneNumber.setEnabled(true);
            editTextEmailAddress.setEnabled(true);
            editTextLocalAddress.setEnabled(true);
            editTextSkypeId.setEnabled(true);

            editTextDoctorName.setEnabled(true);
            editTextDoctorPhoneNumber.setEnabled(true);
            editTextAllergies.setEnabled(true);
            editTextSpecialNeeds.setEnabled(true);

            editTextGuardianOneFirstName.setEnabled(true);
            editTextGuardianOneMiddleName.setEnabled(true);
            editTextGuardianOneLastName.setEnabled(true);
            editTextGuardianOneAbb.setEnabled(true);
            editTextGuardianOneDateOfBirth.setEnabled(true);
            editTextGuardianOnePhoneNumber.setEnabled(true);
            editTextGuardianOneEmailAddress.setEnabled(true);
            editTextGuardianOneLocalAddress.setEnabled(true);
            editTextGuardianOneSkypeId.setEnabled(true);
            editTextGuardianOneRelationship.setEnabled(true);

            editTextGuardianTwoFirstName.setEnabled(true);
            editTextGuardianTwoMiddleName.setEnabled(true);
            editTextGuardianTwoLastName.setEnabled(true);
            editTextGuardianTwoAbb.setEnabled(true);
            editTextGuardianTwoDateOfBirth.setEnabled(true);
            editTextGuardianTwoPhoneNumber.setEnabled(true);
            editTextGuardianTwoEmailAddress.setEnabled(true);
            editTextGuardianTwoLocalAddress.setEnabled(true);
            editTextGuardianTwoSkypeId.setEnabled(true);
            editTextGuardianTwoRelationship.setEnabled(true);

            editTextGuardianThreeFirstName.setEnabled(true);
            editTextGuardianThreeMiddleName.setEnabled(true);
            editTextGuardianThreeLastName.setEnabled(true);
            editTextGuardianThreeAbb.setEnabled(true);
            editTextGuardianThreeDateOfBirth.setEnabled(true);
            editTextGuardianThreePhoneNumber.setEnabled(true);
            editTextGuardianThreeEmailAddress.setEnabled(true);
            editTextGuardianThreeLocalAddress.setEnabled(true);
            editTextGuardianThreeSkypeId.setEnabled(true);
            editTextGuardianThreeRelationship.setEnabled(true);

            editTextGuardianFourFirstName.setEnabled(true);
            editTextGuardianFourMiddleName.setEnabled(true);
            editTextGuardianFourLastName.setEnabled(true);
            editTextGuardianFourAbb.setEnabled(true);
            editTextGuardianFourDateOfBirth.setEnabled(true);
            editTextGuardianFourPhoneNumber.setEnabled(true);
            editTextGuardianFourEmailAddress.setEnabled(true);
            editTextGuardianFourLocalAddress.setEnabled(true);
            editTextGuardianFourSkypeId.setEnabled(true);
            editTextGuardianFourRelationship.setEnabled(true);

            circleImageView.setClickable(true);

            spinnerBloodGroup.setEnabled(true);
            spinnerStudentSex.setEnabled(true);
            spinnerGuardianOneSex.setEnabled(true);
            spinnerGuardianTwoSex.setEnabled(true);
            spinnerGuardianThreeSex.setEnabled(true);
            spinnerGuardianFourSex.setEnabled(true);

            fabEdit.setBackgroundColor(
                    ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxHasImage.setEnabled(false);
            checkBoxDelete.setEnabled(false);
            checkBoxEnableLocationTracking.setEnabled(false);
            checkBoxIsJunior.setEnabled(false);
            checkBoxStudentReceiveSmsNotification.setEnabled(false);
            checkBoxStudentActivateApp.setEnabled(false);
            checkBoxStudentCanLeaveFeedback.setEnabled(false);
            checkBoxMedicalInformationIsUploaded.setEnabled(false);
            checkBoxHasGuardianOne.setEnabled(false);
            checkBoxGuardianOneHasImage.setEnabled(false);
            checkBoxGuardianOneCanLeaveFeedback.setEnabled(false);
            checkBoxGuardianOneReceiveSmsNotification.setEnabled(false);
            checkBoxGuardianOneActivateApp.setEnabled(false);
            checkBoxHasGuardianTwo.setEnabled(false);
            checkBoxGuardianTwoHasImage.setEnabled(false);
            checkBoxGuardianTwoCanLeaveFeedback.setEnabled(false);
            checkBoxGuardianTwoReceiveSmsNotification.setEnabled(false);
            checkBoxGuardianTwoActivateApp.setEnabled(false);
            checkBoxHasGuardianThree.setEnabled(false);
            checkBoxGuardianThreeHasImage.setEnabled(false);
            checkBoxGuardianThreeCanLeaveFeedback.setEnabled(false);
            checkBoxGuardianThreeReceiveSmsNotification.setEnabled(false);
            checkBoxGuardianThreeActivateApp.setEnabled(false);
            checkBoxHasGuardianFour.setEnabled(false);
            checkBoxGuardianFourHasImage.setEnabled(false);
            checkBoxGuardianFourCanLeaveFeedback.setEnabled(false);
            checkBoxGuardianFourReceiveSmsNotification.setEnabled(false);
            checkBoxGuardianFourActivateApp.setEnabled(false);

            textInputLayoutFirstName.setEnabled(false);
            textInputLayoutMiddleName.setEnabled(false);
            textInputLayoutLastName.setEnabled(false);
            textInputLayoutAbb.setEnabled(false);
            textInputLayoutStudentDateOfBirth.setEnabled(false);
            textInputLayoutStudentRegId.setEnabled(false);
            textInputLayoutPhoneNumber.setEnabled(false);
            textInputLayoutEmailAddress.setEnabled(false);
            textInputLayoutLocalAddress.setEnabled(false);
            textInputLayoutSkypeId.setEnabled(false);

            textInputLayoutDoctorName.setEnabled(false);
            textInputLayoutDoctorPhoneNumber.setEnabled(false);
            textInputLayoutAllergies.setEnabled(false);
            textInputLayoutSpecialNeeds.setEnabled(false);

            textInputLayoutGuardianOneFirstName.setEnabled(false);
            textInputLayoutGuardianOneMiddleName.setEnabled(false);
            textInputLayoutGuardianOneLastName.setEnabled(false);
            textInputLayoutGuardianOneAbb.setEnabled(false);
            textInputLayoutGuardianOneDateOfBirth.setEnabled(false);
            textInputLayoutGuardianOnePhoneNumber.setEnabled(false);
            textInputLayoutGuardianOneEmailAddress.setEnabled(false);
            textInputLayoutGuardianOneLocalAddress.setEnabled(false);
            textInputLayoutGuardianOneSkypeId.setEnabled(false);
            textInputLayoutGuardianOneRelationship.setEnabled(false);

            textInputLayoutGuardianTwoFirstName.setEnabled(false);
            textInputLayoutGuardianTwoMiddleName.setEnabled(false);
            textInputLayoutGuardianTwoLastName.setEnabled(false);
            textInputLayoutGuardianTwoAbb.setEnabled(false);
            textInputLayoutGuardianTwoDateOfBirth.setEnabled(false);
            textInputLayoutGuardianTwoPhoneNumber.setEnabled(false);
            textInputLayoutGuardianTwoEmailAddress.setEnabled(false);
            textInputLayoutGuardianTwoLocalAddress.setEnabled(false);
            textInputLayoutGuardianTwoSkypeId.setEnabled(false);
            textInputLayoutGuardianTwoRelationship.setEnabled(false);

            textInputLayoutGuardianThreeFirstName.setEnabled(false);
            textInputLayoutGuardianThreeMiddleName.setEnabled(false);
            textInputLayoutGuardianThreeLastName.setEnabled(false);
            textInputLayoutGuardianThreeAbb.setEnabled(false);
            textInputLayoutGuardianThreeDateOfBirth.setEnabled(false);
            textInputLayoutGuardianThreePhoneNumber.setEnabled(false);
            textInputLayoutGuardianThreeEmailAddress.setEnabled(false);
            textInputLayoutGuardianThreeLocalAddress.setEnabled(false);
            textInputLayoutGuardianThreeSkypeId.setEnabled(false);
            textInputLayoutGuardianThreeRelationship.setEnabled(false);

            textInputLayoutGuardianFourFirstName.setEnabled(false);
            textInputLayoutGuardianFourMiddleName.setEnabled(false);
            textInputLayoutGuardianFourLastName.setEnabled(false);
            textInputLayoutGuardianFourAbb.setEnabled(false);
            textInputLayoutGuardianFourDateOfBirth.setEnabled(false);
            textInputLayoutGuardianFourPhoneNumber.setEnabled(false);
            textInputLayoutGuardianFourEmailAddress.setEnabled(false);
            textInputLayoutGuardianFourLocalAddress.setEnabled(false);
            textInputLayoutGuardianFourSkypeId.setEnabled(false);
            textInputLayoutGuardianFourRelationship.setEnabled(false);

            AnimationHelper.collapse(buttonSelectClass);
            buttonSelectClass.setEnabled(false);

            AnimationHelper.collapse(buttonSelectDivision);
            buttonSelectDivision.setEnabled(false);

            editTextFirstName.setEnabled(false);
            editTextMiddleName.setEnabled(false);
            editTextLastName.setEnabled(false);
            editTextAbb.setEnabled(false);
            editTextStudentDateOfBirth.setEnabled(false);
            editTextStudentRegId.setEnabled(false);
            editTextPhoneNumber.setEnabled(false);
            editTextEmailAddress.setEnabled(false);
            editTextLocalAddress.setEnabled(false);
            editTextSkypeId.setEnabled(false);

            editTextDoctorName.setEnabled(false);
            editTextDoctorPhoneNumber.setEnabled(false);
            editTextAllergies.setEnabled(false);
            editTextSpecialNeeds.setEnabled(false);

            editTextGuardianOneFirstName.setEnabled(false);
            editTextGuardianOneMiddleName.setEnabled(false);
            editTextGuardianOneLastName.setEnabled(false);
            editTextGuardianOneAbb.setEnabled(false);
            editTextGuardianOneDateOfBirth.setEnabled(false);
            editTextGuardianOnePhoneNumber.setEnabled(false);
            editTextGuardianOneEmailAddress.setEnabled(false);
            editTextGuardianOneLocalAddress.setEnabled(false);
            editTextGuardianOneSkypeId.setEnabled(false);
            editTextGuardianOneRelationship.setEnabled(false);

            editTextGuardianTwoFirstName.setEnabled(false);
            editTextGuardianTwoMiddleName.setEnabled(false);
            editTextGuardianTwoLastName.setEnabled(false);
            editTextGuardianTwoAbb.setEnabled(false);
            editTextGuardianTwoDateOfBirth.setEnabled(false);
            editTextGuardianTwoPhoneNumber.setEnabled(false);
            editTextGuardianTwoEmailAddress.setEnabled(false);
            editTextGuardianTwoLocalAddress.setEnabled(false);
            editTextGuardianTwoSkypeId.setEnabled(false);
            editTextGuardianTwoRelationship.setEnabled(false);

            editTextGuardianThreeFirstName.setEnabled(false);
            editTextGuardianThreeMiddleName.setEnabled(false);
            editTextGuardianThreeLastName.setEnabled(false);
            editTextGuardianThreeAbb.setEnabled(false);
            editTextGuardianThreeDateOfBirth.setEnabled(false);
            editTextGuardianThreePhoneNumber.setEnabled(false);
            editTextGuardianThreeEmailAddress.setEnabled(false);
            editTextGuardianThreeLocalAddress.setEnabled(false);
            editTextGuardianThreeSkypeId.setEnabled(false);
            editTextGuardianThreeRelationship.setEnabled(false);

            editTextGuardianFourFirstName.setEnabled(false);
            editTextGuardianFourMiddleName.setEnabled(false);
            editTextGuardianFourLastName.setEnabled(false);
            editTextGuardianFourAbb.setEnabled(false);
            editTextGuardianFourDateOfBirth.setEnabled(false);
            editTextGuardianFourPhoneNumber.setEnabled(false);
            editTextGuardianFourEmailAddress.setEnabled(false);
            editTextGuardianFourLocalAddress.setEnabled(false);
            editTextGuardianFourSkypeId.setEnabled(false);
            editTextGuardianFourRelationship.setEnabled(false);

            circleImageView.setClickable(false);

            spinnerBloodGroup.setEnabled(false);
            spinnerStudentSex.setEnabled(false);
            spinnerGuardianOneSex.setEnabled(false);
            spinnerGuardianTwoSex.setEnabled(false);
            spinnerGuardianThreeSex.setEnabled(false);
            spinnerGuardianFourSex.setEnabled(false);

            fabEdit.setBackgroundColor(
                    ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(
                    ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        textViewActivityTitle.setText(activityTitle);

        if (!studentFirstName.equalsIgnoreCase("")) {
            editTextFirstName.setText(studentFirstName);
        }

        if (!studentMiddleName.equalsIgnoreCase("")) {
            editTextMiddleName.setText(studentMiddleName);
        }

        if (!studentLastName.equalsIgnoreCase("")) {
            editTextLastName.setText(studentLastName);
        }

        if (!studentAbb.equalsIgnoreCase("")) {
            editTextAbb.setText(studentAbb);
        }

        if (!studentDateOfBirth.equalsIgnoreCase("")) {
            editTextStudentDateOfBirth.setText(studentDateOfBirth);
        }

        if (!studentRegId.equalsIgnoreCase("")) {
            editTextStudentRegId.setText(studentRegId);
        }

        if (!studentPhoneNumber.equalsIgnoreCase("")) {
            editTextPhoneNumber.setText(studentPhoneNumber);
        }

        if (!studentEmailAddress.equalsIgnoreCase("")) {
            editTextEmailAddress.setText(studentEmailAddress);
        }

        if (!studentLocalAddress.equalsIgnoreCase("")) {
            editTextLocalAddress.setText(studentLocalAddress);
        }

        if (!skypeId.equalsIgnoreCase("")) {
            editTextSkypeId.setText(skypeId);
        }

        if (!doctorName.equalsIgnoreCase("")) {
            editTextDoctorName.setText(doctorName);
        }

        if (!doctorPhoneNumber.equalsIgnoreCase("")) {
            editTextDoctorPhoneNumber.setText(doctorPhoneNumber);
        }

        if (!allergies.equalsIgnoreCase("")) {
            editTextAllergies.setText(allergies);
        }

        if (!specialNeeds.equalsIgnoreCase("")) {
            editTextSpecialNeeds.setText(specialNeeds);
        }

        

        if (!guardianOneFirstName.equalsIgnoreCase("")) {
            editTextGuardianOneFirstName.setText(guardianOneFirstName);
        }

        if (!guardianOneMiddleName.equalsIgnoreCase("")) {
            editTextGuardianOneMiddleName.setText(guardianOneMiddleName);
        }

        if (!guardianOneLastName.equalsIgnoreCase("")) {
            editTextGuardianOneLastName.setText(guardianOneLastName);
        }

        if (!guardianOneAbb.equalsIgnoreCase("")) {
            editTextGuardianOneAbb.setText(guardianOneAbb);
        }

        if (!guardianOneDateOfBirth.equalsIgnoreCase("")) {
            editTextGuardianOneDateOfBirth.setText(guardianOneDateOfBirth);
        }

        if (!guardianOnePhoneNumber.equalsIgnoreCase("")) {
            editTextGuardianOnePhoneNumber.setText(guardianOnePhoneNumber);
        }

        if (!guardianOneEmailAddress.equalsIgnoreCase("")) {
            editTextGuardianOneEmailAddress.setText(guardianOneEmailAddress);
        }

        if (!guardianOneLocalAddress.equalsIgnoreCase("")) {
            editTextGuardianOneLocalAddress.setText(guardianOneLocalAddress);
        }

        if (!guardianOneSkypeId.equalsIgnoreCase("")) {
            editTextGuardianOneSkypeId.setText(guardianOneSkypeId);
        }
        
        if (!guardianOneRelationship.equalsIgnoreCase("")) {
            editTextGuardianOneRelationship.setText(guardianOneRelationship);
        }


        if (!guardianTwoFirstName.equalsIgnoreCase("")) {
            editTextGuardianTwoFirstName.setText(guardianTwoFirstName);
        }

        if (!guardianTwoMiddleName.equalsIgnoreCase("")) {
            editTextGuardianTwoMiddleName.setText(guardianTwoMiddleName);
        }

        if (!guardianTwoLastName.equalsIgnoreCase("")) {
            editTextGuardianTwoLastName.setText(guardianTwoLastName);
        }

        if (!guardianTwoAbb.equalsIgnoreCase("")) {
            editTextGuardianTwoAbb.setText(guardianTwoAbb);
        }

        if (!guardianTwoDateOfBirth.equalsIgnoreCase("")) {
            editTextGuardianTwoDateOfBirth.setText(guardianTwoDateOfBirth);
        }

        if (!guardianTwoPhoneNumber.equalsIgnoreCase("")) {
            editTextGuardianTwoPhoneNumber.setText(guardianTwoPhoneNumber);
        }

        if (!guardianTwoEmailAddress.equalsIgnoreCase("")) {
            editTextGuardianTwoEmailAddress.setText(guardianTwoEmailAddress);
        }

        if (!guardianTwoLocalAddress.equalsIgnoreCase("")) {
            editTextGuardianTwoLocalAddress.setText(guardianTwoLocalAddress);
        }

        if (!guardianTwoSkypeId.equalsIgnoreCase("")) {
            editTextGuardianTwoSkypeId.setText(guardianTwoSkypeId);
        }

        if (!guardianTwoRelationship.equalsIgnoreCase("")) {
            editTextGuardianTwoRelationship.setText(guardianTwoRelationship);
        }

        
        if (!guardianThreeFirstName.equalsIgnoreCase("")) {
            editTextGuardianThreeFirstName.setText(guardianThreeFirstName);
        }

        if (!guardianThreeMiddleName.equalsIgnoreCase("")) {
            editTextGuardianThreeMiddleName.setText(guardianThreeMiddleName);
        }

        if (!guardianThreeLastName.equalsIgnoreCase("")) {
            editTextGuardianThreeLastName.setText(guardianThreeLastName);
        }

        if (!guardianThreeAbb.equalsIgnoreCase("")) {
            editTextGuardianThreeAbb.setText(guardianThreeAbb);
        }

        if (!guardianThreeDateOfBirth.equalsIgnoreCase("")) {
            editTextGuardianThreeDateOfBirth.setText(guardianThreeDateOfBirth);
        }

        if (!guardianThreePhoneNumber.equalsIgnoreCase("")) {
            editTextGuardianThreePhoneNumber.setText(guardianThreePhoneNumber);
        }

        if (!guardianThreeEmailAddress.equalsIgnoreCase("")) {
            editTextGuardianThreeEmailAddress.setText(guardianThreeEmailAddress);
        }

        if (!guardianThreeLocalAddress.equalsIgnoreCase("")) {
            editTextGuardianThreeLocalAddress.setText(guardianThreeLocalAddress);
        }

        if (!guardianThreeSkypeId.equalsIgnoreCase("")) {
            editTextGuardianThreeSkypeId.setText(guardianThreeSkypeId);
        }

        if (!guardianThreeRelationship.equalsIgnoreCase("")) {
            editTextGuardianThreeRelationship.setText(guardianThreeRelationship);
        }


        if (!guardianFourFirstName.equalsIgnoreCase("")) {
            editTextGuardianFourFirstName.setText(guardianFourFirstName);
        }

        if (!guardianFourMiddleName.equalsIgnoreCase("")) {
            editTextGuardianFourMiddleName.setText(guardianFourMiddleName);
        }

        if (!guardianFourLastName.equalsIgnoreCase("")) {
            editTextGuardianFourLastName.setText(guardianFourLastName);
        }

        if (!guardianFourAbb.equalsIgnoreCase("")) {
            editTextGuardianFourAbb.setText(guardianFourAbb);
        }

        if (!guardianFourDateOfBirth.equalsIgnoreCase("")) {
            editTextGuardianFourDateOfBirth.setText(guardianFourDateOfBirth);
        }

        if (!guardianFourPhoneNumber.equalsIgnoreCase("")) {
            editTextGuardianFourPhoneNumber.setText(guardianFourPhoneNumber);
        }

        if (!guardianFourEmailAddress.equalsIgnoreCase("")) {
            editTextGuardianFourEmailAddress.setText(guardianFourEmailAddress);
        }

        if (!guardianFourLocalAddress.equalsIgnoreCase("")) {
            editTextGuardianFourLocalAddress.setText(guardianFourLocalAddress);
        }

        if (!guardianFourSkypeId.equalsIgnoreCase("")) {
            editTextGuardianFourSkypeId.setText(guardianFourSkypeId);
        }

        if (!guardianFourRelationship.equalsIgnoreCase("")) {
            editTextGuardianFourRelationship.setText(guardianFourRelationship);
        }


        if (studentHasImage > 0) {
            checkBoxHasImage.setChecked(true);
        } else {
            checkBoxHasImage.setChecked(false);
        }

        if(enableLocationTrackingDuringSchoolHours > 0){
            checkBoxEnableLocationTracking.setChecked(true);
        }else{
            checkBoxEnableLocationTracking.setChecked(false);
        }

        if(isJunior > 0){
            checkBoxIsJunior.setChecked(true);
        }else{
            checkBoxIsJunior.setChecked(false);
        }

        if(studentReceiveSmsNotification > 0){
            checkBoxStudentReceiveSmsNotification.setChecked(true);
        }else{
            checkBoxStudentReceiveSmsNotification.setChecked(false);
        }

        if(studentActivateApp > 0){
            checkBoxStudentActivateApp.setChecked(true);
        }else{
            checkBoxStudentActivateApp.setChecked(false);
        }

        if(studentCanLeaveFeedback > 0){
            checkBoxStudentCanLeaveFeedback.setChecked(true);
        }else{
            checkBoxStudentCanLeaveFeedback.setChecked(false);
        }

        if(studentMedicalInformationIsUploaded > 0){
            checkBoxMedicalInformationIsUploaded.setChecked(true);
            AnimationHelper.expand(linearLayoutMedicalInformation);
        }else{
            checkBoxMedicalInformationIsUploaded.setChecked(false);
            AnimationHelper.collapse(linearLayoutMedicalInformation);
        }

        if(hasGuardianOne > 0){
            checkBoxHasGuardianOne.setChecked(true);
            AnimationHelper.expand(linearLayoutGuardianOne);
        }else{
            checkBoxHasGuardianOne.setChecked(false);
            AnimationHelper.collapse(linearLayoutGuardianOne);
        }

        if(hasGuardianTwo > 0){
            checkBoxHasGuardianTwo.setChecked(true);
            AnimationHelper.expand(linearLayoutGuardianTwo);
        }else{
            checkBoxHasGuardianTwo.setChecked(false);
            AnimationHelper.collapse(linearLayoutGuardianTwo);
        }

        if(hasGuardianThree > 0){
            checkBoxHasGuardianThree.setChecked(true);
            AnimationHelper.expand(linearLayoutGuardianThree);
        }else{
            checkBoxHasGuardianThree.setChecked(false);
            AnimationHelper.collapse(linearLayoutGuardianThree);
        }

        if(hasGuardianFour > 0){
            checkBoxHasGuardianFour.setChecked(true);
            AnimationHelper.expand(linearLayoutGuardianFour);
        }else{
            checkBoxHasGuardianFour.setChecked(false);
            AnimationHelper.collapse(linearLayoutGuardianFour);
        }

        if(guardianOneActivateApp > 0){
            checkBoxGuardianOneActivateApp.setChecked(true);
        }else{
            checkBoxGuardianOneActivateApp.setChecked(false);
        }

        if(guardianOneReceiveSmsNotification > 0){
            checkBoxGuardianOneReceiveSmsNotification.setChecked(true);
        }else{
            checkBoxGuardianOneReceiveSmsNotification.setChecked(false);
        }

        if(guardianOneCanLeaveFeedback > 0){
            checkBoxGuardianOneCanLeaveFeedback.setChecked(true);
        }else{
            checkBoxGuardianOneCanLeaveFeedback.setChecked(false);
        }

        if(guardianTwoActivateApp > 0){
            checkBoxGuardianTwoActivateApp.setChecked(true);
        }else{
            checkBoxGuardianTwoActivateApp.setChecked(false);
        }

        if(guardianTwoReceiveSmsNotification > 0){
            checkBoxGuardianTwoReceiveSmsNotification.setChecked(true);
        }else{
            checkBoxGuardianTwoReceiveSmsNotification.setChecked(false);
        }

        if(guardianTwoCanLeaveFeedback > 0){
            checkBoxGuardianTwoCanLeaveFeedback.setChecked(true);
        }else{
            checkBoxGuardianTwoCanLeaveFeedback.setChecked(false);
        }

        if(guardianThreeActivateApp > 0){
            checkBoxGuardianThreeActivateApp.setChecked(true);
        }else{
            checkBoxGuardianThreeActivateApp.setChecked(false);
        }

        if(guardianThreeReceiveSmsNotification > 0){
            checkBoxGuardianThreeReceiveSmsNotification.setChecked(true);
        }else{
            checkBoxGuardianThreeReceiveSmsNotification.setChecked(false);
        }

        if(guardianThreeCanLeaveFeedback > 0){
            checkBoxGuardianThreeCanLeaveFeedback.setChecked(true);
        }else{
            checkBoxGuardianThreeCanLeaveFeedback.setChecked(false);
        }

        if(guardianFourActivateApp > 0){
            checkBoxGuardianFourActivateApp.setChecked(true);
        }else{
            checkBoxGuardianFourActivateApp.setChecked(false);
        }

        if(guardianFourReceiveSmsNotification > 0){
            checkBoxGuardianFourReceiveSmsNotification.setChecked(true);
        }else{
            checkBoxGuardianFourReceiveSmsNotification.setChecked(false);
        }

        if(guardianFourCanLeaveFeedback > 0){
            checkBoxGuardianFourCanLeaveFeedback.setChecked(true);
        }else{
            checkBoxGuardianFourCanLeaveFeedback.setChecked(false);
        }

        if (guardianOneHasImage > 0) {
            checkBoxGuardianOneHasImage.setChecked(true);
            AnimationHelper.expand(squareLayoutGuardianOneImage);
        } else {
            checkBoxGuardianOneHasImage.setChecked(false);
            AnimationHelper.collapse(squareLayoutGuardianOneImage);
        }

        if (guardianTwoHasImage > 0) {
            checkBoxGuardianTwoHasImage.setChecked(true);
            AnimationHelper.expand(squareLayoutGuardianTwoImage);
        } else {
            checkBoxGuardianTwoHasImage.setChecked(false);
            AnimationHelper.collapse(squareLayoutGuardianTwoImage);
        }

        if (guardianThreeHasImage > 0) {
            checkBoxGuardianThreeHasImage.setChecked(true);
            AnimationHelper.expand(squareLayoutGuardianThreeImage);
        } else {
            checkBoxGuardianThreeHasImage.setChecked(false);
            AnimationHelper.collapse(squareLayoutGuardianThreeImage);
        }

        if (guardianFourHasImage > 0) {
            checkBoxGuardianFourHasImage.setChecked(true);
            AnimationHelper.expand(squareLayoutGuardianFourImage);
        } else {
            checkBoxGuardianFourHasImage.setChecked(false);
            AnimationHelper.collapse(squareLayoutGuardianFourImage);
        }

        if (schoolClassSelected) {
            AnimationHelper.expand(linearLayoutMainClass);
            buttonSelectClass.setText("Change class");

            if (schoolDivSelected) {
                AnimationHelper.expand(linearLayoutMainDivision);
                buttonSelectDivision.setText("Change division");
            } else {
                AnimationHelper.collapse(linearLayoutMainDivision);
            }
        } else {
            AnimationHelper.collapse(linearLayoutMainClass);
            AnimationHelper.collapse(linearLayoutMainDivision);
        }

        if(studentSex.equalsIgnoreCase("male")){
            spinnerStudentSex.setSelection(0);
        }else{
            spinnerStudentSex.setSelection(1);
        }

        spinnerBloodGroup.setSelection(General.getAdapterPositionFromBloodGroup(bloodGroup));

        if (hasGuardianOne > 0) {
            AnimationHelper.expand(linearLayoutGuardianOne);
        } else {
            AnimationHelper.collapse(linearLayoutGuardianOne);
        }

        if (hasGuardianTwo > 0) {
            AnimationHelper.expand(linearLayoutGuardianTwo);
        } else {
            AnimationHelper.collapse(linearLayoutGuardianTwo);
        }

        if (hasGuardianThree > 0) {
            AnimationHelper.expand(linearLayoutGuardianThree);
        } else {
            AnimationHelper.collapse(linearLayoutGuardianThree);
        }

        if (hasGuardianFour > 0) {
            AnimationHelper.expand(linearLayoutGuardianFour);
        } else {
            AnimationHelper.collapse(linearLayoutGuardianFour);
        }

        if(guardianOneSex.equalsIgnoreCase("male")){
            spinnerGuardianOneSex.setSelection(0);
        }else{
            spinnerGuardianOneSex.setSelection(1);
        }

        if(guardianTwoSex.equalsIgnoreCase("male")){
            spinnerGuardianTwoSex.setSelection(0);
        }else{
            spinnerGuardianTwoSex.setSelection(1);
        }

        if(guardianThreeSex.equalsIgnoreCase("male")){
            spinnerGuardianThreeSex.setSelection(0);
        }else{
            spinnerGuardianThreeSex.setSelection(1);
        }

        if(guardianFourSex.equalsIgnoreCase("male")){
            spinnerGuardianFourSex.setSelection(0);
        }else{
            spinnerGuardianFourSex.setSelection(1);
        }

        /*Circle Image Code*/
        if (studentHasImage > 0) {
            if (studentImageLink != null) {
                if (studentImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(studentImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageView);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(studentImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageView);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageView.getContext()).clear(
                        circleImageView.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageView.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageView.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(studentUserSubAccountType)));
            circleImageView.setBorderWidth(CIRCLE_STROKE_LARGE);
        } else {
            circleImageView.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
        }

        if (guardianOneHasImage > 0) {
            if (guardianOneImageLink != null) {
                if (guardianOneImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(guardianOneImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewGuardianOneImage);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(guardianOneImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewGuardianOneImage);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewGuardianOneImage.getContext()).clear(
                        circleImageViewGuardianOneImage.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewGuardianOneImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewGuardianOneImage.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary("Guardian")));
            circleImageViewGuardianOneImage.setBorderWidth(CIRCLE_STROKE_LARGE);
        } else {
            circleImageViewGuardianOneImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
        }

        if (guardianTwoHasImage > 0) {
            if (guardianTwoImageLink != null) {
                if (guardianTwoImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(guardianTwoImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewGuardianTwoImage);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(guardianTwoImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewGuardianTwoImage);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewGuardianTwoImage.getContext()).clear(
                        circleImageViewGuardianTwoImage.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewGuardianTwoImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewGuardianTwoImage.setBorderColor(ContextCompat.getColor(this,
                    ColorProvider.ColorPrimary("Guardian")));
            circleImageViewGuardianTwoImage.setBorderWidth(CIRCLE_STROKE_LARGE);
        } else {
            circleImageViewGuardianTwoImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
        }

        if (guardianThreeHasImage > 0) {
            if (guardianThreeImageLink != null) {
                if (guardianThreeImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(guardianThreeImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewGuardianThreeImage);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(guardianThreeImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewGuardianThreeImage);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewGuardianThreeImage.getContext()).clear(
                        circleImageViewGuardianThreeImage.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewGuardianThreeImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewGuardianThreeImage.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary("Guardian")));
            circleImageViewGuardianThreeImage.setBorderWidth(CIRCLE_STROKE_LARGE);
        } else {
            circleImageViewGuardianThreeImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
        }

        if (guardianFourHasImage > 0) {
            if (guardianFourImageLink != null) {
                if (guardianFourImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(guardianFourImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewGuardianFourImage);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(guardianFourImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewGuardianFourImage);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewGuardianFourImage.getContext()).clear(
                        circleImageViewGuardianFourImage.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewGuardianFourImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewGuardianFourImage.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary("Guardian")));
            circleImageViewGuardianFourImage.setBorderWidth(CIRCLE_STROKE_LARGE);
        } else {
            circleImageViewGuardianFourImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
        }

        if (schoolClassSelected) {
            if (classHasImage > 0) {
                relativeLayoutOuterCircleImageViewClass.setVisibility(View.VISIBLE);
                circleImageViewPicClass.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewClass.setVisibility(View.GONE);
                textViewAbbClass.setVisibility(View.GONE);

                if (classImageLink != null) {
                    if (classImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(classImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicClass);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(classImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicClass);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicClass.getContext()).clear(
                            circleImageViewPicClass.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicClass.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicClass.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewPicClass.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            } else {
                relativeLayoutOuterCircleImageViewClass.setVisibility(View.GONE);
                circleImageViewPicClass.setVisibility(View.GONE);

                relativeLayoutInnerTextViewClass.setVisibility(View.VISIBLE);
                textViewAbbClass.setVisibility(View.VISIBLE);

                textViewAbbClass.setText(classAbb);
                textViewAbbClass.setTypeface(mTypefaceHeading);
                textViewAbbClass.setTextColor(ContextCompat.getColor(textViewAbbClass.getContext(), R.color.ColorWhite));
                relativeLayoutInnerTextViewClass.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewClass.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbClass.setBackground(ContextCompat.getDrawable(textViewAbbClass.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewClassTitle.setText(classTitle);
            textViewClassTitle.setTypeface(mTypefaceHeading);
            textViewClassTitle.setTextColor(ContextCompat.getColor(textViewClassTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        textViewClassTag.setText("Class - ");
        textViewClassTag.setTypeface(mTypefaceSubHeading);
        textViewClassTag.setTextColor(ContextCompat.getColor(textViewClassTag.getContext(), ColorProvider.ColorSecondaryText()));

        if (schoolDivSelected) {
            if (divisionHasImage > 0) {
                relativeLayoutOuterCircleImageViewDivision.setVisibility(View.VISIBLE);
                circleImageViewPicDivision.setVisibility(View.VISIBLE);

                relativeLayoutInnerTextViewDivision.setVisibility(View.GONE);
                textViewAbbDivision.setVisibility(View.GONE);

                if (divisionImageLink != null) {
                    if (divisionImageLink.endsWith("gif")) {
                        Glide.with(this)
                                .load(divisionImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicDivision);
                    } else {
                        Glide.with(this)
                                .asBitmap()
                                .load(divisionImageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(circleImageViewPicDivision);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(circleImageViewPicDivision.getContext()).clear(
                            circleImageViewPicDivision.getRootView());
                    // remove the placeholder (optional); read comments below
                    circleImageViewPicDivision.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                circleImageViewPicDivision.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                circleImageViewPicDivision.setBorderWidth(CIRCLE_STROKE_MEDIUM);

            } else {
                relativeLayoutOuterCircleImageViewDivision.setVisibility(View.GONE);
                circleImageViewPicDivision.setVisibility(View.GONE);

                relativeLayoutInnerTextViewDivision.setVisibility(View.VISIBLE);
                textViewAbbDivision.setVisibility(View.VISIBLE);

                textViewAbbDivision.setText(divisionAbb);
                textViewAbbDivision.setTypeface(mTypefaceHeading);
                textViewAbbDivision.setTextColor(ContextCompat.getColor(textViewAbbDivision.getContext(), R.color.ColorWhite));
                relativeLayoutInnerTextViewDivision.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewDivision.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                textViewAbbDivision.setBackground(ContextCompat.getDrawable(textViewAbbDivision.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            textViewDivisionTitle.setText(divisionName);
            textViewDivisionTitle.setTypeface(mTypefaceHeading);
            textViewDivisionTitle.setTextColor(ContextCompat.getColor(textViewDivisionTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        textViewDivisionTag.setText("Division - ");
        textViewDivisionTag.setTypeface(mTypefaceSubHeading);
        textViewDivisionTag.setTextColor(ContextCompat.getColor(textViewDivisionTag.getContext(), ColorProvider.ColorSecondaryText()));

        if (schoolHasImage > 0) {
            relativeLayoutOuterCircleImageViewSchool.setVisibility(View.VISIBLE);
            circleImageViewPicSchool.setVisibility(View.VISIBLE);

            relativeLayoutInnerTextViewSchool.setVisibility(View.GONE);
            textViewAbbSchool.setVisibility(View.GONE);

            if (schoolImageLink != null) {
                if (schoolImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(schoolImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicSchool);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(schoolImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicSchool);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewPicSchool.getContext()).clear(
                        circleImageViewPicSchool.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewPicSchool.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewPicSchool.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewPicSchool.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        } else {
            relativeLayoutOuterCircleImageViewSchool.setVisibility(View.GONE);
            circleImageViewPicSchool.setVisibility(View.GONE);

            relativeLayoutInnerTextViewSchool.setVisibility(View.VISIBLE);
            textViewAbbSchool.setVisibility(View.VISIBLE);

            textViewAbbSchool.setText(schoolAbb);
            textViewAbbSchool.setTypeface(mTypefaceHeading);
            textViewAbbSchool.setTextColor(ContextCompat.getColor(textViewAbbSchool.getContext(), R.color.ColorWhite));
            relativeLayoutInnerTextViewSchool.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewSchool.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            textViewAbbSchool.setBackground(ContextCompat.getDrawable(textViewAbbSchool.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        textViewSchoolTitle.setText(schoolName);
        textViewSchoolTitle.setTypeface(mTypefaceHeading);
        textViewSchoolTitle.setTextColor(ContextCompat.getColor(textViewSchoolTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewSchoolTag.setText("School - ");
        textViewSchoolTag.setTypeface(mTypefaceSubHeading);
        textViewSchoolTag.setTextColor(ContextCompat.getColor(textViewSchoolTag.getContext(), ColorProvider.ColorSecondaryText()));

        if (courseHasImage > 0) {
            relativeLayoutOuterCircleImageViewCourse.setVisibility(View.VISIBLE);
            circleImageViewPicCourse.setVisibility(View.VISIBLE);

            relativeLayoutInnerTextViewCourse.setVisibility(View.GONE);
            textViewAbbCourse.setVisibility(View.GONE);

            if (courseImageLink != null) {
                if (courseImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(courseImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicCourse);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(courseImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicCourse);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewPicCourse.getContext()).clear(
                        circleImageViewPicCourse.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewPicCourse.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewPicCourse.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewPicCourse.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        } else {
            relativeLayoutOuterCircleImageViewCourse.setVisibility(View.GONE);
            circleImageViewPicCourse.setVisibility(View.GONE);

            relativeLayoutInnerTextViewCourse.setVisibility(View.VISIBLE);
            textViewAbbCourse.setVisibility(View.VISIBLE);

            textViewAbbCourse.setText(courseAbb);
            textViewAbbCourse.setTypeface(mTypefaceHeading);
            textViewAbbCourse.setTextColor(ContextCompat.getColor(textViewAbbCourse.getContext(), R.color.ColorWhite));
            relativeLayoutInnerTextViewCourse.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewCourse.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            textViewAbbCourse.setBackground(ContextCompat.getDrawable(textViewAbbCourse.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        textViewCourseTitle.setText(courseName);
        textViewCourseTitle.setTypeface(mTypefaceHeading);
        textViewCourseTitle.setTextColor(ContextCompat.getColor(textViewCourseTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewCourseTag.setText("Course - ");
        textViewCourseTag.setTypeface(mTypefaceSubHeading);
        textViewCourseTag.setTextColor(ContextCompat.getColor(textViewCourseTag.getContext(), ColorProvider.ColorSecondaryText()));

        if (courseYearHasImage > 0) {
            relativeLayoutOuterCircleImageViewCourseYear.setVisibility(View.VISIBLE);
            circleImageViewPicCourseYear.setVisibility(View.VISIBLE);

            relativeLayoutInnerTextViewCourseYear.setVisibility(View.GONE);
            textViewAbbCourseYear.setVisibility(View.GONE);

            if (courseYearImageLink != null) {
                if (courseYearImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(courseYearImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicCourseYear);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(courseYearImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicCourseYear);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewPicCourseYear.getContext()).clear(
                        circleImageViewPicCourseYear.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewPicCourseYear.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewPicCourseYear.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewPicCourseYear.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        } else {
            relativeLayoutOuterCircleImageViewCourseYear.setVisibility(View.GONE);
            circleImageViewPicCourseYear.setVisibility(View.GONE);

            relativeLayoutInnerTextViewCourseYear.setVisibility(View.VISIBLE);
            textViewAbbCourseYear.setVisibility(View.VISIBLE);

            textViewAbbCourseYear.setText(courseYearAbb);
            textViewAbbCourseYear.setTypeface(mTypefaceHeading);
            textViewAbbCourseYear.setTextColor(ContextCompat.getColor(textViewAbbCourseYear.getContext(), R.color.ColorWhite));
            relativeLayoutInnerTextViewCourseYear.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewCourseYear.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            textViewAbbCourseYear.setBackground(ContextCompat.getDrawable(textViewAbbCourseYear.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        textViewCourseYearTitle.setText(courseYearName);
        textViewCourseYearTitle.setTypeface(mTypefaceHeading);
        textViewCourseYearTitle.setTextColor(ContextCompat.getColor(textViewCourseYearTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewCourseYearTag.setText("Course year - ");
        textViewCourseYearTag.setTypeface(mTypefaceSubHeading);
        textViewCourseYearTag.setTextColor(ContextCompat.getColor(textViewCourseYearTag.getContext(), ColorProvider.ColorSecondaryText()));

        if(isMonitor > 0){
            textViewIsMonitor.setText("Is monitor - Yes");
        }else{
            textViewIsMonitor.setText("Is monitor - No");
        }

        textViewRollNumber.setText("Roll number - "+String.valueOf(rollNumber));

        if(createdByHasImage > 0){
            relativeLayoutOuterCircleImageViewCreatedBy.setVisibility(View.VISIBLE);
            circleImageViewPicCreatedBy.setVisibility(View.VISIBLE);

            relativeLayoutInnerTextViewCreatedBy.setVisibility(View.GONE);
            textViewAbbCreatedBy.setVisibility(View.GONE);

            if (createdByUserImageLink != null) {
                if (createdByUserImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(createdByUserImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicCreatedBy);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(createdByUserImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicCreatedBy);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewPicCreatedBy.getContext()).clear(
                        circleImageViewPicCreatedBy.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewPicCreatedBy.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewPicCreatedBy.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(createdByUserSubAccountType)));
            circleImageViewPicCreatedBy.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        }else{
            relativeLayoutOuterCircleImageViewCreatedBy.setVisibility(View.GONE);
            circleImageViewPicCreatedBy.setVisibility(View.GONE);

            relativeLayoutInnerTextViewCreatedBy.setVisibility(View.VISIBLE);
            textViewAbbCreatedBy.setVisibility(View.VISIBLE);

            textViewAbbCreatedBy.setText(createdByAbb);
            textViewAbbCreatedBy.setTypeface(mTypefaceHeading);
            textViewAbbCreatedBy.setTextColor(ContextCompat.getColor(textViewAbbCreatedBy.getContext(),R.color.ColorWhite));
            relativeLayoutInnerTextViewCreatedBy.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewCreatedBy.getContext(),
                    CircleProvider.ColorDark(createdByUserSubAccountType)));
            textViewAbbCreatedBy.setBackground(ContextCompat.getDrawable(textViewAbbCreatedBy.getContext(),
                    CircleProvider.ColorPrimary(createdByUserSubAccountType)));
        }

        textViewCreatedByName.setText(createdByName);
        textViewCreatedByName.setTypeface(mTypefaceHeading);
        textViewCreatedByName.setTextColor(ContextCompat.getColor(textViewCreatedByName.getContext(),ColorProvider.ColorPrimary(createdByUserSubAccountType)));

        textViewCreatedByTitle.setText("Created by - ");
        textViewCreatedByTitle.setTypeface(mTypefaceSubHeading);
        textViewCreatedByTitle.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext(),ColorProvider.ColorSecondaryText()));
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
                            ActivityCompat.requestPermissions(CreateEditViewManageUsersStudentActivity.this,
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
    public void onStop() {
        super.onStop();
        if (mAlertDialog != null && mAlertDialog.isShowing()) {
            mAlertDialog.dismiss();
        }
    }

    private void pickSquareImageFromGallery() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN
                && ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE)
                != PackageManager.PERMISSION_GRANTED) {
            requestPermission(Manifest.permission.READ_EXTERNAL_STORAGE,
                    getString(R.string.permission_read_storage_rationale),
                    REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION);
        } else {
            Intent intent = new Intent();
            intent.setType("image/*");
            intent.setAction(Intent.ACTION_GET_CONTENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            startActivityForResult(Intent.createChooser(intent, getString(R.string.label_select_picture)), REQUEST_SQUARE_SELECT_PICTURE);
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        Log.d(TAG, "In Activity Result");
        if (resultCode == RESULT_OK) {
            Log.d(TAG, "In Activity Result Okay");
            switch (requestCode) {
                case REQUEST_SQUARE_SELECT_PICTURE: {
                    final Uri selectedUri = data.getData();
                    if (selectedUri != null) {
                        startSquareCropActivity(data.getData());
                    } else {
                        //Toast.makeText(ChatActivity.this, R.string.toast_cannot_retrieve_selected_image, Toast.LENGTH_SHORT).show();
                        setSnackbar("Something went wrong while cropping image. Please try again", "info");
                    }
                }
                break;

                case REQUEST_SQUARE_GUARDIAN_ONE_SELECT_PICTURE: {
                    final Uri selectedUri = data.getData();
                    if (selectedUri != null) {
                        startSquareCropActivity(data.getData());
                    } else {
                        //Toast.makeText(ChatActivity.this, R.string.toast_cannot_retrieve_selected_image, Toast.LENGTH_SHORT).show();
                        setSnackbar("Something went wrong while cropping image. Please try again", "info");
                    }
                }
                break;

                case REQUEST_SQUARE_GUARDIAN_TWO_SELECT_PICTURE: {
                    final Uri selectedUri = data.getData();
                    if (selectedUri != null) {
                        startSquareCropActivity(data.getData());
                    } else {
                        //Toast.makeText(ChatActivity.this, R.string.toast_cannot_retrieve_selected_image, Toast.LENGTH_SHORT).show();
                        setSnackbar("Something went wrong while cropping image. Please try again", "info");
                    }
                }
                break;

                case REQUEST_SQUARE_GUARDIAN_THREE_SELECT_PICTURE: {
                    final Uri selectedUri = data.getData();
                    if (selectedUri != null) {
                        startSquareCropActivity(data.getData());
                    } else {
                        //Toast.makeText(ChatActivity.this, R.string.toast_cannot_retrieve_selected_image, Toast.LENGTH_SHORT).show();
                        setSnackbar("Something went wrong while cropping image. Please try again", "info");
                    }
                }
                break;

                case REQUEST_SQUARE_GUARDIAN_FOUR_SELECT_PICTURE: {
                    final Uri selectedUri = data.getData();
                    if (selectedUri != null) {
                        startSquareCropActivity(data.getData());
                    } else {
                        //Toast.makeText(ChatActivity.this, R.string.toast_cannot_retrieve_selected_image, Toast.LENGTH_SHORT).show();
                        setSnackbar("Something went wrong while cropping image. Please try again", "info");
                    }
                }
                break;

                case UCrop.REQUEST_CROP: {
                    switch(imageSelectionTypeSquare){
                        case 1:{
                            handleSquareCropResult(data);
                        }break;

                        case 2:{
                            handleGuardianOneSquareCropResult(data);
                        }break;

                        case 3:{
                            handleGuardianTwoSquareCropResult(data);
                        }break;

                        case 4:{
                            handleGuardianThreeSquareCropResult(data);
                        }break;

                        case 5:{
                            handleGuardianFourSquareCropResult(data);
                        }break;
                    }
                }
                break;

                case REQUEST_SQUARE_PICTURE_SELECTED: {
                    Log.d(TAG, "In Activity Result Okay REQUEST_PICTURE_SELECTED");
                    studentImageLink = data.getStringExtra("file_path");

                    if (studentImageLink != null) {
                        if (studentImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(studentImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageView);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(studentImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageView);
                        }
                    } else {
                        Glide.with(circleImageView.getContext()).clear(
                                circleImageView.getRootView());
                        circleImageView.setImageResource(R.drawable.ic_account_circle_white_24dp);
                    }

                    circleImageView.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(studentUserSubAccountType)));
                    circleImageView.setBorderWidth(CIRCLE_STROKE_LARGE);
                }break;

                case REQUEST_SQUARE_GUARDIAN_ONE_PICTURE_SELECTED: {
                    Log.d(TAG, "In Activity Result Okay REQUEST_PICTURE_SELECTED");
                    guardianOneImageLink = data.getStringExtra("file_path");

                    if (guardianOneImageLink != null) {
                        if (guardianOneImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(guardianOneImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageViewGuardianOneImage);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(guardianOneImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageViewGuardianOneImage);
                        }
                    } else {
                        Glide.with(circleImageViewGuardianOneImage.getContext()).clear(
                                circleImageViewGuardianOneImage.getRootView());
                        circleImageViewGuardianOneImage.setImageResource(R.drawable.ic_account_circle_white_24dp);
                    }

                    circleImageViewGuardianOneImage.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary("Guardian")));
                    circleImageViewGuardianOneImage.setBorderWidth(CIRCLE_STROKE_LARGE);
                }break;

                case REQUEST_SQUARE_GUARDIAN_TWO_PICTURE_SELECTED: {
                    Log.d(TAG, "In Activity Result Okay REQUEST_PICTURE_SELECTED");
                    guardianTwoImageLink = data.getStringExtra("file_path");

                    if (guardianTwoImageLink != null) {
                        if (guardianTwoImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(guardianTwoImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageViewGuardianTwoImage);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(guardianTwoImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageViewGuardianTwoImage);
                        }
                    } else {
                        Glide.with(circleImageViewGuardianTwoImage.getContext()).clear(
                                circleImageViewGuardianTwoImage.getRootView());
                        circleImageViewGuardianTwoImage.setImageResource(R.drawable.ic_account_circle_white_24dp);
                    }

                    circleImageViewGuardianTwoImage.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary("Guardian")));
                    circleImageViewGuardianTwoImage.setBorderWidth(CIRCLE_STROKE_LARGE);
                }break;

                case REQUEST_SQUARE_GUARDIAN_THREE_PICTURE_SELECTED: {
                    Log.d(TAG, "In Activity Result Okay REQUEST_PICTURE_SELECTED");
                    guardianThreeImageLink = data.getStringExtra("file_path");

                    if (guardianThreeImageLink != null) {
                        if (guardianThreeImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(guardianThreeImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageViewGuardianThreeImage);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(guardianThreeImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageViewGuardianThreeImage);
                        }
                    } else {
                        Glide.with(circleImageViewGuardianThreeImage.getContext()).clear(
                                circleImageViewGuardianThreeImage.getRootView());
                        circleImageViewGuardianThreeImage.setImageResource(R.drawable.ic_account_circle_white_24dp);
                    }

                    circleImageViewGuardianThreeImage.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary("Guardian")));
                    circleImageViewGuardianThreeImage.setBorderWidth(CIRCLE_STROKE_LARGE);
                }break;

                case REQUEST_SQUARE_GUARDIAN_FOUR_PICTURE_SELECTED: {
                    Log.d(TAG, "In Activity Result Okay REQUEST_PICTURE_SELECTED");
                    guardianFourImageLink = data.getStringExtra("file_path");

                    if (guardianFourImageLink != null) {
                        if (guardianFourImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(guardianFourImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageViewGuardianFourImage);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(guardianFourImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageViewGuardianFourImage);
                        }
                    } else {
                        Glide.with(circleImageViewGuardianFourImage.getContext()).clear(
                                circleImageViewGuardianFourImage.getRootView());
                        circleImageViewGuardianFourImage.setImageResource(R.drawable.ic_account_circle_white_24dp);
                    }

                    circleImageViewGuardianFourImage.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary("Guardian")));
                    circleImageViewGuardianFourImage.setBorderWidth(CIRCLE_STROKE_LARGE);
                }break;

                case REQUEST_SELECT_CLASS: {
                    classImageLink = data.getStringExtra("select_image_link");
                    classHasImage = data.getIntExtra("select_has_image", 0);
                    schoolClassId = data.getIntExtra("select_id", 0);
                    classTitle = data.getStringExtra("select_title");
                    classAbb = data.getStringExtra("select_abb");
                    schoolClassSelected = true;
                    setSnackbar("Class selected", "info");
                    setViews(this);
                }
                break;

                case REQUEST_SELECT_DIVISION: {
                    divisionImageLink = data.getStringExtra("select_image_link");
                    divisionHasImage = data.getIntExtra("select_has_image", 0);
                    schoolDivId = data.getIntExtra("select_id", 0);
                    divisionName = data.getStringExtra("select_title");
                    divisionAbb = data.getStringExtra("select_abb");
                    schoolDivSelected = true;
                    setSnackbar("Division selected", "info");
                    setViews(this);
                }
                break;

                default: {
                    /*Do nothing*/
                }
                break;
            }
        } else {
            if (requestCode == REQUEST_SELECT_CLASS) {
                schoolClassSelected = false;
                setSnackbar("Failed to select class", "alert");
                setViews(this);
            } else if (requestCode == REQUEST_SELECT_DIVISION) {
                schoolDivSelected = false;
                setSnackbar("Failed to select division", "alert");
                setViews(this);
            }
        }
        if (resultCode == UCrop.RESULT_ERROR) {
            handleCropError(data);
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

    private void startSquareCropActivity(@NonNull Uri uri) {
        String destinationFileName = SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
        destinationFileName += ".jpg";

        UCrop uCrop = UCrop.of(uri, Uri.fromFile(new File(getCacheDir(), destinationFileName)));

        uCrop.withAspectRatio(1, 1);

        //uCrop = basisConfig(uCrop);
        //uCrop = advancedConfig(uCrop);

        UCrop.Options options = new UCrop.Options();
        options.setCompressionFormat(Bitmap.CompressFormat.JPEG);
        options.setCompressionQuality(PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY);
        options.setFreeStyleCropEnabled(false);
        options.setToolbarColor(ContextCompat.getColor(this, ColorProvider.ColorToolbar(USER_SUB_ACCOUNT_TYPE)));
        options.setStatusBarColor(ContextCompat.getColor(this, ColorProvider.ColorStatusBar(USER_SUB_ACCOUNT_TYPE)));
        options.setActiveWidgetColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        options.setToolbarWidgetColor(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));
        uCrop.withOptions(options);
        uCrop.start(CreateEditViewManageUsersStudentActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String studentTitleForFileTemp = studentName;
            String studentTitleForFile = studentTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("_school_" + String.valueOf(SCHOOL_ID)).child("student");
            String fileName = "record_student_image_userId_" + String.valueOf(USER_ID) + "_" + studentTitleForFile + "_fileId_"
                    + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewManageUsersStudentActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewManageUsersStudentActivity");
            intent.putExtra("aspect_ratio_type", "Square");
            intent.putExtra("file_name", fileName);
            startActivityForResult(intent, REQUEST_SQUARE_PICTURE_SELECTED);
        }
    }

    private void handleGuardianOneSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String guardianTitleForFileTemp = guardianOneFirstName+guardianOneMiddleName+guardianOneLastName;
            String guardianTitleForFile = guardianTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("_school_" + String.valueOf(SCHOOL_ID)).child("guardian");
            String fileName = "record_guardian_image_userId_" + String.valueOf(USER_ID) + "_" + guardianTitleForFile + "_fileId_"
                    + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewManageUsersStudentActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewManageUsersGuardianActivity");
            intent.putExtra("aspect_ratio_type", "Square");
            intent.putExtra("file_name", fileName);
            startActivityForResult(intent, REQUEST_SQUARE_GUARDIAN_ONE_PICTURE_SELECTED);
        }
    }

    private void handleGuardianTwoSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String guardianTitleForFileTemp = guardianTwoFirstName+guardianTwoMiddleName+guardianTwoLastName;
            String guardianTitleForFile = guardianTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("_school_" + String.valueOf(SCHOOL_ID)).child("guardian");
            String fileName = "record_guardian_image_userId_" + String.valueOf(USER_ID) + "_" + guardianTitleForFile + "_fileId_"
                    + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewManageUsersStudentActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewManageUsersGuardianActivity");
            intent.putExtra("aspect_ratio_type", "Square");
            intent.putExtra("file_name", fileName);
            startActivityForResult(intent, REQUEST_SQUARE_GUARDIAN_TWO_PICTURE_SELECTED);
        }
    }

    private void handleGuardianThreeSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String guardianTitleForFileTemp = guardianThreeFirstName+guardianThreeMiddleName+guardianThreeLastName;
            String guardianTitleForFile = guardianTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("_school_" + String.valueOf(SCHOOL_ID)).child("guardian");
            String fileName = "record_guardian_image_userId_" + String.valueOf(USER_ID) + "_" + guardianTitleForFile + "_fileId_"
                    + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewManageUsersStudentActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewManageUsersGuardianActivity");
            intent.putExtra("aspect_ratio_type", "Square");
            intent.putExtra("file_name", fileName);
            startActivityForResult(intent, REQUEST_SQUARE_GUARDIAN_THREE_PICTURE_SELECTED);
        }
    }

    private void handleGuardianFourSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String guardianTitleForFileTemp = guardianFourFirstName+guardianFourMiddleName+guardianFourLastName;
            String guardianTitleForFile = guardianTitleForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("_school_" + String.valueOf(SCHOOL_ID)).child("guardian");
            String fileName = "record_guardian_image_userId_" + String.valueOf(USER_ID) + "_" + guardianTitleForFile + "_fileId_"
                    + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditViewManageUsersStudentActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditViewManageUsersGuardianActivity");
            intent.putExtra("aspect_ratio_type", "Square");
            intent.putExtra("file_name", fileName);
            startActivityForResult(intent, REQUEST_SQUARE_GUARDIAN_FOUR_PICTURE_SELECTED);
        }
    }

    @SuppressWarnings("ThrowableResultOfMethodCallIgnored")
    private void handleCropError(@NonNull Intent result) {
        final Throwable cropError = UCrop.getError(result);
        setSnackbar("Something went wrong while cropping image. Please try again", "info");
        if (cropError != null) {
            Log.e(TAG, "handleCropError: ", cropError);
            //Toast.makeText(SampleActivity.this, cropError.getMessage(), Toast.LENGTH_LONG).show();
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
