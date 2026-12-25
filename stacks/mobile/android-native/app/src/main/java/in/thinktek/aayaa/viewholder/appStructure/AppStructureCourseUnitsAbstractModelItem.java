package in.thinktek.aayaa.viewholder.appStructure;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AppStructureCourseUnitsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int appStructureCourseUnitsRootLayout;
    private int appStructureCourseUnitsAdapterPosition;
    
    private int appStructureCourseUnitId;
    private String appStructureCourseUnitTitle;
    private String appStructureCourseUnitAbb;
    private int appStructureCourseUnitHasImage;
    private String appStructureCourseUnitImageLink;
    private String appStructureCourseUnitDescription;
    private int appStructureCourseUnitIsDeleted;

    private String appStructureCourseSemTitle;

    private String appStructureCourseYearTitle;

    private String appStructureCourseUnitCreatedByUserName;

    AppStructureCourseUnitsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AppStructureCourseUnitsAbstractModelItem) {
            AppStructureCourseUnitsAbstractModelItem inItem = (AppStructureCourseUnitsAbstractModelItem) inObject;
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

    public int getAppStructureCourseUnitsRootLayout() {
        return appStructureCourseUnitsRootLayout;
    }

    public void setAppStructureCourseUnitsRootLayout(int appStructureCourseUnitsRootLayout) {
        this.appStructureCourseUnitsRootLayout = appStructureCourseUnitsRootLayout;
    }

    public int getAppStructureCourseUnitsAdapterPosition() {
        return appStructureCourseUnitsAdapterPosition;
    }

    public void setAppStructureCourseUnitsAdapterPosition(int appStructureCourseUnitsAdapterPosition) {
        this.appStructureCourseUnitsAdapterPosition = appStructureCourseUnitsAdapterPosition;
    }

    public int getAppStructureCourseUnitIsDeleted() {
        return appStructureCourseUnitIsDeleted;
    }

    public void setAppStructureCourseUnitIsDeleted(int appStructureCourseUnitIsDeleted) {
        this.appStructureCourseUnitIsDeleted = appStructureCourseUnitIsDeleted;
    }

    public int getAppStructureCourseUnitId() {
        return appStructureCourseUnitId;
    }

    public void setAppStructureCourseUnitId(int appStructureCourseUnitId) {
        this.appStructureCourseUnitId = appStructureCourseUnitId;
    }

    public String getAppStructureCourseUnitTitle() {
        return appStructureCourseUnitTitle;
    }

    public void setAppStructureCourseUnitTitle(String appStructureCourseUnitTitle) {
        this.appStructureCourseUnitTitle = appStructureCourseUnitTitle;
    }

    public String getAppStructureCourseUnitAbb() {
        return appStructureCourseUnitAbb;
    }

    public void setAppStructureCourseUnitAbb(String appStructureCourseUnitAbb) {
        this.appStructureCourseUnitAbb = appStructureCourseUnitAbb;
    }

    public int getAppStructureCourseUnitHasImage() {
        return appStructureCourseUnitHasImage;
    }

    public void setAppStructureCourseUnitHasImage(int appStructureCourseUnitHasImage) {
        this.appStructureCourseUnitHasImage = appStructureCourseUnitHasImage;
    }

    public String getAppStructureCourseUnitImageLink() {
        return appStructureCourseUnitImageLink;
    }

    public void setAppStructureCourseUnitImageLink(String appStructureCourseUnitImageLink) {
        this.appStructureCourseUnitImageLink = appStructureCourseUnitImageLink;
    }

    public String getAppStructureCourseUnitDescription() {
        return appStructureCourseUnitDescription;
    }

    public void setAppStructureCourseUnitDescription(String appStructureCourseUnitDescription) {
        this.appStructureCourseUnitDescription = appStructureCourseUnitDescription;
    }

    public String getAppStructureCourseSemTitle() {
        return appStructureCourseSemTitle;
    }

    public void setAppStructureCourseSemTitle(String appStructureCourseSemTitle) {
        this.appStructureCourseSemTitle = appStructureCourseSemTitle;
    }

    public String getAppStructureCourseYearTitle() {
        return appStructureCourseYearTitle;
    }

    public void setAppStructureCourseYearTitle(String appStructureCourseYearTitle) {
        this.appStructureCourseYearTitle = appStructureCourseYearTitle;
    }

    public String getAppStructureCourseUnitCreatedByUserName() {
        return appStructureCourseUnitCreatedByUserName;
    }

    public void setAppStructureCourseUnitCreatedByUserName(String appStructureCourseUnitCreatedByUserName) {
        this.appStructureCourseUnitCreatedByUserName = appStructureCourseUnitCreatedByUserName;
    }
}