package in.thinktek.aayaa.viewholder.schoolUsers;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class SchoolUsersTeachersAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int schoolUsersTeachersRootLayout;
    private int schoolUsersTeachersAdapterPosition;

    private int teacherId;
    private String userName;
    private String userPhone;
    private String userEmail;
    private String userAbb;
    private String userJobTitle;
    private String userImageLink;
    private String teacherSubjects;
    private int userHasImage;
    private int userIsOnline;
    private String viewPagerAdapterName;
    private boolean showCallOption = true;
    private String userSubAccountType;

    SchoolUsersTeachersAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof SchoolUsersTeachersAbstractModelItem) {
            SchoolUsersTeachersAbstractModelItem inItem = (SchoolUsersTeachersAbstractModelItem) inObject;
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

    int getSchoolUsersTeachersRootLayout() {
        return schoolUsersTeachersRootLayout;
    }

    public void setSchoolUsersTeachersRootLayout(int schoolUsersTeachersRootLayout) {
        this.schoolUsersTeachersRootLayout = schoolUsersTeachersRootLayout;
    }

    public int getSchoolUsersTeachersAdapterPosition() {
        return schoolUsersTeachersAdapterPosition;
    }

    public void setSchoolUsersTeachersAdapterPosition(int schoolUsersTeachersAdapterPosition) {
        this.schoolUsersTeachersAdapterPosition = schoolUsersTeachersAdapterPosition;
    }

    public int getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(int teacherId) {
        this.teacherId = teacherId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getUserPhone() {
        return userPhone;
    }

    public void setUserPhone(String userPhone) {
        this.userPhone = userPhone;
    }

    public String getUserEmail() {
        return userEmail;
    }

    public void setUserEmail(String userEmail) {
        this.userEmail = userEmail;
    }

    public String getUserAbb() {
        return userAbb;
    }

    public void setUserAbb(String userAbb) {
        this.userAbb = userAbb;
    }

    public String getUserJobTitle() {
        return userJobTitle;
    }

    public void setUserJobTitle(String userJobTitle) {
        this.userJobTitle = userJobTitle;
    }

    public String getUserImageLink() {
        return userImageLink;
    }

    public void setUserImageLink(String userImageLink) {
        this.userImageLink = userImageLink;
    }

    public int getUserHasImage() {
        return userHasImage;
    }

    public void setUserHasImage(int userHasImage) {
        this.userHasImage = userHasImage;
    }

    public int getUserIsOnline() {
        return userIsOnline;
    }

    public void setUserIsOnline(int userIsOnline) {
        this.userIsOnline = userIsOnline;
    }

    public String getTeacherSubjects() {
        return teacherSubjects;
    }

    public void setTeacherSubjects(String teacherSubjects) {
        this.teacherSubjects = teacherSubjects;
    }

    public String getViewPagerAdapterName() {
        return viewPagerAdapterName;
    }

    public void setViewPagerAdapterName(String viewPagerAdapterName) {
        this.viewPagerAdapterName = viewPagerAdapterName;
    }

    public boolean isShowCallOption() {
        return showCallOption;
    }

    public void setShowCallOption(boolean showCallOption) {
        this.showCallOption = showCallOption;
    }

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public void setUserSubAccountType(String userSubAccountType) {
        this.userSubAccountType = userSubAccountType;
    }
}