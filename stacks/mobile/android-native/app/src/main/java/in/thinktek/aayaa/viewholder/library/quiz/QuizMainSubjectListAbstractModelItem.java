package in.thinktek.aayaa.viewholder.library.quiz;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class QuizMainSubjectListAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int quizMainSubjectListRootLayout;
    private String quizMainSubjectListHeaderType;
    private int quizMainSubjectId;
    private String quizMainSubjectTitle;
    private int quizMainSubjectHasImage;
    private String quizMainSubjectImageLink;
    private String quizMainSubjectAbb;
    private String quizMainRankOneDetails;
    private String quizMainRankUserDetails;

    QuizMainSubjectListAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof QuizMainSubjectListAbstractModelItem) {
            QuizMainSubjectListAbstractModelItem inItem = (QuizMainSubjectListAbstractModelItem) inObject;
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

    int getQuizMainSubjectListRootLayout() {
        return quizMainSubjectListRootLayout;
    }

    public void setQuizMainSubjectListRootLayout(int quizMainSubjectListRootLayout) {
        this.quizMainSubjectListRootLayout = quizMainSubjectListRootLayout;
    }

    String getQuizMainSubjectListHeaderType() {
        return quizMainSubjectListHeaderType;
    }

    public void setQuizMainSubjectListHeaderType(String quizMainSubjectListHeaderType) {
        this.quizMainSubjectListHeaderType = quizMainSubjectListHeaderType;
    }

    int getQuizMainSubjectId() {
        return quizMainSubjectId;
    }

    public void setQuizMainSubjectId(int quizMainSubjectId) {
        this.quizMainSubjectId = quizMainSubjectId;
    }

    String getQuizMainSubjectTitle() {
        return quizMainSubjectTitle;
    }

    public void setQuizMainSubjectTitle(String quizMainSubjectTitle) {
        this.quizMainSubjectTitle = quizMainSubjectTitle;
    }

    int getQuizMainSubjectHasImage() {
        return quizMainSubjectHasImage;
    }

    public void setQuizMainSubjectHasImage(int quizMainSubjectHasImage) {
        this.quizMainSubjectHasImage = quizMainSubjectHasImage;
    }

    String getQuizMainSubjectImageLink() {
        return quizMainSubjectImageLink;
    }

    public void setQuizMainSubjectImageLink(String quizMainSubjectImageLink) {
        this.quizMainSubjectImageLink = quizMainSubjectImageLink;
    }

    String getQuizMainSubjectAbb() {
        return quizMainSubjectAbb;
    }

    public void setQuizMainSubjectAbb(String quizMainSubjectAbb) {
        this.quizMainSubjectAbb = quizMainSubjectAbb;
    }

    String getQuizMainRankOneDetails() {
        return quizMainRankOneDetails;
    }

    public void setQuizMainRankOneDetails(String quizMainRankOneDetails) {
        this.quizMainRankOneDetails = quizMainRankOneDetails;
    }

    String getQuizMainRankUserDetails() {
        return quizMainRankUserDetails;
    }

    public void setQuizMainRankUserDetails(String quizMainRankUserDetails) {
        this.quizMainRankUserDetails = quizMainRankUserDetails;
    }
}