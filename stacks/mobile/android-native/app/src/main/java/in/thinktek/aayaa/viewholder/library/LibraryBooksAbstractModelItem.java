package in.thinktek.aayaa.viewholder.library;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class LibraryBooksAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int libraryBooksId;
    private int libraryBooksRootLayout;
    private int libraryBooksAdapterPosition;
    private String libraryBooksLink;
    private String libraryBooksStoreId;
    private String libraryBooksImageLink;
    private String libraryBooksAuthor;
    private String libraryBooksTitle;
    private String libraryBooksPages;
    private String libraryBooksDescription;


    LibraryBooksAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof LibraryBooksAbstractModelItem) {
            LibraryBooksAbstractModelItem inItem = (LibraryBooksAbstractModelItem) inObject;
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

    int getLibraryBooksRootLayout() {
        return libraryBooksRootLayout;
    }

    public void setLibraryBooksRootLayout(int libraryBooksRootLayout) {
        this.libraryBooksRootLayout = libraryBooksRootLayout;
    }

    public int getLibraryBooksId() {
        return libraryBooksId;
    }

    public void setLibraryBooksId(int libraryBooksId) {
        this.libraryBooksId = libraryBooksId;
    }

    public int getLibraryBooksAdapterPosition() {
        return libraryBooksAdapterPosition;
    }

    public void setLibraryBooksAdapterPosition(int libraryBooksAdapterPosition) {
        this.libraryBooksAdapterPosition = libraryBooksAdapterPosition;
    }

    public String getLibraryBooksLink() {
        return libraryBooksLink;
    }

    public void setLibraryBooksLink(String libraryBooksLink) {
        this.libraryBooksLink = libraryBooksLink;
    }

    public String getLibraryBooksStoreId() {
        return libraryBooksStoreId;
    }

    public void setLibraryBooksStoreId(String libraryBooksStoreId) {
        this.libraryBooksStoreId = libraryBooksStoreId;
    }

    public String getLibraryBooksImageLink() {
        return libraryBooksImageLink;
    }

    public void setLibraryBooksImageLink(String libraryBooksImageLink) {
        this.libraryBooksImageLink = libraryBooksImageLink;
    }

    public String getLibraryBooksAuthor() {
        return libraryBooksAuthor;
    }

    public void setLibraryBooksAuthor(String libraryBooksAuthor) {
        this.libraryBooksAuthor = libraryBooksAuthor;
    }

    public String getLibraryBooksTitle() {
        return libraryBooksTitle;
    }

    public void setLibraryBooksTitle(String libraryBooksTitle) {
        this.libraryBooksTitle = libraryBooksTitle;
    }

    public String getLibraryBooksPages() {
        return libraryBooksPages;
    }

    public void setLibraryBooksPages(String libraryBooksPages) {
        this.libraryBooksPages = libraryBooksPages;
    }

    public String getLibraryBooksDescription() {
        return libraryBooksDescription;
    }

    public void setLibraryBooksDescription(String libraryBooksDescription) {
        this.libraryBooksDescription = libraryBooksDescription;
    }
}