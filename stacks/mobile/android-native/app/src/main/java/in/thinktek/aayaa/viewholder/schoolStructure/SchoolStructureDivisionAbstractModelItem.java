package in.thinktek.aayaa.viewholder.schoolStructure;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class SchoolStructureDivisionAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private String schoolDivisionHeaderType;
    private int rootLayout;
    private int schoolStructureDivisionAdapterPosition;

    private int schoolDivisionId;
    private String schoolDivisionName;
    private int schoolDivisionHasImage;
    private String schoolDivisionImage;
    private String schoolDivisionAbb;
    private int numberOfStudents;
    private String numberOfTeachers;
    private int hasStudentChat;
    private int hasGuardianChat;
    private int hasCurrentLecture;
    private String currentLectureTitle;
    private int hasClassTeacher;
    private String classTeacherName;
    private int hasDivisionMonitor;
    private String divisionMonitorName;
    private String headerTitle;
    private int sendTo;

    SchoolStructureDivisionAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof SchoolStructureDivisionAbstractModelItem) {
            SchoolStructureDivisionAbstractModelItem inItem = (SchoolStructureDivisionAbstractModelItem) inObject;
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

    public String getSchoolDivisionHeaderType() {
        return schoolDivisionHeaderType;
    }

    public void setSchoolDivisionHeaderType(String schoolDivisionHeaderType) {
        this.schoolDivisionHeaderType = schoolDivisionHeaderType;
    }

    public int getSchoolStructureDivisionAdapterPosition() {
        return schoolStructureDivisionAdapterPosition;
    }

    public void setSchoolStructureDivisionAdapterPosition(int schoolStructureDivisionAdapterPosition) {
        this.schoolStructureDivisionAdapterPosition = schoolStructureDivisionAdapterPosition;
    }

    public int getSchoolDivisionId() {
        return schoolDivisionId;
    }

    public void setSchoolDivisionId(int schoolDivisionId) {
        this.schoolDivisionId = schoolDivisionId;
    }

    public String getSchoolDivisionName() {
        return schoolDivisionName;
    }

    public void setSchoolDivisionName(String schoolDivisionName) {
        this.schoolDivisionName = schoolDivisionName;
    }

    public int getSchoolDivisionHasImage() {
        return schoolDivisionHasImage;
    }

    public void setSchoolDivisionHasImage(int schoolDivisionHasImage) {
        this.schoolDivisionHasImage = schoolDivisionHasImage;
    }

    public String getSchoolDivisionImage() {
        return schoolDivisionImage;
    }

    public void setSchoolDivisionImage(String schoolDivisionImage) {
        this.schoolDivisionImage = schoolDivisionImage;
    }

    public String getSchoolDivisionAbb() {
        return schoolDivisionAbb;
    }

    public void setSchoolDivisionAbb(String schoolDivisionAbb) {
        this.schoolDivisionAbb = schoolDivisionAbb;
    }

    public int getNumberOfStudents() {
        return numberOfStudents;
    }

    public void setNumberOfStudents(int numberOfStudents) {
        this.numberOfStudents = numberOfStudents;
    }

    public String getNumberOfTeachers() {
        return numberOfTeachers;
    }

    public void setNumberOfTeachers(String numberOfTeachers) {
        this.numberOfTeachers = numberOfTeachers;
    }

    public int getHasStudentChat() {
        return hasStudentChat;
    }

    public void setHasStudentChat(int hasStudentChat) {
        this.hasStudentChat = hasStudentChat;
    }

    public int getHasGuardianChat() {
        return hasGuardianChat;
    }

    public void setHasGuardianChat(int hasGuardianChat) {
        this.hasGuardianChat = hasGuardianChat;
    }

    public int getHasCurrentLecture() {
        return hasCurrentLecture;
    }

    public void setHasCurrentLecture(int hasCurrentLecture) {
        this.hasCurrentLecture = hasCurrentLecture;
    }

    public String getCurrentLectureTitle() {
        return currentLectureTitle;
    }

    public void setCurrentLectureTitle(String currentLectureTitle) {
        this.currentLectureTitle = currentLectureTitle;
    }

    public int getHasClassTeacher() {
        return hasClassTeacher;
    }

    public void setHasClassTeacher(int hasClassTeacher) {
        this.hasClassTeacher = hasClassTeacher;
    }

    public String getClassTeacherName() {
        return classTeacherName;
    }

    public void setClassTeacherName(String classTeacherName) {
        this.classTeacherName = classTeacherName;
    }

    public int getHasDivisionMonitor() {
        return hasDivisionMonitor;
    }

    public void setHasDivisionMonitor(int hasDivisionMonitor) {
        this.hasDivisionMonitor = hasDivisionMonitor;
    }

    public String getDivisionMonitorName() {
        return divisionMonitorName;
    }

    public void setDivisionMonitorName(String divisionMonitorName) {
        this.divisionMonitorName = divisionMonitorName;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }

    public int getSendTo() {
        return sendTo;
    }

    public void setSendTo(int sendTo) {
        this.sendTo = sendTo;
    }
}