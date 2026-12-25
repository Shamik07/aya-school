package in.thinktek.aayaa.model.lists.manageContent;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ManageContentGamesModel {
    @SerializedName("1")
    private final int libraryGameId;
    @SerializedName("2")
    private final String libraryGameTitle;
    @SerializedName("3")
    private final String libraryGameDescription;
    @SerializedName("4")
    private final String libraryGameAuthor;
    @SerializedName("5")
    private final String libraryGameLink;
    @SerializedName("6")
    private final String libraryGamePackageName;
    @SerializedName("7")
    private final String libraryGameImageLink;
    @SerializedName("8")
    private final String libraryGameRating;
    @SerializedName("9")
    private final int libraryGameIsPublic;
    @SerializedName("a")
    private final int libraryGameClickCount;

    @SerializedName("b")
    private final String subjectName;
    @SerializedName("c")
    private final String schoolName;
    @SerializedName("d")
    private final String dateCreated;

    public ManageContentGamesModel(int libraryGameId, String libraryGameTitle, String libraryGameDescription,
                                   String libraryGameAuthor, String libraryGameLink,
                                   String libraryGamePackageName, String libraryGameImageLink,
                                   String libraryGameRating, int libraryGameIsPublic, int libraryGameClickCount,
                                   String subjectName, String schoolName, String dateCreated) {
        this.libraryGameId = libraryGameId;
        this.libraryGameTitle = libraryGameTitle;
        this.libraryGameDescription = libraryGameDescription;
        this.libraryGameAuthor = libraryGameAuthor;
        this.libraryGameLink = libraryGameLink;
        this.libraryGamePackageName = libraryGamePackageName;
        this.libraryGameImageLink = libraryGameImageLink;
        this.libraryGameRating = libraryGameRating;
        this.libraryGameIsPublic = libraryGameIsPublic;
        this.libraryGameClickCount = libraryGameClickCount;
        this.subjectName = subjectName;
        this.schoolName = schoolName;
        this.dateCreated = dateCreated;
    }

    public int getLibraryGameId() {
        return libraryGameId;
    }

    public String getLibraryGameTitle() {
        return libraryGameTitle;
    }

    public String getLibraryGameDescription() {
        return libraryGameDescription;
    }

    public String getLibraryGameAuthor() {
        return libraryGameAuthor;
    }

    public String getLibraryGameLink() {
        return libraryGameLink;
    }

    public String getLibraryGamePackageName() {
        return libraryGamePackageName;
    }

    public String getLibraryGameImageLink() {
        return libraryGameImageLink;
    }

    public String getLibraryGameRating() {
        return libraryGameRating;
    }

    public int getLibraryGameIsPublic() {
        return libraryGameIsPublic;
    }

    public int getLibraryGameClickCount() {
        return libraryGameClickCount;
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
