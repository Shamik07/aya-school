package in.thinktek.aayaa.viewholder.schoolUsers;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class SchoolUsersGuardiansAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private String guardianHeaderType;
    private int rootLayout;
    private int schoolUsersGuardianAdapterPosition;

    private int guardianId;
    private String guardianName;
    private int guardianHasImage;
    private String guardianImage;
    private String guardianAbb;
    private String guardianPhoneNumber;
    private int studentRollNumber;
    private String guardianUserSubAccountType;
    private String studentName;
    private String studentUserSubAccountType;
    private String className;
    private String divisionName;
    private String divisionAbb;
    private String headerTitle;
    private boolean showCallOption = true;
    private int studentId;

    private String sendTo;


    SchoolUsersGuardiansAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof SchoolUsersGuardiansAbstractModelItem) {
            SchoolUsersGuardiansAbstractModelItem inItem = (SchoolUsersGuardiansAbstractModelItem) inObject;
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

    public String getGuardianHeaderType() {
        return guardianHeaderType;
    }

    public void setGuardianHeaderType(String guardianHeaderType) {
        this.guardianHeaderType = guardianHeaderType;
    }

    public int getSchoolUsersGuardianAdapterPosition() {
        return schoolUsersGuardianAdapterPosition;
    }

    public void setSchoolUsersGuardianAdapterPosition(int schoolUsersGuardianAdapterPosition) {
        this.schoolUsersGuardianAdapterPosition = schoolUsersGuardianAdapterPosition;
    }

    public int getGuardianId() {
        return guardianId;
    }

    public void setGuardianId(int guardianId) {
        this.guardianId = guardianId;
    }

    public String getGuardianName() {
        return guardianName;
    }

    public void setGuardianName(String guardianName) {
        this.guardianName = guardianName;
    }

    public int getGuardianHasImage() {
        return guardianHasImage;
    }

    public void setGuardianHasImage(int guardianHasImage) {
        this.guardianHasImage = guardianHasImage;
    }

    public String getGuardianImage() {
        return guardianImage;
    }

    public void setGuardianImage(String guardianImage) {
        this.guardianImage = guardianImage;
    }

    public String getGuardianAbb() {
        return guardianAbb;
    }

    public void setGuardianAbb(String guardianAbb) {
        this.guardianAbb = guardianAbb;
    }

    public int getStudentRollNumber() {
        return studentRollNumber;
    }

    public void setStudentRollNumber(int studentRollNumber) {
        this.studentRollNumber = studentRollNumber;
    }

    public String getGuardianPhoneNumber() {
        return guardianPhoneNumber;
    }

    public void setGuardianPhoneNumber(String guardianPhoneNumber) {
        this.guardianPhoneNumber = guardianPhoneNumber;
    }

    public String getGuardianUserSubAccountType() {
        return guardianUserSubAccountType;
    }

    public void setGuardianUserSubAccountType(String guardianUserSubAccountType) {
        this.guardianUserSubAccountType = guardianUserSubAccountType;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getDivisionName() {
        return divisionName;
    }

    public void setDivisionName(String divisionName) {
        this.divisionName = divisionName;
    }

    public String getDivisionAbb() {
        return divisionAbb;
    }

    public void setDivisionAbb(String divisionAbb) {
        this.divisionAbb = divisionAbb;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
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

    public String getSendTo() {
        return sendTo;
    }

    public void setSendTo(String sendTo) {
        this.sendTo = sendTo;
    }

    public boolean isShowCallOption() {
        return showCallOption;
    }

    public void setShowCallOption(boolean showCallOption) {
        this.showCallOption = showCallOption;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }
}