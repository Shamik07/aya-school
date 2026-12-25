package in.thinktek.aayaa.viewholder.library;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class LibraryAppsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int libraryAppsId;
    private int libraryAppsRootLayout;
    private int libraryAppsAdapterPosition;
    private String libraryAppsLink;
    private String libraryAppsPackageName;
    private String libraryAppsImageLink;
    private String libraryAppsAuthor;
    private String libraryAppsTitle;
    private String libraryAppsRatings;
    private String libraryAppsDescription;

    LibraryAppsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof LibraryAppsAbstractModelItem) {
            LibraryAppsAbstractModelItem inItem = (LibraryAppsAbstractModelItem) inObject;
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

    public int getLibraryAppsRootLayout() {
        return libraryAppsRootLayout;
    }

    public void setLibraryAppsRootLayout(int libraryAppsRootLayout) {
        this.libraryAppsRootLayout = libraryAppsRootLayout;
    }

    public int getLibraryAppsId() {
        return libraryAppsId;
    }

    public void setLibraryAppsId(int libraryAppsId) {
        this.libraryAppsId = libraryAppsId;
    }

    public int getLibraryAppsAdapterPosition() {
        return libraryAppsAdapterPosition;
    }

    public void setLibraryAppsAdapterPosition(int libraryAppsAdapterPosition) {
        this.libraryAppsAdapterPosition = libraryAppsAdapterPosition;
    }

    public String getLibraryAppsLink() {
        return libraryAppsLink;
    }

    public void setLibraryAppsLink(String libraryAppsLink) {
        this.libraryAppsLink = libraryAppsLink;
    }

    public String getLibraryAppsPackageName() {
        return libraryAppsPackageName;
    }

    public void setLibraryAppsPackageName(String libraryAppsPackageName) {
        this.libraryAppsPackageName = libraryAppsPackageName;
    }

    public String getLibraryAppsImageLink() {
        return libraryAppsImageLink;
    }

    public void setLibraryAppsImageLink(String libraryAppsImageLink) {
        this.libraryAppsImageLink = libraryAppsImageLink;
    }

    public String getLibraryAppsAuthor() {
        return libraryAppsAuthor;
    }

    public void setLibraryAppsAuthor(String libraryAppsAuthor) {
        this.libraryAppsAuthor = libraryAppsAuthor;
    }

    public String getLibraryAppsTitle() {
        return libraryAppsTitle;
    }

    public void setLibraryAppsTitle(String libraryAppsTitle) {
        this.libraryAppsTitle = libraryAppsTitle;
    }

    public String getLibraryAppsRatings() {
        return libraryAppsRatings;
    }

    public void setLibraryAppsRatings(String libraryAppsRatings) {
        this.libraryAppsRatings = libraryAppsRatings;
    }

    public String getLibraryAppsDescription() {
        return libraryAppsDescription;
    }

    public void setLibraryAppsDescription(String libraryAppsDescription) {
        this.libraryAppsDescription = libraryAppsDescription;
    }
}