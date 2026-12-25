package in.thinktek.aayaa.model.lists.registration;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class RegistrationAccountStaff {
    @SerializedName("account_pic")
    private final String accountPic;
    @SerializedName("account_valid")
    private final Boolean accountValid;
    @SerializedName("user_prime_id")
    private final int userPrimeId;
    @SerializedName("staff_id")
    private final int staffId;
    @SerializedName("user_sub_account_type")
    private final String userSubAccountType;
    @SerializedName("employee_id")
    private final int employeeId;
    @SerializedName("school_id")
    private final int schoolId;
    @SerializedName("staff_job_title")
    private final String staffJobTitle;
    @SerializedName("staff_receive_sms_notification")
    private final int staffReceiveSmsNotification;
    @SerializedName("staff_first_name")
    private final String staffFirstName;
    @SerializedName("staff_middle_name")
    private final String staffMiddleName;
    @SerializedName("staff_last_name")
    private final String staffLastName;
    @SerializedName("staff_abb")
    private final String staffAbb;
    @SerializedName("staff_phone_number")
    private final String staffPhoneNumber;
    @SerializedName("staff_email_address")
    private final String staffEmailAddress;
    @SerializedName("staff_has_image")
    private final int staffHasImage;
    @SerializedName("staff_image_link")
    private final String staffImageLink;
    @SerializedName("move_to")
    private final String moveTo;
    @SerializedName("has_supervisor")
    private final int hasSupervisor;
    @SerializedName("is_bus_driver")
    private final int isBusDriver;
    @SerializedName("school_bus_id")
    private final int schoolBusId;
    @SerializedName("school_bus_driver_id")
    private final int schoolBusDriverId;
    @SerializedName("track_location")
    private final boolean trackLocation;

    public RegistrationAccountStaff(String account_pic, Boolean account_valid, int user_prime_id, int staff_id,
                                    String user_sub_account_type, int employee_id, int school_id, String staff_job_title,
                                    int staff_receive_sms_notification, String staff_first_name, String staff_middle_name,
                                    String staff_last_name,String staff_abb, String staff_phone_number, String staff_email_address,
                                    int staff_has_image, String staff_image_link,
                                    String move_to, int has_supervisor, int is_bus_driver,
                                    int school_bus_id, int school_bus_driver_id, boolean track_location) {
        accountPic = account_pic;
        accountValid = account_valid;
        userPrimeId = user_prime_id;
        staffId = staff_id;
        userSubAccountType = user_sub_account_type;
        employeeId = employee_id;
        schoolId = school_id;
        staffJobTitle = staff_job_title;
        staffReceiveSmsNotification = staff_receive_sms_notification;
        staffFirstName = staff_first_name;
        staffMiddleName = staff_middle_name;
        staffLastName = staff_last_name;
        staffAbb = staff_abb;
        staffPhoneNumber = staff_phone_number;
        staffEmailAddress = staff_email_address;
        staffHasImage = staff_has_image;
        staffImageLink = staff_image_link;
        moveTo = move_to;
        hasSupervisor = has_supervisor;
        isBusDriver = is_bus_driver;
        schoolBusId = school_bus_id;
        schoolBusDriverId = school_bus_driver_id;
        trackLocation = track_location;
    }

    public String getAccountPic() {
        return accountPic;
    }

    public Boolean getAccountValid() {
        return accountValid;
    }

    public int getUserPrimeId() {
        return userPrimeId;
    }

    public int getStaffId() {
        return staffId;
    }

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public int getSchoolId() {
        return schoolId;
    }

    public String getStaffJobTitle() {
        return staffJobTitle;
    }

    public int getStaffReceiveSmsNotification() {
        return staffReceiveSmsNotification;
    }

    public String getStaffFirstName() {
        return staffFirstName;
    }

    public String getStaffMiddleName() {
        return staffMiddleName;
    }

    public String getStaffLastName() {
        return staffLastName;
    }

    public String getStaffAbb() {
        return staffAbb;
    }

    public String getStaffPhoneNumber() {
        return staffPhoneNumber;
    }

    public String getStaffEmailAddress() {
        return staffEmailAddress;
    }

    public int getStaffHasImage() {
        return staffHasImage;
    }

    public String getStaffImageLink() {
        return staffImageLink;
    }

    public String getMoveTo() {
        return moveTo;
    }

    public int getHasSupervisor() {
        return hasSupervisor;
    }

    public int getIsBusDriver() {
        return isBusDriver;
    }

    public int getSchoolBusId() {
        return schoolBusId;
    }

    public int getSchoolBusDriverId() {
        return schoolBusDriverId;
    }

    public boolean isTrackLocation() {
        return trackLocation;
    }
}
