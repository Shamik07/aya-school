package in.thinktek.aayaa.model.lists.manageContent;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ManageContentBooksModel {
    @SerializedName("1")
    private final int libraryBookId;
    @SerializedName("2")
    private final String libraryBookTitle;
    @SerializedName("3")
    private final String libraryBookDescription;
    @SerializedName("4")
    private final String libraryBookAuthor;
    @SerializedName("5")
    private final String libraryBookStoreId;
    @SerializedName("6")
    private final String libraryBookLink;
    @SerializedName("7")
    private final String libraryBookImageLink;
    @SerializedName("8")
    private final String libraryBookNumberOfPages;
    @SerializedName("9")
    private final int libraryBookIsPublic;
    @SerializedName("a")
    private final int libraryBookClickCount;

    @SerializedName("b")
    private final String subjectName;
    @SerializedName("c")
    private final String schoolName;
    @SerializedName("d")
    private final String dateCreated;

    public ManageContentBooksModel(int libraryBookId, String libraryBookTitle, String libraryBookDescription,
                                   String libraryBookAuthor, String libraryBookStoreId, String libraryBookLink,
                                   String libraryBookImageLink, String libraryBookNumberOfPages,
                                   int libraryBookIsPublic, int libraryBookClickCount, String subjectName,
                                   String schoolName, String dateCreated) {
        this.libraryBookId = libraryBookId;
        this.libraryBookTitle = libraryBookTitle;
        this.libraryBookDescription = libraryBookDescription;
        this.libraryBookAuthor = libraryBookAuthor;
        this.libraryBookStoreId = libraryBookStoreId;
        this.libraryBookLink = libraryBookLink;
        this.libraryBookImageLink = libraryBookImageLink;
        this.libraryBookNumberOfPages = libraryBookNumberOfPages;
        this.libraryBookIsPublic = libraryBookIsPublic;
        this.libraryBookClickCount = libraryBookClickCount;
        this.subjectName = subjectName;
        this.schoolName = schoolName;
        this.dateCreated = dateCreated;
    }

    public int getLibraryBookId() {
        return libraryBookId;
    }

    public String getLibraryBookTitle() {
        return libraryBookTitle;
    }

    public String getLibraryBookDescription() {
        return libraryBookDescription;
    }

    public String getLibraryBookAuthor() {
        return libraryBookAuthor;
    }

    public String getLibraryBookStoreId() {
        return libraryBookStoreId;
    }

    public String getLibraryBookLink() {
        return libraryBookLink;
    }

    public String getLibraryBookImageLink() {
        return libraryBookImageLink;
    }

    public String getLibraryBookNumberOfPages() {
        return libraryBookNumberOfPages;
    }

    public int getLibraryBookIsPublic() {
        return libraryBookIsPublic;
    }

    public int getLibraryBookClickCount() {
        return libraryBookClickCount;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public String getSchoolName() {
        return schoolName;
    }

    public String getDateCreated() {
        return dateCreated;
    }
}
