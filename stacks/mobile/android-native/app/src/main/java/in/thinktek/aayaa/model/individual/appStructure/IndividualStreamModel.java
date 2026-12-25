package in.thinktek.aayaa.model.individual.appStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualStreamModel {
    @SerializedName("1")
    private final int streamId;
    @SerializedName("2")
    private final String streamTitle;
    @SerializedName("3")
    private final String streamDescription;
    @SerializedName("4")
    private final String streamAbb;
    @SerializedName("5")
    private final int streamHasImage;
    @SerializedName("6")
    private final String streamImageLink;
    @SerializedName("7")
    private final int isDeleted;
    @SerializedName("8")
    private final String createdByUserName;
    @SerializedName("9")
    private final int createdByUserHasImage;
    @SerializedName("a")
    private final String createdByUserImageLink;
    @SerializedName("b")
    private final String createdByUserAbb;
    @SerializedName("c")
    private final String createdByUserSubAccountType;
    @SerializedName("d")
    private final String dateCreated;
    @SerializedName("e")
    private final String dateModified;

    public IndividualStreamModel(int streamId, String streamTitle, String streamDescription,
                                 String streamAbb, int streamHasImage, String streamImageLink,
                                 int isDeleted, String createdByUserName, int createdByUserHasImage,
                                 String createdByUserImageLink, String createdByUserAbb,
                                 String createdByUserSubAccountType, String dateCreated,
                                 String dateModified) {
        this.streamId = streamId;
        this.streamTitle = streamTitle;
        this.streamDescription = streamDescription;
        this.streamAbb = streamAbb;
        this.streamHasImage = streamHasImage;
        this.streamImageLink = streamImageLink;
        this.isDeleted = isDeleted;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
    }

    public int getStreamId() {
        return streamId;
    }

    public String getStreamTitle() {
        return streamTitle;
    }

    public String getStreamDescription() {
        return streamDescription;
    }

    public String getStreamAbb() {
        return streamAbb;
    }

    public int getStreamHasImage() {
        return streamHasImage;
    }

    public String getStreamImageLink() {
        return streamImageLink;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getDateModified() {
        return dateModified;
    }
}
