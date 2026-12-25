package in.thinktek.aayaa.ui.fragment.desk.assignment.submission;


import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.textfield.TextInputLayout;
import com.google.gson.Gson;

import de.hdodenhof.circleimageview.CircleImageView;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.lists.assignment.AssignmentReceiveModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;

/**
 * A simple {@link Fragment} subclass.
 */
public class AssignmentSubmissionDetailsFragment extends Fragment {

    public static final String TAG = AssignmentSubmissionDetailsFragment.class.getSimpleName();

    View layout;
    private SharedPreferences sharedPreferences;
    
    RelativeLayout relativeLayoutRootLayout;
    LinearLayout linearLayoutMain;
    ScrollView scrollView;

    CardView cardViewDetails;
    LinearLayout linearLayoutDetails;
    TextInputLayout textInputLayoutTitle;
    EditText editTextTitle;
    TextInputLayout textInputLayoutDescription;
    EditText editTextDescription;

    CardView cardViewSettings;
    CheckBox checkBoxIsExpired;
    CheckBox checkBoxHasOnlineStudentSubmission;
    CheckBox checkBoxIsClosed;

    CardView cardViewScore;
    TextView textViewScoreTitle;
    CheckBox checkBoxHasGrading;
    LinearLayout linearLayoutGrading;
    TextInputLayout textInputLayoutPassingGrade;
    EditText editTextPassingGrade;
    TextInputLayout textInputLayoutMaxGrade;
    EditText editTextMaxGrade;
    
    CardView cardViewAssignmentDateTime;
    TextView textViewAssignmentDateTimeTag;
    TextInputLayout textInputLayoutStartDate;
    EditText editTextStartDate;
    TextInputLayout textInputLayoutEndDate;
    EditText editTextEndDate;

    CardView cardViewSubject;
    TextView textViewSubjectTag;
    LinearLayout linearLayoutMainSubject;
    RelativeLayout relativeLayoutImageMainSubject;
    RelativeLayout relativeLayoutOuterCircleImageViewSubject;
    CircleImageView circleImageViewPicSubject;
    RelativeLayout relativeLayoutInnerTextViewSubject;
    TextView textViewAbbSubject;
    TextView textViewSubjectTitle;

    String assignmentClass = "",assignmentTitle,assignmentDescription,subjectTitle,subjectAbb,
            subjectImageLink,assignmentStartDate,assignmentEndDate;
    AssignmentReceiveModel assignmentReceiveModel;
    int isExpired,isClosed,maxGrade,passingGrade,hasOnlineStudentSubmission,hasGrading,subjectHasImage;

    public static AssignmentSubmissionDetailsFragment newInstance(String assignmentClass) {
        Bundle bundle = new Bundle();
        bundle.putString("assignment_class", assignmentClass);
        AssignmentSubmissionDetailsFragment fragment = new AssignmentSubmissionDetailsFragment();
        fragment.setArguments(bundle);
        return fragment;
    }

    private void readBundle(Bundle bundle) {
        if (bundle != null) {
            assignmentClass = bundle.getString("assignment_class");
            Gson gson = new Gson();
            assignmentReceiveModel = gson.fromJson(assignmentClass, AssignmentReceiveModel.class);

            assignmentTitle = assignmentReceiveModel.getAssignmentTitle();
            assignmentDescription = assignmentReceiveModel.getAssignmentDescription();
            isExpired = assignmentReceiveModel.getAssignmentIsExpired();
            isClosed = assignmentReceiveModel.getAssignmentIsClosed();
            maxGrade = assignmentReceiveModel.getMaxGrade();
            passingGrade = assignmentReceiveModel.getPassingGrade();

            hasOnlineStudentSubmission = assignmentReceiveModel.getAssignmentHasStudentOnlineSubmission();
            hasGrading = assignmentReceiveModel.getHasGrading();

            subjectTitle = assignmentReceiveModel.getSubjectTitle();
            subjectAbb = assignmentReceiveModel.getSubjectAbb();
            subjectHasImage = assignmentReceiveModel.getSubjectHasImage();
            subjectImageLink = assignmentReceiveModel.getSubjectImageLink();

            assignmentStartDate = assignmentReceiveModel.getAssignmentStartDate();
            assignmentEndDate = assignmentReceiveModel.getAssignmentExpiryDate();
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
        Log.d(TAG, "onCreate of fragment ");
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        layout = inflater.inflate(R.layout.fragment_assignment_details, container, false);
        Log.d("FragmentLifecycleTest", "onCreateView of fragment "+TAG);
        
        relativeLayoutRootLayout = layout.findViewById(R.id.root_layout);
        scrollView = layout.findViewById(R.id.scroll_view);
        linearLayoutMain = layout.findViewById(R.id.linear_layout_main);

        cardViewDetails = layout.findViewById(R.id.card_view_details);
        linearLayoutDetails = layout.findViewById(R.id.linear_layout_details);
        textInputLayoutTitle = layout.findViewById(R.id.text_input_layout_title);
        editTextTitle = layout.findViewById(R.id.edit_text_title);
        textInputLayoutDescription = layout.findViewById(R.id.text_input_layout_description);
        editTextDescription = layout.findViewById(R.id.edit_text_description);

        cardViewSettings = layout.findViewById(R.id.card_view_settings);
        checkBoxIsClosed = layout.findViewById(R.id.check_box_is_closed);
        checkBoxHasOnlineStudentSubmission = layout.findViewById(R.id.check_box_has_online_student_submission);
        checkBoxIsExpired = layout.findViewById(R.id.check_box_is_expired);

        cardViewScore = layout.findViewById(R.id.card_view_score);
        textViewScoreTitle = layout.findViewById(R.id.text_view_score_title);
        checkBoxHasGrading = layout.findViewById(R.id.check_box_has_grading);
        linearLayoutGrading = layout.findViewById(R.id.linear_layout_grading);
        textInputLayoutPassingGrade = layout.findViewById(R.id.text_input_layout_passing_grade);
        editTextPassingGrade = layout.findViewById(R.id.edit_text_passing_grade);
        textInputLayoutMaxGrade = layout.findViewById(R.id.text_input_layout_max_grade);
        editTextMaxGrade = layout.findViewById(R.id.edit_text_max_grade);

        cardViewAssignmentDateTime = layout.findViewById(R.id.card_view_assignment_date_time);
        textViewAssignmentDateTimeTag = layout.findViewById(R.id.text_view_assignment_date_time_title);
        textInputLayoutStartDate = layout.findViewById(R.id.text_input_layout_assignment_start_date);
        editTextStartDate = layout.findViewById(R.id.edit_text_assignment_start_date);
        textInputLayoutEndDate = layout.findViewById(R.id.text_input_layout_assignment_end_date);
        editTextEndDate = layout.findViewById(R.id.edit_text_assignment_end_date);

        cardViewSubject = layout.findViewById(R.id.card_view_subject);
        textViewSubjectTag = layout.findViewById(R.id.text_view_subject_tag);
        linearLayoutMainSubject = layout.findViewById(R.id.linear_layout_main_subject);
        relativeLayoutImageMainSubject = layout.findViewById(R.id.relative_layout_image_main_subject);
        relativeLayoutOuterCircleImageViewSubject = layout.findViewById(R.id.relative_layout_outer_circle_image_view_subject);
        circleImageViewPicSubject = layout.findViewById(R.id.circle_image_view_pic_subject);
        relativeLayoutInnerTextViewSubject = layout.findViewById(R.id.relative_layout_inner_text_view_subject);
        textViewAbbSubject = layout.findViewById(R.id.text_view_abb_subject);
        textViewSubjectTitle = layout.findViewById(R.id.text_view_subject_title);

        readBundle(getArguments());
        
        setViews(getActivity());
        // Inflate the layout for this fragment
        return layout;
    }

    private void setViews(Context context) {
        checkBoxHasOnlineStudentSubmission.setEnabled(false);
        checkBoxHasGrading.setEnabled(false);
        checkBoxIsExpired.setEnabled(false);
        checkBoxIsClosed.setEnabled(false);

        textInputLayoutTitle.setEnabled(false);
        textInputLayoutDescription.setEnabled(false);
        textInputLayoutPassingGrade.setEnabled(false);
        textInputLayoutMaxGrade.setEnabled(false);
        textInputLayoutStartDate.setEnabled(false);
        textInputLayoutEndDate.setEnabled(false);

        editTextTitle.setEnabled(false);
        editTextDescription.setEnabled(false);
        editTextPassingGrade.setEnabled(false);
        editTextMaxGrade.setEnabled(false);
        editTextStartDate.setEnabled(false);
        editTextEndDate.setEnabled(false);

        sharedPreferences = context.getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
        final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
        Log.d(TAG, "settingTheme " + String.valueOf(settingTheme));
        
        cardViewDetails.setCardBackgroundColor(ContextCompat.getColor(context,
                ColorProvider.ColorCardBackground()));
        textInputLayoutTitle.setCounterEnabled(true);
        textInputLayoutTitle.setErrorEnabled(true);
        textInputLayoutTitle.setCounterMaxLength(150);
        textInputLayoutTitle.setTypeface(mTypefaceHeading);

        editTextTitle.setTypeface(mTypefaceSubHeading);
        editTextTitle.setTextColor(ContextCompat.getColor(context,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutTitle.setHint("");
            editTextTitle.setHint("Assignment title");
            editTextTitle.setHintTextColor(ContextCompat.getColor(context,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextTitle.setHint("");
            textInputLayoutTitle.setHint("Assignment title");
        }

        textInputLayoutDescription.setCounterEnabled(true);
        textInputLayoutDescription.setErrorEnabled(true);
        textInputLayoutDescription.setCounterMaxLength(500);
        textInputLayoutDescription.setTypeface(mTypefaceHeading);

        editTextDescription.setTypeface(mTypefaceSubHeading);
        editTextDescription.setTextColor(ContextCompat.getColor(context,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutDescription.setHint("");
            editTextDescription.setHint("Assignment description");
            editTextDescription.setHintTextColor(ContextCompat.getColor(context,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextDescription.setHint("");
            textInputLayoutDescription.setHint("Assignment description");
        }

        cardViewSettings.setCardBackgroundColor(ContextCompat.getColor(context,
                ColorProvider.ColorCardBackground()));
        checkBoxHasOnlineStudentSubmission.setText("Assignment has online student submission");
        checkBoxHasOnlineStudentSubmission.setTextColor(ContextCompat.getColor(context,
                ColorProvider.ColorSecondaryText()));
        checkBoxHasOnlineStudentSubmission.setTypeface(mTypefaceHeading);

        checkBoxIsClosed.setText("Assignment is closed");
        checkBoxIsClosed.setTextColor(ContextCompat.getColor(context,
                ColorProvider.ColorSecondaryText()));
        checkBoxIsClosed.setTypeface(mTypefaceHeading);

        checkBoxIsExpired.setText("Assignment is expired");
        checkBoxIsExpired.setTextColor(ContextCompat.getColor(context,
                ColorProvider.ColorSecondaryText()));
        checkBoxIsExpired.setTypeface(mTypefaceHeading);

        cardViewSettings.setCardBackgroundColor(ContextCompat.getColor(context,
                ColorProvider.ColorCardBackground()));
        checkBoxHasGrading.setTextColor(ContextCompat.getColor(context,
                ColorProvider.ColorSecondaryText()));
        checkBoxHasGrading.setTypeface(mTypefaceHeading);

        textViewScoreTitle.setText("Grading - ");
        textViewScoreTitle.setTypeface(mTypefaceSubHeading);
        textViewScoreTitle.setTextColor(ContextCompat.getColor(textViewScoreTitle.getContext(), ColorProvider.ColorSecondaryText()));

        textInputLayoutMaxGrade.setCounterEnabled(true);
        textInputLayoutMaxGrade.setErrorEnabled(true);
        textInputLayoutMaxGrade.setCounterMaxLength(3);
        textInputLayoutMaxGrade.setTypeface(mTypefaceHeading);

        editTextMaxGrade.setTypeface(mTypefaceSubHeading);
        editTextMaxGrade.setTextColor(ContextCompat.getColor(context,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutMaxGrade.setHint("");
            editTextMaxGrade.setHint("Max grade");
            editTextMaxGrade.setHintTextColor(ContextCompat.getColor(context,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextMaxGrade.setHint("");
            textInputLayoutMaxGrade.setHint("Max grade");
        }

        textInputLayoutPassingGrade.setCounterEnabled(true);
        textInputLayoutPassingGrade.setErrorEnabled(true);
        textInputLayoutPassingGrade.setCounterMaxLength(3);
        textInputLayoutPassingGrade.setTypeface(mTypefaceHeading);

        editTextPassingGrade.setTypeface(mTypefaceSubHeading);
        editTextPassingGrade.setTextColor(ContextCompat.getColor(context,
                ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutPassingGrade.setHint("");
            editTextPassingGrade.setHint("Passing grade");
            editTextPassingGrade.setHintTextColor(ContextCompat.getColor(context,
                    ColorProvider.ColorSecondaryText()));
        } else {
            editTextPassingGrade.setHint("");
            textInputLayoutPassingGrade.setHint("Passing grade");
        }

        cardViewAssignmentDateTime.setCardBackgroundColor(ContextCompat.getColor(context, ColorProvider.ColorCardBackground()));
        textViewAssignmentDateTimeTag.setText("Assignment date and time - ");
        textViewAssignmentDateTimeTag.setTypeface(mTypefaceSubHeading);
        textViewAssignmentDateTimeTag.setTextColor(ContextCompat.getColor(textViewAssignmentDateTimeTag.getContext(),
                ColorProvider.ColorSecondaryText()));

        textInputLayoutStartDate.setCounterEnabled(true);
        textInputLayoutStartDate.setErrorEnabled(true);
        textInputLayoutStartDate.setCounterMaxLength(20);
        textInputLayoutStartDate.setTypeface(mTypefaceHeading);

        editTextStartDate.setTypeface(mTypefaceSubHeading);
        editTextStartDate.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutStartDate.setHint("");
            editTextStartDate.setHint("Start date");
            editTextStartDate.setHintTextColor(ContextCompat.getColor(context, ColorProvider.ColorSecondaryText()));
        } else {
            editTextStartDate.setHint("");
            textInputLayoutStartDate.setHint("Start date");
        }

        textInputLayoutEndDate.setCounterEnabled(true);
        textInputLayoutEndDate.setErrorEnabled(true);
        textInputLayoutEndDate.setCounterMaxLength(10);
        textInputLayoutEndDate.setTypeface(mTypefaceHeading);

        editTextEndDate.setTypeface(mTypefaceSubHeading);
        editTextEndDate.setTextColor(ContextCompat.getColor(context, ColorProvider.ColorPrimaryText()));
        if (settingTheme == 2) {
            textInputLayoutEndDate.setHint("");
            editTextEndDate.setHint("End date");
            editTextEndDate.setHintTextColor(ContextCompat.getColor(context, ColorProvider.ColorSecondaryText()));
        } else {
            editTextEndDate.setHint("");
            textInputLayoutEndDate.setHint("End date");
        }

        cardViewSubject.setCardBackgroundColor(ContextCompat.getColor(context,
                ColorProvider.ColorCardBackground()));
        textViewSubjectTag.setTypeface(mTypefaceSubHeading);
        textViewSubjectTag.setTextColor(ContextCompat.getColor(textViewSubjectTag.getContext(),
                ColorProvider.ColorSecondaryText()));
        textViewSubjectTitle.setTypeface(mTypefaceHeading);
        textViewSubjectTitle.setTextColor(ContextCompat.getColor(textViewSubjectTitle.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        if (!assignmentTitle.equalsIgnoreCase("")) {
            editTextTitle.setText(assignmentTitle);
        }

        if (!assignmentDescription.equalsIgnoreCase("")) {
            editTextDescription.setText(assignmentDescription);
        }


        if(editTextPassingGrade.getText().toString().isEmpty() ||
                Integer.parseInt(editTextPassingGrade.getText().toString()) == 0){
            editTextPassingGrade.setText(String.valueOf(passingGrade));
        }

        if(editTextMaxGrade.getText().toString().isEmpty() ||
                Integer.parseInt(editTextMaxGrade.getText().toString()) == 0){
            editTextMaxGrade.setText(String.valueOf(maxGrade));
        }

        if (!assignmentStartDate.equalsIgnoreCase("")) {
            editTextStartDate.setText(assignmentStartDate);
        }

        if (!assignmentEndDate.equalsIgnoreCase("")) {
            editTextEndDate.setText(assignmentEndDate);
        }

        if(hasOnlineStudentSubmission > 0){
            checkBoxHasOnlineStudentSubmission.setChecked(true);
        }else{
            checkBoxHasOnlineStudentSubmission.setChecked(false);
        }

        if(isClosed > 0){
            checkBoxIsClosed.setChecked(true);
        }else{
            checkBoxIsClosed.setChecked(false);
        }

        if(isExpired > 0){
            checkBoxIsExpired.setChecked(true);
        }else{
            checkBoxIsExpired.setChecked(false);
        }

        if(hasGrading > 0){
            checkBoxHasGrading.setChecked(true);
        }else{
            checkBoxHasGrading.setChecked(false);
        }

        if(subjectHasImage > 0){
            relativeLayoutOuterCircleImageViewSubject.setVisibility(View.VISIBLE);
            circleImageViewPicSubject.setVisibility(View.VISIBLE);

            relativeLayoutInnerTextViewSubject.setVisibility(View.GONE);
            textViewAbbSubject.setVisibility(View.GONE);

            if (subjectImageLink != null) {
                if (subjectImageLink.endsWith("gif")) {
                    Glide.with(context)
                            .load(subjectImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicSubject);
                } else {
                    Glide.with(context)
                            .asBitmap()
                            .load(subjectImageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(circleImageViewPicSubject);
                }
            } else {
                // make sure Glide doesn't load anything into context view until told otherwise
                Glide.with(circleImageViewPicSubject.getContext()).clear(
                        circleImageViewPicSubject.getRootView());
                // remove the placeholder (optional); read comments below
                circleImageViewPicSubject.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
            circleImageViewPicSubject.setBorderColor(ContextCompat.getColor(context,
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            circleImageViewPicSubject.setBorderWidth(CIRCLE_STROKE_MEDIUM);

        }else{
            relativeLayoutOuterCircleImageViewSubject.setVisibility(View.GONE);
            circleImageViewPicSubject.setVisibility(View.GONE);

            relativeLayoutInnerTextViewSubject.setVisibility(View.VISIBLE);
            textViewAbbSubject.setVisibility(View.VISIBLE);

            textViewAbbSubject.setText(subjectAbb);
            textViewAbbSubject.setTypeface(mTypefaceHeading);
            textViewAbbSubject.setTextColor(ContextCompat.getColor(textViewAbbSubject.getContext(),R.color.ColorWhite));
            relativeLayoutInnerTextViewSubject.setBackground(ContextCompat.getDrawable(relativeLayoutInnerTextViewSubject.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            textViewAbbSubject.setBackground(ContextCompat.getDrawable(textViewAbbSubject.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
        }

        textViewSubjectTitle.setText(subjectTitle);
        textViewSubjectTitle.setTypeface(mTypefaceHeading);
        textViewSubjectTitle.setTextColor(ContextCompat.getColor(textViewSubjectTitle.getContext(),
                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        textViewSubjectTag.setText("Subject - ");
        textViewSubjectTag.setTypeface(mTypefaceSubHeading);
        textViewSubjectTag.setTextColor(ContextCompat.getColor(textViewSubjectTag.getContext(),
                ColorProvider.ColorSecondaryText()));
    }
    
    @Override
    public void onResume() {
        super.onResume();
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
}
