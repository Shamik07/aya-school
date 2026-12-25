package in.thinktek.aayaa.model.lists.registration;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 16-09-2017.
 */

public class RegistrationAccountMain {
    @SerializedName("account_pic")
    private final String accountPic;
    @SerializedName("account_valid")
    private final Boolean accountValid;
    @SerializedName("user_prime_id")
    private final int userPrimeId;
    @SerializedName("main_id")
    private final int mainId;
    @SerializedName("user_sub_account_type")
    private final String userSubAccountType;
    @SerializedName("main_first_name")
    private final String mainFirstName;
    @SerializedName("main_middle_name")
    private final String mainMiddleName;
    @SerializedName("main_last_name")
    private final String mainLastName;
    @SerializedName("main_abb")
    private final String mainAbb;
    @SerializedName("main_has_image")
    private final int mainHasImage;
    @SerializedName("main_image_link")
    private final String mainImageLink;
    @SerializedName("main_phone_number")
    private final String mainPhoneNumber;
    @SerializedName("main_email_address")
    private final String mainEmailAddress;
    @SerializedName("move_to")
    private final String moveTo;
    @SerializedName("main_job_title")
    private final String mainJobTitle;

    public RegistrationAccountMain(String account_pic, Boolean account_valid,
                                      int user_prime_id, int main_id, String user_sub_account_type,
                                      String main_first_name, String main_middle_name,
                                      String main_last_name, String main_abb, int main_has_image, String main_image_link,
                                      String main_phone_number, String main_email_address,
                                      String move_to, String main_job_title) {
        accountPic = account_pic;
        accountValid = account_valid;
        userPrimeId = user_prime_id;
        mainId = main_id;
        userSubAccountType = user_sub_account_type;
        mainFirstName = main_first_name;
        mainMiddleName = main_middle_name;
        mainLastName = main_last_name;
        mainAbb = main_abb;
        mainHasImage = main_has_image;
        mainImageLink = main_image_link;
        mainPhoneNumber = main_phone_number;
        mainEmailAddress = main_email_address;
        moveTo = move_to;
        mainJobTitle = main_job_title;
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

    public int getMainId() {
        return mainId;
    }

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public String getMainFirstName() {
        return mainFirstName;
    }

    public String getMainMiddleName() {
        return mainMiddleName;
    }

    public String getMainLastName() {
        return mainLastName;
    }

    public String getMainAbb() {
        return mainAbb;
    }

    public int getMainHasImage() {
        return mainHasImage;
    }

    public String getMainImageLink() {
        return mainImageLink;
    }

    public String getMainPhoneNumber() {
        return mainPhoneNumber;
    }

    public String getMainEmailAddress() {
        return mainEmailAddress;
    }

    public String getMoveTo() {
        return moveTo;
    }

    public String getMainJobTitle() {
        return mainJobTitle;
    }
}
