package in.thinktek.aayaa.model.individual.manageContent;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualBookModel {
    @SerializedName("1")
    private final String title;
    @SerializedName("2")
    private final String description;
    @SerializedName("3")
    private final String author;
    @SerializedName("4")
    private final String bookLink;

    @SerializedName("5")
    private final String bookStoreId;
    @SerializedName("6")
    private final String imageLink;
    @SerializedName("7")
    private final int isPublic;
    @SerializedName("8")
    private final int clickCount;

    @SerializedName("9")
    private final int isDeleted;

    @SerializedName("a")
    private final String createdByUserName;
    @SerializedName("b")
    private final int createdByUserHasImage;
    @SerializedName("c")
    private final String createdByUserImageLink;
    @SerializedName("d")
    private final String createdByUserAbb;
    @SerializedName("e")
    private final String createdByUserSubAccountType;
    @SerializedName("f")
    private final String dateCreated;
    @SerializedName("g")
    private final String dateModified;

    @SerializedName("h")
    private final int subjectId;
    @SerializedName("i")
    private final String subjectTitle;
    @SerializedName("j")
    private final String subjectAbb;
    @SerializedName("k")
    private final int subjectHasImage;
    @SerializedName("l")
    private final String subjectImageLink;

    @SerializedName("m")
    private final int streamId;
    @SerializedName("n")
    private final String streamTitle;
    @SerializedName("o")
    private final String streamAbb;
    @SerializedName("p")
    private final int streamHasImage;
    @SerializedName("q")
    private final String streamImageLink;

    @SerializedName("r")
    private final int courseId;
    @SerializedName("s")
    private final String courseTitle;
    @SerializedName("t")
    private final String courseAbb;
    @SerializedName("u")
    private final int courseHasImage;
    @SerializedName("v")
    private final String courseImageLink;

    @SerializedName("w")
    private final int courseYearId;
    @SerializedName("x")
    private final String courseYearTitle;
    @SerializedName("y")
    private final String courseYearAbb;
    @SerializedName("z")
    private final int courseYearHasImage;
    @SerializedName("a1")
    private final String courseYearImageLink;

    @SerializedName("a2")
    private final int hasCourseSem;
    @SerializedName("a3")
    private final int courseSemId;
    @SerializedName("a4")
    private final String courseSemTitle;
    @SerializedName("a5")
    private final String courseSemAbb;
    @SerializedName("a6")
    private final int courseSemHasImage;
    @SerializedName("a7")
    private final String courseSemImageLink;

    @SerializedName("a8")
    private final int hasCourseUnit;
    @SerializedName("a9")
    private final int courseUnitId;
    @SerializedName("b1")
    private final String courseUnitTitle;
    @SerializedName("b2")
    private final String courseUnitAbb;
    @SerializedName("b3")
    private final int courseUnitHasImage;
    @SerializedName("b4")
    private final String courseUnitImageLink;

    @SerializedName("b5")
    private final String numberOfPages;

    @SerializedName("b6")
    private final int schoolId;
    @SerializedName("b7")
    private final String schoolTitle;
    @SerializedName("b8")
    private final int schoolHasImage;
    @SerializedName("b9")
    private final String schoolImageLink;
    @SerializedName("c1")
    private final String schoolAbb;

    public IndividualBookModel(String title, String description, String author,
                               String bookLink, String bookStoreId, String imageLink,
                               int isPublic, int clickCount, int isDeleted,
                               String createdByUserName, int createdByUserHasImage,
                               String createdByUserImageLink, String createdByUserAbb,
                               String createdByUserSubAccountType, String dateCreated,
                               String dateModified, int subjectId, String subjectTitle,
                               String subjectAbb, int subjectHasImage, String subjectImageLink,
                               int streamId, String streamTitle, String streamAbb,
                               int streamHasImage, String streamImageLink, int courseId,
                               String courseTitle, String courseAbb, int courseHasImage,
                               String courseImageLink, int courseYearId, String courseYearTitle,
                               String courseYearAbb, int courseYearHasImage, String courseYearImageLink,
                               int hasCourseSem, int courseSemId, String courseSemTitle,
                               String courseSemAbb, int courseSemHasImage, String courseSemImageLink,
                               int hasCourseUnit, int courseUnitId, String courseUnitTitle,
                               String courseUnitAbb, int courseUnitHasImage,
                               String courseUnitImageLink, String numberOfPages,int schoolId,
                               String schoolTitle,int schoolHasImage,String schoolImageLink,
                               String schoolAbb) {
        this.title = title;
        this.description = description;
        this.author = author;
        this.bookLink = bookLink;
        this.bookStoreId = bookStoreId;
        this.imageLink = imageLink;
        this.isPublic = isPublic;
        this.clickCount = clickCount;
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
        this.numberOfPages = numberOfPages;
        this.schoolId = schoolId;
        this.schoolTitle = schoolTitle;
        this.schoolHasImage = schoolHasImage;
        this.schoolImageLink = schoolImageLink;
        this.schoolAbb = schoolAbb;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public String getAuthor() {
        return author;
    }

    public String getBookLink() {
        return bookLink;
    }

    public String getBookStoreId() {
        return bookStoreId;
    }

    public String getImageLink() {
        return imageLink;
    }

    public int getIsPublic() {
        return isPublic;
    }

    public int getClickCount() {
        return clickCount;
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

    public String getNumberOfPages() {
        return numberOfPages;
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
}
