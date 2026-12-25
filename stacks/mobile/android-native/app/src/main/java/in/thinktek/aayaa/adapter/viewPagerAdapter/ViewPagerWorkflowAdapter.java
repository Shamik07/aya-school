package in.thinktek.aayaa.adapter.viewPagerAdapter;

import static in.thinktek.aayaa.tools.AppConstants.SCHOOL_ID;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_ID;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.ui.fragment.desk.RequestsFragment;
import in.thinktek.aayaa.ui.fragment.evaluate.EmployeePerformanceReviewMonthsFragment;
import in.thinktek.aayaa.ui.fragment.evaluate.EmployeePerformanceReviewsFragment;
import in.thinktek.aayaa.ui.fragment.finances.SalariesMyFragment;
import in.thinktek.aayaa.ui.fragment.workflow.WorkflowPlansFragment;
import in.thinktek.aayaa.ui.fragment.workflow.WorkflowTasksFragment;
import in.thinktek.aayaa.ui.fragment.workflow.WorkflowUnassignedEmployeesFragment;


/**
 * Created by Shamik on 01-07-2016.
 */

public class ViewPagerWorkflowAdapter extends FragmentPagerAdapter {
    CharSequence Titles[]; // This will Store the tabTitles of the Tabs which are Going to be passed when ViewPagerMainActivityAdapter is created
    int NumbOfTabs; // Store the number of tabs, this will also be passed when the ViewPagerMainActivityAdapter is created
    public static final String TAG = ViewPagerWorkflowAdapter.class.getSimpleName();

    // Build a Constructor and assign the passed Values to appropriate values in the class
    public ViewPagerWorkflowAdapter(FragmentManager fm, CharSequence mTitles[], int NumbOfTabs) {
        super(fm);

        this.Titles = mTitles;
        this.NumbOfTabs = NumbOfTabs;

    }

    //This method return the fragment for the every position in the View Pager
    @Override
    public Fragment getItem(int position) {
        switch(AppConstants.USER_ACCOUNT_TYPE.toLowerCase()) {
            case "teacher":
            case "staff":
            case "principal":{
                switch (position) {
                    case 0:
                        return new WorkflowUnassignedEmployeesFragment();
                    case 1:
                        return WorkflowTasksFragment.newInstance(USER_ACCOUNT_ID,"my");
                    case 2:
                        return WorkflowPlansFragment.newInstance(USER_ACCOUNT_ID,"my");
                    case 3:
                        return EmployeePerformanceReviewsFragment.newInstance("my_supervisor", USER_ACCOUNT_ID,1);
                    case 4:
                        return EmployeePerformanceReviewsFragment.newInstance("my", USER_ACCOUNT_ID,0);
                    case 5:
                        return new SalariesMyFragment();
                }
            }

            case "trustee":
            case "schooladmin": {
                switch (position) {
                    case 0:
                        return new WorkflowUnassignedEmployeesFragment();
                    case 1:
                        return WorkflowTasksFragment.newInstance(SCHOOL_ID,"school");
                    case 2:
                        return WorkflowPlansFragment.newInstance(SCHOOL_ID,"school");
                    case 3:
                        return RequestsFragment.newInstance(position, "school_hr_requests");
                    case 4:
                        return RequestsFragment.newInstance(position, "school_leave_applications");
                    case 5:
                        return new EmployeePerformanceReviewMonthsFragment();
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
