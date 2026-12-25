package in.thinktek.aayaa.model.lists.alumniManagement;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class AlumniManagementYearModel {
    @SerializedName("1")
    private final int exStudentClassId;
    @SerializedName("2")
    private final String exStudentClassName;
    @SerializedName("3")
    private final String exStudentClassAbb;
    @SerializedName("4")
    private final int exStudentClassHasImage;
    @SerializedName("5")
    private final String exStudentClassImageLink;
    @SerializedName("6")
    private final int numberOfExStudents;
    @SerializedName("7")
    private final String numberOfExStudentDivisions;

    @SerializedName("8")
    private final int hasExStudentClassChatRoom;
    @SerializedName("9")
    private final String exStudentClassChatRoom;

    public AlumniManagementYearModel(int exStudentClassId, String exStudentClassName, String exStudentClassAbb,
                                     int exStudentClassHasImage, String exStudentClassImageLink, int numberOfExStudents,
                                     String numberOfExStudentDivisions, int hasExStudentClassChatRoom,
                                     String exStudentClassChatRoom) {
        this.exStudentClassId = exStudentClassId;
        this.exStudentClassName = exStudentClassName;
        this.exStudentClassAbb = exStudentClassAbb;
        this.exStudentClassHasImage = exStudentClassHasImage;
        this.exStudentClassImageLink = exStudentClassImageLink;
        this.numberOfExStudents = numberOfExStudents;
        this.numberOfExStudentDivisions = numberOfExStudentDivisions;
        this.hasExStudentClassChatRoom = hasExStudentClassChatRoom;
        this.exStudentClassChatRoom = exStudentClassChatRoom;
    }

    public int getExStudentClassId() {
        return exStudentClassId;
    }

    public String getExStudentClassName() {
        return exStudentClassName;
    }

    public String getExStudentClassAbb() {
        return exStudentClassAbb;
    }

    public int getExStudentClassHasImage() {
        return exStudentClassHasImage;
    }

    public String getExStudentClassImageLink() {
        return exStudentClassImageLink;
    }

    public int getNumberOfExStudents() {
        return numberOfExStudents;
    }

    public String getNumberOfExStudentDivisions() {
        return numberOfExStudentDivisions;
    }

    public int getHasExStudentClassChatRoom() {
        return hasExStudentClassChatRoom;
    }

    public String getExStudentClassChatRoom() {
        return exStudentClassChatRoom;
    }
}
