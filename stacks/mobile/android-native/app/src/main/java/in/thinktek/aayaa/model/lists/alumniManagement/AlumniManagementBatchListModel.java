package in.thinktek.aayaa.model.lists.alumniManagement;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AlumniManagementBatchListModel {
    @SerializedName("1")
    private final int exStudentDivisionId;
    @SerializedName("2")
    private final String exStudentDivisionName;
    @SerializedName("3")
    private final String exStudentDivisionAbb;
    @SerializedName("4")
    private final int exStudentDivisionHasImage;
    @SerializedName("5")
    private final String exStudentDivisionImageLink;
    @SerializedName("6")
    private final int numberOfExStudents;
    @SerializedName("7")
    private final String exStudentYearName;

    @SerializedName("8")
    private final int hasExStudentDivisionChatRoom;
    @SerializedName("9")
    private final String exStudentDivisionChatRoom;

    public AlumniManagementBatchListModel(int exStudentDivisionId, String exStudentDivisionName,
                                          String exStudentDivisionAbb, int exStudentDivisionHasImage,
                                          String exStudentDivisionImageLink, int numberOfExStudents,
                                          String exStudentYearName, int hasExStudentDivisionChatRoom,
                                          String exStudentDivisionChatRoom) {
        this.exStudentDivisionId = exStudentDivisionId;
        this.exStudentDivisionName = exStudentDivisionName;
        this.exStudentDivisionAbb = exStudentDivisionAbb;
        this.exStudentDivisionHasImage = exStudentDivisionHasImage;
        this.exStudentDivisionImageLink = exStudentDivisionImageLink;
        this.numberOfExStudents = numberOfExStudents;
        this.exStudentYearName = exStudentYearName;
        this.hasExStudentDivisionChatRoom = hasExStudentDivisionChatRoom;
        this.exStudentDivisionChatRoom = exStudentDivisionChatRoom;
    }

    public int getExStudentDivisionId() {
        return exStudentDivisionId;
    }

    public String getExStudentDivisionName() {
        return exStudentDivisionName;
    }

    public String getExStudentDivisionAbb() {
        return exStudentDivisionAbb;
    }

    public int getExStudentDivisionHasImage() {
        return exStudentDivisionHasImage;
    }

    public String getExStudentDivisionImageLink() {
        return exStudentDivisionImageLink;
    }

    public int getNumberOfExStudents() {
        return numberOfExStudents;
    }

    public String getExStudentYearName() {
        return exStudentYearName;
    }

    public int getHasExStudentDivisionChatRoom() {
        return hasExStudentDivisionChatRoom;
    }

    public String getExStudentDivisionChatRoom() {
        return exStudentDivisionChatRoom;
    }
}
