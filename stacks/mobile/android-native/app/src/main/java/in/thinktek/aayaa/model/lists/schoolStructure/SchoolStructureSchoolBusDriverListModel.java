package in.thinktek.aayaa.model.lists.schoolStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolStructureSchoolBusDriverListModel {
    @SerializedName("1")
    private final int schoolBusId;
    @SerializedName("2")
    private final String busName;
    @SerializedName("3")
    private final int staffId;
    @SerializedName("4")
    private final int staffUserPrimeId;
    @SerializedName("5")
    private final String staffUserSubAccountType;
    @SerializedName("6")
    private final int isOnline;
    @SerializedName("7")
    private final int employeeIsPresentToday;
    @SerializedName("8")
    private final String staffUserName;
    @SerializedName("9")
    private final int staffUserHasImage;
    @SerializedName("a")
    private final String staffUserImageLink;
    @SerializedName("b")
    private final String staffUserAbb;
    @SerializedName("c")
    private final String phoneNumber;

    public SchoolStructureSchoolBusDriverListModel(int schoolBusId, String busName,
                                                   int staffId, int staffUserPrimeId,
                                                   String staffUserSubAccountType, int isOnline,
                                                   int employeeIsPresentToday, String staffUserName,
                                                   int staffUserHasImage, String staffUserImageLink,
                                                   String staffUserAbb, String phoneNumber) {
        this.schoolBusId = schoolBusId;
        this.busName = busName;
        this.staffId = staffId;
        this.staffUserPrimeId = staffUserPrimeId;
        this.staffUserSubAccountType = staffUserSubAccountType;
        this.isOnline = isOnline;
        this.employeeIsPresentToday = employeeIsPresentToday;
        this.staffUserName = staffUserName;
        this.staffUserHasImage = staffUserHasImage;
        this.staffUserImageLink = staffUserImageLink;
        this.staffUserAbb = staffUserAbb;
        this.phoneNumber = phoneNumber;
    }

    public int getSchoolBusId() {
        return schoolBusId;
    }

    public String getBusName() {
        return busName;
    }

    public int getStaffId() {
        return staffId;
    }

    public int getStaffUserPrimeId() {
        return staffUserPrimeId;
    }

    public String getStaffUserSubAccountType() {
        return staffUserSubAccountType;
    }

    public int getIsOnline() {
        return isOnline;
    }

    public int getEmployeeIsPresentToday() {
        return employeeIsPresentToday;
    }

    public String getStaffUserName() {
        return staffUserName;
    }

    public int getStaffUserHasImage() {
        return staffUserHasImage;
    }

    public String getStaffUserImageLink() {
        return staffUserImageLink;
    }

    public String getStaffUserAbb() {
        return staffUserAbb;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }
}
