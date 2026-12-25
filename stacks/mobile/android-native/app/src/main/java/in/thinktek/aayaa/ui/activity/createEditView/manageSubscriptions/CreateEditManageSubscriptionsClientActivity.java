package in.thinktek.aayaa.ui.activity.createEditView.manageSubscriptions;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.DAY_NIGHT_MODE;
import static in.thinktek.aayaa.tools.AppConstants.IS_COMPRESSED;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME_STRING;
import static in.thinktek.aayaa.tools.AppConstants.PROFILE_SQUARE_IMAGE_COMPRESSION_QUALITY;
import static in.thinktek.aayaa.tools.AppConstants.PUBLIC_API_TOKEN;
import static in.thinktek.aayaa.tools.AppConstants.SAMPLE_SQUARE_CROPPED_IMAGE_NAME;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.SUBSCRIPTION_CREATE_UPDATE_SUBSCRIPTION_CLIENT;
import static in.thinktek.aayaa.tools.AppConstants.SUBSCRIPTION_GET_INDIVIDUAL_SUBSCRIPTION_CLIENT;
import static in.thinktek.aayaa.tools.AppConstants.URL_API;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_NAME;
import static in.thinktek.aayaa.tools.AppConstants.USER_PRIME_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_PROFILE_IMAGE;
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
import android.app.TimePickerDialog;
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
import android.util.TypedValue;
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
import android.widget.TimePicker;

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
import com.android.volley.Request;
import com.android.volley.Response;
import com.android.volley.RetryPolicy;
import com.android.volley.VolleyError;
import com.android.volley.toolbox.StringRequest;
import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.database.DatabaseError;
import in.thinktek.aayaa.tools.firebase.AyaRealtimeNode;
import in.thinktek.aayaa.tools.firebase.FirebaseRealtimeAdapter;
import com.google.firebase.database.ServerValue;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.txusballesteros.widgets.FitChart;
import com.txusballesteros.widgets.FitChartValue;
import com.yalantis.ucrop.UCrop;

import java.io.File;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collection;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.adapter.customSpinnerAdapter.CustomSpinnerSexAdapter;
import in.thinktek.aayaa.model.individual.manageSubscription.IndividualSubscriptionClientModel;
import in.thinktek.aayaa.model.individual.manageSubscription.IndividualSubscriptionClientObjectModel;
import in.thinktek.aayaa.model.response.ResponseObjectModel;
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
import in.thinktek.aayaa.ui.activity.list.SelectActivity;

public class CreateEditManageSubscriptionsClientActivity extends AppCompatActivity {

    private static final String TAG = CreateEditManageSubscriptionsClientActivity.class.getSimpleName();
    private Toolbar toolbar;
    private TextView textViewActivityTitle, textViewCreatedByTitle, textViewAbbCreatedBy, textViewCreatedByName, textViewCreatedByDate,
            textViewCreatedByDateTag;
    private boolean pendingIntroAnimation;
    private CoordinatorLayout coordinatorLayout;
    SharedPreferences sharedPreferences;
    private CardView cardViewDetails, cardViewCreatedBy;
    private LinearLayout linearLayoutMain, linearLayoutDetails, linearLayoutMainCreatedBy,
            linearLayoutIsActive;
    private AppBarLayout appBarLayout;
    private FloatingActionButton fabSend, fabEdit;
    private RelativeLayout relativeLayoutImageMainCreateBy, relativeLayoutOuterCircleImageViewCreatedBy,
            relativeLayoutInnerTextViewCreatedBy;
    private CircleImageView circleImageViewPicCreatedBy;
    private ScrollView scrollView;
    private TextInputLayout textInputLayoutAbb;
    private EditText editTextAbb;
    private String errorMessage = "";
    private AyaRealtimeNode databaseReferenceMain,databaseReference, databaseReferenceSquareProfile,
            databaseReferenceFixedChats,
            databaseReferenceEmployeeChatRoom,databaseReferenceEmployeeChatRoomChat,
            databaseReferenceEmployeeChatRoomBody,databaseReferenceEmployeeChatRoomIsTyping,
            databaseReferenceEmployeeChatRoomTypingCount,
            databaseReferenceExStudentChatRoom,databaseReferenceExStudentChatRoomChat,
            databaseReferenceExStudentChatRoomBody,databaseReferenceExStudentChatRoomIsTyping,
            databaseReferenceExStudentChatRoomTypingCount,
            databaseReferenceTeacherChatRoom,databaseReferenceTeacherChatRoomChat,
            databaseReferenceTeacherChatRoomBody,databaseReferenceTeacherChatRoomIsTyping,
            databaseReferenceTeacherChatRoomTypingCount,
            databaseReferenceStaffChatRoom,databaseReferenceStaffChatRoomChat,
            databaseReferenceStaffChatRoomBody,databaseReferenceStaffChatRoomIsTyping,
            databaseReferenceStaffChatRoomTypingCount;

    private AlertDialog mAlertDialog;
    private boolean imageSelectionTypeSquare = false, changesMade = false, canEdit = false;
    protected static final int REQUEST_SQUARE_STORAGE_READ_ACCESS_PERMISSION = 101;
    private static final int REQUEST_SQUARE_SELECT_PICTURE = 1;
    private static final int REQUEST_SQUARE_PICTURE_SELECTED = 2;
    private static final int REQUEST_SELECT_GUEST_SCHOOL = 1313;
    private static final int REQUEST_SELECT_SUBSCRIPTION_PLAN = 1212;
    private static final int REQUEST_SELECT_PRIME_MAIN = 1414;
    private String type = "create", activityTitle = "";
    private ProgressDialog progressDialog;
    int  hasSchoolBusService = 0, autoConfirmEmployeeLocationAttendance = 0,
            autoConfirmStudentLocationAttendance = 0,employeeReviewShow = 0, employeeReviewShowScores = 0,
            hasEmployeePerformanceReviews = 0, trackEmployeeLocationDuringWorkingHours = 0,
            hasEmployeeChatRoom = 0, hasExStudentChatRoom = 0, hasStaffChatRoom = 0,
            hasTeacherChatRoom = 0, mainSchoolAdminReceiveSmsNotification = 0, mainSchoolAdminActivateApp = 0,
            employeeReviewInterval = 0, hasChatService = 0, hasContactsService = 0, hasNewsService = 0;

    private CardView cardViewIsActive;
    private CheckBox checkBoxIsActive;
    private TextInputLayout textInputLayoutReasonForDeactivation;
    private EditText editTextReasonForDeactivation;

    private CardView cardViewPrivateServer;
    private CheckBox checkBoxHasPrivateServer;
    private LinearLayout linearLayoutPrivateServer;
    private TextInputLayout textInputLayoutIpAddress;
    private EditText editTextIpAddress;
    private TextInputLayout textInputLayoutUserName;
    private EditText editTextUserName;
    private TextInputLayout textInputLayoutPassword;
    private EditText editTextPassword;
    
    private CardView cardViewGuestSchool;
    private TextView textViewGuestSchoolTag, textViewAbbGuestSchool, textViewGuestSchoolTitle,textViewGuestSchoolDescription;
    private LinearLayout linearLayoutMainGuestSchool;
    private RelativeLayout relativeLayoutImageMainGuestSchool, relativeLayoutOuterCircleImageViewGuestSchool,
            relativeLayoutInnerTextViewGuestSchool;
    private CircleImageView circleImageViewPicGuestSchool;
    private Button buttonSelectGuestSchool;


    private CardView cardViewPlan;
    private TextView textViewPlanTag, textViewAbbPlan, textViewPlanTitle,textViewPlanDescription;
    private LinearLayout linearLayoutMainPlan;
    private RelativeLayout relativeLayoutImageMainPlan, relativeLayoutOuterCircleImageViewPlan,
            relativeLayoutInnerTextViewPlan;
    private CircleImageView circleImageViewPicPlan;
    private Button buttonSelectPlan;
    private TextInputLayout textInputLayoutPrePaidNumberOfStudents;
    private EditText editTextPrePaidNumberOfStudents;


    private CardView cardViewSchoolServices;
    private LinearLayout linearLayoutSchoolServices, linearLayoutEmployeeReviews;
    private CheckBox checkBoxHasAlumniManagement, checkBoxHasSchoolBusService, checkBoxAutoConfirmEmployeeLocationAttendance,
            checkBoxAutoConfirmStudentLocationAttendance, checkBoxTrackEmployeeLocationDuringWorkingHours,
            checkBoxHasEmployeePerformanceReviews, checkBoxEmployeeReviewShow, checkBoxEmployeeReviewShowScores,
            checkBoxHasChatService,checkBoxHasContactsService,checkBoxHasNewsService;

    private TextInputLayout textInputLayoutEmployeeReviewInterval, textInputLayoutSchoolDoctorName,
            textInputLayoutSchoolDoctorPhoneNumber, textInputLayoutExStudentProofTitle,
            textInputLayoutExStudentProofDescription, textInputLayoutSchoolStartTime,
            textInputLayoutSchoolEndTime, textInputLayoutTotalNumberOfWorkingHours,
            textInputLayoutUPIId,textInputLayoutGSTIN;
    private EditText editTextEmployeeReviewInterval, editTextSchoolDoctorName,
            editTextSchoolDoctorPhoneNumber, editTextExStudentProofTitle,
            editTextExStudentProofDescription, editTextSchoolStartTime,
            editTextSchoolEndTime, editTextTotalNumberOfWorkingHours,
            editTextUPIId,editTextGSTIN;

    private CardView cardViewWorkingHours;
    private LinearLayout linearLayoutMainWorkingHours;
    private TextView textViewWorkingHoursTitle;


    private CardView cardViewHasChatRoom;
    private CheckBox checkBoxHasEmployeeChatRoom, checkBoxHasExStudentChatRoom,
            checkBoxHasStaffChatRoom, checkBoxHasTeacherChatRoom;

    private CardView cardViewHandlerMain;
    private TextView textViewHandlerMainTag;
    private LinearLayout linearLayoutMainHandlerMain;
    private RelativeLayout relativeLayoutImageMainHandlerMain, relativeLayoutOuterCircleImageViewHandlerMain,
            relativeLayoutInnerTextViewHandlerMain;
    private CircleImageView circleImageViewPicHandlerMain;
    private TextView textViewAbbHandlerMain, textViewHandlerMainTitle,textViewHandlerMainJobTitle;
    private Button buttonSelectHandlerMain;

    private CardView cardViewSchoolAdminImage;
    private LinearLayout linearLayoutSchoolAdminImage;
    private CheckBox checkBoxSchoolAdminHasImage;
    private RelativeLayout relativeLayoutSchoolAdminImage;
    private SquareLayout squareLayoutSchoolAdminImage;
    private CircleImageView circleImageViewSchoolAdminImage;


    private CardView cardViewSchoolAdminDetails;
    private LinearLayout linearLayoutSchoolAdminDetails;
    private TextView textViewSexTitle;
    private Spinner spinnerSex;
    private TextInputLayout textInputLayoutFirstName, textInputLayoutMiddleName, textInputLayoutLastName,
            textInputLayoutJobTitle, textInputLayoutEmailAddress, textInputLayoutPhoneNumber,
            textInputLayoutLocalAddress,textInputLayoutDateOfBirth;
    private EditText editTextFirstName, editTextMiddleName, editTextLastName, editTextJobTitle,
            editTextEmailAddress, editTextPhoneNumber, editTextLocalAddress,editTextDateOfBirth;
    private CheckBox checkBoxActivateApp, checkBoxReceiveSmsNotification;
    private int levelSex[] = {0, 1};

    private CardView cardViewContactReferenceDetails;
    private TextInputLayout textInputLayoutContactName;
    private EditText editTextContactName;
    private TextInputLayout textInputLayoutContactPhoneNumber;
    private EditText editTextContactPhoneNumber;
    private TextInputLayout textInputLayoutContactEmailAddress;
    private EditText editTextContactEmailAddress;

    private CardView cardViewStream;
    private TextView textViewStreamTag;
    private LinearLayout linearLayoutMainStream;
    private RelativeLayout relativeLayoutImageMainStream;
    private RelativeLayout relativeLayoutOuterCircleImageViewStream;
    private CircleImageView circleImageViewPicStream;
    private RelativeLayout relativeLayoutInnerTextViewStream;
    private TextView textViewAbbStream;
    private TextView textViewStreamTitle;

    private CardView cardViewRunningBill;
    private TextView textViewRunningBillTitle;
    private LinearLayout linearLayoutRunningBill;
    private TextInputLayout textInputLayoutBillTitle;
    private EditText editTextBillTitle;
    private TextInputLayout textInputLayoutNumberOfGraceDaysLeft;
    private EditText editTextNumberOfGraceDaysLeft;
    private TextInputLayout textInputLayoutBillNumberOfActiveStudents;
    private EditText editTextBillNumberOfActiveStudents;
    private TextInputLayout textInputLayoutChargePerActiveStudent;
    private EditText editTextChargePerActiveStudent;
    private TextInputLayout textInputLayoutChargeForActiveStudent;
    private EditText editTextChargeForActiveStudent;
    private TextInputLayout textInputLayoutBillNumberOfSmsSent;
    private EditText editTextBillNumberOfSmsSent;
    private TextInputLayout textInputLayoutChargePerSmsSent;
    private EditText editTextChargePerSmsSent;
    private TextInputLayout textInputLayoutChargeForSmsSent;
    private EditText editTextChargeForSmsSent;
    private TextInputLayout textInputLayoutBillNumberOfApiCalls;
    private EditText editTextBillNumberOfApiCalls;
    private TextInputLayout textInputLayoutBillSizeOfApiCalls;
    private EditText editTextBillSizeOfApiCalls;
    private TextInputLayout textInputLayoutBillDateOfExpiry;
    private EditText editTextBillDateOfExpiry;
    private TextInputLayout textInputLayoutBillDateOfGraceExpiry;
    private EditText editTextBillDateOfGraceExpiry;
    private TextInputLayout textInputLayoutTotalBillPreTax;
    private EditText editTextTotalBillPreTax;
    private TextInputLayout textInputLayoutBillTaxRate;
    private EditText editTextBillTaxRate;
    private TextInputLayout textInputLayoutBillTaxTitle;
    private EditText editTextBillTaxTitle;
    private TextInputLayout textInputLayoutBillTaxedAmount;
    private EditText editTextBillTaxedAmount;
    private TextInputLayout textInputLayoutTotalBillPostTax;
    private EditText editTextTotalBillPostTax;
    private TextInputLayout textInputLayoutNumberOfPlanDaysLeft;
    private EditText editTextNumberOfPlanDaysLeft;

    private CardView cardViewTotal;
    private TextView textViewTotalTitle;
    private LinearLayout linearLayoutTotal;
    private TextInputLayout textInputLayoutTotalNumberOfSmsSent;
    private EditText editTextTotalNumberOfSmsSent;
    private TextInputLayout textInputLayoutTotalNumberOfFirebaseMessages;
    private EditText editTextTotalNumberOfFirebaseMessages;
    private TextInputLayout textInputLayoutTotalSizeOfFirebaseStorage;
    private EditText editTextTotalSizeOfFirebaseStorage;
    private TextInputLayout textInputLayoutTotalNumberOfApiCalls;
    private EditText editTextTotalNumberOfApiCalls;
    private TextInputLayout textInputLayoutTotalSizeOfApiCalls;
    private EditText editTextTotalSizeOfApiCalls;
    private TextInputLayout textInputLayoutTotalBilledAmount;
    private EditText editTextTotalBilledAmount;
    private TextInputLayout textInputLayoutTotalPaidAmount;
    private EditText editTextTotalPaidAmount;
    private TextInputLayout textInputLayoutTotalTaxedAmount;
    private EditText editTextTotalTaxedAmount;

    private CardView cardViewTotalNumberOfUsers;
    private TextView textViewTotalNumberOfUsersTitle;
    private FitChart fitChartTotalNumberOfUsers;
    private LinearLayout linearLayoutTotalNumberOfUsers;
    private TextView textViewTotalUsersNumber;
    private TextView textViewTotalUsersTitle;
    private LinearLayout linearLayoutNumberOfTotalStudents;
    private TextView textViewNumberOfTotalStudentsTag;
    private TextView textViewNumberOfTotalStudents;
    private LinearLayout linearLayoutNumberOfTotalGuardians;
    private TextView textViewNumberOfTotalGuardiansTag;
    private TextView textViewNumberOfTotalGuardians;
    private LinearLayout linearLayoutNumberOfTotalTeachers;
    private TextView textViewNumberOfTotalTeachersTag;
    private TextView textViewNumberOfTotalTeachers;
    private LinearLayout linearLayoutNumberOfTotalExStudents;
    private TextView textViewNumberOfTotalExStudentsTag;
    private TextView textViewNumberOfTotalExStudents;
    private LinearLayout linearLayoutNumberOfTotalStaff;
    private TextView textViewNumberOfTotalStaffTag;
    private TextView textViewNumberOfTotalStaff;
    private LinearLayout linearLayoutNumberOfTotalPrincipals;
    private TextView textViewNumberOfTotalPrincipalsTag;
    private TextView textViewNumberOfTotalPrincipals;
    private LinearLayout linearLayoutNumberOfTotalSchoolAdmins;
    private TextView textViewNumberOfTotalSchoolAdminsTag;
    private TextView textViewNumberOfTotalSchoolAdmins;
    private LinearLayout linearLayoutNumberOfTotalTrustees;
    private TextView textViewNumberOfTotalTrusteesTag;
    private TextView textViewNumberOfTotalTrustees;

    private CardView cardViewTotalNumberOfAppActivatedUsers;
    private TextView textViewTotalNumberOfAppActivatedUsersTitle;
    private FitChart fitChartTotalNumberOfAppActivatedUsers;
    private TextView textViewTotalAppActivatedUsersNumber;
    private TextView textViewTotalAppActivatedUsersTitle;
    private LinearLayout linearLayoutTotalNumberOfAppActivatedUsers;
    private LinearLayout linearLayoutNumberOfAppActivatedTotalStudents;
    private TextView textViewNumberOfAppActivatedTotalStudentsTag;
    private TextView textViewNumberOfAppActivatedTotalStudents;
    private LinearLayout linearLayoutNumberOfAppActivatedTotalGuardians;
    private TextView textViewNumberOfAppActivatedTotalGuardiansTag;
    private TextView textViewNumberOfAppActivatedTotalGuardians;
    private LinearLayout linearLayoutNumberOfAppActivatedTotalTeachers;
    private TextView textViewNumberOfAppActivatedTotalTeachersTag;
    private TextView textViewNumberOfAppActivatedTotalTeachers;
    private LinearLayout linearLayoutNumberOfAppActivatedTotalExStudents;
    private TextView textViewNumberOfAppActivatedTotalExStudentsTag;
    private TextView textViewNumberOfAppActivatedTotalExStudents;
    private LinearLayout linearLayoutNumberOfAppActivatedTotalStaff;
    private TextView textViewNumberOfAppActivatedTotalStaffTag;
    private TextView textViewNumberOfAppActivatedTotalStaff;
    private LinearLayout linearLayoutNumberOfAppActivatedTotalPrincipals;
    private TextView textViewNumberOfAppActivatedTotalPrincipalsTag;
    private TextView textViewNumberOfAppActivatedTotalPrincipals;
    private LinearLayout linearLayoutNumberOfAppActivatedTotalSchoolAdmins;
    private TextView textViewNumberOfAppActivatedTotalSchoolAdminsTag;
    private TextView textViewNumberOfAppActivatedTotalSchoolAdmins;
    private LinearLayout linearLayoutNumberOfAppActivatedTotalTrustees;
    private TextView textViewNumberOfAppActivatedTotalTrusteesTag;
    private TextView textViewNumberOfAppActivatedTotalTrustees;

    private CardView cardViewTotalNumberOfOnlineUsers;
    private TextView textViewTotalNumberOfOnlineUsersTitle;
    private FitChart fitChartTotalNumberOfOnlineUsers;
    private TextView textViewTotalOnlineUsersNumber;
    private TextView textViewTotalOnlineUsersTitle;
    private LinearLayout linearLayoutTotalNumberOfOnlineUsers;
    private LinearLayout linearLayoutNumberOfOnlineTotalStudents;
    private TextView textViewNumberOfOnlineTotalStudentsTag;
    private TextView textViewNumberOfOnlineTotalStudents;
    private LinearLayout linearLayoutNumberOfOnlineTotalGuardians;
    private TextView textViewNumberOfOnlineTotalGuardiansTag;
    private TextView textViewNumberOfOnlineTotalGuardians;
    private LinearLayout linearLayoutNumberOfOnlineTotalTeachers;
    private TextView textViewNumberOfOnlineTotalTeachersTag;
    private TextView textViewNumberOfOnlineTotalTeachers;
    private LinearLayout linearLayoutNumberOfOnlineTotalExStudents;
    private TextView textViewNumberOfOnlineTotalExStudentsTag;
    private TextView textViewNumberOfOnlineTotalExStudents;
    private LinearLayout linearLayoutNumberOfOnlineTotalStaff;
    private TextView textViewNumberOfOnlineTotalStaffTag;
    private TextView textViewNumberOfOnlineTotalStaff;
    private LinearLayout linearLayoutNumberOfOnlineTotalPrincipals;
    private TextView textViewNumberOfOnlineTotalPrincipalsTag;
    private TextView textViewNumberOfOnlineTotalPrincipals;
    private LinearLayout linearLayoutNumberOfOnlineTotalSchoolAdmins;
    private TextView textViewNumberOfOnlineTotalSchoolAdminsTag;
    private TextView textViewNumberOfOnlineTotalSchoolAdmins;
    private LinearLayout linearLayoutNumberOfOnlineTotalTrustees;
    private TextView textViewNumberOfOnlineTotalTrusteesTag;
    private TextView textViewNumberOfOnlineTotalTrustees;

    private CardView cardViewTotalNumberOfSmsActivatedUsers;
    private TextView textViewTotalNumberOfSmsActivatedUsersTitle;
    private FitChart fitChartTotalNumberOfSmsActivatedUsers;
    private TextView textViewTotalSmsActivatedUsersNumber;
    private TextView textViewTotalSmsActivatedUsersTitle;
    private LinearLayout linearLayoutTotalNumberOfSmsActivatedUsers;
    private LinearLayout linearLayoutNumberOfSmsActivatedTotalStudents;
    private TextView textViewNumberOfSmsActivatedTotalStudentsTag;
    private TextView textViewNumberOfSmsActivatedTotalStudents;
    private LinearLayout linearLayoutNumberOfSmsActivatedTotalGuardians;
    private TextView textViewNumberOfSmsActivatedTotalGuardiansTag;
    private TextView textViewNumberOfSmsActivatedTotalGuardians;
    private LinearLayout linearLayoutNumberOfSmsActivatedTotalTeachers;
    private TextView textViewNumberOfSmsActivatedTotalTeachersTag;
    private TextView textViewNumberOfSmsActivatedTotalTeachers;
    private LinearLayout linearLayoutNumberOfSmsActivatedTotalExStudents;
    private TextView textViewNumberOfSmsActivatedTotalExStudentsTag;
    private TextView textViewNumberOfSmsActivatedTotalExStudents;
    private LinearLayout linearLayoutNumberOfSmsActivatedTotalStaff;
    private TextView textViewNumberOfSmsActivatedTotalStaffTag;
    private TextView textViewNumberOfSmsActivatedTotalStaff;
    private LinearLayout linearLayoutNumberOfSmsActivatedTotalPrincipals;
    private TextView textViewNumberOfSmsActivatedTotalPrincipalsTag;
    private TextView textViewNumberOfSmsActivatedTotalPrincipals;
    private LinearLayout linearLayoutNumberOfSmsActivatedTotalSchoolAdmins;
    private TextView textViewNumberOfSmsActivatedTotalSchoolAdminsTag;
    private TextView textViewNumberOfSmsActivatedTotalSchoolAdmins;
    private LinearLayout linearLayoutNumberOfSmsActivatedTotalTrustees;
    private TextView textViewNumberOfSmsActivatedTotalTrusteesTag;
    private TextView textViewNumberOfSmsActivatedTotalTrustees;

    private CardView cardViewSchoolAdminMain;
    private TextView textViewSchoolAdminMainTag;
    private LinearLayout linearLayoutMainSchoolAdminMain;
    private RelativeLayout relativeLayoutImageMainSchoolAdminMain;
    private RelativeLayout relativeLayoutOuterCircleImageViewSchoolAdminMain;
    private CircleImageView circleImageViewPicSchoolAdminMain;
    private RelativeLayout relativeLayoutInnerTextViewSchoolAdminMain;
    private TextView textViewAbbSchoolAdminMain;
    private TextView textViewSchoolAdminMainTitle;

    private CardView cardViewPrimeSchool;
    private TextView textViewPrimeSchoolTag;
    private LinearLayout linearLayoutMainPrimeSchool;
    private RelativeLayout relativeLayoutImageMainPrimeSchool;
    private RelativeLayout relativeLayoutOuterCircleImageViewPrimeSchool;
    private CircleImageView circleImageViewPicPrimeSchool;
    private RelativeLayout relativeLayoutInnerTextViewPrimeSchool;
    private TextView textViewAbbPrimeSchool;
    private TextView textViewPrimeSchoolTitle;

    private int guestSchoolHasImage, guestSchoolId, subscriptionClientId;
    private boolean guestSchoolSelected, subscriptionPlanSelected = false, handlerSelected = false;
    private int schoolId, schoolHasImage, streamHasImage, manageSubscriptionPlanId,
            manageSubscriptionPlanHasImage, billId, billIsActive = 0, billIsOnGrace = 0,
            billIsOverDue = 0, mainSchoolAdminUserAccountId, mainSchoolAdminHasImage, handlerMainUserAccountId,
            handlerMainHasImage, createdByMainUserAccountId, createdByMainHasImage,
            schoolIsActive = 0;

    String  guestSchoolImageLink = "", guestSchoolTitle = "", guestSchoolAbb = "",
            reasonForDeactivation = "", prePaidNumberOfStudents = "",schoolTitle = "", schoolAbb = "",
            schoolImageLink = "", streamTitle = "", streamAbb = "", streamImageLink = "",
            manageSubscriptionPlanTitle = "", manageSubscriptionPlanAbb = "", manageSubscriptionPlanImageLink = "",
            billTitle = "", billNumberOfGraceDaysLeft = "", billNumberOfActiveStudents = "",
            billChargePerActiveStudent = "", billChargeForActiveStudents = "", billNumberOfSmsSent = "",
            billChargePerSmsSent = "", billChargeForSmsSent = "", billNumberOfApiCalls = "",
            billTotalSizeOfApiCalls = "", dateOfExpiry = "", dateOfGraceExpiry = "",
            billTotalBillPreTax = "", billTaxRate = "", billTaxTitle = "", billTaxedAmount = "",
            billTotalBillPostTax = "", clientNumberOfPlanDaysLeft = "", clientTotalNumberOfSmsSent = "",
            clientTotalNumberOfFirebaseNotificationsSent = "", clientTotalSizeOfFirebaseStorage = "",
            clientTotalNumberOfApiCalls = "", clientTotalSizeOfApiCalls = "", clientTotalBilledAmount = "",
            clientTotalPaidAmount = "", clientTotalTaxedAmount = "", mainSchoolAdminName = "",
            mainSchoolAdminPhoneNumber = "", mainSchoolAdminEmail = "", mainSchoolAdminAbb = "",
            mainSchoolAdminImageLink = "", handlerMainName = "", handlerMainPhoneNumber = "",
            handlerMainEmail = "", handlerMainAbb = "", handlerMainImageLink = "",
            createdByMainName = "", createdByMainPhoneNumber = "", createdByMainEmail = "",
            createdByMainAbb = "", createdByMainImageLink = "", dateCreated = "",
            workingHoursStartTime = "", workingHoursEndTime = "", numberOfWorkingHours = "",
            schoolDoctorName = "", schoolDoctorPhoneNumber = "", exStudentProofTitle = "",
            exStudentProofDescription = "", employeeChatRoom = "", exStudentChatRoom = "",
            staffChatRoom = "", teacherChatRoom = "", mainSchoolAdminFirstName = "",
            mainSchoolAdminMiddleName = "", mainSchoolAdminLastName = "",
            mainSchoolAdminJobTitle = "", mainSchoolAdminLocalAddress = "",
            referenceContactName = "", referenceContactPhoneNumber = "",
            referenceContactEmail = "", guestSchoolDescription = "",manageSubscriptionPlanDescription = "",
            handlerMainJobTitle = "", schoolAdminDateOfBirth = "", schoolAdminSex = "",
            firebaseFirstMessageEmployeeChatId = "", firebaseFirstMessageExStudentChatId = "",
            firebaseFirstMessageStaffChatId = "", firebaseFirstMessageTeacherChatId = "";

    double totalNumberOfStudents, totalNumberOfGuardians, totalNumberOfTeachers,
            totalNumberOfExStudents, totalNumberOfStaff, totalNumberOfPrincipals,
            totalNumberOfSchoolAdmins, totalNumberOfTrustees, totalNumberOfAppActivatedStudents,
            totalNumberOfAppActivatedGuardians, totalNumberOfAppActivatedTeachers,
            totalNumberOfAppActivatedExStudents, totalNumberOfAppActivatedStaff,
            totalNumberOfAppActivatedPrincipals, totalNumberOfAppActivatedSchoolAdmins,
            totalNumberOfAppActivatedTrustees, totalNumberOfOnlineStudents,
            totalNumberOfOnlineGuardians, totalNumberOfOnlineTeachers, totalNumberOfOnlineExStudents,
            totalNumberOfOnlineStaff, totalNumberOfOnlinePrincipals, totalNumberOfOnlineSchoolAdmins,
            totalNumberOfOnlineTrustees, totalNumberOfSmsActivatedStudents,
            totalNumberOfSmsActivatedGuardians, totalNumberOfSmsActivatedTeachers,
            totalNumberOfSmsActivatedExStudents, totalNumberOfSmsActivatedStaff,
            totalNumberOfSmsActivatedPrincipals, totalNumberOfSmsActivatedSchoolAdmins,
            totalNumberOfSmsActivatedTrustees;

    private int mHour, mMinute;
    private CustomSpinnerSexAdapter customSpinnerSexAdapter;

    private int hasPrivateServer, hasAlumniManagement;
    private String privateServerIp = "", privateServerUserName = "", privateServerPass = "",
            upiId = "", gstin = "";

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
                Intent i = getBaseContext().getPackageManager()
                        .getLaunchIntentForPackage(getBaseContext().getPackageName());
                if (i != null) {
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                }
                startActivity(i);
            }
            break;

            default: {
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

        setContentView(R.layout.activity_create_edit_manage_subscriptions_client);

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


        cardViewIsActive = findViewById(R.id.card_view_is_active);
        checkBoxIsActive = findViewById(R.id.check_box_is_active);
        linearLayoutIsActive = findViewById(R.id.linear_layout_is_active);
        textInputLayoutReasonForDeactivation = findViewById(R.id.text_input_reason_for_deactivation);
        editTextReasonForDeactivation = findViewById(R.id.edit_text_reason_for_deactivation);


        cardViewPrivateServer = findViewById(R.id.card_view_private_server);
        checkBoxHasPrivateServer = findViewById(R.id.check_box_has_private_server);
        linearLayoutPrivateServer = findViewById(R.id.linear_layout_private_server);
        textInputLayoutIpAddress = findViewById(R.id.text_input_ip_address);
        editTextIpAddress = findViewById(R.id.edit_text_ip_address);
        textInputLayoutUserName = findViewById(R.id.text_input_user_name);
        editTextUserName = findViewById(R.id.edit_text_user_name);
        textInputLayoutPassword = findViewById(R.id.text_input_password);
        editTextPassword = findViewById(R.id.edit_text_password);


        cardViewGuestSchool = findViewById(R.id.card_view_guest_school);
        textViewGuestSchoolTag = findViewById(R.id.text_view_guest_school_tag);
        linearLayoutMainGuestSchool = findViewById(R.id.linear_layout_main_guest_school);
        relativeLayoutImageMainGuestSchool = findViewById(R.id.relative_layout_image_main_guest_school);
        relativeLayoutOuterCircleImageViewGuestSchool = findViewById(R.id.relative_layout_outer_circle_image_view_guest_school);
        circleImageViewPicGuestSchool = findViewById(R.id.circle_image_view_pic_guest_school);
        relativeLayoutInnerTextViewGuestSchool = findViewById(R.id.relative_layout_inner_text_view_guest_school);
        textViewAbbGuestSchool = findViewById(R.id.text_view_abb_guest_school);
        textViewGuestSchoolTitle = findViewById(R.id.text_view_guest_school_title);
        textViewGuestSchoolDescription = findViewById(R.id.text_view_guest_school_description);
        buttonSelectGuestSchool = findViewById(R.id.button_select_guest_school);


        cardViewPlan = findViewById(R.id.card_view_plan);
        textViewPlanTag = findViewById(R.id.text_view_plan_tag);
        linearLayoutMainPlan = findViewById(R.id.linear_layout_main_plan);
        relativeLayoutImageMainPlan = findViewById(R.id.relative_layout_image_main_plan);
        relativeLayoutOuterCircleImageViewPlan = findViewById(R.id.relative_layout_outer_circle_image_view_plan);
        circleImageViewPicPlan = findViewById(R.id.circle_image_view_pic_plan);
        relativeLayoutInnerTextViewPlan = findViewById(R.id.relative_layout_inner_text_view_plan);
        textViewAbbPlan = findViewById(R.id.text_view_abb_plan);
        textViewPlanTitle = findViewById(R.id.text_view_plan_title);
        textViewPlanDescription = findViewById(R.id.text_view_plan_description);
        buttonSelectPlan = findViewById(R.id.button_select_plan);

        textInputLayoutPrePaidNumberOfStudents = findViewById(R.id.text_input_layout_pre_paid_number_of_students);
        editTextPrePaidNumberOfStudents = findViewById(R.id.edit_text_pre_paid_number_of_students);


        cardViewSchoolServices = findViewById(R.id.card_view_school_services);
        linearLayoutSchoolServices = findViewById(R.id.linear_layout_school_services);
        checkBoxHasAlumniManagement = findViewById(R.id.check_box_has_alumni_management);
        checkBoxHasChatService = findViewById(R.id.check_box_has_chat_service);
        checkBoxHasContactsService = findViewById(R.id.check_box_has_contacts_service);
        checkBoxHasNewsService = findViewById(R.id.check_box_has_news_service);
        checkBoxHasSchoolBusService = findViewById(R.id.check_box_has_school_bus_service);
        checkBoxAutoConfirmEmployeeLocationAttendance = findViewById(R.id.check_box_auto_confirm_employee_location_attendance);
        checkBoxAutoConfirmStudentLocationAttendance = findViewById(R.id.check_box_auto_confirm_student_location_attendance);
        checkBoxTrackEmployeeLocationDuringWorkingHours = findViewById(R.id.check_box_track_employee_location_during_working_hours);
        checkBoxHasEmployeePerformanceReviews = findViewById(R.id.check_box_track_has_employee_performance_reviews);
        linearLayoutEmployeeReviews = findViewById(R.id.linear_layout_employee_reviews);
        checkBoxEmployeeReviewShow = findViewById(R.id.check_box_track_employee_review_show);
        checkBoxEmployeeReviewShowScores = findViewById(R.id.check_box_track_employee_review_show_scores);

        textInputLayoutEmployeeReviewInterval = findViewById(R.id.text_input_layout_employee_review_interval);
        editTextEmployeeReviewInterval = findViewById(R.id.edit_text_employee_review_interval);


        cardViewDetails = findViewById(R.id.card_view_details);
        linearLayoutDetails = findViewById(R.id.linear_layout_details);

        textInputLayoutSchoolDoctorName = findViewById(R.id.text_input_layout_school_doctor_name);
        editTextSchoolDoctorName = findViewById(R.id.edit_text_school_doctor_name);

        textInputLayoutSchoolDoctorPhoneNumber = findViewById(R.id.text_input_layout_school_doctor_phone_number);
        editTextSchoolDoctorPhoneNumber = findViewById(R.id.edit_text_school_doctor_phone_number);

        textInputLayoutExStudentProofTitle = findViewById(R.id.text_input_layout_ex_student_proof_title);
        editTextExStudentProofTitle = findViewById(R.id.edit_text_ex_student_proof_title);

        textInputLayoutExStudentProofDescription = findViewById(R.id.text_input_layout_ex_student_proof_description);
        editTextExStudentProofDescription = findViewById(R.id.edit_text_ex_student_proof_description);

        textInputLayoutUPIId = findViewById(R.id.text_input_layout_upi_id);
        editTextUPIId = findViewById(R.id.edit_text_upi_id);

        textInputLayoutGSTIN = findViewById(R.id.text_input_layout_gstin);
        editTextGSTIN = findViewById(R.id.edit_text_gstin);


        cardViewWorkingHours = findViewById(R.id.card_view_working_hours);
        textViewWorkingHoursTitle = findViewById(R.id.text_view_working_hours_title);
        linearLayoutMainWorkingHours = findViewById(R.id.linear_layout_main_working_hours);

        textInputLayoutSchoolStartTime = findViewById(R.id.text_input_layout_school_start_time);
        editTextSchoolStartTime = findViewById(R.id.edit_text_school_start_time);

        textInputLayoutSchoolEndTime = findViewById(R.id.text_input_layout_school_end_time);
        editTextSchoolEndTime = findViewById(R.id.edit_text_school_end_time);

        textInputLayoutTotalNumberOfWorkingHours = findViewById(R.id.text_input_layout_total_number_of_working_hours);
        editTextTotalNumberOfWorkingHours = findViewById(R.id.edit_text_total_number_of_working_hours);


        cardViewHasChatRoom = findViewById(R.id.card_view_has_chat_room);
        checkBoxHasEmployeeChatRoom = findViewById(R.id.check_box_has_employee_chat_room);
        checkBoxHasExStudentChatRoom = findViewById(R.id.check_box_has_ex_student_chat_room);
        checkBoxHasStaffChatRoom = findViewById(R.id.check_box_has_staff_chat_room);
        checkBoxHasTeacherChatRoom = findViewById(R.id.check_box_has_teacher_chat_room);


        cardViewHandlerMain = findViewById(R.id.card_view_handler_main);
        textViewHandlerMainTag = findViewById(R.id.text_view_handler_main_tag);
        linearLayoutMainHandlerMain = findViewById(R.id.linear_layout_main_handler_main);
        relativeLayoutImageMainHandlerMain = findViewById(R.id.relative_layout_image_main_handler_main);
        relativeLayoutOuterCircleImageViewHandlerMain = findViewById(R.id.relative_layout_outer_circle_image_view_handler_main);
        circleImageViewPicHandlerMain = findViewById(R.id.circle_image_view_pic_handler_main);
        relativeLayoutInnerTextViewHandlerMain = findViewById(R.id.relative_layout_inner_text_view_handler_main);
        textViewAbbHandlerMain = findViewById(R.id.text_view_abb_handler_main);
        textViewHandlerMainTitle = findViewById(R.id.text_view_handler_main_title);
        textViewHandlerMainJobTitle = findViewById(R.id.text_view_handler_main_job_title);
        buttonSelectHandlerMain = findViewById(R.id.button_select_handler_main);


        cardViewSchoolAdminImage = findViewById(R.id.card_view_school_admin_image);
        linearLayoutSchoolAdminImage = findViewById(R.id.linear_layout_school_admin_image);
        checkBoxSchoolAdminHasImage = findViewById(R.id.check_box_school_admin_has_image);
        relativeLayoutSchoolAdminImage = findViewById(R.id.relative_layout_school_admin_image);
        squareLayoutSchoolAdminImage = findViewById(R.id.square_layout_school_admin_image);
        circleImageViewSchoolAdminImage = findViewById(R.id.circle_image_view_school_admin_image);


        cardViewSchoolAdminDetails = findViewById(R.id.card_view_school_admin_details);
        linearLayoutSchoolAdminDetails = findViewById(R.id.linear_layout_school_admin_details);

        textInputLayoutFirstName = findViewById(R.id.text_input_layout_first_name);
        editTextFirstName = findViewById(R.id.edit_text_first_name);

        textInputLayoutMiddleName = findViewById(R.id.text_input_layout_middle_name);
        editTextMiddleName = findViewById(R.id.edit_text_middle_name);

        textInputLayoutLastName = findViewById(R.id.text_input_layout_last_name);
        editTextLastName = findViewById(R.id.edit_text_last_name);

        textInputLayoutAbb = findViewById(R.id.text_input_layout_abb);
        editTextAbb = findViewById(R.id.edit_text_abb);

        textInputLayoutJobTitle = findViewById(R.id.text_input_layout_job_title);
        editTextJobTitle = findViewById(R.id.edit_text_job_title);

        textInputLayoutEmailAddress = findViewById(R.id.text_input_layout_email_address);
        editTextEmailAddress = findViewById(R.id.edit_text_email_address);

        textInputLayoutPhoneNumber = findViewById(R.id.text_input_layout_phone_number);
        editTextPhoneNumber = findViewById(R.id.edit_text_phone_number);

        textInputLayoutLocalAddress = findViewById(R.id.text_input_local_address);
        editTextLocalAddress = findViewById(R.id.edit_text_local_address);

        textInputLayoutDateOfBirth = findViewById(R.id.text_input_layout_date_of_birth);
        editTextDateOfBirth = findViewById(R.id.edit_text_date_of_birth);

        textViewSexTitle = findViewById(R.id.text_view_sex_title);
        spinnerSex = findViewById(R.id.spinner_sex);
        customSpinnerSexAdapter = new CustomSpinnerSexAdapter(this,levelSex);
        spinnerSex.setAdapter(customSpinnerSexAdapter);

        checkBoxActivateApp = findViewById(R.id.check_box_activate_app);
        checkBoxReceiveSmsNotification = findViewById(R.id.check_box_receive_sms_notification);


        cardViewContactReferenceDetails = findViewById(R.id.card_view_reference_details);
        textInputLayoutContactName = findViewById(R.id.text_input_layout_contact_name);
        editTextContactName = findViewById(R.id.edit_text_contact_name);
        textInputLayoutContactPhoneNumber = findViewById(R.id.text_input_layout_contact_phone_number);
        editTextContactPhoneNumber = findViewById(R.id.edit_text_contact_phone_number);
        textInputLayoutContactEmailAddress = findViewById(R.id.text_input_layout_contact_email_address);
        editTextContactEmailAddress = findViewById(R.id.edit_text_contact_email_address);


        cardViewStream = findViewById(R.id.card_view_stream);
        textViewStreamTag = findViewById(R.id.text_view_stream_tag);
        linearLayoutMainStream = findViewById(R.id.linear_layout_main_stream);
        relativeLayoutImageMainStream = findViewById(R.id.relative_layout_image_main_stream);
        relativeLayoutOuterCircleImageViewStream = findViewById(R.id.relative_layout_outer_circle_image_view_stream);
        circleImageViewPicStream = findViewById(R.id.circle_image_view_pic_stream);
        relativeLayoutInnerTextViewStream = findViewById(R.id.relative_layout_inner_text_view_stream);
        textViewAbbStream = findViewById(R.id.text_view_abb_stream);
        textViewStreamTitle = findViewById(R.id.text_view_stream_title);


        cardViewRunningBill = findViewById(R.id.card_view_running_bill);
        textViewRunningBillTitle = findViewById(R.id.text_view_running_bill_title);
        linearLayoutRunningBill = findViewById(R.id.linear_layout_running_bill);
        textInputLayoutBillTitle = findViewById(R.id.text_input_layout_bill_title);
        editTextBillTitle = findViewById(R.id.edit_text_bill_title);
        textInputLayoutNumberOfGraceDaysLeft = findViewById(R.id.text_input_layout_number_of_grace_days_left);
        editTextNumberOfGraceDaysLeft = findViewById(R.id.edit_text_number_of_grace_days_left);
        textInputLayoutBillNumberOfActiveStudents = findViewById(R.id.text_input_layout_bill_number_of_active_students);
        editTextBillNumberOfActiveStudents = findViewById(R.id.edit_text_bill_number_of_active_students);
        textInputLayoutChargePerActiveStudent = findViewById(R.id.text_input_layout_charge_per_active_student);
        editTextChargePerActiveStudent = findViewById(R.id.edit_text_charge_per_active_student);
        textInputLayoutChargeForActiveStudent = findViewById(R.id.text_input_layout_charge_for_active_student);
        editTextChargeForActiveStudent = findViewById(R.id.edit_text_charge_for_active_student);
        textInputLayoutBillNumberOfSmsSent = findViewById(R.id.text_input_layout_bill_number_of_sms_sent);
        editTextBillNumberOfSmsSent = findViewById(R.id.edit_text_bill_number_of_sms_sent);
        textInputLayoutChargePerSmsSent = findViewById(R.id.text_input_layout_charge_per_sms_sent);
        editTextChargePerSmsSent = findViewById(R.id.edit_text_charge_per_sms_sent);
        textInputLayoutChargeForSmsSent = findViewById(R.id.text_input_layout_charge_for_sms_sent);
        editTextChargeForSmsSent = findViewById(R.id.edit_text_charge_for_sms_sent);
        textInputLayoutBillNumberOfApiCalls = findViewById(R.id.text_input_layout_bill_number_of_api_calls);
        editTextBillNumberOfApiCalls = findViewById(R.id.edit_text_bill_number_of_api_calls);
        textInputLayoutBillSizeOfApiCalls = findViewById(R.id.text_input_layout_bill_size_of_api_calls);
        editTextBillSizeOfApiCalls = findViewById(R.id.edit_text_bill_size_of_api_calls);
        textInputLayoutBillDateOfExpiry = findViewById(R.id.text_input_layout_bill_date_of_expiry);
        editTextBillDateOfExpiry = findViewById(R.id.edit_text_bill_date_of_expiry);
        textInputLayoutBillDateOfGraceExpiry = findViewById(R.id.text_input_layout_bill_date_of_grace_expiry);
        editTextBillDateOfGraceExpiry = findViewById(R.id.edit_text_bill_date_of_grace_expiry);
        textInputLayoutTotalBillPreTax = findViewById(R.id.text_input_layout_total_bill_pre_tax);
        editTextTotalBillPreTax = findViewById(R.id.edit_text_total_bill_pre_tax);
        textInputLayoutBillTaxRate = findViewById(R.id.text_input_layout_bill_tax_rate);
        editTextBillTaxRate = findViewById(R.id.edit_text_bill_tax_rate);
        textInputLayoutBillTaxTitle = findViewById(R.id.text_input_layout_bill_tax_title);
        editTextBillTaxTitle = findViewById(R.id.edit_text_bill_tax_title);
        textInputLayoutBillTaxedAmount = findViewById(R.id.text_input_layout_bill_taxed_amount);
        editTextBillTaxedAmount = findViewById(R.id.edit_text_bill_taxed_amount);
        textInputLayoutTotalBillPostTax = findViewById(R.id.text_input_layout_total_bill_post_tax);
        editTextTotalBillPostTax = findViewById(R.id.edit_text_total_bill_post_tax);
        textInputLayoutNumberOfPlanDaysLeft = findViewById(R.id.text_input_layout_number_of_plan_days_left);
        editTextNumberOfPlanDaysLeft = findViewById(R.id.edit_text_number_of_plan_days_left);


        cardViewTotal = findViewById(R.id.card_view_total);
        textViewTotalTitle = findViewById(R.id.text_view_total_title);
        linearLayoutTotal = findViewById(R.id.linear_layout_total);
        textInputLayoutTotalNumberOfSmsSent = findViewById(R.id.text_input_layout_total_number_of_sms_sent);
        editTextTotalNumberOfSmsSent = findViewById(R.id.edit_text_total_number_of_sms_sent);
        textInputLayoutTotalNumberOfFirebaseMessages = findViewById(R.id.text_input_layout_total_number_of_firebase_messages);
        editTextTotalNumberOfFirebaseMessages = findViewById(R.id.edit_text_total_number_of_firebase_messages);
        textInputLayoutTotalSizeOfFirebaseStorage = findViewById(R.id.text_input_layout_total_size_of_firebase_storage);
        editTextTotalSizeOfFirebaseStorage = findViewById(R.id.edit_text_total_size_of_firebase_storage);
        textInputLayoutTotalNumberOfApiCalls = findViewById(R.id.text_input_layout_total_number_of_api_calls);
        editTextTotalNumberOfApiCalls = findViewById(R.id.edit_text_total_number_of_api_calls);
        textInputLayoutTotalSizeOfApiCalls = findViewById(R.id.text_input_layout_total_size_of_api_calls);
        editTextTotalSizeOfApiCalls = findViewById(R.id.edit_text_total_size_of_api_calls);
        textInputLayoutTotalBilledAmount = findViewById(R.id.text_input_layout_total_billed_amount);
        editTextTotalBilledAmount = findViewById(R.id.edit_text_total_billed_amount);
        textInputLayoutTotalPaidAmount = findViewById(R.id.text_input_layout_total_paid_amount);
        editTextTotalPaidAmount = findViewById(R.id.edit_text_total_paid_amount);
        textInputLayoutTotalTaxedAmount = findViewById(R.id.text_input_layout_total_taxed_amount);
        editTextTotalTaxedAmount = findViewById(R.id.edit_text_total_taxed_amount);


        cardViewTotalNumberOfUsers = findViewById(R.id.card_view_total_number_of_users);
        textViewTotalNumberOfUsersTitle = findViewById(R.id.text_view_total_number_of_users_title);
        fitChartTotalNumberOfUsers = findViewById(R.id.chart_total_number_of_users);
        textViewTotalUsersNumber = findViewById(R.id.text_view_total_users_number);
        textViewTotalUsersTitle = findViewById(R.id.text_view_total_users_title);
        linearLayoutTotalNumberOfUsers = findViewById(R.id.linear_layout_total_number_of_users);
        linearLayoutNumberOfTotalStudents = findViewById(R.id.linear_layout_number_of_total_students);
        textViewNumberOfTotalStudentsTag = findViewById(R.id.text_view_number_of_total_students_tag);
        textViewNumberOfTotalStudents = findViewById(R.id.text_view_number_of_total_students);
        linearLayoutNumberOfTotalGuardians = findViewById(R.id.linear_layout_number_of_total_guardians);
        textViewNumberOfTotalGuardiansTag = findViewById(R.id.text_view_number_of_total_guardians_tag);
        textViewNumberOfTotalGuardians = findViewById(R.id.text_view_number_of_total_guardians);
        linearLayoutNumberOfTotalTeachers = findViewById(R.id.linear_layout_number_of_total_teachers);
        textViewNumberOfTotalTeachersTag = findViewById(R.id.text_view_number_of_total_teachers_tag);
        textViewNumberOfTotalTeachers = findViewById(R.id.text_view_number_of_total_teachers);
        linearLayoutNumberOfTotalExStudents = findViewById(R.id.linear_layout_number_of_total_ex_students);
        textViewNumberOfTotalExStudentsTag = findViewById(R.id.text_view_number_of_total_ex_students_tag);
        textViewNumberOfTotalExStudents = findViewById(R.id.text_view_number_of_total_ex_students);
        linearLayoutNumberOfTotalStaff = findViewById(R.id.linear_layout_number_of_total_staff);
        textViewNumberOfTotalStaffTag = findViewById(R.id.text_view_number_of_total_staff_tag);
        textViewNumberOfTotalStaff = findViewById(R.id.text_view_number_of_total_staff);
        linearLayoutNumberOfTotalPrincipals = findViewById(R.id.linear_layout_number_of_total_principals);
        textViewNumberOfTotalPrincipalsTag = findViewById(R.id.text_view_number_of_total_principals_tag);
        textViewNumberOfTotalPrincipals = findViewById(R.id.text_view_number_of_total_principals);
        linearLayoutNumberOfTotalSchoolAdmins = findViewById(R.id.linear_layout_number_of_total_school_admins);
        textViewNumberOfTotalSchoolAdminsTag = findViewById(R.id.text_view_number_of_total_school_admins_tag);
        textViewNumberOfTotalSchoolAdmins = findViewById(R.id.text_view_number_of_total_school_admins);
        linearLayoutNumberOfTotalTrustees = findViewById(R.id.linear_layout_number_of_total_trustees);
        textViewNumberOfTotalTrusteesTag = findViewById(R.id.text_view_number_of_total_trustees_tag);
        textViewNumberOfTotalTrustees = findViewById(R.id.text_view_number_of_total_trustees);


        cardViewTotalNumberOfAppActivatedUsers = findViewById(R.id.card_view_total_number_of_app_activated_users);
        textViewTotalNumberOfAppActivatedUsersTitle = findViewById(R.id.text_view_total_number_of_app_activated_users_title);
        fitChartTotalNumberOfAppActivatedUsers = findViewById(R.id.chart_total_number_of_app_activated_users);
        textViewTotalAppActivatedUsersNumber = findViewById(R.id.text_view_total_app_activated_users_number);
        textViewTotalAppActivatedUsersTitle = findViewById(R.id.text_view_total_app_activated_users_title);
        linearLayoutTotalNumberOfAppActivatedUsers = findViewById(R.id.linear_layout_total_number_of_app_activated_users);
        linearLayoutNumberOfAppActivatedTotalStudents = findViewById(R.id.linear_layout_number_of_app_activated_total_students);
        textViewNumberOfAppActivatedTotalStudentsTag = findViewById(R.id.text_view_number_of_app_activated_total_students_tag);
        textViewNumberOfAppActivatedTotalStudents = findViewById(R.id.text_view_number_of_app_activated_total_students);
        linearLayoutNumberOfAppActivatedTotalGuardians = findViewById(R.id.linear_layout_number_of_app_activated_total_guardians);
        textViewNumberOfAppActivatedTotalGuardiansTag = findViewById(R.id.text_view_number_of_app_activated_total_guardians_tag);
        textViewNumberOfAppActivatedTotalGuardians = findViewById(R.id.text_view_number_of_app_activated_total_guardians);
        linearLayoutNumberOfAppActivatedTotalTeachers = findViewById(R.id.linear_layout_number_of_app_activated_total_teachers);
        textViewNumberOfAppActivatedTotalTeachersTag = findViewById(R.id.text_view_number_of_app_activated_total_teachers_tag);
        textViewNumberOfAppActivatedTotalTeachers = findViewById(R.id.text_view_number_of_app_activated_total_teachers);
        linearLayoutNumberOfAppActivatedTotalExStudents = findViewById(R.id.linear_layout_number_of_app_activated_total_ex_students);
        textViewNumberOfAppActivatedTotalExStudentsTag = findViewById(R.id.text_view_number_of_app_activated_total_ex_students_tag);
        textViewNumberOfAppActivatedTotalExStudents = findViewById(R.id.text_view_number_of_app_activated_total_ex_students);
        linearLayoutNumberOfAppActivatedTotalStaff = findViewById(R.id.linear_layout_number_of_app_activated_total_staff);
        textViewNumberOfAppActivatedTotalStaffTag = findViewById(R.id.text_view_number_of_app_activated_total_staff_tag);
        textViewNumberOfAppActivatedTotalStaff = findViewById(R.id.text_view_number_of_app_activated_total_staff);
        linearLayoutNumberOfAppActivatedTotalPrincipals = findViewById(R.id.linear_layout_number_of_app_activated_total_principals);
        textViewNumberOfAppActivatedTotalPrincipalsTag = findViewById(R.id.text_view_number_of_app_activated_total_principals_tag);
        textViewNumberOfAppActivatedTotalPrincipals = findViewById(R.id.text_view_number_of_app_activated_total_principals);
        linearLayoutNumberOfAppActivatedTotalSchoolAdmins = findViewById(R.id.linear_layout_number_of_app_activated_total_school_admins);
        textViewNumberOfAppActivatedTotalSchoolAdminsTag = findViewById(R.id.text_view_number_of_app_activated_total_school_admins_tag);
        textViewNumberOfAppActivatedTotalSchoolAdmins = findViewById(R.id.text_view_number_of_app_activated_total_school_admins);
        linearLayoutNumberOfAppActivatedTotalTrustees = findViewById(R.id.linear_layout_number_of_app_activated_total_trustees);
        textViewNumberOfAppActivatedTotalTrusteesTag = findViewById(R.id.text_view_number_of_app_activated_total_trustees_tag);
        textViewNumberOfAppActivatedTotalTrustees = findViewById(R.id.text_view_number_of_app_activated_total_trustees);


        cardViewTotalNumberOfOnlineUsers = findViewById(R.id.card_view_total_number_of_online_users);
        textViewTotalNumberOfOnlineUsersTitle = findViewById(R.id.text_view_total_number_of_online_users_title);
        fitChartTotalNumberOfOnlineUsers = findViewById(R.id.chart_total_number_of_online_users);
        textViewTotalOnlineUsersNumber = findViewById(R.id.text_view_total_online_users_number);
        textViewTotalOnlineUsersTitle = findViewById(R.id.text_view_total_online_users_title);
        linearLayoutTotalNumberOfOnlineUsers = findViewById(R.id.linear_layout_total_number_of_online_users);
        linearLayoutNumberOfOnlineTotalStudents = findViewById(R.id.linear_layout_number_of_online_total_students);
        textViewNumberOfOnlineTotalStudentsTag = findViewById(R.id.text_view_number_of_online_total_students_tag);
        textViewNumberOfOnlineTotalStudents = findViewById(R.id.text_view_number_of_online_total_students);
        linearLayoutNumberOfOnlineTotalGuardians = findViewById(R.id.linear_layout_number_of_online_total_guardians);
        textViewNumberOfOnlineTotalGuardiansTag = findViewById(R.id.text_view_number_of_online_total_guardians_tag);
        textViewNumberOfOnlineTotalGuardians = findViewById(R.id.text_view_number_of_online_total_guardians);
        linearLayoutNumberOfOnlineTotalTeachers = findViewById(R.id.linear_layout_number_of_online_total_teachers);
        textViewNumberOfOnlineTotalTeachersTag = findViewById(R.id.text_view_number_of_online_total_teachers_tag);
        textViewNumberOfOnlineTotalTeachers = findViewById(R.id.text_view_number_of_online_total_teachers);
        linearLayoutNumberOfOnlineTotalExStudents = findViewById(R.id.linear_layout_number_of_online_total_ex_students);
        textViewNumberOfOnlineTotalExStudentsTag = findViewById(R.id.text_view_number_of_online_total_ex_students_tag);
        textViewNumberOfOnlineTotalExStudents = findViewById(R.id.text_view_number_of_online_total_ex_students);
        linearLayoutNumberOfOnlineTotalStaff = findViewById(R.id.linear_layout_number_of_online_total_staff);
        textViewNumberOfOnlineTotalStaffTag = findViewById(R.id.text_view_number_of_online_total_staff_tag);
        textViewNumberOfOnlineTotalStaff = findViewById(R.id.text_view_number_of_online_total_staff);
        linearLayoutNumberOfOnlineTotalPrincipals = findViewById(R.id.linear_layout_number_of_online_total_principals);
        textViewNumberOfOnlineTotalPrincipalsTag = findViewById(R.id.text_view_number_of_online_total_principals_tag);
        textViewNumberOfOnlineTotalPrincipals = findViewById(R.id.text_view_number_of_online_total_principals);
        linearLayoutNumberOfOnlineTotalSchoolAdmins = findViewById(R.id.linear_layout_number_of_online_total_school_admins);
        textViewNumberOfOnlineTotalSchoolAdminsTag = findViewById(R.id.text_view_number_of_online_total_school_admins_tag);
        textViewNumberOfOnlineTotalSchoolAdmins = findViewById(R.id.text_view_number_of_online_total_school_admins);
        linearLayoutNumberOfOnlineTotalTrustees = findViewById(R.id.linear_layout_number_of_online_total_trustees);
        textViewNumberOfOnlineTotalTrusteesTag = findViewById(R.id.text_view_number_of_online_total_trustees_tag);
        textViewNumberOfOnlineTotalTrustees = findViewById(R.id.text_view_number_of_online_total_trustees);


        cardViewTotalNumberOfSmsActivatedUsers = findViewById(R.id.card_view_total_number_of_sms_activated_users);
        textViewTotalNumberOfSmsActivatedUsersTitle = findViewById(R.id.text_view_total_number_of_sms_activated_users_title);
        fitChartTotalNumberOfSmsActivatedUsers = findViewById(R.id.chart_total_number_of_sms_activated_users);
        textViewTotalSmsActivatedUsersNumber = findViewById(R.id.text_view_total_sms_activated_users_number);
        textViewTotalSmsActivatedUsersTitle = findViewById(R.id.text_view_total_sms_activated_users_title);
        linearLayoutTotalNumberOfSmsActivatedUsers = findViewById(R.id.linear_layout_total_number_of_sms_activated_users);
        linearLayoutNumberOfSmsActivatedTotalStudents = findViewById(R.id.linear_layout_number_of_sms_activated_total_students);
        textViewNumberOfSmsActivatedTotalStudentsTag = findViewById(R.id.text_view_number_of_sms_activated_total_students_tag);
        textViewNumberOfSmsActivatedTotalStudents = findViewById(R.id.text_view_number_of_sms_activated_total_students);
        linearLayoutNumberOfSmsActivatedTotalGuardians = findViewById(R.id.linear_layout_number_of_sms_activated_total_guardians);
        textViewNumberOfSmsActivatedTotalGuardiansTag = findViewById(R.id.text_view_number_of_sms_activated_total_guardians_tag);
        textViewNumberOfSmsActivatedTotalGuardians = findViewById(R.id.text_view_number_of_sms_activated_total_guardians);
        linearLayoutNumberOfSmsActivatedTotalTeachers = findViewById(R.id.linear_layout_number_of_sms_activated_total_teachers);
        textViewNumberOfSmsActivatedTotalTeachersTag = findViewById(R.id.text_view_number_of_sms_activated_total_teachers_tag);
        textViewNumberOfSmsActivatedTotalTeachers = findViewById(R.id.text_view_number_of_sms_activated_total_teachers);
        linearLayoutNumberOfSmsActivatedTotalExStudents = findViewById(R.id.linear_layout_number_of_sms_activated_total_ex_students);
        textViewNumberOfSmsActivatedTotalExStudentsTag = findViewById(R.id.text_view_number_of_sms_activated_total_ex_students_tag);
        textViewNumberOfSmsActivatedTotalExStudents = findViewById(R.id.text_view_number_of_sms_activated_total_ex_students);
        linearLayoutNumberOfSmsActivatedTotalStaff = findViewById(R.id.linear_layout_number_of_sms_activated_total_staff);
        textViewNumberOfSmsActivatedTotalStaffTag = findViewById(R.id.text_view_number_of_sms_activated_total_staff_tag);
        textViewNumberOfSmsActivatedTotalStaff = findViewById(R.id.text_view_number_of_sms_activated_total_staff);
        linearLayoutNumberOfSmsActivatedTotalPrincipals = findViewById(R.id.linear_layout_number_of_sms_activated_total_principals);
        textViewNumberOfSmsActivatedTotalPrincipalsTag = findViewById(R.id.text_view_number_of_sms_activated_total_principals_tag);
        textViewNumberOfSmsActivatedTotalPrincipals = findViewById(R.id.text_view_number_of_sms_activated_total_principals);
        linearLayoutNumberOfSmsActivatedTotalSchoolAdmins = findViewById(R.id.linear_layout_number_of_sms_activated_total_school_admins);
        textViewNumberOfSmsActivatedTotalSchoolAdminsTag = findViewById(R.id.text_view_number_of_sms_activated_total_school_admins_tag);
        textViewNumberOfSmsActivatedTotalSchoolAdmins = findViewById(R.id.text_view_number_of_sms_activated_total_school_admins);
        linearLayoutNumberOfSmsActivatedTotalTrustees = findViewById(R.id.linear_layout_number_of_sms_activated_total_trustees);
        textViewNumberOfSmsActivatedTotalTrusteesTag = findViewById(R.id.text_view_number_of_sms_activated_total_trustees_tag);
        textViewNumberOfSmsActivatedTotalTrustees = findViewById(R.id.text_view_number_of_sms_activated_total_trustees);


        cardViewSchoolAdminMain = findViewById(R.id.card_view_school_admin_main);
        textViewSchoolAdminMainTag = findViewById(R.id.text_view_school_admin_main_tag);
        linearLayoutMainSchoolAdminMain = findViewById(R.id.linear_layout_main_school_admin_main);
        relativeLayoutImageMainSchoolAdminMain = findViewById(R.id.relative_layout_image_main_school_admin_main);
        relativeLayoutOuterCircleImageViewSchoolAdminMain = findViewById(R.id.relative_layout_outer_circle_image_view_school_admin_main);
        circleImageViewPicSchoolAdminMain = findViewById(R.id.circle_image_view_pic_school_admin_main);
        relativeLayoutInnerTextViewSchoolAdminMain = findViewById(R.id.relative_layout_inner_text_view_school_admin_main);
        textViewAbbSchoolAdminMain = findViewById(R.id.text_view_abb_school_admin_main);
        textViewSchoolAdminMainTitle = findViewById(R.id.text_view_school_admin_main_title);


        cardViewPrimeSchool = findViewById(R.id.card_view_prime_school);
        textViewPrimeSchoolTag = findViewById(R.id.text_view_prime_school_tag);
        linearLayoutMainPrimeSchool = findViewById(R.id.linear_layout_main_prime_school);
        relativeLayoutImageMainPrimeSchool = findViewById(R.id.relative_layout_image_main_prime_school);
        relativeLayoutOuterCircleImageViewPrimeSchool = findViewById(R.id.relative_layout_outer_circle_image_view_prime_school);
        circleImageViewPicPrimeSchool = findViewById(R.id.circle_image_view_pic_prime_school);
        relativeLayoutInnerTextViewPrimeSchool = findViewById(R.id.relative_layout_inner_text_view_prime_school);
        textViewAbbPrimeSchool = findViewById(R.id.text_view_abb_prime_school);
        textViewPrimeSchoolTitle = findViewById(R.id.text_view_prime_school_title);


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

        /*Manage intents here*/
        type = getIntent().getStringExtra("type");
        if (type.equalsIgnoreCase("create")) {
            changesMade = true;
            canEdit = true;
            fabEdit.hide();
        } else {
            getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN);
            fabEdit.show();
        }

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
        textViewActivityTitle.setVisibility(VISIBLE);
        textViewActivityTitle.setTypeface(mTypefaceHeading);
        textViewActivityTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorToolbarTextColor(USER_SUB_ACCOUNT_TYPE)));

        cardViewIsActive.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxIsActive.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxIsActive.setTypeface(mTypefaceSubHeading);
        checkBoxIsActive.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    schoolIsActive = 1;
                    AnimationHelper.collapse(linearLayoutIsActive);
                } else {
                    schoolIsActive = 0;
                    AnimationHelper.expand(linearLayoutIsActive);
                }
            }
        });

        textInputLayoutReasonForDeactivation.setCounterEnabled(true);
        textInputLayoutReasonForDeactivation.setErrorEnabled(true);
        textInputLayoutReasonForDeactivation.setCounterMaxLength(240);
        textInputLayoutReasonForDeactivation.setTypeface(mTypefaceHeading);

        editTextReasonForDeactivation.setTypeface(mTypefaceSubHeading);
        editTextReasonForDeactivation.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutReasonForDeactivation.setHint("");
            editTextReasonForDeactivation.setHint("Reason for deactivation");
            editTextReasonForDeactivation.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextReasonForDeactivation.setHint("");
            textInputLayoutReasonForDeactivation.setHint("Reason for deactivation");
        }


        cardViewPrivateServer.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxHasPrivateServer.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasPrivateServer.setTypeface(mTypefaceSubHeading);
        checkBoxHasPrivateServer.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasPrivateServer = 1;
                    AnimationHelper.expand(linearLayoutPrivateServer);
                } else {
                    hasPrivateServer = 0;
                    AnimationHelper.collapse(linearLayoutPrivateServer);
                }
            }
        });

        textInputLayoutIpAddress.setCounterEnabled(true);
        textInputLayoutIpAddress.setErrorEnabled(true);
        textInputLayoutIpAddress.setCounterMaxLength(100);
        textInputLayoutIpAddress.setTypeface(mTypefaceHeading);

        editTextIpAddress.setTypeface(mTypefaceSubHeading);
        editTextIpAddress.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutIpAddress.setHint("");
            editTextIpAddress.setHint("Ip address");
            editTextIpAddress.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextIpAddress.setHint("");
            textInputLayoutIpAddress.setHint("Ip address");
        }

        textInputLayoutUserName.setCounterEnabled(true);
        textInputLayoutUserName.setErrorEnabled(true);
        textInputLayoutUserName.setCounterMaxLength(100);
        textInputLayoutUserName.setTypeface(mTypefaceHeading);

        editTextUserName.setTypeface(mTypefaceSubHeading);
        editTextUserName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutUserName.setHint("");
            editTextUserName.setHint("User name");
            editTextUserName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextUserName.setHint("");
            textInputLayoutUserName.setHint("User name");
        }

        textInputLayoutPassword.setCounterEnabled(true);
        textInputLayoutPassword.setErrorEnabled(true);
        textInputLayoutPassword.setCounterMaxLength(100);
        textInputLayoutPassword.setTypeface(mTypefaceHeading);

        editTextPassword.setTypeface(mTypefaceSubHeading);
        editTextPassword.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutPassword.setHint("");
            editTextPassword.setHint("Password");
            editTextPassword.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextPassword.setHint("");
            textInputLayoutPassword.setHint("Password");
        }


        cardViewGuestSchool.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewGuestSchoolTag.setTypeface(mTypefaceSubHeading);
        textViewGuestSchoolTag.setTextColor(ContextCompat.getColor(textViewGuestSchoolTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewGuestSchoolTitle.setTypeface(mTypefaceHeading);
        textViewGuestSchoolTitle.setTextColor(ContextCompat.getColor(textViewGuestSchoolTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        textViewGuestSchoolDescription.setTypeface(mTypefaceSubHeading);
        textViewGuestSchoolDescription.setTextColor(ContextCompat.getColor(textViewGuestSchoolDescription.getContext(), ColorProvider.ColorPrimaryText()));

        buttonSelectGuestSchool.setTypeface(mTypefaceHeading);
        buttonSelectGuestSchool.setBackgroundColor(ContextCompat.getColor(buttonSelectGuestSchool.getContext(), R.color.ColorButtonSelect));
        buttonSelectGuestSchool.setTextColor(ContextCompat.getColor(buttonSelectGuestSchool.getContext(), R.color.ColorWhite));
        buttonSelectGuestSchool.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title", "Select guest school");
                intent.putExtra("select", "guest_school");
                intent.putExtra("type", "non_prime");
                intent.putExtra("id", 0);
                startActivityForResult(intent, REQUEST_SELECT_GUEST_SCHOOL);
            }
        });

        cardViewPlan.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewPlanTag.setTypeface(mTypefaceSubHeading);
        textViewPlanTag.setTextColor(ContextCompat.getColor(textViewPlanTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewPlanTitle.setTypeface(mTypefaceHeading);
        textViewPlanTitle.setTextColor(ContextCompat.getColor(textViewPlanTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        textViewPlanDescription.setTypeface(mTypefaceSubHeading);
        textViewPlanDescription.setTextColor(ContextCompat.getColor(textViewPlanDescription.getContext(), ColorProvider.ColorPrimaryText()));
        buttonSelectPlan.setTypeface(mTypefaceHeading);
        buttonSelectPlan.setBackgroundColor(ContextCompat.getColor(buttonSelectPlan.getContext(), R.color.ColorButtonSelect));
        buttonSelectPlan.setTextColor(ContextCompat.getColor(buttonSelectPlan.getContext(), R.color.ColorWhite));
        buttonSelectPlan.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title", "Select subscription plan");
                intent.putExtra("select", "subscription_plan");
                intent.putExtra("type", "all");
                intent.putExtra("id", 0);
                startActivityForResult(intent, REQUEST_SELECT_SUBSCRIPTION_PLAN);
            }
        });


        textInputLayoutPrePaidNumberOfStudents.setCounterEnabled(true);
        textInputLayoutPrePaidNumberOfStudents.setErrorEnabled(true);
        textInputLayoutPrePaidNumberOfStudents.setCounterMaxLength(10);
        textInputLayoutPrePaidNumberOfStudents.setTypeface(mTypefaceHeading);

        editTextPrePaidNumberOfStudents.setTypeface(mTypefaceSubHeading);
        editTextPrePaidNumberOfStudents.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutPrePaidNumberOfStudents.setHint("");
            editTextPrePaidNumberOfStudents.setHint("Pre paid number of students");
            editTextPrePaidNumberOfStudents.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextPrePaidNumberOfStudents.setHint("");
            textInputLayoutPrePaidNumberOfStudents.setHint("Pre paid number of students");
        }


        cardViewSchoolServices.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxHasAlumniManagement.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasAlumniManagement.setTypeface(mTypefaceSubHeading);
        checkBoxHasAlumniManagement.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasAlumniManagement = 1;
                } else {
                    hasAlumniManagement = 0;
                }
            }
        });

        checkBoxHasChatService.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasChatService.setTypeface(mTypefaceSubHeading);
        checkBoxHasChatService.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasChatService = 1;
                } else {
                    hasChatService = 0;
                }
            }
        });

        checkBoxHasContactsService.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasContactsService.setTypeface(mTypefaceSubHeading);
        checkBoxHasContactsService.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasContactsService = 1;
                } else {
                    hasContactsService = 0;
                }
            }
        });

        checkBoxHasNewsService.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasNewsService.setTypeface(mTypefaceSubHeading);
        checkBoxHasNewsService.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasNewsService = 1;
                } else {
                    hasNewsService = 0;
                }
            }
        });

        checkBoxHasSchoolBusService.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasSchoolBusService.setTypeface(mTypefaceSubHeading);
        checkBoxHasSchoolBusService.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasSchoolBusService = 1;
                } else {
                    hasSchoolBusService = 0;
                }
            }
        });

        checkBoxAutoConfirmEmployeeLocationAttendance.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxAutoConfirmEmployeeLocationAttendance.setTypeface(mTypefaceSubHeading);
        checkBoxAutoConfirmEmployeeLocationAttendance.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    autoConfirmEmployeeLocationAttendance = 1;
                } else {
                    autoConfirmEmployeeLocationAttendance = 0;
                }
            }
        });

        checkBoxAutoConfirmStudentLocationAttendance.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxAutoConfirmStudentLocationAttendance.setTypeface(mTypefaceSubHeading);
        checkBoxAutoConfirmStudentLocationAttendance.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    autoConfirmStudentLocationAttendance = 1;
                } else {
                    autoConfirmStudentLocationAttendance = 0;
                }
            }
        });

        checkBoxTrackEmployeeLocationDuringWorkingHours.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxTrackEmployeeLocationDuringWorkingHours.setTypeface(mTypefaceSubHeading);
        checkBoxTrackEmployeeLocationDuringWorkingHours.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    trackEmployeeLocationDuringWorkingHours = 1;
                } else {
                    trackEmployeeLocationDuringWorkingHours = 0;
                }
            }
        });

        checkBoxHasEmployeePerformanceReviews.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasEmployeePerformanceReviews.setTypeface(mTypefaceSubHeading);
        checkBoxHasEmployeePerformanceReviews.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasEmployeePerformanceReviews = 1;
                    AnimationHelper.expand(linearLayoutEmployeeReviews);
                } else {
                    hasEmployeePerformanceReviews = 0;
                    AnimationHelper.collapse(linearLayoutEmployeeReviews);
                }
            }
        });

        checkBoxEmployeeReviewShow.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxEmployeeReviewShow.setTypeface(mTypefaceSubHeading);
        checkBoxEmployeeReviewShow.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    employeeReviewShow = 1;
                } else {
                    employeeReviewShow = 0;
                }
            }
        });

        checkBoxEmployeeReviewShowScores.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxEmployeeReviewShowScores.setTypeface(mTypefaceSubHeading);
        checkBoxEmployeeReviewShowScores.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    employeeReviewShowScores = 1;
                } else {
                    employeeReviewShowScores = 0;
                }
            }
        });

        textInputLayoutEmployeeReviewInterval.setCounterEnabled(true);
        textInputLayoutEmployeeReviewInterval.setErrorEnabled(true);
        textInputLayoutEmployeeReviewInterval.setCounterMaxLength(2);
        textInputLayoutEmployeeReviewInterval.setTypeface(mTypefaceHeading);

        editTextEmployeeReviewInterval.setTypeface(mTypefaceSubHeading);
        editTextEmployeeReviewInterval.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutEmployeeReviewInterval.setHint("");
            editTextEmployeeReviewInterval.setHint("Employee review interval (in months)");
            editTextEmployeeReviewInterval.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextEmployeeReviewInterval.setHint("");
            textInputLayoutEmployeeReviewInterval.setHint("Employee review interval (in months)");
        }


        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textInputLayoutSchoolDoctorName.setCounterEnabled(true);
        textInputLayoutSchoolDoctorName.setErrorEnabled(true);
        textInputLayoutSchoolDoctorName.setCounterMaxLength(150);
        textInputLayoutSchoolDoctorName.setTypeface(mTypefaceHeading);

        editTextSchoolDoctorName.setTypeface(mTypefaceSubHeading);
        editTextSchoolDoctorName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSchoolDoctorName.setHint("");
            editTextSchoolDoctorName.setHint("School doctor name");
            editTextSchoolDoctorName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextSchoolDoctorName.setHint("");
            textInputLayoutSchoolDoctorName.setHint("School doctor name");
        }

        textInputLayoutSchoolDoctorPhoneNumber.setCounterEnabled(true);
        textInputLayoutSchoolDoctorPhoneNumber.setErrorEnabled(true);
        textInputLayoutSchoolDoctorPhoneNumber.setCounterMaxLength(20);
        textInputLayoutSchoolDoctorPhoneNumber.setTypeface(mTypefaceHeading);

        editTextSchoolDoctorPhoneNumber.setTypeface(mTypefaceSubHeading);
        editTextSchoolDoctorPhoneNumber.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSchoolDoctorPhoneNumber.setHint("");
            editTextSchoolDoctorPhoneNumber.setHint("School doctor phone number");
            editTextSchoolDoctorPhoneNumber.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextSchoolDoctorPhoneNumber.setHint("");
            textInputLayoutSchoolDoctorPhoneNumber.setHint("School doctor phone number");
        }

        textInputLayoutExStudentProofTitle.setCounterEnabled(true);
        textInputLayoutExStudentProofTitle.setErrorEnabled(true);
        textInputLayoutExStudentProofTitle.setCounterMaxLength(150);
        textInputLayoutExStudentProofTitle.setTypeface(mTypefaceHeading);

        editTextExStudentProofTitle.setTypeface(mTypefaceSubHeading);
        editTextExStudentProofTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutExStudentProofTitle.setHint("");
            editTextExStudentProofTitle.setHint("Ex-student proof title");
            editTextExStudentProofTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextExStudentProofTitle.setHint("");
            textInputLayoutExStudentProofTitle.setHint("Ex-student proof title");
        }

        textInputLayoutExStudentProofDescription.setCounterEnabled(true);
        textInputLayoutExStudentProofDescription.setErrorEnabled(true);
        textInputLayoutExStudentProofDescription.setCounterMaxLength(500);
        textInputLayoutExStudentProofDescription.setTypeface(mTypefaceHeading);

        editTextExStudentProofDescription.setTypeface(mTypefaceSubHeading);
        editTextExStudentProofDescription.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutExStudentProofDescription.setHint("");
            editTextExStudentProofDescription.setHint("Ex-student proof description");
            editTextExStudentProofDescription.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextExStudentProofDescription.setHint("");
            textInputLayoutExStudentProofDescription.setHint("Ex-student proof description");
        }

        textInputLayoutUPIId.setCounterEnabled(true);
        textInputLayoutUPIId.setErrorEnabled(true);
        textInputLayoutUPIId.setCounterMaxLength(500);
        textInputLayoutUPIId.setTypeface(mTypefaceHeading);

        editTextUPIId.setTypeface(mTypefaceSubHeading);
        editTextUPIId.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutUPIId.setHint("");
            editTextUPIId.setHint("UPI id number");
            editTextUPIId.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextUPIId.setHint("");
            textInputLayoutUPIId.setHint("UPI id number");
        }

        textInputLayoutGSTIN.setCounterEnabled(true);
        textInputLayoutGSTIN.setErrorEnabled(true);
        textInputLayoutGSTIN.setCounterMaxLength(500);
        textInputLayoutGSTIN.setTypeface(mTypefaceHeading);

        editTextGSTIN.setTypeface(mTypefaceSubHeading);
        editTextGSTIN.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutGSTIN.setHint("");
            editTextGSTIN.setHint("GSTIN number");
            editTextGSTIN.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextGSTIN.setHint("");
            textInputLayoutGSTIN.setHint("GSTIN number");
        }


        cardViewWorkingHours.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewWorkingHoursTitle.setText(R.string.institue_working_hours);
        textViewWorkingHoursTitle.setTypeface(mTypefaceSubHeading);
        textViewWorkingHoursTitle.setTextColor(ContextCompat.getColor(textViewWorkingHoursTitle.getContext(), ColorProvider.ColorSecondaryText()));

        textInputLayoutSchoolStartTime.setCounterEnabled(true);
        textInputLayoutSchoolStartTime.setErrorEnabled(true);
        textInputLayoutSchoolStartTime.setTypeface(mTypefaceHeading);

        editTextSchoolStartTime.setTypeface(mTypefaceSubHeading);
        editTextSchoolStartTime.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSchoolStartTime.setHint("");
            editTextSchoolStartTime.setHint("Start time");
            editTextSchoolStartTime.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextSchoolStartTime.setHint("");
            textInputLayoutSchoolStartTime.setHint("Start time");
        }

        editTextSchoolStartTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Current Time
                final Calendar c = Calendar.getInstance();
                mHour = c.get(Calendar.HOUR_OF_DAY);
                mMinute = c.get(Calendar.MINUTE);

                // Launch Time Picker Dialog
                TimePickerDialog timePickerDialog = new TimePickerDialog(view.getContext(),
                        new TimePickerDialog.OnTimeSetListener() {

                            @Override
                            public void onTimeSet(TimePicker view, int hourOfDay,
                                                  int minute) {
                                if (minute == 0) {
                                    editTextSchoolStartTime.setText(hourOfDay + ":" + "00" + "");
                                } else {
                                    editTextSchoolStartTime.setText(hourOfDay + ":" + minute + "");
                                }
                            }
                        }, mHour, mMinute, true);
                timePickerDialog.show();
            }
        });

        textInputLayoutSchoolEndTime.setCounterEnabled(true);
        textInputLayoutSchoolEndTime.setErrorEnabled(true);
        textInputLayoutSchoolEndTime.setTypeface(mTypefaceHeading);

        editTextSchoolEndTime.setTypeface(mTypefaceSubHeading);
        editTextSchoolEndTime.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutSchoolEndTime.setHint("");
            editTextSchoolEndTime.setHint("End time");
            editTextSchoolEndTime.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextSchoolEndTime.setHint("");
            textInputLayoutSchoolEndTime.setHint("End time");
        }

        editTextSchoolEndTime.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // Get Current Time
                final Calendar c = Calendar.getInstance();
                mHour = c.get(Calendar.HOUR_OF_DAY);
                mMinute = c.get(Calendar.MINUTE);

                // Launch Time Picker Dialog
                TimePickerDialog timePickerDialog = new TimePickerDialog(view.getContext(),
                        new TimePickerDialog.OnTimeSetListener() {

                            @Override
                            public void onTimeSet(TimePicker view, int hourOfDay,
                                                  int minute) {
                                if (minute == 0) {
                                    editTextSchoolEndTime.setText(hourOfDay + ":" + "00" + "");
                                } else {
                                    editTextSchoolEndTime.setText(hourOfDay + ":" + minute + "");
                                }
                            }
                        }, mHour, mMinute, true);
                timePickerDialog.show();
            }
        });

        textInputLayoutTotalNumberOfWorkingHours.setCounterEnabled(true);
        textInputLayoutTotalNumberOfWorkingHours.setErrorEnabled(true);
        textInputLayoutTotalNumberOfWorkingHours.setCounterMaxLength(150);
        textInputLayoutTotalNumberOfWorkingHours.setTypeface(mTypefaceHeading);

        editTextTotalNumberOfWorkingHours.setTypeface(mTypefaceSubHeading);
        editTextTotalNumberOfWorkingHours.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTotalNumberOfWorkingHours.setHint("");
            editTextTotalNumberOfWorkingHours.setHint("Total number of working hours");
            editTextTotalNumberOfWorkingHours.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextTotalNumberOfWorkingHours.setHint("");
            textInputLayoutTotalNumberOfWorkingHours.setHint("Total number of working hours");
        }

        cardViewHasChatRoom.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        checkBoxHasEmployeeChatRoom.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasEmployeeChatRoom.setTypeface(mTypefaceSubHeading);
        checkBoxHasEmployeeChatRoom.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasEmployeeChatRoom = 1;
                } else {
                    hasEmployeeChatRoom = 0;
                }
            }
        });

        checkBoxHasExStudentChatRoom.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasExStudentChatRoom.setTypeface(mTypefaceSubHeading);
        checkBoxHasExStudentChatRoom.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasExStudentChatRoom = 1;
                } else {
                    hasExStudentChatRoom = 0;
                }
            }
        });

        checkBoxHasStaffChatRoom.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasStaffChatRoom.setTypeface(mTypefaceSubHeading);
        checkBoxHasStaffChatRoom.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasStaffChatRoom = 1;
                } else {
                    hasStaffChatRoom = 0;
                }
            }
        });

        checkBoxHasTeacherChatRoom.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxHasTeacherChatRoom.setTypeface(mTypefaceSubHeading);
        checkBoxHasTeacherChatRoom.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    hasTeacherChatRoom = 1;
                } else {
                    hasTeacherChatRoom = 0;
                }
            }
        });

        cardViewHandlerMain.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewHandlerMainTag.setTypeface(mTypefaceSubHeading);
        textViewHandlerMainTag.setTextColor(ContextCompat.getColor(textViewHandlerMainTag.getContext(), ColorProvider.ColorSecondaryText()));
        textViewHandlerMainTitle.setTypeface(mTypefaceHeading);
        textViewHandlerMainTitle.setTextColor(ContextCompat.getColor(textViewHandlerMainTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        textViewHandlerMainJobTitle.setTypeface(mTypefaceSubHeading);
        textViewHandlerMainJobTitle.setTextColor(ContextCompat.getColor(textViewHandlerMainJobTitle.getContext(), ColorProvider.ColorPrimaryText()));
        buttonSelectHandlerMain.setTypeface(mTypefaceHeading);
        buttonSelectHandlerMain.setBackgroundColor(ContextCompat.getColor(buttonSelectHandlerMain.getContext(), R.color.ColorButtonSelect));
        buttonSelectHandlerMain.setTextColor(ContextCompat.getColor(buttonSelectHandlerMain.getContext(), R.color.ColorWhite));
        buttonSelectHandlerMain.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(v.getContext(), SelectActivity.class);
                intent.putExtra("activity_title", "Select main handler account");
                intent.putExtra("select", "prime_main");
                intent.putExtra("type", "all");
                intent.putExtra("id", 0);
                startActivityForResult(intent, REQUEST_SELECT_PRIME_MAIN);
            }
        });

        if (mainSchoolAdminHasImage == 0) {
            AnimationHelper.collapse(squareLayoutSchoolAdminImage);
            checkBoxSchoolAdminHasImage.setChecked(false);
        } else {
            AnimationHelper.expand(squareLayoutSchoolAdminImage);
            checkBoxSchoolAdminHasImage.setChecked(true);
        }

        checkBoxSchoolAdminHasImage.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxSchoolAdminHasImage.setTypeface(mTypefaceSubHeading);
        checkBoxSchoolAdminHasImage.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    AnimationHelper.expand(squareLayoutSchoolAdminImage);
                    mainSchoolAdminHasImage = 1;
                } else {
                    AnimationHelper.collapse(squareLayoutSchoolAdminImage);
                    mainSchoolAdminHasImage = 0;
                }
            }
        });

        circleImageViewSchoolAdminImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                imageSelectionTypeSquare = true;
                pickSquareImageFromGallery();
            }
        });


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
        textInputLayoutAbb.setCounterMaxLength(3);
        textInputLayoutAbb.setTypeface(mTypefaceHeading);

        editTextAbb.setTypeface(mTypefaceHeading);
        editTextAbb.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutAbb.setHint("");
            editTextAbb.setHint("Abbreviation");
            editTextAbb.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextAbb.setHint("");
            textInputLayoutAbb.setHint("Abbreviation");
        }

        textInputLayoutJobTitle.setCounterEnabled(true);
        textInputLayoutJobTitle.setCounterMaxLength(150);
        textInputLayoutJobTitle.setTypeface(mTypefaceHeading);

        editTextJobTitle.setTypeface(mTypefaceSubHeading);
        editTextJobTitle.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutJobTitle.setHint("");
            editTextJobTitle.setHint("Job title");
            editTextJobTitle.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextJobTitle.setHint("");
            textInputLayoutJobTitle.setHint("Job title");
        }

        textInputLayoutEmailAddress.setCounterEnabled(true);
        textInputLayoutEmailAddress.setCounterMaxLength(150);
        textInputLayoutEmailAddress.setTypeface(mTypefaceHeading);

        editTextEmailAddress.setTypeface(mTypefaceSubHeading);
        editTextEmailAddress.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutEmailAddress.setHint("");
            editTextEmailAddress.setHint("Email address");
            editTextEmailAddress.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextEmailAddress.setHint("");
            textInputLayoutEmailAddress.setHint("Email address");
        }

        textInputLayoutPhoneNumber.setCounterEnabled(true);
        textInputLayoutPhoneNumber.setCounterMaxLength(20);
        textInputLayoutPhoneNumber.setTypeface(mTypefaceHeading);

        editTextPhoneNumber.setTypeface(mTypefaceSubHeading);
        editTextPhoneNumber.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutPhoneNumber.setHint("");
            editTextPhoneNumber.setHint("Phone number");
            editTextPhoneNumber.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextPhoneNumber.setHint("");
            textInputLayoutPhoneNumber.setHint("Phone number");
        }

        textInputLayoutLocalAddress.setCounterEnabled(true);
        textInputLayoutLocalAddress.setCounterMaxLength(500);
        textInputLayoutLocalAddress.setTypeface(mTypefaceHeading);

        editTextLocalAddress.setTypeface(mTypefaceSubHeading);
        editTextLocalAddress.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutLocalAddress.setHint("");
            editTextLocalAddress.setHint("Local address");
            editTextLocalAddress.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextLocalAddress.setHint("");
            textInputLayoutLocalAddress.setHint("Local address");
        }

        textInputLayoutDateOfBirth.setCounterEnabled(true);
        textInputLayoutDateOfBirth.setCounterMaxLength(12);
        textInputLayoutDateOfBirth.setTypeface(mTypefaceHeading);

        editTextDateOfBirth.setTypeface(mTypefaceSubHeading);
        editTextDateOfBirth.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDateOfBirth.setHint("");
            editTextDateOfBirth.setHint("Date of birth");
            editTextDateOfBirth.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextDateOfBirth.setHint("");
            textInputLayoutDateOfBirth.setHint("Date of birth");
        }

        editTextDateOfBirth.setOnClickListener(new View.OnClickListener() {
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

                                editTextDateOfBirth.setText(dayOfMonth + "-" + (monthOfYear + 1) + "-" + year);
                            }
                        }, startYear, startMonth, startDay);
                datePickerDialog.getDatePicker().setMaxDate(System.currentTimeMillis() - 1000);
                datePickerDialog.show();

            }
        });

        checkBoxActivateApp.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxActivateApp.setTypeface(mTypefaceSubHeading);
        checkBoxActivateApp.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    mainSchoolAdminActivateApp = 1;
                } else {
                    mainSchoolAdminActivateApp = 0;
                }
            }
        });

        checkBoxReceiveSmsNotification.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        checkBoxReceiveSmsNotification.setTypeface(mTypefaceSubHeading);
        checkBoxReceiveSmsNotification.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    mainSchoolAdminReceiveSmsNotification = 1;
                } else {
                    mainSchoolAdminReceiveSmsNotification = 0;
                }
            }
        });


        cardViewContactReferenceDetails.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textInputLayoutContactName.setCounterEnabled(true);
        textInputLayoutContactName.setCounterMaxLength(150);
        textInputLayoutContactName.setTypeface(mTypefaceHeading);

        editTextContactName.setTypeface(mTypefaceSubHeading);
        editTextContactName.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutContactName.setHint("");
            editTextContactName.setHint("Reference contact name");
            editTextContactName.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextContactName.setHint("");
            textInputLayoutContactName.setHint("Reference contact name");
        }

        textInputLayoutContactPhoneNumber.setCounterEnabled(true);
        textInputLayoutContactPhoneNumber.setCounterMaxLength(20);
        textInputLayoutContactPhoneNumber.setTypeface(mTypefaceHeading);

        editTextContactPhoneNumber.setTypeface(mTypefaceSubHeading);
        editTextContactPhoneNumber.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutContactPhoneNumber.setHint("");
            editTextContactPhoneNumber.setHint("Reference contact phone number");
            editTextContactPhoneNumber.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextContactPhoneNumber.setHint("");
            textInputLayoutContactPhoneNumber.setHint("Reference contact phone number");
        }

        textInputLayoutContactEmailAddress.setCounterEnabled(true);
        textInputLayoutContactEmailAddress.setCounterMaxLength(150);
        textInputLayoutContactEmailAddress.setTypeface(mTypefaceHeading);

        editTextContactEmailAddress.setTypeface(mTypefaceSubHeading);
        editTextContactEmailAddress.setTextColor(ContextCompat.getColor(this, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutContactEmailAddress.setHint("");
            editTextContactEmailAddress.setHint("Reference contact email address");
            editTextContactEmailAddress.setHintTextColor(ContextCompat.getColor(this, ColorProvider.ColorSecondaryText()));
        } else {
            editTextContactEmailAddress.setHint("");
            textInputLayoutContactEmailAddress.setHint("Reference contact email address");
        }

        cardViewStream.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));
        textViewStreamTitle.setTypeface(mTypefaceHeading);
        textViewStreamTitle.setTextColor(ContextCompat.getColor(textViewStreamTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewStreamTag.setTypeface(mTypefaceSubHeading);
        textViewStreamTag.setTextColor(ContextCompat.getColor(textViewStreamTag.getContext(), ColorProvider.ColorSecondaryText()));

        textViewRunningBillTitle.setTypeface(mTypefaceSubHeading);
        textViewRunningBillTitle.setTextColor(ContextCompat.getColor(textViewRunningBillTitle.getContext(), ColorProvider.ColorSecondaryText()));

        textViewTotalTitle.setTypeface(mTypefaceSubHeading);
        textViewTotalTitle.setTextColor(ContextCompat.getColor(textViewTotalTitle.getContext(), ColorProvider.ColorSecondaryText()));

        textViewTotalNumberOfUsersTitle.setTypeface(mTypefaceSubHeading);
        textViewTotalNumberOfUsersTitle.setTextColor(ContextCompat.getColor(textViewTotalNumberOfUsersTitle.getContext(), ColorProvider.ColorSecondaryText()));
        textViewTotalUsersNumber.setTypeface(mTypefaceHeading);
        textViewTotalUsersTitle.setTypeface(mTypefaceHeading);
        textViewTotalUsersNumber.setTextColor(ContextCompat.getColor(textViewTotalUsersNumber.getContext(), ColorProvider.ColorPrimaryText()));
        textViewTotalUsersTitle.setTextColor(ContextCompat.getColor(textViewTotalUsersTitle.getContext(), ColorProvider.ColorPrimaryText()));

        textViewTotalNumberOfAppActivatedUsersTitle.setTypeface(mTypefaceSubHeading);
        textViewTotalNumberOfAppActivatedUsersTitle.setTextColor(ContextCompat.getColor(textViewTotalNumberOfAppActivatedUsersTitle.getContext(), ColorProvider.ColorSecondaryText()));
        textViewTotalAppActivatedUsersNumber.setTypeface(mTypefaceHeading);

        textViewTotalAppActivatedUsersTitle.setText("Total app\nactivated users");
        textViewTotalAppActivatedUsersTitle.setTypeface(mTypefaceHeading);
        textViewTotalAppActivatedUsersNumber.setTextColor(ContextCompat.getColor(textViewTotalAppActivatedUsersNumber.getContext(), ColorProvider.ColorPrimaryText()));
        textViewTotalAppActivatedUsersTitle.setTextColor(ContextCompat.getColor(textViewTotalAppActivatedUsersTitle.getContext(), ColorProvider.ColorPrimaryText()));

        textViewTotalNumberOfSmsActivatedUsersTitle.setTypeface(mTypefaceSubHeading);
        textViewTotalNumberOfSmsActivatedUsersTitle.setTextColor(ContextCompat.getColor(textViewTotalNumberOfSmsActivatedUsersTitle.getContext(), ColorProvider.ColorSecondaryText()));
        textViewTotalSmsActivatedUsersNumber.setTypeface(mTypefaceHeading);

        textViewTotalSmsActivatedUsersTitle.setText("Total sms\nactivated users");
        textViewTotalSmsActivatedUsersTitle.setTypeface(mTypefaceHeading);
        textViewTotalSmsActivatedUsersNumber.setTextColor(ContextCompat.getColor(textViewTotalSmsActivatedUsersNumber.getContext(), ColorProvider.ColorPrimaryText()));
        textViewTotalSmsActivatedUsersTitle.setTextColor(ContextCompat.getColor(textViewTotalSmsActivatedUsersTitle.getContext(), ColorProvider.ColorPrimaryText()));

        textViewTotalNumberOfOnlineUsersTitle.setTypeface(mTypefaceSubHeading);
        textViewTotalNumberOfOnlineUsersTitle.setTextColor(ContextCompat.getColor(textViewTotalNumberOfOnlineUsersTitle.getContext(), ColorProvider.ColorSecondaryText()));
        textViewTotalOnlineUsersNumber.setTypeface(mTypefaceHeading);
        textViewTotalOnlineUsersTitle.setTypeface(mTypefaceHeading);
        textViewTotalOnlineUsersNumber.setTextColor(ContextCompat.getColor(textViewTotalOnlineUsersNumber.getContext(), ColorProvider.ColorPrimaryText()));
        textViewTotalOnlineUsersTitle.setTextColor(ContextCompat.getColor(textViewTotalOnlineUsersTitle.getContext(), ColorProvider.ColorPrimaryText()));

        textViewTotalNumberOfSmsActivatedUsersTitle.setTypeface(mTypefaceSubHeading);
        textViewTotalNumberOfSmsActivatedUsersTitle.setTextColor(ContextCompat.getColor(textViewTotalNumberOfSmsActivatedUsersTitle.getContext(), ColorProvider.ColorSecondaryText()));
        textViewTotalSmsActivatedUsersNumber.setTypeface(mTypefaceHeading);
        textViewTotalSmsActivatedUsersTitle.setTypeface(mTypefaceHeading);
        textViewTotalSmsActivatedUsersNumber.setTextColor(ContextCompat.getColor(textViewTotalSmsActivatedUsersNumber.getContext(), ColorProvider.ColorPrimaryText()));
        textViewTotalSmsActivatedUsersTitle.setTextColor(ContextCompat.getColor(textViewTotalSmsActivatedUsersTitle.getContext(), ColorProvider.ColorPrimaryText()));

        textViewSchoolAdminMainTitle.setTypeface(mTypefaceHeading);
        textViewSchoolAdminMainTitle.setTextColor(ContextCompat.getColor(textViewSchoolAdminMainTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewSchoolAdminMainTag.setTypeface(mTypefaceSubHeading);
        textViewSchoolAdminMainTag.setTextColor(ContextCompat.getColor(textViewSchoolAdminMainTag.getContext(), ColorProvider.ColorSecondaryText()));

        textViewPrimeSchoolTitle.setTypeface(mTypefaceHeading);
        textViewPrimeSchoolTitle.setTextColor(ContextCompat.getColor(textViewPrimeSchoolTitle.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewPrimeSchoolTag.setTypeface(mTypefaceSubHeading);
        textViewPrimeSchoolTag.setTextColor(ContextCompat.getColor(textViewPrimeSchoolTag.getContext(), ColorProvider.ColorSecondaryText()));

        textViewCreatedByName.setTypeface(mTypefaceHeading);
        textViewCreatedByName.setTextColor(ContextCompat.getColor(textViewCreatedByName.getContext(), ColorProvider.ColorPrimary("Main")));

        textViewCreatedByTitle.setTypeface(mTypefaceSubHeading);
        textViewCreatedByTitle.setTextColor(ContextCompat.getColor(textViewCreatedByTitle.getContext(), ColorProvider.ColorSecondaryText()));

        textViewCreatedByDate.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDate.setTextColor(ContextCompat.getColor(textViewCreatedByDate.getContext(), ColorProvider.ColorSecondaryText()));

        textViewCreatedByDateTag.setTypeface(mTypefaceSubHeading);
        textViewCreatedByDateTag.setTextColor(ContextCompat.getColor(textViewCreatedByDateTag.getContext(), ColorProvider.ColorSecondaryText()));

        cardViewCreatedBy.setCardBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorCardBackground()));

        if (type.equalsIgnoreCase("create")) {
            cardViewCreatedBy.setVisibility(View.GONE);
        } else {
            cardViewCreatedBy.setVisibility(VISIBLE);
        }

        fabSend.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        fabSend.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Log.d(TAG, "setOnClickListener fabSend");

                /*For debugging*/
                /*Log.d(TAG, "user_id " + USER_ID);
                Log.d(TAG, "user_prime_id " + String.valueOf(USER_PRIME_ID));
                Log.d(TAG, "user_account_id " + String.valueOf(USER_ACCOUNT_ID));
                Log.d(TAG, "user_sub_account_type " + USER_SUB_ACCOUNT_TYPE);
                Log.d(TAG, "public_api_token " + PUBLIC_API_TOKEN);
                Log.d(TAG, "is_prime " + IS_PRIME_STRING);
                Log.d(TAG, "is_compressed " + String.valueOf(IS_COMPRESSED));
                Log.d(TAG, "school_id " + String.valueOf(SCHOOL_ID));

                Log.d(TAG, "type " + type);
                Log.d(TAG, "subscription_client_id " + String.valueOf(subscriptionClientId));

                Log.d(TAG, "is_active " + String.valueOf(schoolIsActive));
                Log.d(TAG, "reason_for_deactivation " + reasonForDeactivation);

                Log.d(TAG, "guest_school_id " + String.valueOf(guestSchoolId));

                Log.d(TAG, "subscription_plan_id " + String.valueOf(manageSubscriptionPlanId));
                Log.d(TAG, "pre_paid_number_of_students " + prePaidNumberOfStudents);

                Log.d(TAG, "school_bus_service " + String.valueOf(hasSchoolBusService));
                Log.d(TAG, "auto_confirm_employee_location_attendance " + String.valueOf(autoConfirmEmployeeLocationAttendance));
                Log.d(TAG, "auto_confirm_student_location_attendance " + String.valueOf(autoConfirmStudentLocationAttendance));
                Log.d(TAG, "track_employee_location_during_working_hours " + String.valueOf(trackEmployeeLocationDuringWorkingHours));
                Log.d(TAG, "has_employee_performance_reviews " + String.valueOf(hasEmployeePerformanceReviews));
                Log.d(TAG, "employee_review_show_scores " + String.valueOf(employeeReviewShowScores));
                Log.d(TAG, "employee_review_interval " + String.valueOf(employeeReviewInterval));

                Log.d(TAG, "school_doctor_name " + schoolDoctorName);
                Log.d(TAG, "school_doctor_phone_number " + schoolDoctorPhoneNumber);
                Log.d(TAG, "ex_student_proof_title " + exStudentProofTitle);
                Log.d(TAG, "ex_student_proof_description " + exStudentProofDescription);

                Log.d(TAG, "working_hours_start_time " + workingHoursStartTime);
                Log.d(TAG, "working_hours_end_time " + workingHoursEndTime);
                Log.d(TAG, "number_of_working_hours " + numberOfWorkingHours);

                Log.d(TAG, "has_employee_chat_room " + String.valueOf(hasEmployeeChatRoom));
                Log.d(TAG, "employee_chat_room " + employeeChatRoom);

                Log.d(TAG, "has_ex_student_chat_room " + String.valueOf(hasExStudentChatRoom));
                Log.d(TAG, "ex_student_chat_room " + exStudentChatRoom);

                Log.d(TAG, "has_staff_chat_room " + String.valueOf(hasStaffChatRoom));
                Log.d(TAG, "staff_chat_room " + staffChatRoom);

                Log.d(TAG, "has_teacher_chat_room " + String.valueOf(hasTeacherChatRoom));
                Log.d(TAG, "teacher_chat_room " + teacherChatRoom);

                Log.d(TAG, "school_admin_has_image " + String.valueOf(mainSchoolAdminHasImage));
                Log.d(TAG, "school_admin_image_link " + mainSchoolAdminImageLink);
                Log.d(TAG, "school_admin_first_name " + mainSchoolAdminFirstName);
                Log.d(TAG, "school_admin_middle_name " + mainSchoolAdminMiddleName);
                Log.d(TAG, "school_admin_last_name " + mainSchoolAdminLastName);
                Log.d(TAG, "school_admin_abb " + mainSchoolAdminAbb);
                Log.d(TAG, "school_admin_job_title " + mainSchoolAdminJobTitle);
                Log.d(TAG, "school_admin_email_address " + mainSchoolAdminEmail);
                Log.d(TAG, "school_admin_phone_number " + mainSchoolAdminPhoneNumber);
                Log.d(TAG, "school_admin_activate_app " + String.valueOf(mainSchoolAdminActivateApp));
                Log.d(TAG, "school_admin_receive_sms_notification " + String.valueOf(mainSchoolAdminReceiveSmsNotification));
                Log.d(TAG, "school_admin_local_address " + mainSchoolAdminLocalAddress);

                Log.d(TAG, "reference_contact_name " + referenceContactName);
                Log.d(TAG, "reference_contact_phone_number " + referenceContactPhoneNumber);
                Log.d(TAG, "reference_contact_email " + referenceContactEmail);*/


                if (changesMade) {
                    Log.d(TAG, "setOnClickListener fabSend changesMade true");
                        if (!guestSchoolSelected) {
                            setSnackbar("Select guest school", "alert");
                        } else if (guestSchoolId == 0) {
                            setSnackbar("Select guest school", "alert");
                        } else if (!subscriptionPlanSelected) {
                            setSnackbar("Select subscription plan", "alert");
                        } else if (manageSubscriptionPlanId == 0) {
                            setSnackbar("Select subscription plan", "alert");
                        } else if (!type.equalsIgnoreCase("create") && schoolIsActive == 0 && editTextReasonForDeactivation.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Reason for deactivation cannot be blank", "alert");
                        } else if (!type.equalsIgnoreCase("create") && schoolIsActive == 0 && editTextReasonForDeactivation.getText().length() > 240) {
                            setSnackbar("Reason for deactivation cannot be more than 240 characters", "alert");
                        } else if (hasPrivateServer == 1 && editTextIpAddress.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Ip address cannot be blank", "alert");
                        } else if (hasPrivateServer == 1 && editTextIpAddress.getText().length() > 100) {
                            setSnackbar("Ip address cannot be more than 100 characters", "alert");
                        } else if (hasPrivateServer == 1 && editTextUserName.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("User name cannot be blank", "alert");
                        } else if (hasPrivateServer == 1 && editTextUserName.getText().length() > 100) {
                            setSnackbar("User name cannot be more than 100 characters", "alert");
                        } else if (hasPrivateServer == 1 && editTextPassword.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Password cannot be blank", "alert");
                        } else if (hasPrivateServer == 1 && editTextPassword.getText().length() > 100) {
                            setSnackbar("Password cannot be more than 100 characters", "alert");
                        } else if (hasEmployeePerformanceReviews == 1 && editTextEmployeeReviewInterval.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Employee review interval cannot be blank", "alert");
                        } else if (hasEmployeePerformanceReviews == 1 && Integer.parseInt(editTextEmployeeReviewInterval.getText().toString()) == 0) {
                            setSnackbar("Employee review interval must be more than 0", "alert");
                        } else if (editTextSchoolDoctorName.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("School doctor name cannot be blank ", "alert");
                        } else if (editTextSchoolDoctorName.getText().length() > 150) {
                            setSnackbar("School doctor name cannot be more than 150 characters", "alert");
                        } else if (editTextSchoolDoctorPhoneNumber.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("School doctor phone number cannot be blank ", "alert");
                        } else if (editTextSchoolDoctorPhoneNumber.getText().length() > 20) {
                            setSnackbar("School doctor phone number cannot be more than 20 characters", "alert");
                        } else if (editTextExStudentProofTitle.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Ex-student proof title cannot be blank", "alert");
                        } else if (editTextExStudentProofTitle.getText().length() > 150) {
                            setSnackbar("Ex-student proof title cannot be more than 150 characters", "alert");
                        } else if (editTextExStudentProofDescription.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Ex-student proof description cannot be blank", "alert");
                        } else if (editTextExStudentProofDescription.getText().length() > 500) {
                            setSnackbar("Ex-student proof description cannot be more than 500 characters", "alert");
                        } else if (editTextUPIId.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("UPI id number cannot be blank", "alert");
                        } else if (editTextUPIId.getText().length() > 500) {
                            setSnackbar("UPI id number cannot be more than 500 characters", "alert");
                        } else if (editTextGSTIN.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("GSTIN number cannot be blank", "alert");
                        } else if (editTextGSTIN.getText().length() > 500) {
                            setSnackbar("GSTIN number cannot be more than 500 characters", "alert");
                        } else if (editTextSchoolStartTime.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("School start time cannot be blank", "alert");
                        } else if (editTextSchoolEndTime.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("School end time cannot be blank", "alert");
                        } else if (editTextTotalNumberOfWorkingHours.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("School number of working cannot be blank", "alert");
                        } else if (Integer.parseInt(editTextTotalNumberOfWorkingHours.getText().toString()) > 24) {
                            setSnackbar("School number of working cannot be more than 24 hours", "alert");
                        } else if (!handlerSelected) {
                            setSnackbar("Select account handler", "alert");
                        } else if (handlerMainUserAccountId == 0) {
                            setSnackbar("Select account handler", "alert");
                        } else if (type.equalsIgnoreCase("create") && mainSchoolAdminHasImage == 1
                                && mainSchoolAdminImageLink.equalsIgnoreCase("")) {
                            setSnackbar("Please select school admin image", "alert");
                        } else if (type.equalsIgnoreCase("create") && editTextFirstName.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("School admin first name cannot be blank ", "alert");
                        } else if (type.equalsIgnoreCase("create") && editTextFirstName.getText().length() > 150) {
                            setSnackbar("School admin first name cannot be more than 150 characters", "alert");
                        } else if (type.equalsIgnoreCase("create") && editTextMiddleName.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("School admin middle name cannot be blank ", "alert");
                        } else if (type.equalsIgnoreCase("create") && editTextMiddleName.getText().length() > 150) {
                            setSnackbar("School admin middle name cannot be more than 150 characters", "alert");
                        } else if (type.equalsIgnoreCase("create") && editTextLastName.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("School admin last name cannot be blank ", "alert");
                        } else if (type.equalsIgnoreCase("create") && editTextLastName.getText().length() > 150) {
                            setSnackbar("School admin last name cannot be more than 150 characters", "alert");
                        } else if (type.equalsIgnoreCase("create") && editTextAbb.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("School admin abbreviation cannot be blank ", "alert");
                        } else if (type.equalsIgnoreCase("create") && editTextAbb.getText().length() > 3) {
                            setSnackbar("School admin abbreviation cannot be more than 3 characters", "alert");
                        } else if (type.equalsIgnoreCase("create") && editTextJobTitle.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("School admin job title cannot be blank ", "alert");
                        } else if (type.equalsIgnoreCase("create") && editTextJobTitle.getText().length() > 150) {
                            setSnackbar("School admin job title cannot be more than 150 characters", "alert");
                        } else if (type.equalsIgnoreCase("create") && editTextEmailAddress.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("School admin email address cannot be blank ", "alert");
                        } else if (type.equalsIgnoreCase("create") && editTextEmailAddress.getText().length() > 150) {
                            setSnackbar("School admin email address cannot be more than 150 characters", "alert");
                        } else if (type.equalsIgnoreCase("create") && editTextPhoneNumber.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("School admin phone number cannot be blank ", "alert");
                        } else if (type.equalsIgnoreCase("create") && editTextPhoneNumber.getText().length() > 20) {
                            setSnackbar("School admin phone number cannot be more than 20 characters", "alert");
                        } else if (type.equalsIgnoreCase("create") && editTextLocalAddress.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("School admin local address cannot be blank ", "alert");
                        } else if (type.equalsIgnoreCase("create") && editTextLocalAddress.getText().length() > 500) {
                            setSnackbar("School admin local address cannot be more than 500 characters", "alert");
                        } else if (type.equalsIgnoreCase("create") && editTextDateOfBirth.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Date of birth cannot be blank", "alert");
                        } else if (editTextContactName.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Reference contact name cannot be blank ", "alert");
                        } else if (editTextContactName.getText().length() > 150) {
                            setSnackbar("Reference contact name cannot be more than 150 characters", "alert");
                        } else if (editTextContactPhoneNumber.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Reference contact phone number cannot be blank ", "alert");
                        } else if (editTextContactPhoneNumber.getText().length() > 20) {
                            setSnackbar("Reference contact phone number cannot be more than 20 characters", "alert");
                        } else if (editTextContactEmailAddress.getText().toString().equalsIgnoreCase("")) {
                            setSnackbar("Reference contact email address cannot be blank ", "alert");
                        } else if (editTextContactEmailAddress.getText().length() > 150) {
                            setSnackbar("Reference contact email address cannot be more than 150 characters", "alert");
                        }else{
                            boolean isOnline;
                            isOnline = General.isOnline();
                            if (isOnline) {
                                progressDialog = new ProgressDialog(CreateEditManageSubscriptionsClientActivity.this);
                                progressDialog.setMessage("Uploading ....");
                                if (type.equalsIgnoreCase("create")) {
                                    progressDialog.setTitle("Creating new client");
                                } else {
                                    progressDialog.setTitle("Updating client");
                                }
                                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                                progressDialog.show();

                                reasonForDeactivation = editTextReasonForDeactivation.getText().toString();

                                prePaidNumberOfStudents = editTextPrePaidNumberOfStudents.getText().toString();

                                schoolDoctorName = editTextSchoolDoctorName.getText().toString();
                                schoolDoctorPhoneNumber = editTextSchoolDoctorPhoneNumber.getText().toString();

                                exStudentProofTitle = editTextExStudentProofTitle.getText().toString();
                                exStudentProofDescription = editTextExStudentProofDescription.getText().toString();
                                upiId = editTextUPIId.getText().toString();
                                gstin = editTextGSTIN.getText().toString();

                                workingHoursStartTime = editTextSchoolStartTime.getText().toString();
                                workingHoursEndTime = editTextSchoolEndTime.getText().toString();
                                numberOfWorkingHours = editTextTotalNumberOfWorkingHours.getText().toString();

                                mainSchoolAdminFirstName = editTextFirstName.getText().toString();
                                mainSchoolAdminMiddleName = editTextMiddleName.getText().toString();
                                mainSchoolAdminLastName = editTextLastName.getText().toString();
                                mainSchoolAdminAbb = editTextAbb.getText().toString();
                                mainSchoolAdminJobTitle = editTextJobTitle.getText().toString();
                                mainSchoolAdminEmail = editTextEmailAddress.getText().toString();
                                mainSchoolAdminPhoneNumber = editTextPhoneNumber.getText().toString();
                                mainSchoolAdminLocalAddress = editTextLocalAddress.getText().toString();

                                schoolAdminDateOfBirth  = editTextDateOfBirth.getText().toString();

                                if(spinnerSex.getSelectedItemPosition() > 0){
                                    schoolAdminSex = "female";
                                }else{
                                    schoolAdminSex = "male";
                                }

                                referenceContactName = editTextContactName.getText().toString();
                                referenceContactPhoneNumber = editTextContactPhoneNumber.getText().toString();
                                referenceContactEmail = editTextContactEmailAddress.getText().toString();

                                if(hasEmployeePerformanceReviews > 0){
                                    employeeReviewInterval = Integer.parseInt(editTextEmployeeReviewInterval.getText().toString());
                                }else{
                                    employeeReviewInterval = 0;
                                }


                                if (type.equalsIgnoreCase("create")) {
                                    sharedPreferences = getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);

                                    databaseReferenceFixedChats = databaseReferenceMain.child("guest_school_id_"+String.valueOf(guestSchoolId))
                                            .child("chats").child("fixed_chats");

                                    /*Employee chat*/
                                    employeeChatRoom = databaseReferenceFixedChats.push().getKey();
                                    databaseReferenceEmployeeChatRoom = databaseReferenceFixedChats.child(employeeChatRoom);
                                    databaseReferenceEmployeeChatRoomChat = databaseReferenceEmployeeChatRoom.child("chat");
                                    databaseReferenceEmployeeChatRoomBody = databaseReferenceEmployeeChatRoom.child("body");
                                    databaseReferenceEmployeeChatRoomIsTyping = databaseReferenceEmployeeChatRoomBody.child("is_typing");
                                    databaseReferenceEmployeeChatRoomTypingCount = databaseReferenceEmployeeChatRoomIsTyping.child("typing_count");

                                    firebaseFirstMessageEmployeeChatId = databaseReferenceEmployeeChatRoomChat.push().getKey();
                                    String firstEmployeeChatMessage = "Hi ! This is an auto generated group consisting of all the employees in your institutes. " +
                                            "Please follow all the social media guidelines laid out by your institute. " +
                                            "Also if you post anything over here please make sure it aligns with values held by your institute and adhere to basic social decency." +
                                            " Thank you !";
                                    Map<String, Object> messageMapEmployee = new HashMap<String, Object>();
                                    messageMapEmployee.put("chatId", firebaseFirstMessageEmployeeChatId);
                                    messageMapEmployee.put("chatMessage", firstEmployeeChatMessage);
                                    messageMapEmployee.put("chatMessageType", "text");
                                    messageMapEmployee.put("chatUserId", USER_ID);
                                    messageMapEmployee.put("chatUserName", USER_NAME);
                                    messageMapEmployee.put("chatUserImageLink", USER_PROFILE_IMAGE);
                                    messageMapEmployee.put("chatUserSubAccountType", AppConstants.USER_SUB_ACCOUNT_TYPE);
                                    messageMapEmployee.put("chatMessageCreatedAt", ServerValue.TIMESTAMP);

                                    databaseReferenceEmployeeChatRoomChat.push().setValue(messageMapEmployee, new AyaRealtimeNode.CompletionListener() {
                                        @Override
                                        public void onComplete(DatabaseError databaseError, AyaRealtimeNode reference) {
                                            if (databaseError != null) {
                                                Log.e(TAG, "Failed to write message", databaseError.toException());
                                            }
                                        }
                                    });

                                    /*Staff chat*/
                                    staffChatRoom = databaseReferenceFixedChats.push().getKey();
                                    databaseReferenceStaffChatRoom = databaseReferenceFixedChats.child(staffChatRoom);
                                    databaseReferenceStaffChatRoomChat = databaseReferenceStaffChatRoom.child("chat");
                                    databaseReferenceStaffChatRoomBody = databaseReferenceStaffChatRoom.child("body");
                                    databaseReferenceStaffChatRoomIsTyping = databaseReferenceStaffChatRoomBody.child("is_typing");
                                    databaseReferenceStaffChatRoomTypingCount = databaseReferenceStaffChatRoomIsTyping.child("typing_count");

                                    firebaseFirstMessageStaffChatId = databaseReferenceStaffChatRoomChat.push().getKey();
                                    String firstStaffChatMessage = "Hi ! This is an auto generated group consisting of all the staff in your institutes. " +
                                            "Please follow all the social media guidelines laid out by your institute. " +
                                            "Also if you post anything over here please make sure it aligns with values held by your institute and adhere to basic social decency." +
                                            " Thank you !";
                                    Map<String, Object> messageMapStaff = new HashMap<String, Object>();
                                    messageMapStaff.put("chatId", firebaseFirstMessageStaffChatId);
                                    messageMapStaff.put("chatMessage", firstStaffChatMessage);
                                    messageMapStaff.put("chatMessageType", "text");
                                    messageMapStaff.put("chatUserId", USER_ID);
                                    messageMapStaff.put("chatUserName", USER_NAME);
                                    messageMapStaff.put("chatUserImageLink", USER_PROFILE_IMAGE);
                                    messageMapStaff.put("chatUserSubAccountType", AppConstants.USER_SUB_ACCOUNT_TYPE);
                                    messageMapStaff.put("chatMessageCreatedAt", ServerValue.TIMESTAMP);

                                    databaseReferenceStaffChatRoomChat.push().setValue(messageMapStaff, new AyaRealtimeNode.CompletionListener() {
                                        @Override
                                        public void onComplete(DatabaseError databaseError, AyaRealtimeNode reference) {
                                            if (databaseError != null) {
                                                Log.e(TAG, "Failed to write message", databaseError.toException());
                                            }
                                        }
                                    });

                                    /*Teacher chat*/
                                    teacherChatRoom = databaseReferenceFixedChats.push().getKey();
                                    databaseReferenceTeacherChatRoom = databaseReferenceFixedChats.child(teacherChatRoom);
                                    databaseReferenceTeacherChatRoomChat = databaseReferenceTeacherChatRoom.child("chat");
                                    databaseReferenceTeacherChatRoomBody = databaseReferenceTeacherChatRoom.child("body");
                                    databaseReferenceTeacherChatRoomIsTyping = databaseReferenceTeacherChatRoomBody.child("is_typing");
                                    databaseReferenceTeacherChatRoomTypingCount = databaseReferenceTeacherChatRoomIsTyping.child("typing_count");

                                    firebaseFirstMessageTeacherChatId = databaseReferenceTeacherChatRoomChat.push().getKey();
                                    String firstTeacherChatMessage = "Hi ! This is an auto generated group consisting of all the teachers in your institutes. " +
                                            "Please follow all the social media guidelines laid out by your institute. " +
                                            "Also if you post anything over here please make sure it aligns with values held by your institute and adhere to basic social decency." +
                                            " Thank you !";
                                    Map<String, Object> messageMapTeacher = new HashMap<String, Object>();
                                    messageMapTeacher.put("chatId", firebaseFirstMessageTeacherChatId);
                                    messageMapTeacher.put("chatMessage", firstTeacherChatMessage);
                                    messageMapTeacher.put("chatMessageType", "text");
                                    messageMapTeacher.put("chatUserId", USER_ID);
                                    messageMapTeacher.put("chatUserName", USER_NAME);
                                    messageMapTeacher.put("chatUserImageLink", USER_PROFILE_IMAGE);
                                    messageMapTeacher.put("chatUserSubAccountType", AppConstants.USER_SUB_ACCOUNT_TYPE);
                                    messageMapTeacher.put("chatMessageCreatedAt", ServerValue.TIMESTAMP);

                                    databaseReferenceTeacherChatRoomChat.push().setValue(messageMapTeacher, new AyaRealtimeNode.CompletionListener() {
                                        @Override
                                        public void onComplete(DatabaseError databaseError, AyaRealtimeNode reference) {
                                            if (databaseError != null) {
                                                Log.e(TAG, "Failed to write message", databaseError.toException());
                                            }
                                        }
                                    });

                                    /*ExStudent chat*/
                                    exStudentChatRoom = databaseReferenceFixedChats.push().getKey();
                                    databaseReferenceExStudentChatRoom = databaseReferenceFixedChats.child(exStudentChatRoom);
                                    databaseReferenceExStudentChatRoomChat = databaseReferenceExStudentChatRoom.child("chat");
                                    databaseReferenceExStudentChatRoomBody = databaseReferenceExStudentChatRoom.child("body");
                                    databaseReferenceExStudentChatRoomIsTyping = databaseReferenceExStudentChatRoomBody.child("is_typing");
                                    databaseReferenceExStudentChatRoomTypingCount = databaseReferenceExStudentChatRoomIsTyping.child("typing_count");

                                    firebaseFirstMessageExStudentChatId = databaseReferenceExStudentChatRoomChat.push().getKey();
                                    String firstExStudentChatMessage = "Hi ! This is an auto generated group consisting of all the ex-students in your institutes. " +
                                            "Please follow all the social media guidelines laid out by your institute. " +
                                            "Also if you post anything over here please make sure it aligns with values held by your institute and adhere to basic social decency." +
                                            " Thank you !";
                                    Map<String, Object> messageMapExStudent = new HashMap<String, Object>();
                                    messageMapExStudent.put("chatId", firebaseFirstMessageExStudentChatId);
                                    messageMapExStudent.put("chatMessage", firstExStudentChatMessage);
                                    messageMapExStudent.put("chatMessageType", "text");
                                    messageMapExStudent.put("chatUserId", USER_ID);
                                    messageMapExStudent.put("chatUserName", USER_NAME);
                                    messageMapExStudent.put("chatUserImageLink", USER_PROFILE_IMAGE);
                                    messageMapExStudent.put("chatUserSubAccountType", AppConstants.USER_SUB_ACCOUNT_TYPE);
                                    messageMapExStudent.put("chatMessageCreatedAt", ServerValue.TIMESTAMP);

                                    databaseReferenceExStudentChatRoomChat.push().setValue(messageMapExStudent, new AyaRealtimeNode.CompletionListener() {
                                        @Override
                                        public void onComplete(DatabaseError databaseError, AyaRealtimeNode reference) {
                                            if (databaseError != null) {
                                                Log.e(TAG, "Failed to write message", databaseError.toException());
                                            }
                                        }
                                    });
                                }

                                final Context context = view.getContext();
                                String url = URL_API + SUBSCRIPTION_CREATE_UPDATE_SUBSCRIPTION_CLIENT;
                                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                                if (IS_COMPRESSED > 0) {
                                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                                        @Override
                                        public void onResponse(String response) {
                                            Log.d(TAG, "Response SUBSCRIPTION_CREATE_UPDATE_SUBSCRIPTION_CLIENT " + response);

                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error, result;
                                            String errorMessage;

                                            if (!response.isEmpty()) {
                                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                error = responseObjectModel.isError();
                                                errorMessage = responseObjectModel.getErrorMessage();
                                                if (error) {
                                                    setSnackbar(errorMessage, "alert");
                                                    progressDialog.dismiss();
                                                } else {
                                                    result = responseObjectModel.getResponse();
                                                    if(result){
                                                        setSnackbar("Client has been created", "info");
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }else{
                                                        setSnackbar("Unable to create client. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            } else {
                                                setSnackbar("Unable to create client. Please try again", "alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            setSnackbar("Unable to create client. Please try again", "alert");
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

                                            params.put("type", type);
                                            params.put("subscription_client_id", String.valueOf(subscriptionClientId));

                                            params.put("is_active", String.valueOf(schoolIsActive));
                                            params.put("reason_for_deactivation", reasonForDeactivation);

                                            params.put("guest_school_id", String.valueOf(guestSchoolId));

                                            params.put("subscription_plan_id", String.valueOf(manageSubscriptionPlanId));
                                            params.put("pre_paid_number_of_students", prePaidNumberOfStudents);

                                            params.put("has_chat", String.valueOf(hasChatService));
                                            params.put("has_contacts", String.valueOf(hasContactsService));
                                            params.put("has_news", String.valueOf(hasNewsService));
                                            params.put("school_bus_service", String.valueOf(hasSchoolBusService));
                                            params.put("auto_confirm_employee_location_attendance", String.valueOf(autoConfirmEmployeeLocationAttendance));
                                            params.put("auto_confirm_student_location_attendance", String.valueOf(autoConfirmStudentLocationAttendance));
                                            params.put("track_employee_location_during_working_hours", String.valueOf(trackEmployeeLocationDuringWorkingHours));
                                            params.put("has_employee_performance_reviews", String.valueOf(hasEmployeePerformanceReviews));
                                            params.put("employee_review_show_scores", String.valueOf(employeeReviewShowScores));
                                            params.put("employee_review_interval", String.valueOf(employeeReviewInterval));
                                            params.put("employee_review_show", String.valueOf(employeeReviewShow));

                                            params.put("school_doctor_name", schoolDoctorName);
                                            params.put("school_doctor_phone_number", schoolDoctorPhoneNumber);
                                            params.put("ex_student_proof_title", exStudentProofTitle);
                                            params.put("ex_student_proof_description", exStudentProofDescription);

                                            params.put("working_hours_start_time", workingHoursStartTime);
                                            params.put("working_hours_end_time", workingHoursEndTime);
                                            params.put("number_of_working_hours", numberOfWorkingHours);

                                            params.put("has_employee_chat_room", String.valueOf(hasEmployeeChatRoom));
                                            params.put("employee_chat_room", employeeChatRoom);
                                            params.put("employee_first_message_id", firebaseFirstMessageEmployeeChatId);

                                            params.put("has_ex_student_chat_room", String.valueOf(hasExStudentChatRoom));
                                            params.put("ex_student_chat_room", exStudentChatRoom);
                                            params.put("ex_student_first_message_id", firebaseFirstMessageExStudentChatId);

                                            params.put("has_staff_chat_room", String.valueOf(hasStaffChatRoom));
                                            params.put("staff_chat_room", staffChatRoom);
                                            params.put("staff_first_message_id", firebaseFirstMessageStaffChatId);

                                            params.put("has_teacher_chat_room", String.valueOf(hasTeacherChatRoom));
                                            params.put("teacher_chat_room", teacherChatRoom);
                                            params.put("teacher_first_message_id", firebaseFirstMessageTeacherChatId);

                                            params.put("handler_main_id", String.valueOf(handlerMainUserAccountId));

                                            params.put("school_admin_has_image", String.valueOf(mainSchoolAdminHasImage));
                                            params.put("school_admin_image_link", mainSchoolAdminImageLink);
                                            params.put("school_admin_first_name", mainSchoolAdminFirstName);
                                            params.put("school_admin_middle_name", mainSchoolAdminMiddleName);
                                            params.put("school_admin_last_name", mainSchoolAdminLastName);
                                            params.put("school_admin_abb", mainSchoolAdminAbb);
                                            params.put("school_admin_job_title", mainSchoolAdminJobTitle);
                                            params.put("school_admin_email_address", mainSchoolAdminEmail);
                                            params.put("school_admin_phone_number", mainSchoolAdminPhoneNumber);
                                            params.put("school_admin_activate_app", String.valueOf(mainSchoolAdminActivateApp));
                                            params.put("school_admin_receive_sms_notification", String.valueOf(mainSchoolAdminReceiveSmsNotification));
                                            params.put("school_admin_local_address", mainSchoolAdminLocalAddress);
                                            params.put("date_of_birth", schoolAdminDateOfBirth);
                                            params.put("sex", schoolAdminSex);

                                            params.put("reference_contact_name", referenceContactName);
                                            params.put("reference_contact_phone_number", referenceContactPhoneNumber);
                                            params.put("reference_contact_email", referenceContactEmail);

                                            params.put("has_private_server", String.valueOf(hasPrivateServer));
                                            params.put("private_server_ip", privateServerIp);
                                            params.put("private_server_user_name", privateServerUserName);
                                            params.put("private_server_pass", privateServerPass);
                                            params.put("has_alumni_management", String.valueOf(hasAlumniManagement));
                                            params.put("upi_id", upiId);
                                            params.put("gstin", gstin);

                                            Log.d(TAG, "type " + type);
                                            Log.d(TAG, "subscription_client_id " + String.valueOf(subscriptionClientId));

                                            Log.d(TAG, "is_active " + String.valueOf(schoolIsActive));
                                            Log.d(TAG, "reason_for_deactivation " + reasonForDeactivation);

                                            Log.d(TAG, "guest_school_id " + String.valueOf(guestSchoolId));

                                            Log.d(TAG, "subscription_plan_id " + String.valueOf(manageSubscriptionPlanId));
                                            Log.d(TAG, "pre_paid_number_of_students " + prePaidNumberOfStudents);

                                            Log.d(TAG, "has_chat " + String.valueOf(hasChatService));
                                            Log.d(TAG, "has_contacts " + String.valueOf(hasContactsService));
                                            Log.d(TAG, "has_news " + String.valueOf(hasNewsService));
                                            Log.d(TAG, "school_bus_service " + String.valueOf(hasSchoolBusService));
                                            Log.d(TAG, "auto_confirm_employee_location_attendance " + String.valueOf(autoConfirmEmployeeLocationAttendance));
                                            Log.d(TAG, "auto_confirm_student_location_attendance " + String.valueOf(autoConfirmStudentLocationAttendance));
                                            Log.d(TAG, "track_employee_location_during_working_hours " + String.valueOf(trackEmployeeLocationDuringWorkingHours));
                                            Log.d(TAG, "has_employee_performance_reviews " + String.valueOf(hasEmployeePerformanceReviews));
                                            Log.d(TAG, "employee_review_show_scores " + String.valueOf(employeeReviewShowScores));
                                            Log.d(TAG, "employee_review_show " + String.valueOf(employeeReviewShow));
                                            Log.d(TAG, "employee_review_interval " + String.valueOf(employeeReviewInterval));

                                            Log.d(TAG, "school_doctor_name " + schoolDoctorName);
                                            Log.d(TAG, "school_doctor_phone_number " + schoolDoctorPhoneNumber);
                                            Log.d(TAG, "ex_student_proof_title " + exStudentProofTitle);
                                            Log.d(TAG, "ex_student_proof_description " + exStudentProofDescription);

                                            Log.d(TAG, "working_hours_start_time " + workingHoursStartTime);
                                            Log.d(TAG, "working_hours_end_time " + workingHoursEndTime);
                                            Log.d(TAG, "number_of_working_hours " + numberOfWorkingHours);

                                            Log.d(TAG, "has_employee_chat_room " + String.valueOf(hasEmployeeChatRoom));
                                            Log.d(TAG, "employee_chat_room " + employeeChatRoom);
                                            Log.d(TAG, "employee_first_message_id " + firebaseFirstMessageEmployeeChatId);

                                            Log.d(TAG, "has_ex_student_chat_room " + String.valueOf(hasExStudentChatRoom));
                                            Log.d(TAG, "ex_student_chat_room " + exStudentChatRoom);
                                            Log.d(TAG, "ex_student_first_message_id " + firebaseFirstMessageExStudentChatId);

                                            Log.d(TAG, "has_staff_chat_room " + String.valueOf(hasStaffChatRoom));
                                            Log.d(TAG, "staff_chat_room " + staffChatRoom);
                                            Log.d(TAG, "staff_first_message_id " + firebaseFirstMessageStaffChatId);

                                            Log.d(TAG, "has_teacher_chat_room " + String.valueOf(hasTeacherChatRoom));
                                            Log.d(TAG, "teacher_chat_room " + teacherChatRoom);
                                            Log.d(TAG, "teacher_first_message_id " + firebaseFirstMessageTeacherChatId);

                                            Log.d(TAG, "handler_main_id " + String.valueOf(handlerMainUserAccountId));

                                            Log.d(TAG, "school_admin_has_image " + String.valueOf(mainSchoolAdminHasImage));
                                            Log.d(TAG, "school_admin_image_link " + mainSchoolAdminImageLink);
                                            Log.d(TAG, "school_admin_first_name " + mainSchoolAdminFirstName);
                                            Log.d(TAG, "school_admin_middle_name " + mainSchoolAdminMiddleName);
                                            Log.d(TAG, "school_admin_last_name " + mainSchoolAdminLastName);
                                            Log.d(TAG, "school_admin_abb " + mainSchoolAdminAbb);
                                            Log.d(TAG, "school_admin_job_title " + mainSchoolAdminJobTitle);
                                            Log.d(TAG, "school_admin_email_address " + mainSchoolAdminEmail);
                                            Log.d(TAG, "school_admin_phone_number " + mainSchoolAdminPhoneNumber);
                                            Log.d(TAG, "school_admin_activate_app " + String.valueOf(mainSchoolAdminActivateApp));
                                            Log.d(TAG, "school_admin_receive_sms_notification " + String.valueOf(mainSchoolAdminReceiveSmsNotification));
                                            Log.d(TAG, "school_admin_local_address " + mainSchoolAdminLocalAddress);
                                            Log.d(TAG, "date_of_birth " + schoolAdminDateOfBirth);
                                            Log.d(TAG, "sex " + schoolAdminSex);

                                            Log.d(TAG, "reference_contact_name " + referenceContactName);
                                            Log.d(TAG, "reference_contact_phone_number " + referenceContactPhoneNumber);
                                            Log.d(TAG, "reference_contact_email " + referenceContactEmail);

                                            Log.d(TAG, "has_private_server " + String.valueOf(hasPrivateServer));
                                            Log.d(TAG, "private_server_ip " + privateServerIp);
                                            Log.d(TAG, "private_server_user_name " + privateServerUserName);
                                            Log.d(TAG, "private_server_pass " + privateServerPass);
                                            Log.d(TAG, "has_alumni_management " + String.valueOf(hasAlumniManagement));
                                            Log.d(TAG, "upi_id " + upiId);
                                            Log.d(TAG, "gstin " + gstin);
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
                                            Log.d(TAG, "VOLLEY_CONNECTION_ATTEMPT_NUMBER is " + String.valueOf(VOLLEY_CONNECTION_ATTEMPT_NUMBER));
                                            if (VOLLEY_CONNECTION_ATTEMPT_NUMBER > 0) {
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
                                            Log.d(TAG, "Response SUBSCRIPTION_CREATE_UPDATE_SUBSCRIPTION_CLIENT " + response);

                                            GsonBuilder builder = new GsonBuilder();
                                            Gson mGson = builder.create();
                                            boolean error, result;
                                            String errorMessage;

                                            if (!response.isEmpty()) {
                                                ResponseObjectModel responseObjectModel = mGson.fromJson(response, ResponseObjectModel.class);
                                                error = responseObjectModel.isError();
                                                errorMessage = responseObjectModel.getErrorMessage();
                                                if (error) {
                                                    setSnackbar(errorMessage, "alert");
                                                    progressDialog.dismiss();
                                                } else {
                                                    result = responseObjectModel.getResponse();
                                                    if(result){
                                                        setSnackbar("Client has been created", "info");
                                                        progressDialog.dismiss();
                                                        finish();
                                                    }else{
                                                        setSnackbar("Unable to create client. Please try again", "alert");
                                                        progressDialog.dismiss();
                                                    }
                                                }
                                            } else {
                                                setSnackbar("Unable to create client. Please try again", "alert");
                                                progressDialog.dismiss();
                                            }
                                        }
                                    }, new Response.ErrorListener() {
                                        @Override
                                        public void onErrorResponse(VolleyError error) {
                                            setSnackbar("Unable to create client. Please try again", "alert");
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

                                            params.put("type", type);
                                            params.put("subscription_client_id", String.valueOf(subscriptionClientId));

                                            params.put("is_active", String.valueOf(schoolIsActive));
                                            params.put("reason_for_deactivation", reasonForDeactivation);

                                            params.put("guest_school_id", String.valueOf(guestSchoolId));

                                            params.put("subscription_plan_id", String.valueOf(manageSubscriptionPlanId));
                                            params.put("pre_paid_number_of_students", prePaidNumberOfStudents);

                                            params.put("has_chat", String.valueOf(hasChatService));
                                            params.put("has_contacts", String.valueOf(hasContactsService));
                                            params.put("has_news", String.valueOf(hasNewsService));
                                            params.put("school_bus_service", String.valueOf(hasSchoolBusService));
                                            params.put("auto_confirm_employee_location_attendance", String.valueOf(autoConfirmEmployeeLocationAttendance));
                                            params.put("auto_confirm_student_location_attendance", String.valueOf(autoConfirmStudentLocationAttendance));
                                            params.put("track_employee_location_during_working_hours", String.valueOf(trackEmployeeLocationDuringWorkingHours));
                                            params.put("has_employee_performance_reviews", String.valueOf(hasEmployeePerformanceReviews));
                                            params.put("employee_review_show_scores", String.valueOf(employeeReviewShowScores));
                                            params.put("employee_review_interval", String.valueOf(employeeReviewInterval));
                                            params.put("employee_review_show", String.valueOf(employeeReviewShow));

                                            params.put("school_doctor_name", schoolDoctorName);
                                            params.put("school_doctor_phone_number", schoolDoctorPhoneNumber);
                                            params.put("ex_student_proof_title", exStudentProofTitle);
                                            params.put("ex_student_proof_description", exStudentProofDescription);

                                            params.put("working_hours_start_time", workingHoursStartTime);
                                            params.put("working_hours_end_time", workingHoursEndTime);
                                            params.put("number_of_working_hours", numberOfWorkingHours);

                                            params.put("has_employee_chat_room", String.valueOf(hasEmployeeChatRoom));
                                            params.put("employee_chat_room", employeeChatRoom);
                                            params.put("employee_first_message_id", firebaseFirstMessageEmployeeChatId);

                                            params.put("has_ex_student_chat_room", String.valueOf(hasExStudentChatRoom));
                                            params.put("ex_student_chat_room", exStudentChatRoom);
                                            params.put("ex_student_first_message_id", firebaseFirstMessageExStudentChatId);

                                            params.put("has_staff_chat_room", String.valueOf(hasStaffChatRoom));
                                            params.put("staff_chat_room", staffChatRoom);
                                            params.put("staff_first_message_id", firebaseFirstMessageStaffChatId);

                                            params.put("has_teacher_chat_room", String.valueOf(hasTeacherChatRoom));
                                            params.put("teacher_chat_room", teacherChatRoom);
                                            params.put("teacher_first_message_id", firebaseFirstMessageTeacherChatId);

                                            params.put("handler_main_id", String.valueOf(handlerMainUserAccountId));

                                            params.put("school_admin_has_image", String.valueOf(mainSchoolAdminHasImage));
                                            params.put("school_admin_image_link", mainSchoolAdminImageLink);
                                            params.put("school_admin_first_name", mainSchoolAdminFirstName);
                                            params.put("school_admin_middle_name", mainSchoolAdminMiddleName);
                                            params.put("school_admin_last_name", mainSchoolAdminLastName);
                                            params.put("school_admin_abb", mainSchoolAdminAbb);
                                            params.put("school_admin_job_title", mainSchoolAdminJobTitle);
                                            params.put("school_admin_email_address", mainSchoolAdminEmail);
                                            params.put("school_admin_phone_number", mainSchoolAdminPhoneNumber);
                                            params.put("school_admin_activate_app", String.valueOf(mainSchoolAdminActivateApp));
                                            params.put("school_admin_receive_sms_notification", String.valueOf(mainSchoolAdminReceiveSmsNotification));
                                            params.put("school_admin_local_address", mainSchoolAdminLocalAddress);
                                            params.put("date_of_birth", schoolAdminDateOfBirth);
                                            params.put("sex", schoolAdminSex);

                                            params.put("reference_contact_name", referenceContactName);
                                            params.put("reference_contact_phone_number", referenceContactPhoneNumber);
                                            params.put("reference_contact_email", referenceContactEmail);

                                            params.put("has_private_server", String.valueOf(hasPrivateServer));
                                            params.put("private_server_ip", privateServerIp);
                                            params.put("private_server_user_name", privateServerUserName);
                                            params.put("private_server_pass", privateServerPass);
                                            params.put("has_alumni_management", String.valueOf(hasAlumniManagement));
                                            params.put("upi_id", upiId);
                                            params.put("gstin", gstin);


                                            Log.d(TAG, "type " + type);
                                            Log.d(TAG, "subscription_client_id " + String.valueOf(subscriptionClientId));

                                            Log.d(TAG, "is_active " + String.valueOf(schoolIsActive));
                                            Log.d(TAG, "reason_for_deactivation " + reasonForDeactivation);

                                            Log.d(TAG, "guest_school_id " + String.valueOf(guestSchoolId));

                                            Log.d(TAG, "subscription_plan_id " + String.valueOf(manageSubscriptionPlanId));
                                            Log.d(TAG, "pre_paid_number_of_students " + prePaidNumberOfStudents);

                                            Log.d(TAG, "has_chat " + String.valueOf(hasChatService));
                                            Log.d(TAG, "has_contacts " + String.valueOf(hasContactsService));
                                            Log.d(TAG, "has_news " + String.valueOf(hasNewsService));
                                            Log.d(TAG, "school_bus_service " + String.valueOf(hasSchoolBusService));
                                            Log.d(TAG, "auto_confirm_employee_location_attendance " + String.valueOf(autoConfirmEmployeeLocationAttendance));
                                            Log.d(TAG, "auto_confirm_student_location_attendance " + String.valueOf(autoConfirmStudentLocationAttendance));
                                            Log.d(TAG, "track_employee_location_during_working_hours " + String.valueOf(trackEmployeeLocationDuringWorkingHours));
                                            Log.d(TAG, "has_employee_performance_reviews " + String.valueOf(hasEmployeePerformanceReviews));
                                            Log.d(TAG, "employee_review_show_scores " + String.valueOf(employeeReviewShowScores));
                                            Log.d(TAG, "employee_review_show " + String.valueOf(employeeReviewShow));
                                            Log.d(TAG, "employee_review_interval " + String.valueOf(employeeReviewInterval));

                                            Log.d(TAG, "school_doctor_name " + schoolDoctorName);
                                            Log.d(TAG, "school_doctor_phone_number " + schoolDoctorPhoneNumber);
                                            Log.d(TAG, "ex_student_proof_title " + exStudentProofTitle);
                                            Log.d(TAG, "ex_student_proof_description " + exStudentProofDescription);

                                            Log.d(TAG, "working_hours_start_time " + workingHoursStartTime);
                                            Log.d(TAG, "working_hours_end_time " + workingHoursEndTime);
                                            Log.d(TAG, "number_of_working_hours " + numberOfWorkingHours);

                                            Log.d(TAG, "has_employee_chat_room " + String.valueOf(hasEmployeeChatRoom));
                                            Log.d(TAG, "employee_chat_room " + employeeChatRoom);
                                            Log.d(TAG, "employee_first_message_id " + firebaseFirstMessageEmployeeChatId);

                                            Log.d(TAG, "has_ex_student_chat_room " + String.valueOf(hasExStudentChatRoom));
                                            Log.d(TAG, "ex_student_chat_room " + exStudentChatRoom);
                                            Log.d(TAG, "ex_student_first_message_id " + firebaseFirstMessageExStudentChatId);

                                            Log.d(TAG, "has_staff_chat_room " + String.valueOf(hasStaffChatRoom));
                                            Log.d(TAG, "staff_chat_room " + staffChatRoom);
                                            Log.d(TAG, "staff_first_message_id " + firebaseFirstMessageStaffChatId);

                                            Log.d(TAG, "has_teacher_chat_room " + String.valueOf(hasTeacherChatRoom));
                                            Log.d(TAG, "teacher_chat_room " + teacherChatRoom);
                                            Log.d(TAG, "teacher_first_message_id " + firebaseFirstMessageTeacherChatId);

                                            Log.d(TAG, "handler_main_id " + String.valueOf(handlerMainUserAccountId));

                                            Log.d(TAG, "school_admin_has_image " + String.valueOf(mainSchoolAdminHasImage));
                                            Log.d(TAG, "school_admin_image_link " + mainSchoolAdminImageLink);
                                            Log.d(TAG, "school_admin_first_name " + mainSchoolAdminFirstName);
                                            Log.d(TAG, "school_admin_middle_name " + mainSchoolAdminMiddleName);
                                            Log.d(TAG, "school_admin_last_name " + mainSchoolAdminLastName);
                                            Log.d(TAG, "school_admin_abb " + mainSchoolAdminAbb);
                                            Log.d(TAG, "school_admin_job_title " + mainSchoolAdminJobTitle);
                                            Log.d(TAG, "school_admin_email_address " + mainSchoolAdminEmail);
                                            Log.d(TAG, "school_admin_phone_number " + mainSchoolAdminPhoneNumber);
                                            Log.d(TAG, "school_admin_activate_app " + String.valueOf(mainSchoolAdminActivateApp));
                                            Log.d(TAG, "school_admin_receive_sms_notification " + String.valueOf(mainSchoolAdminReceiveSmsNotification));
                                            Log.d(TAG, "school_admin_local_address " + mainSchoolAdminLocalAddress);
                                            Log.d(TAG, "date_of_birth " + schoolAdminDateOfBirth);
                                            Log.d(TAG, "sex " + schoolAdminSex);

                                            Log.d(TAG, "reference_contact_name " + referenceContactName);
                                            Log.d(TAG, "reference_contact_phone_number " + referenceContactPhoneNumber);
                                            Log.d(TAG, "reference_contact_email " + referenceContactEmail);

                                            Log.d(TAG, "has_private_server " + String.valueOf(hasPrivateServer));
                                            Log.d(TAG, "private_server_ip " + privateServerIp);
                                            Log.d(TAG, "private_server_user_name " + privateServerUserName);
                                            Log.d(TAG, "private_server_pass " + privateServerPass);
                                            Log.d(TAG, "has_alumni_management " + String.valueOf(hasAlumniManagement));
                                            Log.d(TAG, "upi_id " + upiId);
                                            Log.d(TAG, "gstin " + gstin);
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
                } else {
                    Log.d(TAG, "setOnClickListener fabSend changesMade false");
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
                } else {
                    canEdit = true;
                    setSnackbar("Editing enabled", "warning");
                }
                changesMade = true;
                setViews(view.getContext());
            }
        });

        if (type.equalsIgnoreCase("create")) {
            canEdit = true;
            activityTitle = "Create a client";
        } else {
            /*Get individual stream*/
            subscriptionClientId = getIntent().getIntExtra("subscription_client_id", 0);
            schoolTitle = getIntent().getStringExtra("activity_title");
            activityTitle = "Edit - " + schoolTitle;
            if (subscriptionClientId > 0) {
                progressDialog = new ProgressDialog(CreateEditManageSubscriptionsClientActivity.this);
                progressDialog.setMessage("Downloading ....");
                progressDialog.setTitle("Fetching subscription client details");
                progressDialog.setProgressStyle(ProgressDialog.STYLE_HORIZONTAL);
                progressDialog.show();

                final Context context = this;
                String url = URL_API + SUBSCRIPTION_GET_INDIVIDUAL_SUBSCRIPTION_CLIENT;
                VOLLEY_CONNECTION_ATTEMPT_NUMBER = 0;
                if(IS_COMPRESSED > 0){
                    GZipRequest gZipRequest = new GZipRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response SUBSCRIPTION_GET_INDIVIDUAL_SUBSCRIPTION_CLIENT " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get subscription client details. Please try again", "info");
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

                            params.put("subscription_client_id", String.valueOf(subscriptionClientId));
                            Log.d(TAG, "subscription_client_id " + String.valueOf(subscriptionClientId));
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
                                /* Restart app maybe */
                                setSnackbar("Something went wrong here ", "info");
                                throw error;
                            }
                        }
                    });

                    MySingleton.getInstance(this).addToRequestQueue(gZipRequest);
                }else{
                    StringRequest stringRequest = new StringRequest(Request.Method.POST, url, new Response.Listener<String>() {
                        @Override
                        public void onResponse(String response) {
                            Log.d(TAG, "Response SUBSCRIPTION_GET_INDIVIDUAL_SUBSCRIPTION_CLIENT " + response);
                            performOnIndividualResponse(response,context);
                        }
                    }, new Response.ErrorListener() {
                        @Override
                        public void onErrorResponse(VolleyError error) {
                            setSnackbar("Unable to get subscription client details. Please try again", "info");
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

                            params.put("subscription_client_id", String.valueOf(subscriptionClientId));
                            Log.d(TAG, "subscription_client_id " + String.valueOf(subscriptionClientId));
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
                                /* Restart app maybe */
                                setSnackbar("Something went wrong here ", "info");
                                throw error;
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

                //Log.d(TAG, "keypadHeight = " + keypadHeight);

                if (keypadHeight > screenHeight * 0.15) { // 0.15 ratio is perhaps enough to determine keypad height.
                    // keyboard is open
                    fabSend.hide();
                    fabEdit.hide();
                   // Log.d(TAG, "keyboard is open");
                } else {
                    // keyboard is closed
                    fabSend.show();
                    if(type.equalsIgnoreCase("create")){
                        fabEdit.hide();
                    }else{
                        fabEdit.show();
                    }
                }
            }
        });

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
        }

        setViews(this);
    }

    private void performOnIndividualResponse(String response, Context context) {
        GsonBuilder builder = new GsonBuilder();
        Gson mGson = builder.create();
        boolean error;
        IndividualSubscriptionClientModel individualSubscriptionClientModel;

        if (!response.isEmpty()) {
            IndividualSubscriptionClientObjectModel individualSubscriptionClientObjectModel = mGson.fromJson(response, IndividualSubscriptionClientObjectModel.class);
            error = individualSubscriptionClientObjectModel.isError();
            if (error) {
                setSnackbar("Unable to get subscription client details. Please try again", "info");
                progressDialog.dismiss();
                finish();
            } else {
                individualSubscriptionClientModel = individualSubscriptionClientObjectModel.getIndividualSubscriptionClientModel();
                if (individualSubscriptionClientModel != null) {
                    /*Set model variables and call setView*/
                    subscriptionClientId = individualSubscriptionClientModel.getSubscriptionClientId();

                    guestSchoolId = individualSubscriptionClientModel.getGuestSchoolId();
                    guestSchoolTitle = individualSubscriptionClientModel.getGuestSchoolTitle();
                    guestSchoolAbb = individualSubscriptionClientModel.getGuestSchoolAbb();
                    guestSchoolHasImage = individualSubscriptionClientModel.getGuestSchoolHasImage();
                    guestSchoolImageLink = individualSubscriptionClientModel.getGuestSchoolImageLink();
                    guestSchoolDescription = individualSubscriptionClientModel.getGuestSchoolAddress();

                    schoolId = individualSubscriptionClientModel.getSchoolId();
                    schoolTitle = individualSubscriptionClientModel.getSchoolTitle();
                    schoolAbb = individualSubscriptionClientModel.getSchoolAbb();
                    schoolHasImage = individualSubscriptionClientModel.getSchoolHasImage();
                    schoolImageLink = individualSubscriptionClientModel.getSchoolImageLink();
                    schoolIsActive = individualSubscriptionClientModel.getSchoolIsActive();

                    streamTitle = individualSubscriptionClientModel.getStreamTitle();
                    streamAbb = individualSubscriptionClientModel.getStreamAbb();
                    streamHasImage = individualSubscriptionClientModel.getStreamHasImage();
                    streamImageLink = individualSubscriptionClientModel.getStreamImageLink();

                    manageSubscriptionPlanId = individualSubscriptionClientModel.getManageSubscriptionPlanId();
                    manageSubscriptionPlanTitle = individualSubscriptionClientModel.getManageSubscriptionPlanTitle();
                    manageSubscriptionPlanAbb = individualSubscriptionClientModel.getManageSubscriptionPlanAbb();
                    manageSubscriptionPlanHasImage = individualSubscriptionClientModel.getManageSubscriptionPlanHasImage();
                    manageSubscriptionPlanImageLink = individualSubscriptionClientModel.getManageSubscriptionPlanImageLink();
                    manageSubscriptionPlanDescription = individualSubscriptionClientModel.getManageSubscriptionPlanDescription();

                    billId = individualSubscriptionClientModel.getBillId();
                    billTitle = individualSubscriptionClientModel.getBillTitle();
                    billIsActive = individualSubscriptionClientModel.getBillIsActive();
                    billIsOnGrace = individualSubscriptionClientModel.getBillIsOnGrace();
                    billIsOverDue = individualSubscriptionClientModel.getBillIsOverDue();
                    billNumberOfGraceDaysLeft = individualSubscriptionClientModel.getBillNumberOfGraceDaysLeft();
                    billNumberOfActiveStudents = individualSubscriptionClientModel.getBillNumberOfActiveStudents();
                    billChargePerActiveStudent = individualSubscriptionClientModel.getBillChargePerActiveStudent();
                    billChargeForActiveStudents = individualSubscriptionClientModel.getBillChargeForActiveStudents();
                    billNumberOfSmsSent = individualSubscriptionClientModel.getBillNumberOfSmsSent();
                    billChargePerSmsSent = individualSubscriptionClientModel.getBillChargePerSmsSent();
                    billChargeForSmsSent = individualSubscriptionClientModel.getBillChargeForSmsSent();
                    billNumberOfApiCalls = individualSubscriptionClientModel.getBillNumberOfApiCalls();
                    billTotalSizeOfApiCalls = individualSubscriptionClientModel.getBillTotalSizeOfApiCalls();

                    dateOfExpiry = individualSubscriptionClientModel.getDateOfExpiry();
                    dateOfGraceExpiry = individualSubscriptionClientModel.getDateOfGraceExpiry();

                    billTotalBillPreTax = individualSubscriptionClientModel.getBillTotalBillPreTax();
                    billTaxRate = individualSubscriptionClientModel.getBillTaxRate();
                    billTaxTitle = individualSubscriptionClientModel.getBillTaxTitle();
                    billTaxedAmount = individualSubscriptionClientModel.getBillTaxedAmount();
                    billTotalBillPostTax = individualSubscriptionClientModel.getBillTotalBillPostTax();
                    clientNumberOfPlanDaysLeft = individualSubscriptionClientModel.getClientNumberOfPlanDaysLeft();

                    clientTotalNumberOfSmsSent = individualSubscriptionClientModel.getClientTotalNumberOfSmsSent();
                    clientTotalNumberOfFirebaseNotificationsSent = individualSubscriptionClientModel.getClientTotalNumberOfFirebaseNotificationsSent();
                    clientTotalSizeOfFirebaseStorage = individualSubscriptionClientModel.getClientTotalSizeOfFirebaseStorage();
                    clientTotalNumberOfApiCalls = individualSubscriptionClientModel.getClientTotalNumberOfApiCalls();
                    clientTotalSizeOfApiCalls = individualSubscriptionClientModel.getClientTotalSizeOfApiCalls();

                    clientTotalBilledAmount = individualSubscriptionClientModel.getClientTotalBilledAmount();
                    clientTotalPaidAmount = individualSubscriptionClientModel.getClientTotalPaidAmount();
                    clientTotalTaxedAmount = individualSubscriptionClientModel.getClientTotalTaxedAmount();

                    hasEmployeePerformanceReviews= individualSubscriptionClientModel.getClientHasEmployeePerformanceReviews();
                    employeeReviewShow = individualSubscriptionClientModel.getClientEmployeeReviewShow();
                    employeeReviewShowScores = individualSubscriptionClientModel.getClientEmployeeReviewShowScores();
                    employeeReviewInterval = individualSubscriptionClientModel.getClientEmployeeReviewInterval();

                    totalNumberOfStudents = individualSubscriptionClientModel.getTotalNumberOfStudents();
                    totalNumberOfGuardians = individualSubscriptionClientModel.getTotalNumberOfGuardians();
                    totalNumberOfTeachers = individualSubscriptionClientModel.getTotalNumberOfTeachers();
                    totalNumberOfExStudents = individualSubscriptionClientModel.getTotalNumberOfExStudents();
                    totalNumberOfStaff = individualSubscriptionClientModel.getTotalNumberOfStaff();
                    totalNumberOfPrincipals = individualSubscriptionClientModel.getTotalNumberOfPrincipals();
                    totalNumberOfSchoolAdmins = individualSubscriptionClientModel.getTotalNumberOfSchoolAdmins();
                    totalNumberOfTrustees = individualSubscriptionClientModel.getTotalNumberOfTrustees();

                    totalNumberOfAppActivatedStudents = individualSubscriptionClientModel.getTotalNumberOfAppActivatedStudents();
                    totalNumberOfAppActivatedGuardians = individualSubscriptionClientModel.getTotalNumberOfAppActivatedGuardians();
                    totalNumberOfAppActivatedTeachers = individualSubscriptionClientModel.getTotalNumberOfAppActivatedTeachers();
                    totalNumberOfAppActivatedExStudents = individualSubscriptionClientModel.getTotalNumberOfAppActivatedExStudents();
                    totalNumberOfAppActivatedStaff = individualSubscriptionClientModel.getTotalNumberOfAppActivatedStaff();
                    totalNumberOfAppActivatedPrincipals = individualSubscriptionClientModel.getTotalNumberOfAppActivatedPrincipals();
                    totalNumberOfAppActivatedSchoolAdmins = individualSubscriptionClientModel.getTotalNumberOfAppActivatedSchoolAdmins();
                    totalNumberOfAppActivatedTrustees = individualSubscriptionClientModel.getTotalNumberOfAppActivatedTrustees();

                    totalNumberOfOnlineStudents = individualSubscriptionClientModel.getTotalNumberOfOnlineStudents();
                    totalNumberOfOnlineGuardians = individualSubscriptionClientModel.getTotalNumberOfOnlineGuardians();
                    totalNumberOfOnlineTeachers = individualSubscriptionClientModel.getTotalNumberOfOnlineTeachers();
                    totalNumberOfOnlineExStudents = individualSubscriptionClientModel.getTotalNumberOfOnlineExStudents();
                    totalNumberOfOnlineStaff = individualSubscriptionClientModel.getTotalNumberOfOnlineStaff();
                    totalNumberOfOnlinePrincipals = individualSubscriptionClientModel.getTotalNumberOfOnlinePrincipals();
                    totalNumberOfOnlineSchoolAdmins = individualSubscriptionClientModel.getTotalNumberOfOnlineSchoolAdmins();
                    totalNumberOfOnlineTrustees = individualSubscriptionClientModel.getTotalNumberOfOnlineTrustees();

                    totalNumberOfSmsActivatedStudents = individualSubscriptionClientModel.getTotalNumberOfSmsActivatedStudents();
                    totalNumberOfSmsActivatedGuardians = individualSubscriptionClientModel.getTotalNumberOfSmsActivatedGuardians();
                    totalNumberOfSmsActivatedTeachers = individualSubscriptionClientModel.getTotalNumberOfSmsActivatedTeachers();
                    totalNumberOfSmsActivatedExStudents = individualSubscriptionClientModel.getTotalNumberOfSmsActivatedExStudents();
                    totalNumberOfSmsActivatedStaff = individualSubscriptionClientModel.getTotalNumberOfSmsActivatedStaff();
                    totalNumberOfSmsActivatedPrincipals = individualSubscriptionClientModel.getTotalNumberOfSmsActivatedPrincipals();
                    totalNumberOfSmsActivatedSchoolAdmins = individualSubscriptionClientModel.getTotalNumberOfSmsActivatedSchoolAdmins();
                    totalNumberOfSmsActivatedTrustees = individualSubscriptionClientModel.getTotalNumberOfSmsActivatedTrustees();

                    mainSchoolAdminUserAccountId = individualSubscriptionClientModel.getMainSchoolAdminUserAccountId();
                    mainSchoolAdminName = individualSubscriptionClientModel.getMainSchoolAdminName();
                    mainSchoolAdminPhoneNumber = individualSubscriptionClientModel.getMainSchoolAdminPhoneNumber();
                    mainSchoolAdminEmail = individualSubscriptionClientModel.getMainSchoolAdminEmail();
                    mainSchoolAdminAbb = individualSubscriptionClientModel.getMainSchoolAdminAbb();
                    mainSchoolAdminHasImage = individualSubscriptionClientModel.getMainSchoolAdminHasImage();
                    mainSchoolAdminImageLink = individualSubscriptionClientModel.getMainSchoolAdminImageLink();

                    handlerMainUserAccountId = individualSubscriptionClientModel.getHandlerMainUserAccountId();
                    handlerMainName = individualSubscriptionClientModel.getHandlerMainName();
                    handlerMainPhoneNumber = individualSubscriptionClientModel.getHandlerMainPhoneNumber();
                    handlerMainEmail = individualSubscriptionClientModel.getHandlerMainEmail();
                    handlerMainAbb = individualSubscriptionClientModel.getHandlerMainAbb();
                    handlerMainHasImage = individualSubscriptionClientModel.getHandlerMainHasImage();
                    handlerMainImageLink = individualSubscriptionClientModel.getHandlerMainImageLink();

                    createdByMainUserAccountId = individualSubscriptionClientModel.getCreatedByMainUserAccountId();
                    createdByMainName = individualSubscriptionClientModel.getCreatedByMainName();
                    createdByMainPhoneNumber = individualSubscriptionClientModel.getCreatedByMainPhoneNumber();
                    createdByMainEmail = individualSubscriptionClientModel.getCreatedByMainEmail();
                    createdByMainAbb = individualSubscriptionClientModel.getCreatedByMainAbb();
                    createdByMainHasImage = individualSubscriptionClientModel.getCreatedByMainHasImage();
                    createdByMainImageLink = individualSubscriptionClientModel.getCreatedByMainImageLink();

                    dateCreated = individualSubscriptionClientModel.getDateCreated();
                    reasonForDeactivation = individualSubscriptionClientModel.getReasonForDeactivation();
                    hasSchoolBusService = individualSubscriptionClientModel.getHasSchoolBusService();
                    hasChatService = individualSubscriptionClientModel.getHasChat();
                    hasContactsService = individualSubscriptionClientModel.getHasContacts();
                    hasNewsService = individualSubscriptionClientModel.getHasNews();

                    workingHoursStartTime = individualSubscriptionClientModel.getWorkingHoursStartTime();
                    workingHoursEndTime = individualSubscriptionClientModel.getWorkingHoursEndTime();
                    numberOfWorkingHours = individualSubscriptionClientModel.getNumberOfWorkingHours();
                    schoolDoctorName = individualSubscriptionClientModel.getSchoolDoctorName();
                    schoolDoctorPhoneNumber = individualSubscriptionClientModel.getSchoolDoctorPhoneNumber();

                    hasEmployeeChatRoom = individualSubscriptionClientModel.getHasEmployeeChatRoom();
                    hasTeacherChatRoom = individualSubscriptionClientModel.getHasTeacherChatRoom();
                    hasStaffChatRoom = individualSubscriptionClientModel.getHasStaffChatRoom();
                    hasExStudentChatRoom = individualSubscriptionClientModel.getHasExStudentChatRoom();

                    exStudentProofTitle = individualSubscriptionClientModel.getExStudentProofTitle();
                    exStudentProofDescription = individualSubscriptionClientModel.getExStudentProofDescription();

                    referenceContactName = individualSubscriptionClientModel.getReferenceContactName();
                    referenceContactPhoneNumber = individualSubscriptionClientModel.getReferenceContactPhoneNumber();
                    referenceContactEmail = individualSubscriptionClientModel.getReferenceContactEmail();

                    hasPrivateServer = individualSubscriptionClientModel.getHasPrivateServer();
                    privateServerIp = individualSubscriptionClientModel.getPrivateServerIp();
                    privateServerUserName = individualSubscriptionClientModel.getPrivateServerUserName();
                    privateServerPass = individualSubscriptionClientModel.getPrivateServerPass();
                    hasAlumniManagement = individualSubscriptionClientModel.getHasAlumniManagement();

                    upiId = individualSubscriptionClientModel.getUpiId();
                    gstin = individualSubscriptionClientModel.getGstin();

                    if(guestSchoolId > 0){
                        guestSchoolSelected = true;
                    }else{
                        guestSchoolSelected = false;
                    }

                    if(manageSubscriptionPlanId > 0){
                        subscriptionPlanSelected = true;
                    }else{
                        subscriptionPlanSelected = false;
                    }

                    if(createdByMainUserAccountId > 0){
                        handlerSelected = true;
                    }else{
                        handlerSelected = false;
                    }

                    setViews(context);
                    progressDialog.dismiss();
                } else {
                    setSnackbar("Unable to get subscription client details. Please try again", "info");
                    progressDialog.dismiss();
                    finish();
                }
            }
        } else {
            setSnackbar("Unable to get subscription client details. Please try again", "info");
            progressDialog.dismiss();
            finish();
        }
    }

    public void setViews(Context context) {
        if (type.equalsIgnoreCase("create")) {
            if (USER_SUB_ACCOUNT_TYPE.equalsIgnoreCase("SchoolAdmin")) {
                Intent i = getBaseContext().getPackageManager()
                        .getLaunchIntentForPackage(getBaseContext().getPackageName());
                if (i != null) {
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                }
                startActivity(i);
            } else {
                cardViewIsActive.setVisibility(GONE);
                cardViewGuestSchool.setVisibility(VISIBLE);
                cardViewPlan.setVisibility(VISIBLE);
                cardViewSchoolServices.setVisibility(VISIBLE);
                cardViewDetails.setVisibility(VISIBLE);
                cardViewWorkingHours.setVisibility(VISIBLE);
                cardViewHasChatRoom.setVisibility(VISIBLE);
                cardViewHandlerMain.setVisibility(VISIBLE);
                cardViewSchoolAdminImage.setVisibility(VISIBLE);
                cardViewSchoolAdminDetails.setVisibility(VISIBLE);
                cardViewContactReferenceDetails.setVisibility(VISIBLE);
                cardViewStream.setVisibility(GONE);
                cardViewRunningBill.setVisibility(GONE);
                cardViewTotal.setVisibility(GONE);
                cardViewTotalNumberOfUsers.setVisibility(GONE);
                cardViewTotalNumberOfAppActivatedUsers.setVisibility(GONE);
                cardViewTotalNumberOfOnlineUsers.setVisibility(GONE);
                cardViewTotalNumberOfSmsActivatedUsers.setVisibility(GONE);
                cardViewSchoolAdminMain.setVisibility(GONE);
                cardViewPrimeSchool.setVisibility(GONE);
                cardViewCreatedBy.setVisibility(GONE);
            }
        } else {
            if (USER_SUB_ACCOUNT_TYPE.equalsIgnoreCase("SchoolAdmin")) {
                cardViewIsActive.setVisibility(GONE);
                cardViewGuestSchool.setVisibility(GONE);
                cardViewPlan.setVisibility(GONE);
                cardViewSchoolServices.setVisibility(VISIBLE);
                cardViewDetails.setVisibility(VISIBLE);
                cardViewWorkingHours.setVisibility(VISIBLE);
                cardViewHasChatRoom.setVisibility(VISIBLE);
                cardViewHandlerMain.setVisibility(VISIBLE);
                cardViewSchoolAdminImage.setVisibility(GONE);
                cardViewSchoolAdminDetails.setVisibility(GONE);
                cardViewContactReferenceDetails.setVisibility(VISIBLE);
                cardViewStream.setVisibility(VISIBLE);
                cardViewRunningBill.setVisibility(VISIBLE);
                cardViewTotal.setVisibility(VISIBLE);
                cardViewTotalNumberOfUsers.setVisibility(VISIBLE);
                cardViewTotalNumberOfAppActivatedUsers.setVisibility(VISIBLE);
                cardViewTotalNumberOfOnlineUsers.setVisibility(VISIBLE);
                cardViewTotalNumberOfSmsActivatedUsers.setVisibility(VISIBLE);
                cardViewSchoolAdminMain.setVisibility(VISIBLE);
                cardViewPrimeSchool.setVisibility(GONE);
                cardViewCreatedBy.setVisibility(VISIBLE);
            } else {
                cardViewIsActive.setVisibility(VISIBLE);
                cardViewGuestSchool.setVisibility(VISIBLE);
                cardViewPlan.setVisibility(VISIBLE);
                cardViewSchoolServices.setVisibility(VISIBLE);
                cardViewDetails.setVisibility(VISIBLE);
                cardViewWorkingHours.setVisibility(VISIBLE);
                cardViewHasChatRoom.setVisibility(VISIBLE);
                cardViewHandlerMain.setVisibility(VISIBLE);
                cardViewSchoolAdminImage.setVisibility(GONE);
                cardViewSchoolAdminDetails.setVisibility(GONE);
                cardViewContactReferenceDetails.setVisibility(VISIBLE);
                cardViewStream.setVisibility(VISIBLE);
                cardViewRunningBill.setVisibility(VISIBLE);
                cardViewTotal.setVisibility(VISIBLE);
                cardViewTotalNumberOfUsers.setVisibility(VISIBLE);
                cardViewTotalNumberOfAppActivatedUsers.setVisibility(VISIBLE);
                cardViewTotalNumberOfOnlineUsers.setVisibility(VISIBLE);
                cardViewTotalNumberOfSmsActivatedUsers.setVisibility(VISIBLE);
                cardViewSchoolAdminMain.setVisibility(VISIBLE);
                cardViewPrimeSchool.setVisibility(VISIBLE);
                cardViewCreatedBy.setVisibility(VISIBLE);
            }
        }

        if (canEdit) {
            checkBoxIsActive.setEnabled(true);
            textInputLayoutReasonForDeactivation.setEnabled(true);
            editTextReasonForDeactivation.setEnabled(true);

            checkBoxHasAlumniManagement.setEnabled(true);
            checkBoxHasPrivateServer.setEnabled(true);
            textInputLayoutIpAddress.setEnabled(true);
            editTextIpAddress.setEnabled(true);
            textInputLayoutUserName.setEnabled(true);
            editTextUserName.setEnabled(true);
            textInputLayoutPassword.setEnabled(true);
            editTextPassword.setEnabled(true);

            AnimationHelper.expand(buttonSelectGuestSchool);
            buttonSelectGuestSchool.setEnabled(true);

            AnimationHelper.expand(buttonSelectPlan);
            buttonSelectPlan.setEnabled(true);

            textInputLayoutPrePaidNumberOfStudents.setEnabled(true);
            editTextPrePaidNumberOfStudents.setEnabled(true);

            checkBoxHasChatService.setEnabled(true);
            checkBoxHasContactsService.setEnabled(true);
            checkBoxHasNewsService.setEnabled(true);
            checkBoxHasSchoolBusService.setEnabled(true);
            checkBoxAutoConfirmEmployeeLocationAttendance.setEnabled(true);
            checkBoxAutoConfirmStudentLocationAttendance.setEnabled(true);
            checkBoxTrackEmployeeLocationDuringWorkingHours.setEnabled(true);
            checkBoxHasEmployeePerformanceReviews.setEnabled(true);
            checkBoxEmployeeReviewShow.setEnabled(true);
            checkBoxEmployeeReviewShowScores.setEnabled(true);
            textInputLayoutEmployeeReviewInterval.setEnabled(true);
            editTextEmployeeReviewInterval.setEnabled(true);
            textInputLayoutUPIId.setEnabled(true);
            editTextUPIId.setEnabled(true);
            textInputLayoutGSTIN.setEnabled(true);
            editTextGSTIN.setEnabled(true);

            textInputLayoutSchoolDoctorName.setEnabled(true);
            editTextSchoolDoctorName.setEnabled(true);
            textInputLayoutSchoolDoctorPhoneNumber.setEnabled(true);
            editTextSchoolDoctorPhoneNumber.setEnabled(true);
            textInputLayoutExStudentProofTitle.setEnabled(true);
            editTextExStudentProofTitle.setEnabled(true);
            textInputLayoutExStudentProofDescription.setEnabled(true);
            editTextExStudentProofDescription.setEnabled(true);

            textInputLayoutSchoolStartTime.setEnabled(true);
            editTextSchoolStartTime.setEnabled(true);
            textInputLayoutSchoolEndTime.setEnabled(true);
            editTextSchoolEndTime.setEnabled(true);
            textInputLayoutTotalNumberOfWorkingHours.setEnabled(true);
            editTextTotalNumberOfWorkingHours.setEnabled(true);

            checkBoxHasEmployeeChatRoom.setEnabled(true);
            checkBoxHasExStudentChatRoom.setEnabled(true);
            checkBoxHasStaffChatRoom.setEnabled(true);
            checkBoxHasTeacherChatRoom.setEnabled(true);

            AnimationHelper.expand(buttonSelectHandlerMain);
            buttonSelectHandlerMain.setEnabled(true);

            checkBoxSchoolAdminHasImage.setEnabled(true);
            circleImageViewSchoolAdminImage.setClickable(true);

            textInputLayoutFirstName.setEnabled(true);
            editTextFirstName.setEnabled(true);
            textInputLayoutMiddleName.setEnabled(true);
            editTextMiddleName.setEnabled(true);
            textInputLayoutLastName.setEnabled(true);
            editTextLastName.setEnabled(true);
            textInputLayoutAbb.setEnabled(true);
            editTextAbb.setEnabled(true);
            textInputLayoutJobTitle.setEnabled(true);
            editTextJobTitle.setEnabled(true);
            textInputLayoutEmailAddress.setEnabled(true);
            editTextEmailAddress.setEnabled(true);
            textInputLayoutPhoneNumber.setEnabled(true);
            editTextPhoneNumber.setEnabled(true);
            textInputLayoutLocalAddress.setEnabled(true);
            editTextLocalAddress.setEnabled(true);
            textInputLayoutDateOfBirth.setEnabled(true);
            editTextDateOfBirth.setEnabled(true);
            checkBoxActivateApp.setEnabled(true);
            checkBoxReceiveSmsNotification.setEnabled(true);

            textInputLayoutContactName.setEnabled(true);
            editTextContactName.setEnabled(true);
            textInputLayoutContactPhoneNumber.setEnabled(true);
            editTextContactPhoneNumber.setEnabled(true);
            textInputLayoutContactEmailAddress.setEnabled(true);
            editTextContactEmailAddress.setEnabled(true);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest")));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, ColorProvider.ColorAccent("Guest"))));
        } else {
            checkBoxIsActive.setEnabled(false);

            checkBoxHasAlumniManagement.setEnabled(false);
            checkBoxHasPrivateServer.setEnabled(false);
            textInputLayoutIpAddress.setEnabled(false);
            editTextIpAddress.setEnabled(false);
            textInputLayoutUserName.setEnabled(false);
            editTextUserName.setEnabled(false);
            textInputLayoutPassword.setEnabled(false);
            editTextPassword.setEnabled(false);

            textInputLayoutReasonForDeactivation.setEnabled(false);
            editTextReasonForDeactivation.setEnabled(false);

            AnimationHelper.collapse(buttonSelectGuestSchool);
            buttonSelectGuestSchool.setEnabled(false);

            AnimationHelper.collapse(buttonSelectPlan);
            buttonSelectPlan.setEnabled(false);

            textInputLayoutPrePaidNumberOfStudents.setEnabled(false);
            editTextPrePaidNumberOfStudents.setEnabled(false);

            checkBoxHasChatService.setEnabled(false);
            checkBoxHasContactsService.setEnabled(false);
            checkBoxHasNewsService.setEnabled(false);
            checkBoxHasSchoolBusService.setEnabled(false);
            checkBoxAutoConfirmEmployeeLocationAttendance.setEnabled(false);
            checkBoxAutoConfirmStudentLocationAttendance.setEnabled(false);
            checkBoxTrackEmployeeLocationDuringWorkingHours.setEnabled(false);
            checkBoxHasEmployeePerformanceReviews.setEnabled(false);
            checkBoxEmployeeReviewShow.setEnabled(false);
            checkBoxEmployeeReviewShowScores.setEnabled(false);
            textInputLayoutEmployeeReviewInterval.setEnabled(false);
            editTextEmployeeReviewInterval.setEnabled(false);

            textInputLayoutSchoolDoctorName.setEnabled(false);
            editTextSchoolDoctorName.setEnabled(false);
            textInputLayoutSchoolDoctorPhoneNumber.setEnabled(false);
            editTextSchoolDoctorPhoneNumber.setEnabled(false);
            textInputLayoutExStudentProofTitle.setEnabled(false);
            editTextExStudentProofTitle.setEnabled(false);
            textInputLayoutExStudentProofDescription.setEnabled(false);
            editTextExStudentProofDescription.setEnabled(false);

            textInputLayoutUPIId.setEnabled(false);
            editTextUPIId.setEnabled(false);
            textInputLayoutGSTIN.setEnabled(false);
            editTextGSTIN.setEnabled(false);

            textInputLayoutSchoolStartTime.setEnabled(false);
            editTextSchoolStartTime.setEnabled(false);
            textInputLayoutSchoolEndTime.setEnabled(false);
            editTextSchoolEndTime.setEnabled(false);
            textInputLayoutTotalNumberOfWorkingHours.setEnabled(false);
            editTextTotalNumberOfWorkingHours.setEnabled(false);

            checkBoxHasEmployeeChatRoom.setEnabled(false);
            checkBoxHasExStudentChatRoom.setEnabled(false);
            checkBoxHasStaffChatRoom.setEnabled(false);
            checkBoxHasTeacherChatRoom.setEnabled(false);

            AnimationHelper.collapse(buttonSelectHandlerMain);
            buttonSelectHandlerMain.setEnabled(false);

            checkBoxSchoolAdminHasImage.setEnabled(false);
            circleImageViewSchoolAdminImage.setClickable(false);

            textInputLayoutFirstName.setEnabled(false);
            editTextFirstName.setEnabled(false);
            textInputLayoutMiddleName.setEnabled(false);
            editTextMiddleName.setEnabled(false);
            textInputLayoutLastName.setEnabled(false);
            editTextLastName.setEnabled(false);
            textInputLayoutAbb.setEnabled(false);
            editTextAbb.setEnabled(false);
            textInputLayoutJobTitle.setEnabled(false);
            editTextJobTitle.setEnabled(false);
            textInputLayoutEmailAddress.setEnabled(false);
            editTextEmailAddress.setEnabled(false);
            textInputLayoutPhoneNumber.setEnabled(false);
            editTextPhoneNumber.setEnabled(false);
            textInputLayoutLocalAddress.setEnabled(false);
            editTextLocalAddress.setEnabled(false);
            textInputLayoutDateOfBirth.setEnabled(false);
            editTextDateOfBirth.setEnabled(false);
            checkBoxActivateApp.setEnabled(false);
            checkBoxReceiveSmsNotification.setEnabled(false);

            textInputLayoutContactName.setEnabled(false);
            editTextContactName.setEnabled(false);
            textInputLayoutContactPhoneNumber.setEnabled(false);
            editTextContactPhoneNumber.setEnabled(false);
            textInputLayoutContactEmailAddress.setEnabled(false);
            editTextContactEmailAddress.setEnabled(false);

            fabEdit.setBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            fabEdit.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(context, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE))));
        }

        /*Running bill*/
        textInputLayoutBillTitle.setEnabled(false);
        editTextBillTitle.setEnabled(false);
        textInputLayoutNumberOfGraceDaysLeft.setEnabled(false);
        editTextNumberOfGraceDaysLeft.setEnabled(false);
        textInputLayoutBillNumberOfActiveStudents.setEnabled(false);
        editTextBillNumberOfActiveStudents.setEnabled(false);
        textInputLayoutChargePerActiveStudent.setEnabled(false);
        editTextChargePerActiveStudent.setEnabled(false);
        textInputLayoutChargeForActiveStudent.setEnabled(false);
        editTextChargeForActiveStudent.setEnabled(false);
        textInputLayoutBillNumberOfSmsSent.setEnabled(false);
        editTextBillNumberOfSmsSent.setEnabled(false);
        textInputLayoutChargePerSmsSent.setEnabled(false);
        editTextChargePerSmsSent.setEnabled(false);
        textInputLayoutChargeForSmsSent.setEnabled(false);
        editTextChargeForSmsSent.setEnabled(false);
        textInputLayoutBillNumberOfApiCalls.setEnabled(false);
        editTextBillNumberOfApiCalls.setEnabled(false);
        textInputLayoutBillSizeOfApiCalls.setEnabled(false);
        editTextBillSizeOfApiCalls.setEnabled(false);
        textInputLayoutBillDateOfExpiry.setEnabled(false);
        editTextBillDateOfExpiry.setEnabled(false);
        textInputLayoutBillDateOfGraceExpiry.setEnabled(false);
        editTextBillDateOfGraceExpiry.setEnabled(false);
        textInputLayoutTotalBillPreTax.setEnabled(false);
        editTextTotalBillPreTax.setEnabled(false);
        textInputLayoutBillTaxRate.setEnabled(false);
        editTextBillTaxRate.setEnabled(false);
        textInputLayoutBillTaxTitle.setEnabled(false);
        editTextBillTaxTitle.setEnabled(false);
        textInputLayoutBillTaxedAmount.setEnabled(false);
        editTextBillTaxedAmount.setEnabled(false);
        textInputLayoutTotalBillPostTax.setEnabled(false);
        editTextTotalBillPostTax.setEnabled(false);
        textInputLayoutNumberOfPlanDaysLeft.setEnabled(false);
        editTextNumberOfPlanDaysLeft.setEnabled(false);

        /*Total*/
        textInputLayoutTotalNumberOfSmsSent.setEnabled(false);
        editTextTotalNumberOfSmsSent.setEnabled(false);
        textInputLayoutTotalNumberOfFirebaseMessages.setEnabled(false);
        editTextTotalNumberOfFirebaseMessages.setEnabled(false);
        textInputLayoutTotalSizeOfFirebaseStorage.setEnabled(false);
        editTextTotalSizeOfFirebaseStorage.setEnabled(false);
        textInputLayoutTotalNumberOfApiCalls.setEnabled(false);
        editTextTotalNumberOfApiCalls.setEnabled(false);
        textInputLayoutTotalSizeOfApiCalls.setEnabled(false);
        editTextTotalSizeOfApiCalls.setEnabled(false);
        textInputLayoutTotalBilledAmount.setEnabled(false);
        editTextTotalBilledAmount.setEnabled(false);
        textInputLayoutTotalPaidAmount.setEnabled(false);
        editTextTotalPaidAmount.setEnabled(false);
        textInputLayoutTotalTaxedAmount.setEnabled(false);
        editTextTotalTaxedAmount.setEnabled(false);

        textViewActivityTitle.setText(activityTitle);
        if(activityTitle.length() > 30){
            textViewActivityTitle.setTextSize(TypedValue.COMPLEX_UNIT_PX, getResources().getDimension(R.dimen.list_item_title_text_size));
        }

        NumberFormat indiaFormat = NumberFormat.getCurrencyInstance(new Locale("en", "in"));

        if (!reasonForDeactivation.equalsIgnoreCase("")) {
            editTextReasonForDeactivation.setText(reasonForDeactivation);
        }

        if (!prePaidNumberOfStudents.equalsIgnoreCase("")) {
            editTextPrePaidNumberOfStudents.setText(prePaidNumberOfStudents);
        }

        if(schoolIsActive > 0){
            checkBoxIsActive.setChecked(true);
            AnimationHelper.collapse(linearLayoutIsActive);
        }else{
            checkBoxIsActive.setChecked(false);
            AnimationHelper.expand(linearLayoutIsActive);
        }

        if(hasPrivateServer > 0){
            checkBoxHasPrivateServer.setChecked(true);
            AnimationHelper.expand(linearLayoutPrivateServer);
        }else{
            checkBoxHasPrivateServer.setChecked(false);
            AnimationHelper.collapse(linearLayoutPrivateServer);
        }

        if (!privateServerIp.equalsIgnoreCase("")) {
            editTextIpAddress.setText(privateServerIp);
        }

        if (!privateServerUserName.equalsIgnoreCase("")) {
            editTextUserName.setText(privateServerUserName);
        }

        if (!privateServerPass.equalsIgnoreCase("")) {
            editTextPassword.setText(privateServerPass);
        }

        if (hasEmployeePerformanceReviews > 0) {
            AnimationHelper.expand(linearLayoutEmployeeReviews);
        } else {
            AnimationHelper.collapse(linearLayoutEmployeeReviews);
        }

        if (employeeReviewInterval > 0) {
            editTextEmployeeReviewInterval.setText(String.valueOf(employeeReviewInterval));
        }

        if(hasAlumniManagement > 0){
            checkBoxHasAlumniManagement.setChecked(true);
        }else{
            checkBoxHasAlumniManagement.setChecked(false);
        }

        if(hasChatService > 0){
            checkBoxHasChatService.setChecked(true);
        }else{
            checkBoxHasChatService.setChecked(false);
        }

        if(hasContactsService > 0){
            checkBoxHasContactsService.setChecked(true);
        }else{
            checkBoxHasContactsService.setChecked(false);
        }

        if(hasNewsService > 0){
            checkBoxHasNewsService.setChecked(true);
        }else{
            checkBoxHasNewsService.setChecked(false);
        }

        if(hasSchoolBusService > 0){
            checkBoxHasSchoolBusService.setChecked(true);
        }else{
            checkBoxHasSchoolBusService.setChecked(false);
        }

        if(autoConfirmEmployeeLocationAttendance > 0){
            checkBoxAutoConfirmEmployeeLocationAttendance.setChecked(true);
        }else{
            checkBoxAutoConfirmEmployeeLocationAttendance.setChecked(false);
        }

        if(autoConfirmStudentLocationAttendance > 0){
            checkBoxAutoConfirmStudentLocationAttendance.setChecked(true);
        }else{
            checkBoxAutoConfirmStudentLocationAttendance.setChecked(false);
        }

        if(trackEmployeeLocationDuringWorkingHours > 0){
            checkBoxTrackEmployeeLocationDuringWorkingHours.setChecked(true);
        }else{
            checkBoxTrackEmployeeLocationDuringWorkingHours.setChecked(false);
        }

        if(hasEmployeePerformanceReviews > 0){
            checkBoxHasEmployeePerformanceReviews.setChecked(true);
        }else{
            checkBoxHasEmployeePerformanceReviews.setChecked(false);
        }

        if(employeeReviewShow > 0){
            checkBoxEmployeeReviewShow.setChecked(true);
        }else{
            checkBoxEmployeeReviewShow.setChecked(false);
        }

        if(employeeReviewShowScores > 0){
            checkBoxEmployeeReviewShowScores.setChecked(true);
        }else{
            checkBoxEmployeeReviewShowScores.setChecked(false);
        }

        if (!schoolDoctorName.equalsIgnoreCase("")) {
            editTextSchoolDoctorName.setText(schoolDoctorName);
        }

        if (!schoolDoctorPhoneNumber.equalsIgnoreCase("")) {
            editTextSchoolDoctorPhoneNumber.setText(schoolDoctorPhoneNumber);
        }

        if (!exStudentProofTitle.equalsIgnoreCase("")) {
            editTextExStudentProofTitle.setText(exStudentProofTitle);
        }

        if (!exStudentProofDescription.equalsIgnoreCase("")) {
            editTextExStudentProofDescription.setText(exStudentProofDescription);
        }

        if (!upiId.equalsIgnoreCase("")) {
            editTextUPIId.setText(upiId);
        }

        if (!gstin.equalsIgnoreCase("")) {
            editTextGSTIN.setText(gstin);
        }

        if (!workingHoursStartTime.equalsIgnoreCase("")) {
            editTextSchoolStartTime.setText(workingHoursStartTime);
        }

        if (!workingHoursEndTime.equalsIgnoreCase("")) {
            editTextSchoolEndTime.setText(workingHoursEndTime);
        }

        if (!numberOfWorkingHours.equalsIgnoreCase("")) {
            editTextTotalNumberOfWorkingHours.setText(numberOfWorkingHours);
        }


        if (!mainSchoolAdminFirstName.equalsIgnoreCase("")) {
            editTextFirstName.setText(mainSchoolAdminFirstName);
        }

        if (!mainSchoolAdminMiddleName.equalsIgnoreCase("")) {
            editTextMiddleName.setText(mainSchoolAdminMiddleName);
        }

        if (!mainSchoolAdminLastName.equalsIgnoreCase("")) {
            editTextLastName.setText(mainSchoolAdminLastName);
        }

        if (!mainSchoolAdminAbb.equalsIgnoreCase("")) {
            editTextAbb.setText(mainSchoolAdminAbb);
        }

        if (!mainSchoolAdminJobTitle.equalsIgnoreCase("")) {
            editTextJobTitle.setText(mainSchoolAdminJobTitle);
        }

        if (!mainSchoolAdminEmail.equalsIgnoreCase("")) {
            editTextEmailAddress.setText(mainSchoolAdminEmail);
        }

        if (!mainSchoolAdminPhoneNumber.equalsIgnoreCase("")) {
            editTextPhoneNumber.setText(mainSchoolAdminPhoneNumber);
        }

        if (!mainSchoolAdminLocalAddress.equalsIgnoreCase("")) {
            editTextLocalAddress.setText(mainSchoolAdminLocalAddress);
        }

        if (!schoolAdminDateOfBirth.equalsIgnoreCase("")) {
            editTextDateOfBirth.setText(schoolAdminDateOfBirth);
        }

        if (!referenceContactName.equalsIgnoreCase("")) {
            editTextContactName.setText(referenceContactName);
        }

        if (!referenceContactPhoneNumber.equalsIgnoreCase("")) {
            editTextContactPhoneNumber.setText(referenceContactPhoneNumber);
        }

        if (!referenceContactEmail.equalsIgnoreCase("")) {
            editTextContactEmailAddress.setText(referenceContactEmail);
        }


        if (!billTitle.equalsIgnoreCase("")) {
            editTextBillTitle.setText(billTitle);
        }

        if (!billNumberOfGraceDaysLeft.equalsIgnoreCase("")) {
            editTextNumberOfGraceDaysLeft.setText(billNumberOfGraceDaysLeft);
        }

        if (!billNumberOfActiveStudents.equalsIgnoreCase("")) {
            editTextBillNumberOfActiveStudents.setText(billNumberOfActiveStudents);
        }

        if (!billChargePerActiveStudent.equalsIgnoreCase("")) {
            editTextChargePerActiveStudent.setText(billChargePerActiveStudent);
        }

        if (!billChargeForActiveStudents.equalsIgnoreCase("")) {
            editTextChargeForActiveStudent.setText(indiaFormat.format(Double.parseDouble(billChargeForActiveStudents)).replaceAll("\\.00", "") + " ₹");
        }

        if (!billNumberOfSmsSent.equalsIgnoreCase("")) {
            editTextBillNumberOfSmsSent.setText(billNumberOfSmsSent);
        }

        if (!billChargePerSmsSent.equalsIgnoreCase("")) {
            editTextChargePerSmsSent.setText(indiaFormat.format(Double.parseDouble(billChargePerSmsSent)).replaceAll("\\.00", "") + " ₹");
        }

        if (!billChargeForSmsSent.equalsIgnoreCase("")) {
            editTextChargeForSmsSent.setText(indiaFormat.format(Double.parseDouble(billChargeForSmsSent)).replaceAll("\\.00", "") + " ₹");
        }

        if (!billNumberOfApiCalls.equalsIgnoreCase("")) {
            editTextBillNumberOfApiCalls.setText(billNumberOfApiCalls);
        }

        if (!billTotalSizeOfApiCalls.equalsIgnoreCase("")) {
            editTextBillSizeOfApiCalls.setText(billTotalSizeOfApiCalls);
        }

        if (!dateOfExpiry.equalsIgnoreCase("")) {
            editTextBillDateOfExpiry.setText(dateOfExpiry);
        }

        if (!dateOfGraceExpiry.equalsIgnoreCase("")) {
            editTextBillDateOfGraceExpiry.setText(dateOfGraceExpiry);
        }

        if (!billTotalBillPreTax.equalsIgnoreCase("")) {
            editTextTotalBillPreTax.setText(indiaFormat.format(Double.parseDouble(billTotalBillPreTax)).replaceAll("\\.00", "") + " ₹");
        }

        if (!billTaxRate.equalsIgnoreCase("")) {
            editTextBillTaxRate.setText(billTaxRate + " %");
        }

        if (!billTaxTitle.equalsIgnoreCase("")) {
            editTextBillTaxTitle.setText(billTaxTitle);
        }

        if (!billTaxedAmount.equalsIgnoreCase("")) {
            editTextBillTaxedAmount.setText(indiaFormat.format(Double.parseDouble(billTaxedAmount)).replaceAll("\\.00", "") + " ₹");
        }

        if (!billTotalBillPostTax.equalsIgnoreCase("")) {
            editTextTotalBillPostTax.setText(indiaFormat.format(Double.parseDouble(billTotalBillPostTax)).replaceAll("\\.00", "") + " ₹");
        }

        if (!clientNumberOfPlanDaysLeft.equalsIgnoreCase("")) {
            editTextNumberOfPlanDaysLeft.setText(clientNumberOfPlanDaysLeft);
        }


        if (!clientTotalNumberOfSmsSent.equalsIgnoreCase("")) {
            editTextTotalNumberOfSmsSent.setText(clientTotalNumberOfSmsSent);
        }

        if (!clientTotalNumberOfFirebaseNotificationsSent.equalsIgnoreCase("")) {
            editTextTotalNumberOfFirebaseMessages.setText(clientTotalNumberOfFirebaseNotificationsSent);
        }

        if (!clientTotalSizeOfFirebaseStorage.equalsIgnoreCase("")) {
            editTextTotalSizeOfFirebaseStorage.setText(clientTotalSizeOfFirebaseStorage);
        }

        if (!clientTotalNumberOfApiCalls.equalsIgnoreCase("")) {
            editTextTotalNumberOfApiCalls.setText(clientTotalNumberOfApiCalls);
        }

        if (!clientTotalSizeOfApiCalls.equalsIgnoreCase("")) {
            editTextTotalSizeOfApiCalls.setText(clientTotalSizeOfApiCalls);
        }

        if (!clientTotalBilledAmount.equalsIgnoreCase("")) {
            editTextTotalBilledAmount.setText(indiaFormat.format(Double.parseDouble(clientTotalBilledAmount)).replaceAll("\\.00", "") + " ₹");
        }

        if (!clientTotalPaidAmount.equalsIgnoreCase("")) {
            editTextTotalPaidAmount.setText(indiaFormat.format(Double.parseDouble(clientTotalPaidAmount)).replaceAll("\\.00", "") + " ₹");
        }

        if (!clientTotalTaxedAmount.equalsIgnoreCase("")) {
            editTextTotalTaxedAmount.setText(indiaFormat.format(Double.parseDouble(clientTotalTaxedAmount)).replaceAll("\\.00", "") + " ₹");
        }

        if (mainSchoolAdminHasImage > 0) {
            checkBoxSchoolAdminHasImage.setChecked(true);
        } else {
            checkBoxSchoolAdminHasImage.setChecked(false);
        }

        if (guestSchoolSelected) {
            AnimationHelper.expand(linearLayoutMainGuestSchool);
            buttonSelectGuestSchool.setText("Change guest school");
        } else {
            AnimationHelper.collapse(linearLayoutMainGuestSchool);
        }

        if (subscriptionPlanSelected) {
            AnimationHelper.expand(linearLayoutMainPlan);
            buttonSelectPlan.setText("Change subscription plan");
        } else {
            AnimationHelper.collapse(linearLayoutMainPlan);
        }

        if (handlerSelected) {
            AnimationHelper.expand(linearLayoutMainHandlerMain);
            buttonSelectHandlerMain.setText("Change account handler");
        } else {
            AnimationHelper.collapse(linearLayoutMainHandlerMain);
        }

        /*Circle Image Code*/
        if (guestSchoolHasImage > 0) {
            relativeLayoutOuterCircleImageViewGuestSchool.setVisibility(VISIBLE);
            circleImageViewPicGuestSchool.setVisibility(VISIBLE);

            relativeLayoutInnerTextViewGuestSchool.setVisibility(View.GONE);
            textViewAbbGuestSchool.setVisibility(View.GONE);
            
            if (guestSchoolImageLink != null) {
                if (guestSchoolImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(guestSchoolImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicGuestSchool);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(guestSchoolImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicGuestSchool);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewPicGuestSchool.getContext()).clear(
                        circleImageViewPicGuestSchool.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewPicGuestSchool.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewPicGuestSchool.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewPicGuestSchool.setBorderWidth(CIRCLE_STROKE_MEDIUM);
        } else {
            relativeLayoutOuterCircleImageViewGuestSchool.setVisibility(View.GONE);
            circleImageViewPicGuestSchool.setVisibility(View.GONE);

            relativeLayoutInnerTextViewGuestSchool.setVisibility(VISIBLE);
            textViewAbbGuestSchool.setVisibility(VISIBLE);

            textViewAbbGuestSchool.setText(guestSchoolAbb);
            textViewAbbGuestSchool.setTypeface(mTypefaceHeading);
            textViewAbbGuestSchool.setTextColor(ContextCompat.getColor(textViewAbbGuestSchool.getContext(), R.color.ColorWhite));
            relativeLayoutInnerTextViewGuestSchool.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewGuestSchool.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            textViewAbbGuestSchool.setBackground(ContextCompat.getDrawable(textViewAbbGuestSchool.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        if (manageSubscriptionPlanHasImage > 0) {
            relativeLayoutOuterCircleImageViewPlan.setVisibility(VISIBLE);
            circleImageViewPicPlan.setVisibility(VISIBLE);

            relativeLayoutInnerTextViewPlan.setVisibility(View.GONE);
            textViewAbbPlan.setVisibility(View.GONE);

            if (manageSubscriptionPlanImageLink != null) {
                if (manageSubscriptionPlanImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(manageSubscriptionPlanImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicPlan);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(manageSubscriptionPlanImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicPlan);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewPicPlan.getContext()).clear(
                        circleImageViewPicPlan.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewPicPlan.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewPicPlan.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewPicPlan.setBorderWidth(CIRCLE_STROKE_MEDIUM);
        } else {
            relativeLayoutOuterCircleImageViewPlan.setVisibility(View.GONE);
            circleImageViewPicPlan.setVisibility(View.GONE);

            relativeLayoutInnerTextViewPlan.setVisibility(VISIBLE);
            textViewAbbPlan.setVisibility(VISIBLE);

            textViewAbbPlan.setText(manageSubscriptionPlanAbb);
            textViewAbbPlan.setTypeface(mTypefaceHeading);
            textViewAbbPlan.setTextColor(ContextCompat.getColor(textViewAbbPlan.getContext(), R.color.ColorWhite));
            relativeLayoutInnerTextViewPlan.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewPlan.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            textViewAbbPlan.setBackground(ContextCompat.getDrawable(textViewAbbPlan.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        if (handlerMainHasImage > 0) {
            relativeLayoutOuterCircleImageViewHandlerMain.setVisibility(VISIBLE);
            circleImageViewPicHandlerMain.setVisibility(VISIBLE);

            relativeLayoutInnerTextViewHandlerMain.setVisibility(View.GONE);
            textViewAbbHandlerMain.setVisibility(View.GONE);

            if (handlerMainImageLink != null) {
                if (handlerMainImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(handlerMainImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicHandlerMain);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(handlerMainImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicHandlerMain);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewPicHandlerMain.getContext()).clear(
                        circleImageViewPicHandlerMain.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewPicHandlerMain.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewPicHandlerMain.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewPicHandlerMain.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        } else {
            relativeLayoutOuterCircleImageViewHandlerMain.setVisibility(View.GONE);
            circleImageViewPicHandlerMain.setVisibility(View.GONE);

            relativeLayoutInnerTextViewHandlerMain.setVisibility(VISIBLE);
            textViewAbbHandlerMain.setVisibility(VISIBLE);

            textViewAbbHandlerMain.setText(handlerMainAbb);
            textViewAbbHandlerMain.setTypeface(mTypefaceHeading);
            textViewAbbHandlerMain.setTextColor(ContextCompat.getColor(textViewAbbHandlerMain.getContext(), R.color.ColorWhite));
            relativeLayoutInnerTextViewHandlerMain.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewHandlerMain.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            textViewAbbHandlerMain.setBackground(ContextCompat.getDrawable(textViewAbbHandlerMain.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }
        
        if (streamHasImage > 0) {
            relativeLayoutOuterCircleImageViewStream.setVisibility(VISIBLE);
            circleImageViewPicStream.setVisibility(VISIBLE);

            relativeLayoutInnerTextViewStream.setVisibility(View.GONE);
            textViewAbbStream.setVisibility(View.GONE);

            if (streamImageLink != null) {
                if (streamImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(streamImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicStream);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(streamImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicStream);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewPicStream.getContext()).clear(
                        circleImageViewPicStream.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewPicStream.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewPicStream.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewPicStream.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        } else {
            relativeLayoutOuterCircleImageViewStream.setVisibility(View.GONE);
            circleImageViewPicStream.setVisibility(View.GONE);

            relativeLayoutInnerTextViewStream.setVisibility(VISIBLE);
            textViewAbbStream.setVisibility(VISIBLE);

            textViewAbbStream.setText(streamAbb);
            textViewAbbStream.setTypeface(mTypefaceHeading);
            textViewAbbStream.setTextColor(ContextCompat.getColor(textViewAbbStream.getContext(), R.color.ColorWhite));
            relativeLayoutInnerTextViewStream.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewStream.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            textViewAbbStream.setBackground(ContextCompat.getDrawable(textViewAbbStream.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        if (mainSchoolAdminHasImage > 0) {
            relativeLayoutOuterCircleImageViewSchoolAdminMain.setVisibility(VISIBLE);
            circleImageViewPicSchoolAdminMain.setVisibility(VISIBLE);

            relativeLayoutInnerTextViewSchoolAdminMain.setVisibility(View.GONE);
            textViewAbbSchoolAdminMain.setVisibility(View.GONE);

            if (mainSchoolAdminImageLink != null) {
                if (mainSchoolAdminImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(mainSchoolAdminImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicSchoolAdminMain);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(mainSchoolAdminImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicSchoolAdminMain);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewPicSchoolAdminMain.getContext()).clear(
                        circleImageViewPicSchoolAdminMain.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewPicSchoolAdminMain.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewPicSchoolAdminMain.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewPicSchoolAdminMain.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        } else {
            relativeLayoutOuterCircleImageViewSchoolAdminMain.setVisibility(View.GONE);
            circleImageViewPicSchoolAdminMain.setVisibility(View.GONE);

            relativeLayoutInnerTextViewSchoolAdminMain.setVisibility(VISIBLE);
            textViewAbbSchoolAdminMain.setVisibility(VISIBLE);

            textViewAbbSchoolAdminMain.setText(mainSchoolAdminAbb);
            textViewAbbSchoolAdminMain.setTypeface(mTypefaceHeading);
            textViewAbbSchoolAdminMain.setTextColor(ContextCompat.getColor(textViewAbbSchoolAdminMain.getContext(), R.color.ColorWhite));
            relativeLayoutInnerTextViewSchoolAdminMain.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewSchoolAdminMain.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            textViewAbbSchoolAdminMain.setBackground(ContextCompat.getDrawable(textViewAbbSchoolAdminMain.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        if (schoolHasImage > 0) {
            relativeLayoutOuterCircleImageViewPrimeSchool.setVisibility(VISIBLE);
            circleImageViewPicPrimeSchool.setVisibility(VISIBLE);

            relativeLayoutInnerTextViewPrimeSchool.setVisibility(View.GONE);
            textViewAbbPrimeSchool.setVisibility(View.GONE);

            if (schoolImageLink != null) {
                if (schoolImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(schoolImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicPrimeSchool);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(schoolImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicPrimeSchool);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(circleImageViewPicPrimeSchool.getContext()).clear(
                        circleImageViewPicPrimeSchool.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewPicPrimeSchool.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewPicPrimeSchool.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewPicPrimeSchool.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        } else {
            relativeLayoutOuterCircleImageViewPrimeSchool.setVisibility(View.GONE);
            circleImageViewPicPrimeSchool.setVisibility(View.GONE);

            relativeLayoutInnerTextViewPrimeSchool.setVisibility(VISIBLE);
            textViewAbbPrimeSchool.setVisibility(VISIBLE);

            textViewAbbPrimeSchool.setText(schoolAbb);
            textViewAbbPrimeSchool.setTypeface(mTypefaceHeading);
            textViewAbbPrimeSchool.setTextColor(ContextCompat.getColor(textViewAbbPrimeSchool.getContext(), R.color.ColorWhite));
            relativeLayoutInnerTextViewPrimeSchool.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewPrimeSchool.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            textViewAbbPrimeSchool.setBackground(ContextCompat.getDrawable(textViewAbbPrimeSchool.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        if (createdByMainHasImage > 0) {
            relativeLayoutOuterCircleImageViewCreatedBy.setVisibility(VISIBLE);
            circleImageViewPicCreatedBy.setVisibility(VISIBLE);

            relativeLayoutInnerTextViewCreatedBy.setVisibility(View.GONE);
            textViewAbbCreatedBy.setVisibility(View.GONE);

            if (createdByMainImageLink != null) {
                if (createdByMainImageLink.endsWith("gif")) {
                    Glide.with(this)
                            .load(createdByMainImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicCreatedBy);
                } else {
                    Glide.with(this)
                            .asBitmap()
                            .load(createdByMainImageLink)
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
            circleImageViewPicCreatedBy.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary("Main")));
            circleImageViewPicCreatedBy.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        } else {
            relativeLayoutOuterCircleImageViewCreatedBy.setVisibility(View.GONE);
            circleImageViewPicCreatedBy.setVisibility(View.GONE);

            relativeLayoutInnerTextViewCreatedBy.setVisibility(VISIBLE);
            textViewAbbCreatedBy.setVisibility(VISIBLE);

            textViewAbbCreatedBy.setText(createdByMainAbb);
            textViewAbbCreatedBy.setTypeface(mTypefaceHeading);
            textViewAbbCreatedBy.setTextColor(ContextCompat.getColor(textViewAbbCreatedBy.getContext(), R.color.ColorWhite));
            relativeLayoutInnerTextViewCreatedBy.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewCreatedBy.getContext(),
                    CircleProvider.ColorDark("Main")));
            textViewAbbCreatedBy.setBackground(ContextCompat.getDrawable(textViewAbbCreatedBy.getContext(),
                    CircleProvider.ColorPrimary("Main")));
        }

        textViewGuestSchoolTitle.setText(guestSchoolTitle);
        textViewGuestSchoolDescription.setText(guestSchoolDescription);
        textViewGuestSchoolTag.setText("Guest school - ");

        textViewCreatedByName.setText(createdByMainName);
        textViewCreatedByName.setTextColor(ContextCompat.getColor(textViewAbbCreatedBy.getContext(), ColorProvider.ColorPrimary("Main")));

        textViewCreatedByDate.setText("Email - "+createdByMainEmail+"\n"+"Phone - "+createdByMainPhoneNumber);
        textViewCreatedByDate.setTextColor(ContextCompat.getColor(textViewCreatedByDateTag.getContext(), ColorProvider.ColorPrimaryText()));

        textViewCreatedByDateTag.setText(dateCreated);
        textViewCreatedByDateTag.setTextColor(ContextCompat.getColor(textViewCreatedByDateTag.getContext(), ColorProvider.ColorSecondaryText()));

        textViewPlanTitle.setText(manageSubscriptionPlanTitle);
        textViewPlanDescription.setText(manageSubscriptionPlanDescription);
        textViewPlanTag.setText("Subscription plan - ");

        textViewWorkingHoursTitle.setText("Working hours - ");

        textViewHandlerMainTitle.setText(handlerMainName);
        textViewHandlerMainJobTitle.setText(handlerMainJobTitle);
        textViewHandlerMainTag.setText("Account handler - ");

        textViewStreamTitle.setText(streamTitle);
        textViewStreamTag.setText("Stream - ");

        textViewRunningBillTitle.setText("Running bill - ");
        textViewTotalTitle.setText("Usage overview - ");


        int totalNumberOfUsers = (int) Math.round(totalNumberOfStudents + totalNumberOfGuardians + totalNumberOfTeachers + totalNumberOfExStudents +
                totalNumberOfStaff + totalNumberOfPrincipals + totalNumberOfSchoolAdmins + totalNumberOfTrustees);
        textViewTotalNumberOfUsersTitle.setText("Number of users - ");
        textViewTotalUsersNumber.setText(String.valueOf(totalNumberOfUsers));

        textViewNumberOfTotalStudentsTag.setText("Students - ");
        textViewNumberOfTotalStudents.setText(String.valueOf((int) Math.round(totalNumberOfStudents)));

        textViewNumberOfTotalGuardiansTag.setText("Guardians - ");
        textViewNumberOfTotalGuardians.setText(String.valueOf((int) Math.round(totalNumberOfGuardians)));

        textViewNumberOfTotalTeachersTag.setText("Teachers - ");
        textViewNumberOfTotalTeachers.setText(String.valueOf((int) Math.round(totalNumberOfTeachers)));

        textViewNumberOfTotalExStudentsTag.setText("Ex-Students - ");
        textViewNumberOfTotalExStudents.setText(String.valueOf((int) Math.round(totalNumberOfExStudents)));

        textViewNumberOfTotalStaffTag.setText("Staff - ");
        textViewNumberOfTotalStaff.setText(String.valueOf((int) Math.round(totalNumberOfStaff)));

        textViewNumberOfTotalPrincipalsTag.setText("Principals - ");
        textViewNumberOfTotalPrincipals.setText(String.valueOf((int) Math.round(totalNumberOfPrincipals)));

        textViewNumberOfTotalSchoolAdminsTag.setText("School admins - ");
        textViewNumberOfTotalSchoolAdmins.setText(String.valueOf((int) Math.round(totalNumberOfSchoolAdmins)));

        textViewNumberOfTotalTrusteesTag.setText("Trustees - ");
        textViewNumberOfTotalTrustees.setText(String.valueOf((int) Math.round(totalNumberOfTrustees)));


        int totalNumberOfAppActivatedUsers = (int) Math.round(totalNumberOfAppActivatedStudents + totalNumberOfAppActivatedGuardians
                + totalNumberOfAppActivatedTeachers + totalNumberOfAppActivatedExStudents +
                totalNumberOfAppActivatedStaff + totalNumberOfAppActivatedPrincipals + totalNumberOfAppActivatedSchoolAdmins
                + totalNumberOfAppActivatedTrustees);
        textViewTotalNumberOfAppActivatedUsersTitle.setText("App activate users - ");
        textViewTotalAppActivatedUsersNumber.setText(String.valueOf(totalNumberOfAppActivatedUsers));

        textViewNumberOfAppActivatedTotalStudentsTag.setText("Students - ");
        textViewNumberOfAppActivatedTotalStudents.setText(String.valueOf((int) Math.round(totalNumberOfAppActivatedStudents)));

        textViewNumberOfAppActivatedTotalGuardiansTag.setText("Guardians - ");
        textViewNumberOfAppActivatedTotalGuardians.setText(String.valueOf((int) Math.round(totalNumberOfAppActivatedGuardians)));

        textViewNumberOfAppActivatedTotalTeachersTag.setText("Teachers - ");
        textViewNumberOfAppActivatedTotalTeachers.setText(String.valueOf((int) Math.round(totalNumberOfAppActivatedTeachers)));

        textViewNumberOfAppActivatedTotalExStudentsTag.setText("Ex-Students - ");
        textViewNumberOfAppActivatedTotalExStudents.setText(String.valueOf((int) Math.round(totalNumberOfAppActivatedExStudents)));

        textViewNumberOfAppActivatedTotalStaffTag.setText("Staff - ");
        textViewNumberOfAppActivatedTotalStaff.setText(String.valueOf((int) Math.round(totalNumberOfAppActivatedStaff)));

        textViewNumberOfAppActivatedTotalPrincipalsTag.setText("Principals - ");
        textViewNumberOfAppActivatedTotalPrincipals.setText(String.valueOf((int) Math.round(totalNumberOfAppActivatedPrincipals)));

        textViewNumberOfAppActivatedTotalSchoolAdminsTag.setText("School admins - ");
        textViewNumberOfAppActivatedTotalSchoolAdmins.setText(String.valueOf((int) Math.round(totalNumberOfAppActivatedSchoolAdmins)));

        textViewNumberOfAppActivatedTotalTrusteesTag.setText("Trustees - ");
        textViewNumberOfAppActivatedTotalTrustees.setText(String.valueOf((int) Math.round(totalNumberOfAppActivatedTrustees)));


        int totalNumberOfOnlineUsers = (int) Math.round(totalNumberOfOnlineStudents + totalNumberOfOnlineGuardians + totalNumberOfOnlineTeachers
                + totalNumberOfOnlineExStudents + totalNumberOfOnlineStaff + totalNumberOfOnlinePrincipals
                + totalNumberOfOnlineSchoolAdmins + totalNumberOfOnlineTrustees);
        textViewTotalNumberOfOnlineUsersTitle.setText("Online users - ");
        textViewTotalOnlineUsersNumber.setText(String.valueOf(totalNumberOfOnlineUsers));

        textViewNumberOfOnlineTotalStudentsTag.setText("Students - ");
        textViewNumberOfOnlineTotalStudents.setText(String.valueOf((int) Math.round(totalNumberOfOnlineStudents)));

        textViewNumberOfOnlineTotalGuardiansTag.setText("Guardians - ");
        textViewNumberOfOnlineTotalGuardians.setText(String.valueOf((int) Math.round(totalNumberOfOnlineGuardians)));

        textViewNumberOfOnlineTotalTeachersTag.setText("Teachers - ");
        textViewNumberOfOnlineTotalTeachers.setText(String.valueOf((int) Math.round(totalNumberOfOnlineTeachers)));

        textViewNumberOfOnlineTotalExStudentsTag.setText("Ex-Students - ");
        textViewNumberOfOnlineTotalExStudents.setText(String.valueOf((int) Math.round(totalNumberOfOnlineExStudents)));

        textViewNumberOfOnlineTotalStaffTag.setText("Staff - ");
        textViewNumberOfOnlineTotalStaff.setText(String.valueOf((int) Math.round(totalNumberOfOnlineStaff)));

        textViewNumberOfOnlineTotalPrincipalsTag.setText("Principals - ");
        textViewNumberOfOnlineTotalPrincipals.setText(String.valueOf((int) Math.round(totalNumberOfOnlinePrincipals)));

        textViewNumberOfOnlineTotalSchoolAdminsTag.setText("School admins - ");
        textViewNumberOfOnlineTotalSchoolAdmins.setText(String.valueOf((int) Math.round(totalNumberOfOnlineSchoolAdmins)));

        textViewNumberOfOnlineTotalTrusteesTag.setText("Trustees - ");
        textViewNumberOfOnlineTotalTrustees.setText(String.valueOf((int) Math.round(totalNumberOfOnlineTrustees)));


        int totalNumberOfSmsActivatedUsers = (int) Math.round(totalNumberOfSmsActivatedStudents + totalNumberOfSmsActivatedGuardians
                + totalNumberOfSmsActivatedTeachers + totalNumberOfSmsActivatedExStudents +
                totalNumberOfSmsActivatedStaff + totalNumberOfSmsActivatedPrincipals + totalNumberOfSmsActivatedSchoolAdmins + totalNumberOfSmsActivatedTrustees);
        textViewTotalNumberOfSmsActivatedUsersTitle.setText("Sms activated users - ");
        textViewTotalSmsActivatedUsersNumber.setText(String.valueOf(totalNumberOfSmsActivatedUsers));

        textViewNumberOfSmsActivatedTotalStudentsTag.setText("Students - ");
        textViewNumberOfSmsActivatedTotalStudents.setText(String.valueOf((int) Math.round(totalNumberOfSmsActivatedStudents)));

        textViewNumberOfSmsActivatedTotalGuardiansTag.setText("Guardians - ");
        textViewNumberOfSmsActivatedTotalGuardians.setText(String.valueOf((int) Math.round(totalNumberOfSmsActivatedGuardians)));

        textViewNumberOfSmsActivatedTotalTeachersTag.setText("Teachers - ");
        textViewNumberOfSmsActivatedTotalTeachers.setText(String.valueOf((int) Math.round(totalNumberOfSmsActivatedTeachers)));

        textViewNumberOfSmsActivatedTotalExStudentsTag.setText("Ex-Students - ");
        textViewNumberOfSmsActivatedTotalExStudents.setText(String.valueOf((int) Math.round(totalNumberOfSmsActivatedExStudents)));

        textViewNumberOfSmsActivatedTotalStaffTag.setText("Staff - ");
        textViewNumberOfSmsActivatedTotalStaff.setText(String.valueOf((int) Math.round(totalNumberOfSmsActivatedStaff)));

        textViewNumberOfSmsActivatedTotalPrincipalsTag.setText("Principals - ");
        textViewNumberOfSmsActivatedTotalPrincipals.setText(String.valueOf((int) Math.round(totalNumberOfSmsActivatedPrincipals)));

        textViewNumberOfSmsActivatedTotalSchoolAdminsTag.setText("School admins - ");
        textViewNumberOfSmsActivatedTotalSchoolAdmins.setText(String.valueOf((int) Math.round(totalNumberOfSmsActivatedSchoolAdmins)));

        textViewNumberOfSmsActivatedTotalTrusteesTag.setText("Trustees - ");
        textViewNumberOfSmsActivatedTotalTrustees.setText(String.valueOf((int) Math.round(totalNumberOfSmsActivatedTrustees)));


        textViewSchoolAdminMainTitle.setText(mainSchoolAdminName);
        textViewSchoolAdminMainTag.setText("Primary school admin account - ");

        textViewPrimeSchoolTitle.setText(schoolTitle);
        textViewPrimeSchoolTag.setText("Prime school - ");

        textViewCreatedByTitle.setText("Created by - ");

        fitChartTotalNumberOfUsers.setMinValue(0f);
        fitChartTotalNumberOfUsers.setMaxValue(100f);

        float totalNumberOfUsersPerStudents = (float) ((float) totalNumberOfStudents * 100) / (float) totalNumberOfUsers;
        float totalNumberOfUsersPerGuardians = (float) ((float) totalNumberOfGuardians * 100) / (float) totalNumberOfUsers;
        float totalNumberOfUsersPerTeachers = (float) ((float) totalNumberOfTeachers * 100) / (float) totalNumberOfUsers;
        float totalNumberOfUsersPerExStudents = (float) ((float) totalNumberOfExStudents * 100) / (float) totalNumberOfUsers;
        float totalNumberOfUsersPerStaff = (float) ((float) totalNumberOfStaff * 100) / (float) totalNumberOfUsers;
        float totalNumberOfUsersPerPrincipals = (float) ((float) totalNumberOfPrincipals * 100) / (float) totalNumberOfUsers;
        float totalNumberOfUsersPerSchoolAdmins = (float) ((float) totalNumberOfSchoolAdmins * 100) / (float) totalNumberOfUsers;
        float totalNumberOfUsersPerTrustees = (float) ((float) totalNumberOfTrustees * 100) / (float) totalNumberOfUsers;

        Collection<FitChartValue> valueTotalNumberOfUsers = new ArrayList<>();
        valueTotalNumberOfUsers.add(new FitChartValue(totalNumberOfUsersPerStudents, ContextCompat.getColor(context, R.color.StudentMaleColorPrimary)));
        valueTotalNumberOfUsers.add(new FitChartValue(totalNumberOfUsersPerGuardians, ContextCompat.getColor(context, R.color.GuardianColorPrimary)));
        valueTotalNumberOfUsers.add(new FitChartValue(totalNumberOfUsersPerTeachers, ContextCompat.getColor(context, R.color.TeacherColorPrimary)));
        valueTotalNumberOfUsers.add(new FitChartValue(totalNumberOfUsersPerExStudents, ContextCompat.getColor(context, R.color.ExStudentMaleColorPrimary)));
        valueTotalNumberOfUsers.add(new FitChartValue(totalNumberOfUsersPerStaff, ContextCompat.getColor(context, R.color.StaffColorPrimary)));
        valueTotalNumberOfUsers.add(new FitChartValue(totalNumberOfUsersPerPrincipals, ContextCompat.getColor(context, R.color.PrincipalColorPrimary)));
        valueTotalNumberOfUsers.add(new FitChartValue(totalNumberOfUsersPerSchoolAdmins, ContextCompat.getColor(context, R.color.SchoolAdminColorPrimary)));
        valueTotalNumberOfUsers.add(new FitChartValue(totalNumberOfUsersPerTrustees, ContextCompat.getColor(context, R.color.TrusteeColorPrimary)));
        fitChartTotalNumberOfUsers.setValues(valueTotalNumberOfUsers);


        fitChartTotalNumberOfAppActivatedUsers.setMinValue(0f);
        fitChartTotalNumberOfAppActivatedUsers.setMaxValue(100f);

        float totalNumberOfAppActivatedUsersPerStudents = (float) ((float) totalNumberOfAppActivatedStudents * 100) / (float) totalNumberOfAppActivatedUsers;
        float totalNumberOfAppActivatedUsersPerGuardians = (float) ((float) totalNumberOfAppActivatedGuardians * 100) / (float) totalNumberOfAppActivatedUsers;
        float totalNumberOfAppActivatedUsersPerTeachers = (float) ((float) totalNumberOfAppActivatedTeachers * 100) / (float) totalNumberOfAppActivatedUsers;
        float totalNumberOfAppActivatedUsersPerExStudents = (float) ((float) totalNumberOfAppActivatedExStudents * 100) / (float) totalNumberOfAppActivatedUsers;
        float totalNumberOfAppActivatedUsersPerStaff = (float) ((float) totalNumberOfAppActivatedStaff * 100) / (float) totalNumberOfAppActivatedUsers;
        float totalNumberOfAppActivatedUsersPerPrincipals = (float) ((float) totalNumberOfAppActivatedPrincipals * 100) / (float) totalNumberOfAppActivatedUsers;
        float totalNumberOfAppActivatedUsersPerSchoolAdmins = (float) ((float) totalNumberOfAppActivatedSchoolAdmins * 100) / (float) totalNumberOfAppActivatedUsers;
        float totalNumberOfAppActivatedUsersPerTrustees = (float) ((float) totalNumberOfAppActivatedTrustees * 100) / (float) totalNumberOfAppActivatedUsers;

        Collection<FitChartValue> valueTotalNumberOfAppActivatedUsers = new ArrayList<>();
        valueTotalNumberOfAppActivatedUsers.add(new FitChartValue(totalNumberOfAppActivatedUsersPerStudents, ContextCompat.getColor(context, R.color.StudentMaleColorPrimary)));
        valueTotalNumberOfAppActivatedUsers.add(new FitChartValue(totalNumberOfAppActivatedUsersPerGuardians, ContextCompat.getColor(context, R.color.GuardianColorPrimary)));
        valueTotalNumberOfAppActivatedUsers.add(new FitChartValue(totalNumberOfAppActivatedUsersPerTeachers, ContextCompat.getColor(context, R.color.TeacherColorPrimary)));
        valueTotalNumberOfAppActivatedUsers.add(new FitChartValue(totalNumberOfAppActivatedUsersPerExStudents, ContextCompat.getColor(context, R.color.ExStudentMaleColorPrimary)));
        valueTotalNumberOfAppActivatedUsers.add(new FitChartValue(totalNumberOfAppActivatedUsersPerStaff, ContextCompat.getColor(context, R.color.StaffColorPrimary)));
        valueTotalNumberOfAppActivatedUsers.add(new FitChartValue(totalNumberOfAppActivatedUsersPerPrincipals, ContextCompat.getColor(context, R.color.PrincipalColorPrimary)));
        valueTotalNumberOfAppActivatedUsers.add(new FitChartValue(totalNumberOfAppActivatedUsersPerSchoolAdmins, ContextCompat.getColor(context, R.color.SchoolAdminColorPrimary)));
        valueTotalNumberOfAppActivatedUsers.add(new FitChartValue(totalNumberOfAppActivatedUsersPerTrustees, ContextCompat.getColor(context, R.color.TrusteeColorPrimary)));
        fitChartTotalNumberOfAppActivatedUsers.setValues(valueTotalNumberOfAppActivatedUsers);


        fitChartTotalNumberOfOnlineUsers.setMinValue(0f);
        fitChartTotalNumberOfOnlineUsers.setMaxValue(100f);

        float totalNumberOfOnlineUsersPerStudents = (float) ((float) totalNumberOfOnlineStudents * 100) / (float) totalNumberOfOnlineUsers;
        float totalNumberOfOnlineUsersPerGuardians = (float) ((float) totalNumberOfOnlineGuardians * 100) / (float) totalNumberOfOnlineUsers;
        float totalNumberOfOnlineUsersPerTeachers = (float) ((float) totalNumberOfOnlineTeachers * 100) / (float) totalNumberOfOnlineUsers;
        float totalNumberOfOnlineUsersPerExStudents = (float) ((float) totalNumberOfOnlineExStudents * 100) / (float) totalNumberOfOnlineUsers;
        float totalNumberOfOnlineUsersPerStaff = (float) ((float) totalNumberOfOnlineStaff * 100) / (float) totalNumberOfOnlineUsers;
        float totalNumberOfOnlineUsersPerPrincipals = (float) ((float) totalNumberOfOnlinePrincipals * 100) / (float) totalNumberOfOnlineUsers;
        float totalNumberOfOnlineUsersPerSchoolAdmins = (float) ((float) totalNumberOfOnlineSchoolAdmins * 100) / (float) totalNumberOfOnlineUsers;
        float totalNumberOfOnlineUsersPerTrustees = (float) ((float) totalNumberOfOnlineTrustees * 100) / (float) totalNumberOfOnlineUsers;

        Collection<FitChartValue> valueTotalNumberOfOnlineUsers = new ArrayList<>();
        valueTotalNumberOfOnlineUsers.add(new FitChartValue(totalNumberOfOnlineUsersPerStudents, ContextCompat.getColor(context, R.color.StudentMaleColorPrimary)));
        valueTotalNumberOfOnlineUsers.add(new FitChartValue(totalNumberOfOnlineUsersPerGuardians, ContextCompat.getColor(context, R.color.GuardianColorPrimary)));
        valueTotalNumberOfOnlineUsers.add(new FitChartValue(totalNumberOfOnlineUsersPerTeachers, ContextCompat.getColor(context, R.color.TeacherColorPrimary)));
        valueTotalNumberOfOnlineUsers.add(new FitChartValue(totalNumberOfOnlineUsersPerExStudents, ContextCompat.getColor(context, R.color.ExStudentMaleColorPrimary)));
        valueTotalNumberOfOnlineUsers.add(new FitChartValue(totalNumberOfOnlineUsersPerStaff, ContextCompat.getColor(context, R.color.StaffColorPrimary)));
        valueTotalNumberOfOnlineUsers.add(new FitChartValue(totalNumberOfOnlineUsersPerPrincipals, ContextCompat.getColor(context, R.color.PrincipalColorPrimary)));
        valueTotalNumberOfOnlineUsers.add(new FitChartValue(totalNumberOfOnlineUsersPerSchoolAdmins, ContextCompat.getColor(context, R.color.SchoolAdminColorPrimary)));
        valueTotalNumberOfOnlineUsers.add(new FitChartValue(totalNumberOfOnlineUsersPerTrustees, ContextCompat.getColor(context, R.color.TrusteeColorPrimary)));
        fitChartTotalNumberOfOnlineUsers.setValues(valueTotalNumberOfOnlineUsers);


        fitChartTotalNumberOfSmsActivatedUsers.setMinValue(0f);
        fitChartTotalNumberOfSmsActivatedUsers.setMaxValue(100f);

        float totalNumberOfSmsActivatedUsersPerStudents = (float) ((float) totalNumberOfSmsActivatedStudents * 100) / (float) totalNumberOfSmsActivatedUsers;
        float totalNumberOfSmsActivatedUsersPerGuardians = (float) ((float) totalNumberOfSmsActivatedGuardians * 100) / (float) totalNumberOfSmsActivatedUsers;
        float totalNumberOfSmsActivatedUsersPerTeachers = (float) ((float) totalNumberOfSmsActivatedTeachers * 100) / (float) totalNumberOfSmsActivatedUsers;
        float totalNumberOfSmsActivatedUsersPerExStudents = (float) ((float) totalNumberOfSmsActivatedExStudents * 100) / (float) totalNumberOfSmsActivatedUsers;
        float totalNumberOfSmsActivatedUsersPerStaff = (float) ((float) totalNumberOfSmsActivatedStaff * 100) / (float) totalNumberOfSmsActivatedUsers;
        float totalNumberOfSmsActivatedUsersPerPrincipals = (float) ((float) totalNumberOfSmsActivatedPrincipals * 100) / (float) totalNumberOfSmsActivatedUsers;
        float totalNumberOfSmsActivatedUsersPerSchoolAdmins = (float) ((float) totalNumberOfSmsActivatedSchoolAdmins * 100) / (float) totalNumberOfSmsActivatedUsers;
        float totalNumberOfSmsActivatedUsersPerTrustees = (float) ((float) totalNumberOfSmsActivatedTrustees * 100) / (float) totalNumberOfSmsActivatedUsers;

        Collection<FitChartValue> valueTotalNumberOfSmsActivatedUsers = new ArrayList<>();
        valueTotalNumberOfSmsActivatedUsers.add(new FitChartValue(totalNumberOfSmsActivatedUsersPerStudents, ContextCompat.getColor(context, R.color.StudentMaleColorPrimary)));
        valueTotalNumberOfSmsActivatedUsers.add(new FitChartValue(totalNumberOfSmsActivatedUsersPerGuardians, ContextCompat.getColor(context, R.color.GuardianColorPrimary)));
        valueTotalNumberOfSmsActivatedUsers.add(new FitChartValue(totalNumberOfSmsActivatedUsersPerTeachers, ContextCompat.getColor(context, R.color.TeacherColorPrimary)));
        valueTotalNumberOfSmsActivatedUsers.add(new FitChartValue(totalNumberOfSmsActivatedUsersPerExStudents, ContextCompat.getColor(context, R.color.ExStudentMaleColorPrimary)));
        valueTotalNumberOfSmsActivatedUsers.add(new FitChartValue(totalNumberOfSmsActivatedUsersPerStaff, ContextCompat.getColor(context, R.color.StaffColorPrimary)));
        valueTotalNumberOfSmsActivatedUsers.add(new FitChartValue(totalNumberOfSmsActivatedUsersPerPrincipals, ContextCompat.getColor(context, R.color.PrincipalColorPrimary)));
        valueTotalNumberOfSmsActivatedUsers.add(new FitChartValue(totalNumberOfSmsActivatedUsersPerSchoolAdmins, ContextCompat.getColor(context, R.color.SchoolAdminColorPrimary)));
        valueTotalNumberOfSmsActivatedUsers.add(new FitChartValue(totalNumberOfSmsActivatedUsersPerTrustees, ContextCompat.getColor(context, R.color.TrusteeColorPrimary)));
        fitChartTotalNumberOfSmsActivatedUsers.setValues(valueTotalNumberOfSmsActivatedUsers);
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
                            ActivityCompat.requestPermissions(CreateEditManageSubscriptionsClientActivity.this,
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

                case UCrop.REQUEST_CROP: {
                    if (imageSelectionTypeSquare) {
                        handleSquareCropResult(data);
                    }
                }
                break;

                case REQUEST_SQUARE_PICTURE_SELECTED: {
                    Log.d(TAG, "In Activity Result Okay REQUEST_PICTURE_SELECTED");
                    mainSchoolAdminImageLink = data.getStringExtra("file_path");

                    if (mainSchoolAdminImageLink != null) {
                        if (mainSchoolAdminImageLink.endsWith("gif")) {
                            Glide.with(this)
                                    .load(mainSchoolAdminImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageViewSchoolAdminImage);
                        } else {
                            Glide.with(this)
                                    .asBitmap()
                                    .load(mainSchoolAdminImageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(circleImageViewSchoolAdminImage);
                        }
                    } else {
                        Glide.with(circleImageViewSchoolAdminImage.getContext()).clear(
                                circleImageViewSchoolAdminImage.getRootView());
                        circleImageViewSchoolAdminImage.setImageResource(R.drawable.ic_account_circle_white_24dp);
                    }

                    circleImageViewSchoolAdminImage.setBorderColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary("SchoolAdmin")));
                    circleImageViewSchoolAdminImage.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                }
                break;

                case REQUEST_SELECT_GUEST_SCHOOL: {
                    guestSchoolImageLink = data.getStringExtra("select_image_link");
                    guestSchoolHasImage = data.getIntExtra("select_has_image", 0);
                    guestSchoolId = data.getIntExtra("select_id", 0);
                    guestSchoolTitle = data.getStringExtra("select_title");
                    guestSchoolDescription = data.getStringExtra("select_description");
                    guestSchoolAbb = data.getStringExtra("select_abb");
                    guestSchoolSelected = true;
                    setSnackbar("Guest school selected", "info");
                    setViews(this);
                }
                break;

                case REQUEST_SELECT_SUBSCRIPTION_PLAN: {
                    manageSubscriptionPlanImageLink = data.getStringExtra("select_image_link");
                    manageSubscriptionPlanHasImage = data.getIntExtra("select_has_image", 0);
                    manageSubscriptionPlanId = data.getIntExtra("select_id", 0);
                    manageSubscriptionPlanTitle = data.getStringExtra("select_title");
                    manageSubscriptionPlanDescription = data.getStringExtra("select_description");
                    manageSubscriptionPlanAbb = data.getStringExtra("select_abb");
                    subscriptionPlanSelected = true;
                    setSnackbar("Subscription plan selected selected", "info");
                    setViews(this);
                }
                break;

                case REQUEST_SELECT_PRIME_MAIN: {
                    handlerMainImageLink = data.getStringExtra("select_image_link");
                    handlerMainHasImage = data.getIntExtra("select_has_image", 0);
                    handlerMainUserAccountId = data.getIntExtra("select_id", 0);
                    handlerMainName = data.getStringExtra("select_title");
                    handlerMainJobTitle = data.getStringExtra("select_description");
                    handlerMainAbb = data.getStringExtra("select_abb");
                    handlerSelected = true;
                    setSnackbar("Handler selected", "info");
                    setViews(this);
                }
                break;

                default: {
                    /*Do nothing*/
                }
                break;
            }
        } else {
            if (requestCode == REQUEST_SELECT_GUEST_SCHOOL) {
                guestSchoolSelected = false;
                setSnackbar("Failed to select guest school", "alert");
                setViews(this);
            }
        }
        if (resultCode == UCrop.RESULT_ERROR) {
            mainSchoolAdminHasImage = 0;
            setViews(this);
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
        uCrop.start(CreateEditManageSubscriptionsClientActivity.this);
    }

    private void handleSquareCropResult(@NonNull Intent result) {
        final Uri resultUri = UCrop.getOutput(result);
        if (resultUri != null) {
            String schoolAdminNameForFileTemp = mainSchoolAdminFirstName + mainSchoolAdminMiddleName + mainSchoolAdminLastName;
            String schoolAdminNameForFile = schoolAdminNameForFileTemp.replaceAll(" ", "_").toLowerCase();
            databaseReferenceSquareProfile = databaseReference.child("primary_school_admin_image").child("guest_school_"+String.valueOf(guestSchoolId));
            String fileName = "record_school_admin_image_userId_" + String.valueOf(USER_ID) + "_" + schoolAdminNameForFile + "_fileId_"
                    + databaseReferenceSquareProfile.push().getKey() + ".jpg";
            Intent intent = new Intent(CreateEditManageSubscriptionsClientActivity.this, ImageCropResultActivity.class);
            intent.setData(resultUri);
            intent.putExtra("calling_class", "CreateEditManageSubscriptionsClientActivity");
            intent.putExtra("aspect_ratio_type", "Square");
            intent.putExtra("file_name", fileName);
            intent.putExtra("id", guestSchoolId);
            startActivityForResult(intent, REQUEST_SQUARE_PICTURE_SELECTED);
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
