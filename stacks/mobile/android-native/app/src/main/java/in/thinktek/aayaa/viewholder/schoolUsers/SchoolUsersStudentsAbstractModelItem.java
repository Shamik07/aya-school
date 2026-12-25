package in.thinktek.aayaa.viewholder.schoolUsers;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class SchoolUsersStudentsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private String studentHeaderType;
    private int rootLayout;
    private int schoolUsersStudentAdapterPosition;

    private int studentId;
    private String studentName;
    private int studentHasImage;
    private String studentImage;
    private String studentAbb;
    private int studentRollNumber;
    private String studentUserSubAccountType;
    private String studentPhoneNumber;
    private String className;
    private String divisionName;
    private String divisionAbb;
    private String headerTitle;
    private String sendTo;
    private boolean showCallOption = true;

    SchoolUsersStudentsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof SchoolUsersStudentsAbstractModelItem) {
            SchoolUsersStudentsAbstractModelItem inItem = (SchoolUsersStudentsAbstractModelItem) inObject;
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

    public String getStudentHeaderType() {
        return studentHeaderType;
    }

    public void setStudentHeaderType(String studentHeaderType) {
        this.studentHeaderType = studentHeaderType;
    }

    public int getSchoolUsersStudentAdapterPosition() {
        return schoolUsersStudentAdapterPosition;
    }

    public void setSchoolUsersStudentAdapterPosition(int schoolUsersStudentAdapterPosition) {
        this.schoolUsersStudentAdapterPosition = schoolUsersStudentAdapterPosition;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public int getStudentHasImage() {
        return studentHasImage;
    }

    public void setStudentHasImage(int studentHasImage) {
        this.studentHasImage = studentHasImage;
    }

    public String getStudentImage() {
        return studentImage;
    }

    public void setStudentImage(String studentImage) {
        this.studentImage = studentImage;
    }

    public String getStudentAbb() {
        return studentAbb;
    }

    public void setStudentAbb(String studentAbb) {
        this.studentAbb = studentAbb;
    }

    public int getStudentRollNumber() {
        return studentRollNumber;
    }

    public void setStudentRollNumber(int studentRollNumber) {
        this.studentRollNumber = studentRollNumber;
    }

    public String getStudentPhoneNumber() {
        return studentPhoneNumber;
    }

    public void setStudentPhoneNumber(String studentPhoneNumber) {
        this.studentPhoneNumber = studentPhoneNumber;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public void setStudentUserSubAccountType(String studentUserSubAccountType) {
        this.studentUserSubAccountType = studentUserSubAccountType;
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
}