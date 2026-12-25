package in.thinktek.aayaa.model.lists.manageUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ManageUsersPrimeStaffModel {
    @SerializedName("1")
    private final int staffId;
    @SerializedName("2")
    private final String userSubAccountType;
    @SerializedName("3")
    private final int userIsOnline;
    @SerializedName("4")
    private final String schoolName;
    @SerializedName("5")
    private final String staffJobTitle;
    @SerializedName("6")
    private final String staffName;
    @SerializedName("7")
    private final String staffAbb;
    @SerializedName("8")
    private final int staffHasImage;
    @SerializedName("9")
    private final String staffImageLink;
    @SerializedName("a")
    private final int staffReceiveSmsNotification;
    @SerializedName("b")
    private final int staffActivateApp;
    @SerializedName("c")
    private final String dateCreatedTag;

    public ManageUsersPrimeStaffModel(int staffId, String userSubAccountType, int userIsOnline,
                                      String schoolName, String staffJobTitle, String staffName,
                                      String staffAbb, int staffHasImage, String staffImageLink,
                                      int staffReceiveSmsNotification, int staffActivateApp,
                                      String dateCreatedTag) {
        this.staffId = staffId;
        this.userSubAccountType = userSubAccountType;
        this.userIsOnline = userIsOnline;
        this.schoolName = schoolName;
        this.staffJobTitle = staffJobTitle;
        this.staffName = staffName;
        this.staffAbb = staffAbb;
        this.staffHasImage = staffHasImage;
        this.staffImageLink = staffImageLink;
        this.staffReceiveSmsNotification = staffReceiveSmsNotification;
        this.staffActivateApp = staffActivateApp;
        this.dateCreatedTag = dateCreatedTag;
    }

    public int getStaffId() {
        return staffId;
    }

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public int getUserIsOnline() {
        return userIsOnline;
    }

    public String getSchoolName() {
        return schoolName;
    }

    public String getStaffJobTitle() {
        return staffJobTitle;
    }

    public String getStaffName() {
        return staffName;
    }

    public String getStaffAbb() {
        return staffAbb;
    }

    public int getStaffHasImage() {
        return staffHasImage;
    }

    public String getStaffImageLink() {
        return staffImageLink;
    }

    public int getStaffReceiveSmsNotification() {
        return staffReceiveSmsNotification;
    }

    public int getStaffActivateApp() {
        return staffActivateApp;
    }

    public String getDateCreatedTag() {
        return dateCreatedTag;
    }
}
