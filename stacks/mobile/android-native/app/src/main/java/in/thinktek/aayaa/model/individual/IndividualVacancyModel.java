package in.thinktek.aayaa.model.individual;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualVacancyModel {
    @SerializedName("1")
    private final int vacancyId;
    @SerializedName("2")
    private final String vacancyTitle;
    @SerializedName("3")
    private final String vacancyDescription;
    @SerializedName("4")
    private final int isDeleted;

    @SerializedName("5")
    private final String createdByUserName;
    @SerializedName("6")
    private final int createdByUserHasImage;
    @SerializedName("7")
    private final String createdByUserImageLink;
    @SerializedName("8")
    private final String createdByUserAbb;
    @SerializedName("9")
    private final String createdByUserSubAccountType;
    @SerializedName("a")
    private final String dateCreated;
    @SerializedName("b")
    private final String dateModified;

    @SerializedName("c")
    private final int subjectId;
    @SerializedName("d")
    private final String subjectTitle;
    @SerializedName("e")
    private final String subjectAbb;
    @SerializedName("f")
    private final int subjectHasImage;
    @SerializedName("g")
    private final String subjectImageLink;

    @SerializedName("h")
    private final int streamId;
    @SerializedName("i")
    private final String streamTitle;
    @SerializedName("j")
    private final String streamAbb;
    @SerializedName("k")
    private final int streamHasImage;
    @SerializedName("l")
    private final String streamImageLink;

    @SerializedName("m")
    private final int courseId;
    @SerializedName("n")
    private final String courseTitle;
    @SerializedName("o")
    private final String courseAbb;
    @SerializedName("p")
    private final int courseHasImage;
    @SerializedName("q")
    private final String courseImageLink;

    @SerializedName("r")
    private final int courseYearId;
    @SerializedName("s")
    private final String courseYearTitle;
    @SerializedName("t")
    private final String courseYearAbb;
    @SerializedName("u")
    private final int courseYearHasImage;
    @SerializedName("v")
    private final String courseYearImageLink;

    @SerializedName("w")
    private final int hasCourseSem;
    @SerializedName("x")
    private final int courseSemId;
    @SerializedName("y")
    private final String courseSemTitle;
    @SerializedName("z")
    private final String courseSemAbb;
    @SerializedName("a1")
    private final int courseSemHasImage;
    @SerializedName("a2")
    private final String courseSemImageLink;

    @SerializedName("a3")
    private final int hasCourseUnit;
    @SerializedName("a4")
    private final int courseUnitId;
    @SerializedName("a5")
    private final String courseUnitTitle;
    @SerializedName("a6")
    private final String courseUnitAbb;
    @SerializedName("a7")
    private final int courseUnitHasImage;
    @SerializedName("a8")
    private final String courseUnitImageLink;

    @SerializedName("a9")
    private final double salaryPerLectureMinimum;
    @SerializedName("b1")
    private final double salaryPerLectureMaximum;
    @SerializedName("b2")
    private final int expYearsMin;
    @SerializedName("b3")
    private final int expYearsMax;
    @SerializedName("b4")
    private final String startTime;
    @SerializedName("b5")
    private final String endTime;
    @SerializedName("b6")
    private final int numberOfHours;
    @SerializedName("b7")
    private final String localAddress;
    @SerializedName("b8")
    private final int isClosed;
    @SerializedName("b9")
    private final String dateClosed;
    @SerializedName("c1")
    private final int numberOfApplicants;
    @SerializedName("c2")
    private final String vacancyType;

    @SerializedName("c3")
    private final int isSchool;
    @SerializedName("c4")
    private final int isPrimeSchool;
    @SerializedName("c5")
    private final int schoolId;
    @SerializedName("c6")
    private final String schoolTitle;
    @SerializedName("c7")
    private final int schoolHasImage;
    @SerializedName("c8")
    private final String schoolImageLink;
    @SerializedName("c9")
    private final String schoolAbb;

    @SerializedName("d1")
    private final int vacancyHasImage;
    @SerializedName("d2")
    private final String vacancyImageLink;
    @SerializedName("d3")
    private final int isCreator;
    @SerializedName("d4")
    private final int hasAppliedToTheVacancy;

    public IndividualVacancyModel(int vacancyId, String vacancyTitle, String vacancyDescription, int isDeleted,
                                  String createdByUserName, int createdByUserHasImage, String createdByUserImageLink,
                                  String createdByUserAbb, String createdByUserSubAccountType, String dateCreated,
                                  String dateModified, int subjectId, String subjectTitle, String subjectAbb,
                                  int subjectHasImage, String subjectImageLink, int streamId, String streamTitle,
                                  String streamAbb, int streamHasImage, String streamImageLink, int courseId,
                                  String courseTitle, String courseAbb, int courseHasImage, String courseImageLink,
                                  int courseYearId, String courseYearTitle, String courseYearAbb, int courseYearHasImage,
                                  String courseYearImageLink, int hasCourseSem, int courseSemId, String courseSemTitle,
                                  String courseSemAbb, int courseSemHasImage, String courseSemImageLink, int hasCourseUnit,
                                  int courseUnitId, String courseUnitTitle, String courseUnitAbb, int courseUnitHasImage,
                                  String courseUnitImageLink, double salaryPerLectureMinimum, double salaryPerLectureMaximum,
                                  int expYearsMin, int expYearsMax, String startTime, String endTime, int numberOfHours,
                                  String localAddress, int isClosed, String dateClosed, int numberOfApplicants,
                                  String vacancyType, int isSchool, int isPrimeSchool, int schoolId, String schoolTitle,
                                  int schoolHasImage, String schoolImageLink, String schoolAbb, int vacancyHasImage,
                                  String vacancyImageLink,int isCreator,int hasAppliedToTheVacancy) {
        this.vacancyId = vacancyId;
        this.vacancyTitle = vacancyTitle;
        this.vacancyDescription = vacancyDescription;
        this.isDeleted = isDeleted;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.subjectId = subjectId;
        this.subjectTitle = subjectTitle;
        this.subjectAbb = subjectAbb;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.streamId = streamId;
        this.streamTitle = streamTitle;
        this.streamAbb = streamAbb;
        this.streamHasImage = streamHasImage;
        this.streamImageLink = streamImageLink;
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
        this.hasCourseSem = hasCourseSem;
        this.courseSemId = courseSemId;
        this.courseSemTitle = courseSemTitle;
        this.courseSemAbb = courseSemAbb;
        this.courseSemHasImage = courseSemHasImage;
        this.courseSemImageLink = courseSemImageLink;
        this.hasCourseUnit = hasCourseUnit;
        this.courseUnitId = courseUnitId;
        this.courseUnitTitle = courseUnitTitle;
        this.courseUnitAbb = courseUnitAbb;
        this.courseUnitHasImage = courseUnitHasImage;
        this.courseUnitImageLink = courseUnitImageLink;
        this.salaryPerLectureMinimum = salaryPerLectureMinimum;
        this.salaryPerLectureMaximum = salaryPerLectureMaximum;
        this.expYearsMin = expYearsMin;
        this.expYearsMax = expYearsMax;
        this.startTime = startTime;
        this.endTime = endTime;
        this.numberOfHours = numberOfHours;
        this.localAddress = localAddress;
        this.isClosed = isClosed;
        this.dateClosed = dateClosed;
        this.numberOfApplicants = numberOfApplicants;
        this.vacancyType = vacancyType;
        this.isSchool = isSchool;
        this.isPrimeSchool = isPrimeSchool;
        this.schoolId = schoolId;
        this.schoolTitle = schoolTitle;
        this.schoolHasImage = schoolHasImage;
        this.schoolImageLink = schoolImageLink;
        this.schoolAbb = schoolAbb;
        this.vacancyHasImage = vacancyHasImage;
        this.vacancyImageLink = vacancyImageLink;
        this.isCreator = isCreator;
        this.hasAppliedToTheVacancy = hasAppliedToTheVacancy;
    }

    public int getVacancyId() {
        return vacancyId;
    }

    public String getVacancyTitle() {
        return vacancyTitle;
    }

    public String getVacancyDescription() {
        return vacancyDescription;
    }

    public int getIsDeleted() {
        return isDeleted;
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

    public int getStreamId() {
        return streamId;
    }

    public String getStreamTitle() {
        return streamTitle;
    }

    public String getStreamAbb() {
        return streamAbb;
    }

    public int getStreamHasImage() {
        return streamHasImage;
    }

    public String getStreamImageLink() {
        return streamImageLink;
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

    public int getHasCourseSem() {
        return hasCourseSem;
    }

    public int getCourseSemId() {
        return courseSemId;
    }

    public String getCourseSemTitle() {
        return courseSemTitle;
    }

    public String getCourseSemAbb() {
        return courseSemAbb;
    }

    public int getCourseSemHasImage() {
        return courseSemHasImage;
    }

    public String getCourseSemImageLink() {
        return courseSemImageLink;
    }

    public int getHasCourseUnit() {
        return hasCourseUnit;
    }

    public int getCourseUnitId() {
        return courseUnitId;
    }

    public String getCourseUnitTitle() {
        return courseUnitTitle;
    }

    public String getCourseUnitAbb() {
        return courseUnitAbb;
    }

    public int getCourseUnitHasImage() {
        return courseUnitHasImage;
    }

    public String getCourseUnitImageLink() {
        return courseUnitImageLink;
    }

    public double getSalaryPerLectureMinimum() {
        return salaryPerLectureMinimum;
    }

    public double getSalaryPerLectureMaximum() {
        return salaryPerLectureMaximum;
    }

    public int getExpYearsMin() {
        return expYearsMin;
    }

    public int getExpYearsMax() {
        return expYearsMax;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public int getNumberOfHours() {
        return numberOfHours;
    }

    public String getLocalAddress() {
        return localAddress;
    }

    public int getIsClosed() {
        return isClosed;
    }

    public String getDateClosed() {
        return dateClosed;
    }

    public int getNumberOfApplicants() {
        return numberOfApplicants;
    }

    public String getVacancyType() {
        return vacancyType;
    }

    public int getIsSchool() {
        return isSchool;
    }

    public int getIsPrimeSchool() {
        return isPrimeSchool;
    }

    public int getSchoolId() {
        return schoolId;
    }

    public String getSchoolTitle() {
        return schoolTitle;
    }

    public int getSchoolHasImage() {
        return schoolHasImage;
    }

    public String getSchoolImageLink() {
        return schoolImageLink;
    }

    public String getSchoolAbb() {
        return schoolAbb;
    }

    public int getVacancyHasImage() {
        return vacancyHasImage;
    }

    public String getVacancyImageLink() {
        return vacancyImageLink;
    }

    public int getIsCreator() {
        return isCreator;
    }

    public int getHasAppliedToTheVacancy() {
        return hasAppliedToTheVacancy;
    }
}
