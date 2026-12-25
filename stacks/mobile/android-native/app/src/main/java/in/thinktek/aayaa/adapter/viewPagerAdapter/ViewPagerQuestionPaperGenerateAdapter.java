package in.thinktek.aayaa.adapter.viewPagerAdapter;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import in.thinktek.aayaa.ui.fragment.examSection.questionPaper.QuestionPaperQuestionPaperFragment;
import in.thinktek.aayaa.ui.fragment.examSection.questionPaper.QuestionPaperSectionsFragment;
import in.thinktek.aayaa.ui.fragment.examSection.questionPaper.QuestionPaperSolutionPaperFragment;
import in.thinktek.aayaa.ui.fragment.examSection.questionPaper.QuestionsOfQuestionPaperFragment;


/**
 * Created by Shamik on 01-07-2016.
 */

public class ViewPagerQuestionPaperGenerateAdapter extends FragmentPagerAdapter {
    CharSequence Titles[]; // This will Store the tabTitles of the Tabs which are Going to be passed when ViewPagerMainActivityAdapter is created
    int numberOfTabs; // Store the number of tabs, this will also be passed when the ViewPagerMainActivityAdapter is created
    int questionPaperIsSet, selectId, isPracticeExam, hasOutSideQuestions;

    // Build a Constructor and assign the passed Values to appropriate values in the class
    public ViewPagerQuestionPaperGenerateAdapter(FragmentManager fm, CharSequence mTitles[], int numberOfTabs,
                                                 int questionPaperIsSet, int selectId, int isPracticeExam,
                                                 int hasOutSideQuestions) {
        super(fm);

        this.Titles = mTitles;
        this.numberOfTabs = numberOfTabs;
        this.questionPaperIsSet = questionPaperIsSet;
        this.selectId = selectId;
        this.isPracticeExam = isPracticeExam;
        this.hasOutSideQuestions = hasOutSideQuestions;
    }

    //This method return the fragment for the every position in the View Pager
    @Override
    public Fragment getItem(int position) {
                switch (position) {
                    case 0:
                         return QuestionPaperSectionsFragment.newInstance(isPracticeExam, selectId,
                                 questionPaperIsSet, hasOutSideQuestions);
                    case 1:
                        return QuestionsOfQuestionPaperFragment.newInstance(isPracticeExam, selectId, questionPaperIsSet);
                    case 2:
                        return QuestionPaperQuestionPaperFragment.newInstance(isPracticeExam, selectId, questionPaperIsSet);
                    case 3:
                        return QuestionPaperSolutionPaperFragment.newInstance(isPracticeExam, selectId, questionPaperIsSet);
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
        return numberOfTabs;
    }
}
