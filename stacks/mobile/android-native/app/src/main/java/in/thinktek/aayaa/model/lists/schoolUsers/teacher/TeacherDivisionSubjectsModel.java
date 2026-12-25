package in.thinktek.aayaa.model.lists.schoolUsers.teacher;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class TeacherDivisionSubjectsModel {
    @SerializedName("1")
    private final int subjectId;
    @SerializedName("2")
    private final String subjectTitle;
    @SerializedName("3")
    private final int subjectHasImage;
    @SerializedName("4")
    private final String subjectImageLink;
    @SerializedName("5")
    private final String subjectAbb;
    @SerializedName("6")
    private final int schoolDivId;
    @SerializedName("7")
    private final String divisionName;
    @SerializedName("8")
    private final int divisionHasImage;
    @SerializedName("9")
    private final String divisionImageLink;
    @SerializedName("a")
    private final String divisionAbb;

    public TeacherDivisionSubjectsModel(int subjectId, String subjectTitle, int subjectHasImage,
                                        String subjectImageLink, String subjectAbb,
                                        int schoolDivId, String divisionName, int divisionHasImage,
                                        String divisionImageLink, String divisionAbb) {
        this.subjectId = subjectId;
        this.subjectTitle = subjectTitle;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.subjectAbb = subjectAbb;
        this.schoolDivId = schoolDivId;
        this.divisionName = divisionName;
        this.divisionHasImage = divisionHasImage;
        this.divisionImageLink = divisionImageLink;
        this.divisionAbb = divisionAbb;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public int getSubjectHasImage() {
        return subjectHasImage;
    }

    public String getSubjectImageLink() {
        return subjectImageLink;
    }

    public String getSubjectAbb() {
        return subjectAbb;
    }

    public int getSchoolDivId() {
        return schoolDivId;
    }

    public String getDivisionName() {
        return divisionName;
    }

    public int getDivisionHasImage() {
        return divisionHasImage;
    }

    public String getDivisionImageLink() {
        return divisionImageLink;
    }

    public String getDivisionAbb() {
        return divisionAbb;
    }
}
