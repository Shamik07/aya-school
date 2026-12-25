package in.thinktek.aayaa.adapter.viewPagerAdapter;

import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;

import android.util.Log;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import java.util.List;

import in.thinktek.aayaa.model.lists.desk.SubjectsDivisionsTeachersModel;
import in.thinktek.aayaa.ui.fragment.desk.SessionPlannerFragment;


/**
 * Created by Shamik on 01-07-2016.
 */

public class ViewPagerSessionPlannerAdapter extends FragmentPagerAdapter {
    private int numberOfTabs;
    private List<SubjectsDivisionsTeachersModel> listOfSubjectsDivisionsTeachersModel;
    public static final String TAG = ViewPagerSessionPlannerAdapter.class.getSimpleName();

    // Build a Constructor and assign the passed Values to appropriate values in the class
    public ViewPagerSessionPlannerAdapter(FragmentManager fm, List<SubjectsDivisionsTeachersModel> listOfSubjectsDivisionsTeachersModel) {
        super(fm);
        this.listOfSubjectsDivisionsTeachersModel = listOfSubjectsDivisionsTeachersModel;
        this.numberOfTabs = listOfSubjectsDivisionsTeachersModel.size();
    }

    //This method return the fragment for the every position in the View Pager
    @Override
    public Fragment getItem(int position) {
        SubjectsDivisionsTeachersModel subjectsDivisionsTeachersModel = listOfSubjectsDivisionsTeachersModel.get(position);
        return SessionPlannerFragment.newInstance(subjectsDivisionsTeachersModel.getSchoolDivId(),
                subjectsDivisionsTeachersModel.getSubjectId(),
                subjectsDivisionsTeachersModel.getTeacherId());
    }

    // This method return the titles for the Tabs in the Tab
    @Override
    public CharSequence getPageTitle(int position) {
        Log.d(TAG, "position is " + position);
        switch (USER_ACCOUNT_TYPE){
            case "student":
            case "guardian":{
                SubjectsDivisionsTeachersModel subjectsDivisionsTeachersModel = listOfSubjectsDivisionsTeachersModel.get(position);
                return subjectsDivisionsTeachersModel.getSubjectTitle()+"\n"+
                        subjectsDivisionsTeachersModel.getTeacherName();
            }

            case "teacher": {
                SubjectsDivisionsTeachersModel subjectsDivisionsTeachersModel = listOfSubjectsDivisionsTeachersModel.get(position);
                return subjectsDivisionsTeachersModel.getSubjectTitle()+"\n"+
                        subjectsDivisionsTeachersModel.getSchoolDivisionName();
            }

            default: {
                SubjectsDivisionsTeachersModel subjectsDivisionsTeachersModel = listOfSubjectsDivisionsTeachersModel.get(position);
                return subjectsDivisionsTeachersModel.getSubjectTitle()+"\n"+
                        subjectsDivisionsTeachersModel.getSchoolDivisionName()+"\n"+
                        subjectsDivisionsTeachersModel.getTeacherName();
            }
        }
    }

    // This method return the Number of tabs for the tabs Strip

    @Override
    public int getCount() {
        return numberOfTabs;
    }
}
