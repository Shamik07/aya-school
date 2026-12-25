package in.thinktek.aayaa.model.lists.appStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class AppStructureSubjectsModel {

    @SerializedName("1")
    private final int subjectId;
    @SerializedName("2")
    private final String subjectTitle;
    @SerializedName("3")
    private final String subjectAbb;
    @SerializedName("4")
    private final int subjectHasImage;
    @SerializedName("5")
    private final String subjectImageLink;

    @SerializedName("6")
    private final String courseTitle;
    @SerializedName("7")
    private final String courseYearTitle;
    @SerializedName("8")
    private final int courseHasSem;
    @SerializedName("9")
    private final String courseSemTitle;

    @SerializedName("a")
    private final int courseHasUnit;
    @SerializedName("b")
    private final String courseUnitTitle;
    @SerializedName("c")
    private final int numberOfChapters;

    public AppStructureSubjectsModel(int subjectId, String subjectTitle, String subjectAbb,
                                     int subjectHasImage, String subjectImageLink, String courseTitle,
                                     String courseYearTitle, int courseHasSem, String courseSemTitle,
                                     int courseHasUnit, String courseUnitTitle,
                                     int numberOfChapters) {
        this.subjectId = subjectId;
        this.subjectTitle = subjectTitle;
        this.subjectAbb = subjectAbb;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.courseTitle = courseTitle;
        this.courseYearTitle = courseYearTitle;
        this.courseHasSem = courseHasSem;
        this.courseSemTitle = courseSemTitle;
        this.courseHasUnit = courseHasUnit;
        this.courseUnitTitle = courseUnitTitle;
        this.numberOfChapters = numberOfChapters;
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

    public String getCourseTitle() {
        return courseTitle;
    }

    public String getCourseYearTitle() {
        return courseYearTitle;
    }

    public int getCourseHasSem() {
        return courseHasSem;
    }

    public String getCourseSemTitle() {
        return courseSemTitle;
    }

    public int getCourseHasUnit() {
        return courseHasUnit;
    }

    public String getCourseUnitTitle() {
        return courseUnitTitle;
    }

    public int getNumberOfChapters() {
        return numberOfChapters;
    }
}
