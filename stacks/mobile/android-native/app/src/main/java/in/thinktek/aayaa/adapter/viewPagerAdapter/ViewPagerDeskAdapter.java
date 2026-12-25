package in.thinktek.aayaa.adapter.viewPagerAdapter;

import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.ui.fragment.attendance.my.AttendanceEmployeeFragment;
import in.thinktek.aayaa.ui.fragment.attendance.my.AttendanceStudentFragment;
import in.thinktek.aayaa.ui.fragment.desk.AchievementsMyFragment;
import in.thinktek.aayaa.ui.fragment.desk.HolidaysFragment;
import in.thinktek.aayaa.ui.fragment.desk.LecturesMyFragment;
import in.thinktek.aayaa.ui.fragment.desk.SessionsMyFragment;
import in.thinktek.aayaa.ui.fragment.guestSchool.NoticesMyFragment;
import in.thinktek.aayaa.ui.fragment.schoolUsers.SchoolUsersStudentsFragment;
import in.thinktek.aayaa.ui.fragment.timetable.TimetableMyTimetableFragment;


/**
 * Created by Shamik on 01-07-2016.
 */

public class ViewPagerDeskAdapter extends FragmentPagerAdapter {
    CharSequence Titles[]; // This will Store the tabTitles of the Tabs which are Going to be passed when ViewPagerMainActivityAdapter is created
    int NumbOfTabs; // Store the number of tabs, this will also be passed when the ViewPagerMainActivityAdapter is created
    public static final String TAG = ViewPagerDeskAdapter.class.getSimpleName();

    // Build a Constructor and assign the passed Values to appropriate values in the class
    public ViewPagerDeskAdapter(FragmentManager fm, CharSequence mTitles[], int mNumbOfTabsumb) {
        super(fm);

        this.Titles = mTitles;
        this.NumbOfTabs = mNumbOfTabsumb;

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
                    case 0:
                        return new TimetableMyTimetableFragment();
                    case 1:
                        return AttendanceStudentFragment.newInstance(USER_ACCOUNT_ID);
                    case 2:
                        return AchievementsMyFragment.newInstance("student", USER_ACCOUNT_ID);
                    case 3:
                        return new LecturesMyFragment();
                    case 4:
                        return new SessionsMyFragment();
                    case 5:
                        return HolidaysFragment.newInstance(8);
                    case 6:
                        return new in.thinktek.aayaa.ui.fragment.attendance.AttendanceDefaultersListFragment();
                }
            }

            case "Teacher":
            case "TeacherTypeA": {
                switch (position) {
                    case 0:
                        return new NoticesMyFragment();
                    case 1:
                        return new TimetableMyTimetableFragment();
                    case 2:
                        return new LecturesMyFragment();
                    case 3:
                        return new SessionsMyFragment();
                    case 4:
                        return AttendanceEmployeeFragment.newInstance(USER_ACCOUNT_ID,USER_SUB_ACCOUNT_TYPE);
                    case 5:
                        return AchievementsMyFragment.newInstance("teacher", USER_ACCOUNT_ID);
                    case 6:
                        return HolidaysFragment.newInstance(8);
                    case 7:
                        return SchoolUsersStudentsFragment.newInstance("EvaluateDetailsActivity");
                }
            }

            case "TeacherTypeB": {
                switch (position) {
                    case 0:
                        return new NoticesMyFragment();
                    case 1:
                        return new TimetableMyTimetableFragment();
                    case 2:
                        return new LecturesMyFragment();
                    case 3:
                        return new SessionsMyFragment();
                    case 4:
                        return AttendanceEmployeeFragment.newInstance(USER_ACCOUNT_ID,USER_SUB_ACCOUNT_TYPE);
                    case 5:
                        return AchievementsMyFragment.newInstance("teacher", USER_ACCOUNT_ID);
                    case 6:
                        return HolidaysFragment.newInstance(8);
                }
            }

            case "Principal": {
                switch (position) {
                    case 0:
                        return new NoticesMyFragment();
                    case 1:
                        return AttendanceEmployeeFragment.newInstance(USER_ACCOUNT_ID,USER_SUB_ACCOUNT_TYPE);
                    case 2:
                        return HolidaysFragment.newInstance(8);
                    case 3:
                        return new in.thinktek.aayaa.ui.fragment.attendance.AttendanceDefaultersListFragment();
                }
            }

            case "ExStudent":
            case "ExStudentMale":
            case "ExStudentFemale":
            case "Guest":
            case "SchoolAdmin": {
                /*Do Nothing */
            }
            break;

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
