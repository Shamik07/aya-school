package in.thinktek.aayaa.model.lists.appStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class AppStructureChaptersModel {
    @SerializedName("1")
    private final int chapterId;
    @SerializedName("2")
    private final String chapterTitle;
    @SerializedName("3")
    private final int chapterPosition;

    @SerializedName("4")
    private final String subjectTitle;
    @SerializedName("5")
    private final String subjectAbb;
    @SerializedName("6")
    private final int subjectHasImage;
    @SerializedName("7")
    private final String subjectImageLink;

    @SerializedName("8")
    private final String courseYearTitle;
    @SerializedName("9")
    private final String courseTitle;

    public AppStructureChaptersModel(int chapterId, String chapterTitle,
                                     int chapterPosition, String subjectTitle,
                                     String subjectAbb, int subjectHasImage,
                                     String subjectImageLink, String courseYearTitle,
                                     String courseTitle) {
        this.chapterId = chapterId;
        this.chapterTitle = chapterTitle;
        this.chapterPosition = chapterPosition;
        this.subjectTitle = subjectTitle;
        this.subjectAbb = subjectAbb;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.courseYearTitle = courseYearTitle;
        this.courseTitle = courseTitle;
    }

    public int getChapterId() {
        return chapterId;
    }

    public String getChapterTitle() {
        return chapterTitle;
    }

    public int getChapterPosition() {
        return chapterPosition;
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

    public String getCourseYearTitle() {
        return courseYearTitle;
    }

    public String getCourseTitle() {
        return courseTitle;
    }
}
