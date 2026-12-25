package in.thinktek.aayaa.model.lists.evaluate.teacher;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 30-08-2016.
 */

public class TeacherFeedbackEvaluationModel {
    @SerializedName("1")
    private final double evaluationTeacher;
    @SerializedName("2")
    private final int totalNumberOfLectures;
    @SerializedName("3")
    private final int totalYesLectures;
    @SerializedName("4")
    private final int totalNumberOfActiveDoubts;
    @SerializedName("5")
    private final int totalNumberOfDoubts;
    @SerializedName("6")
    private final String headerType;
    @SerializedName("7")
    private final String objectName;
    @SerializedName("8")
    private final int objectHasImage;
    @SerializedName("9")
    private final String objectImageLink;
    @SerializedName("a")
    private final String objectAbb;
    @SerializedName("b")
    private final String subjectTitle;

    @SerializedName("c")
    private final double evaluationAverage;
    @SerializedName("d")
    private final double evaluationHighest;
    @SerializedName("e")
    private final double evaluationLowest;

    public TeacherFeedbackEvaluationModel(double evaluationTeacher, int totalNumberOfLectures, int totalYesLectures,
                                          int totalNumberOfActiveDoubts, int totalNumberOfDoubts, String headerType,
                                          String objectName, int objectHasImage, String objectImageLink,
                                          String objectAbb, String subjectTitle, double evaluationAverage,
                                          double evaluationHighest, double evaluationLowest) {
        this.evaluationTeacher = evaluationTeacher;
        this.totalNumberOfLectures = totalNumberOfLectures;
        this.totalYesLectures = totalYesLectures;
        this.totalNumberOfActiveDoubts = totalNumberOfActiveDoubts;
        this.totalNumberOfDoubts = totalNumberOfDoubts;
        this.headerType = headerType;
        this.objectName = objectName;
        this.objectHasImage = objectHasImage;
        this.objectImageLink = objectImageLink;
        this.objectAbb = objectAbb;
        this.subjectTitle = subjectTitle;
        this.evaluationAverage = evaluationAverage;
        this.evaluationHighest = evaluationHighest;
        this.evaluationLowest = evaluationLowest;
    }

    public double getEvaluationTeacher() {
        return evaluationTeacher;
    }

    public int getTotalNumberOfLectures() {
        return totalNumberOfLectures;
    }

    public int getTotalYesLectures() {
        return totalYesLectures;
    }

    public int getTotalNumberOfActiveDoubts() {
        return totalNumberOfActiveDoubts;
    }

    public int getTotalNumberOfDoubts() {
        return totalNumberOfDoubts;
    }

    public String getHeaderType() {
        return headerType;
    }

    public String getObjectName() {
        return objectName;
    }

    public int getObjectHasImage() {
        return objectHasImage;
    }

    public String getObjectImageLink() {
        return objectImageLink;
    }

    public String getObjectAbb() {
        return objectAbb;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public double getEvaluationAverage() {
        return evaluationAverage;
    }

    public double getEvaluationHighest() {
        return evaluationHighest;
    }

    public double getEvaluationLowest() {
        return evaluationLowest;
    }
}