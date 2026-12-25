package in.thinktek.aayaa.model.individual.manageUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualPrincipalModel {
    @SerializedName("1")
    private final int principalId;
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
    private final String principalTitle;
    @SerializedName("n")
    private final String principalMessage;
    @SerializedName("o")
    private final String principalDescription;

    @SerializedName("r")
    private final String principalFirstName;
    @SerializedName("s")
    private final String principalMiddleName;
    @SerializedName("t")
    private final String principalLastName;
    @SerializedName("u")
    private final String principalAbb;
    @SerializedName("v")
    private final String principalJobTitle;
    @SerializedName("w")
    private final int principalHasImage;
    @SerializedName("x")
    private final String principalImageLink;
    @SerializedName("y")
    private final String principalPhoneNumber;
    @SerializedName("z")
    private final String principalEmailAddress;
    @SerializedName("a1")
    private final String principalLocalAddress;
    @SerializedName("a2")
    private final String employeeSex;

    @SerializedName("a3")
    private final int isPublic;
    @SerializedName("a4")
    private final String principalQualification;
    @SerializedName("a5")
    private final String principalBio;
    @SerializedName("a6")
    private final String principalSince;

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
    private final int principalReceiveSmsNotification;
    @SerializedName("b7")
    private final int principalActivateApp;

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
    private final String dateOfBirth;
    @SerializedName("c8")
    private final int employeeId;
    @SerializedName("c9")
    private final String skypeId;

    public IndividualPrincipalModel(int principalId, String employeeRegId, String shiftStartTime,
                                    String shiftEndTime, String numberOfWorkingHours, int enableAutoAttendance,
                                    int hasHourlyAttendance, int hasPerformanceReviews, int hasSupervisor,
                                    int supervisorEmployeeId, String supervisorEmployeeUserName,
                                    int supervisorEmployeeUserHasImage, String supervisorEmployeeUserSubAccountType,
                                    String supervisorEmployeeUserImageLink, String supervisorEmployeeUserAbb,
                                    String userSubAccountType, int schoolId, String schoolName, String schoolAbb,
                                    int schoolHasImage, String schoolImageLink, String principalTitle,
                                    String principalMessage, String principalDescription,
                                    String principalFirstName, String principalMiddleName,
                                    String principalLastName, String principalAbb, String principalJobTitle,
                                    int principalHasImage, String principalImageLink, String principalPhoneNumber,
                                    String principalEmailAddress, String principalLocalAddress, String employeeSex,
                                    int isPublic, String principalQualification, String principalBio, String principalSince,
                                    int medicalInformationIsUploaded, String familyDoctorName,
                                    String familyDoctorPhoneNumber, String bloodGroup, String allergies,
                                    String specialNeeds, String emergencyContactName, String emergencyContactNumber,
                                    int principalReceiveSmsNotification, int principalActivateApp, int isDeleted,
                                    String createdByUserName, int createdByUserHasImage, String createdByUserImageLink,
                                    String createdByUserAbb, String createdByUserSubAccountType, String dateCreated,
                                    String dateModified, String dateOfBirth, int employeeId, String skypeId) {
        this.principalId = principalId;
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
        this.principalTitle = principalTitle;
        this.principalMessage = principalMessage;
        this.principalDescription = principalDescription;
        this.principalFirstName = principalFirstName;
        this.principalMiddleName = principalMiddleName;
        this.principalLastName = principalLastName;
        this.principalAbb = principalAbb;
        this.principalJobTitle = principalJobTitle;
        this.principalHasImage = principalHasImage;
        this.principalImageLink = principalImageLink;
        this.principalPhoneNumber = principalPhoneNumber;
        this.principalEmailAddress = principalEmailAddress;
        this.principalLocalAddress = principalLocalAddress;
        this.employeeSex = employeeSex;
        this.isPublic = isPublic;
        this.principalQualification = principalQualification;
        this.principalBio = principalBio;
        this.principalSince = principalSince;
        this.medicalInformationIsUploaded = medicalInformationIsUploaded;
        this.familyDoctorName = familyDoctorName;
        this.familyDoctorPhoneNumber = familyDoctorPhoneNumber;
        this.bloodGroup = bloodGroup;
        this.allergies = allergies;
        this.specialNeeds = specialNeeds;
        this.emergencyContactName = emergencyContactName;
        this.emergencyContactNumber = emergencyContactNumber;
        this.principalReceiveSmsNotification = principalReceiveSmsNotification;
        this.principalActivateApp = principalActivateApp;
        this.isDeleted = isDeleted;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.dateOfBirth = dateOfBirth;
        this.employeeId = employeeId;
        this.skypeId = skypeId;
    }

    public int getPrincipalId() {
        return principalId;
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

    public String getPrincipalTitle() {
        return principalTitle;
    }

    public String getPrincipalMessage() {
        return principalMessage;
    }

    public String getPrincipalDescription() {
        return principalDescription;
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

    public String getPrincipalJobTitle() {
        return principalJobTitle;
    }

    public int getPrincipalHasImage() {
        return principalHasImage;
    }

    public String getPrincipalImageLink() {
        return principalImageLink;
    }

    public String getPrincipalPhoneNumber() {
        return principalPhoneNumber;
    }

    public String getPrincipalEmailAddress() {
        return principalEmailAddress;
    }

    public String getPrincipalLocalAddress() {
        return principalLocalAddress;
    }

    public String getEmployeeSex() {
        return employeeSex;
    }

    public int getIsPublic() {
        return isPublic;
    }

    public String getPrincipalQualification() {
        return principalQualification;
    }

    public String getPrincipalBio() {
        return principalBio;
    }

    public String getPrincipalSince() {
        return principalSince;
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

    public int getPrincipalReceiveSmsNotification() {
        return principalReceiveSmsNotification;
    }

    public int getPrincipalActivateApp() {
        return principalActivateApp;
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

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public int getEmployeeId() {
        return employeeId;
    }

    public String getSkypeId() {
        return skypeId;
    }
}
