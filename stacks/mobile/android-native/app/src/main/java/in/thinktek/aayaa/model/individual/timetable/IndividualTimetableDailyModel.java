package in.thinktek.aayaa.model.individual.timetable;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualTimetableDailyModel {
    @SerializedName("1")
    private final int timetableDailyId;
    @SerializedName("2")
    private final String lectureStartTime;
    @SerializedName("3")
    private final String lectureEndTime;
    @SerializedName("4")
    private final int isBreak;

    @SerializedName("5")
    private final int schoolDivId;
    @SerializedName("6")
    private final String divName;
    @SerializedName("7")
    private final String divAbb;
    @SerializedName("8")
    private final int divHasImage;
    @SerializedName("9")
    private final String divImageLink;

    @SerializedName("a")
    private final int schoolClassId;
    @SerializedName("b")
    private final String className;
    @SerializedName("c")
    private final String classAbb;
    @SerializedName("d")
    private final int classHasImage;
    @SerializedName("e")
    private final String classImageLink;

    @SerializedName("f")
    private final int teacherId;
    @SerializedName("g")
    private final String teacherName;
    @SerializedName("h")
    private final String teacherAbb;
    @SerializedName("i")
    private final int teacherHasImage;
    @SerializedName("j")
    private final String teacherImageLink;

    @SerializedName("l")
    private final int subjectId;
    @SerializedName("m")
    private final String subjectTitle;
    @SerializedName("n")
    private final String subjectAbb;
    @SerializedName("o")
    private final int subjectHasImage;
    @SerializedName("p")
    private final String subjectImageLink;

    @SerializedName("q")
    private final int classroomLocationId;
    @SerializedName("r")
    private final String classroomTitle;
    @SerializedName("s")
    private final String classroomAbb;
    @SerializedName("t")
    private final int classroomHasImage;
    @SerializedName("u")
    private final String classroomImageLink;

    @SerializedName("v")
    private final String createdByUserName;
    @SerializedName("w")
    private final int createdByUserHasImage;
    @SerializedName("x")
    private final String createdByUserImageLink;
    @SerializedName("y")
    private final String createdByUserAbb;
    @SerializedName("z")
    private final String createdByUserSubAccountType;
    @SerializedName("a1")
    private final String dateCreated;
    @SerializedName("a2")
    private final String dateModified;
    @SerializedName("a3")
    private final int isDeleted;
    @SerializedName("a4")
    private final int lectureIsInProcess;
    @SerializedName("a5")
    private final int lectureIsOver;

    public IndividualTimetableDailyModel(int timetableDailyId, String lectureStartTime, String lectureEndTime,
                                         int isBreak, int schoolDivId, String divName, String divAbb,
                                         int divHasImage, String divImageLink, int schoolClassId,
                                         String className, String classAbb, int classHasImage,
                                         String classImageLink, int teacherId, String teacherName,
                                         String teacherAbb, int teacherHasImage, String teacherImageLink,
                                         int subjectId, String subjectTitle, String subjectAbb,
                                         int subjectHasImage, String subjectImageLink, int classroomLocationId,
                                         String classroomTitle, String classroomAbb, int classroomHasImage,
                                         String classroomImageLink, String createdByUserName, int createdByUserHasImage,
                                         String createdByUserImageLink, String createdByUserAbb,
                                         String createdByUserSubAccountType, String dateCreated,
                                         String dateModified, int isDeleted, int lectureIsInProcess,
                                         int lectureIsOver) {
        this.timetableDailyId = timetableDailyId;
        this.lectureStartTime = lectureStartTime;
        this.lectureEndTime = lectureEndTime;
        this.isBreak = isBreak;
        this.schoolDivId = schoolDivId;
        this.divName = divName;
        this.divAbb = divAbb;
        this.divHasImage = divHasImage;
        this.divImageLink = divImageLink;
        this.schoolClassId = schoolClassId;
        this.className = className;
        this.classAbb = classAbb;
        this.classHasImage = classHasImage;
        this.classImageLink = classImageLink;
        this.teacherId = teacherId;
        this.teacherName = teacherName;
        this.teacherAbb = teacherAbb;
        this.teacherHasImage = teacherHasImage;
        this.teacherImageLink = teacherImageLink;
        this.subjectId = subjectId;
        this.subjectTitle = subjectTitle;
        this.subjectAbb = subjectAbb;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.classroomLocationId = classroomLocationId;
        this.classroomTitle = classroomTitle;
        this.classroomAbb = classroomAbb;
        this.classroomHasImage = classroomHasImage;
        this.classroomImageLink = classroomImageLink;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.isDeleted = isDeleted;
        this.lectureIsInProcess = lectureIsInProcess;
        this.lectureIsOver = lectureIsOver;
    }

    public int getTimetableDailyId() {
        return timetableDailyId;
    }

    public String getLectureStartTime() {
        return lectureStartTime;
    }

    public String getLectureEndTime() {
        return lectureEndTime;
    }

    public int getIsBreak() {
        return isBreak;
    }

    public int getSchoolDivId() {
        return schoolDivId;
    }

    public String getDivName() {
        return divName;
    }

    public String getDivAbb() {
        return divAbb;
    }

    public int getDivHasImage() {
        return divHasImage;
    }

    public String getDivImageLink() {
        return divImageLink;
    }

    public int getSchoolClassId() {
        return schoolClassId;
    }

    public String getClassName() {
        return className;
    }

    public String getClassAbb() {
        return classAbb;
    }

    public int getClassHasImage() {
        return classHasImage;
    }

    public String getClassImageLink() {
        return classImageLink;
    }

    public int getTeacherId() {
        return teacherId;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public String getTeacherAbb() {
        return teacherAbb;
    }

    public int getTeacherHasImage() {
        return teacherHasImage;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public String getSubjectAbb() {
        return subjectAbb;
    }

    public int getSubjectHasImage() {
        return subjectHasImage;
    }

    public String getSubjectImageLink() {
        return subjectImageLink;
    }

    public int getClassroomLocationId() {
        return classroomLocationId;
    }

    public String getClassroomTitle() {
        return classroomTitle;
    }

    public String getClassroomAbb() {
        return classroomAbb;
    }

    public int getClassroomHasImage() {
        return classroomHasImage;
    }

    public String getClassroomImageLink() {
        return classroomImageLink;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getDateModified() {
        return dateModified;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public int getLectureIsInProcess() {
        return lectureIsInProcess;
    }

    public int getLectureIsOver() {
        return lectureIsOver;
    }
}
