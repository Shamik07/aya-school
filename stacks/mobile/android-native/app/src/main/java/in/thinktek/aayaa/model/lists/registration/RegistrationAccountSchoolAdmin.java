package in.thinktek.aayaa.model.lists.registration;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class RegistrationAccountSchoolAdmin {
    @SerializedName("account_pic")
    private final String accountPic;
    @SerializedName("account_valid")
    private final Boolean accountValid;
    @SerializedName("user_prime_id")
    private final int userPrimeId;
    @SerializedName("school_admin_id")
    private final int schoolAdminId;
    @SerializedName("user_sub_account_type")
    private final String userSubAccountType;
    @SerializedName("school_id")
    private final int schoolId;
    @SerializedName("school_admin_first_name")
    private final String schoolAdminFirstName;
    @SerializedName("school_admin_middle_name")
    private final String schoolAdminMiddleName;
    @SerializedName("school_admin_last_name")
    private final String schoolAdminLastName;
    @SerializedName("school_admin_abb")
    private final String schoolAdminAbb;
    @SerializedName("school_admin_has_image")
    private final int schoolAdminHasImage;
    @SerializedName("school_admin_image_link")
    private final String schoolAdminImageLink;
    @SerializedName("school_admin_phone_number")
    private final String schoolAdminPhoneNumber;
    @SerializedName("school_admin_email_address")
    private final String schoolAdminEmailAddress;
    @SerializedName("school_admin_receive_sms_notification")
    private final int schoolAdminReceiveSmsNotification;
    @SerializedName("move_to")
    private final String moveTo;
    @SerializedName("school_admin_job_title")
    private final String schoolAdminJobTitle;

    public RegistrationAccountSchoolAdmin(String account_pic, Boolean account_valid,
                                        int user_prime_id, int school_admin_id, String user_sub_account_type, int school_id,
                                         String school_admin_first_name, String school_admin_middle_name,
                                        String school_admin_last_name, String school_admin_abb, int school_admin_has_image, String school_admin_image_link,
                                        String school_admin_phone_number, String school_admin_email_address,
                                          int school_admin_receive_sms_notification,
                                        String move_to,String school_admin_job_title) {
        accountPic = account_pic;
        accountValid = account_valid;
        userPrimeId = user_prime_id;
        schoolAdminId = school_admin_id;
        userSubAccountType = user_sub_account_type;
        schoolId = school_id;
        schoolAdminFirstName = school_admin_first_name;
        schoolAdminMiddleName = school_admin_middle_name;
        schoolAdminLastName = school_admin_last_name;
        schoolAdminAbb = school_admin_abb;
        schoolAdminHasImage = school_admin_has_image;
        schoolAdminImageLink = school_admin_image_link;
        schoolAdminPhoneNumber = school_admin_phone_number;
        schoolAdminEmailAddress = school_admin_email_address;
        schoolAdminReceiveSmsNotification = school_admin_receive_sms_notification;
        moveTo = move_to;
        schoolAdminJobTitle = school_admin_job_title;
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

    public int getSchoolAdminId() {
        return schoolAdminId;
    }

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public int getSchoolId() {
        return schoolId;
    }

    public String getSchoolAdminFirstName() {
        return schoolAdminFirstName;
    }

    public String getSchoolAdminMiddleName() {
        return schoolAdminMiddleName;
    }

    public String getSchoolAdminLastName() {
        return schoolAdminLastName;
    }

    public String getSchoolAdminAbb() {
        return schoolAdminAbb;
    }

    public int getSchoolAdminHasImage() {
        return schoolAdminHasImage;
    }

    public String getSchoolAdminImageLink() {
        return schoolAdminImageLink;
    }

    public String getSchoolAdminPhoneNumber() {
        return schoolAdminPhoneNumber;
    }

    public String getSchoolAdminEmailAddress() {
        return schoolAdminEmailAddress;
    }

    public int getSchoolAdminReceiveSmsNotification() {
        return schoolAdminReceiveSmsNotification;
    }

    public String getMoveTo() {
        return moveTo;
    }

    public String getSchoolAdminJobTitle() {
        return schoolAdminJobTitle;
    }
}
