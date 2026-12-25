package in.thinktek.aayaa.viewholder.appStructure;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AppStructureCoursesAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int appStructureCourseRootLayout;
    private int appStructureCourseAdapterPosition;

    private int courseId;
    private String courseTitle;
    private String courseDescription;
    private String courseAbb;
    private int courseHasImage;
    private String courseImageLink;

    private String streamTitle;
    private String createdByUserName;
    private String numberOfSchools;

    private int numberOfYears;

    AppStructureCoursesAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AppStructureCoursesAbstractModelItem) {
            AppStructureCoursesAbstractModelItem inItem = (AppStructureCoursesAbstractModelItem) inObject;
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

    public int getAppStructureCourseRootLayout() {
        return appStructureCourseRootLayout;
    }

    public void setAppStructureCourseRootLayout(int appStructureCourseRootLayout) {
        this.appStructureCourseRootLayout = appStructureCourseRootLayout;
    }

    public int getAppStructureCourseAdapterPosition() {
        return appStructureCourseAdapterPosition;
    }

    public void setAppStructureCourseAdapterPosition(int appStructureCourseAdapterPosition) {
        this.appStructureCourseAdapterPosition = appStructureCourseAdapterPosition;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
    }

    public String getCourseDescription() {
        return courseDescription;
    }

    public void setCourseDescription(String courseDescription) {
        this.courseDescription = courseDescription;
    }

    public String getCourseAbb() {
        return courseAbb;
    }

    public void setCourseAbb(String courseAbb) {
        this.courseAbb = courseAbb;
    }

    public int getCourseHasImage() {
        return courseHasImage;
    }

    public void setCourseHasImage(int courseHasImage) {
        this.courseHasImage = courseHasImage;
    }

    public String getCourseImageLink() {
        return courseImageLink;
    }

    public void setCourseImageLink(String courseImageLink) {
        this.courseImageLink = courseImageLink;
    }

    public String getStreamTitle() {
        return streamTitle;
    }

    public void setStreamTitle(String streamTitle) {
        this.streamTitle = streamTitle;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public void setCreatedByUserName(String createdByUserName) {
        this.createdByUserName = createdByUserName;
    }

    public String getNumberOfSchools() {
        return numberOfSchools;
    }

    public void setNumberOfSchools(String numberOfSchools) {
        this.numberOfSchools = numberOfSchools;
    }

    public int getNumberOfYears() {
        return numberOfYears;
    }

    public void setNumberOfYears(int numberOfYears) {
        this.numberOfYears = numberOfYears;
    }
}