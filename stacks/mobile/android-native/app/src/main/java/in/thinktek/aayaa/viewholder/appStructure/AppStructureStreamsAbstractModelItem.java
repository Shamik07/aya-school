package in.thinktek.aayaa.viewholder.appStructure;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AppStructureStreamsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int appStructureStreamsRootLayout;
    private int appStructureStreamsAdapterPosition;
    private int appStructureStreamsId;
    private String appStructureStreamTitle;
    private String appStructureStreamAbb;
    private String appStructureStreamImageLink;
    private int appStructureStreamHasImage;
    private String appStructureStreamDescription;
    private int appStructureStreamsIsDeleted;
    private int appStructureStreamsNumberOfSchools;

    private String appStructureStreamCreatedByUserName;

    AppStructureStreamsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AppStructureStreamsAbstractModelItem) {
            AppStructureStreamsAbstractModelItem inItem = (AppStructureStreamsAbstractModelItem) inObject;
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

    public int getAppStructureStreamsRootLayout() {
        return appStructureStreamsRootLayout;
    }

    public void setAppStructureStreamsRootLayout(int appStructureStreamsRootLayout) {
        this.appStructureStreamsRootLayout = appStructureStreamsRootLayout;
    }

    public int getAppStructureStreamsAdapterPosition() {
        return appStructureStreamsAdapterPosition;
    }

    public void setAppStructureStreamsAdapterPosition(int appStructureStreamsAdapterPosition) {
        this.appStructureStreamsAdapterPosition = appStructureStreamsAdapterPosition;
    }

    public int getAppStructureStreamsId() {
        return appStructureStreamsId;
    }

    public void setAppStructureStreamsId(int appStructureStreamsId) {
        this.appStructureStreamsId = appStructureStreamsId;
    }

    public int getAppStructureStreamsIsDeleted() {
        return appStructureStreamsIsDeleted;
    }

    public void setAppStructureStreamsIsDeleted(int appStructureStreamsIsDeleted) {
        this.appStructureStreamsIsDeleted = appStructureStreamsIsDeleted;
    }

    public String getAppStructureStreamTitle() {
        return appStructureStreamTitle;
    }

    public void setAppStructureStreamTitle(String appStructureStreamTitle) {
        this.appStructureStreamTitle = appStructureStreamTitle;
    }

    public String getAppStructureStreamAbb() {
        return appStructureStreamAbb;
    }

    public void setAppStructureStreamAbb(String appStructureStreamAbb) {
        this.appStructureStreamAbb = appStructureStreamAbb;
    }

    public String getAppStructureStreamImageLink() {
        return appStructureStreamImageLink;
    }

    public void setAppStructureStreamImageLink(String appStructureStreamImageLink) {
        this.appStructureStreamImageLink = appStructureStreamImageLink;
    }

    public int getAppStructureStreamHasImage() {
        return appStructureStreamHasImage;
    }

    public void setAppStructureStreamHasImage(int appStructureStreamHasImage) {
        this.appStructureStreamHasImage = appStructureStreamHasImage;
    }

    public String getAppStructureStreamDescription() {
        return appStructureStreamDescription;
    }

    public void setAppStructureStreamDescription(String appStructureStreamDescription) {
        this.appStructureStreamDescription = appStructureStreamDescription;
    }

    public String getAppStructureStreamCreatedByUserName() {
        return appStructureStreamCreatedByUserName;
    }

    public void setAppStructureStreamCreatedByUserName(String appStructureStreamCreatedByUserName) {
        this.appStructureStreamCreatedByUserName = appStructureStreamCreatedByUserName;
    }

    public int getAppStructureStreamsNumberOfSchools() {
        return appStructureStreamsNumberOfSchools;
    }

    public void setAppStructureStreamsNumberOfSchools(int appStructureStreamsNumberOfSchools) {
        this.appStructureStreamsNumberOfSchools = appStructureStreamsNumberOfSchools;
    }
}