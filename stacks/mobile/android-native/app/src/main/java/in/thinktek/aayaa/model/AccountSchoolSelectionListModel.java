package in.thinktek.aayaa.model;

import com.google.gson.annotations.SerializedName;

import in.thinktek.aayaa.model.lists.registration.RegistrationAccountsModel;

/**
 * Created by shamik on 20-07-2016.
 */

public class AccountSchoolSelectionListModel {
    @SerializedName("user_prime_id")
    private final  int userPrimeId;
    @SerializedName("school_id")
    private final  int schoolId;
    @SerializedName("guest_school_id")
    private final  int guestSchoolId;
    @SerializedName("school_is_active")
    private final  int schoolIsActive;
    @SerializedName("school_title")
    private final  String schoolTitle;
    @SerializedName("school_image_link")
    private final  String schoolImageLink;
    @SerializedName("school_has_image")
    private final  int schoolHasImage;
    @SerializedName("school_abb")
    private final  String schoolAbb;
    @SerializedName("primary_account_type")
    private final  String primaryAccountType;
    @SerializedName("default_account_type")
    private final  String defaultAccountType;
    @SerializedName("first_name")
    private final  String firstName;
    @SerializedName("middle_name")
    private final  String middleName;
    @SerializedName("last_name")
    private final  String lastName;
    @SerializedName("sex")
    private final  String sex;
    @SerializedName("is_student")
    private final  int isStudent;
    @SerializedName("is_teacher")
    private final  int isTeacher;
    @SerializedName("is_guardian")
    private final  int isGuardian;
    @SerializedName("is_staff")
    private final  int isStaff;
    @SerializedName("is_principal")
    private final  int isPrincipal;
    @SerializedName("is_ex_student")
    private final  int isExStudent;
    @SerializedName("is_school_admin")
    private final  int isSchoolAdmin;
    @SerializedName("is_main")
    private final  int isMain;
    @SerializedName("is_trustee")
    private final  int isTrustee;
    @SerializedName("user_profile_pic_set")
    private final  int userProfilePicSet;
    @SerializedName("user_home_rectangle_image_set")
    private final  int userHomeRectangleImageSet;
    @SerializedName("has_school_bus_service")
    private final  int hasSchoolBusService;
    @SerializedName("user_home_square_image")
    private final  String userHomeSquareImage;
    @SerializedName("user_home_rectangle_image")
    private final  String userHomeRectangleImage;
    @SerializedName("user_status")
    private final  String userStatus;
    @SerializedName("accounts")
    private final  RegistrationAccountsModel registrationAccountsModel;

    @SerializedName("has_chat")
    private final  int hasChat;
    @SerializedName("has_contacts")
    private final  int hasContacts;
    @SerializedName("has_news")
    private final  int hasNews;

    public AccountSchoolSelectionListModel(int userPrimeId, int schoolId, int guestSchoolId,
                                           int schoolIsActive, String schoolTitle, String schoolImageLink,
                                           int schoolHasImage, String schoolAbb, String primaryAccountType,
                                           String defaultAccountType, String firstName, String middleName,
                                           String lastName, String sex, int isStudent, int isTeacher,
                                           int isGuardian, int isStaff, int isPrincipal,
                                           int isExStudent, int isSchoolAdmin, int isMain,
                                           int isTrustee, int userProfilePicSet, int userHomeRectangleImageSet,
                                           int hasSchoolBusService, String userHomeSquareImage, String userHomeRectangleImage,
                                           RegistrationAccountsModel registrationAccountsModel, String userStatus,
                                           int hasChat,int hasContacts,int hasNews) {
        this.userPrimeId = userPrimeId;
        this.schoolId = schoolId;
        this.guestSchoolId = guestSchoolId;
        this.schoolIsActive = schoolIsActive;
        this.schoolTitle = schoolTitle;
        this.schoolImageLink = schoolImageLink;
        this.schoolHasImage = schoolHasImage;
        this.schoolAbb = schoolAbb;
        this.primaryAccountType = primaryAccountType;
        this.defaultAccountType = defaultAccountType;
        this.firstName = firstName;
        this.middleName = middleName;
        this.lastName = lastName;
        this.sex = sex;
        this.isStudent = isStudent;
        this.isTeacher = isTeacher;
        this.isGuardian = isGuardian;
        this.isStaff = isStaff;
        this.isPrincipal = isPrincipal;
        this.isExStudent = isExStudent;
        this.isSchoolAdmin = isSchoolAdmin;
        this.isMain = isMain;
        this.isTrustee = isTrustee;
        this.userProfilePicSet = userProfilePicSet;
        this.userHomeRectangleImageSet = userHomeRectangleImageSet;
        this.hasSchoolBusService = hasSchoolBusService;
        this.userHomeSquareImage = userHomeSquareImage;
        this.userHomeRectangleImage = userHomeRectangleImage;
        this.registrationAccountsModel = registrationAccountsModel;
        this.userStatus = userStatus;
        this.hasChat = hasChat;
        this.hasContacts = hasContacts;
        this.hasNews = hasNews;
    }

    public int getUserPrimeId() {
        return userPrimeId;
    }

    public int getSchoolId() {
        return schoolId;
    }

    public int getGuestSchoolId() {
        return guestSchoolId;
    }

    public int getSchoolIsActive() {
        return schoolIsActive;
    }

    public String getSchoolTitle() {
        return schoolTitle;
    }

    public String getSchoolImageLink() {
        return schoolImageLink;
    }

    public int getSchoolHasImage() {
        return schoolHasImage;
    }

    public String getSchoolAbb() {
        return schoolAbb;
    }

    public String getPrimaryAccountType() {
        return primaryAccountType;
    }

    public String getDefaultAccountType() {
        return defaultAccountType;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getMiddleName() {
        return middleName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getSex() {
        return sex;
    }

    public int getIsStudent() {
        return isStudent;
    }

    public int getIsTeacher() {
        return isTeacher;
    }

    public int getIsGuardian() {
        return isGuardian;
    }

    public int getIsStaff() {
        return isStaff;
    }

    public int getIsPrincipal() {
        return isPrincipal;
    }

    public int getIsExStudent() {
        return isExStudent;
    }

    public int getIsSchoolAdmin() {
        return isSchoolAdmin;
    }

    public int getIsMain() {
        return isMain;
    }

    public int getIsTrustee() {
        return isTrustee;
    }

    public int getUserProfilePicSet() {
        return userProfilePicSet;
    }

    public int getUserHomeRectangleImageSet() {
        return userHomeRectangleImageSet;
    }

    public int getHasSchoolBusService() {
        return hasSchoolBusService;
    }

    public String getUserHomeSquareImage() {
        return userHomeSquareImage;
    }

    public String getUserHomeRectangleImage() {
        return userHomeRectangleImage;
    }

    public RegistrationAccountsModel getRegistrationAccountsModel() {
        return registrationAccountsModel;
    }

    public String getUserStatus() {
        return userStatus;
    }

    public int getHasChat() {
        return hasChat;
    }

    public int getHasContacts() {
        return hasContacts;
    }

    public int getHasNews() {
        return hasNews;
    }
}
