package in.thinktek.aayaa.model.individual.medicalEmergency;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualStudentMedicalEmergencyModel {
    @SerializedName("1")
    private final String studentLocalAddress;
    @SerializedName("2")
    private final String studentPhoneNumber;
    @SerializedName("3")
    private final String studentEmailId;
    @SerializedName("4")
    private final String studentDateOfBirth;
    @SerializedName("5")
    private final String studentBloodGroup;
    @SerializedName("6")
    private final String studentAllergies;
    @SerializedName("7")
    private final String studentSpecialRequirement;
    @SerializedName("8")
    private final String studentFamilyDoctorName;
    @SerializedName("9")
    private final String studentFamilyDoctorPhoneNumber;
    @SerializedName("a")
    private final String studentSchoolDoctorName;
    @SerializedName("b")
    private final String studentSchoolDoctorPhoneNumber;

    @SerializedName("c")
    private final String studentClassName;
    @SerializedName("d")
    private final String studentDivName;
    @SerializedName("e")
    private final int studentNumberOfGuardians;
    @SerializedName("f")
    private final int guardianOneId;
    @SerializedName("g")
    private final int guardianTwoId;
    @SerializedName("h")
    private final int guardianThreeId;
    @SerializedName("i")
    private final int guardianFourId;

    @SerializedName("j")
    private final int guardianOneUserPrimeId;
    @SerializedName("k")
    private final int guardianTwoUserPrimeId;
    @SerializedName("l")
    private final int guardianThreeUserPrimeId;
    @SerializedName("m")
    private final int guardianFourUserPrimeId;

    @SerializedName("n")
    private final String guardianOneUserSubAccountType;
    @SerializedName("o")
    private final String guardianTwoUserSubAccountType;
    @SerializedName("p")
    private final String guardianThreeUserSubAccountType;
    @SerializedName("q")
    private final String guardianFourUserSubAccountType;

    @SerializedName("r")
    private final String guardianOneEmail;
    @SerializedName("s")
    private final String guardianTwoEmail;
    @SerializedName("t")
    private final String guardianThreeEmail;
    @SerializedName("u")
    private final String guardianFourEmail;

    @SerializedName("v")
    private final int guardianOneUserOnline;
    @SerializedName("w")
    private final int guardianTwoUserOnline;
    @SerializedName("x")
    private final int guardianThreeUserOnline;
    @SerializedName("y")
    private final int guardianFourUserOnline;

    @SerializedName("z")
    private final String guardianOneUserLastSeen;
    @SerializedName("a1")
    private final String guardianTwoUserLastSeen;
    @SerializedName("a2")
    private final String guardianThreeUserLastSeen;
    @SerializedName("a3")
    private final String guardianFourUserLastSeen;

    @SerializedName("a4")
    private final String guardianOneName;
    @SerializedName("a5")
    private final int guardianOneHasImage;
    @SerializedName("a6")
    private final String guardianOneImageLink;
    @SerializedName("a7")
    private final String guardianOnePhoneNumber;
    @SerializedName("a8")
    private final String guardianOneAbb;

    @SerializedName("a9")
    private final String guardianTwoName;
    @SerializedName("b1")
    private final int guardianTwoHasImage;
    @SerializedName("b2")
    private final String guardianTwoImageLink;
    @SerializedName("b3")
    private final String guardianTwoPhoneNumber;
    @SerializedName("b4")
    private final String guardianTwoAbb;

    @SerializedName("b5")
    private final String guardianThreeName;
    @SerializedName("b6")
    private final int guardianThreeHasImage;
    @SerializedName("b7")
    private final String guardianThreeImageLink;
    @SerializedName("b8")
    private final String guardianThreePhoneNumber;
    @SerializedName("b9")
    private final String guardianThreeAbb;

    @SerializedName("c1")
    private final String guardianFourName;
    @SerializedName("c2")
    private final int guardianFourHasImage;
    @SerializedName("c3")
    private final String guardianFourImageLink;
    @SerializedName("c4")
    private final String guardianFourPhoneNumber;
    @SerializedName("c5")
    private final String guardianFourAbb;

    public IndividualStudentMedicalEmergencyModel(String studentLocalAddress, String studentPhoneNumber, String studentEmailId,
                                                  String studentDateOfBirth, String studentBloodGroup, String studentAllergies,
                                                  String studentSpecialRequirement, String studentFamilyDoctorName,
                                                  String studentFamilyDoctorPhoneNumber, String studentSchoolDoctorName,
                                                  String studentSchoolDoctorPhoneNumber, String studentClassName,
                                                  String studentDivName, int studentNumberOfGuardians, int guardianOneId,
                                                  int guardianTwoId, int guardianThreeId, int guardianFourId, int guardianOneUserPrimeId,
                                                  int guardianTwoUserPrimeId, int guardianThreeUserPrimeId, int guardianFourUserPrimeId,
                                                  String guardianOneUserSubAccountType, String guardianTwoUserSubAccountType,
                                                  String guardianThreeUserSubAccountType, String guardianFourUserSubAccountType,
                                                  String guardianOneEmail, String guardianTwoEmail, String guardianThreeEmail,
                                                  String guardianFourEmail, int guardianOneUserOnline, int guardianTwoUserOnline,
                                                  int guardianThreeUserOnline, int guardianFourUserOnline, String guardianOneUserLastSeen,
                                                  String guardianTwoUserLastSeen, String guardianThreeUserLastSeen,
                                                  String guardianFourUserLastSeen, String guardianOneName, int guardianOneHasImage,
                                                  String guardianOneImageLink, String guardianOnePhoneNumber, String guardianOneAbb,
                                                  String guardianTwoName, int guardianTwoHasImage, String guardianTwoImageLink,
                                                  String guardianTwoPhoneNumber, String guardianTwoAbb, String guardianThreeName,
                                                  int guardianThreeHasImage, String guardianThreeImageLink, String guardianThreePhoneNumber,
                                                  String guardianThreeAbb, String guardianFourName, int guardianFourHasImage,
                                                  String guardianFourImageLink, String guardianFourPhoneNumber,
                                                  String guardianFourAbb) {
        this.studentLocalAddress = studentLocalAddress;
        this.studentPhoneNumber = studentPhoneNumber;
        this.studentEmailId = studentEmailId;
        this.studentDateOfBirth = studentDateOfBirth;
        this.studentBloodGroup = studentBloodGroup;
        this.studentAllergies = studentAllergies;
        this.studentSpecialRequirement = studentSpecialRequirement;
        this.studentFamilyDoctorName = studentFamilyDoctorName;
        this.studentFamilyDoctorPhoneNumber = studentFamilyDoctorPhoneNumber;
        this.studentSchoolDoctorName = studentSchoolDoctorName;
        this.studentSchoolDoctorPhoneNumber = studentSchoolDoctorPhoneNumber;
        this.studentClassName = studentClassName;
        this.studentDivName = studentDivName;
        this.studentNumberOfGuardians = studentNumberOfGuardians;
        this.guardianOneId = guardianOneId;
        this.guardianTwoId = guardianTwoId;
        this.guardianThreeId = guardianThreeId;
        this.guardianFourId = guardianFourId;
        this.guardianOneUserPrimeId = guardianOneUserPrimeId;
        this.guardianTwoUserPrimeId = guardianTwoUserPrimeId;
        this.guardianThreeUserPrimeId = guardianThreeUserPrimeId;
        this.guardianFourUserPrimeId = guardianFourUserPrimeId;
        this.guardianOneUserSubAccountType = guardianOneUserSubAccountType;
        this.guardianTwoUserSubAccountType = guardianTwoUserSubAccountType;
        this.guardianThreeUserSubAccountType = guardianThreeUserSubAccountType;
        this.guardianFourUserSubAccountType = guardianFourUserSubAccountType;
        this.guardianOneEmail = guardianOneEmail;
        this.guardianTwoEmail = guardianTwoEmail;
        this.guardianThreeEmail = guardianThreeEmail;
        this.guardianFourEmail = guardianFourEmail;
        this.guardianOneUserOnline = guardianOneUserOnline;
        this.guardianTwoUserOnline = guardianTwoUserOnline;
        this.guardianThreeUserOnline = guardianThreeUserOnline;
        this.guardianFourUserOnline = guardianFourUserOnline;
        this.guardianOneUserLastSeen = guardianOneUserLastSeen;
        this.guardianTwoUserLastSeen = guardianTwoUserLastSeen;
        this.guardianThreeUserLastSeen = guardianThreeUserLastSeen;
        this.guardianFourUserLastSeen = guardianFourUserLastSeen;
        this.guardianOneName = guardianOneName;
        this.guardianOneHasImage = guardianOneHasImage;
        this.guardianOneImageLink = guardianOneImageLink;
        this.guardianOnePhoneNumber = guardianOnePhoneNumber;
        this.guardianOneAbb = guardianOneAbb;
        this.guardianTwoName = guardianTwoName;
        this.guardianTwoHasImage = guardianTwoHasImage;
        this.guardianTwoImageLink = guardianTwoImageLink;
        this.guardianTwoPhoneNumber = guardianTwoPhoneNumber;
        this.guardianTwoAbb = guardianTwoAbb;
        this.guardianThreeName = guardianThreeName;
        this.guardianThreeHasImage = guardianThreeHasImage;
        this.guardianThreeImageLink = guardianThreeImageLink;
        this.guardianThreePhoneNumber = guardianThreePhoneNumber;
        this.guardianThreeAbb = guardianThreeAbb;
        this.guardianFourName = guardianFourName;
        this.guardianFourHasImage = guardianFourHasImage;
        this.guardianFourImageLink = guardianFourImageLink;
        this.guardianFourPhoneNumber = guardianFourPhoneNumber;
        this.guardianFourAbb = guardianFourAbb;
    }

    public String getStudentLocalAddress() {
        return studentLocalAddress;
    }

    public String getStudentPhoneNumber() {
        return studentPhoneNumber;
    }

    public String getStudentEmailId() {
        return studentEmailId;
    }

    public String getStudentDateOfBirth() {
        return studentDateOfBirth;
    }

    public String getStudentBloodGroup() {
        return studentBloodGroup;
    }

    public String getStudentAllergies() {
        return studentAllergies;
    }

    public String getStudentSpecialRequirement() {
        return studentSpecialRequirement;
    }

    public String getStudentFamilyDoctorName() {
        return studentFamilyDoctorName;
    }

    public String getStudentFamilyDoctorPhoneNumber() {
        return studentFamilyDoctorPhoneNumber;
    }

    public String getStudentSchoolDoctorName() {
        return studentSchoolDoctorName;
    }

    public String getStudentSchoolDoctorPhoneNumber() {
        return studentSchoolDoctorPhoneNumber;
    }

    public String getStudentClassName() {
        return studentClassName;
    }

    public String getStudentDivName() {
        return studentDivName;
    }

    public int getStudentNumberOfGuardians() {
        return studentNumberOfGuardians;
    }

    public int getGuardianOneId() {
        return guardianOneId;
    }

    public int getGuardianTwoId() {
        return guardianTwoId;
    }

    public int getGuardianThreeId() {
        return guardianThreeId;
    }

    public int getGuardianFourId() {
        return guardianFourId;
    }

    public int getGuardianOneUserPrimeId() {
        return guardianOneUserPrimeId;
    }

    public int getGuardianTwoUserPrimeId() {
        return guardianTwoUserPrimeId;
    }

    public int getGuardianThreeUserPrimeId() {
        return guardianThreeUserPrimeId;
    }

    public int getGuardianFourUserPrimeId() {
        return guardianFourUserPrimeId;
    }

    public String getGuardianOneUserSubAccountType() {
        return guardianOneUserSubAccountType;
    }

    public String getGuardianTwoUserSubAccountType() {
        return guardianTwoUserSubAccountType;
    }

    public String getGuardianThreeUserSubAccountType() {
        return guardianThreeUserSubAccountType;
    }

    public String getGuardianFourUserSubAccountType() {
        return guardianFourUserSubAccountType;
    }

    public String getGuardianOneEmail() {
        return guardianOneEmail;
    }

    public String getGuardianTwoEmail() {
        return guardianTwoEmail;
    }

    public String getGuardianThreeEmail() {
        return guardianThreeEmail;
    }

    public String getGuardianFourEmail() {
        return guardianFourEmail;
    }

    public int getGuardianOneUserOnline() {
        return guardianOneUserOnline;
    }

    public int getGuardianTwoUserOnline() {
        return guardianTwoUserOnline;
    }

    public int getGuardianThreeUserOnline() {
        return guardianThreeUserOnline;
    }

    public int getGuardianFourUserOnline() {
        return guardianFourUserOnline;
    }

    public String getGuardianOneUserLastSeen() {
        return guardianOneUserLastSeen;
    }

    public String getGuardianTwoUserLastSeen() {
        return guardianTwoUserLastSeen;
    }

    public String getGuardianThreeUserLastSeen() {
        return guardianThreeUserLastSeen;
    }

    public String getGuardianFourUserLastSeen() {
        return guardianFourUserLastSeen;
    }

    public String getGuardianOneName() {
        return guardianOneName;
    }

    public int getGuardianOneHasImage() {
        return guardianOneHasImage;
    }

    public String getGuardianOneImageLink() {
        return guardianOneImageLink;
    }

    public String getGuardianOnePhoneNumber() {
        return guardianOnePhoneNumber;
    }

    public String getGuardianOneAbb() {
        return guardianOneAbb;
    }

    public String getGuardianTwoName() {
        return guardianTwoName;
    }

    public int getGuardianTwoHasImage() {
        return guardianTwoHasImage;
    }

    public String getGuardianTwoImageLink() {
        return guardianTwoImageLink;
    }

    public String getGuardianTwoPhoneNumber() {
        return guardianTwoPhoneNumber;
    }

    public String getGuardianTwoAbb() {
        return guardianTwoAbb;
    }

    public String getGuardianThreeName() {
        return guardianThreeName;
    }

    public int getGuardianThreeHasImage() {
        return guardianThreeHasImage;
    }

    public String getGuardianThreeImageLink() {
        return guardianThreeImageLink;
    }

    public String getGuardianThreePhoneNumber() {
        return guardianThreePhoneNumber;
    }

    public String getGuardianThreeAbb() {
        return guardianThreeAbb;
    }

    public String getGuardianFourName() {
        return guardianFourName;
    }

    public int getGuardianFourHasImage() {
        return guardianFourHasImage;
    }

    public String getGuardianFourImageLink() {
        return guardianFourImageLink;
    }

    public String getGuardianFourPhoneNumber() {
        return guardianFourPhoneNumber;
    }

    public String getGuardianFourAbb() {
        return guardianFourAbb;
    }
}
