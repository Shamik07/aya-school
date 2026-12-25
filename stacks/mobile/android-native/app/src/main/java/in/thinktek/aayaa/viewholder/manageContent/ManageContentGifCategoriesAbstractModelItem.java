package in.thinktek.aayaa.viewholder.manageContent;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ManageContentGifCategoriesAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {
    private String id;
    private int manageContentGifCategoryRootLayout;
    private int manageContentGifCategoryAdapterPosition;
    private int manageContentGifCategoryId;
    private String manageContentGifCategoryTitle;
    private String manageContentGifCategoryIconLink;
    private int manageContentGifCategoryNumberOfGifs;
    private int manageContentGifCategoryUsedCount;

    private String dateCreated;

    ManageContentGifCategoriesAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ManageContentGifCategoriesAbstractModelItem) {
            ManageContentGifCategoriesAbstractModelItem inItem = (ManageContentGifCategoriesAbstractModelItem) inObject;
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

    int getManageContentGifCategoryRootLayout() {
        return manageContentGifCategoryRootLayout;
    }

    public void setManageContentGifCategoryRootLayout(int manageContentGifCategoryRootLayout) {
        this.manageContentGifCategoryRootLayout = manageContentGifCategoryRootLayout;
    }

    public int getManageContentGifCategoryAdapterPosition() {
        return manageContentGifCategoryAdapterPosition;
    }

    public void setManageContentGifCategoryAdapterPosition(int manageContentGifCategoryAdapterPosition) {
        this.manageContentGifCategoryAdapterPosition = manageContentGifCategoryAdapterPosition;
    }


    public int getManageContentGifCategoryUsedCount() {
        return manageContentGifCategoryUsedCount;
    }

    public void setManageContentGifCategoryUsedCount(int manageContentGifCategoryUsedCount) {
        this.manageContentGifCategoryUsedCount = manageContentGifCategoryUsedCount;
    }

    public int getManageContentGifCategoryId() {
        return manageContentGifCategoryId;
    }

    public void setManageContentGifCategoryId(int manageContentGifCategoryId) {
        this.manageContentGifCategoryId = manageContentGifCategoryId;
    }

    public String getManageContentGifCategoryTitle() {
        return manageContentGifCategoryTitle;
    }

    public void setManageContentGifCategoryTitle(String manageContentGifCategoryTitle) {
        this.manageContentGifCategoryTitle = manageContentGifCategoryTitle;
    }

    public String getManageContentGifCategoryIconLink() {
        return manageContentGifCategoryIconLink;
    }

    public void setManageContentGifCategoryIconLink(String manageContentGifCategoryIconLink) {
        this.manageContentGifCategoryIconLink = manageContentGifCategoryIconLink;
    }

    public int getManageContentGifCategoryNumberOfGifs() {
        return manageContentGifCategoryNumberOfGifs;
    }

    public void setManageContentGifCategoryNumberOfGifs(int manageContentGifCategoryNumberOfGifs) {
        this.manageContentGifCategoryNumberOfGifs = manageContentGifCategoryNumberOfGifs;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }
}