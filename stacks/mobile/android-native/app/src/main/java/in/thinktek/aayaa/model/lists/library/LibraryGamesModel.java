package in.thinktek.aayaa.model.lists.library;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class LibraryGamesModel {
    @SerializedName("1")
    private final int libraryGameId;
    @SerializedName("2")
    private final String libraryGameLink;
    @SerializedName("3")
    private final String libraryGameTitle;
    @SerializedName("4")
    private final String libraryGameDescription;
    @SerializedName("5")
    private final String libraryGamePackageName;
    @SerializedName("6")
    private final String libraryGameImageLink;
    @SerializedName("7")
    private final String libraryGameAuthor;
    @SerializedName("8")
    private final String libraryGameRatings;

    public LibraryGamesModel(int libraryGameId, String libraryGameLink, String libraryGameTitle,
                             String libraryGameDescription, String libraryGamePackageName,
                             String libraryGameImageLink, String libraryGameAuthor,
                             String libraryGameRatings) {
        this.libraryGameId = libraryGameId;
        this.libraryGameLink = libraryGameLink;
        this.libraryGameTitle = libraryGameTitle;
        this.libraryGameDescription = libraryGameDescription;
        this.libraryGamePackageName = libraryGamePackageName;
        this.libraryGameImageLink = libraryGameImageLink;
        this.libraryGameAuthor = libraryGameAuthor;
        this.libraryGameRatings = libraryGameRatings;
    }

    public int getLibraryGameId() {
        return libraryGameId;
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

    public String getLibraryGameAuthor() {
        return libraryGameAuthor;
    }

    public String getLibraryGameTitle() {
        return libraryGameTitle;
    }

    public String getLibraryGameDescription() {
        return libraryGameDescription;
    }

    public String getLibraryGameRatings() {
        return libraryGameRatings;
    }
}
