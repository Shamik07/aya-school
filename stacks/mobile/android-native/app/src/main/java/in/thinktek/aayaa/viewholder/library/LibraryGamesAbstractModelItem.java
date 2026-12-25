package in.thinktek.aayaa.viewholder.library;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class LibraryGamesAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int libraryGamesId;
    private int libraryGamesRootLayout;
    private int libraryGamesAdapterPosition;
    private String libraryGamesLink;
    private String libraryGamesPackageName;
    private String libraryGamesImageLink;
    private String libraryGamesAuthor;
    private String libraryGamesTitle;
    private String libraryGamesRatings;
    private String libraryGamesDescription;


    LibraryGamesAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof LibraryGamesAbstractModelItem) {
            LibraryGamesAbstractModelItem inItem = (LibraryGamesAbstractModelItem) inObject;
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

    public int getLibraryGamesRootLayout() {
        return libraryGamesRootLayout;
    }

    public void setLibraryGamesRootLayout(int libraryGamesRootLayout) {
        this.libraryGamesRootLayout = libraryGamesRootLayout;
    }

    public int getLibraryGamesId() {
        return libraryGamesId;
    }

    public void setLibraryGamesId(int libraryGamesId) {
        this.libraryGamesId = libraryGamesId;
    }

    public int getLibraryGamesAdapterPosition() {
        return libraryGamesAdapterPosition;
    }

    public void setLibraryGamesAdapterPosition(int libraryGamesAdapterPosition) {
        this.libraryGamesAdapterPosition = libraryGamesAdapterPosition;
    }

    public String getLibraryGamesLink() {
        return libraryGamesLink;
    }

    public void setLibraryGamesLink(String libraryGamesLink) {
        this.libraryGamesLink = libraryGamesLink;
    }

    public String getLibraryGamesPackageName() {
        return libraryGamesPackageName;
    }

    public void setLibraryGamesPackageName(String libraryGamesPackageName) {
        this.libraryGamesPackageName = libraryGamesPackageName;
    }

    public String getLibraryGamesImageLink() {
        return libraryGamesImageLink;
    }

    public void setLibraryGamesImageLink(String libraryGamesImageLink) {
        this.libraryGamesImageLink = libraryGamesImageLink;
    }

    public String getLibraryGamesAuthor() {
        return libraryGamesAuthor;
    }

    public void setLibraryGamesAuthor(String libraryGamesAuthor) {
        this.libraryGamesAuthor = libraryGamesAuthor;
    }

    public String getLibraryGamesTitle() {
        return libraryGamesTitle;
    }

    public void setLibraryGamesTitle(String libraryGamesTitle) {
        this.libraryGamesTitle = libraryGamesTitle;
    }

    public String getLibraryGamesRatings() {
        return libraryGamesRatings;
    }

    public void setLibraryGamesRatings(String libraryGamesRatings) {
        this.libraryGamesRatings = libraryGamesRatings;
    }

    public String getLibraryGamesDescription() {
        return libraryGamesDescription;
    }

    public void setLibraryGamesDescription(String libraryGamesDescription) {
        this.libraryGamesDescription = libraryGamesDescription;
    }
}