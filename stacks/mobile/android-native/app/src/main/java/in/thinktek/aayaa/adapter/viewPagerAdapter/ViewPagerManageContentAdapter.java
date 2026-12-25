package in.thinktek.aayaa.adapter.viewPagerAdapter;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.ui.fragment.manageContent.ManageContentAppsFragment;
import in.thinktek.aayaa.ui.fragment.manageContent.ManageContentBooksFragment;
import in.thinktek.aayaa.ui.fragment.manageContent.ManageContentConversationGameQuestionsFragment;
import in.thinktek.aayaa.ui.fragment.manageContent.ManageContentGamesFragment;
import in.thinktek.aayaa.ui.fragment.manageContent.ManageContentGifCategoriesFragment;
import in.thinktek.aayaa.ui.fragment.manageContent.ManageContentGifFragment;
import in.thinktek.aayaa.ui.fragment.manageContent.ManageContentQuizFragment;
import in.thinktek.aayaa.ui.fragment.manageContent.ManageContentReviewFragment;
import in.thinktek.aayaa.ui.fragment.manageContent.ManageContentVideosFragment;


/**
 * Created by Shamik on 01-07-2016.
 */

public class ViewPagerManageContentAdapter extends FragmentPagerAdapter {
    CharSequence Titles[]; // This will Store the tabTitles of the Tabs which are Going to be passed when ViewPagerMainActivityAdapter is created
    int NumbOfTabs; // Store the number of tabs, this will also be passed when the ViewPagerMainActivityAdapter is created
    public static final String TAG = ViewPagerManageContentAdapter.class.getSimpleName();

    // Build a Constructor and assign the passed Values to appropriate values in the class
    public ViewPagerManageContentAdapter(FragmentManager fm, CharSequence mTitles[], int mNumbOfTabsumb) {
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
                        return new ManageContentVideosFragment();
                    case 1:
                        return new ManageContentAppsFragment();
                    case 2:
                        return new ManageContentGamesFragment();
                    case 3:
                        return new ManageContentBooksFragment();
                    case 4:
                        return new ManageContentQuizFragment();
                    case 5:
                        return new ManageContentReviewFragment();
                    case 6:
                        return new ManageContentGifCategoriesFragment();
                    case 7:
                        return new ManageContentGifFragment();
                    case 8:
                        return new ManageContentConversationGameQuestionsFragment();
                }
            }

            case "SchoolAdmin": {
                switch (position) {
                    case 0:
                        return new ManageContentVideosFragment();
                    case 1:
                        return new ManageContentAppsFragment();
                    case 2:
                        return new ManageContentGamesFragment();
                    case 3:
                        return new ManageContentBooksFragment();
                    case 4:
                        return new ManageContentQuizFragment();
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
