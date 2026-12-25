package in.thinktek.aayaa.viewholder;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.model.lists.registration.RegistrationAccountsModel;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AccountSchoolSelectionListAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int accountSchoolSelectionListId;
    private int accountSchoolSelectionListRootLayout;
    private int accountSchoolSelectionListAdapterPosition;
    private int userPrimeId;
    private int schoolIsActive;
    private String schoolTitle;
    private String schoolImageLink;
    private int schoolHasImage;
    private String schoolAbb;
    private String primaryAccountType;
    private String defaultAccountType;
    private String firstName;
    private String middleName;
    private String lastName;
    private String sex;
    private int isStudent;
    private int isTeacher;
    private int isGuardian;
    private int isStaff;
    private int isPrincipal;
    private int isExStudent;
    private int isSchoolAdmin;
    private int isMain;
    private int isTrustee;
    private int schoolId;
    private int guestSchoolId;
    private int userProfilePicSet;
    private int userHomeRectangleImageSet;
    private int hasSchoolBusService;
    private int hasChat;
    private int hasContacts;
    private int hasNews;
    private  String userHomeSquareImage;
    private  String userHomeRectangleImage;
    private  String userStatus;
    private RegistrationAccountsModel registrationAccountsModel;

    AccountSchoolSelectionListAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AccountSchoolSelectionListAbstractModelItem) {
            AccountSchoolSelectionListAbstractModelItem inItem = (AccountSchoolSelectionListAbstractModelItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getAccountSchoolSelectionListId() {
        return accountSchoolSelectionListId;
    }

    public void setAccountSchoolSelectionListId(int accountSchoolSelectionListId) {
        this.accountSchoolSelectionListId = accountSchoolSelectionListId;
    }

    public int getAccountSchoolSelectionListRootLayout() {
        return accountSchoolSelectionListRootLayout;
    }

    public void setAccountSchoolSelectionListRootLayout(int accountSchoolSelectionListRootLayout) {
        this.accountSchoolSelectionListRootLayout = accountSchoolSelectionListRootLayout;
    }

    public int getAccountSchoolSelectionListAdapterPosition() {
        return accountSchoolSelectionListAdapterPosition;
    }

    public void setAccountSchoolSelectionListAdapterPosition(int accountSchoolSelectionListAdapterPosition) {
        this.accountSchoolSelectionListAdapterPosition = accountSchoolSelectionListAdapterPosition;
    }

    public String getPrimaryAccountType() {
        return primaryAccountType;
    }

    public void setPrimaryAccountType(String primaryAccountType) {
        this.primaryAccountType = primaryAccountType;
    }

    public String getDefaultAccountType() {
        return defaultAccountType;
    }

    public void setDefaultAccountType(String defaultAccountType) {
        this.defaultAccountType = defaultAccountType;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getMiddleName() {
        return middleName;
    }

    public void setMiddleName(String middleName) {
        this.middleName = middleName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getSex() {
        return sex;
    }

    public void setSex(String sex) {
        this.sex = sex;
    }

    public int getIsStudent() {
        return isStudent;
    }

    public void setIsStudent(int isStudent) {
        this.isStudent = isStudent;
    }

    public int getIsTeacher() {
        return isTeacher;
    }

    public void setIsTeacher(int isTeacher) {
        this.isTeacher = isTeacher;
    }

    public int getIsGuardian() {
        return isGuardian;
    }

    public void setIsGuardian(int isGuardian) {
        this.isGuardian = isGuardian;
    }

    public int getIsStaff() {
        return isStaff;
    }

    public void setIsStaff(int isStaff) {
        this.isStaff = isStaff;
    }

    public int getIsPrincipal() {
        return isPrincipal;
    }

    public void setIsPrincipal(int isPrincipal) {
        this.isPrincipal = isPrincipal;
    }

    public int getIsExStudent() {
        return isExStudent;
    }

    public void setIsExStudent(int isExStudent) {
        this.isExStudent = isExStudent;
    }

    public int getIsSchoolAdmin() {
        return isSchoolAdmin;
    }

    public void setIsSchoolAdmin(int isSchoolAdmin) {
        this.isSchoolAdmin = isSchoolAdmin;
    }

    public int getIsMain() {
        return isMain;
    }

    public void setIsMain(int isMain) {
        this.isMain = isMain;
    }

    public int getIsTrustee() {
        return isTrustee;
    }

    public void setIsTrustee(int isTrustee) {
        this.isTrustee = isTrustee;
    }

    public int getSchoolId() {
        return schoolId;
    }

    public void setSchoolId(int schoolId) {
        this.schoolId = schoolId;
    }

    public int getUserProfilePicSet() {
        return userProfilePicSet;
    }

    public void setUserProfilePicSet(int userProfilePicSet) {
        this.userProfilePicSet = userProfilePicSet;
    }

    public int getUserHomeRectangleImageSet() {
        return userHomeRectangleImageSet;
    }

    public void setUserHomeRectangleImageSet(int userHomeRectangleImageSet) {
        this.userHomeRectangleImageSet = userHomeRectangleImageSet;
    }

    public String getUserHomeSquareImage() {
        return userHomeSquareImage;
    }

    public void setUserHomeSquareImage(String userHomeSquareImage) {
        this.userHomeSquareImage = userHomeSquareImage;
    }

    public String getUserHomeRectangleImage() {
        return userHomeRectangleImage;
    }

    public void setUserHomeRectangleImage(String userHomeRectangleImage) {
        this.userHomeRectangleImage = userHomeRectangleImage;
    }

    public RegistrationAccountsModel getRegistrationAccountsModel() {
        return registrationAccountsModel;
    }

    public void setRegistrationAccountsModel(RegistrationAccountsModel registrationAccountsModel) {
        this.registrationAccountsModel = registrationAccountsModel;
    }

    public int getUserPrimeId() {
        return userPrimeId;
    }

    public void setUserPrimeId(int userPrimeId) {
        this.userPrimeId = userPrimeId;
    }

    public int getSchoolIsActive() {
        return schoolIsActive;
    }

    public void setSchoolIsActive(int schoolIsActive) {
        this.schoolIsActive = schoolIsActive;
    }

    public String getSchoolTitle() {
        return schoolTitle;
    }

    public void setSchoolTitle(String schoolTitle) {
        this.schoolTitle = schoolTitle;
    }

    public String getSchoolImageLink() {
        return schoolImageLink;
    }

    public void setSchoolImageLink(String schoolImageLink) {
        this.schoolImageLink = schoolImageLink;
    }

    public int getSchoolHasImage() {
        return schoolHasImage;
    }

    public void setSchoolHasImage(int schoolHasImage) {
        this.schoolHasImage = schoolHasImage;
    }

    public String getSchoolAbb() {
        return schoolAbb;
    }

    public void setSchoolAbb(String schoolAbb) {
        this.schoolAbb = schoolAbb;
    }

    public int getGuestSchoolId() {
        return guestSchoolId;
    }

    public void setGuestSchoolId(int guestSchoolId) {
        this.guestSchoolId = guestSchoolId;
    }

    public int getHasSchoolBusService() {
        return hasSchoolBusService;
    }

    public void setHasSchoolBusService(int hasSchoolBusService) {
        this.hasSchoolBusService = hasSchoolBusService;
    }

    public String getUserStatus() {
        return userStatus;
    }

    public void setUserStatus(String userStatus) {
        this.userStatus = userStatus;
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

    public void setHasChat(int hasChat) {
        this.hasChat = hasChat;
    }

    public void setHasContacts(int hasContacts) {
        this.hasContacts = hasContacts;
    }

    public void setHasNews(int hasNews) {
        this.hasNews = hasNews;
    }
}
