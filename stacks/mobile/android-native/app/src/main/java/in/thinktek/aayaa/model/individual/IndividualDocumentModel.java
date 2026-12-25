package in.thinktek.aayaa.model.individual;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualDocumentModel {
    @SerializedName("1")
    private final int documentId;
    @SerializedName("2")
    private final int isDeleted;

    @SerializedName("3")
    private final String title;
    @SerializedName("4")
    private final String description;
    @SerializedName("5")
    private final String link;
    @SerializedName("6")
    private final int documentUserId;
    @SerializedName("7")
    private final String createdByUserName;
    @SerializedName("8")
    private final int createdByUserHasImage;
    @SerializedName("9")
    private final String createdByUserImageLink;
    @SerializedName("a")
    private final String createdByUserAbb;
    @SerializedName("b")
    private final String createdByUserSubAccountType;

    @SerializedName("c")
    private final String dateCreated;
    @SerializedName("d")
    private final String dateModified;
    @SerializedName("e")
    private final int isCreator;

    public IndividualDocumentModel(int documentId, int isDeleted, String title, String description,
                                   String link, int documentUserId, String createdByUserName,
                                   int createdByUserHasImage, String createdByUserImageLink,
                                   String createdByUserAbb, String createdByUserSubAccountType,
                                   String dateCreated, String dateModified, int isCreator) {
        this.documentId = documentId;
        this.isDeleted = isDeleted;
        this.title = title;
        this.description = description;
        this.link = link;
        this.documentUserId = documentUserId;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.isCreator = isCreator;
    }

    public int getDocumentId() {
        return documentId;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getLink() {
        return link;
    }

    public int getDocumentUserId() {
        return documentUserId;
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

    public int getIsCreator() {
        return isCreator;
    }
}
