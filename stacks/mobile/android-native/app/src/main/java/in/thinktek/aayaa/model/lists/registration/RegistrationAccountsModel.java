package in.thinktek.aayaa.model.lists.registration;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class RegistrationAccountsModel {
    @SerializedName("student")
    private final RegistrationAccountStudent registrationAccountStudent;
    @SerializedName("teacher")
    private final RegistrationAccountTeacher registrationAccountTeacher;
    @SerializedName("guardian")
    private final RegistrationAccountGuardian registrationAccountGuardian;
    @SerializedName("staff")
    private final RegistrationAccountStaff registrationAccountStaff;
    @SerializedName("principal")
    private final RegistrationAccountPrincipal registrationAccountPrincipal;
    @SerializedName("ex_student")
    private final RegistrationAccountExStudent registrationAccountExStudent;
    @SerializedName("school_admin")
    private final RegistrationAccountSchoolAdmin registrationAccountSchoolAdmin;
    @SerializedName("trustee")
    private final RegistrationAccountTrustee registrationAccountTrustee;
    @SerializedName("main")
    private final RegistrationAccountMain registrationAccountMain;
    @SerializedName("guest")
    private final RegistrationAccountGuest registrationAccountGuest;

    public RegistrationAccountsModel(RegistrationAccountStudent student,
                                     RegistrationAccountTeacher teacher,
                                     RegistrationAccountGuardian guardian,
                                     RegistrationAccountStaff staff,
                                     RegistrationAccountPrincipal principal,
                                     RegistrationAccountExStudent ex_student,
                                     RegistrationAccountSchoolAdmin school_admin,
                                     RegistrationAccountTrustee trustee,
                                     RegistrationAccountMain main,
                                     RegistrationAccountGuest guest) {
        registrationAccountStudent = student;
        registrationAccountTeacher = teacher;
        registrationAccountGuardian = guardian;
        registrationAccountStaff = staff;
        registrationAccountPrincipal = principal;
        registrationAccountExStudent = ex_student;
        registrationAccountSchoolAdmin = school_admin;
        registrationAccountTrustee = trustee;
        registrationAccountMain = main;
        registrationAccountGuest = guest;
    }

    public RegistrationAccountStudent getRegistrationAccountStudent() {
        return registrationAccountStudent;
    }

    public RegistrationAccountTeacher getRegistrationAccountTeacher() {
        return registrationAccountTeacher;
    }

    public RegistrationAccountGuardian getRegistrationAccountGuardian() {
        return registrationAccountGuardian;
    }

    public RegistrationAccountStaff getRegistrationAccountStaff() {
        return registrationAccountStaff;
    }

    public RegistrationAccountPrincipal getRegistrationAccountPrincipal() {
        return registrationAccountPrincipal;
    }

    public RegistrationAccountExStudent getRegistrationAccountExStudent() {
        return registrationAccountExStudent;
    }

    public RegistrationAccountSchoolAdmin getRegistrationAccountSchoolAdmin() {
        return registrationAccountSchoolAdmin;
    }

    public RegistrationAccountTrustee getRegistrationAccountTrustee() {
        return registrationAccountTrustee;
    }

    public RegistrationAccountMain getRegistrationAccountMain() {
        return registrationAccountMain;
    }

    public RegistrationAccountGuest getRegistrationAccountGuest() {
        return registrationAccountGuest;
    }
}
