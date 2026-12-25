package in.thinktek.aayaa.model.lists.registration;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class RegistrationAccountPrincipal {
    @SerializedName("account_pic")
    private final String accountPic;
    @SerializedName("account_valid")
    private final Boolean accountValid;
    @SerializedName("user_prime_id")
    private final int userPrimeId;
    @SerializedName("principal_id")
    private final int principalId;
    @SerializedName("user_sub_account_type")
    private final String userSubAccountType;
    @SerializedName("employee_id")
    private final int employeeId;
    @SerializedName("school_id")
    private final int schoolId;
    @SerializedName("principal_job_title")
    private final String principalJobTitle;
    @SerializedName("principal_receive_sms_notification")
    private final int principalReceiveSmsNotification;
    @SerializedName("principal_first_name")
    private final String principalFirstName;
    @SerializedName("principal_middle_name")
    private final String principalMiddleName;
    @SerializedName("principal_last_name")
    private final String principalLastName;
    @SerializedName("principal_abb")
    private final String principalAbb;
    @SerializedName("principal_phone_number")
    private final String principalPhoneNumber;
    @SerializedName("principal_email_address")
    private final String principalEmailAddress;
    @SerializedName("principal_has_image")
    private final int principalHasImage;
    @SerializedName("principal_image_link")
    private final String principalImageLink;
    @SerializedName("move_to")
    private final String moveTo;
    @SerializedName("has_supervisor")
    private final int hasSupervisor;
    @SerializedName("track_location")
    private final boolean trackLocation;

    public RegistrationAccountPrincipal(String account_pic, Boolean account_valid, int user_prime_id, int principal_id,
                                    String user_sub_account_type, int employee_id, int school_id, String principal_job_title,
                                        int principal_receive_sms_notification, String principal_first_name, String principal_middle_name,
                                    String principal_last_name,String principal_abb, String principal_phone_number, String principal_email_address,
                                        int principal_has_image, String principal_image_link,
                                    String move_to, int has_supervisor, boolean track_location) {
        accountPic = account_pic;
        accountValid = account_valid;
        userPrimeId = user_prime_id;
        principalId = principal_id;
        userSubAccountType = user_sub_account_type;
        employeeId = employee_id;
        schoolId = school_id;
        principalJobTitle = principal_job_title;
        principalReceiveSmsNotification = principal_receive_sms_notification;
        principalFirstName = principal_first_name;
        principalMiddleName = principal_middle_name;
        principalLastName = principal_last_name;
        principalAbb = principal_abb;
        principalPhoneNumber = principal_phone_number;
        principalEmailAddress = principal_email_address;
        principalHasImage = principal_has_image;
        principalImageLink = principal_image_link;
        moveTo = move_to;
        hasSupervisor = has_supervisor;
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

    public int getPrincipalId() {
        return principalId;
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

    public String getPrincipalJobTitle() {
        return principalJobTitle;
    }

    public int getPrincipalReceiveSmsNotification() {
        return principalReceiveSmsNotification;
    }

    public String getPrincipalFirstName() {
        return principalFirstName;
    }

    public String getPrincipalMiddleName() {
        return principalMiddleName;
    }

    public String getPrincipalLastName() {
        return principalLastName;
    }

    public String getPrincipalAbb() {
        return principalAbb;
    }

    public String getPrincipalPhoneNumber() {
        return principalPhoneNumber;
    }

    public String getPrincipalEmailAddress() {
        return principalEmailAddress;
    }

    public int getPrincipalHasImage() {
        return principalHasImage;
    }

    public String getPrincipalImageLink() {
        return principalImageLink;
    }

    public String getMoveTo() {
        return moveTo;
    }

    public int getHasSupervisor() {
        return hasSupervisor;
    }

    public boolean isTrackLocation() {
        return trackLocation;
    }
}