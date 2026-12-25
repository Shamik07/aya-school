package in.thinktek.aayaa.adapter.viewPagerAdapter;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;

import in.thinktek.aayaa.ui.fragment.timetable.TimetableFragment;

/**
 * Created by Shamik on 01-07-2016.
 */

public class ViewPagerTimeTableUpcomingTemplateAdapter extends FragmentStatePagerAdapter {
    CharSequence Titles[]; // This will Store the tabTitles of the Tabs which are Going to be passed when ViewPagerMainActivityAdapter is created
    // Store the number of tabs, this will also be passed when the ViewPagerTimeTableUpcomingTemplateAdapter is created
    int NumbOfTabs,teacherId,schoolDivId;
    String timetableType,showTimetableFor,teacherName, divisionName;

    // Build a Constructor and assign the passed Values to appropriate values in the class
    public ViewPagerTimeTableUpcomingTemplateAdapter(FragmentManager fm, CharSequence mTitles[], int mNumbOfTabsumb,
                                                     String timetableType, int teacherId, int schoolDivId,
                                                     String showTimetableFor,String teacherName, String divisionName) {
        super(fm);
        this.Titles = mTitles;
        this.NumbOfTabs = mNumbOfTabsumb;
        this.timetableType = timetableType;
        this.teacherId = teacherId;
        this.schoolDivId = schoolDivId;
        this.showTimetableFor = showTimetableFor;
        this.teacherName = teacherName;
        this.divisionName = divisionName;
    }

    //This method return the fragment for the every position in the View Pager
    @Override
    public Fragment getItem(int position) {
        return TimetableFragment.newInstance(timetableType, position, teacherId, schoolDivId, showTimetableFor, teacherName, divisionName);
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
