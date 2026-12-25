package in.thinktek.aayaa.model.lists.schoolUsers.student;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class StudentSubjectsModel {
    @SerializedName("1")
    private final int subjectStudentId;
    @SerializedName("2")
    private final String subjectTitle;
    @SerializedName("3")
    private final int subjectIsOptional;
    @SerializedName("4")
    private final int subjectHasImage;
    @SerializedName("5")
    private final String subjectImageLink;
    @SerializedName("6")
    private final String subjectAbb;
    @SerializedName("7")
    private final int isDeleted;

    public StudentSubjectsModel(int subjectStudentId, String subjectTitle, int subjectIsOptional,
                                int subjectHasImage, String subjectImageLink,
                                String subjectAbb, int isDeleted) {
        this.subjectStudentId = subjectStudentId;
        this.subjectTitle = subjectTitle;
        this.subjectIsOptional = subjectIsOptional;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.subjectAbb = subjectAbb;
        this.isDeleted = isDeleted;
    }

    public int getSubjectStudentId() {
        return subjectStudentId;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public int getSubjectIsOptional() {
        return subjectIsOptional;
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

    public int getIsDeleted() {
        return isDeleted;
    }
}
