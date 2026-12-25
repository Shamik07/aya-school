package in.thinktek.aayaa.model.lists.desk;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class SubjectsDivisionsTeachersModel {
    @SerializedName("1")
    private final int subjectId;
    @SerializedName("2")
    private final int schoolDivId;
    @SerializedName("3")
    private final int teacherId;
    @SerializedName("4")
    private final String subjectTitle;
    @SerializedName("5")
    private final String schoolDivisionName;
    @SerializedName("6")
    private final String teacherName;

    public SubjectsDivisionsTeachersModel(int subjectId, int schoolDivId,
                                          int teacherId, String subjectTitle,
                                          String schoolDivisionName, String teacherName) {
        this.subjectId = subjectId;
        this.schoolDivId = schoolDivId;
        this.teacherId = teacherId;
        this.subjectTitle = subjectTitle;
        this.schoolDivisionName = schoolDivisionName;
        this.teacherName = teacherName;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public int getSchoolDivId() {
        return schoolDivId;
    }

    public int getTeacherId() {
        return teacherId;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public String getSchoolDivisionName() {
        return schoolDivisionName;
    }

    public String getTeacherName() {
        return teacherName;
    }
}
