package in.thinktek.aayaa.viewholder.manageContent;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ManageContentBooksAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int manageContentBooksRootLayout;
    private int manageContentBooksAdapterPosition;
    private int manageContentBookId;
    private String manageContentBookTitle;
    private String manageContentBookDescription;
    private String manageContentBookImageLink;
    private String manageContentBookLink;
    private String manageContentBookAuthor;
    private String manageContentBookNumberOfPages;
    private int manageContentBookIsPublic;
    private int manageContentBookClickCount;
    private String manageContentBookStoreId;

    private String manageContentBookSubjectTitle;

    private String manageContentBookSchoolTitle;

    private String dateCreated;


    ManageContentBooksAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ManageContentBooksAbstractModelItem) {
            ManageContentBooksAbstractModelItem inItem = (ManageContentBooksAbstractModelItem) inObject;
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

    public int getManageContentBooksRootLayout() {
        return manageContentBooksRootLayout;
    }

    public void setManageContentBooksRootLayout(int manageContentBooksRootLayout) {
        this.manageContentBooksRootLayout = manageContentBooksRootLayout;
    }

    public int getManageContentBooksAdapterPosition() {
        return manageContentBooksAdapterPosition;
    }

    public void setManageContentBooksAdapterPosition(int manageContentBooksAdapterPosition) {
        this.manageContentBooksAdapterPosition = manageContentBooksAdapterPosition;
    }

    public int getManageContentBookId() {
        return manageContentBookId;
    }

    public void setManageContentBookId(int manageContentBookId) {
        this.manageContentBookId = manageContentBookId;
    }

    public String getManageContentBookTitle() {
        return manageContentBookTitle;
    }

    public void setManageContentBookTitle(String manageContentBookTitle) {
        this.manageContentBookTitle = manageContentBookTitle;
    }

    public String getManageContentBookDescription() {
        return manageContentBookDescription;
    }

    public void setManageContentBookDescription(String manageContentBookDescription) {
        this.manageContentBookDescription = manageContentBookDescription;
    }

    public String getManageContentBookStoreId() {
        return manageContentBookStoreId;
    }

    public void setManageContentBookStoreId(String manageContentBookStoreId) {
        this.manageContentBookStoreId = manageContentBookStoreId;
    }

    public String getManageContentBookImageLink() {
        return manageContentBookImageLink;
    }

    public void setManageContentBookImageLink(String manageContentBookImageLink) {
        this.manageContentBookImageLink = manageContentBookImageLink;
    }

    public String getManageContentBookLink() {
        return manageContentBookLink;
    }

    public void setManageContentBookLink(String manageContentBookLink) {
        this.manageContentBookLink = manageContentBookLink;
    }

    public String getManageContentBookAuthor() {
        return manageContentBookAuthor;
    }

    public void setManageContentBookAuthor(String manageContentBookAuthor) {
        this.manageContentBookAuthor = manageContentBookAuthor;
    }

    public String getManageContentBookNumberOfPages() {
        return manageContentBookNumberOfPages;
    }

    public void setManageContentBookNumberOfPages(String manageContentBookNumberOfPages) {
        this.manageContentBookNumberOfPages = manageContentBookNumberOfPages;
    }

    public int getManageContentBookIsPublic() {
        return manageContentBookIsPublic;
    }

    public void setManageContentBookIsPublic(int manageContentBookIsPublic) {
        this.manageContentBookIsPublic = manageContentBookIsPublic;
    }

    public int getManageContentBookClickCount() {
        return manageContentBookClickCount;
    }

    public void setManageContentBookClickCount(int manageContentBookClickCount) {
        this.manageContentBookClickCount = manageContentBookClickCount;
    }

    public String getManageContentBookSubjectTitle() {
        return manageContentBookSubjectTitle;
    }

    public void setManageContentBookSubjectTitle(String manageContentBookSubjectTitle) {
        this.manageContentBookSubjectTitle = manageContentBookSubjectTitle;
    }

    public String getManageContentBookSchoolTitle() {
        return manageContentBookSchoolTitle;
    }

    public void setManageContentBookSchoolTitle(String manageContentBookSchoolTitle) {
        this.manageContentBookSchoolTitle = manageContentBookSchoolTitle;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }
}