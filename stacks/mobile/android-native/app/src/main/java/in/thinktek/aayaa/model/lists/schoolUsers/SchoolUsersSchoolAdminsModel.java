package in.thinktek.aayaa.model.lists.schoolUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolUsersSchoolAdminsModel {
    @SerializedName("1")
    private final int schoolAdminId;
    @SerializedName("2")
    private final String userName;
    @SerializedName("3")
    private final String userPhone;
    @SerializedName("4")
    private final String userEmail;
    @SerializedName("5")
    private final String userAbb;
    @SerializedName("6")
    private final String userJobTitle;
    @SerializedName("7")
    private final int userHasImage;
    @SerializedName("8")
    private final String userImageLink;
    @SerializedName("9")
    private final int userIsOnline;

    public SchoolUsersSchoolAdminsModel(int schoolAdminId, String userName, String userPhone,
                                        String userEmail, String userAbb, String userJobTitle,
                                        int userHasImage, String userImageLink, int userIsOnline) {
        this.schoolAdminId = schoolAdminId;
        this.userName = userName;
        this.userPhone = userPhone;
        this.userEmail = userEmail;
        this.userAbb = userAbb;
        this.userJobTitle = userJobTitle;
        this.userHasImage = userHasImage;
        this.userImageLink = userImageLink;
        this.userIsOnline = userIsOnline;
    }

    public int getSchoolAdminId() {
        return schoolAdminId;
    }

    public String getUserName() {
        return userName;
    }

    public String getUserPhone() {
        return userPhone;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public String getUserAbb() {
        return userAbb;
    }

    public String getUserJobTitle() {
        return userJobTitle;
    }

    public int getUserHasImage() {
        return userHasImage;
    }

    public String getUserImageLink() {
        return userImageLink;
    }

    public int getUserIsOnline() {
        return userIsOnline;
    }
}
