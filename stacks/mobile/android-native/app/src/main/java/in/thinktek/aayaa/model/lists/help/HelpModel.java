package in.thinktek.aayaa.model.lists.help;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class HelpModel {
    @SerializedName("1")
    private final int helpId;
    @SerializedName("2")
    private final String videoLink;
    @SerializedName("3")
    private final String title;
    @SerializedName("4")
    private final String description;
    @SerializedName("5")
    private final String youtubeId;
    @SerializedName("6")
    private final String imageLink;
    @SerializedName("7")
    private final String clickCount;
    @SerializedName("8")
    private final String parent;
    @SerializedName("9")
    private final String forUserAccountType;

    public HelpModel(int helpId, String videoLink, String title,
                     String description, String youtubeId,
                     String imageLink, String clickCount,
                     String parent, String forUserAccountType) {
        this.helpId = helpId;
        this.videoLink = videoLink;
        this.title = title;
        this.description = description;
        this.youtubeId = youtubeId;
        this.imageLink = imageLink;
        this.clickCount = clickCount;
        this.parent = parent;
        this.forUserAccountType = forUserAccountType;
    }

    public int getHelpId() {
        return helpId;
    }

    public String getVideoLink() {
        return videoLink;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getYoutubeId() {
        return youtubeId;
    }

    public String getImageLink() {
        return imageLink;
    }

    public String getClickCount() {
        return clickCount;
    }

    public String getParent() {
        return parent;
    }

    public String getForUserAccountType() {
        return forUserAccountType;
    }
}
