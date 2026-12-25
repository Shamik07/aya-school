package in.thinktek.aayaa.viewholder.manageUsers;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ManageUsersPrimeStudentsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int studentId;
    private int rootLayout;
    private int adapterPosition;
    private String userSubAccountType;
    private int userIsOnline;
    private String schoolName;
    private String schoolCourseYearName;
    private String studentName;
    private String studentAbb;
    private int studentHasImage;
    private String studentImageLink;
    private int studentReceiveSmsNotification;
    private int studentActivateApp;
    private String dateCreatedTag;

    ManageUsersPrimeStudentsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ManageUsersPrimeStudentsAbstractModelItem) {
            ManageUsersPrimeStudentsAbstractModelItem inItem = (ManageUsersPrimeStudentsAbstractModelItem) inObject;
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

    int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public int getAdapterPosition() {
        return adapterPosition;
    }

    public void setAdapterPosition(int adapterPosition) {
        this.adapterPosition = adapterPosition;
    }

    public String getUserSubAccountType() {
        return userSubAccountType;
    }

    public void setUserSubAccountType(String userSubAccountType) {
        this.userSubAccountType = userSubAccountType;
    }

    public int getUserIsOnline() {
        return userIsOnline;
    }

    public void setUserIsOnline(int userIsOnline) {
        this.userIsOnline = userIsOnline;
    }

    public String getSchoolName() {
        return schoolName;
    }

    public void setSchoolName(String schoolName) {
        this.schoolName = schoolName;
    }

    public String getSchoolCourseYearName() {
        return schoolCourseYearName;
    }

    public void setSchoolCourseYearName(String schoolCourseYearName) {
        this.schoolCourseYearName = schoolCourseYearName;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentAbb() {
        return studentAbb;
    }

    public void setStudentAbb(String studentAbb) {
        this.studentAbb = studentAbb;
    }

    public int getStudentHasImage() {
        return studentHasImage;
    }

    public void setStudentHasImage(int studentHasImage) {
        this.studentHasImage = studentHasImage;
    }

    public String getStudentImageLink() {
        return studentImageLink;
    }

    public void setStudentImageLink(String studentImageLink) {
        this.studentImageLink = studentImageLink;
    }

    public int getStudentReceiveSmsNotification() {
        return studentReceiveSmsNotification;
    }

    public void setStudentReceiveSmsNotification(int studentReceiveSmsNotification) {
        this.studentReceiveSmsNotification = studentReceiveSmsNotification;
    }

    public int getStudentActivateApp() {
        return studentActivateApp;
    }

    public void setStudentActivateApp(int studentActivateApp) {
        this.studentActivateApp = studentActivateApp;
    }

    public String getDateCreatedTag() {
        return dateCreatedTag;
    }

    public void setDateCreatedTag(String dateCreatedTag) {
        this.dateCreatedTag = dateCreatedTag;
    }
}