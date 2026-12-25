package in.thinktek.aayaa.model.individual.alumniManagement;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualExStudentDivisionModel {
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
    private final int isDeleted;
    @SerializedName("7")
    private final String numberOfExStudents;
    @SerializedName("8")
    private final int hasExStudentDivisionChatRoom;
    @SerializedName("9")
    private final String exStudentDivisionChatRoom;

    @SerializedName("a")
    private final int exStudentClassId;
    @SerializedName("b")
    private final String exStudentClassName;
    @SerializedName("c")
    private final String exStudentClassAbb;
    @SerializedName("d")
    private final int exStudentClassHasImage;
    @SerializedName("e")
    private final String exStudentClassImageLink;

    @SerializedName("f")
    private final String createdByUserName;
    @SerializedName("g")
    private final int createdByUserHasImage;
    @SerializedName("h")
    private final String createdByUserSubAccountType;
    @SerializedName("i")
    private final String createdByUserImageLink;
    @SerializedName("j")
    private final String createdByUserAbb;
    @SerializedName("k")
    private final String dateCreated;
    @SerializedName("l")
    private final String dateModified;

    public IndividualExStudentDivisionModel(int exStudentDivisionId, String exStudentDivisionName, String exStudentDivisionAbb,
                                            int exStudentDivisionHasImage, String exStudentDivisionImageLink, int isDeleted,
                                            String numberOfExStudents, int hasExStudentDivisionChatRoom, String exStudentDivisionChatRoom,
                                            int exStudentClassId, String exStudentClassName, String exStudentClassAbb,
                                            int exStudentClassHasImage, String exStudentClassImageLink, String createdByUserName,
                                            int createdByUserHasImage, String createdByUserSubAccountType, String createdByUserImageLink,
                                            String createdByUserAbb, String dateCreated, String dateModified) {
        this.exStudentDivisionId = exStudentDivisionId;
        this.exStudentDivisionName = exStudentDivisionName;
        this.exStudentDivisionAbb = exStudentDivisionAbb;
        this.exStudentDivisionHasImage = exStudentDivisionHasImage;
        this.exStudentDivisionImageLink = exStudentDivisionImageLink;
        this.isDeleted = isDeleted;
        this.numberOfExStudents = numberOfExStudents;
        this.hasExStudentDivisionChatRoom = hasExStudentDivisionChatRoom;
        this.exStudentDivisionChatRoom = exStudentDivisionChatRoom;
        this.exStudentClassId = exStudentClassId;
        this.exStudentClassName = exStudentClassName;
        this.exStudentClassAbb = exStudentClassAbb;
        this.exStudentClassHasImage = exStudentClassHasImage;
        this.exStudentClassImageLink = exStudentClassImageLink;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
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

    public int getIsDeleted() {
        return isDeleted;
    }

    public String getNumberOfExStudents() {
        return numberOfExStudents;
    }

    public int getHasExStudentDivisionChatRoom() {
        return hasExStudentDivisionChatRoom;
    }

    public String getExStudentDivisionChatRoom() {
        return exStudentDivisionChatRoom;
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

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getDateModified() {
        return dateModified;
    }
}
