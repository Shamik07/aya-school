package in.thinktek.aayaa.adapter.viewPagerAdapter;

import static in.thinktek.aayaa.tools.AppConstants.IS_CLASS_TEACHER;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;


/**
 * Created by Shamik on 01-07-2016.
 */

public class ViewPagerAttendanceAdapter extends FragmentPagerAdapter {
    CharSequence Titles[]; // This will Store the tabTitles of the Tabs which are Going to be passed when ViewPagerMainActivityAdapter is created
    int NumbOfTabs; // Store the number of tabs, this will also be passed when the ViewPagerMainActivityAdapter is created

    // Build a Constructor and assign the passed Values to appropriate values in the class
    public ViewPagerAttendanceAdapter(FragmentManager fm, CharSequence mTitles[], int mNumbOfTabs) {
        super(fm);
        this.Titles = mTitles;
        this.NumbOfTabs = mNumbOfTabs;
    }

    //This method return the fragment for the every position in the View Pager
    @Override
    public Fragment getItem(int position) {
        switch (USER_ACCOUNT_TYPE) {
            case "teacher": {
                if(IS_CLASS_TEACHER) {
                    switch (position) {
                        case 0:
                            return new in.thinktek.aayaa.ui.fragment.attendance.AttendanceStudentDailyFragment(); // AttendanceStudentLectureFragment
                        case 1:
                            return new in.thinktek.aayaa.ui.fragment.attendance.AttendanceStudentLectureFragment();  // AttendanceStudentLectureFragment
                        case 2:
                            return new in.thinktek.aayaa.ui.fragment.attendance.AttendanceAbsenteeFragment();  // AttendanceAbsenteeFragment
                        case 3:
                            return new in.thinktek.aayaa.ui.fragment.attendance.AttendanceDefaultersListFragment();  // AttendanceDefaultersListFragment
                    }
                }else{
                    switch (position) {
                        case 0:
                            return new in.thinktek.aayaa.ui.fragment.attendance.AttendanceStudentLectureFragment(); // AttendanceStudentLectureFragment
                        case 1:
                            return new in.thinktek.aayaa.ui.fragment.attendance.AttendanceAbsenteeFragment();  // AttendanceAbsenteeFragment
                        case 2:
                            return new in.thinktek.aayaa.ui.fragment.attendance.AttendanceDefaultersListFragment();  // AttendanceDefaultersListFragment
                    }
                }
            }break;

            case "schooladmin": {
                switch (position) {
                    case 0:
                        return new in.thinktek.aayaa.ui.fragment.attendance.AttendanceStudentDailyFragment(); // AttendanceStudentLectureFragment
                    case 1:
                        return new in.thinktek.aayaa.ui.fragment.attendance.AttendanceStudentLectureFragment(); // AttendanceStudentLectureFragment
                    case 2:
                        return new in.thinktek.aayaa.ui.fragment.attendance.AttendanceEmployeeDailyFragment();  // AttendanceEmployeeDailyFragment
                    case 3:
                        return new in.thinktek.aayaa.ui.fragment.attendance.AttendanceEmployeeHourlyFragment();  // AttendanceEmployeeHourlyFragment
                    case 4:
                        return new in.thinktek.aayaa.ui.fragment.attendance.AttendanceAbsenteeFragment(); // AttendanceAbsenteeFragment
                    case 5:
                        return new in.thinktek.aayaa.ui.fragment.attendance.AttendanceDefaultersListFragment();  // AttendanceDefaultersListFragment
                }
            }break;

            case "staff": {
                switch (position) {
                    case 0:
                        return new in.thinktek.aayaa.ui.fragment.attendance.AttendanceEmployeeDailyFragment();  // AttendanceEmployeeDailyFragment
                    case 1:
                        return new in.thinktek.aayaa.ui.fragment.attendance.AttendanceEmployeeHourlyFragment();  // AttendanceEmployeeHourlyFragment
                    case 2:
                        return new in.thinktek.aayaa.ui.fragment.attendance.AttendanceAbsenteeFragment();  // AttendanceAbsenteeFragment
                    case 3:
                        return new in.thinktek.aayaa.ui.fragment.attendance.AttendanceDefaultersListFragment();  // AttendanceDefaultersListFragment
                }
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
