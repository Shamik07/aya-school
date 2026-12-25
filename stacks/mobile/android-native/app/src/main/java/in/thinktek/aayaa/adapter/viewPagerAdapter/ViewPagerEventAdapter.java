package in.thinktek.aayaa.adapter.viewPagerAdapter;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import com.google.gson.Gson;

import in.thinktek.aayaa.model.lists.social.event.EventUserModel;
import in.thinktek.aayaa.ui.fragment.social.discuss.DiscussFragment;
import in.thinktek.aayaa.ui.fragment.social.event.EventAboutFragment;
import in.thinktek.aayaa.ui.fragment.social.event.EventAttendeesFragment;
import in.thinktek.aayaa.ui.fragment.social.event.EventImagesFragment;
import in.thinktek.aayaa.ui.fragment.social.event.EventItinerariesFragment;


/**
 * Created by Shamik on 01-07-2016.
 */

public class ViewPagerEventAdapter extends FragmentPagerAdapter {
    CharSequence Titles[]; // This will Store the tabTitles of the Tabs which are Going to be passed when ViewPagerMainActivityAdapter is created
    int NumbOfTabs; // Store the number of tabs, this will also be passed when the ViewPagerMainActivityAdapter is created
    int eventId, isAdmin, eventHasImage;
    String eventTitle, eventAbb, eventImageLink;
    EventUserModel eventUserModel;

    // Build a Constructor and assign the passed Values to appropriate values in the class
    public ViewPagerEventAdapter(FragmentManager fm, CharSequence[] mTitles,
                                 int numbOfTabs, int eventId, int isAdmin,
                                 int eventHasImage, String eventTitle,
                                 String eventAbb, String eventImageLink, EventUserModel eventUserModel) {
        super(fm);
        this.Titles = mTitles;
        this.NumbOfTabs = numbOfTabs;
        this.eventId = eventId;
        this.isAdmin = isAdmin;
        this.eventHasImage = eventHasImage;
        this.eventTitle = eventTitle;
        this.eventAbb = eventAbb;
        this.eventImageLink = eventImageLink;
        this.eventUserModel = eventUserModel;
    }

    //This method return the fragment for the every position in the View Pager
    @Override
    public Fragment getItem(int position) {
        Gson gson = new Gson();
        String myJson = gson.toJson(eventUserModel);
        switch (position) {
            case 0:
                return EventAboutFragment.newInstance(myJson);
            case 1:
                return EventItinerariesFragment.newInstance(eventId, isAdmin, eventHasImage,
                        eventTitle, eventAbb, eventImageLink);
            case 2:
                return EventImagesFragment.newInstance(eventId, isAdmin);
            case 3:
                return new EventAttendeesFragment();
            case 4:
                return DiscussFragment.newInstance("event", eventId);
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
