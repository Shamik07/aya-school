package in.thinktek.aayaa.model.lists.guest.teacher;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestTeacherSubjectModel {
    @SerializedName("1")
    private final int guestTeacherSubjectId;
    @SerializedName("2")
    private final String subjectTitle;
    @SerializedName("3")
    private final int subjectHasImage;
    @SerializedName("4")
    private final String subjectImageLink;
    @SerializedName("5")
    private final String subjectAbb;
    @SerializedName("6")
    private final int exp;
    @SerializedName("7")
    private final double salaryPerLecture;

    public GuestTeacherSubjectModel(int guestTeacherSubjectId, String subjectTitle, int subjectHasImage,
                                    String subjectImageLink, String subjectAbb, int exp,
                                    double salaryPerLecture) {
        this.guestTeacherSubjectId = guestTeacherSubjectId;
        this.subjectTitle = subjectTitle;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.subjectAbb = subjectAbb;
        this.exp = exp;
        this.salaryPerLecture = salaryPerLecture;
    }

    public int getGuestTeacherSubjectId() {
        return guestTeacherSubjectId;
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

    public int getExp() {
        return exp;
    }

    public double getSalaryPerLecture() {
        return salaryPerLecture;
    }
}
