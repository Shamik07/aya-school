package in.thinktek.aayaa.viewholder.appStructure;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AppStructureSubjectsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int appStructureSubjectsRootLayout;
    private int appStructureSubjectsAdapterPosition;

    private int appStructureSubjectId;
    private String appStructureSubjectTitle;
    private String appStructureSubjectAbb;
    private String appStructureSubjectImageLink;
    private int appStructureSubjectHasImage;

    private String appStructureSubjectCourseTitle;
    private String appStructureSubjectCourseYearTitle;
    private int appStructureSubjectCourseHasSem;
    private String appStructureSubjectCourseSemTitle;

    private int appStructureSubjectCourseHasUnit;
    private String appStructureSubjectCourseUnitTitle;

    private int appStructureSubjectNumberOfChapters;

    AppStructureSubjectsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AppStructureSubjectsAbstractModelItem) {
            AppStructureSubjectsAbstractModelItem inItem = (AppStructureSubjectsAbstractModelItem) inObject;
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

    public int getAppStructureSubjectsRootLayout() {
        return appStructureSubjectsRootLayout;
    }

    public void setAppStructureSubjectsRootLayout(int appStructureSubjectsRootLayout) {
        this.appStructureSubjectsRootLayout = appStructureSubjectsRootLayout;
    }

    public int getAppStructureSubjectsAdapterPosition() {
        return appStructureSubjectsAdapterPosition;
    }

    public void setAppStructureSubjectsAdapterPosition(int appStructureSubjectsAdapterPosition) {
        this.appStructureSubjectsAdapterPosition = appStructureSubjectsAdapterPosition;
    }

    public int getAppStructureSubjectId() {
        return appStructureSubjectId;
    }

    public void setAppStructureSubjectId(int appStructureSubjectId) {
        this.appStructureSubjectId = appStructureSubjectId;
    }

    public String getAppStructureSubjectTitle() {
        return appStructureSubjectTitle;
    }

    public void setAppStructureSubjectTitle(String appStructureSubjectTitle) {
        this.appStructureSubjectTitle = appStructureSubjectTitle;
    }

    public String getAppStructureSubjectAbb() {
        return appStructureSubjectAbb;
    }

    public void setAppStructureSubjectAbb(String appStructureSubjectAbb) {
        this.appStructureSubjectAbb = appStructureSubjectAbb;
    }

    public String getAppStructureSubjectImageLink() {
        return appStructureSubjectImageLink;
    }

    public void setAppStructureSubjectImageLink(String appStructureSubjectImageLink) {
        this.appStructureSubjectImageLink = appStructureSubjectImageLink;
    }

    public int getAppStructureSubjectHasImage() {
        return appStructureSubjectHasImage;
    }

    public void setAppStructureSubjectHasImage(int appStructureSubjectHasImage) {
        this.appStructureSubjectHasImage = appStructureSubjectHasImage;
    }

    public String getAppStructureSubjectCourseTitle() {
        return appStructureSubjectCourseTitle;
    }

    public void setAppStructureSubjectCourseTitle(String appStructureSubjectCourseTitle) {
        this.appStructureSubjectCourseTitle = appStructureSubjectCourseTitle;
    }

    public String getAppStructureSubjectCourseYearTitle() {
        return appStructureSubjectCourseYearTitle;
    }

    public void setAppStructureSubjectCourseYearTitle(String appStructureSubjectCourseYearTitle) {
        this.appStructureSubjectCourseYearTitle = appStructureSubjectCourseYearTitle;
    }

    public int getAppStructureSubjectCourseHasSem() {
        return appStructureSubjectCourseHasSem;
    }

    public void setAppStructureSubjectCourseHasSem(int appStructureSubjectCourseHasSem) {
        this.appStructureSubjectCourseHasSem = appStructureSubjectCourseHasSem;
    }

    public String getAppStructureSubjectCourseSemTitle() {
        return appStructureSubjectCourseSemTitle;
    }

    public void setAppStructureSubjectCourseSemTitle(String appStructureSubjectCourseSemTitle) {
        this.appStructureSubjectCourseSemTitle = appStructureSubjectCourseSemTitle;
    }

    public int getAppStructureSubjectCourseHasUnit() {
        return appStructureSubjectCourseHasUnit;
    }

    public void setAppStructureSubjectCourseHasUnit(int appStructureSubjectCourseHasUnit) {
        this.appStructureSubjectCourseHasUnit = appStructureSubjectCourseHasUnit;
    }

    public String getAppStructureSubjectCourseUnitTitle() {
        return appStructureSubjectCourseUnitTitle;
    }

    public void setAppStructureSubjectCourseUnitTitle(String appStructureSubjectCourseUnitTitle) {
        this.appStructureSubjectCourseUnitTitle = appStructureSubjectCourseUnitTitle;
    }

    public int getAppStructureSubjectNumberOfChapters() {
        return appStructureSubjectNumberOfChapters;
    }

    public void setAppStructureSubjectNumberOfChapters(int appStructureSubjectNumberOfChapters) {
        this.appStructureSubjectNumberOfChapters = appStructureSubjectNumberOfChapters;
    }
}