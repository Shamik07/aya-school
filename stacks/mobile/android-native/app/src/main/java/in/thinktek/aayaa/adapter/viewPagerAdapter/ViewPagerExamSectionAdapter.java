package in.thinktek.aayaa.adapter.viewPagerAdapter;

import static in.thinktek.aayaa.tools.AppConstants.IS_CLASS_TEACHER;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.ui.fragment.examSection.ExamPracticeStudentFragment;
import in.thinktek.aayaa.ui.fragment.examSection.ExamSectionExamCoachNotificationsFragment;
import in.thinktek.aayaa.ui.fragment.examSection.ExamSectionExamsFragment;
import in.thinktek.aayaa.ui.fragment.examSection.ExamSectionMainExamResultsFragment;
import in.thinktek.aayaa.ui.fragment.examSection.ExamSectionMainExamsFragment;
import in.thinktek.aayaa.ui.fragment.examSection.ExamSectionResultsFragment;
import in.thinktek.aayaa.ui.fragment.examSection.ExamsStudentFragment;
import in.thinktek.aayaa.ui.fragment.examSection.ResultsMainStudentFragment;
import in.thinktek.aayaa.ui.fragment.examSection.ResultsPracticeStudentFragment;
import in.thinktek.aayaa.ui.fragment.examSection.ResultsStudentFragment;
import in.thinktek.aayaa.ui.fragment.library.LessonPlanQuestionBankSubjectsFragment;


/**
 * Created by Shamik on 01-07-2016.
 */

public class ViewPagerExamSectionAdapter extends FragmentPagerAdapter {
    CharSequence Titles[]; // This will Store the tabTitles of the Tabs which are Going to be passed when ViewPagerMainActivityAdapter is created
    int NumbOfTabs; // Store the number of tabs, this will also be passed when the ViewPagerMainActivityAdapter is created

    // Build a Constructor and assign the passed Values to appropriate values in the class
    public ViewPagerExamSectionAdapter(FragmentManager fm, CharSequence mTitles[], int NumbOfTabs) {
        super(fm);

        this.Titles = mTitles;
        this.NumbOfTabs = NumbOfTabs;

    }

    //This method return the fragment for the every position in the View Pager
    @Override
    public Fragment getItem(int position) {
        switch (AppConstants.USER_SUB_ACCOUNT_TYPE) {
            case "Student":
            case "MaleStudent":
            case "FemaleStudent":
            case "MaleStudentSr":
            case "FemaleStudentSr":
            case "Guardian":
            case "GuardianTypeA":
            case "GuardianTypeB": {
                switch (position) {
                    case 0: /* Exams */
                        return new ExamsStudentFragment();
                    case 1:
                        return ResultsMainStudentFragment.newInstance("my", USER_ACCOUNT_ID);
                    case 2: /* Results */
                        return ResultsStudentFragment.newInstance("my", USER_ACCOUNT_ID);
                    case 3: /* Exam Coach */
                        return new ExamSectionExamCoachNotificationsFragment();
                    case 4: /* Practice Exam */
                        return new ExamPracticeStudentFragment();
                    case 5: /* Practice Results */
                        return ResultsPracticeStudentFragment.newInstance("my", USER_ACCOUNT_ID);
                }
            }

            case "SchoolAdmin": {
                switch (position) {
                    case 0:/* Main Exams */
                        return new ExamSectionMainExamsFragment();
                    case 1:/* Exams */
                        return new ExamSectionExamsFragment();
                    case 2:/* Exams Coach */
                        return new ExamSectionExamCoachNotificationsFragment();
                    case 3:/* Main Exams Results */
                        return new ExamSectionMainExamResultsFragment();
                    case 4:/* Exams Results */
                        return new ExamSectionResultsFragment();
                    case 5:/* Question Bank */
                        return LessonPlanQuestionBankSubjectsFragment.newInstance(2);
                }
            }

            case "Teacher":
            case "TeacherTypeA":
            case "TeacherTypeB":{
                if(IS_CLASS_TEACHER) {
                    switch (position) {
                        case 0:/* Main Exams */
                            return new ExamSectionMainExamsFragment();
                        case 1:/* Exams */
                            return new ExamSectionExamsFragment();
                        case 2:/* Exams Coach */
                            return new ExamSectionExamCoachNotificationsFragment();
                        case 3:/* Main Exams Results */
                            return new ExamSectionMainExamResultsFragment();
                        case 4:/* Exams Results */
                            return new ExamSectionResultsFragment();
                        case 5:/* Question Bank */
                            return LessonPlanQuestionBankSubjectsFragment.newInstance(2);
                    }
                }else{
                    switch (position) {
                        case 0:/* Exams */
                            return new ExamSectionExamsFragment();
                        case 1:/* Exams Coach */
                            return new ExamSectionExamCoachNotificationsFragment();
                        case 2:/* Exams Results */
                            return new ExamSectionResultsFragment();
                        case 3:/* Question Bank */
                            return LessonPlanQuestionBankSubjectsFragment.newInstance(2);
                    }
                }
            }

            case "Staff":
            case "StaffTypeA":
            case "StaffTypeB":
            case "StaffTypeC":
            case "StaffTypeD":
            case "Principal":
            case "Trustee":
            {
                /*Do Nothing */
            }break;

            case "ExStudent":
            case "ExStudentMale":
            case "ExStudentFemale":
            case "Guest":
            {
                /*Do Nothing */
            }break;
        }
        return null;
    }

    // This method return the titles for the Tabs in the Tab
    @Override
    public CharSequence getPageTitle(int position) {
        return Titles[position];
    }

    // This method return the Number of tabs for the tabs Strip

    @Override
    public int getCount() {
        return NumbOfTabs;
    }
}
