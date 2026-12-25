package in.thinktek.aayaa.model.lists.schoolUsers.teacher;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class TeacherSubjectsModel {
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

    public TeacherSubjectsModel(int subjectId, String subjectTitle, int subjectHasImage,
                                String subjectImageLink, String subjectAbb) {
        this.subjectId = subjectId;
        this.subjectTitle = subjectTitle;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.subjectAbb = subjectAbb;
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
}
