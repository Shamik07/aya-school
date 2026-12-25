package in.thinktek.aayaa.model.individual.schoolStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualClassModel {
    @SerializedName("1")
    private final String classTitle;
    @SerializedName("2")
    private final String classAbb;
    @SerializedName("3")
    private final int classHasImage;
    @SerializedName("4")
    private final String classImageLink;
    
    @SerializedName("5")
    private final int schoolId;
    @SerializedName("6")
    private final String schoolTitle;
    @SerializedName("7")
    private final String schoolAbb;
    @SerializedName("8")
    private final int schoolHasImage;
    @SerializedName("9")
    private final String schoolImageLink;

    @SerializedName("a")
    private final int isClassExpired;
    @SerializedName("b")
    private final String academicYearStart;
    @SerializedName("c")
    private final String academicYearEnd;

    @SerializedName("d")
    private final int hasStudentChatRoom;
    @SerializedName("e")
    private final int hasGuardianChatRoom;
    @SerializedName("f")
    private final int chatHasTimeLimit;

    @SerializedName("g")
    private final String chatTimeStart;
    @SerializedName("h")
    private final String chatTimeEnd;

    @SerializedName("i")
    private final int courseId;
    @SerializedName("j")
    private final String courseTitle;
    @SerializedName("k")
    private final String courseAbb;
    @SerializedName("l")
    private final int courseHasImage;
    @SerializedName("m")
    private final String courseImageLink;

    @SerializedName("n")
    private final int courseYearId;
    @SerializedName("o")
    private final String courseYearTitle;
    @SerializedName("p")
    private final String courseYearAbb;
    @SerializedName("q")
    private final int courseYearHasImage;
    @SerializedName("r")
    private final String courseYearImageLink;

    @SerializedName("s")
    private final int isDeleted;
    
    @SerializedName("t")
    private final String createdByUserName;
    @SerializedName("u")
    private final String createdByUserAbb;
    @SerializedName("v")
    private final int createdByUserHasImage;
    @SerializedName("w")
    private final String createdByUserImageLink;
    @SerializedName("x")
    private final String createdByUserSubAccountType;
    @SerializedName("y")
    private final String dateCreated;
    @SerializedName("z")
    private final String dateModified;
    @SerializedName("a1")
    private final String classDescription;

    @SerializedName("a2")
    private final int generateDefaultersList;
    @SerializedName("a3")
    private final int defaulterListInterval;
    @SerializedName("a4")
    private final int subjectWiseDefaultersList;
    @SerializedName("a5")
    private final int defaulterAttendanceCutoff;

    public IndividualClassModel(String classTitle, String classAbb, int classHasImage,
                                String classImageLink, int schoolId, String schoolTitle,
                                String schoolAbb, int schoolHasImage, String schoolImageLink,
                                int isClassExpired, String academicYearStart, String academicYearEnd,
                                int hasStudentChatRoom, int hasGuardianChatRoom, int chatHasTimeLimit,
                                String chatTimeStart, String chatTimeEnd, int courseId,
                                String courseTitle, String courseAbb, int courseHasImage,
                                String courseImageLink, int courseYearId, String courseYearTitle,
                                String courseYearAbb, int courseYearHasImage, String courseYearImageLink,
                                int isDeleted, String createdByUserName, String createdByUserAbb,
                                int createdByUserHasImage, String createdByUserImageLink,
                                String createdByUserSubAccountType, String dateCreated,
                                String dateModified,String classDescription,
                                int generateDefaultersList,  int defaulterListInterval,
                                int subjectWiseDefaultersList, int defaulterAttendanceCutoff) {
        this.classTitle = classTitle;
        this.classAbb = classAbb;
        this.classHasImage = classHasImage;
        this.classImageLink = classImageLink;
        this.schoolId = schoolId;
        this.schoolTitle = schoolTitle;
        this.schoolAbb = schoolAbb;
        this.schoolHasImage = schoolHasImage;
        this.schoolImageLink = schoolImageLink;
        this.isClassExpired = isClassExpired;
        this.academicYearStart = academicYearStart;
        this.academicYearEnd = academicYearEnd;
        this.hasStudentChatRoom = hasStudentChatRoom;
        this.hasGuardianChatRoom = hasGuardianChatRoom;
        this.chatHasTimeLimit = chatHasTimeLimit;
        this.chatTimeStart = chatTimeStart;
        this.chatTimeEnd = chatTimeEnd;
        this.courseId = courseId;
        this.courseTitle = courseTitle;
        this.courseAbb = courseAbb;
        this.courseHasImage = courseHasImage;
        this.courseImageLink = courseImageLink;
        this.courseYearId = courseYearId;
        this.courseYearTitle = courseYearTitle;
        this.courseYearAbb = courseYearAbb;
        this.courseYearHasImage = courseYearHasImage;
        this.courseYearImageLink = courseYearImageLink;
        this.isDeleted = isDeleted;
        this.createdByUserName = createdByUserName;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.classDescription = classDescription;
        this.generateDefaultersList = generateDefaultersList;
        this.defaulterListInterval = defaulterListInterval;
        this.subjectWiseDefaultersList = subjectWiseDefaultersList;
        this.defaulterAttendanceCutoff = defaulterAttendanceCutoff;
    }

    public String getClassTitle() {
        return classTitle;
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

    public int getSchoolId() {
        return schoolId;
    }

    public String getSchoolTitle() {
        return schoolTitle;
    }

    public String getSchoolAbb() {
        return schoolAbb;
    }

    public int getSchoolHasImage() {
        return schoolHasImage;
    }

    public String getSchoolImageLink() {
        return schoolImageLink;
    }

    public int getIsClassExpired() {
        return isClassExpired;
    }

    public String getAcademicYearStart() {
        return academicYearStart;
    }

    public String getAcademicYearEnd() {
        return academicYearEnd;
    }

    public int getHasStudentChatRoom() {
        return hasStudentChatRoom;
    }

    public int getHasGuardianChatRoom() {
        return hasGuardianChatRoom;
    }

    public int getChatHasTimeLimit() {
        return chatHasTimeLimit;
    }

    public String getChatTimeStart() {
        return chatTimeStart;
    }

    public String getChatTimeEnd() {
        return chatTimeEnd;
    }

    public int getCourseId() {
        return courseId;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public String getCourseAbb() {
        return courseAbb;
    }

    public int getCourseHasImage() {
        return courseHasImage;
    }

    public String getCourseImageLink() {
        return courseImageLink;
    }

    public int getCourseYearId() {
        return courseYearId;
    }

    public String getCourseYearTitle() {
        return courseYearTitle;
    }

    public String getCourseYearAbb() {
        return courseYearAbb;
    }

    public int getCourseYearHasImage() {
        return courseYearHasImage;
    }

    public String getCourseYearImageLink() {
        return courseYearImageLink;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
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

    public String getClassDescription() {
        return classDescription;
    }

    public int getGenerateDefaultersList() {
        return generateDefaultersList;
    }

    public int getDefaulterListInterval() {
        return defaulterListInterval;
    }

    public int getSubjectWiseDefaultersList() {
        return subjectWiseDefaultersList;
    }

    public int getDefaulterAttendanceCutoff() {
        return defaulterAttendanceCutoff;
    }
}
