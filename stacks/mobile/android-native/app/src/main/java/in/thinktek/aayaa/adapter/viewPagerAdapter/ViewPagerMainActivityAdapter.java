package in.thinktek.aayaa.adapter.viewPagerAdapter;

import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.ui.ErrorFragment;
import in.thinktek.aayaa.ui.fragment.ClientRequestsFragment;
import in.thinktek.aayaa.ui.fragment.attendance.AttendanceAbsenteeFragment;
import in.thinktek.aayaa.ui.fragment.attendance.my.AttendanceEmployeeFragment;
import in.thinktek.aayaa.ui.fragment.desk.HolidaysFragment;
import in.thinktek.aayaa.ui.fragment.desk.RequestsFragment;
import in.thinktek.aayaa.ui.fragment.desk.assignment.AssignmentsGiveFragment;
import in.thinktek.aayaa.ui.fragment.desk.assignment.AssignmentsReceiveFragment;
import in.thinktek.aayaa.ui.fragment.evaluate.EmployeePerformanceReviewMonthsFragment;
import in.thinktek.aayaa.ui.fragment.examSection.ResultsStudentFragment;
import in.thinktek.aayaa.ui.fragment.feedback.FeedbackDoubtsFragment;
import in.thinktek.aayaa.ui.fragment.feedback.FeedbackGiveFragment;
import in.thinktek.aayaa.ui.fragment.feedback.FeedbackResultsFragment;
import in.thinktek.aayaa.ui.fragment.finances.SalariesMonthlyFragment;
import in.thinktek.aayaa.ui.fragment.guestSchool.NoticesMyFragment;
import in.thinktek.aayaa.ui.fragment.home.ClassFragment;
import in.thinktek.aayaa.ui.fragment.home.DashboardFragment;
import in.thinktek.aayaa.ui.fragment.home.EandRStudentFragment;
import in.thinktek.aayaa.ui.fragment.home.EandRTeacherPrincipalFragment;
import in.thinktek.aayaa.ui.fragment.home.GoogleSchoolsFragment;
import in.thinktek.aayaa.ui.fragment.home.GuestListOfSchoolsFragment;
import in.thinktek.aayaa.ui.fragment.home.GuestMapOfSchoolsFragment;
import in.thinktek.aayaa.ui.fragment.home.NotificationsFragment;
import in.thinktek.aayaa.ui.fragment.home.OverviewFragment;
import in.thinktek.aayaa.ui.fragment.home.TandAStudentFragment;
import in.thinktek.aayaa.ui.fragment.home.TandATeacherFragment;
import in.thinktek.aayaa.ui.fragment.home.VacanciesNearMeFragment;
import in.thinktek.aayaa.ui.fragment.social.ChatListFragment;
import in.thinktek.aayaa.ui.fragment.social.EventsFragment;
import in.thinktek.aayaa.ui.fragment.social.NewsCampusBuzzViewFragment;
import in.thinktek.aayaa.ui.fragment.social.NewsSchoolNewsViewFragment;
import in.thinktek.aayaa.ui.fragment.timetable.TimetableSchoolUpcomingFragment;


/**
 * Created by Shamik on 01-07-2016.
 */

public class ViewPagerMainActivityAdapter extends FragmentPagerAdapter {
    CharSequence[] Titles; // This will Store the tabTitles of the Tabs which are Going to be passed when ViewPagerMainActivityAdapter is created
    int NumbOfTabs; // Store the number of tabs, this will also be passed when the ViewPagerMainActivityAdapter is created
    public static final String TAG = ViewPagerMainActivityAdapter.class.getSimpleName();

    // Build a Constructor and assign the passed Values to appropriate values in the class
    /*public ViewPagerMainActivityAdapter(FragmentManager fm, CharSequence[] mTitles, int NumbOfTabs) {
        super(fm);
        this.Titles = mTitles;
        this.NumbOfTabs = NumbOfTabs;

    }*/

    public ViewPagerMainActivityAdapter(@NonNull FragmentManager fm, CharSequence[] mTitles, int NumbOfTabs) {
        super(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
        this.Titles = mTitles;
        this.NumbOfTabs = NumbOfTabs;
    }

    //This method return the fragment for the every position in the View Pager
    @NonNull
    @Override
    public Fragment getItem(int position) {
        switch (AppConstants.USER_SUB_ACCOUNT_TYPE) {
            case "Student":
            case "MaleStudent":
            case "FemaleStudent":
            case "MaleStudentSr":
            case "FemaleStudentSr": {
                switch (position) {
                    case 0:
                        return new TandAStudentFragment();
                    case 1:
                        return new FeedbackGiveFragment();
                    case 2:
                        return AssignmentsReceiveFragment.newInstance(USER_ACCOUNT_ID, "student");
                    case 3:
                        return new EandRStudentFragment();
                    case 4:
                        return new NotificationsFragment();
                }
            }

            case "Teacher":
            case "TeacherTypeA": {
                switch (position) {
                    case 0:
                        return new TandATeacherFragment();
                    case 1:
                       return new ClassFragment();
                    case 2:
                        return FeedbackResultsFragment.newInstance(USER_ACCOUNT_ID,"my");
                    case 3:
                        return FeedbackDoubtsFragment.newInstance("all", 0);
                    case 4:
                        return new AssignmentsGiveFragment();
                    case 5:
                        return new EandRTeacherPrincipalFragment();
                    case 6:
                       return new NotificationsFragment();
                }
            }

            case "TeacherTypeB": {
                switch (position) {
                    case 0:
                        return new TandATeacherFragment();
                    case 1:
                        return FeedbackResultsFragment.newInstance(USER_ACCOUNT_ID,"my");
                    case 2:
                        return FeedbackDoubtsFragment.newInstance("all", 0);
                    case 3:
                        return new AssignmentsGiveFragment();
                    case 4:
                        return new EandRTeacherPrincipalFragment();
                    case 5:
                        return new NotificationsFragment();
                }
            }

            case "Guardian":
            case "GuardianTypeA": {
                switch (position) {
                    case 0:
                        return new TandAStudentFragment();
                    case 1:
                        return new FeedbackGiveFragment();
                    case 2:
                        return AssignmentsReceiveFragment.newInstance(USER_ACCOUNT_ID, "student");
                    case 3:
                        return new EandRStudentFragment();
                    case 4:
                        return new NotificationsFragment();
                }
            }

            case "GuardianTypeB": {
                switch (position) {
                    case 0:
                        return new TandAStudentFragment();
                    case 2:
                        return new AssignmentsReceiveFragment();
                    case 3:
                        return new EandRStudentFragment();
                    case 4:
                        return new NotificationsFragment();
                }
            }

            case "Staff":
            case "StaffTypeA": {
                switch (position) {
                    case 0:
                        return AttendanceEmployeeFragment.newInstance(USER_ACCOUNT_ID, USER_SUB_ACCOUNT_TYPE);
                    case 1:
                        return new NoticesMyFragment();
                    case 2:
                        return HolidaysFragment.newInstance(8);
                    case 3:
                        return new NotificationsFragment();
                }
            }

            case "StaffTypeB": {
                switch (position) {
                    case 0:
                        return AttendanceEmployeeFragment.newInstance(USER_ACCOUNT_ID, USER_SUB_ACCOUNT_TYPE);
                    case 1:
                        return new NoticesMyFragment();
                    case 2:
                        return HolidaysFragment.newInstance(8);
                    case 3:
                        return RequestsFragment.newInstance(position, "school_hr_requests");
                    case 4:
                        return RequestsFragment.newInstance(position, "school_leave_applications");
                    case 5:
                        return new EmployeePerformanceReviewMonthsFragment();
                    case 6:
                        return new NotificationsFragment();
                }
            }

            case "StaffTypeC": {
                switch (position) {
                    case 0:
                        return AttendanceEmployeeFragment.newInstance(USER_ACCOUNT_ID, USER_SUB_ACCOUNT_TYPE);
                    case 1:
                        return new NoticesMyFragment();
                    case 2:
                        return HolidaysFragment.newInstance(8);
                    case 3:
                        return new SalariesMonthlyFragment();
                    case 4:
                        return new NotificationsFragment();
                }
            }

            case "StaffTypeD": {
                switch (position) {
                    case 0:
                        return AttendanceEmployeeFragment.newInstance(USER_ACCOUNT_ID, USER_SUB_ACCOUNT_TYPE);
                    case 1:
                        return new NoticesMyFragment();
                    case 2:
                        return HolidaysFragment.newInstance(8);
                    case 3:
                        return new SalariesMonthlyFragment();
                    case 4:
                        return RequestsFragment.newInstance(position, "school_hr_requests");
                    case 5:
                        return RequestsFragment.newInstance(position, "school_leave_applications");
                    case 6:
                        return new EmployeePerformanceReviewMonthsFragment();
                    case 7:
                        return new NotificationsFragment();
                }
            }

            case "Principal": {
                switch (position) {
                    case 0:
                        return new TimetableSchoolUpcomingFragment();
                    case 1:
                        return new EandRTeacherPrincipalFragment();
                    case 2:
                        return new AttendanceAbsenteeFragment();
                    case 3:
                        return new NotificationsFragment();
                }
            }

            case "ExStudent":
            case "ExStudentMale":
            case "ExStudentFemale": {
                switch (position) {
                    case 0:
                        return new NewsSchoolNewsViewFragment();
                    case 1:
                        return new EventsFragment();
                    case 2:
                        return new ChatListFragment();
                    case 3:
                        return ResultsStudentFragment.newInstance("my", USER_ACCOUNT_ID);
                    case 4:
                        return new NotificationsFragment();
                }
            }

            case "Guest": {
                switch (position) {
                    case 0:
                        return new GuestMapOfSchoolsFragment();
                    case 1:
                        return new GuestListOfSchoolsFragment();
                    case 2:
                        return new VacanciesNearMeFragment();
                    case 3:
                        return new NotificationsFragment();
                    case 4:
                        return new NewsCampusBuzzViewFragment();
                    case 5:
                        return new EventsFragment();
                }
            }

            case "Trustee": {
                switch (position) {
                    case 0:
                        return new OverviewFragment();
                    case 1:
                        return new EandRStudentFragment();
                    case 2:
                        return new AttendanceAbsenteeFragment();
                    case 3:
                        return new NotificationsFragment();
                }
            }

            case "SchoolAdmin": {
                switch (position) {
                    case 0: {
                        return new OverviewFragment();
                    }
                    case 1: {
                        return new DashboardFragment();
                    }
                    case 2: {
                        return new NotificationsFragment();
                    }
                }
            }

            case "Main": {
                switch (position) {
                    case 0:
                        return ClientRequestsFragment.newInstance(9);
                    case 1:
                        return new in.thinktek.aayaa.ui.fragment.home.ClientReminderNotesFragment();
                    case 2:
                        return new GoogleSchoolsFragment();
                    case 3:
                        return new in.thinktek.aayaa.ui.fragment.home.OverviewFragment();
                    case 4:
                        return new NotificationsFragment();
                }
            }
        }
        return new ErrorFragment();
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
