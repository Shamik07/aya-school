package in.thinktek.aayaa.model.individual.alumniManagement;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualExStudentClassModel {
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
    private final int isPromoted;
    @SerializedName("7")
    private final int hasExStudentClassChatRoom;
    @SerializedName("8")
    private final int isDeleted;
    @SerializedName("9")
    private final String numberOfExStudents;

    @SerializedName("a")
    private final String createdByUserName;
    @SerializedName("b")
    private final int createdByUserHasImage;
    @SerializedName("c")
    private final String createdByUserAbb;
    @SerializedName("d")
    private final String createdByUserImageLink;
    @SerializedName("e")
    private final String createdByUserSubAccountType;

    @SerializedName("f")
    private final String dateCreated;
    @SerializedName("g")
    private final String dateModified;

    @SerializedName("h")
    private final String exStudentClassChatRoom;
    @SerializedName("i")
    private final int schoolClassId;
    @SerializedName("j")
    private final String className;
    @SerializedName("k")
    private final int classHasImage;
    @SerializedName("l")
    private final String classImageLink;
    @SerializedName("m")
    private final String classAbb;

    public IndividualExStudentClassModel(int exStudentClassId, String exStudentClassName, String exStudentClassAbb,
                                         int exStudentClassHasImage, String exStudentClassImageLink, int isPromoted,
                                         int hasExStudentClassChatRoom, int isDeleted, String numberOfExStudents,
                                         String createdByUserName, int createdByUserHasImage, String createdByUserAbb,
                                         String createdByUserImageLink, String createdByUserSubAccountType, String dateCreated,
                                         String dateModified, String exStudentClassChatRoom, int schoolClassId,
                                         String className, int classHasImage, String classImageLink, String classAbb) {
        this.exStudentClassId = exStudentClassId;
        this.exStudentClassName = exStudentClassName;
        this.exStudentClassAbb = exStudentClassAbb;
        this.exStudentClassHasImage = exStudentClassHasImage;
        this.exStudentClassImageLink = exStudentClassImageLink;
        this.isPromoted = isPromoted;
        this.hasExStudentClassChatRoom = hasExStudentClassChatRoom;
        this.isDeleted = isDeleted;
        this.numberOfExStudents = numberOfExStudents;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.exStudentClassChatRoom = exStudentClassChatRoom;
        this.schoolClassId = schoolClassId;
        this.className = className;
        this.classHasImage = classHasImage;
        this.classImageLink = classImageLink;
        this.classAbb = classAbb;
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

    public int getIsPromoted() {
        return isPromoted;
    }

    public int getHasExStudentClassChatRoom() {
        return hasExStudentClassChatRoom;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public String getNumberOfExStudents() {
        return numberOfExStudents;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getDateModified() {
        return dateModified;
    }

    public String getExStudentClassChatRoom() {
        return exStudentClassChatRoom;
    }

    public int getSchoolClassId() {
        return schoolClassId;
    }

    public String getClassName() {
        return className;
    }

    public int getClassHasImage() {
        return classHasImage;
    }

    public String getClassImageLink() {
        return classImageLink;
    }

    public String getClassAbb() {
        return classAbb;
    }
}
