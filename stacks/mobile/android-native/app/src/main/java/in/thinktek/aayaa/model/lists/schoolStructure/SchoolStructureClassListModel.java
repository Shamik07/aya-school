package in.thinktek.aayaa.model.lists.schoolStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolStructureClassListModel {
    @SerializedName("1")
    private final int schoolClassId;
    @SerializedName("2")
    private final String schoolClassHeaderType;
    @SerializedName("3")
    private final String schoolClassName;
    @SerializedName("4")
    private final int schoolClassHasImage;
    @SerializedName("5")
    private final String schoolClassImage;
    @SerializedName("6")
    private final String schoolClassAbb;
    @SerializedName("7")
    private final String numberOfDivisions;
    @SerializedName("8")
    private final int numberOfStudents;
    @SerializedName("9")
    private final String numberOfTeachers;
    @SerializedName("a")
    private final int hasStudentChat;
    @SerializedName("b")
    private final int hasGuardianChat;
    @SerializedName("c")
    private final String expiringOn;
    @SerializedName("d")
    private final int isClassExpired;

    public SchoolStructureClassListModel(int schoolClassId, String schoolClassHeaderType, String schoolClassName,
                                         int schoolClassHasImage, String schoolClassImage,
                                         String schoolClassAbb, String numberOfDivisions, int numberOfStudents,
                                         String numberOfTeachers, int hasStudentChat, int hasGuardianChat,
                                         String expiringOn, int isClassExpired) {
        this.schoolClassId = schoolClassId;
        this.schoolClassHeaderType = schoolClassHeaderType;
        this.schoolClassName = schoolClassName;
        this.schoolClassHasImage = schoolClassHasImage;
        this.schoolClassImage = schoolClassImage;
        this.schoolClassAbb = schoolClassAbb;
        this.numberOfDivisions = numberOfDivisions;
        this.numberOfStudents = numberOfStudents;
        this.numberOfTeachers = numberOfTeachers;
        this.hasStudentChat = hasStudentChat;
        this.hasGuardianChat = hasGuardianChat;
        this.expiringOn = expiringOn;
        this.isClassExpired = isClassExpired;
    }

    public int getSchoolClassId() {
        return schoolClassId;
    }

    public String getSchoolClassHeaderType() {
        return schoolClassHeaderType;
    }

    public String getSchoolClassName() {
        return schoolClassName;
    }

    public int getSchoolClassHasImage() {
        return schoolClassHasImage;
    }

    public String getSchoolClassImage() {
        return schoolClassImage;
    }

    public String getSchoolClassAbb() {
        return schoolClassAbb;
    }

    public String getNumberOfDivisions() {
        return numberOfDivisions;
    }

    public int getNumberOfStudents() {
        return numberOfStudents;
    }

    public String getNumberOfTeachers() {
        return numberOfTeachers;
    }

    public int getHasStudentChat() {
        return hasStudentChat;
    }

    public int getHasGuardianChat() {
        return hasGuardianChat;
    }

    public String getExpiringOn() {
        return expiringOn;
    }

    public int getIsClassExpired() {
        return isClassExpired;
    }
}
