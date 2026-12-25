package in.thinktek.aayaa.model.individual.examSection;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class IndividualMainExamResultObjectModel {
    @SerializedName("0")
    private final List<IndividualExamResultModel> listOfIndividualExamResultModel;
    @SerializedName("1")
    private final int classTeacherHasCommented;
    @SerializedName("2")
    private final int resultIsFinal;
    @SerializedName("3")
    private final String classTeacherName;
    @SerializedName("4")
    private final int classTeacherHasImage;
    @SerializedName("5")
    private final String classTeacherImageLink;
    @SerializedName("6")
    private final String classTeacherAbb;
    @SerializedName("7")
    private final String classTeacherCommentTitle;
    @SerializedName("8")
    private final String classTeacherCommentDescription;
    @SerializedName("9")
    private final double overallPercentage;
    @SerializedName("a")
    private final double passingPercentage;
    @SerializedName("b")
    private final double mainResultHighestPercentage;
    @SerializedName("c")
    private final double mainResultAveragePercentage;
    @SerializedName("d")
    private final double mainResultExpectedPercentage;
    @SerializedName("e")
    private final double mainResultLowestPercentage;
    @SerializedName("f")
    private final String mainResultStudentEvaluationInWords;

    @SerializedName("g")
    private final String studentRollNumber;
    @SerializedName("h")
    private final String studentImageLink;
    @SerializedName("i")
    private final String studentUserSubAccountType;
    @SerializedName("j")
    private final String studentAbb;
    @SerializedName("k")
    private final String studentFirstName;
    @SerializedName("l")
    private final String studentLastName;
    @SerializedName("m")
    private final int studentHasImage;
    @SerializedName("n")
    private final int numberOfSubjects;
    @SerializedName("o")
    private final String studentRank;

    public IndividualMainExamResultObjectModel(List<IndividualExamResultModel> listOfIndividualExamResultModel, int classTeacherHasCommented,
                                               int resultIsFinal, String classTeacherName, int classTeacherHasImage,
                                               String classTeacherImageLink, String classTeacherAbb, String classTeacherCommentTitle,
                                               String classTeacherCommentDescription, double overallPercentage, double passingPercentage,
                                               double mainResultHighestPercentage, double mainResultAveragePercentage, double mainResultExpectedPercentage,
                                               double mainResultLowestPercentage, String mainResultStudentEvaluationInWords, String studentRollNumber,
                                               String studentImageLink, String studentUserSubAccountType, String studentAbb, String studentFirstName,
                                               String studentLastName, int studentHasImage, int numberOfSubjects, String studentRank) {
        this.listOfIndividualExamResultModel = listOfIndividualExamResultModel;
        this.classTeacherHasCommented = classTeacherHasCommented;
        this.resultIsFinal = resultIsFinal;
        this.classTeacherName = classTeacherName;
        this.classTeacherHasImage = classTeacherHasImage;
        this.classTeacherImageLink = classTeacherImageLink;
        this.classTeacherAbb = classTeacherAbb;
        this.classTeacherCommentTitle = classTeacherCommentTitle;
        this.classTeacherCommentDescription = classTeacherCommentDescription;
        this.overallPercentage = overallPercentage;
        this.passingPercentage = passingPercentage;
        this.mainResultHighestPercentage = mainResultHighestPercentage;
        this.mainResultAveragePercentage = mainResultAveragePercentage;
        this.mainResultExpectedPercentage = mainResultExpectedPercentage;
        this.mainResultLowestPercentage = mainResultLowestPercentage;
        this.mainResultStudentEvaluationInWords = mainResultStudentEvaluationInWords;
        this.studentRollNumber = studentRollNumber;
        this.studentImageLink = studentImageLink;
        this.studentUserSubAccountType = studentUserSubAccountType;
        this.studentAbb = studentAbb;
        this.studentFirstName = studentFirstName;
        this.studentLastName = studentLastName;
        this.studentHasImage = studentHasImage;
        this.numberOfSubjects = numberOfSubjects;
        this.studentRank = studentRank;
    }

    public List<IndividualExamResultModel> getListOfIndividualExamResultModel() {
        return listOfIndividualExamResultModel;
    }

    public int getClassTeacherHasCommented() {
        return classTeacherHasCommented;
    }

    public int getResultIsFinal() {
        return resultIsFinal;
    }

    public String getClassTeacherName() {
        return classTeacherName;
    }

    public int getClassTeacherHasImage() {
        return classTeacherHasImage;
    }

    public String getClassTeacherImageLink() {
        return classTeacherImageLink;
    }

    public String getClassTeacherAbb() {
        return classTeacherAbb;
    }

    public String getClassTeacherCommentTitle() {
        return classTeacherCommentTitle;
    }

    public String getClassTeacherCommentDescription() {
        return classTeacherCommentDescription;
    }

    public double getOverallPercentage() {
        return overallPercentage;
    }

    public double getPassingPercentage() {
        return passingPercentage;
    }

    public double getMainResultHighestPercentage() {
        return mainResultHighestPercentage;
    }

    public double getMainResultAveragePercentage() {
        return mainResultAveragePercentage;
    }

    public double getMainResultExpectedPercentage() {
        return mainResultExpectedPercentage;
    }

    public double getMainResultLowestPercentage() {
        return mainResultLowestPercentage;
    }

    public String getMainResultStudentEvaluationInWords() {
        return mainResultStudentEvaluationInWords;
    }

    public String getStudentRollNumber() {
        return studentRollNumber;
    }

    public String getStudentImageLink() {
        return studentImageLink;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public String getStudentAbb() {
        return studentAbb;
    }

    public String getStudentFirstName() {
        return studentFirstName;
    }

    public String getStudentLastName() {
        return studentLastName;
    }

    public int getStudentHasImage() {
        return studentHasImage;
    }

    public int getNumberOfSubjects() {
        return numberOfSubjects;
    }

    public String getStudentRank() {
        return studentRank;
    }
}
