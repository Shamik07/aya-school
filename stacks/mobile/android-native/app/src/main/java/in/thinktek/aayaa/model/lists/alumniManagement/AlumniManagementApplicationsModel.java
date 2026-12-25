package in.thinktek.aayaa.model.lists.alumniManagement;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class AlumniManagementApplicationsModel {
    @SerializedName("1")
    private final int exStudentApplicationId;
    @SerializedName("2")
    private final int hasText;
    @SerializedName("3")
    private final int hasImage;
    @SerializedName("4")
    private final String text;
    @SerializedName("5")
    private final String imageLink;
    @SerializedName("6")
    private final String userName;
    @SerializedName("7")
    private final String userAbb;
    @SerializedName("8")
    private final int userHasImage;
    @SerializedName("9")
    private final String userImageLink;
    @SerializedName("a")
    private final String userEmail;
    @SerializedName("b")
    private final String userPhoneNumber;
    @SerializedName("c")
    private final int isApproved;
    @SerializedName("d")
    private final int isReplied;
    @SerializedName("e")
    private final String dateModified;
    @SerializedName("f")
    private final String dateCreated;
    @SerializedName("g")
    private final int userIsOnline;
    @SerializedName("h")
    private final String yearBatchTag;

    public AlumniManagementApplicationsModel(int exStudentApplicationId, int hasText, int hasImage,
                                             String text, String imageLink, String userName, String userAbb,
                                             int userHasImage, String userImageLink, String userEmail,
                                             String userPhoneNumber, int isApproved, int isReplied,
                                             String dateModified, String dateCreated, int userIsOnline,
                                             String yearBatchTag) {
        this.exStudentApplicationId = exStudentApplicationId;
        this.hasText = hasText;
        this.hasImage = hasImage;
        this.text = text;
        this.imageLink = imageLink;
        this.userName = userName;
        this.userAbb = userAbb;
        this.userHasImage = userHasImage;
        this.userImageLink = userImageLink;
        this.userEmail = userEmail;
        this.userPhoneNumber = userPhoneNumber;
        this.isApproved = isApproved;
        this.isReplied = isReplied;
        this.dateModified = dateModified;
        this.dateCreated = dateCreated;
        this.userIsOnline = userIsOnline;
        this.yearBatchTag = yearBatchTag;
    }

    public int getExStudentApplicationId() {
        return exStudentApplicationId;
    }

    public int getHasText() {
        return hasText;
    }

    public int getHasImage() {
        return hasImage;
    }

    public String getText() {
        return text;
    }

    public String getImageLink() {
        return imageLink;
    }

    public String getUserName() {
        return userName;
    }

    public String getUserAbb() {
        return userAbb;
    }

    public int getUserHasImage() {
        return userHasImage;
    }

    public String getUserImageLink() {
        return userImageLink;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public String getUserPhoneNumber() {
        return userPhoneNumber;
    }

    public int getIsApproved() {
        return isApproved;
    }

    public int getIsReplied() {
        return isReplied;
    }

    public String getDateModified() {
        return dateModified;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public int getUserIsOnline() {
        return userIsOnline;
    }

    public String getYearBatchTag() {
        return yearBatchTag;
    }
}
