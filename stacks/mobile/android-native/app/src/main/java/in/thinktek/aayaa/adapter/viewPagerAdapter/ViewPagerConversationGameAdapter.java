package in.thinktek.aayaa.adapter.viewPagerAdapter;

import android.util.Log;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

import java.util.List;

import in.thinktek.aayaa.model.lists.conversations.ConversationsOtherPlayersModel;
import in.thinktek.aayaa.ui.activity.viewpager.ConversationGameActivity;
import in.thinktek.aayaa.ui.fragment.conversations.ConversationLeaderboardFragment;
import in.thinktek.aayaa.ui.fragment.conversations.ConversationMyGameQuestionsFragment;
import in.thinktek.aayaa.ui.fragment.conversations.ConversationPlayerGameQuestionsFragment;

/**
 * Created by Shamik on 01-07-2016.
 */

public class ViewPagerConversationGameAdapter extends FragmentPagerAdapter {
    private int numberOfTabs = 0;
    private int conversationGameId = 0,isCreator = 0,isClosed = 0;
    private String gameTitle;
    private List<ConversationsOtherPlayersModel> listOfConversationsOtherPlayersModel;
    public static final String TAG = ConversationGameActivity.class.getSimpleName();

    // Build a Constructor and assign the passed Values to appropriate values in the class
    public ViewPagerConversationGameAdapter(FragmentManager fm, int conversationGameId,
                                            int isCreator, int isClosed,
                                            List<ConversationsOtherPlayersModel> listOfConversationsOtherPlayersModel,
                                            String gameTitle) {
        super(fm);
        this.conversationGameId = conversationGameId;
        this.isCreator = isCreator;
        this.isClosed = isClosed;
        this.gameTitle = gameTitle;
        this.listOfConversationsOtherPlayersModel = listOfConversationsOtherPlayersModel;
        this.numberOfTabs = listOfConversationsOtherPlayersModel.size() + 2;
    }

    //This method return the fragment for the every position in the View Pager
    @Override
    public Fragment getItem(int position) {
        if(position == 0){
            return ConversationLeaderboardFragment.newInstance(conversationGameId, isCreator, isClosed, gameTitle);
        }else if(position == 1){
            return ConversationMyGameQuestionsFragment.newInstance(conversationGameId, isCreator, isClosed);
        }else {
            ConversationsOtherPlayersModel conversationsOtherPlayersModel = listOfConversationsOtherPlayersModel.get(position - 2);
            return ConversationPlayerGameQuestionsFragment.newInstance(conversationsOtherPlayersModel.getConversationPlayerId(), isCreator, isClosed);
        }
    }

    // This method return the titles for the Tabs in the Tab
    @Override
    public CharSequence getPageTitle(int position) {
        Log.d(TAG, "position is " + String.valueOf(position));
        if(position == 0){
            return "Leaderboard";
        }else if(position == 1){
            return "Words";
        }else {
            ConversationsOtherPlayersModel conversationsOtherPlayersModel = listOfConversationsOtherPlayersModel.get(position - 2);
            return conversationsOtherPlayersModel.getUserName();
        }
    }

    // This method return the Number of tabs for the tabs Strip

    @Override
    public int getCount() {
        return numberOfTabs;
    }
}
