package in.thinktek.aayaa.model.lists.evaluate.student;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 30-08-2016.
 */

public class StudentSubjectEvaluationModel {
    @SerializedName("0")
    private final String studentFirstName;
    @SerializedName("1")
    private final String subjectTitle;
    @SerializedName("2")
    private final int studentLevel;
    @SerializedName("3")
    private final int studentAverage;
    @SerializedName("4")
    private final double classExceptionalPercentage;
    @SerializedName("5")
    private final double classHighPercentage;
    @SerializedName("6")
    private final double classAboveAveragePercentage;
    @SerializedName("7")
    private final double classAveragePercentage;
    @SerializedName("8")
    private final double classBelowAveragePercentage;
    @SerializedName("9")
    private final double classLowPercentage;
    @SerializedName("a")
    private final double divisionExceptionalPercentage;
    @SerializedName("b")
    private final double divisionHighPercentage;
    @SerializedName("c")
    private final double divisionAboveAveragePercentage;
    @SerializedName("d")
    private final double divisionAveragePercentage;
    @SerializedName("e")
    private final double divisionBelowAveragePercentage;
    @SerializedName("f")
    private final double divisionLowPercentage;
    @SerializedName("g")
    private final double ayaExceptionalPercentage;
    @SerializedName("h")
    private final double ayaHighPercentage;
    @SerializedName("i")
    private final double ayaAboveAveragePercentage;
    @SerializedName("j")
    private final double ayaAveragePercentage;
    @SerializedName("k")
    private final double ayaBelowAveragePercentage;
    @SerializedName("l")
    private final double ayaLowPercentage;

    @SerializedName("m")
    private final int goalsSet;
    @SerializedName("n")
    private final int predicted;
    @SerializedName("o")
    private final int target;
    @SerializedName("p")
    private final int studentGoalId;

    public StudentSubjectEvaluationModel(String studentFirstName, String subjectTitle, int studentLevel, int studentAverage,
                                         double classExceptionalPercentage, double classHighPercentage, double classAboveAveragePercentage,
                                         double classAveragePercentage, double classBelowAveragePercentage, double classLowPercentage,
                                         double divisionExceptionalPercentage, double divisionHighPercentage, double divisionAboveAveragePercentage,
                                         double divisionAveragePercentage, double divisionBelowAveragePercentage, double divisionLowPercentage,
                                         double ayaExceptionalPercentage, double ayaHighPercentage, double ayaAboveAveragePercentage,
                                         double ayaAveragePercentage, double ayaBelowAveragePercentage, double ayaLowPercentage,
                                         int goalsSet, int predicted, int target,  int studentGoalId) {
        this.studentFirstName = studentFirstName;
        this.subjectTitle = subjectTitle;
        this.studentLevel = studentLevel;
        this.studentAverage = studentAverage;
        this.classExceptionalPercentage = classExceptionalPercentage;
        this.classHighPercentage = classHighPercentage;
        this.classAboveAveragePercentage = classAboveAveragePercentage;
        this.classAveragePercentage = classAveragePercentage;
        this.classBelowAveragePercentage = classBelowAveragePercentage;
        this.classLowPercentage = classLowPercentage;
        this.divisionExceptionalPercentage = divisionExceptionalPercentage;
        this.divisionHighPercentage = divisionHighPercentage;
        this.divisionAboveAveragePercentage = divisionAboveAveragePercentage;
        this.divisionAveragePercentage = divisionAveragePercentage;
        this.divisionBelowAveragePercentage = divisionBelowAveragePercentage;
        this.divisionLowPercentage = divisionLowPercentage;
        this.ayaExceptionalPercentage = ayaExceptionalPercentage;
        this.ayaHighPercentage = ayaHighPercentage;
        this.ayaAboveAveragePercentage = ayaAboveAveragePercentage;
        this.ayaAveragePercentage = ayaAveragePercentage;
        this.ayaBelowAveragePercentage = ayaBelowAveragePercentage;
        this.ayaLowPercentage = ayaLowPercentage;
        this.goalsSet = goalsSet;
        this.predicted = predicted;
        this.target = target;
        this.studentGoalId = studentGoalId;
    }

    public String getStudentFirstName() {
        return studentFirstName;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public int getStudentLevel() {
        return studentLevel;
    }

    public int getStudentAverage() {
        return studentAverage;
    }

    public double getClassExceptionalPercentage() {
        return classExceptionalPercentage;
    }

    public double getClassHighPercentage() {
        return classHighPercentage;
    }

    public double getClassAboveAveragePercentage() {
        return classAboveAveragePercentage;
    }

    public double getClassAveragePercentage() {
        return classAveragePercentage;
    }

    public double getClassBelowAveragePercentage() {
        return classBelowAveragePercentage;
    }

    public double getClassLowPercentage() {
        return classLowPercentage;
    }

    public double getDivisionExceptionalPercentage() {
        return divisionExceptionalPercentage;
    }

    public double getDivisionHighPercentage() {
        return divisionHighPercentage;
    }

    public double getDivisionAboveAveragePercentage() {
        return divisionAboveAveragePercentage;
    }

    public double getDivisionAveragePercentage() {
        return divisionAveragePercentage;
    }

    public double getDivisionBelowAveragePercentage() {
        return divisionBelowAveragePercentage;
    }

    public double getDivisionLowPercentage() {
        return divisionLowPercentage;
    }

    public double getAyaExceptionalPercentage() {
        return ayaExceptionalPercentage;
    }

    public double getAyaHighPercentage() {
        return ayaHighPercentage;
    }

    public double getAyaAboveAveragePercentage() {
        return ayaAboveAveragePercentage;
    }

    public double getAyaAveragePercentage() {
        return ayaAveragePercentage;
    }

    public double getAyaBelowAveragePercentage() {
        return ayaBelowAveragePercentage;
    }

    public double getAyaLowPercentage() {
        return ayaLowPercentage;
    }

    public int getGoalsSet() {
        return goalsSet;
    }

    public int getPredicted() {
        return predicted;
    }

    public int getTarget() {
        return target;
    }

    public int getStudentGoalId() {
        return studentGoalId;
    }
}