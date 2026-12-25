package in.thinktek.aayaa.viewholder.library.quiz.leaderboard;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class QuizMainLeaderBoardAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int quizMainLeaderBoardRootLayout;
    private int quizMainLeaderBoardHasImage;
    private String quizMainLeaderBoardImageLink;
    private String quizMainLeaderBoardAbb;
    private String quizMainRankOneDetails;
    private String quizMainLeaderBoardClassRank;
    private String quizMainLeaderBoardAppRank;
    private String quizMainLeaderBoardPoints;
    private String quizMainLeaderBoardHeaderType;


    QuizMainLeaderBoardAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof QuizMainLeaderBoardAbstractModelItem) {
            QuizMainLeaderBoardAbstractModelItem inItem = (QuizMainLeaderBoardAbstractModelItem) inObject;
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

    int getQuizMainLeaderBoardRootLayout() {
        return quizMainLeaderBoardRootLayout;
    }

    public void setQuizMainLeaderBoardRootLayout(int quizMainLeaderBoardRootLayout) {
        this.quizMainLeaderBoardRootLayout = quizMainLeaderBoardRootLayout;
    }

    int getQuizMainLeaderBoardHasImage() {
        return quizMainLeaderBoardHasImage;
    }

    public void setQuizMainLeaderBoardHasImage(int quizMainLeaderBoardHasImage) {
        this.quizMainLeaderBoardHasImage = quizMainLeaderBoardHasImage;
    }

    public String getQuizMainLeaderBoardImageLink() {
        return quizMainLeaderBoardImageLink;
    }

    public void setQuizMainLeaderBoardImageLink(String quizMainLeaderBoardImageLink) {
        this.quizMainLeaderBoardImageLink = quizMainLeaderBoardImageLink;
    }

    public String getQuizMainLeaderBoardAbb() {
        return quizMainLeaderBoardAbb;
    }

    public void setQuizMainLeaderBoardAbb(String quizMainLeaderBoardAbb) {
        this.quizMainLeaderBoardAbb = quizMainLeaderBoardAbb;
    }

    public String getQuizMainRankOneDetails() {
        return quizMainRankOneDetails;
    }

    public void setQuizMainRankOneDetails(String quizMainRankOneDetails) {
        this.quizMainRankOneDetails = quizMainRankOneDetails;
    }

    public String getQuizMainLeaderBoardClassRank() {
        return quizMainLeaderBoardClassRank;
    }

    public void setQuizMainLeaderBoardClassRank(String quizMainLeaderBoardClassRank) {
        this.quizMainLeaderBoardClassRank = quizMainLeaderBoardClassRank;
    }

    public String getQuizMainLeaderBoardAppRank() {
        return quizMainLeaderBoardAppRank;
    }

    public void setQuizMainLeaderBoardAppRank(String quizMainLeaderBoardAppRank) {
        this.quizMainLeaderBoardAppRank = quizMainLeaderBoardAppRank;
    }

    public String getQuizMainLeaderBoardPoints() {
        return quizMainLeaderBoardPoints;
    }

    public void setQuizMainLeaderBoardPoints(String quizMainLeaderBoardPoints) {
        this.quizMainLeaderBoardPoints = quizMainLeaderBoardPoints;
    }

    public String getQuizMainLeaderBoardHeaderType() {
        return quizMainLeaderBoardHeaderType;
    }

    public void setQuizMainLeaderBoardHeaderType(String quizMainLeaderBoardHeaderType) {
        this.quizMainLeaderBoardHeaderType = quizMainLeaderBoardHeaderType;
    }
}