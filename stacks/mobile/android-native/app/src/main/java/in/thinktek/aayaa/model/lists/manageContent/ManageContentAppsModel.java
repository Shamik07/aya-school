package in.thinktek.aayaa.model.lists.manageContent;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ManageContentAppsModel {
    @SerializedName("1")
    private final int libraryAppId;
    @SerializedName("2")
    private final String libraryAppTitle;
    @SerializedName("3")
    private final String libraryAppDescription;
    @SerializedName("4")
    private final String libraryAppAuthor;
    @SerializedName("5")
    private final String libraryAppLink;
    @SerializedName("6")
    private final String libraryAppPackageName;
    @SerializedName("7")
    private final String libraryAppImageLink;
    @SerializedName("8")
    private final String libraryAppRating;
    @SerializedName("9")
    private final int libraryAppIsPublic;
    @SerializedName("a")
    private final int libraryAppClickCount;

    @SerializedName("b")
    private final String subjectName;
    @SerializedName("c")
    private final String schoolName;
    @SerializedName("d")
    private final String dateCreated;

    public ManageContentAppsModel(int libraryAppId, String libraryAppTitle, String libraryAppDescription,
                                  String libraryAppAuthor, String libraryAppLink,
                                  String libraryAppPackageName, String libraryAppImageLink,
                                  String libraryAppRating, int libraryAppIsPublic,
                                  int libraryAppClickCount, String subjectName,
                                  String schoolName, String dateCreated) {
        this.libraryAppId = libraryAppId;
        this.libraryAppTitle = libraryAppTitle;
        this.libraryAppDescription = libraryAppDescription;
        this.libraryAppAuthor = libraryAppAuthor;
        this.libraryAppLink = libraryAppLink;
        this.libraryAppPackageName = libraryAppPackageName;
        this.libraryAppImageLink = libraryAppImageLink;
        this.libraryAppRating = libraryAppRating;
        this.libraryAppIsPublic = libraryAppIsPublic;
        this.libraryAppClickCount = libraryAppClickCount;
        this.subjectName = subjectName;
        this.schoolName = schoolName;
        this.dateCreated = dateCreated;
    }

    public int getLibraryAppId() {
        return libraryAppId;
    }

    public String getLibraryAppTitle() {
        return libraryAppTitle;
    }

    public String getLibraryAppDescription() {
        return libraryAppDescription;
    }

    public String getLibraryAppAuthor() {
        return libraryAppAuthor;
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

    public String getLibraryAppRating() {
        return libraryAppRating;
    }

    public int getLibraryAppIsPublic() {
        return libraryAppIsPublic;
    }

    public int getLibraryAppClickCount() {
        return libraryAppClickCount;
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
