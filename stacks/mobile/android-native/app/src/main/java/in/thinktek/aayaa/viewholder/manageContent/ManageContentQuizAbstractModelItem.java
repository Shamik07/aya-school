package in.thinktek.aayaa.viewholder.manageContent;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ManageContentQuizAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int manageContentQuizRootLayout;
    private int manageContentQuizAdapterPosition;
    private int manageContentQuizId;
    private String manageContentQuizQuestion;
    private int manageContentQuizQuestionHasText;
    private String manageContentQuizImageLink;
    private int manageContentQuizHasImage;

    private int quizDatabaseNumberOfOptions;
    private int usedCount;
    private int correctlyAnsweredCount;

    private String manageContentQuizSubjectTitle;
    private String manageContentQuizChapterTitle;
    private String dateCreated;

    ManageContentQuizAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ManageContentQuizAbstractModelItem) {
            ManageContentQuizAbstractModelItem inItem = (ManageContentQuizAbstractModelItem) inObject;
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

    public int getManageContentQuizRootLayout() {
        return manageContentQuizRootLayout;
    }

    public void setManageContentQuizRootLayout(int manageContentQuizRootLayout) {
        this.manageContentQuizRootLayout = manageContentQuizRootLayout;
    }

    public int getManageContentQuizAdapterPosition() {
        return manageContentQuizAdapterPosition;
    }

    public void setManageContentQuizAdapterPosition(int manageContentQuizAdapterPosition) {
        this.manageContentQuizAdapterPosition = manageContentQuizAdapterPosition;
    }

    public int getManageContentQuizId() {
        return manageContentQuizId;
    }

    public void setManageContentQuizId(int manageContentQuizId) {
        this.manageContentQuizId = manageContentQuizId;
    }

    public String getManageContentQuizQuestion() {
        return manageContentQuizQuestion;
    }

    public void setManageContentQuizQuestion(String manageContentQuizQuestion) {
        this.manageContentQuizQuestion = manageContentQuizQuestion;
    }

    public int getManageContentQuizQuestionHasText() {
        return manageContentQuizQuestionHasText;
    }

    public void setManageContentQuizQuestionHasText(int manageContentQuizQuestionHasText) {
        this.manageContentQuizQuestionHasText = manageContentQuizQuestionHasText;
    }

    public String getManageContentQuizImageLink() {
        return manageContentQuizImageLink;
    }

    public void setManageContentQuizImageLink(String manageContentQuizImageLink) {
        this.manageContentQuizImageLink = manageContentQuizImageLink;
    }

    public int getManageContentQuizHasImage() {
        return manageContentQuizHasImage;
    }

    public void setManageContentQuizHasImage(int manageContentQuizHasImage) {
        this.manageContentQuizHasImage = manageContentQuizHasImage;
    }

    public int getQuizDatabaseNumberOfOptions() {
        return quizDatabaseNumberOfOptions;
    }

    public void setQuizDatabaseNumberOfOptions(int quizDatabaseNumberOfOptions) {
        this.quizDatabaseNumberOfOptions = quizDatabaseNumberOfOptions;
    }

    public int getUsedCount() {
        return usedCount;
    }

    public void setUsedCount(int usedCount) {
        this.usedCount = usedCount;
    }

    public int getCorrectlyAnsweredCount() {
        return correctlyAnsweredCount;
    }

    public void setCorrectlyAnsweredCount(int correctlyAnsweredCount) {
        this.correctlyAnsweredCount = correctlyAnsweredCount;
    }

    public String getManageContentQuizSubjectTitle() {
        return manageContentQuizSubjectTitle;
    }

    public void setManageContentQuizSubjectTitle(String manageContentQuizSubjectTitle) {
        this.manageContentQuizSubjectTitle = manageContentQuizSubjectTitle;
    }

    public String getManageContentQuizChapterTitle() {
        return manageContentQuizChapterTitle;
    }

    public void setManageContentQuizChapterTitle(String manageContentQuizChapterTitle) {
        this.manageContentQuizChapterTitle = manageContentQuizChapterTitle;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }
}