package in.thinktek.aayaa.model.lists.registration;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class RegistrationAccountTeacher {
    @SerializedName("account_pic")
    private final String accountPic;
    @SerializedName("account_valid")
    private final Boolean accountValid;
    @SerializedName("user_prime_id")
    private final int userPrimeId;
    @SerializedName("teacher_id")
    private final int teacherId;
    @SerializedName("user_sub_account_type")
    private final String userSubAccountType;
    @SerializedName("employee_id")
    private final int employeeId;
    @SerializedName("school_id")
    private final int schoolId;
    @SerializedName("teacher_job_title")
    private final String teacherJobTitle;
    @SerializedName("teacher_receive_sms_notification")
    private final int teacherReceiveSmsNotification;
    @SerializedName("teacher_first_name")
    private final String teacherFirstName;
    @SerializedName("teacher_middle_name")
    private final String teacherMiddleName;
    @SerializedName("teacher_last_name")
    private final String teacherLastName;
    @SerializedName("teacher_abb")
    private final String teacherAbb;
    @SerializedName("teacher_phone_number")
    private final String teacherPhoneNumber;
    @SerializedName("teacher_email_address")
    private final String teacherEmailAddress;
    @SerializedName("teacher_has_image")
    private final int teacherHasImage;
    @SerializedName("teacher_image_link")
    private final String teacherImageLink;
    @SerializedName("is_class_teacher")
    private final int isClassTeacher;
    @SerializedName("class_teacher_division_name")
    private final String classTeacherDivisionName;
    @SerializedName("move_to")
    private final String moveTo;
    @SerializedName("class_teacher_id")
    private final int classTeacherId;
    @SerializedName("has_supervisor")
    private final int hasSupervisor;
    @SerializedName("can_upload_videos")
    private final int canUploadVideos;
    @SerializedName("track_location")
    private final boolean trackLocation;

    public RegistrationAccountTeacher(String account_pic, Boolean account_valid, int user_prime_id, int teacher_id,
                                      String user_sub_account_type, int employee_id, int school_id, String teacher_job_title,
                                      int teacher_receive_sms_notification, String teacher_first_name, String teacher_middle_name,
                                      String teacher_last_name, String teacher_abb, String teacher_phone_number, String teacher_email_address,
                                      int teacher_has_image, String teacher_image_link, int is_class_teacher, String class_teacher_division_name,
                                      String move_to,int class_teacher_id, int has_supervisor, int can_upload_videos,
                                      boolean track_location) {
        accountPic = account_pic;
        accountValid = account_valid;
        userPrimeId = user_prime_id;
        teacherId = teacher_id;
        userSubAccountType = user_sub_account_type;
        employeeId = employee_id;
        schoolId = school_id;
        teacherJobTitle = teacher_job_title;
        teacherReceiveSmsNotification = teacher_receive_sms_notification;
        teacherFirstName = teacher_first_name;
        teacherMiddleName = teacher_middle_name;
        teacherLastName = teacher_last_name;
        teacherAbb = teacher_abb;
        teacherPhoneNumber = teacher_phone_number;
        teacherEmailAddress = teacher_email_address;
        teacherHasImage = teacher_has_image;
        teacherImageLink = teacher_image_link;
        isClassTeacher = is_class_teacher;
        classTeacherDivisionName = class_teacher_division_name;
        moveTo = move_to;
        classTeacherId = class_teacher_id;
        hasSupervisor = has_supervisor;
        canUploadVideos = can_upload_videos;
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

    public int getTeacherId() {
        return teacherId;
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

    public String getTeacherJobTitle() {
        return teacherJobTitle;
    }

    public int getTeacherReceiveSmsNotification() {
        return teacherReceiveSmsNotification;
    }

    public String getTeacherFirstName() {
        return teacherFirstName;
    }

    public String getTeacherMiddleName() {
        return teacherMiddleName;
    }

    public String getTeacherLastName() {
        return teacherLastName;
    }

    public String getTeacherAbb() {
        return teacherAbb;
    }

    public String getTeacherPhoneNumber() {
        return teacherPhoneNumber;
    }

    public String getTeacherEmailAddress() {
        return teacherEmailAddress;
    }

    public int getTeacherHasImage() {
        return teacherHasImage;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }

    public int getIsClassTeacher() {
        return isClassTeacher;
    }

    public String getClassTeacherDivisionName() {
        return classTeacherDivisionName;
    }

    public String getMoveTo() {
        return moveTo;
    }

    public int getClassTeacherId() {
        return classTeacherId;
    }

    public int getHasSupervisor() {
        return hasSupervisor;
    }

    public int getCanUploadVideos() {
        return canUploadVideos;
    }

    public boolean isTrackLocation() {
        return trackLocation;
    }
}
