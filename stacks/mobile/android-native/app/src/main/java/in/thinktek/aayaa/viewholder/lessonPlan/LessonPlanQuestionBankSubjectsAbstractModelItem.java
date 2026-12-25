package in.thinktek.aayaa.viewholder.lessonPlan;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class LessonPlanQuestionBankSubjectsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int lessonPlanSubjectId;
    private int lessonPlanSubjectRootLayout;
    private int lessonPlanSubjectAdapterPosition;
    private String lessonPlanSubjectTitle;
    private int lessonPlanSubjectHasImage;
    private String lessonPlanSubjectImageLink;
    private String lessonPlanSubjectAbb;
    private int isQuestionBank;

    LessonPlanQuestionBankSubjectsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof LessonPlanQuestionBankSubjectsAbstractModelItem) {
            LessonPlanQuestionBankSubjectsAbstractModelItem inItem = (LessonPlanQuestionBankSubjectsAbstractModelItem) inObject;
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

    int getLessonPlanSubjectId() {
        return lessonPlanSubjectId;
    }

    public void setLessonPlanSubjectId(int lessonPlanSubjectId) {
        this.lessonPlanSubjectId = lessonPlanSubjectId;
    }

    public int getLessonPlanSubjectRootLayout() {
        return lessonPlanSubjectRootLayout;
    }

    public void setLessonPlanSubjectRootLayout(int lessonPlanSubjectRootLayout) {
        this.lessonPlanSubjectRootLayout = lessonPlanSubjectRootLayout;
    }

    public int getLessonPlanSubjectAdapterPosition() {
        return lessonPlanSubjectAdapterPosition;
    }

    public void setLessonPlanSubjectAdapterPosition(int lessonPlanSubjectAdapterPosition) {
        this.lessonPlanSubjectAdapterPosition = lessonPlanSubjectAdapterPosition;
    }

    public String getLessonPlanSubjectTitle() {
        return lessonPlanSubjectTitle;
    }

    public void setLessonPlanSubjectTitle(String lessonPlanSubjectTitle) {
        this.lessonPlanSubjectTitle = lessonPlanSubjectTitle;
    }

    public int getLessonPlanSubjectHasImage() {
        return lessonPlanSubjectHasImage;
    }

    public void setLessonPlanSubjectHasImage(int lessonPlanSubjectHasImage) {
        this.lessonPlanSubjectHasImage = lessonPlanSubjectHasImage;
    }

    public String getLessonPlanSubjectImageLink() {
        return lessonPlanSubjectImageLink;
    }

    public void setLessonPlanSubjectImageLink(String lessonPlanSubjectImageLink) {
        this.lessonPlanSubjectImageLink = lessonPlanSubjectImageLink;
    }

    public String getLessonPlanSubjectAbb() {
        return lessonPlanSubjectAbb;
    }

    public void setLessonPlanSubjectAbb(String lessonPlanSubjectAbb) {
        this.lessonPlanSubjectAbb = lessonPlanSubjectAbb;
    }

    public int getIsQuestionBank() {
        return isQuestionBank;
    }

    public void setIsQuestionBank(int isQuestionBank) {
        this.isQuestionBank = isQuestionBank;
    }
}