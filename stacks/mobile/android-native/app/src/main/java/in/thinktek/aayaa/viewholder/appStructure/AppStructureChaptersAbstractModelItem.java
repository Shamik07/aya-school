package in.thinktek.aayaa.viewholder.appStructure;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AppStructureChaptersAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int appStructureChaptersRootLayout;
    private int appStructureChaptersAdapterPosition;

    private int chapterId;
    private String chapterTitle;
    private int chapterPosition;

    private String subjectTitle;
    private String subjectAbb;
    private int subjectHasImage;
    private String subjectImageLink;

    private String courseYearTitle;
    private String courseTitle;

    AppStructureChaptersAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AppStructureChaptersAbstractModelItem) {
            AppStructureChaptersAbstractModelItem inItem = (AppStructureChaptersAbstractModelItem) inObject;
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

    int getAppStructureChaptersRootLayout() {
        return appStructureChaptersRootLayout;
    }

    public void setAppStructureChaptersRootLayout(int appStructureChaptersRootLayout) {
        this.appStructureChaptersRootLayout = appStructureChaptersRootLayout;
    }

    public int getAppStructureChaptersAdapterPosition() {
        return appStructureChaptersAdapterPosition;
    }

    void setAppStructureChaptersAdapterPosition(int appStructureChaptersAdapterPosition) {
        this.appStructureChaptersAdapterPosition = appStructureChaptersAdapterPosition;
    }

    public int getChapterId() {
        return chapterId;
    }

    public void setChapterId(int chapterId) {
        this.chapterId = chapterId;
    }

    public String getChapterTitle() {
        return chapterTitle;
    }

    public void setChapterTitle(String chapterTitle) {
        this.chapterTitle = chapterTitle;
    }

    public int getChapterPosition() {
        return chapterPosition;
    }

    public void setChapterPosition(int chapterPosition) {
        this.chapterPosition = chapterPosition;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public void setSubjectTitle(String subjectTitle) {
        this.subjectTitle = subjectTitle;
    }

    public String getSubjectAbb() {
        return subjectAbb;
    }

    public void setSubjectAbb(String subjectAbb) {
        this.subjectAbb = subjectAbb;
    }

    public int getSubjectHasImage() {
        return subjectHasImage;
    }

    public void setSubjectHasImage(int subjectHasImage) {
        this.subjectHasImage = subjectHasImage;
    }

    public String getSubjectImageLink() {
        return subjectImageLink;
    }

    public void setSubjectImageLink(String subjectImageLink) {
        this.subjectImageLink = subjectImageLink;
    }

    public String getCourseYearTitle() {
        return courseYearTitle;
    }

    public void setCourseYearTitle(String courseYearTitle) {
        this.courseYearTitle = courseYearTitle;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
    }
}