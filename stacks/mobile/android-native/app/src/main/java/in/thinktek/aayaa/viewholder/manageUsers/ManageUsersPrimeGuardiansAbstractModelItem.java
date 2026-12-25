package in.thinktek.aayaa.viewholder.manageUsers;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ManageUsersPrimeGuardiansAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int rootLayout;
    private int adapterPosition;
    private int guardianId;
    private String userSubAccountType;
    private int userIsOnline;
    private String schoolName;
    private String schoolCourseYearName;
    private String guardianName;
    private String guardianAbb;
    private int guardianHasImage;
    private String guardianImageLink;
    private int guardianReceiveSmsNotification;
    private int guardianActivateApp;
    private String dateCreatedTag;
    private String studentName;
    private String studentUserSubAccountType;

    ManageUsersPrimeGuardiansAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ManageUsersPrimeGuardiansAbstractModelItem) {
            ManageUsersPrimeGuardiansAbstractModelItem inItem = (ManageUsersPrimeGuardiansAbstractModelItem) inObject;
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

    public int getGuardianId() {
        return guardianId;
    }

    public void setGuardianId(int guardianId) {
        this.guardianId = guardianId;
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

    public String getGuardianName() {
        return guardianName;
    }

    public void setGuardianName(String guardianName) {
        this.guardianName = guardianName;
    }

    public String getGuardianAbb() {
        return guardianAbb;
    }

    public void setGuardianAbb(String guardianAbb) {
        this.guardianAbb = guardianAbb;
    }

    public int getGuardianHasImage() {
        return guardianHasImage;
    }

    public void setGuardianHasImage(int guardianHasImage) {
        this.guardianHasImage = guardianHasImage;
    }

    public String getGuardianImageLink() {
        return guardianImageLink;
    }

    public void setGuardianImageLink(String guardianImageLink) {
        this.guardianImageLink = guardianImageLink;
    }

    public int getGuardianReceiveSmsNotification() {
        return guardianReceiveSmsNotification;
    }

    public void setGuardianReceiveSmsNotification(int guardianReceiveSmsNotification) {
        this.guardianReceiveSmsNotification = guardianReceiveSmsNotification;
    }

    public int getGuardianActivateApp() {
        return guardianActivateApp;
    }

    public void setGuardianActivateApp(int guardianActivateApp) {
        this.guardianActivateApp = guardianActivateApp;
    }

    public String getDateCreatedTag() {
        return dateCreatedTag;
    }

    public void setDateCreatedTag(String dateCreatedTag) {
        this.dateCreatedTag = dateCreatedTag;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public void setStudentUserSubAccountType(String studentUserSubAccountType) {
        this.studentUserSubAccountType = studentUserSubAccountType;
    }
}