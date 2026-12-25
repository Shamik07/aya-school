package in.thinktek.aayaa.viewholder.library.quiz.leaderboard;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class QuizListOfChaptersLeaderboardAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int rootLayout;
    private String headerTitle;
    private int subjectId;
    private String leaderboardTitle;
    private String leaderBoardImageLink;
    private String rankOneDetails;
    private String rankUserDetails;

    QuizListOfChaptersLeaderboardAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof QuizListOfChaptersLeaderboardAbstractModelItem) {
            QuizListOfChaptersLeaderboardAbstractModelItem inItem = (QuizListOfChaptersLeaderboardAbstractModelItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }

    int getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(int subjectId) {
        this.subjectId = subjectId;
    }

    String getLeaderboardTitle() {
        return leaderboardTitle;
    }

    public void setLeaderboardTitle(String leaderboardTitle) {
        this.leaderboardTitle = leaderboardTitle;
    }

    String getLeaderBoardImageLink() {
        return leaderBoardImageLink;
    }

    public void setLeaderBoardImageLink(String leaderBoardImageLink) {
        this.leaderBoardImageLink = leaderBoardImageLink;
    }

    String getRankOneDetails() {
        return rankOneDetails;
    }

    public void setRankOneDetails(String rankOneDetails) {
        this.rankOneDetails = rankOneDetails;
    }

    String getRankUserDetails() {
        return rankUserDetails;
    }

    public void setRankUserDetails(String rankUserDetails) {
        this.rankUserDetails = rankUserDetails;
    }


}