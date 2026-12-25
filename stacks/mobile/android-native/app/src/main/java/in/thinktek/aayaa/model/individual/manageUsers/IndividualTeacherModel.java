package in.thinktek.aayaa.model.individual.manageUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualTeacherModel {
    @SerializedName("1")
    private final int teacherId;
    @SerializedName("2")
    private final String employeeRegId;
    @SerializedName("3")
    private final String shiftStartTime;
    @SerializedName("4")
    private final String shiftEndTime;
    @SerializedName("5")
    private final String numberOfWorkingHours;

    @SerializedName("6")
    private final int enableAutoAttendance;
    @SerializedName("7")
    private final int hasHourlyAttendance;
    @SerializedName("8")
    private final int hasPerformanceReviews;

    @SerializedName("9")
    private final int hasSupervisor;
    @SerializedName("a")
    private final int supervisorEmployeeId;
    @SerializedName("b")
    private final String supervisorEmployeeUserName;
    @SerializedName("c")
    private final int supervisorEmployeeUserHasImage;
    @SerializedName("d")
    private final String supervisorEmployeeUserSubAccountType;
    @SerializedName("e")
    private final String supervisorEmployeeUserImageLink;
    @SerializedName("f")
    private final String supervisorEmployeeUserAbb;

    @SerializedName("g")
    private final String userSubAccountType;

    @SerializedName("h")
    private final int schoolId;
    @SerializedName("i")
    private final String schoolName;
    @SerializedName("j")
    private final String schoolAbb;
    @SerializedName("k")
    private final int schoolHasImage;
    @SerializedName("l")
    private final String schoolImageLink;

    @SerializedName("m")
    private final int isClassTeacher;
    @SerializedName("n")
    private final String divisionName;
    @SerializedName("o")
    private final String divisionAbb;
    @SerializedName("p")
    private final int divisionHasImage;
    @SerializedName("q")
    private final String divisionImageLink;

    @SerializedName("r")
    private final String teacherFirstName;
    @SerializedName("s")
    private final String teacherMiddleName;
    @SerializedName("t")
    private final String teacherLastName;
    @SerializedName("u")
    private final String teacherAbb;
    @SerializedName("v")
    private final String teacherJobTitle;
    @SerializedName("w")
    private final int teacherHasImage;
    @SerializedName("x")
    private final String teacherImageLink;
    @SerializedName("y")
    private final String teacherPhoneNumber;
    @SerializedName("z")
    private final String teacherEmailAddress;
    @SerializedName("a1")
    private final String teacherLocalAddress;
    @SerializedName("a2")
    private final String employeeSex;

    @SerializedName("a3")
    private final int isPublic;
    @SerializedName("a4")
    private final String teacherQualification;
    @SerializedName("a5")
    private final String teacherBio;
    @SerializedName("a6")
    private final String teacherSince;

    @SerializedName("a7")
    private final int medicalInformationIsUploaded;
    @SerializedName("a8")
    private final String familyDoctorName;
    @SerializedName("a9")
    private final String familyDoctorPhoneNumber;
    @SerializedName("b1")
    private final String bloodGroup;
    @SerializedName("b2")
    private final String allergies;
    @SerializedName("b3")
    private final String specialNeeds;
    @SerializedName("b4")
    private final String emergencyContactName;
    @SerializedName("b5")
    private final String emergencyContactNumber;

    @SerializedName("b6")
    private final int teacherReceiveSmsNotification;
    @SerializedName("b7")
    private final int teacherActivateApp;

    @SerializedName("b8")
    private final int isDeleted;

    @SerializedName("b9")
    private final String createdByUserName;
    @SerializedName("c1")
    private final int createdByUserHasImage;
    @SerializedName("c2")
    private final String createdByUserImageLink;
    @SerializedName("c3")
    private final String createdByUserAbb;
    @SerializedName("c4")
    private final String createdByUserSubAccountType;
    @SerializedName("c5")
    private final String dateCreated;
    @SerializedName("c6")
    private final String dateModified;

    @SerializedName("c7")
    private final String teacherDateOfBirth;
    @SerializedName("c8")
    private final int canUploadVideos;
    @SerializedName("c9")
    private final int employeeId;

    @SerializedName("d1")
    private final String skypeId;

    public IndividualTeacherModel(int teacherId, String employeeRegId, String shiftStartTime,
                                  String shiftEndTime, String numberOfWorkingHours, int enableAutoAttendance,
                                  int hasHourlyAttendance, int hasPerformanceReviews, int hasSupervisor,
                                  int supervisorEmployeeId, String supervisorEmployeeUserName,
                                  int supervisorEmployeeUserHasImage, String supervisorEmployeeUserSubAccountType,
                                  String supervisorEmployeeUserImageLink, String supervisorEmployeeUserAbb,
                                  String userSubAccountType, int schoolId, String schoolName, String schoolAbb,
                                  int schoolHasImage, String schoolImageLink, int isClassTeacher,
                                  String divisionName, String divisionAbb, int divisionHasImage,
                                  String divisionImageLink, String teacherFirstName, String teacherMiddleName,
                                  String teacherLastName, String teacherAbb, String teacherJobTitle,
                                  int teacherHasImage, String teacherImageLink, String teacherPhoneNumber,
                                  String teacherEmailAddress, String teacherLocalAddress, String employeeSex,
                                  int isPublic, String teacherQualification, String teacherBio, String teacherSince,
                                  int medicalInformationIsUploaded, String familyDoctorName,
                                  String familyDoctorPhoneNumber, String bloodGroup, String allergies,
                                  String specialNeeds, String emergencyContactName, String emergencyContactNumber,
                                  int teacherReceiveSmsNotification, int teacherActivateApp, int isDeleted,
                                  String createdByUserName, int createdByUserHasImage, String createdByUserImageLink,
                                  String createdByUserAbb, String createdByUserSubAccountType, String dateCreated,
                                  String dateModified, String teacherDateOfBirth,int canUploadVideos,
                                  int employeeId, String skypeId) {
        this.teacherId = teacherId;
        this.employeeRegId = employeeRegId;
        this.shiftStartTime = shiftStartTime;
        this.shiftEndTime = shiftEndTime;
        this.numberOfWorkingHours = numberOfWorkingHours;
        this.enableAutoAttendance = enableAutoAttendance;
        this.hasHourlyAttendance = hasHourlyAttendance;
        this.hasPerformanceReviews = hasPerformanceReviews;
        this.hasSupervisor = hasSupervisor;
        this.supervisorEmployeeId = supervisorEmployeeId;
        this.supervisorEmployeeUserName = supervisorEmployeeUserName;
        this.supervisorEmployeeUserHasImage = supervisorEmployeeUserHasImage;
        this.supervisorEmployeeUserSubAccountType = supervisorEmployeeUserSubAccountType;
        this.supervisorEmployeeUserImageLink = supervisorEmployeeUserImageLink;
        this.supervisorEmployeeUserAbb = supervisorEmployeeUserAbb;
        this.userSubAccountType = userSubAccountType;
        this.schoolId = schoolId;
        this.schoolName = schoolName;
        this.schoolAbb = schoolAbb;
        this.schoolHasImage = schoolHasImage;
        this.schoolImageLink = schoolImageLink;
        this.isClassTeacher = isClassTeacher;
        this.divisionName = divisionName;
        this.divisionAbb = divisionAbb;
        this.divisionHasImage = divisionHasImage;
        this.divisionImageLink = divisionImageLink;
        this.teacherFirstName = teacherFirstName;
        this.teacherMiddleName = teacherMiddleName;
        this.teacherLastName = teacherLastName;
        this.teacherAbb = teacherAbb;
        this.teacherJobTitle = teacherJobTitle;
        this.teacherHasImage = teacherHasImage;
        this.teacherImageLink = teacherImageLink;
        this.teacherPhoneNumber = teacherPhoneNumber;
        this.teacherEmailAddress = teacherEmailAddress;
        this.teacherLocalAddress = teacherLocalAddress;
        this.employeeSex = employeeSex;
        this.isPublic = isPublic;
        this.teacherQualification = teacherQualification;
        this.teacherBio = teacherBio;
        this.teacherSince = teacherSince;
        this.medicalInformationIsUploaded = medicalInformationIsUploaded;
        this.familyDoctorName = familyDoctorName;
        this.familyDoctorPhoneNumber = familyDoctorPhoneNumber;
        this.bloodGroup = bloodGroup;
        this.allergies = allergies;
        this.specialNeeds = specialNeeds;
        this.emergencyContactName = emergencyContactName;
        this.emergencyContactNumber = emergencyContactNumber;
        this.teacherReceiveSmsNotification = teacherReceiveSmsNotification;
        this.teacherActivateApp = teacherActivateApp;
        this.isDeleted = isDeleted;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.teacherDateOfBirth = teacherDateOfBirth;
        this.canUploadVideos = canUploadVideos;
        this.employeeId = employeeId;
        this.skypeId = skypeId;
    }

    public int getTeacherId() {
        return teacherId;
    }

    public String getEmployeeRegId() {
        return employeeRegId;
    }

    public String getShiftStartTime() {
        return shiftStartTime;
    }

    public String getShiftEndTime() {
        return shiftEndTime;
    }

    public String getNumberOfWorkingHours() {
        return numberOfWorkingHours;
    }

    public int getEnableAutoAttendance() {
        return enableAutoAttendance;
    }

    public int getHasHourlyAttendance() {
        return hasHourlyAttendance;
    }

    public int getHasPerformanceReviews() {
        return hasPerformanceReviews;
    }

    public int getHasSupervisor() {
        return hasSupervisor;
    }

    public int getSupervisorEmployeeId() {
        return supervisorEmployeeId;
    }

    public String getSupervisorEmployeeUserName() {
        return supervisorEmployeeUserName;
    }

    public int getSupervisorEmployeeUserHasImage() {
        return supervisorEmployeeUserHasImage;
    }

    public String getSupervisorEmployeeUserSubAccountType() {
        return supervisorEmployeeUserSubAccountType;
    }

    public String getSupervisorEmployeeUserImageLink() {
        return supervisorEmployeeUserImageLink;
    }

    public String getSupervisorEmployeeUserAbb() {
        return supervisorEmployeeUserAbb;
    }

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public int getSchoolId() {
        return schoolId;
    }

    public String getSchoolName() {
        return schoolName;
    }

    public String getSchoolAbb() {
        return schoolAbb;
    }

    public int getSchoolHasImage() {
        return schoolHasImage;
    }

    public String getSchoolImageLink() {
        return schoolImageLink;
    }

    public int getIsClassTeacher() {
        return isClassTeacher;
    }

    public String getDivisionName() {
        return divisionName;
    }

    public String getDivisionAbb() {
        return divisionAbb;
    }

    public int getDivisionHasImage() {
        return divisionHasImage;
    }

    public String getDivisionImageLink() {
        return divisionImageLink;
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

    public String getTeacherJobTitle() {
        return teacherJobTitle;
    }

    public int getTeacherHasImage() {
        return teacherHasImage;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }

    public String getTeacherPhoneNumber() {
        return teacherPhoneNumber;
    }

    public String getTeacherEmailAddress() {
        return teacherEmailAddress;
    }

    public String getTeacherLocalAddress() {
        return teacherLocalAddress;
    }

    public String getEmployeeSex() {
        return employeeSex;
    }

    public int getIsPublic() {
        return isPublic;
    }

    public String getTeacherQualification() {
        return teacherQualification;
    }

    public String getTeacherBio() {
        return teacherBio;
    }

    public String getTeacherSince() {
        return teacherSince;
    }

    public int getMedicalInformationIsUploaded() {
        return medicalInformationIsUploaded;
    }

    public String getFamilyDoctorName() {
        return familyDoctorName;
    }

    public String getFamilyDoctorPhoneNumber() {
        return familyDoctorPhoneNumber;
    }

    public String getBloodGroup() {
        return bloodGroup;
    }

    public String getAllergies() {
        return allergies;
    }

    public String getSpecialNeeds() {
        return specialNeeds;
    }

    public String getEmergencyContactName() {
        return emergencyContactName;
    }

    public String getEmergencyContactNumber() {
        return emergencyContactNumber;
    }

    public int getTeacherReceiveSmsNotification() {
        return teacherReceiveSmsNotification;
    }

    public int getTeacherActivateApp() {
        return teacherActivateApp;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getDateModified() {
        return dateModified;
    }

    public String getTeacherDateOfBirth() {
        return teacherDateOfBirth;
    }

    public int getCanUploadVideos() {
        return canUploadVideos;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public String getSkypeId() {
        return skypeId;
    }
}
