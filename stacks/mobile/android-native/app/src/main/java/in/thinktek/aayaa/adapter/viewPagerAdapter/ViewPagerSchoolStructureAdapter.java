package in.thinktek.aayaa.adapter.viewPagerAdapter;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import in.thinktek.aayaa.ui.fragment.schoolStructure.SchoolStructureDivisionFragment;


/**
 * Created by Shamik on 01-07-2016.
 */

public class ViewPagerSchoolStructureAdapter extends FragmentPagerAdapter {
    CharSequence Titles[]; // This will Store the tabTitles of the Tabs which are Going to be passed when ViewPagerMainActivityAdapter is created
    int NumbOfTabs; // Store the number of tabs, this will also be passed when the ViewPagerMainActivityAdapter is created

    // Build a Constructor and assign the passed Values to appropriate values in the class
    public ViewPagerSchoolStructureAdapter(FragmentManager fm, CharSequence mTitles[], int NumbOfTabs) {
        super(fm);

        this.Titles = mTitles;
        this.NumbOfTabs = NumbOfTabs;

    }

    //This method return the fragment for the every position in the View Pager
    @Override
    public Fragment getItem(int position) {
                switch (position) {
                    case 0:
                        return new in.thinktek.aayaa.ui.fragment.schoolStructure.SchoolStructureClassroomsFragment(); // Classroom
                    case 1:
                        return new in.thinktek.aayaa.ui.fragment.schoolStructure.SchoolStructureClassFragment();  // Class
                    case 2:
                        return SchoolStructureDivisionFragment.newInstance(0);
                    case 3:
                        return new in.thinktek.aayaa.ui.fragment.schoolStructure.SchoolStructureSchoolBusFragment();  // SchoolBus
                    case 4:
                        return new in.thinktek.aayaa.ui.fragment.schoolStructure.SchoolStructureSchoolBusDriversFragment();  // SchoolBusDrivers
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
