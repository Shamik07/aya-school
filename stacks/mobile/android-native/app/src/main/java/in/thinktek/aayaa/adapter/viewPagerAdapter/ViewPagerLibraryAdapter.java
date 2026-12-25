package in.thinktek.aayaa.adapter.viewPagerAdapter;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.ui.fragment.library.LessonPlanQuestionBankSubjectsFragment;
import in.thinktek.aayaa.ui.fragment.library.LibraryAppsFragment;
import in.thinktek.aayaa.ui.fragment.library.LibraryBooksFragment;
import in.thinktek.aayaa.ui.fragment.library.LibraryGamesFragment;
import in.thinktek.aayaa.ui.fragment.library.LibraryVideosFragment;
import in.thinktek.aayaa.ui.fragment.library.QuizMainFragment;
import in.thinktek.aayaa.ui.fragment.library.ReviewMainFragment;
import in.thinktek.aayaa.ui.fragment.manageContent.ManageContentQuizFragment;


/**
 * Created by Shamik on 01-07-2016.
 */

public class ViewPagerLibraryAdapter extends FragmentPagerAdapter {
    CharSequence Titles[]; // This will Store the tabTitles of the Tabs which are Going to be passed when ViewPagerMainActivityAdapter is created
    int NumbOfTabs; // Store the number of tabs, this will also be passed when the ViewPagerMainActivityAdapter is created

    // Build a Constructor and assign the passed Values to appropriate values in the class
    public ViewPagerLibraryAdapter(FragmentManager fm, CharSequence mTitles[], int mNumbOfTabs) {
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
            {
                switch (position) {
                    case 0:
                        return new QuizMainFragment();
                    case 1:
                        return new ReviewMainFragment();
                    case 2:
                        return new LibraryVideosFragment();
                    case 3:
                        return new LibraryAppsFragment();
                    case 4:
                        return new LibraryBooksFragment();
                    case 5:
                        return new LibraryGamesFragment();
                }
            }

            case "Guardian":
            case "GuardianTypeA":
            case "GuardianTypeB":
            {
                switch (position) {
                    case 0:
                        return new ReviewMainFragment();
                    case 1:
                        return new LibraryVideosFragment();
                    case 2:
                        return new LibraryAppsFragment();
                    case 3:
                        return new LibraryBooksFragment();
                    case 4:
                        return new LibraryGamesFragment();
                }
            }

            case "Teacher":
            case "TeacherTypeA":
            case "TeacherTypeB":
            {
                switch (position) {
                    case 0:
                        return LessonPlanQuestionBankSubjectsFragment.newInstance(0);
                    case 1:
                        return new ReviewMainFragment();
                    case 2:
                        return new LibraryVideosFragment();
                    case 3:
                        return new LibraryAppsFragment();
                    case 4:
                        return new LibraryBooksFragment();
                    case 5:
                        return new LibraryGamesFragment();
                    case 6:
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
