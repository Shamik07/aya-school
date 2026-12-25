package in.thinktek.aayaa.viewholder.appStructure;


import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AppStructureCourseSemsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int appStructureCourseSemsRootLayout;
    private int appStructureCourseSemsAdapterPosition;
    
    private int appStructureCourseSemId;
    private String appStructureCourseSemTitle;
    private String appStructureCourseSemAbb;
    private int appStructureCourseSemHasImage;
    private String appStructureCourseSemImageLink;
    private String appStructureCourseSemDescription;
    private int appStructureCourseSemIsDeleted;

    private int appStructureCourseYearId;
    private String appStructureCourseYearTitle;

    private int appStructureCourseId;
    private String appStructureCourseTitle;
    private int appStructureCourseSemNumberOfUnits;
    
    private String appStructureCourseSemCreatedByUserName;

    private String dateCreated;

    AppStructureCourseSemsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AppStructureCourseSemsAbstractModelItem) {
            AppStructureCourseSemsAbstractModelItem inItem = (AppStructureCourseSemsAbstractModelItem) inObject;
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

    public int getAppStructureCourseSemsRootLayout() {
        return appStructureCourseSemsRootLayout;
    }

    public void setAppStructureCourseSemsRootLayout(int appStructureCourseSemsRootLayout) {
        this.appStructureCourseSemsRootLayout = appStructureCourseSemsRootLayout;
    }

    public int getAppStructureCourseSemsAdapterPosition() {
        return appStructureCourseSemsAdapterPosition;
    }

    public void setAppStructureCourseSemsAdapterPosition(int appStructureCourseSemsAdapterPosition) {
        this.appStructureCourseSemsAdapterPosition = appStructureCourseSemsAdapterPosition;
    }

    public int getAppStructureCourseSemIsDeleted() {
        return appStructureCourseSemIsDeleted;
    }

    public void setAppStructureCourseSemIsDeleted(int appStructureCourseSemIsDeleted) {
        this.appStructureCourseSemIsDeleted = appStructureCourseSemIsDeleted;
    }

    public int getAppStructureCourseSemId() {
        return appStructureCourseSemId;
    }

    public void setAppStructureCourseSemId(int appStructureCourseSemId) {
        this.appStructureCourseSemId = appStructureCourseSemId;
    }

    public String getAppStructureCourseSemTitle() {
        return appStructureCourseSemTitle;
    }

    public void setAppStructureCourseSemTitle(String appStructureCourseSemTitle) {
        this.appStructureCourseSemTitle = appStructureCourseSemTitle;
    }

    public String getAppStructureCourseSemAbb() {
        return appStructureCourseSemAbb;
    }

    public void setAppStructureCourseSemAbb(String appStructureCourseSemAbb) {
        this.appStructureCourseSemAbb = appStructureCourseSemAbb;
    }

    public int getAppStructureCourseSemHasImage() {
        return appStructureCourseSemHasImage;
    }

    public void setAppStructureCourseSemHasImage(int appStructureCourseSemHasImage) {
        this.appStructureCourseSemHasImage = appStructureCourseSemHasImage;
    }

    public String getAppStructureCourseSemImageLink() {
        return appStructureCourseSemImageLink;
    }

    public void setAppStructureCourseSemImageLink(String appStructureCourseSemImageLink) {
        this.appStructureCourseSemImageLink = appStructureCourseSemImageLink;
    }

    public String getAppStructureCourseSemDescription() {
        return appStructureCourseSemDescription;
    }

    public void setAppStructureCourseSemDescription(String appStructureCourseSemDescription) {
        this.appStructureCourseSemDescription = appStructureCourseSemDescription;
    }

    public int getAppStructureCourseYearId() {
        return appStructureCourseYearId;
    }

    public void setAppStructureCourseYearId(int appStructureCourseYearId) {
        this.appStructureCourseYearId = appStructureCourseYearId;
    }

    public String getAppStructureCourseYearTitle() {
        return appStructureCourseYearTitle;
    }

    public void setAppStructureCourseYearTitle(String appStructureCourseYearTitle) {
        this.appStructureCourseYearTitle = appStructureCourseYearTitle;
    }

    public int getAppStructureCourseId() {
        return appStructureCourseId;
    }

    public void setAppStructureCourseId(int appStructureCourseId) {
        this.appStructureCourseId = appStructureCourseId;
    }

    public String getAppStructureCourseTitle() {
        return appStructureCourseTitle;
    }

    public void setAppStructureCourseTitle(String appStructureCourseTitle) {
        this.appStructureCourseTitle = appStructureCourseTitle;
    }

    public String getAppStructureCourseSemCreatedByUserName() {
        return appStructureCourseSemCreatedByUserName;
    }

    public void setAppStructureCourseSemCreatedByUserName(String appStructureCourseSemCreatedByUserName) {
        this.appStructureCourseSemCreatedByUserName = appStructureCourseSemCreatedByUserName;
    }

    public int getAppStructureCourseSemNumberOfUnits() {
        return appStructureCourseSemNumberOfUnits;
    }

    public void setAppStructureCourseSemNumberOfUnits(int appStructureCourseSemNumberOfUnits) {
        this.appStructureCourseSemNumberOfUnits = appStructureCourseSemNumberOfUnits;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }
}