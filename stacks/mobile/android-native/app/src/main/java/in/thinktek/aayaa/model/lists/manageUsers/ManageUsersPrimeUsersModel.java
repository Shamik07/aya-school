package in.thinktek.aayaa.model.lists.manageUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageUsersPrimeUsersModel {
    @SerializedName("1")
    private final int userPrimeId;
    @SerializedName("2")
    private final String userName;
    @SerializedName("3")
    private final String userAbb;
    @SerializedName("4")
    private final int userHasImage;
    @SerializedName("5")
    private final String userImageLink;
    @SerializedName("6")
    private final String schoolName;
    @SerializedName("7")
    private final int userIsOnline;
    @SerializedName("8")
    private final String primaryUserSubAccountType;
    @SerializedName("9")
    private final String dateCreated;

    public ManageUsersPrimeUsersModel(int userPrimeId, String userName, String userAbb,
                                      int userHasImage, String userImageLink, String schoolName,
                                      int userIsOnline, String primaryUserSubAccountType,
                                      String dateCreated) {
        this.userPrimeId = userPrimeId;
        this.userName = userName;
        this.userAbb = userAbb;
        this.userHasImage = userHasImage;
        this.userImageLink = userImageLink;
        this.schoolName = schoolName;
        this.userIsOnline = userIsOnline;
        this.primaryUserSubAccountType = primaryUserSubAccountType;
        this.dateCreated = dateCreated;
    }

    public int getUserPrimeId() {
        return userPrimeId;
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

    public String getSchoolName() {
        return schoolName;
    }

    public int getUserIsOnline() {
        return userIsOnline;
    }

    public String getPrimaryUserSubAccountType() {
        return primaryUserSubAccountType;
    }

    public String getDateCreated() {
        return dateCreated;
    }
}
