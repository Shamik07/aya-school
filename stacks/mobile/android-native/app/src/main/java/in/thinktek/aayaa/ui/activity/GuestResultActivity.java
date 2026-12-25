package in.thinktek.aayaa.ui.activity;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.content.res.Resources;
import android.os.Build;
import android.os.Bundle;
import android.transition.Fade;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.Window;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.appcompat.widget.Toolbar;
import androidx.coordinatorlayout.widget.CoordinatorLayout;
import androidx.core.content.ContextCompat;

import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.snackbar.Snackbar;
import com.txusballesteros.widgets.FitChart;
import com.txusballesteros.widgets.FitChartValue;

import java.util.ArrayList;
import java.util.Collection;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.Utils;

public class GuestResultActivity extends AppCompatActivity {

    private Toolbar toolbar;
    private TextView textViewAppTitle;
    private boolean pendingIntroAnimation;
    CoordinatorLayout coordinatorLayout;
    AppBarLayout appBarLayout;
    Snackbar snackbar;
    //FloatingActionButton fabDirection;

    public static final String TAG = GuestResultActivity.class.getSimpleName();

    float highestValue = 95f, averageValue = 60f, lowestValue = 25f, userValue = 75f, passingValue = 35f;
    TextView textViewChartMainTitle, textViewChartAverage, textViewChartPassing, textViewChartHighest, textViewChartLowest,
            textViewHeaderLegendUser, textViewHeaderLegendAverage, textViewHeaderOverall, textViewMarksOverall, textViewHeaderLegendHighest, textViewHeaderLegendLowest, textViewHeaderSubOne, textViewMarksSubOne,
            textViewHeaderSubTwo, textViewMarksSubTwo, textViewHeaderSubThree, textViewMarksSubThree, textViewHeaderSubFour,
            textViewMarksSubFour, textViewHeaderSubFive, textViewMarksSubFive, textViewHeaderSubSix, textViewMarksSubSix,
            textViewHeaderSubSeven, textViewMarksSubSeven, textViewHeaderSubEight, textViewMarksSubEight, textViewTeachersRemarkTitle, textViewTeachersName, textViewSubjectTitle, textViewRemarkSubmissionDate,
            textViewTeachersRemarkDescription;

    View viewCircleLegendUserMarks, viewCircleLegendAverageMarksMarks, viewCircleLegendHighestMarks, viewCircleLegendLowestMarksMarks;

    FrameLayout frameLayoutOverall, frameLayoutHeaderSubOne, frameLayoutHeaderSubTwo, frameLayoutHeaderSubThree, frameLayoutHeaderSubFour, frameLayoutHeaderSubFive, frameLayoutHeaderSubSix, frameLayoutHeaderSubSeven,
            frameLayoutHeaderSubEight, frameLayoutHeaderTeachersRemark;

    CircleImageView imageViewTeacher;

    Button buttonQuestionPaper, buttonSolutionSheet, buttonYourPaper;

    LinearLayout linearLayoutBottomButtons, linearLayoutTeachersRemark;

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
        setContentView(R.layout.activity_guest_result);

        //Default Night Mode as Auto Mode
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            getWindow().setStatusBarColor(ContextCompat.getColor(this, ColorProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
        }

        final FitChart fitChart1 = (FitChart) findViewById(R.id.fitChart);
        fitChart1.setMinValue(0f);
        fitChart1.setMaxValue(100f);

        final FitChart fitChart2 = (FitChart) findViewById(R.id.fitChart_2);
        fitChart2.setMinValue(0f);
        fitChart2.setMaxValue(100f);

        final FitChart fitChart3 = (FitChart) findViewById(R.id.fitChart_3);
        fitChart3.setMinValue(0f);
        fitChart3.setMaxValue(100f);

        final FitChart fitChart4 = (FitChart) findViewById(R.id.fitChart_4);
        fitChart4.setMinValue(0f);
        fitChart4.setMaxValue(100f);

        final FitChart fitChart5 = (FitChart) findViewById(R.id.fitChart_5);
        fitChart5.setMinValue(0f);
        fitChart5.setMaxValue(100f);

        toolbar = (Toolbar) findViewById(R.id.toolbar);
        textViewAppTitle = (TextView) findViewById(R.id.text_view_app_title);
        coordinatorLayout = (CoordinatorLayout) findViewById(R.id.root_layout);
        appBarLayout = (AppBarLayout) findViewById(R.id.app_bar_layout);
        //fabDirection = (FloatingActionButton) findViewById(R.id.fabDirection);

        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false); // Remove default App Title in Appbar
        getSupportActionBar().setDisplayHomeAsUpEnabled(true); // Back Button
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        toolbar.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        //fabDirection.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        // Toolbar will now take on default Action Bar characteristics

        // Chart TextViews
        textViewChartMainTitle = (TextView) findViewById(R.id.textViewChartMainTitle);
        textViewChartAverage = (TextView) findViewById(R.id.textViewChartAverage);
        textViewChartPassing = (TextView) findViewById(R.id.textViewChartPassing);
        textViewChartHighest = (TextView) findViewById(R.id.textViewChartHighest);
        textViewChartLowest = (TextView) findViewById(R.id.textViewChartLowest);

        // Legend Left
        viewCircleLegendUserMarks = (View) findViewById(R.id.viewCircleLegendUserMarks);
        textViewHeaderLegendUser = (TextView) findViewById(R.id.textViewHeaderLegendUser);

        viewCircleLegendAverageMarksMarks = (View) findViewById(R.id.viewCircleLegendAverageMarksMarks);
        textViewHeaderLegendAverage = (TextView) findViewById(R.id.textViewHeaderLegendAverage);

        // Overall
        frameLayoutOverall = (FrameLayout) findViewById(R.id.frameLayoutOverall);
        textViewHeaderOverall = (TextView) findViewById(R.id.textViewHeaderOverall);
        textViewMarksOverall = (TextView) findViewById(R.id.textViewMarksOverall);

        // Legend Right
        viewCircleLegendHighestMarks = (View) findViewById(R.id.viewCircleLegendHighestMarks);
        textViewHeaderLegendHighest = (TextView) findViewById(R.id.textViewHeaderLegendHighest);

        viewCircleLegendLowestMarksMarks = (View) findViewById(R.id.viewCircleLegendLowestMarksMarks);
        textViewHeaderLegendLowest = (TextView) findViewById(R.id.textViewHeaderLegendLowest);

        /// Subjects Row 1
        // Sub One
        frameLayoutHeaderSubOne = (FrameLayout) findViewById(R.id.frameLayoutHeaderSubOne);
        textViewHeaderSubOne = (TextView) findViewById(R.id.textViewHeaderSubOne);
        textViewMarksSubOne = (TextView) findViewById(R.id.textViewMarksSubOne);

        // Sub Two
        frameLayoutHeaderSubTwo = (FrameLayout) findViewById(R.id.frameLayoutHeaderSubTwo);
        textViewHeaderSubTwo = (TextView) findViewById(R.id.textViewHeaderSubTwo);
        textViewMarksSubTwo = (TextView) findViewById(R.id.textViewMarksSubTwo);

        // Sub Three
        frameLayoutHeaderSubThree = (FrameLayout) findViewById(R.id.frameLayoutHeaderSubThree);
        textViewHeaderSubThree = (TextView) findViewById(R.id.textViewHeaderSubThree);
        textViewMarksSubThree = (TextView) findViewById(R.id.textViewMarksSubThree);

        // Sub Four
        frameLayoutHeaderSubFour = (FrameLayout) findViewById(R.id.frameLayoutHeaderSubFour);
        textViewHeaderSubFour = (TextView) findViewById(R.id.textViewHeaderSubFour);
        textViewMarksSubFour = (TextView) findViewById(R.id.textViewMarksSubFour);

        /// Subjects Row 2
        // Sub Five
        frameLayoutHeaderSubFive = (FrameLayout) findViewById(R.id.frameLayoutHeaderSubFive);
        textViewHeaderSubFive = (TextView) findViewById(R.id.textViewHeaderSubFive);
        textViewMarksSubFive = (TextView) findViewById(R.id.textViewMarksSubFive);

        // Sub Six
        frameLayoutHeaderSubSix = (FrameLayout) findViewById(R.id.frameLayoutHeaderSubSix);
        textViewHeaderSubSix = (TextView) findViewById(R.id.textViewHeaderSubSix);
        textViewMarksSubSix = (TextView) findViewById(R.id.textViewMarksSubSix);

        // Sub Seven
        frameLayoutHeaderSubSeven = (FrameLayout) findViewById(R.id.frameLayoutHeaderSubSeven);
        textViewHeaderSubSeven = (TextView) findViewById(R.id.textViewHeaderSubSeven);
        textViewMarksSubSeven = (TextView) findViewById(R.id.textViewMarksSubSeven);

        // Sub Eight
        frameLayoutHeaderSubEight = (FrameLayout) findViewById(R.id.frameLayoutHeaderSubEight);
        textViewHeaderSubEight = (TextView) findViewById(R.id.textViewHeaderSubEight);
        textViewMarksSubEight = (TextView) findViewById(R.id.textViewMarksSubEight);

        /// Teacher's Remark
        frameLayoutHeaderTeachersRemark = (FrameLayout) findViewById(R.id.frameLayoutHeaderTeachersRemark);
        textViewTeachersRemarkTitle = (TextView) findViewById(R.id.textViewTeachersRemarkTitle);
        textViewTeachersName = (TextView) findViewById(R.id.textViewTeachersName);
        textViewSubjectTitle = (TextView) findViewById(R.id.textViewSubjectTitle);
        textViewRemarkSubmissionDate = (TextView) findViewById(R.id.textViewRemarkSubmissionDate);
        textViewTeachersRemarkDescription = (TextView) findViewById(R.id.textViewTeachersRemarkDescription);
        imageViewTeacher = (CircleImageView) findViewById(R.id.imageViewTeacher);

        linearLayoutBottomButtons = (LinearLayout) findViewById(R.id.linaer_layout_bottom_buttons);

        buttonQuestionPaper = (Button) findViewById(R.id.button_question_paper);
        buttonSolutionSheet = (Button) findViewById(R.id.button_solution_sheet);
        buttonYourPaper = (Button) findViewById(R.id.button_your_paper);

        frameLayoutOverall.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        frameLayoutHeaderSubOne.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        frameLayoutHeaderSubTwo.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        frameLayoutHeaderSubThree.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        frameLayoutHeaderSubFour.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        frameLayoutHeaderSubFive.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        frameLayoutHeaderSubSix.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        frameLayoutHeaderSubSeven.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        frameLayoutHeaderSubEight.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        frameLayoutHeaderTeachersRemark.setBackgroundColor(ContextCompat.getColor(this, ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        setIntials(textViewHeaderLegendUser, textViewHeaderSubOne, textViewHeaderSubTwo, textViewHeaderSubThree, textViewHeaderSubFour, textViewHeaderSubFive, textViewHeaderSubSix, textViewHeaderSubSeven, textViewHeaderSubEight, textViewMarksSubOne, textViewMarksSubTwo, textViewMarksSubThree, textViewMarksSubFour, textViewMarksSubFive, textViewMarksSubSix, textViewMarksSubSeven, textViewMarksSubEight);
        getOverallValues(textViewChartMainTitle, textViewChartAverage, textViewChartPassing, textViewChartHighest, textViewChartLowest, textViewMarksOverall, textViewTeachersRemarkTitle, textViewTeachersName, textViewSubjectTitle, textViewRemarkSubmissionDate, textViewTeachersRemarkDescription, imageViewTeacher);

        setValues(fitChart1, fitChart2, fitChart3, fitChart4, fitChart5);

        findViewById(R.id.cardViewOverall).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                linearLayoutBottomButtons.setVisibility(View.GONE);
                getOverallValues(textViewChartMainTitle, textViewChartAverage, textViewChartPassing, textViewChartHighest, textViewChartLowest, textViewMarksOverall, textViewTeachersRemarkTitle, textViewTeachersName, textViewSubjectTitle, textViewRemarkSubmissionDate, textViewTeachersRemarkDescription, imageViewTeacher);
                setValues(fitChart1, fitChart2, fitChart3, fitChart4, fitChart5);
            }
        });

        findViewById(R.id.cardViewSubOne).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                linearLayoutBottomButtons.setVisibility(View.VISIBLE);
                getSubOneValues(textViewChartMainTitle, textViewChartAverage, textViewChartPassing, textViewChartHighest, textViewChartLowest, textViewTeachersRemarkTitle, textViewTeachersName, textViewSubjectTitle, textViewRemarkSubmissionDate, textViewTeachersRemarkDescription, imageViewTeacher);
                setValues(fitChart1, fitChart2, fitChart3, fitChart4, fitChart5);
            }
        });

        findViewById(R.id.cardViewSubTwo).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                linearLayoutBottomButtons.setVisibility(View.VISIBLE);
                getSubTwoValues(textViewChartAverage, textViewChartPassing, textViewChartHighest, textViewChartLowest, textViewTeachersRemarkTitle, textViewTeachersName, textViewSubjectTitle, textViewRemarkSubmissionDate, textViewTeachersRemarkDescription, imageViewTeacher);
                setValues(fitChart1, fitChart2, fitChart3, fitChart4, fitChart5);
            }
        });

        findViewById(R.id.cardViewSubThree).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                linearLayoutBottomButtons.setVisibility(View.VISIBLE);
                getSubThreeValues(textViewChartMainTitle, textViewChartAverage, textViewChartPassing, textViewChartHighest, textViewChartLowest, textViewTeachersRemarkTitle, textViewTeachersName, textViewSubjectTitle, textViewRemarkSubmissionDate, textViewTeachersRemarkDescription, imageViewTeacher);
                setValues(fitChart1, fitChart2, fitChart3, fitChart4, fitChart5);
            }
        });

        findViewById(R.id.cardViewSubFour).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                linearLayoutBottomButtons.setVisibility(View.VISIBLE);
                getSubFourValues(textViewChartMainTitle, textViewChartAverage, textViewChartPassing, textViewChartHighest, textViewChartLowest, textViewTeachersRemarkTitle, textViewTeachersName, textViewSubjectTitle, textViewRemarkSubmissionDate, textViewTeachersRemarkDescription, imageViewTeacher);
                setValues(fitChart1, fitChart2, fitChart3, fitChart4, fitChart5);
            }
        });

        findViewById(R.id.cardViewSubFive).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                linearLayoutBottomButtons.setVisibility(View.VISIBLE);
                getSubFiveValues(textViewChartMainTitle, textViewChartAverage, textViewChartPassing, textViewChartHighest, textViewChartLowest, textViewTeachersRemarkTitle, textViewTeachersName, textViewSubjectTitle, textViewRemarkSubmissionDate, textViewTeachersRemarkDescription, imageViewTeacher);
                setValues(fitChart1, fitChart2, fitChart3, fitChart4, fitChart5);
            }
        });

        findViewById(R.id.cardViewSubSix).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                linearLayoutBottomButtons.setVisibility(View.VISIBLE);
                getSubSixValues(textViewChartMainTitle, textViewChartAverage, textViewChartPassing, textViewChartHighest, textViewChartLowest, textViewTeachersRemarkTitle, textViewTeachersName, textViewSubjectTitle, textViewRemarkSubmissionDate, textViewTeachersRemarkDescription, imageViewTeacher);
                setValues(fitChart1, fitChart2, fitChart3, fitChart4, fitChart5);
            }
        });

        findViewById(R.id.cardViewSubSeven).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                linearLayoutBottomButtons.setVisibility(View.VISIBLE);
                getSubSevenValues(textViewChartMainTitle, textViewChartAverage, textViewChartPassing, textViewChartHighest, textViewChartLowest, textViewTeachersRemarkTitle, textViewTeachersName, textViewSubjectTitle, textViewRemarkSubmissionDate, textViewTeachersRemarkDescription, imageViewTeacher);
                setValues(fitChart1, fitChart2, fitChart3, fitChart4, fitChart5);
            }
        });

        findViewById(R.id.cardViewSubEight).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                linearLayoutBottomButtons.setVisibility(View.VISIBLE);
                getSubEightValues(textViewChartMainTitle, textViewChartAverage, textViewChartPassing, textViewChartHighest, textViewChartLowest, textViewTeachersRemarkTitle, textViewTeachersName, textViewSubjectTitle, textViewRemarkSubmissionDate, textViewTeachersRemarkDescription, imageViewTeacher);
                setValues(fitChart1, fitChart2, fitChart3, fitChart4, fitChart5);
            }
        });

        switch (USER_SUB_ACCOUNT_TYPE) {
            case "Student":
            case "MaleStudent":
            case "MaleStudentSr":
                linearLayoutTeachersRemark.setVisibility(View.VISIBLE);
                break;
            case "FemaleStudent":
            case "FemaleStudentSr":
                linearLayoutTeachersRemark.setVisibility(View.VISIBLE);
                break;
            case "Teacher":
            case "TeacherTypeA":
            case "TeacherTypeB":
                linearLayoutTeachersRemark.setVisibility(View.VISIBLE);
                break;
            case "Guardian":
            case "GuardianTypeA":
            case "GuardianTypeB":
                linearLayoutTeachersRemark.setVisibility(View.VISIBLE);
                break;
            case "Staff":
            case "StaffTypeA":
            case "StaffTypeB":
            case "StaffTypeC":
            case "StaffTypeD":
                linearLayoutTeachersRemark.setVisibility(View.INVISIBLE);
                break;
            case "Principal":
                linearLayoutTeachersRemark.setVisibility(View.INVISIBLE);
                break;
            case "ExStudent":
            case "ExStudentMale":
            case "ExStudentFemale":
                linearLayoutTeachersRemark.setVisibility(View.VISIBLE);
                break;
            case "Guest":
                linearLayoutTeachersRemark.setVisibility(View.INVISIBLE);
                break;
            case "SchoolAdmin":
                break;
            case "Main":
                break;
            default:
                break;
        }

        if (savedInstanceState == null) {
            pendingIntroAnimation = true;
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
    public boolean onCreateOptionsMenu(Menu menu) {
        if (pendingIntroAnimation) {
            pendingIntroAnimation = false;
            startIntroAnimation();
        }
        return true;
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
    public void onBackPressed() {
        Log.d(TAG, "onBackPressed");
        super.onBackPressed();
        finish();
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

    private void setValues(FitChart fitChart1, FitChart fitChart2, FitChart fitChart3, FitChart fitChart4, FitChart fitChart5) {
        Resources resources = getResources();
        Collection<FitChartValue> valueA = new ArrayList<>();  // Highest in Class
        valueA.add(new FitChartValue(highestValue, resources.getColor(R.color.colorHighestMarks)));
        fitChart1.setValues(valueA);

        Collection<FitChartValue> valueB = new ArrayList<>(); // Average Marks
        valueB.add(new FitChartValue(averageValue, resources.getColor(R.color.colorAverageMarks)));
        fitChart2.setValues(valueB);

        Collection<FitChartValue> valueC = new ArrayList<>(); // Lowest in Class
        valueC.add(new FitChartValue(lowestValue, resources.getColor(R.color.colorLowestMarks)));
        fitChart3.setValues(valueC);

        Collection<FitChartValue> valueD = new ArrayList<>();  // User Marks
        valueD.add(new FitChartValue(userValue, resources.getColor(R.color.StudentMaleColorPrimary)));
        fitChart4.setValues(valueD);

        Collection<FitChartValue> valueE = new ArrayList<>();  // Passing Marks
        valueE.add(new FitChartValue(passingValue, resources.getColor(R.color.colorPassingMarks)));
        fitChart5.setValues(valueE);
    }

    private void setIntials(TextView textViewHeaderLegendUser, TextView textViewHeaderSubOne, TextView textViewHeaderSubTwo, TextView textViewHeaderSubThree, TextView textViewHeaderSubFour, TextView textViewHeaderSubFive, TextView textViewHeaderSubSix, TextView textViewHeaderSubSeven, TextView textViewHeaderSubEight, TextView textViewMarksSubOne, TextView textViewMarksSubTwo, TextView textViewMarksSubThree, TextView textViewMarksSubFour, TextView textViewMarksSubFive, TextView textViewMarksSubSix, TextView textViewMarksSubSeven, TextView textViewMarksSubEight) {
        String userName = "Pratap Nayar", subOneTitle = "English", subTwoTitle = "Hindi", subThreeTitle = "Physics", subFourTitle = "Chemistry", subFiveTitle = "History", subSixTitle = "Geography", subSevenTitle = "Maths", subEightTitle = "CS";
        int subOneMarks = 64, subTwoMarks = 59, subThreeMarks = 91, subFourMarks = 84, subFiveMarks = 50, subSixMarks = 88, subSevenMarks = 78, subEightMarks = 94;

        textViewHeaderLegendUser.setText(userName);
        textViewHeaderSubOne.setText(subOneTitle);
        textViewHeaderSubTwo.setText(subTwoTitle);
        textViewHeaderSubThree.setText(subThreeTitle);
        textViewHeaderSubFour.setText(subFourTitle);
        textViewHeaderSubFive.setText(subFiveTitle);
        textViewHeaderSubSix.setText(subSixTitle);
        textViewHeaderSubSeven.setText(subSevenTitle);
        textViewHeaderSubEight.setText(subEightTitle);

        textViewMarksSubOne.setText(String.valueOf(subOneMarks));
        textViewMarksSubTwo.setText(String.valueOf(subTwoMarks));
        textViewMarksSubThree.setText(String.valueOf(subThreeMarks));
        textViewMarksSubFour.setText(String.valueOf(subFourMarks));
        textViewMarksSubFive.setText(String.valueOf(subFiveMarks));
        textViewMarksSubSix.setText(String.valueOf(subSixMarks));
        textViewMarksSubSeven.setText(String.valueOf(subSevenMarks));
        textViewMarksSubEight.setText(String.valueOf(subEightMarks));
    }

    private void getOverallValues(TextView textViewChartMainTitle, TextView textViewChartAverage, TextView textViewChartPassing, TextView textViewChartHighest, TextView textViewChartLowest, TextView textViewMarksOverall, TextView textViewTeachersRemarkTitle, TextView textViewTeachersName, TextView textViewSubjectTitle, TextView textViewRemarkSubmissionDate, TextView textViewTeachersRemarkDescription, CircleImageView imageViewTeacher) {
        int overallMarks = 76, averageOverall = 65, passingOverall = 35, highestOverall = 95, lowestOverall = 45;

        textViewChartMainTitle.setText("Overall " + String.valueOf(overallMarks) + " %");
        textViewChartAverage.setText("Average is " + String.valueOf(averageOverall) + " %");
        textViewChartPassing.setText("Passing is " + String.valueOf(passingOverall) + " %");
        textViewChartHighest.setText("Highest is " + String.valueOf(highestOverall) + " %");
        textViewChartLowest.setText("Lowest is " + String.valueOf(lowestOverall) + " %");
        textViewMarksOverall.setText(String.valueOf(overallMarks) + " %");

        userValue = (float) overallMarks;
        averageValue = (float) averageOverall;
        passingValue = (float) passingOverall;
        highestValue = (float) highestOverall;
        lowestValue = (float) lowestOverall;
    }

    private void getSubOneValues(TextView textViewChartMainTitle, TextView textViewChartAverage, TextView textViewChartPassing, TextView textViewChartHighest, TextView textViewChartLowest, TextView textViewTeachersRemarkTitle, TextView textViewTeachersName, TextView textViewSubjectTitle, TextView textViewRemarkSubmissionDate, TextView textViewTeachersRemarkDescription, CircleImageView imageViewTeacher) {
        int subOneMarks = 64, averageSubOne = 70, passingSubOne = 35, highestSubOne = 88, lowestSubOne = 50;

        textViewChartAverage.setText("Average is " + String.valueOf(averageSubOne));
        textViewChartPassing.setText("Passing is " + String.valueOf(passingSubOne));
        textViewChartHighest.setText("Highest is " + String.valueOf(highestSubOne));
        textViewChartLowest.setText("Lowest is " + String.valueOf(lowestSubOne));

        userValue = (float) subOneMarks;
        averageValue = (float) averageSubOne;
        passingValue = (float) passingSubOne;
        highestValue = (float) highestSubOne;
        lowestValue = (float) lowestSubOne;
    }

    private void getSubTwoValues(TextView textViewChartAverage, TextView textViewChartPassing, TextView textViewChartHighest, TextView textViewChartLowest, TextView textViewTeachersRemarkTitle, TextView textViewTeachersName, TextView textViewSubjectTitle, TextView textViewRemarkSubmissionDate, TextView textViewTeachersRemarkDescription, CircleImageView imageViewTeacher) {
        int subTwoMarks = 59, averageSubTwo = 65, passingSubTwo = 35, highestSubTwo = 70, lowestSubTwo = 40;

        textViewChartAverage.setText("Average is " + String.valueOf(averageSubTwo));
        textViewChartPassing.setText("Passing is " + String.valueOf(passingSubTwo));
        textViewChartHighest.setText("Highest is " + String.valueOf(highestSubTwo));
        textViewChartLowest.setText("Lowest is " + String.valueOf(lowestSubTwo));

        userValue = (float) subTwoMarks;
        averageValue = (float) averageSubTwo;
        passingValue = (float) passingSubTwo;
        highestValue = (float) highestSubTwo;
        lowestValue = (float) lowestSubTwo;
    }

    private void getSubThreeValues(TextView textViewChartMainTitle, TextView textViewChartAverage, TextView textViewChartPassing, TextView textViewChartHighest, TextView textViewChartLowest, TextView textViewTeachersRemarkTitle, TextView textViewTeachersName, TextView textViewSubjectTitle, TextView textViewRemarkSubmissionDate, TextView textViewTeachersRemarkDescription, CircleImageView imageViewTeacher) {
        int subThreeMarks = 91, averageSubThree = 72, passingSubThree = 35, highestSubThree = 92, lowestSubThree = 43;

        textViewChartAverage.setText("Average is " + String.valueOf(averageSubThree));
        textViewChartPassing.setText("Passing is " + String.valueOf(passingSubThree));
        textViewChartHighest.setText("Highest is " + String.valueOf(highestSubThree));
        textViewChartLowest.setText("Lowest is " + String.valueOf(lowestSubThree));

        userValue = (float) subThreeMarks;
        averageValue = (float) averageSubThree;
        passingValue = (float) passingSubThree;
        highestValue = (float) highestSubThree;
        lowestValue = (float) lowestSubThree;
    }

    private void getSubFourValues(TextView textViewChartMainTitle, TextView textViewChartAverage, TextView textViewChartPassing, TextView textViewChartHighest, TextView textViewChartLowest, TextView textViewTeachersRemarkTitle, TextView textViewTeachersName, TextView textViewSubjectTitle, TextView textViewRemarkSubmissionDate, TextView textViewTeachersRemarkDescription, CircleImageView imageViewTeacher) {
        int subFourMarks = 84, averageSubFour = 72, passingSubFour = 35, highestSubFour = 90, lowestSubFour = 20;

        textViewChartAverage.setText("Average is " + String.valueOf(averageSubFour));
        textViewChartPassing.setText("Passing is " + String.valueOf(passingSubFour));
        textViewChartHighest.setText("Highest is " + String.valueOf(highestSubFour));
        textViewChartLowest.setText("Lowest is " + String.valueOf(lowestSubFour));

        userValue = (float) subFourMarks;
        averageValue = (float) averageSubFour;
        passingValue = (float) passingSubFour;
        highestValue = (float) highestSubFour;
        lowestValue = (float) lowestSubFour;
    }

    private void getSubFiveValues(TextView textViewChartMainTitle, TextView textViewChartAverage, TextView textViewChartPassing, TextView textViewChartHighest, TextView textViewChartLowest, TextView textViewTeachersRemarkTitle, TextView textViewTeachersName, TextView textViewSubjectTitle, TextView textViewRemarkSubmissionDate, TextView textViewTeachersRemarkDescription, CircleImageView imageViewTeacher) {
        int subFiveMarks = 50, averageSubFive = 54, passingSubFive = 35, highestSubFive = 68, lowestSubFive = 25;

        textViewChartAverage.setText("Average is " + String.valueOf(averageSubFive));
        textViewChartPassing.setText("Passing is " + String.valueOf(passingSubFive));
        textViewChartHighest.setText("Highest is " + String.valueOf(highestSubFive));
        textViewChartLowest.setText("Lowest is " + String.valueOf(lowestSubFive));

        userValue = (float) subFiveMarks;
        averageValue = (float) averageSubFive;
        passingValue = (float) passingSubFive;
        highestValue = (float) highestSubFive;
        lowestValue = (float) lowestSubFive;
    }

    private void getSubSixValues(TextView textViewChartMainTitle, TextView textViewChartAverage, TextView textViewChartPassing, TextView textViewChartHighest, TextView textViewChartLowest, TextView textViewTeachersRemarkTitle, TextView textViewTeachersName, TextView textViewSubjectTitle, TextView textViewRemarkSubmissionDate, TextView textViewTeachersRemarkDescription, CircleImageView imageViewTeacher) {
        int subSixMarks = 88, averageSubSix = 72, passingSubSix = 35, highestSubSix = 88, lowestSubSix = 55;

        textViewChartAverage.setText("Average is " + String.valueOf(averageSubSix));
        textViewChartPassing.setText("Passing is " + String.valueOf(passingSubSix));
        textViewChartHighest.setText("Highest is " + String.valueOf(highestSubSix));
        textViewChartLowest.setText("Lowest is " + String.valueOf(lowestSubSix));

        userValue = (float) subSixMarks;
        averageValue = (float) averageSubSix;
        passingValue = (float) passingSubSix;
        highestValue = (float) highestSubSix;
        lowestValue = (float) lowestSubSix;
    }

    private void getSubSevenValues(TextView textViewChartMainTitle, TextView textViewChartAverage, TextView textViewChartPassing, TextView textViewChartHighest, TextView textViewChartLowest, TextView textViewTeachersRemarkTitle, TextView textViewTeachersName, TextView textViewSubjectTitle, TextView textViewRemarkSubmissionDate, TextView textViewTeachersRemarkDescription, CircleImageView imageViewTeacher) {
        int subSevenMarks = 78, averageSubSeven = 60, passingSubSeven = 35, highestSubSeven = 88, lowestSubSeven = 42;

        textViewChartAverage.setText("Average is " + String.valueOf(averageSubSeven));
        textViewChartPassing.setText("Passing is " + String.valueOf(passingSubSeven));
        textViewChartHighest.setText("Highest is " + String.valueOf(highestSubSeven));
        textViewChartLowest.setText("Lowest is " + String.valueOf(lowestSubSeven));

        userValue = (float) subSevenMarks;
        averageValue = (float) averageSubSeven;
        passingValue = (float) passingSubSeven;
        highestValue = (float) highestSubSeven;
        lowestValue = (float) lowestSubSeven;
    }

    private void getSubEightValues(TextView textViewChartMainTitle, TextView textViewChartAverage, TextView textViewChartPassing, TextView textViewChartHighest, TextView textViewChartLowest, TextView textViewTeachersRemarkTitle, TextView textViewTeachersName, TextView textViewSubjectTitle, TextView textViewRemarkSubmissionDate, TextView textViewTeachersRemarkDescription, CircleImageView imageViewTeacher) {
        int subEightMarks = 94, averageSubEight = 78, passingSubEight = 35, highestSubEight = 94, lowestSubEight = 40;

        textViewChartAverage.setText("Average is " + String.valueOf(averageSubEight));
        textViewChartPassing.setText("Passing is " + String.valueOf(passingSubEight));
        textViewChartHighest.setText("Highest is " + String.valueOf(highestSubEight));
        textViewChartLowest.setText("Lowest is " + String.valueOf(lowestSubEight));

        userValue = (float) subEightMarks;
        averageValue = (float) averageSubEight;
        passingValue = (float) passingSubEight;
        highestValue = (float) highestSubEight;
        lowestValue = (float) lowestSubEight;
    }
}

