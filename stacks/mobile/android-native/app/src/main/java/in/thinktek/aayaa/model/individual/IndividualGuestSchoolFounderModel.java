package in.thinktek.aayaa.model.individual;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualGuestSchoolFounderModel {
    @SerializedName("1")
    private final String title;
    @SerializedName("2")
    private final String description;
    @SerializedName("3")
    private final String image;
    @SerializedName("4")
    private final int isDeleted;

    @SerializedName("5")
    private final int guestSchoolId;
    @SerializedName("6")
    private final String guestSchoolTitle;
    @SerializedName("7")
    private final String guestSchoolAbb;
    @SerializedName("8")
    private final int guestSchoolHasImage;
    @SerializedName("9")
    private final String guestSchoolImageLink;
    
    @SerializedName("a")
    private final String createdByUserName;
    @SerializedName("b")
    private final int createdByUserHasImage;
    @SerializedName("c")
    private final String createdByUserImageLink;
    @SerializedName("d")
    private final String createdByUserAbb;
    @SerializedName("e")
    private final String createdByUserSubAccountType;
    @SerializedName("f")
    private final String dateCreated;
    @SerializedName("g")
    private final String dateModified;
    @SerializedName("h")
    private final String name;
    @SerializedName("i")
    private final String foundersMessage;

    public IndividualGuestSchoolFounderModel(String title, String description, String image, int isDeleted,
                                             int guestSchoolId, String guestSchoolTitle, String guestSchoolAbb,
                                             int guestSchoolHasImage, String guestSchoolImageLink, String createdByUserName,
                                             int createdByUserHasImage, String createdByUserImageLink, String createdByUserAbb,
                                             String createdByUserSubAccountType, String dateCreated, String dateModified,
                                             String name,  String foundersMessage) {
        this.title = title;
        this.description = description;
        this.image = image;
        this.isDeleted = isDeleted;
        this.guestSchoolId = guestSchoolId;
        this.guestSchoolTitle = guestSchoolTitle;
        this.guestSchoolAbb = guestSchoolAbb;
        this.guestSchoolHasImage = guestSchoolHasImage;
        this.guestSchoolImageLink = guestSchoolImageLink;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.name = name;
        this.foundersMessage = foundersMessage;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getImage() {
        return image;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public int getGuestSchoolId() {
        return guestSchoolId;
    }

    public String getGuestSchoolTitle() {
        return guestSchoolTitle;
    }

    public String getGuestSchoolAbb() {
        return guestSchoolAbb;
    }

    public int getGuestSchoolHasImage() {
        return guestSchoolHasImage;
    }

    public String getGuestSchoolImageLink() {
        return guestSchoolImageLink;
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

    public String getName() {
        return name;
    }

    public String getFoundersMessage() {
        return foundersMessage;
    }
}
