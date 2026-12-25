package in.thinktek.aayaa.model.lists.library;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class LibraryVideosModel {
    @SerializedName("1")
    private final int libraryVideoId;
    @SerializedName("2")
    private final String libraryVideoLink;
    @SerializedName("3")
    private final String libraryVideoTitle;
    @SerializedName("4")
    private final String libraryVideoDescription;
    @SerializedName("5")
    private final String libraryVideoYoutubeId;
    @SerializedName("6")
    private final String libraryVideoImageLink;
    @SerializedName("7")
    private final String libraryVideoAuthor;
    @SerializedName("8")
    private final String libraryVideoDuration;

    public LibraryVideosModel(int libraryVideoId, String libraryVideoLink,
                              String libraryVideoTitle, String libraryVideoDescription,
                              String libraryVideoYoutubeId, String libraryVideoImageLink,
                              String libraryVideoAuthor, String libraryVideoDuration) {
        this.libraryVideoId = libraryVideoId;
        this.libraryVideoLink = libraryVideoLink;
        this.libraryVideoTitle = libraryVideoTitle;
        this.libraryVideoDescription = libraryVideoDescription;
        this.libraryVideoYoutubeId = libraryVideoYoutubeId;
        this.libraryVideoImageLink = libraryVideoImageLink;
        this.libraryVideoAuthor = libraryVideoAuthor;
        this.libraryVideoDuration = libraryVideoDuration;
    }

    public int getLibraryVideoId() {
        return libraryVideoId;
    }

    public String getLibraryVideoLink() {
        return libraryVideoLink;
    }

    public String getLibraryVideoYoutubeId() {
        return libraryVideoYoutubeId;
    }

    public String getLibraryVideoImageLink() {
        return libraryVideoImageLink;
    }

    public String getLibraryVideoAuthor() {
        return libraryVideoAuthor;
    }

    public String getLibraryVideoTitle() {
        return libraryVideoTitle;
    }

    public String getLibraryVideoDescription() {
        return libraryVideoDescription;
    }

    public String getLibraryVideoDuration() {
        return libraryVideoDuration;
    }
}
