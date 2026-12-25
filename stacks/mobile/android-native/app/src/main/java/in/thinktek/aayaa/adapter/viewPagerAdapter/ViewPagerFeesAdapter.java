package in.thinktek.aayaa.adapter.viewPagerAdapter;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.ui.fragment.fees.FeesCourseYearlyFragment;
import in.thinktek.aayaa.ui.fragment.fees.FeesListFragment;
import in.thinktek.aayaa.ui.fragment.fees.FeesPaidFragment;
import in.thinktek.aayaa.ui.fragment.fees.FeesPendingFragment;
import in.thinktek.aayaa.ui.fragment.fees.FeesStudentPaidFragment;
import in.thinktek.aayaa.ui.fragment.fees.FeesStudentPendingFragment;
import in.thinktek.aayaa.ui.fragment.schoolUsers.SchoolUsersStudentsFragment;


/**
 * Created by Shamik on 01-07-2016.
 */

public class ViewPagerFeesAdapter extends FragmentPagerAdapter {
    CharSequence Titles[]; // This will Store the tabTitles of the Tabs which are Going to be passed when ViewPagerMainActivityAdapter is created
    int NumbOfTabs; // Store the number of tabs, this will also be passed when the ViewPagerMainActivityAdapter is created
    int studentId;
    String type;

    // Build a Constructor and assign the passed Values to appropriate values in the class
    public ViewPagerFeesAdapter(FragmentManager fm, CharSequence mTitles[], int NumbOfTabs, String type, int studentId) {
        super(fm);

        this.Titles = mTitles;
        this.NumbOfTabs = NumbOfTabs;
        this.type = type;
        this.studentId = studentId;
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
                    case 0: /* Pending */
                        return FeesStudentPendingFragment.newInstance(type,studentId);
                    case 1: /* Paid */
                        return FeesStudentPaidFragment.newInstance(type,studentId);
                }
            }

            case "SchoolAdmin": {
                if(type.equalsIgnoreCase("student")){
                    switch (position) {
                        case 0: /* Pending Fees */
                            return FeesStudentPendingFragment.newInstance(type,studentId);
                        case 1: /* Paid Fees */
                            return FeesStudentPaidFragment.newInstance(type,studentId);
                    }
                }else{
                    switch (position) {
                        case 0:
                            return new FeesPendingFragment(); /*Two headers overdue and due*/
                        case 1:
                            return new FeesPaidFragment();
                        case 2:
                            return new FeesListFragment();
                        case 3:
                            return new FeesCourseYearlyFragment();
                        case 4:
                            return SchoolUsersStudentsFragment.newInstance("FeesActivity"); // FeesStudentsFragment
                    }
                }
            }

            case "Teacher":
            case "TeacherTypeA":
            case "TeacherTypeB":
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
