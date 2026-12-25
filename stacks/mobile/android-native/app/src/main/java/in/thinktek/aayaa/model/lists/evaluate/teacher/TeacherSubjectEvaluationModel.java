package in.thinktek.aayaa.model.lists.evaluate.teacher;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 30-08-2016.
 */

public class TeacherSubjectEvaluationModel {
    @SerializedName("1")
    private final String teacherFirstName;
    @SerializedName("2")
    private final String subjectTitle;
    @SerializedName("3")
    private final String divisionName;
    @SerializedName("4")
    private final String className;
    @SerializedName("5")
    private final double classExceptionalPercentage;
    @SerializedName("6")
    private final double classHighPercentage;
    @SerializedName("7")
    private final double classAboveAveragePercentage;
    @SerializedName("8")
    private final double classAveragePercentage;
    @SerializedName("9")
    private final double classBelowAveragePercentage;
    @SerializedName("a")
    private final double classLowPercentage;
    @SerializedName("b")
    private final double divisionExceptionalPercentage;
    @SerializedName("c")
    private final double divisionHighPercentage;
    @SerializedName("d")
    private final double divisionAboveAveragePercentage;
    @SerializedName("e")
    private final double divisionAveragePercentage;
    @SerializedName("f")
    private final double divisionBelowAveragePercentage;
    @SerializedName("g")
    private final double divisionLowPercentage;
    @SerializedName("h")
    private final double ayaExceptionalPercentage;
    @SerializedName("i")
    private final double ayaHighPercentage;
    @SerializedName("j")
    private final double ayaAboveAveragePercentage;
    @SerializedName("k")
    private final double ayaAveragePercentage;
    @SerializedName("l")
    private final double ayaBelowAveragePercentage;
    @SerializedName("m")
    private final double ayaLowPercentage;

    public TeacherSubjectEvaluationModel(String teacherFirstName, String subjectTitle, String divisionName,
                                         String className, double classExceptionalPercentage,
                                         double classHighPercentage, double classAboveAveragePercentage,
                                         double classAveragePercentage, double classBelowAveragePercentage,
                                         double classLowPercentage, double divisionExceptionalPercentage,
                                         double divisionHighPercentage, double divisionAboveAveragePercentage,
                                         double divisionAveragePercentage, double divisionBelowAveragePercentage,
                                         double divisionLowPercentage, double ayaExceptionalPercentage,
                                         double ayaHighPercentage, double ayaAboveAveragePercentage,
                                         double ayaAveragePercentage, double ayaBelowAveragePercentage,
                                         double ayaLowPercentage) {
        this.teacherFirstName = teacherFirstName;
        this.subjectTitle = subjectTitle;
        this.divisionName = divisionName;
        this.className = className;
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
    }

    public String getTeacherFirstName() {
        return teacherFirstName;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public String getDivisionName() {
        return divisionName;
    }

    public String getClassName() {
        return className;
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
}