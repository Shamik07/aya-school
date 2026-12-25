package in.thinktek.aayaa.model.lists.library;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class LibraryBooksModel {
    @SerializedName("1")
    private final int libraryBookId;
    @SerializedName("2")
    private final String libraryBookLink;
    @SerializedName("3")
    private final String libraryBookTitle;
    @SerializedName("4")
    private final String libraryBookDescription;
    @SerializedName("5")
    private final String libraryBookStoreId;
    @SerializedName("6")
    private final String libraryBookImageLink;
    @SerializedName("7")
    private final String libraryBookAuthor;
    @SerializedName("8")
    private final String libraryBookPages;


    public LibraryBooksModel(int libraryBookId, String libraryBookLink,
                             String libraryBookTitle, String libraryBookDescription,
                             String libraryBookStoreId, String libraryBookImageLink,
                             String libraryBookAuthor, String libraryBookPages) {

        this.libraryBookId = libraryBookId;
        this.libraryBookLink = libraryBookLink;
        this.libraryBookTitle = libraryBookTitle;
        this.libraryBookDescription = libraryBookDescription;
        this.libraryBookStoreId = libraryBookStoreId;
        this.libraryBookImageLink = libraryBookImageLink;
        this.libraryBookAuthor = libraryBookAuthor;
        this.libraryBookPages = libraryBookPages;
    }

    public int getLibraryBookId() {
        return libraryBookId;
    }

    public String getLibraryBookLink() {
        return libraryBookLink;
    }

    public String getLibraryBookImageLink() {
        return libraryBookImageLink;
    }

    public String getLibraryBookAuthor() {
        return libraryBookAuthor;
    }

    public String getLibraryBookTitle() {
        return libraryBookTitle;
    }

    public String getLibraryBookDescription() {
        return libraryBookDescription;
    }

    public String getLibraryBookStoreId() {
        return libraryBookStoreId;
    }

    public String getLibraryBookPages() {
        return libraryBookPages;
    }
}
