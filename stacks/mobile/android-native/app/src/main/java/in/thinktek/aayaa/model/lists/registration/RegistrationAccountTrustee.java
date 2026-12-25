package in.thinktek.aayaa.model.lists.registration;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 16-09-2017.
 */

public class RegistrationAccountTrustee {
    @SerializedName("account_pic")
    private final String accountPic;
    @SerializedName("account_valid")
    private final Boolean accountValid;
    @SerializedName("user_prime_id")
    private final int userPrimeId;
    @SerializedName("trustee_id")
    private final int trusteeId;
    @SerializedName("user_sub_account_type")
    private final String userSubAccountType;
    @SerializedName("school_id")
    private final int schoolId;
    @SerializedName("trustee_first_name")
    private final String trusteeFirstName;
    @SerializedName("trustee_middle_name")
    private final String trusteeMiddleName;
    @SerializedName("trustee_last_name")
    private final String trusteeLastName;
    @SerializedName("trustee_abb")
    private final String trusteeAbb;
    @SerializedName("trustee_has_image")
    private final int trusteeHasImage;
    @SerializedName("trustee_image_link")
    private final String trusteeImageLink;
    @SerializedName("trustee_phone_number")
    private final String trusteePhoneNumber;
    @SerializedName("trustee_email_address")
    private final String trusteeEmailAddress;
    @SerializedName("trustee_receive_sms_notification")
    private final int trusteeReceiveSmsNotification;
    @SerializedName("move_to")
    private final String moveTo;
    @SerializedName("trustee_job_title")
    private final String trusteeJobTitle;

    public RegistrationAccountTrustee(String account_pic, Boolean account_valid,
                                          int user_prime_id, int trustee_id, String user_sub_account_type, int school_id,
                                          String trustee_first_name, String trustee_middle_name,
                                          String trustee_last_name, String trustee_abb, int trustee_has_image, String trustee_image_link,
                                          String trustee_phone_number, String trustee_email_address,
                                        int trustee_receive_sms_notification, String move_to, String trustee_job_title) {
        accountPic = account_pic;
        accountValid = account_valid;
        userPrimeId = user_prime_id;
        trusteeId = trustee_id;
        userSubAccountType = user_sub_account_type;
        schoolId = school_id;
        trusteeFirstName = trustee_first_name;
        trusteeMiddleName = trustee_middle_name;
        trusteeLastName = trustee_last_name;
        trusteeAbb = trustee_abb;
        trusteeHasImage = trustee_has_image;
        trusteeImageLink = trustee_image_link;
        trusteePhoneNumber = trustee_phone_number;
        trusteeEmailAddress = trustee_email_address;
        trusteeReceiveSmsNotification = trustee_receive_sms_notification;
        moveTo = move_to;
        trusteeJobTitle = trustee_job_title;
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

    public int getTrusteeId() {
        return trusteeId;
    }

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public int getSchoolId() {
        return schoolId;
    }

    public String getTrusteeFirstName() {
        return trusteeFirstName;
    }

    public String getTrusteeMiddleName() {
        return trusteeMiddleName;
    }

    public String getTrusteeLastName() {
        return trusteeLastName;
    }

    public String getTrusteeAbb() {
        return trusteeAbb;
    }

    public int getTrusteeHasImage() {
        return trusteeHasImage;
    }

    public String getTrusteeImageLink() {
        return trusteeImageLink;
    }

    public String getTrusteePhoneNumber() {
        return trusteePhoneNumber;
    }

    public String getTrusteeEmailAddress() {
        return trusteeEmailAddress;
    }

    public int getTrusteeReceiveSmsNotification() {
        return trusteeReceiveSmsNotification;
    }

    public String getMoveTo() {
        return moveTo;
    }

    public String getTrusteeJobTitle() {
        return trusteeJobTitle;
    }
}
