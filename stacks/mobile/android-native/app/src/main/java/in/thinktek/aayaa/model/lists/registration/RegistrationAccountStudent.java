package in.thinktek.aayaa.model.lists.registration;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class RegistrationAccountStudent {
    @SerializedName("account_pic")
    private final String accountPic;
    @SerializedName("account_valid")
    private final Boolean accountValid;
    @SerializedName("user_prime_id")
    private final int userPrimeId;
    @SerializedName("student_id")
    private final int studentId;
    @SerializedName("user_sub_account_type")
    private final String userSubAccountType;
    @SerializedName("school_student_reg_id")
    private final String schoolStudentRegId;
    @SerializedName("school_id")
    private final int schoolId;
    @SerializedName("school_div_id")
    private final int schoolDivId;
    @SerializedName("school_div_name")
    private final String schoolDivName;
    @SerializedName("school_class_id")
    private final int schoolClassId;
    @SerializedName("school_class_name")
    private final String schoolClassName;
    @SerializedName("student_receive_sms_notification")
    private final int schoolReceiveSmsNotification;
    @SerializedName("move_to")
    private final String moveTo;
    @SerializedName("student_can_review_news")
    private final int studentCanReviewNews;
    @SerializedName("roll_number")
    private final String rollNumber;
    @SerializedName("student_first_name")
    private final String studentFirstName;
    @SerializedName("student_last_name")
    private final String studentLastName;
    @SerializedName("student_has_image")
    private final int studentHasImage;
    @SerializedName("student_image_link")
    private final String studentImageLink;
    @SerializedName("student_abb")
    private final String studentAbb;
    @SerializedName("has_class_teacher")
    private final int hasClassTeacher;
    @SerializedName("class_teacher_name")
    private final String classTeacherName;

    @SerializedName("track_location")
    private final boolean trackLocation;
    @SerializedName("is_junior")
    private final int isJunior;
    @SerializedName("has_guardian_one")
    private final int hasGuardianOne;
    @SerializedName("has_guardian_two")
    private final int hasGuardianTwo;
    @SerializedName("guardian_one_relationship")
    private final String guardianOneRelationship;
    @SerializedName("guardian_two_relationship")
    private final String guardianTwoRelationship;
    @SerializedName("guardian_one_skype_id")
    private final String guardianOneSkypeId;
    @SerializedName("guardian_two_skype_id")
    private final String guardianTwoSkypeId;
    @SerializedName("guardian_one_phone_number")
    private final String guardianOnePhoneNumber;
    @SerializedName("guardian_two_phone_number")
    private final String guardianTwoPhoneNumber;
    @SerializedName("guardian_one_has_image")
    private final int guardianOneHasImage;
    @SerializedName("guardian_two_has_image")
    private final int guardianTwoHasImage;
    @SerializedName("guardian_one_image_link")
    private final String guardianOneImageLink;
    @SerializedName("guardian_two_image_link")
    private final String guardianTwoImageLink;
    @SerializedName("chat_active")
    private final int chatActive;

    public RegistrationAccountStudent(String accountPic, Boolean accountValid, int userPrimeId,
                                      int studentId, String userSubAccountType, String schoolStudentRegId,
                                      int schoolId, int schoolDivId, String schoolDivName, int schoolClassId,
                                      String schoolClassName, int schoolReceiveSmsNotification, String moveTo,
                                      int studentCanReviewNews, String rollNumber, String studentFirstName,
                                      String studentLastName, int studentHasImage, String studentImageLink,
                                      String studentAbb, int hasClassTeacher, String classTeacherName,
                                      boolean trackLocation, int isJunior, int hasGuardianOne,
                                      int hasGuardianTwo, String guardianOneRelationship, String guardianTwoRelationship,
                                      String guardianOneSkypeId, String guardianTwoSkypeId, String guardianOnePhoneNumber,
                                      String guardianTwoPhoneNumber, int guardianOneHasImage, int guardianTwoHasImage,
                                      String guardianOneImageLink, String guardianTwoImageLink, int chatActive) {
        this.accountPic = accountPic;
        this.accountValid = accountValid;
        this.userPrimeId = userPrimeId;
        this.studentId = studentId;
        this.userSubAccountType = userSubAccountType;
        this.schoolStudentRegId = schoolStudentRegId;
        this.schoolId = schoolId;
        this.schoolDivId = schoolDivId;
        this.schoolDivName = schoolDivName;
        this.schoolClassId = schoolClassId;
        this.schoolClassName = schoolClassName;
        this.schoolReceiveSmsNotification = schoolReceiveSmsNotification;
        this.moveTo = moveTo;
        this.studentCanReviewNews = studentCanReviewNews;
        this.rollNumber = rollNumber;
        this.studentFirstName = studentFirstName;
        this.studentLastName = studentLastName;
        this.studentHasImage = studentHasImage;
        this.studentImageLink = studentImageLink;
        this.studentAbb = studentAbb;
        this.hasClassTeacher = hasClassTeacher;
        this.classTeacherName = classTeacherName;
        this.trackLocation = trackLocation;
        this.isJunior = isJunior;
        this.hasGuardianOne = hasGuardianOne;
        this.hasGuardianTwo = hasGuardianTwo;
        this.guardianOneRelationship = guardianOneRelationship;
        this.guardianTwoRelationship = guardianTwoRelationship;
        this.guardianOneSkypeId = guardianOneSkypeId;
        this.guardianTwoSkypeId = guardianTwoSkypeId;
        this.guardianOnePhoneNumber = guardianOnePhoneNumber;
        this.guardianTwoPhoneNumber = guardianTwoPhoneNumber;
        this.guardianOneHasImage = guardianOneHasImage;
        this.guardianTwoHasImage = guardianTwoHasImage;
        this.guardianOneImageLink = guardianOneImageLink;
        this.guardianTwoImageLink = guardianTwoImageLink;
        this.chatActive = chatActive;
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

    public int getStudentId() {
        return studentId;
    }

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public String getSchoolStudentRegId() {
        return schoolStudentRegId;
    }

    public int getSchoolId() {
        return schoolId;
    }

    public int getSchoolDivId() {
        return schoolDivId;
    }

    public String getSchoolDivName() {
        return schoolDivName;
    }

    public int getSchoolClassId() {
        return schoolClassId;
    }

    public String getSchoolClassName() {
        return schoolClassName;
    }

    public int getSchoolReceiveSmsNotification() {
        return schoolReceiveSmsNotification;
    }

    public String getMoveTo() {
        return moveTo;
    }

    public int getStudentCanReviewNews() {
        return studentCanReviewNews;
    }

    public String getRollNumber() {
        return rollNumber;
    }

    public String getStudentFirstName() {
        return studentFirstName;
    }

    public String getStudentLastName() {
        return studentLastName;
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

    public int getHasClassTeacher() {
        return hasClassTeacher;
    }

    public String getClassTeacherName() {
        return classTeacherName;
    }

    public boolean isTrackLocation() {
        return trackLocation;
    }

    public int getIsJunior() {
        return isJunior;
    }

    public int getHasGuardianOne() {
        return hasGuardianOne;
    }

    public int getHasGuardianTwo() {
        return hasGuardianTwo;
    }

    public String getGuardianOneRelationship() {
        return guardianOneRelationship;
    }

    public String getGuardianTwoRelationship() {
        return guardianTwoRelationship;
    }

    public String getGuardianOneSkypeId() {
        return guardianOneSkypeId;
    }

    public String getGuardianTwoSkypeId() {
        return guardianTwoSkypeId;
    }

    public String getGuardianOnePhoneNumber() {
        return guardianOnePhoneNumber;
    }

    public String getGuardianTwoPhoneNumber() {
        return guardianTwoPhoneNumber;
    }

    public int getGuardianOneHasImage() {
        return guardianOneHasImage;
    }

    public int getGuardianTwoHasImage() {
        return guardianTwoHasImage;
    }

    public String getGuardianOneImageLink() {
        return guardianOneImageLink;
    }

    public String getGuardianTwoImageLink() {
        return guardianTwoImageLink;
    }

    public int getChatActive() {
        return chatActive;
    }
}
