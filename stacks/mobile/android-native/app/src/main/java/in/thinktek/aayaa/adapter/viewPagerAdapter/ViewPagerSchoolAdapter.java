package in.thinktek.aayaa.adapter.viewPagerAdapter;

import static in.thinktek.aayaa.tools.AppConstants.GUEST_SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.IS_PRIME;
import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import in.thinktek.aayaa.ui.fragment.enquiries.EnquiriesMySchoolFragment;
import in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolAlumniFragment;
import in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolContactPageFragment;
import in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolCoursesOfferedFragment;
import in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolFoundersFragment;
import in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolGalleryFragment;
import in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolHomeFragment;
import in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolLocationFragment;
import in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolPrincipalsFragment;
import in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolResultsFragment;
import in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolReviewsFragment;
import in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolStaffFragment;
import in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolTeachersFragment;
import in.thinktek.aayaa.ui.fragment.guestSchool.GuestSchoolVacanciesFragment;
import in.thinktek.aayaa.ui.fragment.guestSchool.NoticesMyFragment;
import in.thinktek.aayaa.ui.fragment.social.NewsSchoolNewsViewFragment;
import in.thinktek.aayaa.ui.fragment.social.discuss.DiscussFragment;


/**
 * Created by Shamik on 01-07-2016.
 */

public class ViewPagerSchoolAdapter extends FragmentPagerAdapter {
    CharSequence Titles[]; // This will Store the tabTitles of the Tabs which are Going to be passed when ViewPagerMainActivityAdapter is created
    int NumbOfTabs; // Store the number of tabs, this will also be passed when the ViewPagerMainActivityAdapter is created

    // Build a Constructor and assign the passed Values to appropriate values in the class
    public ViewPagerSchoolAdapter(FragmentManager fm, CharSequence mTitles[], int mNumbOfTabs) {
        super(fm);
        this.Titles = mTitles;
        this.NumbOfTabs = mNumbOfTabs;
    }

    //This method return the fragment for the every position in the View Pager
    @Override
    public Fragment getItem(int position) {
        switch (position) {
            case 0:// Notice
                return new NoticesMyFragment();

            case 1:// School
                return new GuestSchoolHomeFragment();

            case 2:// Founders
                return new GuestSchoolFoundersFragment();

            case 3:// Principal
                return new GuestSchoolPrincipalsFragment();

            case 4:// Teachers
                return new GuestSchoolTeachersFragment();

            case 5:// Staff
                return new GuestSchoolStaffFragment();

            case 6:// Alumni
                return new GuestSchoolAlumniFragment();

            case 7:// Courses and Fees
                return new GuestSchoolCoursesOfferedFragment();
                
            case 8:// News
                return new NewsSchoolNewsViewFragment();

            case 9:// EnquiriesMySchoolFragment
                return new EnquiriesMySchoolFragment();

            case 10:// Contact
                return new GuestSchoolContactPageFragment();

            case 11:// Location
                return new GuestSchoolLocationFragment();

            case 12:// Results
                return new GuestSchoolResultsFragment();

            case 13:// Vacancies
                return new GuestSchoolVacanciesFragment();

            case 14:// GuestSchoolReviewsFragment
                return new GuestSchoolReviewsFragment();

            case 15:// GuestSchoolGalleryFragment
                return new GuestSchoolGalleryFragment();

            case 16:// GuestSchoolReviewsFragment
                if(IS_PRIME){
                    return DiscussFragment.newInstance("guestschool",SCHOOL_ID);
                }else{
                    return DiscussFragment.newInstance("guestschool",GUEST_SCHOOL_ID);
                }

        }
        return null;
    }

    @Override
    public CharSequence getPageTitle(int position) {
        return Titles[position];
    }

    @Override
    public int getCount() {
        return NumbOfTabs;
    }
}
