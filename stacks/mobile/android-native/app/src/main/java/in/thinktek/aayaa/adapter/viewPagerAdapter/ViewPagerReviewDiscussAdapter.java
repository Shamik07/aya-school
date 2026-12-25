package in.thinktek.aayaa.adapter.viewPagerAdapter;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.ui.fragment.social.discuss.ReviewDiscussFragment;


/**
 * Created by Shamik on 01-07-2016.
 */

public class ViewPagerReviewDiscussAdapter extends FragmentPagerAdapter {
    CharSequence Titles[]; // This will Store the tabTitles of the Tabs which are Going to be passed when ViewPagerMainActivityAdapter is created
    int NumbOfTabs; // Store the number of tabs, this will also be passed when the ViewPagerMainActivityAdapter is created
    public static final String TAG = ViewPagerReviewDiscussAdapter.class.getSimpleName();

    // Build a Constructor and assign the passed Values to appropriate values in the class
    public ViewPagerReviewDiscussAdapter(FragmentManager fm, CharSequence mTitles[], int mNumbOfTabsumb) {
        super(fm);

        this.Titles = mTitles;
        this.NumbOfTabs = mNumbOfTabsumb;

    }

    //This method return the fragment for the every position in the View Pager
    @Override
    public Fragment getItem(int position) {
        switch(AppConstants.USER_SUB_ACCOUNT_TYPE) {
            case "SchoolAdmin": {
                switch (position) {
                    case 0:
                        return ReviewDiscussFragment.newInstance("student");
                    case 1:
                        return ReviewDiscussFragment.newInstance("subject");
                    case 2:
                        return ReviewDiscussFragment.newInstance("teacher");
                    case 3:
                        return ReviewDiscussFragment.newInstance("staff");
                    case 4:
                        return ReviewDiscussFragment.newInstance("employees");
                    case 5:
                        return ReviewDiscussFragment.newInstance("exstudent");
                    case 6:
                        return ReviewDiscussFragment.newInstance("guardian");
                    case 7:
                        return ReviewDiscussFragment.newInstance("guestschool");
                    case 8:
                        return ReviewDiscussFragment.newInstance("event");
                    case 9:
                        return ReviewDiscussFragment.newInstance("club");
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
