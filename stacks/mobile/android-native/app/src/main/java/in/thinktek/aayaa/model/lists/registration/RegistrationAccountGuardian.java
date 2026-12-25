package in.thinktek.aayaa.model.lists.registration;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class RegistrationAccountGuardian {
    @SerializedName("account_pic")
    private final String accountPic;
    @SerializedName("account_valid")
    private final Boolean accountValid;
    @SerializedName("guardian_id")
    private final int guardianId;
    @SerializedName("user_sub_account_type")
    private final String userSubAccountType;
    @SerializedName("user_prime_id")
    private final int userPrimeId;
    @SerializedName("school_id")
    private final int schoolId;
    @SerializedName("guardian_first_name")
    private final String guardianFirstName;
    @SerializedName("guardian_middle_name")
    private final String guardianMiddleName;
    @SerializedName("guardian_last_name")
    private final String guardianLastName;
    @SerializedName("guardian_abb")
    private final String guardianAbb;
    @SerializedName("guardian_has_image")
    private final int guardianHasImage;
    @SerializedName("guardian_image_link")
    private final String guardianImageLink;
    @SerializedName("guardian_phone_number")
    private final String guardianPhoneNumber;
    @SerializedName("guardian_email_address")
    private final String guardianEmailAddress;
    @SerializedName("guardian_receive_sms_notification")
    private final int guardianReceiveSmsNotification;

    @SerializedName("student_name")
    private final String studentName;
    @SerializedName("roll_number")
    private final String studentRollNumber;
    @SerializedName("school_div_name")
    private final String schoolDivName;
    @SerializedName("school_class_name")
    private final String schoolClassName;
    @SerializedName("has_class_teacher")
    private final int hasClassTeacher;
    @SerializedName("class_teacher_name")
    private final String classTeacherName;
    @SerializedName("student_has_image")
    private final int studentHasImage;
    @SerializedName("student_image_link")
    private final String studentImageLink;
    @SerializedName("student_abb")
    private final String studentAbb;
    @SerializedName("student_user_sub_account_type")
    private final String studentUserAccountType;

    @SerializedName("student_phone_number")
    private final String studentPhoneNumber;
    @SerializedName("student_email_id")
    private final String studentEmailId;
    @SerializedName("student_skype_id")
    private final String studentSkypeId;

    @SerializedName("move_to")
    private final String moveTo;

    @SerializedName("student_one_guardian_id")
    private final int studentOneGuardianId;
    @SerializedName("student_one_has_image")
    private final int studentOneHasImage;
    @SerializedName("student_one_image_link")
    private final String studentOneImageLink;
    @SerializedName("student_one_abb")
    private final String studentOneAbb;
    @SerializedName("student_one_user_sub_account_type")
    private final String studentOneUserSubAccountType;

    @SerializedName("student_two_guardian_id")
    private final int studentTwoGuardianId;
    @SerializedName("student_two_has_image")
    private final int studentTwoHasImage;
    @SerializedName("student_two_image_link")
    private final String studentTwoImageLink;
    @SerializedName("student_two_abb")
    private final String studentTwoAbb;
    @SerializedName("student_two_user_sub_account_type")
    private final String studentTwoUserSubAccountType;

    @SerializedName("student_three_guardian_id")
    private final int studentThreeGuardianId;
    @SerializedName("student_three_has_image")
    private final int studentThreeHasImage;
    @SerializedName("student_three_image_link")
    private final String studentThreeImageLink;
    @SerializedName("student_three_abb")
    private final String studentThreeAbb;
    @SerializedName("student_three_user_sub_account_type")
    private final String studentThreeUserSubAccountType;

    @SerializedName("student_four_guardian_id")
    private final int studentFourGuardianId;
    @SerializedName("student_four_has_image")
    private final int studentFourHasImage;
    @SerializedName("student_four_image_link")
    private final String studentFourImageLink;
    @SerializedName("student_four_abb")
    private final String studentFourAbb;
    @SerializedName("student_four_user_sub_account_type")
    private final String studentFourUserSubAccountType;

    @SerializedName("student_five_guardian_id")
    private final int studentFiveGuardianId;
    @SerializedName("student_five_has_image")
    private final int studentFiveHasImage;
    @SerializedName("student_five_image_link")
    private final String studentFiveImageLink;
    @SerializedName("student_five_abb")
    private final String studentFiveAbb;
    @SerializedName("student_five_user_sub_account_type")
    private final String studentFiveUserSubAccountType;

    @SerializedName("number_of_guardian_accounts")
    private final int numberOfGuardianAccounts;
    @SerializedName("track_student_location")
    private final int trackStudentLocation;

    public RegistrationAccountGuardian(String accountPic, Boolean accountValid, int guardianId,
                                       String userSubAccountType, int userPrimeId, int schoolId,
                                       String guardianFirstName, String guardianMiddleName,
                                       String guardianLastName, String guardianAbb, int guardianHasImage,
                                       String guardianImageLink, String guardianPhoneNumber,
                                       String guardianEmailAddress, int guardianReceiveSmsNotification,
                                       String studentName, String studentRollNumber, String schoolDivName,
                                       String schoolClassName, int hasClassTeacher, String classTeacherName,
                                       int studentHasImage, String studentImageLink, String studentAbb,
                                       String studentUserAccountType, String studentPhoneNumber, String studentEmailId,
                                       String studentSkypeId, String moveTo, int studentOneGuardianId, int studentOneHasImage,
                                       String studentOneImageLink, String studentOneAbb, String studentOneUserSubAccountType,
                                       int studentTwoGuardianId, int studentTwoHasImage, String studentTwoImageLink,
                                       String studentTwoAbb, String studentTwoUserSubAccountType, int studentThreeGuardianId,
                                       int studentThreeHasImage, String studentThreeImageLink, String studentThreeAbb,
                                       String studentThreeUserSubAccountType, int studentFourGuardianId, int studentFourHasImage,
                                       String studentFourImageLink, String studentFourAbb, String studentFourUserSubAccountType,
                                       int studentFiveGuardianId, int studentFiveHasImage, String studentFiveImageLink,
                                       String studentFiveAbb, String studentFiveUserSubAccountType,
                                       int numberOfGuardianAccounts, int trackStudentLocation) {
        this.accountPic = accountPic;
        this.accountValid = accountValid;
        this.guardianId = guardianId;
        this.userSubAccountType = userSubAccountType;
        this.userPrimeId = userPrimeId;
        this.schoolId = schoolId;
        this.guardianFirstName = guardianFirstName;
        this.guardianMiddleName = guardianMiddleName;
        this.guardianLastName = guardianLastName;
        this.guardianAbb = guardianAbb;
        this.guardianHasImage = guardianHasImage;
        this.guardianImageLink = guardianImageLink;
        this.guardianPhoneNumber = guardianPhoneNumber;
        this.guardianEmailAddress = guardianEmailAddress;
        this.guardianReceiveSmsNotification = guardianReceiveSmsNotification;
        this.studentName = studentName;
        this.studentRollNumber = studentRollNumber;
        this.schoolDivName = schoolDivName;
        this.schoolClassName = schoolClassName;
        this.hasClassTeacher = hasClassTeacher;
        this.classTeacherName = classTeacherName;
        this.studentHasImage = studentHasImage;
        this.studentImageLink = studentImageLink;
        this.studentAbb = studentAbb;
        this.studentUserAccountType = studentUserAccountType;
        this.studentPhoneNumber = studentPhoneNumber;
        this.studentEmailId = studentEmailId;
        this.studentSkypeId = studentSkypeId;
        this.moveTo = moveTo;
        this.studentOneGuardianId = studentOneGuardianId;
        this.studentOneHasImage = studentOneHasImage;
        this.studentOneImageLink = studentOneImageLink;
        this.studentOneAbb = studentOneAbb;
        this.studentOneUserSubAccountType = studentOneUserSubAccountType;
        this.studentTwoGuardianId = studentTwoGuardianId;
        this.studentTwoHasImage = studentTwoHasImage;
        this.studentTwoImageLink = studentTwoImageLink;
        this.studentTwoAbb = studentTwoAbb;
        this.studentTwoUserSubAccountType = studentTwoUserSubAccountType;
        this.studentThreeGuardianId = studentThreeGuardianId;
        this.studentThreeHasImage = studentThreeHasImage;
        this.studentThreeImageLink = studentThreeImageLink;
        this.studentThreeAbb = studentThreeAbb;
        this.studentThreeUserSubAccountType = studentThreeUserSubAccountType;
        this.studentFourGuardianId = studentFourGuardianId;
        this.studentFourHasImage = studentFourHasImage;
        this.studentFourImageLink = studentFourImageLink;
        this.studentFourAbb = studentFourAbb;
        this.studentFourUserSubAccountType = studentFourUserSubAccountType;
        this.studentFiveGuardianId = studentFiveGuardianId;
        this.studentFiveHasImage = studentFiveHasImage;
        this.studentFiveImageLink = studentFiveImageLink;
        this.studentFiveAbb = studentFiveAbb;
        this.studentFiveUserSubAccountType = studentFiveUserSubAccountType;
        this.numberOfGuardianAccounts = numberOfGuardianAccounts;
        this.trackStudentLocation = trackStudentLocation;
    }

    public String getAccountPic() {
        return accountPic;
    }

    public Boolean getAccountValid() {
        return accountValid;
    }

    public int getGuardianId() {
        return guardianId;
    }

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public int getUserPrimeId() {
        return userPrimeId;
    }

    public int getSchoolId() {
        return schoolId;
    }

    public String getGuardianFirstName() {
        return guardianFirstName;
    }

    public String getGuardianMiddleName() {
        return guardianMiddleName;
    }

    public String getGuardianLastName() {
        return guardianLastName;
    }

    public String getGuardianAbb() {
        return guardianAbb;
    }

    public int getGuardianHasImage() {
        return guardianHasImage;
    }

    public String getGuardianImageLink() {
        return guardianImageLink;
    }

    public String getGuardianPhoneNumber() {
        return guardianPhoneNumber;
    }

    public String getGuardianEmailAddress() {
        return guardianEmailAddress;
    }

    public int getGuardianReceiveSmsNotification() {
        return guardianReceiveSmsNotification;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getStudentRollNumber() {
        return studentRollNumber;
    }

    public String getSchoolDivName() {
        return schoolDivName;
    }

    public String getSchoolClassName() {
        return schoolClassName;
    }

    public int getHasClassTeacher() {
        return hasClassTeacher;
    }

    public String getClassTeacherName() {
        return classTeacherName;
    }

    public int getStudentHasImage() {
        return studentHasImage;
    }

    public String getStudentImageLink() {
        return studentImageLink;
    }

    public String getStudentAbb() {
        return studentAbb;
    }

    public String getStudentUserAccountType() {
        return studentUserAccountType;
    }

    public String getMoveTo() {
        return moveTo;
    }

    public int getStudentOneGuardianId() {
        return studentOneGuardianId;
    }

    public int getStudentOneHasImage() {
        return studentOneHasImage;
    }

    public String getStudentOneImageLink() {
        return studentOneImageLink;
    }

    public String getStudentOneAbb() {
        return studentOneAbb;
    }

    public String getStudentOneUserSubAccountType() {
        return studentOneUserSubAccountType;
    }

    public int getStudentTwoGuardianId() {
        return studentTwoGuardianId;
    }

    public int getStudentTwoHasImage() {
        return studentTwoHasImage;
    }

    public String getStudentTwoImageLink() {
        return studentTwoImageLink;
    }

    public String getStudentTwoAbb() {
        return studentTwoAbb;
    }

    public String getStudentTwoUserSubAccountType() {
        return studentTwoUserSubAccountType;
    }

    public int getStudentThreeGuardianId() {
        return studentThreeGuardianId;
    }

    public int getStudentThreeHasImage() {
        return studentThreeHasImage;
    }

    public String getStudentThreeImageLink() {
        return studentThreeImageLink;
    }

    public String getStudentThreeAbb() {
        return studentThreeAbb;
    }

    public String getStudentThreeUserSubAccountType() {
        return studentThreeUserSubAccountType;
    }

    public int getStudentFourGuardianId() {
        return studentFourGuardianId;
    }

    public int getStudentFourHasImage() {
        return studentFourHasImage;
    }

    public String getStudentFourImageLink() {
        return studentFourImageLink;
    }

    public String getStudentFourAbb() {
        return studentFourAbb;
    }

    public String getStudentFourUserSubAccountType() {
        return studentFourUserSubAccountType;
    }

    public int getStudentFiveGuardianId() {
        return studentFiveGuardianId;
    }

    public int getStudentFiveHasImage() {
        return studentFiveHasImage;
    }

    public String getStudentFiveImageLink() {
        return studentFiveImageLink;
    }

    public String getStudentFiveAbb() {
        return studentFiveAbb;
    }

    public String getStudentFiveUserSubAccountType() {
        return studentFiveUserSubAccountType;
    }

    public int getNumberOfGuardianAccounts() {
        return numberOfGuardianAccounts;
    }

    public int getTrackStudentLocation() {
        return trackStudentLocation;
    }

    public String getStudentPhoneNumber() {
        return studentPhoneNumber;
    }

    public String getStudentEmailId() {
        return studentEmailId;
    }

    public String getStudentSkypeId() {
        return studentSkypeId;
    }
}
