package in.thinktek.aayaa.model.individual.manageUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualStudentModel {
    @SerializedName("1")
    private final int schoolClassId;
    @SerializedName("2")
    private final String className;
    @SerializedName("3")
    private final String classAbb;
    @SerializedName("4")
    private final String classImageLink;
    @SerializedName("5")
    private final int classHasImage;

    @SerializedName("6")
    private final int schoolDivId;
    @SerializedName("7")
    private final String divisionName;
    @SerializedName("8")
    private final String divisionAbb;
    @SerializedName("9")
    private final String divisionImageLink;
    @SerializedName("a")
    private final int divisionHasImage;

    @SerializedName("b")
    private final int schoolId;
    @SerializedName("c")
    private final String schoolName;
    @SerializedName("d")
    private final String schoolAbb;
    @SerializedName("e")
    private final int schoolHasImage;
    @SerializedName("f")
    private final String schoolImageLink;

    @SerializedName("g")
    private final int courseId;
    @SerializedName("h")
    private final String courseName;
    @SerializedName("i")
    private final String courseAbb;
    @SerializedName("j")
    private final int courseHasImage;
    @SerializedName("k")
    private final String courseImageLink;

    @SerializedName("l")
    private final int courseYearId;
    @SerializedName("m")
    private final String courseYearName;
    @SerializedName("n")
    private final String courseYearAbb;
    @SerializedName("o")
    private final int courseYearHasImage;
    @SerializedName("p")
    private final String courseYearImageLink;

    @SerializedName("q")
    private final int studentId;
    @SerializedName("r")
    private final String studentUserSubAccountType;
    @SerializedName("s")
    private final String schoolStudentRegId;
    @SerializedName("t")
    private final int locationTracking;
    @SerializedName("u")
    private final int studentHasImage;
    @SerializedName("v")
    private final String studentImageLink;

    @SerializedName("w")
    private final String studentAbb;
    @SerializedName("x")
    private final String studentFirstName;
    @SerializedName("y")
    private final String studentMiddleName;
    @SerializedName("z")
    private final String studentLastName;
    @SerializedName("a1")
    private final int isJunior;
    @SerializedName("a2")
    private final String studentEmailAddress;

    @SerializedName("a3")
    private final String studentPhoneNumber;
    @SerializedName("a4")
    private final String studentLocalAddress;
    @SerializedName("a5")
    private final int studentReceiveSmsNotification;
    @SerializedName("a6")
    private final int studentActivateApp;
    @SerializedName("a7")
    private final String dateOfBirth;
    @SerializedName("a8")
    private final String studentSex;
    @SerializedName("a9")
    private final int medicalInformationIsUploaded;

    @SerializedName("b1")
    private final int isMonitor;

    @SerializedName("b2")
    private final String familyDoctorName;
    @SerializedName("b3")
    private final String familyDoctorPhoneNumber;
    @SerializedName("b4")
    private final String bloodGroup;
    @SerializedName("b5")
    private final String allergies;
    @SerializedName("b6")
    private final String specialNeeds;

    @SerializedName("b7")
    private final int guardianOneAppActivate;
    @SerializedName("b8")
    private final int guardianOneReceiveSmsNotification;
    @SerializedName("b9")
    private final String guardianOneFirstName;
    @SerializedName("c1")
    private final String guardianOneMiddleName;
    @SerializedName("c2")
    private final String guardianOneLastName;
    @SerializedName("c3")
    private final String guardianOneEmailAddress;
    @SerializedName("c4")
    private final String guardianOneLocalAddress;
    @SerializedName("c5")
    private final String guardianOnePhoneNumber;
    @SerializedName("c6")
    private final String guardianOneUserSubAccountType;
    @SerializedName("c7")
    private final int guardianOneHasImage;
    @SerializedName("c8")
    private final String guardianOneImageLink;
    @SerializedName("c9")
    private final String guardianOneDateOfBirth;
    @SerializedName("d1")
    private final String guardianOneSex;
    @SerializedName("d2")
    private final int guardianOneCanLeaveFeedback;

    @SerializedName("d3")
    private final int guardianTwoAppActivate;
    @SerializedName("d4")
    private final int guardianTwoReceiveSmsNotification;
    @SerializedName("d5")
    private final String guardianTwoFirstName;
    @SerializedName("d6")
    private final String guardianTwoMiddleName;
    @SerializedName("d7")
    private final String guardianTwoLastName;
    @SerializedName("d8")
    private final String guardianTwoEmailAddress;
    @SerializedName("d9")
    private final String guardianTwoLocalAddress;
    @SerializedName("e1")
    private final String guardianTwoPhoneNumber;
    @SerializedName("e2")
    private final String guardianTwoUserSubAccountType;
    @SerializedName("e3")
    private final int guardianTwoHasImage;
    @SerializedName("e4")
    private final String guardianTwoImageLink;
    @SerializedName("e5")
    private final String guardianTwoDateOfBirth;
    @SerializedName("e6")
    private final String guardianTwoSex;
    @SerializedName("e7")
    private final int guardianTwoCanLeaveFeedback;

    @SerializedName("e8")
    private final int guardianThreeAppActivate;
    @SerializedName("e9")
    private final int guardianThreeReceiveSmsNotification;
    @SerializedName("f1")
    private final String guardianThreeFirstName;
    @SerializedName("f2")
    private final String guardianThreeMiddleName;
    @SerializedName("f3")
    private final String guardianThreeLastName;
    @SerializedName("f4")
    private final String guardianThreeEmailAddress;
    @SerializedName("f5")
    private final String guardianThreeLocalAddress;
    @SerializedName("f6")
    private final String guardianThreePhoneNumber;
    @SerializedName("f7")
    private final String guardianThreeUserSubAccountType;
    @SerializedName("f8")
    private final int guardianThreeHasImage;
    @SerializedName("f9")
    private final String guardianThreeImageLink;
    @SerializedName("g1")
    private final String guardianThreeDateOfBirth;
    @SerializedName("g2")
    private final String guardianThreeSex;
    @SerializedName("g3")
    private final int guardianThreeCanLeaveFeedback;

    @SerializedName("g4")
    private final int guardianFourAppActivate;
    @SerializedName("g5")
    private final int guardianFourReceiveSmsNotification;
    @SerializedName("g6")
    private final String guardianFourFirstName;
    @SerializedName("g7")
    private final String guardianFourMiddleName;
    @SerializedName("g8")
    private final String guardianFourLastName;
    @SerializedName("g9")
    private final String guardianFourEmailAddress;
    @SerializedName("h1")
    private final String guardianFourLocalAddress;
    @SerializedName("h2")
    private final String guardianFourPhoneNumber;
    @SerializedName("h3")
    private final String guardianFourUserSubAccountType;
    @SerializedName("h4")
    private final int guardianFourHasImage;
    @SerializedName("h5")
    private final String guardianFourImageLink;
    @SerializedName("h6")
    private final String guardianFourDateOfBirth;
    @SerializedName("h7")
    private final String guardianFourSex;
    @SerializedName("h8")
    private final int guardianFourCanLeaveFeedback;

    @SerializedName("h9")
    private final int isDeleted;

    @SerializedName("i1")
    private final String createdByUserName;
    @SerializedName("i2")
    private final int createdByUserHasImage;
    @SerializedName("i3")
    private final String createdByUserImageLink;
    @SerializedName("i4")
    private final String createdByUserAbb;
    @SerializedName("i5")
    private final String createdByUserSubAccountType;
    @SerializedName("i6")
    private final String dateCreated;
    @SerializedName("i7")
    private final String dateModified;

    @SerializedName("i8")
    private final int hasGuardianOne;
    @SerializedName("i9")
    private final int hasGuardianTwo;
    @SerializedName("j1")
    private final int hasGuardianThree;
    @SerializedName("j2")
    private final int hasGuardianFour;

    @SerializedName("j3")
    private final String guardianOneAbb;
    @SerializedName("j4")
    private final String guardianTwoAbb;
    @SerializedName("j5")
    private final String guardianThreeAbb;
    @SerializedName("j6")
    private final String guardianFourAbb;

    @SerializedName("j7")
    private final int studentCanLeaveFeedback;
    @SerializedName("j8")
    private final int rollNumber;
    @SerializedName("j9")
    private final String skypeId;


    @SerializedName("k1")
    private final String guardianOneSkypeId;
    @SerializedName("k2")
    private final String guardianOneRelationship;

    @SerializedName("k3")
    private final String guardianTwoSkypeId;
    @SerializedName("k4")
    private final String guardianTwoRelationship;

    @SerializedName("k5")
    private final String guardianThreeSkypeId;
    @SerializedName("k6")
    private final String guardianThreeRelationship;

    @SerializedName("k7")
    private final String guardianFourSkypeId;
    @SerializedName("k8")
    private final String guardianFourRelationship;

    public IndividualStudentModel(int schoolClassId, String className, String classAbb,
                                  String classImageLink, int classHasImage, int schoolDivId,
                                  String divisionName, String divisionAbb, String divisionImageLink,
                                  int divisionHasImage, int schoolId, String schoolName, String schoolAbb,
                                  int schoolHasImage, String schoolImageLink, int courseId,
                                  String courseName, String courseAbb, int courseHasImage,
                                  String courseImageLink, int courseYearId, String courseYearName,
                                  String courseYearAbb, int courseYearHasImage, String courseYearImageLink,
                                  int studentId, String studentUserSubAccountType, String schoolStudentRegId,
                                  int locationTracking, int studentHasImage, String studentImageLink,
                                  String studentAbb, String studentFirstName, String studentMiddleName,
                                  String studentLastName, int isJunior, String studentEmailAddress,
                                  String studentPhoneNumber, String studentLocalAddress, int studentReceiveSmsNotification,
                                  int studentActivateApp, String dateOfBirth, String studentSex,
                                  int medicalInformationIsUploaded, int isMonitor, String familyDoctorName,
                                  String familyDoctorPhoneNumber, String bloodGroup, String allergies,
                                  String specialNeeds, int guardianOneAppActivate, int guardianOneReceiveSmsNotification,
                                  String guardianOneFirstName, String guardianOneMiddleName, String guardianOneLastName,
                                  String guardianOneEmailAddress, String guardianOneLocalAddress, String guardianOnePhoneNumber,
                                  String guardianOneUserSubAccountType, int guardianOneHasImage, String guardianOneImageLink,
                                  String guardianOneDateOfBirth, String guardianOneSex, int guardianOneCanLeaveFeedback,
                                  int guardianTwoAppActivate, int guardianTwoReceiveSmsNotification, String guardianTwoFirstName,
                                  String guardianTwoMiddleName, String guardianTwoLastName, String guardianTwoEmailAddress,
                                  String guardianTwoLocalAddress, String guardianTwoPhoneNumber, String guardianTwoUserSubAccountType,
                                  int guardianTwoHasImage, String guardianTwoImageLink, String guardianTwoDateOfBirth,
                                  String guardianTwoSex, int guardianTwoCanLeaveFeedback, int guardianThreeAppActivate,
                                  int guardianThreeReceiveSmsNotification, String guardianThreeFirstName, String guardianThreeMiddleName,
                                  String guardianThreeLastName, String guardianThreeEmailAddress, String guardianThreeLocalAddress,
                                  String guardianThreePhoneNumber, String guardianThreeUserSubAccountType, int guardianThreeHasImage,
                                  String guardianThreeImageLink, String guardianThreeDateOfBirth, String guardianThreeSex,
                                  int guardianThreeCanLeaveFeedback, int guardianFourAppActivate, int guardianFourReceiveSmsNotification,
                                  String guardianFourFirstName, String guardianFourMiddleName, String guardianFourLastName,
                                  String guardianFourEmailAddress, String guardianFourLocalAddress, String guardianFourPhoneNumber,
                                  String guardianFourUserSubAccountType, int guardianFourHasImage, String guardianFourImageLink,
                                  String guardianFourDateOfBirth, String guardianFourSex, int guardianFourCanLeaveFeedback,
                                  int isDeleted, String createdByUserName, int createdByUserHasImage, String createdByUserImageLink,
                                  String createdByUserAbb, String createdByUserSubAccountType, String dateCreated,
                                  String dateModified, int hasGuardianOne, int hasGuardianTwo, int hasGuardianThree,
                                  int hasGuardianFour, String guardianOneAbb, String guardianTwoAbb, String guardianThreeAbb,
                                  String guardianFourAbb, int studentCanLeaveFeedback, int rollNumber, String skypeId,
                                  String guardianOneSkypeId, String guardianOneRelationship, String guardianTwoSkypeId,
                                  String guardianTwoRelationship, String guardianThreeSkypeId, String guardianThreeRelationship,
                                  String guardianFourSkypeId, String guardianFourRelationship) {
        this.schoolClassId = schoolClassId;
        this.className = className;
        this.classAbb = classAbb;
        this.classImageLink = classImageLink;
        this.classHasImage = classHasImage;
        this.schoolDivId = schoolDivId;
        this.divisionName = divisionName;
        this.divisionAbb = divisionAbb;
        this.divisionImageLink = divisionImageLink;
        this.divisionHasImage = divisionHasImage;
        this.schoolId = schoolId;
        this.schoolName = schoolName;
        this.schoolAbb = schoolAbb;
        this.schoolHasImage = schoolHasImage;
        this.schoolImageLink = schoolImageLink;
        this.courseId = courseId;
        this.courseName = courseName;
        this.courseAbb = courseAbb;
        this.courseHasImage = courseHasImage;
        this.courseImageLink = courseImageLink;
        this.courseYearId = courseYearId;
        this.courseYearName = courseYearName;
        this.courseYearAbb = courseYearAbb;
        this.courseYearHasImage = courseYearHasImage;
        this.courseYearImageLink = courseYearImageLink;
        this.studentId = studentId;
        this.studentUserSubAccountType = studentUserSubAccountType;
        this.schoolStudentRegId = schoolStudentRegId;
        this.locationTracking = locationTracking;
        this.studentHasImage = studentHasImage;
        this.studentImageLink = studentImageLink;
        this.studentAbb = studentAbb;
        this.studentFirstName = studentFirstName;
        this.studentMiddleName = studentMiddleName;
        this.studentLastName = studentLastName;
        this.isJunior = isJunior;
        this.studentEmailAddress = studentEmailAddress;
        this.studentPhoneNumber = studentPhoneNumber;
        this.studentLocalAddress = studentLocalAddress;
        this.studentReceiveSmsNotification = studentReceiveSmsNotification;
        this.studentActivateApp = studentActivateApp;
        this.dateOfBirth = dateOfBirth;
        this.studentSex = studentSex;
        this.medicalInformationIsUploaded = medicalInformationIsUploaded;
        this.isMonitor = isMonitor;
        this.familyDoctorName = familyDoctorName;
        this.familyDoctorPhoneNumber = familyDoctorPhoneNumber;
        this.bloodGroup = bloodGroup;
        this.allergies = allergies;
        this.specialNeeds = specialNeeds;
        this.guardianOneAppActivate = guardianOneAppActivate;
        this.guardianOneReceiveSmsNotification = guardianOneReceiveSmsNotification;
        this.guardianOneFirstName = guardianOneFirstName;
        this.guardianOneMiddleName = guardianOneMiddleName;
        this.guardianOneLastName = guardianOneLastName;
        this.guardianOneEmailAddress = guardianOneEmailAddress;
        this.guardianOneLocalAddress = guardianOneLocalAddress;
        this.guardianOnePhoneNumber = guardianOnePhoneNumber;
        this.guardianOneUserSubAccountType = guardianOneUserSubAccountType;
        this.guardianOneHasImage = guardianOneHasImage;
        this.guardianOneImageLink = guardianOneImageLink;
        this.guardianOneDateOfBirth = guardianOneDateOfBirth;
        this.guardianOneSex = guardianOneSex;
        this.guardianOneCanLeaveFeedback = guardianOneCanLeaveFeedback;
        this.guardianTwoAppActivate = guardianTwoAppActivate;
        this.guardianTwoReceiveSmsNotification = guardianTwoReceiveSmsNotification;
        this.guardianTwoFirstName = guardianTwoFirstName;
        this.guardianTwoMiddleName = guardianTwoMiddleName;
        this.guardianTwoLastName = guardianTwoLastName;
        this.guardianTwoEmailAddress = guardianTwoEmailAddress;
        this.guardianTwoLocalAddress = guardianTwoLocalAddress;
        this.guardianTwoPhoneNumber = guardianTwoPhoneNumber;
        this.guardianTwoUserSubAccountType = guardianTwoUserSubAccountType;
        this.guardianTwoHasImage = guardianTwoHasImage;
        this.guardianTwoImageLink = guardianTwoImageLink;
        this.guardianTwoDateOfBirth = guardianTwoDateOfBirth;
        this.guardianTwoSex = guardianTwoSex;
        this.guardianTwoCanLeaveFeedback = guardianTwoCanLeaveFeedback;
        this.guardianThreeAppActivate = guardianThreeAppActivate;
        this.guardianThreeReceiveSmsNotification = guardianThreeReceiveSmsNotification;
        this.guardianThreeFirstName = guardianThreeFirstName;
        this.guardianThreeMiddleName = guardianThreeMiddleName;
        this.guardianThreeLastName = guardianThreeLastName;
        this.guardianThreeEmailAddress = guardianThreeEmailAddress;
        this.guardianThreeLocalAddress = guardianThreeLocalAddress;
        this.guardianThreePhoneNumber = guardianThreePhoneNumber;
        this.guardianThreeUserSubAccountType = guardianThreeUserSubAccountType;
        this.guardianThreeHasImage = guardianThreeHasImage;
        this.guardianThreeImageLink = guardianThreeImageLink;
        this.guardianThreeDateOfBirth = guardianThreeDateOfBirth;
        this.guardianThreeSex = guardianThreeSex;
        this.guardianThreeCanLeaveFeedback = guardianThreeCanLeaveFeedback;
        this.guardianFourAppActivate = guardianFourAppActivate;
        this.guardianFourReceiveSmsNotification = guardianFourReceiveSmsNotification;
        this.guardianFourFirstName = guardianFourFirstName;
        this.guardianFourMiddleName = guardianFourMiddleName;
        this.guardianFourLastName = guardianFourLastName;
        this.guardianFourEmailAddress = guardianFourEmailAddress;
        this.guardianFourLocalAddress = guardianFourLocalAddress;
        this.guardianFourPhoneNumber = guardianFourPhoneNumber;
        this.guardianFourUserSubAccountType = guardianFourUserSubAccountType;
        this.guardianFourHasImage = guardianFourHasImage;
        this.guardianFourImageLink = guardianFourImageLink;
        this.guardianFourDateOfBirth = guardianFourDateOfBirth;
        this.guardianFourSex = guardianFourSex;
        this.guardianFourCanLeaveFeedback = guardianFourCanLeaveFeedback;
        this.isDeleted = isDeleted;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.hasGuardianOne = hasGuardianOne;
        this.hasGuardianTwo = hasGuardianTwo;
        this.hasGuardianThree = hasGuardianThree;
        this.hasGuardianFour = hasGuardianFour;
        this.guardianOneAbb = guardianOneAbb;
        this.guardianTwoAbb = guardianTwoAbb;
        this.guardianThreeAbb = guardianThreeAbb;
        this.guardianFourAbb = guardianFourAbb;
        this.studentCanLeaveFeedback = studentCanLeaveFeedback;
        this.rollNumber = rollNumber;
        this.skypeId = skypeId;
        this.guardianOneSkypeId = guardianOneSkypeId;
        this.guardianOneRelationship = guardianOneRelationship;
        this.guardianTwoSkypeId = guardianTwoSkypeId;
        this.guardianTwoRelationship = guardianTwoRelationship;
        this.guardianThreeSkypeId = guardianThreeSkypeId;
        this.guardianThreeRelationship = guardianThreeRelationship;
        this.guardianFourSkypeId = guardianFourSkypeId;
        this.guardianFourRelationship = guardianFourRelationship;
    }

    public int getSchoolClassId() {
        return schoolClassId;
    }

    public String getClassName() {
        return className;
    }

    public String getClassAbb() {
        return classAbb;
    }

    public String getClassImageLink() {
        return classImageLink;
    }

    public int getClassHasImage() {
        return classHasImage;
    }

    public int getSchoolDivId() {
        return schoolDivId;
    }

    public String getDivisionName() {
        return divisionName;
    }

    public String getDivisionAbb() {
        return divisionAbb;
    }

    public String getDivisionImageLink() {
        return divisionImageLink;
    }

    public int getDivisionHasImage() {
        return divisionHasImage;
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

    public int getCourseId() {
        return courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public String getCourseAbb() {
        return courseAbb;
    }

    public int getCourseHasImage() {
        return courseHasImage;
    }

    public String getCourseImageLink() {
        return courseImageLink;
    }

    public int getCourseYearId() {
        return courseYearId;
    }

    public String getCourseYearName() {
        return courseYearName;
    }

    public String getCourseYearAbb() {
        return courseYearAbb;
    }

    public int getCourseYearHasImage() {
        return courseYearHasImage;
    }

    public String getCourseYearImageLink() {
        return courseYearImageLink;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public String getSchoolStudentRegId() {
        return schoolStudentRegId;
    }

    public int getLocationTracking() {
        return locationTracking;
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

    public String getStudentFirstName() {
        return studentFirstName;
    }

    public String getStudentMiddleName() {
        return studentMiddleName;
    }

    public String getStudentLastName() {
        return studentLastName;
    }

    public int getIsJunior() {
        return isJunior;
    }

    public String getStudentEmailAddress() {
        return studentEmailAddress;
    }

    public String getStudentPhoneNumber() {
        return studentPhoneNumber;
    }

    public String getStudentLocalAddress() {
        return studentLocalAddress;
    }

    public int getStudentReceiveSmsNotification() {
        return studentReceiveSmsNotification;
    }

    public int getStudentActivateApp() {
        return studentActivateApp;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public String getStudentSex() {
        return studentSex;
    }

    public int getMedicalInformationIsUploaded() {
        return medicalInformationIsUploaded;
    }

    public int getIsMonitor() {
        return isMonitor;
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

    public int getGuardianOneAppActivate() {
        return guardianOneAppActivate;
    }

    public int getGuardianOneReceiveSmsNotification() {
        return guardianOneReceiveSmsNotification;
    }

    public String getGuardianOneFirstName() {
        return guardianOneFirstName;
    }

    public String getGuardianOneMiddleName() {
        return guardianOneMiddleName;
    }

    public String getGuardianOneLastName() {
        return guardianOneLastName;
    }

    public String getGuardianOneEmailAddress() {
        return guardianOneEmailAddress;
    }

    public String getGuardianOneLocalAddress() {
        return guardianOneLocalAddress;
    }

    public String getGuardianOnePhoneNumber() {
        return guardianOnePhoneNumber;
    }

    public String getGuardianOneUserSubAccountType() {
        return guardianOneUserSubAccountType;
    }

    public int getGuardianOneHasImage() {
        return guardianOneHasImage;
    }

    public String getGuardianOneImageLink() {
        return guardianOneImageLink;
    }

    public String getGuardianOneDateOfBirth() {
        return guardianOneDateOfBirth;
    }

    public String getGuardianOneSex() {
        return guardianOneSex;
    }

    public int getGuardianOneCanLeaveFeedback() {
        return guardianOneCanLeaveFeedback;
    }

    public int getGuardianTwoAppActivate() {
        return guardianTwoAppActivate;
    }

    public int getGuardianTwoReceiveSmsNotification() {
        return guardianTwoReceiveSmsNotification;
    }

    public String getGuardianTwoFirstName() {
        return guardianTwoFirstName;
    }

    public String getGuardianTwoMiddleName() {
        return guardianTwoMiddleName;
    }

    public String getGuardianTwoLastName() {
        return guardianTwoLastName;
    }

    public String getGuardianTwoEmailAddress() {
        return guardianTwoEmailAddress;
    }

    public String getGuardianTwoLocalAddress() {
        return guardianTwoLocalAddress;
    }

    public String getGuardianTwoPhoneNumber() {
        return guardianTwoPhoneNumber;
    }

    public String getGuardianTwoUserSubAccountType() {
        return guardianTwoUserSubAccountType;
    }

    public int getGuardianTwoHasImage() {
        return guardianTwoHasImage;
    }

    public String getGuardianTwoImageLink() {
        return guardianTwoImageLink;
    }

    public String getGuardianTwoDateOfBirth() {
        return guardianTwoDateOfBirth;
    }

    public String getGuardianTwoSex() {
        return guardianTwoSex;
    }

    public int getGuardianTwoCanLeaveFeedback() {
        return guardianTwoCanLeaveFeedback;
    }

    public int getGuardianThreeAppActivate() {
        return guardianThreeAppActivate;
    }

    public int getGuardianThreeReceiveSmsNotification() {
        return guardianThreeReceiveSmsNotification;
    }

    public String getGuardianThreeFirstName() {
        return guardianThreeFirstName;
    }

    public String getGuardianThreeMiddleName() {
        return guardianThreeMiddleName;
    }

    public String getGuardianThreeLastName() {
        return guardianThreeLastName;
    }

    public String getGuardianThreeEmailAddress() {
        return guardianThreeEmailAddress;
    }

    public String getGuardianThreeLocalAddress() {
        return guardianThreeLocalAddress;
    }

    public String getGuardianThreePhoneNumber() {
        return guardianThreePhoneNumber;
    }

    public String getGuardianThreeUserSubAccountType() {
        return guardianThreeUserSubAccountType;
    }

    public int getGuardianThreeHasImage() {
        return guardianThreeHasImage;
    }

    public String getGuardianThreeImageLink() {
        return guardianThreeImageLink;
    }

    public String getGuardianThreeDateOfBirth() {
        return guardianThreeDateOfBirth;
    }

    public String getGuardianThreeSex() {
        return guardianThreeSex;
    }

    public int getGuardianThreeCanLeaveFeedback() {
        return guardianThreeCanLeaveFeedback;
    }

    public int getGuardianFourAppActivate() {
        return guardianFourAppActivate;
    }

    public int getGuardianFourReceiveSmsNotification() {
        return guardianFourReceiveSmsNotification;
    }

    public String getGuardianFourFirstName() {
        return guardianFourFirstName;
    }

    public String getGuardianFourMiddleName() {
        return guardianFourMiddleName;
    }

    public String getGuardianFourLastName() {
        return guardianFourLastName;
    }

    public String getGuardianFourEmailAddress() {
        return guardianFourEmailAddress;
    }

    public String getGuardianFourLocalAddress() {
        return guardianFourLocalAddress;
    }

    public String getGuardianFourPhoneNumber() {
        return guardianFourPhoneNumber;
    }

    public String getGuardianFourUserSubAccountType() {
        return guardianFourUserSubAccountType;
    }

    public int getGuardianFourHasImage() {
        return guardianFourHasImage;
    }

    public String getGuardianFourImageLink() {
        return guardianFourImageLink;
    }

    public String getGuardianFourDateOfBirth() {
        return guardianFourDateOfBirth;
    }

    public String getGuardianFourSex() {
        return guardianFourSex;
    }

    public int getGuardianFourCanLeaveFeedback() {
        return guardianFourCanLeaveFeedback;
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

    public int getHasGuardianOne() {
        return hasGuardianOne;
    }

    public int getHasGuardianTwo() {
        return hasGuardianTwo;
    }

    public int getHasGuardianThree() {
        return hasGuardianThree;
    }

    public int getHasGuardianFour() {
        return hasGuardianFour;
    }

    public String getGuardianOneAbb() {
        return guardianOneAbb;
    }

    public String getGuardianTwoAbb() {
        return guardianTwoAbb;
    }

    public String getGuardianThreeAbb() {
        return guardianThreeAbb;
    }

    public String getGuardianFourAbb() {
        return guardianFourAbb;
    }

    public int getStudentCanLeaveFeedback() {
        return studentCanLeaveFeedback;
    }

    public int getRollNumber() {
        return rollNumber;
    }

    public String getSkypeId() {
        return skypeId;
    }

    public String getGuardianOneSkypeId() {
        return guardianOneSkypeId;
    }

    public String getGuardianOneRelationship() {
        return guardianOneRelationship;
    }

    public String getGuardianTwoSkypeId() {
        return guardianTwoSkypeId;
    }

    public String getGuardianTwoRelationship() {
        return guardianTwoRelationship;
    }

    public String getGuardianThreeSkypeId() {
        return guardianThreeSkypeId;
    }

    public String getGuardianThreeRelationship() {
        return guardianThreeRelationship;
    }

    public String getGuardianFourSkypeId() {
        return guardianFourSkypeId;
    }

    public String getGuardianFourRelationship() {
        return guardianFourRelationship;
    }
}
