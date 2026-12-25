package in.thinktek.aayaa.adapter.viewPagerAdapter;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.ui.fragment.manageUsers.ManageUsersExStudentsFragment;
import in.thinktek.aayaa.ui.fragment.manageUsers.ManageUsersMainFragment;
import in.thinktek.aayaa.ui.fragment.manageUsers.ManageUsersParentsFragment;
import in.thinktek.aayaa.ui.fragment.manageUsers.ManageUsersPrimeUsersFragment;
import in.thinktek.aayaa.ui.fragment.manageUsers.ManageUsersPrincipalFragment;
import in.thinktek.aayaa.ui.fragment.manageUsers.ManageUsersSchoolAdminFragment;
import in.thinktek.aayaa.ui.fragment.manageUsers.ManageUsersStaffFragment;
import in.thinktek.aayaa.ui.fragment.manageUsers.ManageUsersStudentFragment;
import in.thinktek.aayaa.ui.fragment.manageUsers.ManageUsersTeacherFragment;
import in.thinktek.aayaa.ui.fragment.manageUsers.ManageUsersTrusteeFragment;
import in.thinktek.aayaa.ui.fragment.manageUsers.ManageUsersUsersFragment;


/**
 * Created by Shamik on 01-07-2016.
 */

public class ViewPagerManageUsersAdapter extends FragmentPagerAdapter {
    CharSequence Titles[]; // This will Store the tabTitles of the Tabs which are Going to be passed when ViewPagerMainActivityAdapter is created
    int NumbOfTabs; // Store the number of tabs, this will also be passed when the ViewPagerMainActivityAdapter is created
    public static final String TAG = ViewPagerManageUsersAdapter.class.getSimpleName();

    // Build a Constructor and assign the passed Values to appropriate values in the class
    public ViewPagerManageUsersAdapter(FragmentManager fm, CharSequence mTitles[], int mNumbOfTabsumb) {
        super(fm);

        this.Titles = mTitles;
        this.NumbOfTabs = mNumbOfTabsumb;

    }

    //This method return the fragment for the every position in the View Pager
    @Override
    public Fragment getItem(int position) {
        switch(AppConstants.USER_SUB_ACCOUNT_TYPE) {
            case "Main": {
                switch (position) {
                    case 0:
                        return new ManageUsersUsersFragment();
                    case 1:
                        return new ManageUsersPrimeUsersFragment();
                    case 2:
                        return new ManageUsersStudentFragment();
                    case 3:
                        return new ManageUsersTeacherFragment();
                    case 4:
                        return new ManageUsersParentsFragment();
                    case 5:
                        return new ManageUsersStaffFragment();
                    case 6:
                        return new ManageUsersPrincipalFragment();
                    case 7:
                        return new ManageUsersExStudentsFragment();
                    case 8:
                        return new ManageUsersSchoolAdminFragment();
                    case 9:
                        return new ManageUsersTrusteeFragment();
                    case 10:
                        return new ManageUsersMainFragment();
                }
            }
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
