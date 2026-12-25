package in.thinktek.aayaa.adapter.viewPagerAdapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import in.thinktek.aayaa.ui.fragment.attendance.my.AttendanceEmployeeFragment;
import in.thinktek.aayaa.ui.fragment.attendance.my.AttendanceStudentFragment;
import in.thinktek.aayaa.ui.fragment.desk.AchievementsMyFragment;
import in.thinktek.aayaa.ui.fragment.desk.assignment.AssignmentsReceiveFragment;
import in.thinktek.aayaa.ui.fragment.evaluate.EmployeeAttendanceEvaluationFragment;
import in.thinktek.aayaa.ui.fragment.evaluate.EmployeePerformanceReviewsFragment;
import in.thinktek.aayaa.ui.fragment.evaluate.TeacherFeedbackEvaluationFragment;
import in.thinktek.aayaa.ui.fragment.evaluate.TeacherGoalsEvaluationFragment;
import in.thinktek.aayaa.ui.fragment.evaluate.TeacherSubjectEvaluationFragment;
import in.thinktek.aayaa.ui.fragment.evaluate.student.StudentAttendanceEvaluationFragment;
import in.thinktek.aayaa.ui.fragment.evaluate.student.StudentFeedbackEvaluationFragment;
import in.thinktek.aayaa.ui.fragment.evaluate.student.StudentGoalsEvaluationFragment;
import in.thinktek.aayaa.ui.fragment.evaluate.student.StudentNewsArticlesFragment;
import in.thinktek.aayaa.ui.fragment.evaluate.student.StudentSubjectEvaluationFragment;
import in.thinktek.aayaa.ui.fragment.examSection.ExamSectionMainExamResultsFragment;
import in.thinktek.aayaa.ui.fragment.examSection.ExamSectionResultsFragment;
import in.thinktek.aayaa.ui.fragment.examSection.ResultsMainStudentFragment;
import in.thinktek.aayaa.ui.fragment.examSection.ResultsStudentFragment;
import in.thinktek.aayaa.ui.fragment.feedback.FeedbackDoubtsFragment;
import in.thinktek.aayaa.ui.fragment.feedback.FeedbackResultsFragment;
import in.thinktek.aayaa.ui.fragment.workflow.WorkflowPlansFragment;
import in.thinktek.aayaa.ui.fragment.workflow.WorkflowTasksFragment;


/**
 * Created by Shamik on 01-07-2016.
 */

public class ViewPagerEvaluateDetailsAdapter extends FragmentPagerAdapter {
    CharSequence[] tabTitles; // This will Store the tabTitles of the Tabs which are Going to be passed when ViewPagerMainActivityAdapter is created
    int numbOfTabs, selectId; // Store the number of tabs, this will also be passed when the ViewPagerMainActivityAdapter is created
    String type;

    // Build a Constructor and assign the passed Values to appropriate values in the class
    public ViewPagerEvaluateDetailsAdapter(FragmentManager fm, CharSequence[] mTitles,
                                           int NumbOfTabs, String type, int selectId) {
        super(fm);
        this.tabTitles = mTitles;
        this.numbOfTabs = NumbOfTabs;
        this.type = type;
        this.selectId = selectId;
    }

    //This method return the fragment for the every position in the View Pager
    @NonNull
    @Override
    public Fragment getItem(int position) {
        switch (type) {
            case "student": {
                switch (position) {
                    case 0:
                        /*Results*/
                        return ResultsStudentFragment.newInstance(type, selectId);
                    case 1:
                        /*Main Results*/
                        return ResultsMainStudentFragment.newInstance(type, selectId);
                    case 2:
                        /*Student Goals*/
                        return StudentGoalsEvaluationFragment.newInstance(type, selectId);
                    case 3:
                        /*Subject Evaluations*/
                        return StudentSubjectEvaluationFragment.newInstance(type, selectId);
                    case 4:
                        /*Feedback Evaluation*/
                        return StudentFeedbackEvaluationFragment.newInstance(type, selectId);
                    case 5:
                        /*Feedback Doubts*/
                        return FeedbackDoubtsFragment.newInstance(type, selectId);
                    case 6:
                        /*My Attendance*/
                        return AttendanceStudentFragment.newInstance(selectId);
                    case 7:
                        /*Attendance Evaluation*/
                        return StudentAttendanceEvaluationFragment.newInstance(selectId);
                    case 8:
                        /*Assignments*/
                        return AssignmentsReceiveFragment.newInstance(selectId, type);
                    case 9:
                        /*Achievements*/
                        return AchievementsMyFragment.newInstance(type, selectId);
                    case 10:
                        /*News Article*/
                        return StudentNewsArticlesFragment.newInstance(type, selectId);  // Principals

                }
            }break;

            case "teacher": {
                switch (position) {
                    case 0:
                        /*Subject Evaluation*/
                        return TeacherSubjectEvaluationFragment.newInstance(selectId);
                    case 1:
                        /*Feedback Evaluation*/
                        return TeacherFeedbackEvaluationFragment.newInstance(selectId,type);
                    case 2:
                        /*Results*/
                        return new ExamSectionResultsFragment();
                    case 3:
                        /*Main results*/
                        return new ExamSectionMainExamResultsFragment();
                    case 4:
                        /*Teacher Goals*/
                        return TeacherGoalsEvaluationFragment.newInstance(selectId);
                    case 5:
                        /*Attendance*/
                        return AttendanceEmployeeFragment.newInstance(selectId,type);
                    case 6:
                        /*Attendance Evaluations*/
                        return EmployeeAttendanceEvaluationFragment.newInstance(selectId,type);
                    case 7:
                        /*Performance Evaluations*/
                        return EmployeePerformanceReviewsFragment.newInstance(type,selectId,0);
                    case 8:
                        /*Assign*/
                        return WorkflowTasksFragment.newInstance(selectId,type);
                    case 9:
                        /*Plan*/
                        return WorkflowPlansFragment.newInstance(selectId,type);
                    case 10:
                        /*Feedback*/
                        return FeedbackResultsFragment.newInstance(selectId,type);
                    case 11:
                        /*Feedback doubts*/
                        return FeedbackDoubtsFragment.newInstance(type, selectId);
                    case 12:
                        /*Feedback doubts*/
                        return AchievementsMyFragment.newInstance(type, selectId);
                }
            }break;

            case "staff":
            case "principal": {
                switch (position) {
                    case 0:
                        /*Attendance*/
                        return AttendanceEmployeeFragment.newInstance(selectId,type);
                    case 1:
                        /*Attendance Evaluations*/
                        return EmployeeAttendanceEvaluationFragment.newInstance(selectId,type);
                    case 2:
                        /*Performance Evaluations*/
                        return EmployeePerformanceReviewsFragment.newInstance(type,selectId,0);
                    case 3:
                        /*Assign*/
                        return WorkflowTasksFragment.newInstance(selectId,type);
                    case 4:
                        /*Plan*/
                        return WorkflowPlansFragment.newInstance(selectId,type);
                }
            }break;
        }
        return null;
    }

    // This method return the titles for the Tabs in the Tab
    @Override
    public CharSequence getPageTitle(int position) {
        return tabTitles[position];
    }

    // This method return the Number of tabs for the tabs Strip

    @Override
    public int getCount() {
        return numbOfTabs;
    }
}
