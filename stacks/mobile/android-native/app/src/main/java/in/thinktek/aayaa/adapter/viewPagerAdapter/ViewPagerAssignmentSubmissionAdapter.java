package in.thinktek.aayaa.adapter.viewPagerAdapter;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import com.google.gson.Gson;

import in.thinktek.aayaa.model.lists.assignment.AssignmentReceiveModel;
import in.thinktek.aayaa.ui.fragment.desk.assignment.submission.AssignmentSubmissionDetailsFragment;
import in.thinktek.aayaa.ui.fragment.desk.assignment.submission.AssignmentSubmissionQuestionPaperFragment;
import in.thinktek.aayaa.ui.fragment.desk.assignment.submission.AssignmentSubmissionStudentSubmissionFragment;
import in.thinktek.aayaa.ui.fragment.desk.assignment.submission.AssignmentSubmissionStudentsFragment;


/**
 * Created by Shamik on 01-07-2016.
 */

public class ViewPagerAssignmentSubmissionAdapter extends FragmentPagerAdapter {
    CharSequence Titles[]; // This will Store the tabTitles of the Tabs which are Going to be passed when ViewPagerMainActivityAdapter is created
    int NumbOfTabs; // Store the number of tabs, this will also be passed when the ViewPagerMainActivityAdapter is created
    private final AssignmentReceiveModel assignmentReceiveModel;

    // Build a Constructor and assign the passed Values to appropriate values in the class
    public ViewPagerAssignmentSubmissionAdapter(FragmentManager fm, CharSequence[] mTitles, int mNumbOfTabsumb, AssignmentReceiveModel assignmentReceiveModel) {
        super(fm);

        this.Titles = mTitles;
        this.NumbOfTabs = mNumbOfTabsumb;
        this.assignmentReceiveModel = assignmentReceiveModel;
    }

    //This method return the fragment for the every position in the View Pager
    @Override
    public Fragment getItem(int position) {
        Gson gson = new Gson();
        String myJson = gson.toJson(assignmentReceiveModel);
        switch (position) {
            case 0:
                /*Question Paper*/
                return AssignmentSubmissionQuestionPaperFragment.newInstance(assignmentReceiveModel.getAssignmentLink());
            case 1:
                /*Submission*/
                return AssignmentSubmissionStudentSubmissionFragment.newInstance(myJson);
            case 2:
                /*Details*/
                return AssignmentSubmissionDetailsFragment.newInstance(myJson);
            case 3:
                /*Students*/
                return AssignmentSubmissionStudentsFragment.newInstance(assignmentReceiveModel.getAssignmentId());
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
