package in.thinktek.aayaa.adapter.viewPagerAdapter;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import in.thinktek.aayaa.ui.fragment.schoolUsers.SchoolUsersExStudentsFragment;
import in.thinktek.aayaa.ui.fragment.schoolUsers.SchoolUsersGuardiansFragment;
import in.thinktek.aayaa.ui.fragment.schoolUsers.SchoolUsersPrincipalsFragment;
import in.thinktek.aayaa.ui.fragment.schoolUsers.SchoolUsersSchoolAdminsFragment;
import in.thinktek.aayaa.ui.fragment.schoolUsers.SchoolUsersStaffFragment;
import in.thinktek.aayaa.ui.fragment.schoolUsers.SchoolUsersStudentsFragment;
import in.thinktek.aayaa.ui.fragment.schoolUsers.SchoolUsersTeachersFragment;
import in.thinktek.aayaa.ui.fragment.schoolUsers.SchoolUsersTrusteesFragment;


/**
 * Created by Shamik on 01-07-2016.
 */

public class ViewPagerSchoolUsersAdapter extends FragmentPagerAdapter {
    CharSequence Titles[]; // This will Store the tabTitles of the Tabs which are Going to be passed when ViewPagerMainActivityAdapter is created
    int NumbOfTabs; // Store the number of tabs, this will also be passed when the ViewPagerMainActivityAdapter is created

    // Build a Constructor and assign the passed Values to appropriate values in the class
    public ViewPagerSchoolUsersAdapter(FragmentManager fm, CharSequence mTitles[], int NumbOfTabs) {
        super(fm);

        this.Titles = mTitles;
        this.NumbOfTabs = NumbOfTabs;

    }

    //This method return the fragment for the every position in the View Pager
    @Override
    public Fragment getItem(int position) {
                switch (position) {
                    case 0:
                        return SchoolUsersStudentsFragment.newInstance("CreateEditViewManageUsersStudentActivity"); // Students
                    case 1:
                        return SchoolUsersGuardiansFragment.newInstance("CreateEditViewManageUsersGuardianActivity");  // Guardians
                    case 2:
                        return SchoolUsersTeachersFragment.newInstance("SchoolUsers",true,true);  // Teachers
                    case 3:
                        return SchoolUsersStaffFragment.newInstance("CreateEditViewManageUsersStaffActivity");  // Staff
                    case 4:
                        return SchoolUsersPrincipalsFragment.newInstance("CreateEditViewManageUsersPrincipalActivity");  // Principals
                    case 5:
                        return SchoolUsersExStudentsFragment.newInstance("CreateEditViewManageUsersExStudentActivity");  // ExStudents
                    case 6:
                        return SchoolUsersTrusteesFragment.newInstance("CreateEditViewManageUsersTrusteeActivity");  // Trustees
                    case 7:
                        return SchoolUsersSchoolAdminsFragment.newInstance("CreateEditViewManageUsersSchoolAdminActivity");  // SchoolAdmins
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
