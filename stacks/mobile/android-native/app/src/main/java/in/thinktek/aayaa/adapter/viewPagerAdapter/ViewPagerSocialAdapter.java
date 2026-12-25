package in.thinktek.aayaa.adapter.viewPagerAdapter;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.ui.fragment.social.ChatListFragment;
import in.thinktek.aayaa.ui.fragment.social.ClubsFragment;
import in.thinktek.aayaa.ui.fragment.social.ContactFragment;
import in.thinktek.aayaa.ui.fragment.social.EventsFragment;
import in.thinktek.aayaa.ui.fragment.social.NewsSchoolNewsViewFragment;
import in.thinktek.aayaa.ui.fragment.social.discuss.DiscussCategoryFragment;


/**
 * Created by Shamik on 01-07-2016.
 */

public class ViewPagerSocialAdapter extends FragmentPagerAdapter {
    CharSequence Titles[]; // This will Store the tabTitles of the Tabs which are Going to be passed when ViewPagerMainActivityAdapter is created
    int NumbOfTabs; // Store the number of tabs, this will also be passed when the ViewPagerMainActivityAdapter is created
    public static final String TAG = ViewPagerSocialAdapter.class.getSimpleName();

    // Build a Constructor and assign the passed Values to appropriate values in the class
    public ViewPagerSocialAdapter(FragmentManager fm, CharSequence mTitles[], int mNumbOfTabs) {
        super(fm);

        this.Titles = mTitles;
        this.NumbOfTabs = mNumbOfTabs;

    }

    //This method return the fragment for the every position in the View Pager
    @Override
    public Fragment getItem(int position) {
        switch(AppConstants.USER_SUB_ACCOUNT_TYPE)
        {
            case "Student":
            case "MaleStudent":
            case "FemaleStudent":
            case "MaleStudentSr":
            case "FemaleStudentSr":
            case "Guardian":
            case "GuardianTypeA":
            case "GuardianTypeB":
            {
                switch (position) {
                    case 0:
                        return new NewsSchoolNewsViewFragment();
                    case 1:
                        return new ChatListFragment();
                    case 2:
                        return new ContactFragment();
                    case 3:
                        return new EventsFragment();
                    case 4:
                        return new ClubsFragment();
                    case 5:
                        return new DiscussCategoryFragment();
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
                switch (position) {
                    case 0:
                        return new NewsSchoolNewsViewFragment();
                    case 1:
                        return new ChatListFragment();
                    case 2:
                        return new ContactFragment();
                    case 3:
                        return new EventsFragment();
                    case 4:
                        return new ClubsFragment();
                    case 5:
                        return new DiscussCategoryFragment();
                }
            }

            case "ExStudent":
            case "ExStudentMale":
            case "ExStudentFemale":
            case "Guest":
            {
                /*Do Nothing */
            }break;

            case "SchoolAdmin":
            {
                switch (position) {
                    case 0:
                        return new NewsSchoolNewsViewFragment();
                    case 1:
                        return new EventsFragment();
                    case 2:
                        return new ClubsFragment();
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
