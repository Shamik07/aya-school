package in.thinktek.aayaa.model.lists.schoolStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolStructureDivisionListModel {
    @SerializedName("1")
    private final int schoolDivisionId;
    @SerializedName("2")
    private final String schoolDivisionHeaderType;
    @SerializedName("3")
    private final String schoolDivisionName;
    @SerializedName("4")
    private final int schoolDivisionHasImage;
    @SerializedName("5")
    private final String schoolDivisionImage;
    @SerializedName("6")
    private final String schoolDivisionAbb;

    @SerializedName("7")
    private final int numberOfStudents;
    @SerializedName("8")
    private final String numberOfTeachers;

    @SerializedName("9")
    private final int hasStudentChat;
    @SerializedName("a")
    private final int hasGuardianChat;

    @SerializedName("b")
    private final int hasCurrentLecture;
    @SerializedName("c")
    private final String currentLectureTitle;

    @SerializedName("d")
    private final int hasClassTeacher;
    @SerializedName("e")
    private final String classTeacherName;

    @SerializedName("f")
    private final int hasDivisionMonitor;
    @SerializedName("g")
    private final String divisionMonitorName;

    public SchoolStructureDivisionListModel(int schoolDivisionId, String schoolDivisionHeaderType,
                                            String schoolDivisionName, int schoolDivisionHasImage,
                                            String schoolDivisionImage, String schoolDivisionAbb,
                                            int numberOfStudents, String numberOfTeachers,
                                            int hasStudentChat, int hasGuardianChat,
                                            int hasCurrentLecture, String currentLectureTitle,
                                            int hasClassTeacher, String classTeacherName,
                                            int hasDivisionMonitor, String divisionMonitorName) {
        this.schoolDivisionId = schoolDivisionId;
        this.schoolDivisionHeaderType = schoolDivisionHeaderType;
        this.schoolDivisionName = schoolDivisionName;
        this.schoolDivisionHasImage = schoolDivisionHasImage;
        this.schoolDivisionImage = schoolDivisionImage;
        this.schoolDivisionAbb = schoolDivisionAbb;
        this.numberOfStudents = numberOfStudents;
        this.numberOfTeachers = numberOfTeachers;
        this.hasStudentChat = hasStudentChat;
        this.hasGuardianChat = hasGuardianChat;
        this.hasCurrentLecture = hasCurrentLecture;
        this.currentLectureTitle = currentLectureTitle;
        this.hasClassTeacher = hasClassTeacher;
        this.classTeacherName = classTeacherName;
        this.hasDivisionMonitor = hasDivisionMonitor;
        this.divisionMonitorName = divisionMonitorName;
    }

    public int getSchoolDivisionId() {
        return schoolDivisionId;
    }

    public String getSchoolDivisionHeaderType() {
        return schoolDivisionHeaderType;
    }

    public String getSchoolDivisionName() {
        return schoolDivisionName;
    }

    public int getSchoolDivisionHasImage() {
        return schoolDivisionHasImage;
    }

    public String getSchoolDivisionImage() {
        return schoolDivisionImage;
    }

    public String getSchoolDivisionAbb() {
        return schoolDivisionAbb;
    }

    public int getNumberOfStudents() {
        return numberOfStudents;
    }

    public String getNumberOfTeachers() {
        return numberOfTeachers;
    }

    public int getHasStudentChat() {
        return hasStudentChat;
    }

    public int getHasGuardianChat() {
        return hasGuardianChat;
    }

    public int getHasCurrentLecture() {
        return hasCurrentLecture;
    }

    public String getCurrentLectureTitle() {
        return currentLectureTitle;
    }

    public int getHasClassTeacher() {
        return hasClassTeacher;
    }

    public String getClassTeacherName() {
        return classTeacherName;
    }

    public int getHasDivisionMonitor() {
        return hasDivisionMonitor;
    }

    public String getDivisionMonitorName() {
        return divisionMonitorName;
    }
}
