package in.thinktek.aayaa.model.lists.examSection.list.examCoach;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ExamCoachEvaluateListOfStudentsModel {
    @SerializedName("1")
    private final int evaluateStudentId;
    @SerializedName("2")
    private final String studentRollNumber;
    @SerializedName("3")
    private final String studentUserSubAccountType;
    @SerializedName("4")
    private final String studentUserName;
    @SerializedName("5")
    private final String studentUserAbb;
    @SerializedName("6")
    private final int studentUserHasImage;
    @SerializedName("7")
    private final String studentUserImageLink;

    @SerializedName("8")
    private final int studentLevel;
    @SerializedName("9")
    private final int studentAverage;
    @SerializedName("a")
    private final int autoSet;

    public ExamCoachEvaluateListOfStudentsModel(int evaluateStudentId, String studentRollNumber,
                                                String studentUserSubAccountType, String studentUserName,
                                                String studentUserAbb, int studentUserHasImage,
                                                String studentUserImageLink, int studentLevel,
                                                int studentAverage, int autoSet) {
        this.evaluateStudentId = evaluateStudentId;
        this.studentRollNumber = studentRollNumber;
        this.studentUserSubAccountType = studentUserSubAccountType;
        this.studentUserName = studentUserName;
        this.studentUserAbb = studentUserAbb;
        this.studentUserHasImage = studentUserHasImage;
        this.studentUserImageLink = studentUserImageLink;
        this.studentLevel = studentLevel;
        this.studentAverage = studentAverage;
        this.autoSet = autoSet;
    }

    public int getEvaluateStudentId() {
        return evaluateStudentId;
    }

    public String getStudentRollNumber() {
        return studentRollNumber;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public String getStudentUserName() {
        return studentUserName;
    }

    public String getStudentUserAbb() {
        return studentUserAbb;
    }

    public int getStudentUserHasImage() {
        return studentUserHasImage;
    }

    public String getStudentUserImageLink() {
        return studentUserImageLink;
    }

    public int getStudentLevel() {
        return studentLevel;
    }

    public int getStudentAverage() {
        return studentAverage;
    }

    public int getAutoSet() {
        return autoSet;
    }
}

