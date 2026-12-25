package in.thinktek.aayaa.viewholder.appStructure;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AppStructureCourseYearsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int appStructureCourseYearsRootLayout;
    private int appStructureCourseYearsAdapterPosition;

    private int appStructureCourseYearId;
    private String appStructureCourseYearTitle;
    private String appStructureCourseYearAbb;
    private int appStructureCourseYearHasImage;
    private String appStructureCourseYearImageLink;
    private String appStructureCourseYearDescription;
    private int appStructureCourseYearIsDeleted;

    private String appStructureCourseTitle;

    private String appStructureCourseNumberOfSems;

    private String appStructureCourseYearCreatedByUserName;

    AppStructureCourseYearsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AppStructureCourseYearsAbstractModelItem) {
            AppStructureCourseYearsAbstractModelItem inItem = (AppStructureCourseYearsAbstractModelItem) inObject;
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

    public int getAppStructureCourseYearsRootLayout() {
        return appStructureCourseYearsRootLayout;
    }

    public void setAppStructureCourseYearsRootLayout(int appStructureCourseYearsRootLayout) {
        this.appStructureCourseYearsRootLayout = appStructureCourseYearsRootLayout;
    }

    public int getAppStructureCourseYearsAdapterPosition() {
        return appStructureCourseYearsAdapterPosition;
    }

    public void setAppStructureCourseYearsAdapterPosition(int appStructureCourseYearsAdapterPosition) {
        this.appStructureCourseYearsAdapterPosition = appStructureCourseYearsAdapterPosition;
    }

    public int getAppStructureCourseYearIsDeleted() {
        return appStructureCourseYearIsDeleted;
    }

    public void setAppStructureCourseYearIsDeleted(int appStructureCourseYearIsDeleted) {
        this.appStructureCourseYearIsDeleted = appStructureCourseYearIsDeleted;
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

    public String getAppStructureCourseYearAbb() {
        return appStructureCourseYearAbb;
    }

    public void setAppStructureCourseYearAbb(String appStructureCourseYearAbb) {
        this.appStructureCourseYearAbb = appStructureCourseYearAbb;
    }

    public int getAppStructureCourseYearHasImage() {
        return appStructureCourseYearHasImage;
    }

    public void setAppStructureCourseYearHasImage(int appStructureCourseYearHasImage) {
        this.appStructureCourseYearHasImage = appStructureCourseYearHasImage;
    }

    public String getAppStructureCourseYearImageLink() {
        return appStructureCourseYearImageLink;
    }

    public void setAppStructureCourseYearImageLink(String appStructureCourseYearImageLink) {
        this.appStructureCourseYearImageLink = appStructureCourseYearImageLink;
    }

    public String getAppStructureCourseYearDescription() {
        return appStructureCourseYearDescription;
    }

    public void setAppStructureCourseYearDescription(String appStructureCourseYearDescription) {
        this.appStructureCourseYearDescription = appStructureCourseYearDescription;
    }

    public String getAppStructureCourseTitle() {
        return appStructureCourseTitle;
    }

    public void setAppStructureCourseTitle(String appStructureCourseTitle) {
        this.appStructureCourseTitle = appStructureCourseTitle;
    }

    public String getAppStructureCourseNumberOfSems() {
        return appStructureCourseNumberOfSems;
    }

    public void setAppStructureCourseNumberOfSems(String appStructureCourseNumberOfSems) {
        this.appStructureCourseNumberOfSems = appStructureCourseNumberOfSems;
    }

    public String getAppStructureCourseYearCreatedByUserName() {
        return appStructureCourseYearCreatedByUserName;
    }

    public void setAppStructureCourseYearCreatedByUserName(String appStructureCourseYearCreatedByUserName) {
        this.appStructureCourseYearCreatedByUserName = appStructureCourseYearCreatedByUserName;
    }
}