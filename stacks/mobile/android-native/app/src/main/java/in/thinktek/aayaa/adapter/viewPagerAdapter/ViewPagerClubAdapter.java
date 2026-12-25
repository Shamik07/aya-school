package in.thinktek.aayaa.adapter.viewPagerAdapter;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import in.thinktek.aayaa.ui.fragment.social.club.ClubAboutFragment;
import in.thinktek.aayaa.ui.fragment.social.club.ClubChatFragment;
import in.thinktek.aayaa.ui.fragment.social.club.ClubEventsFragment;
import in.thinktek.aayaa.ui.fragment.social.club.ClubImagesFragment;
import in.thinktek.aayaa.ui.fragment.social.club.ClubMembersFragment;
import in.thinktek.aayaa.ui.fragment.social.discuss.DiscussFragment;


/**
 * Created by Shamik on 01-07-2016.
 */

public class ViewPagerClubAdapter extends FragmentPagerAdapter {
    CharSequence Titles[]; // This will Store the tabTitles of the Tabs which are Going to be passed when ViewPagerMainActivityAdapter is created
    private int numbOfTabs; // Store the number of tabs, this will also be passed when the ViewPagerMainActivityAdapter is created
    private int clubId;
    private int isAdmin;
    private String clubModelString;

    // Build a Constructor and assign the passed Values to appropriate values in the class
    public ViewPagerClubAdapter(FragmentManager fm, CharSequence[] mTitles,
                                int numbOfTabs, int clubId, int isAdmin, String clubModelString){
        super(fm);
        this.Titles = mTitles;
        this.numbOfTabs = numbOfTabs;
        this.clubId = clubId;
        this.isAdmin = isAdmin;
        this.clubModelString = clubModelString;
    }

    //This method return the fragment for the every position in the View Pager
    @Override
    public Fragment getItem(int position) {
        switch (position) {
            case 0:
                return ClubAboutFragment.newInstance(clubModelString);
            case 1:
                return ClubImagesFragment.newInstance(clubId,isAdmin);
            case 2:
                return ClubMembersFragment.newInstance(clubId,isAdmin);
            case 3:
                return ClubEventsFragment.newInstance(clubId,isAdmin);
            case 4:
                return ClubChatFragment.newInstance(clubId,isAdmin);
            case 5:
                return DiscussFragment.newInstance("club",clubId);
        }
        return null;
    }

    @Override
    public CharSequence getPageTitle(int position) {
        return Titles[position];
    }

    // This method return the Number of tabs for the tabs Strip

    @Override
    public int getCount() {
        return numbOfTabs;
    }
}
