package in.thinktek.aayaa.model.individual.medicalEmergency;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualEmployeeMedicalEmergencyModel {
    @SerializedName("1")
    private final String employeePhoneNumber;
    @SerializedName("2")
    private final String employeeDateOfBirth;
    @SerializedName("3")
    private final String employeeLocalAddress;
    @SerializedName("4")
    private final String employeeFamilyDoctorName;
    @SerializedName("5")
    private final String employeeFamilyDoctorPhoneNumber;
    @SerializedName("6")
    private final String employeeBloodGroup;
    @SerializedName("7")
    private final String employeeAllergies;
    @SerializedName("8")
    private final String employeeSpecialNeeds;
    @SerializedName("9")
    private final String employeeEmergencyContactName;
    @SerializedName("a")
    private final String employeeEmergencyContactPhoneNumber;
    @SerializedName("b")
    private final String schoolDoctorName;
    @SerializedName("c")
    private final String schoolDoctorPhoneNumber;
    @SerializedName("d")
    private final String employeeEmailAddress;

    public IndividualEmployeeMedicalEmergencyModel(String employeePhoneNumber, String employeeDateOfBirth,
                                                   String employeeLocalAddress, String employeeFamilyDoctorName,
                                                   String employeeFamilyDoctorPhoneNumber, String employeeBloodGroup,
                                                   String employeeAllergies, String employeeSpecialNeeds,
                                                   String employeeEmergencyContactName, String employeeEmergencyContactPhoneNumber,
                                                   String schoolDoctorName, String schoolDoctorPhoneNumber,
                                                   String employeeEmailAddress) {
        this.employeePhoneNumber = employeePhoneNumber;
        this.employeeDateOfBirth = employeeDateOfBirth;
        this.employeeLocalAddress = employeeLocalAddress;
        this.employeeFamilyDoctorName = employeeFamilyDoctorName;
        this.employeeFamilyDoctorPhoneNumber = employeeFamilyDoctorPhoneNumber;
        this.employeeBloodGroup = employeeBloodGroup;
        this.employeeAllergies = employeeAllergies;
        this.employeeSpecialNeeds = employeeSpecialNeeds;
        this.employeeEmergencyContactName = employeeEmergencyContactName;
        this.employeeEmergencyContactPhoneNumber = employeeEmergencyContactPhoneNumber;
        this.schoolDoctorName = schoolDoctorName;
        this.schoolDoctorPhoneNumber = schoolDoctorPhoneNumber;
        this.employeeEmailAddress = employeeEmailAddress;
    }

    public String getEmployeePhoneNumber() {
        return employeePhoneNumber;
    }

    public String getEmployeeDateOfBirth() {
        return employeeDateOfBirth;
    }

    public String getEmployeeLocalAddress() {
        return employeeLocalAddress;
    }

    public String getEmployeeFamilyDoctorName() {
        return employeeFamilyDoctorName;
    }

    public String getEmployeeFamilyDoctorPhoneNumber() {
        return employeeFamilyDoctorPhoneNumber;
    }

    public String getEmployeeBloodGroup() {
        return employeeBloodGroup;
    }

    public String getEmployeeAllergies() {
        return employeeAllergies;
    }

    public String getEmployeeSpecialNeeds() {
        return employeeSpecialNeeds;
    }

    public String getEmployeeEmergencyContactName() {
        return employeeEmergencyContactName;
    }

    public String getEmployeeEmergencyContactPhoneNumber() {
        return employeeEmergencyContactPhoneNumber;
    }

    public String getSchoolDoctorName() {
        return schoolDoctorName;
    }

    public String getSchoolDoctorPhoneNumber() {
        return schoolDoctorPhoneNumber;
    }

    public String getEmployeeEmailAddress() {
        return employeeEmailAddress;
    }
}
