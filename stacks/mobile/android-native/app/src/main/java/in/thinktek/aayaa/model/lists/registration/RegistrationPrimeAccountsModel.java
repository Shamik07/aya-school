package in.thinktek.aayaa.model.lists.registration;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class RegistrationPrimeAccountsModel {
    @SerializedName("primary_account_type")
    private final String mPrimaryAccountType;
    @SerializedName("default_account_type")
    private final String mDefaultAccountType;
    @SerializedName("first_name")
    private final String mFirstName;
    @SerializedName("middle_name")
    private final String mMiddleName;
    @SerializedName("last_name")
    private final String mLastName;
    @SerializedName("sex")
    private final String mSex;
    @SerializedName("is_student")
    private final int mIsStudent;
    @SerializedName("is_teacher")
    private final int mIsTeacher;
    @SerializedName("is_guardian")
    private final int mIsGuardian;
    @SerializedName("is_staff")
    private final int mIsStaff;
    @SerializedName("is_principal")
    private final int mIsPrincipal;
    @SerializedName("is_ex_student")
    private final int mIsExStudent;
    @SerializedName("is_school_admin")
    private final int mIsSchoolAdmin;
    @SerializedName("is_main")
    private final int mIsMain;
    @SerializedName("is_trustee")
    private final int mIsTrustee;
    @SerializedName("school_id")
    private final int mSchoolId;
    @SerializedName("user_profile_pic_set")
    private final int mUserProfilePicSet;
    @SerializedName("user_home_rectangle_image_set")
    private final int mUserHomeRectangleImageSet;
    @SerializedName("user_home_square_image")
    private final String mUserHomeSquareImage;
    @SerializedName("user_home_rectangle_image")
    private final String mUserHomeRectangleImage;
    @SerializedName("user_status")
    private final String mUserStatus;
    @SerializedName("accounts")
    private final RegistrationAccountsModel mRegistrationAccountsModel;
    @SerializedName("has_school_bus_service")
    private final int hasSchoolBusService;
    @SerializedName("school_title")
    private final String schoolTitle;

    @SerializedName("has_chat")
    private final int hasChat;
    @SerializedName("has_contacts")
    private final int hasContacts;
    @SerializedName("has_news")
    private final int hasNews;

    public RegistrationPrimeAccountsModel(String primary_account_type, String default_account_type, String first_name,
                                          String middle_name, String last_name, String sex, int is_student, int is_teacher,
                                          int is_guardian, int is_staff, int is_principal, int is_ex_student, int is_school_admin,
                                          int is_main,int is_trustee, int school_id, int user_profile_pic_set, int user_home_rectangle_image_set,
                                          String user_home_square_image, String user_home_rectangle_image,String user_status,
                                          RegistrationAccountsModel accounts,int has_school_bus_service,String school_title,
                                          int has_chat,int has_contacts,int has_news) {
        mPrimaryAccountType = primary_account_type;
        mDefaultAccountType = default_account_type;
        mFirstName = first_name;
        mMiddleName = middle_name;
        mLastName = last_name;
        mSex = sex;
        mIsStudent = is_student;
        mIsTeacher = is_teacher;
        mIsGuardian = is_guardian;
        mIsStaff = is_staff;
        mIsPrincipal = is_principal;
        mIsExStudent = is_ex_student;
        mIsSchoolAdmin = is_school_admin;
        mIsMain = is_main;
        mIsTrustee = is_trustee;
        mSchoolId = school_id;
        mUserProfilePicSet = user_profile_pic_set;
        mUserHomeRectangleImageSet = user_home_rectangle_image_set;
        mUserHomeSquareImage = user_home_square_image;
        mUserHomeRectangleImage = user_home_rectangle_image;
        mUserStatus = user_status;
        mRegistrationAccountsModel = accounts;
        hasSchoolBusService = has_school_bus_service;
        schoolTitle = school_title;
        hasChat = has_chat;
        hasContacts = has_contacts;
        hasNews = has_news;
    }

    public String getPrimaryAccountType() {
        return mPrimaryAccountType;
    }

    public String getDefaultAccountType() {
        return mDefaultAccountType;
    }

    public String getFirstName() {
        return mFirstName;
    }

    public String getMiddleName() {
        return mMiddleName;
    }

    public String getLastName() {
        return mLastName;
    }

    public String getSex() {
        return mSex;
    }

    public int getIsStudent() {
        return mIsStudent;
    }

    public int getIsTeacher() {
        return mIsTeacher;
    }

    public int getIsGuardian() {
        return mIsGuardian;
    }

    public int getIsStaff() {
        return mIsStaff;
    }

    public int getIsPrincipal() {
        return mIsPrincipal;
    }

    public int getIsExStudent() {
        return mIsExStudent;
    }

    public int getIsSchoolAdmin() {
        return mIsSchoolAdmin;
    }

    public int getSchoolId() {
        return mSchoolId;
    }

    public int getUserProfilePicSet() {
        return mUserProfilePicSet;
    }

    public int getUserHomeRectangleImageSet() {
        return mUserHomeRectangleImageSet;
    }

    public String getUserHomeSquareImage() {
        return mUserHomeSquareImage;
    }

    public String getUserHomeRectangleImage() {
        return mUserHomeRectangleImage;
    }

    public int getIsMain() {
        return mIsMain;
    }

    public int getIsTrustee() {
        return mIsTrustee;
    }

    public String getUserStatus() {
        return mUserStatus;
    }

    public RegistrationAccountsModel getRegistrationAccountsModel() {
        return mRegistrationAccountsModel;
    }

    public int getHasSchoolBusService() {
        return hasSchoolBusService;
    }

    public String getSchoolTitle() {
        return schoolTitle;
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
