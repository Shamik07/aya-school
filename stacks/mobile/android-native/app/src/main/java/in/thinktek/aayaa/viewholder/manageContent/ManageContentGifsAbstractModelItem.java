package in.thinktek.aayaa.viewholder.manageContent;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ManageContentGifsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int manageContentGifRootLayout;
    private int manageContentGifAdapterPosition;
    private int manageContentGifId;
    private String manageContentGifTitle;
    private String manageContentGifLink;
    private int manageContentGifUsedCount;

    private String manageContentGifCategoryTitle;
    private String manageContentGifCategoryImageLink;

    private String dateCreated;

    ManageContentGifsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ManageContentGifsAbstractModelItem) {
            ManageContentGifsAbstractModelItem inItem = (ManageContentGifsAbstractModelItem) inObject;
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

    int getManageContentGifRootLayout() {
        return manageContentGifRootLayout;
    }

    public void setManageContentGifRootLayout(int manageContentGifRootLayout) {
        this.manageContentGifRootLayout = manageContentGifRootLayout;
    }

    public int getManageContentGifAdapterPosition() {
        return manageContentGifAdapterPosition;
    }

    public void setManageContentGifAdapterPosition(int manageContentGifAdapterPosition) {
        this.manageContentGifAdapterPosition = manageContentGifAdapterPosition;
    }

    public int getManageContentGifId() {
        return manageContentGifId;
    }

    public void setManageContentGifId(int manageContentGifId) {
        this.manageContentGifId = manageContentGifId;
    }

    public String getManageContentGifTitle() {
        return manageContentGifTitle;
    }

    public void setManageContentGifTitle(String manageContentGifTitle) {
        this.manageContentGifTitle = manageContentGifTitle;
    }

    public String getManageContentGifLink() {
        return manageContentGifLink;
    }

    public void setManageContentGifLink(String manageContentGifLink) {
        this.manageContentGifLink = manageContentGifLink;
    }

    public int getManageContentGifUsedCount() {
        return manageContentGifUsedCount;
    }

    public void setManageContentGifUsedCount(int manageContentGifUsedCount) {
        this.manageContentGifUsedCount = manageContentGifUsedCount;
    }

    public String getManageContentGifCategoryTitle() {
        return manageContentGifCategoryTitle;
    }

    public void setManageContentGifCategoryTitle(String manageContentGifCategoryTitle) {
        this.manageContentGifCategoryTitle = manageContentGifCategoryTitle;
    }

    public String getManageContentGifCategoryImageLink() {
        return manageContentGifCategoryImageLink;
    }

    public void setManageContentGifCategoryImageLink(String manageContentGifCategoryImageLink) {
        this.manageContentGifCategoryImageLink = manageContentGifCategoryImageLink;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }
}