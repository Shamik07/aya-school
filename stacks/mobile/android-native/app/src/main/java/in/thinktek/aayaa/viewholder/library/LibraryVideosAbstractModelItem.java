package in.thinktek.aayaa.viewholder.library;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class LibraryVideosAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int libraryVideosId;
    private int libraryVideosRootLayout;
    private int libraryVideosAdapterPosition;
    private String libraryVideosLink;
    private String libraryVideosYoutubeId;
    private String libraryVideosImageLink;
    private String libraryVideosAuthor;
    private String libraryVideosTitle;
    private String libraryVideosDuration;
    private String libraryVideosDescription;

    LibraryVideosAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof LibraryVideosAbstractModelItem) {
            LibraryVideosAbstractModelItem inItem = (LibraryVideosAbstractModelItem) inObject;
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

    public int getLibraryVideosRootLayout() {
        return libraryVideosRootLayout;
    }

    public void setLibraryVideosRootLayout(int libraryVideosRootLayout) {
        this.libraryVideosRootLayout = libraryVideosRootLayout;
    }

    public int getLibraryVideosId() {
        return libraryVideosId;
    }

    public void setLibraryVideosId(int libraryVideosId) {
        this.libraryVideosId = libraryVideosId;
    }

    public int getLibraryVideosAdapterPosition() {
        return libraryVideosAdapterPosition;
    }

    public void setLibraryVideosAdapterPosition(int libraryVideosAdapterPosition) {
        this.libraryVideosAdapterPosition = libraryVideosAdapterPosition;
    }

    public String getLibraryVideosLink() {
        return libraryVideosLink;
    }

    public void setLibraryVideosLink(String libraryVideosLink) {
        this.libraryVideosLink = libraryVideosLink;
    }

    public String getLibraryVideosImageLink() {
        return libraryVideosImageLink;
    }

    public void setLibraryVideosImageLink(String libraryVideosImageLink) {
        this.libraryVideosImageLink = libraryVideosImageLink;
    }

    public String getLibraryVideosAuthor() {
        return libraryVideosAuthor;
    }

    public void setLibraryVideosAuthor(String libraryVideosAuthor) {
        this.libraryVideosAuthor = libraryVideosAuthor;
    }

    public String getLibraryVideosTitle() {
        return libraryVideosTitle;
    }

    public void setLibraryVideosTitle(String libraryVideosTitle) {
        this.libraryVideosTitle = libraryVideosTitle;
    }

    public String getLibraryVideosDescription() {
        return libraryVideosDescription;
    }

    public void setLibraryVideosDescription(String libraryVideosDescription) {
        this.libraryVideosDescription = libraryVideosDescription;
    }

    public String getLibraryVideosYoutubeId() {
        return libraryVideosYoutubeId;
    }

    public void setLibraryVideosYoutubeId(String libraryVideosYoutubeId) {
        this.libraryVideosYoutubeId = libraryVideosYoutubeId;
    }

    public String getLibraryVideosDuration() {
        return libraryVideosDuration;
    }

    public void setLibraryVideosDuration(String libraryVideosDuration) {
        this.libraryVideosDuration = libraryVideosDuration;
    }
}