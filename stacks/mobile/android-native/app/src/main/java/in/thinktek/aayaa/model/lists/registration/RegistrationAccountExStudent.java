package in.thinktek.aayaa.model.lists.registration;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class RegistrationAccountExStudent {
    @SerializedName("account_pic")
    private final String accountPic;
    @SerializedName("account_valid")
    private final Boolean accountValid;
    @SerializedName("user_prime_id")
    private final int userPrimeId;
    @SerializedName("ex_student_id")
    private final int exStudentId;
    @SerializedName("user_sub_account_type")
    private final String userSubAccountType;
    @SerializedName("school_id")
    private final int schoolId;
    @SerializedName("ex_student_division_id")
    private final int exStudentDivisionId;
    @SerializedName("ex_student_school_div_name")
    private final String exStudentDivisionName;
    @SerializedName("ex_student_class_id")
    private final int exStudentClassId;
    @SerializedName("ex_student_school_class_name")
    private final String exStudentClassName;
    @SerializedName("ex_student_first_name")
    private final String exStudentFirstName;
    @SerializedName("ex_student_middle_name")
    private final String exStudentMiddleName;
    @SerializedName("ex_student_last_name")
    private final String exStudentLastName;
    @SerializedName("ex_student_abb")
    private final String exStudentAbb;
    @SerializedName("ex_student_has_image")
    private final int exStudentHasImage;
    @SerializedName("ex_student_image_link")
    private final String exStudentImageLink;
    @SerializedName("ex_student_phone_number")
    private final String exStudentPhoneNumber;
    @SerializedName("ex_student_email_address")
    private final String exStudentEmailAddress;
    @SerializedName("ex_student_receive_sms_notification")
    private final int exStudentReceiveSmsNotification;
    @SerializedName("move_to")
    private final String moveTo;

    public RegistrationAccountExStudent(String account_pic, Boolean account_valid,
                                        int user_prime_id, int ex_student_id, String user_sub_account_type, int school_id,
                                        int ex_student_division_id, String ex_student_school_div_name, int ex_student_class_id,
                                        String ex_student_school_class_name, String ex_student_first_name, String ex_student_middle_name,
                                        String ex_student_last_name, String ex_student_abb, int ex_student_has_image, String ex_student_image_link,
                                        String ex_student_phone_number, String ex_student_email_address,
                                        int ex_student_receive_sms_notification,
                                        String move_to) {
        accountPic = account_pic;
        accountValid = account_valid;
        userPrimeId = user_prime_id;
        exStudentId = ex_student_id;
        userSubAccountType = user_sub_account_type;
        schoolId = school_id;
        exStudentDivisionId = ex_student_division_id;
        exStudentDivisionName = ex_student_school_div_name;
        exStudentClassId = ex_student_class_id;
        exStudentClassName = ex_student_school_class_name;
        exStudentFirstName = ex_student_first_name;
        exStudentMiddleName = ex_student_middle_name;
        exStudentLastName = ex_student_last_name;
        exStudentAbb = ex_student_abb;
        exStudentHasImage = ex_student_has_image;
        exStudentImageLink = ex_student_image_link;
        exStudentPhoneNumber = ex_student_phone_number;
        exStudentEmailAddress = ex_student_email_address;
        exStudentReceiveSmsNotification = ex_student_receive_sms_notification;
        moveTo = move_to;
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

    public int getExStudentId() {
        return exStudentId;
    }

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public int getSchoolId() {
        return schoolId;
    }

    public int getExStudentDivisionId() {
        return exStudentDivisionId;
    }

    public String getExStudentDivisionName() {
        return exStudentDivisionName;
    }

    public int getExStudentClassId() {
        return exStudentClassId;
    }

    public String getExStudentClassName() {
        return exStudentClassName;
    }

    public String getExStudentFirstName() {
        return exStudentFirstName;
    }

    public String getExStudentMiddleName() {
        return exStudentMiddleName;
    }

    public String getExStudentLastName() {
        return exStudentLastName;
    }

    public String getExStudentAbb() {
        return exStudentAbb;
    }

    public int getExStudentHasImage() {
        return exStudentHasImage;
    }

    public String getExStudentImageLink() {
        return exStudentImageLink;
    }

    public String getExStudentPhoneNumber() {
        return exStudentPhoneNumber;
    }

    public String getExStudentEmailAddress() {
        return exStudentEmailAddress;
    }

    public int getExStudentReceiveSmsNotification() {
        return exStudentReceiveSmsNotification;
    }

    public String getMoveTo() {
        return moveTo;
    }
}