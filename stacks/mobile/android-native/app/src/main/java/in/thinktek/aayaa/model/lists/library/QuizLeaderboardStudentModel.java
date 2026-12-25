package in.thinktek.aayaa.model.lists.library;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class QuizLeaderboardStudentModel {
    @SerializedName("1")
    private final String schoolDivTag;
    @SerializedName("2")
    private final String rank;
    @SerializedName("3")
    private final int points;
    @SerializedName("4")
    private final int studentUserPrimeId;
    @SerializedName("5")
    private final int studentId;
    @SerializedName("6")
    private final String studentUserSubAccountType;
    @SerializedName("7")
    private final String studentName;
    @SerializedName("8")
    private final int studentHasImage;
    @SerializedName("9")
    private final String studentImageLink;
    @SerializedName("a")
    private final String studentAbb;

    public QuizLeaderboardStudentModel(String schoolDivTag, String rank, int points,
                                       int studentUserPrimeId, int studentId, String studentUserSubAccountType,
                                       String studentName, int studentHasImage,
                                       String studentImageLink, String studentAbb) {
        this.schoolDivTag = schoolDivTag;
        this.rank = rank;
        this.points = points;
        this.studentUserPrimeId = studentUserPrimeId;
        this.studentId = studentId;
        this.studentUserSubAccountType = studentUserSubAccountType;
        this.studentName = studentName;
        this.studentHasImage = studentHasImage;
        this.studentImageLink = studentImageLink;
        this.studentAbb = studentAbb;
    }

    public String getSchoolDivTag() {
        return schoolDivTag;
    }

    public String getRank() {
        return rank;
    }

    public int getPoints() {
        return points;
    }

    public int getStudentUserPrimeId() {
        return studentUserPrimeId;
    }

    public int getStudentId() {
        return studentId;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public String getStudentName() {
        return studentName;
    }

    public int getStudentHasImage() {
        return studentHasImage;
    }

    public String getStudentImageLink() {
        return studentImageLink;
    }

    public String getStudentAbb() {
        return studentAbb;
    }
}
