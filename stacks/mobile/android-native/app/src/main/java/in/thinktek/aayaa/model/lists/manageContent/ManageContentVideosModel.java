package in.thinktek.aayaa.model.lists.manageContent;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ManageContentVideosModel {
    @SerializedName("1")
    private final int libraryVideoId;
    @SerializedName("2")
    private final String libraryVideoTitle;
    @SerializedName("3")
    private final String libraryVideoDescription;
    @SerializedName("4")
    private final String libraryVideoAuthor;
    @SerializedName("5")
    private final String libraryVideoLink;
    @SerializedName("6")
    private final String libraryVideoImageLink;
    @SerializedName("7")
    private final String libraryVideoYoutubeId;
    @SerializedName("8")
    private final String libraryVideoDuration;
    @SerializedName("9")
    private final int libraryVideoIsPublic;
    @SerializedName("a")
    private final int libraryVideoClickCount;
    @SerializedName("b")
    private final String subjectName;
    @SerializedName("c")
    private final String schoolName;
    @SerializedName("d")
    private final String dateCreated;

    public ManageContentVideosModel(int libraryVideoId, String libraryVideoTitle, String libraryVideoDescription,
                                    String libraryVideoAuthor, String libraryVideoLink,
                                    String libraryVideoImageLink, String libraryVideoYoutubeId,
                                    String libraryVideoDuration, int libraryVideoIsPublic,
                                    int libraryVideoClickCount, String subjectName, String schoolName,
                                    String dateCreated) {
        this.libraryVideoId = libraryVideoId;
        this.libraryVideoTitle = libraryVideoTitle;
        this.libraryVideoDescription = libraryVideoDescription;
        this.libraryVideoAuthor = libraryVideoAuthor;
        this.libraryVideoLink = libraryVideoLink;
        this.libraryVideoImageLink = libraryVideoImageLink;
        this.libraryVideoYoutubeId = libraryVideoYoutubeId;
        this.libraryVideoDuration = libraryVideoDuration;
        this.libraryVideoIsPublic = libraryVideoIsPublic;
        this.libraryVideoClickCount = libraryVideoClickCount;
        this.subjectName = subjectName;
        this.schoolName = schoolName;
        this.dateCreated = dateCreated;
    }

    public int getLibraryVideoId() {
        return libraryVideoId;
    }

    public String getLibraryVideoTitle() {
        return libraryVideoTitle;
    }

    public String getLibraryVideoDescription() {
        return libraryVideoDescription;
    }

    public String getLibraryVideoAuthor() {
        return libraryVideoAuthor;
    }

    public String getLibraryVideoLink() {
        return libraryVideoLink;
    }

    public String getLibraryVideoImageLink() {
        return libraryVideoImageLink;
    }

    public String getLibraryVideoYoutubeId() {
        return libraryVideoYoutubeId;
    }

    public String getLibraryVideoDuration() {
        return libraryVideoDuration;
    }

    public int getLibraryVideoIsPublic() {
        return libraryVideoIsPublic;
    }

    public int getLibraryVideoClickCount() {
        return libraryVideoClickCount;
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
