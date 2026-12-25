package in.thinktek.aayaa.model.lists.library;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class LibraryAppsModel {
    @SerializedName("1")
    private final int libraryAppId;
    @SerializedName("2")
    private final String libraryAppLink;
    @SerializedName("3")
    private final String libraryAppTitle;
    @SerializedName("4")
    private final String libraryAppPackageName;
    @SerializedName("5")
    private final String libraryAppDescription;
    @SerializedName("6")
    private final String libraryAppImageLink;
    @SerializedName("7")
    private final String libraryAppAuthor;
    @SerializedName("8")
    private final String libraryAppRatings;

    public LibraryAppsModel(int libraryAppId, String libraryAppLink, String libraryAppTitle,
                            String libraryAppPackageName, String libraryAppDescription,
                            String libraryAppImageLink, String libraryAppAuthor, String libraryAppRatings) {
        this.libraryAppId = libraryAppId;
        this.libraryAppLink = libraryAppLink;
        this.libraryAppTitle = libraryAppTitle;
        this.libraryAppPackageName = libraryAppPackageName;
        this.libraryAppDescription = libraryAppDescription;
        this.libraryAppImageLink = libraryAppImageLink;
        this.libraryAppAuthor = libraryAppAuthor;
        this.libraryAppRatings = libraryAppRatings;
    }

    public int getLibraryAppId() {
        return libraryAppId;
    }

    public String getLibraryAppLink() {
        return libraryAppLink;
    }

    public String getLibraryAppPackageName() {
        return libraryAppPackageName;
    }

    public String getLibraryAppImageLink() {
        return libraryAppImageLink;
    }

    public String getLibraryAppAuthor() {
        return libraryAppAuthor;
    }

    public String getLibraryAppTitle() {
        return libraryAppTitle;
    }

    public String getLibraryAppDescription() {
        return libraryAppDescription;
    }

    public String getLibraryAppRatings() {
        return libraryAppRatings;
    }
}
