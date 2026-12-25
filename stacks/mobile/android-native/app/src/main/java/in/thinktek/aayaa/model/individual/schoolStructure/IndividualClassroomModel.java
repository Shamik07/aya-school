package in.thinktek.aayaa.model.individual.schoolStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualClassroomModel {
    @SerializedName("1")
    private final int classroomId;
    @SerializedName("2")
    private final int isOccupied;

    @SerializedName("3")
    private final int schoolId;
    @SerializedName("4")
    private final String schoolName;
    @SerializedName("5")
    private final String schoolAbb;
    @SerializedName("6")
    private final int schoolHasImage;
    @SerializedName("7")
    private final String schoolImageLink;

    @SerializedName("8")
    private final String classroomTitle;
    @SerializedName("9")
    private final String classroomDescription;
    @SerializedName("a")
    private final int classroomHasImage;
    @SerializedName("b")
    private final String classroomImageLink;
    @SerializedName("c")
    private final String classroomAbb;

    @SerializedName("d")
    private final int isDeleted;
    @SerializedName("e")
    private final String classroomFloor;

    @SerializedName("f")
    private final double classroomP1Lat;
    @SerializedName("g")
    private final double classroomP2Lat;
    @SerializedName("h")
    private final double classroomP3Lat;
    @SerializedName("i")
    private final double classroomP4Lat;

    @SerializedName("j")
    private final double classroomP1Lan;
    @SerializedName("k")
    private final double classroomP2Lan;
    @SerializedName("l")
    private final double classroomP3Lan;
    @SerializedName("m")
    private final double classroomP4Lan;

    @SerializedName("n")
    private final double classroomLat;
    @SerializedName("o")
    private final double classroomLan;

    @SerializedName("p")
    private final int schoolDivId;
    @SerializedName("q")
    private final String divisionName;
    @SerializedName("r")
    private final int divisionHasImage;
    @SerializedName("s")
    private final String divisionImageLink;
    @SerializedName("t")
    private final String divisionAbb;
    
    @SerializedName("u")
    private final String createdByUserName;
    @SerializedName("v")
    private final int createdByUserHasImage;
    @SerializedName("w")
    private final String createdByUserImageLink;
    @SerializedName("x")
    private final String createdByUserAbb;
    @SerializedName("y")
    private final String createdByUserSubAccountType;
    @SerializedName("z")
    private final String dateCreated;
    @SerializedName("a1")
    private final String dateModified;

    public IndividualClassroomModel(int classroomId, int isOccupied, int schoolId,
                                    String schoolName, String schoolAbb, int schoolHasImage,
                                    String schoolImageLink, String classroomTitle, String classroomDescription,
                                    int classroomHasImage, String classroomImageLink, String classroomAbb,
                                    int isDeleted, String classroomFloor, double classroomP1Lat,
                                    double classroomP2Lat, double classroomP3Lat, double classroomP4Lat,
                                    double classroomP1Lan, double classroomP2Lan, double classroomP3Lan,
                                    double classroomP4Lan, double classroomLat, double classroomLan,
                                    int schoolDivId, String divisionName, int divisionHasImage,
                                    String divisionImageLink, String divisionAbb, String createdByUserName,
                                    int createdByUserHasImage, String createdByUserImageLink,
                                    String createdByUserAbb, String createdByUserSubAccountType,
                                    String dateCreated, String dateModified) {
        this.classroomId = classroomId;
        this.isOccupied = isOccupied;
        this.schoolId = schoolId;
        this.schoolName = schoolName;
        this.schoolAbb = schoolAbb;
        this.schoolHasImage = schoolHasImage;
        this.schoolImageLink = schoolImageLink;
        this.classroomTitle = classroomTitle;
        this.classroomDescription = classroomDescription;
        this.classroomHasImage = classroomHasImage;
        this.classroomImageLink = classroomImageLink;
        this.classroomAbb = classroomAbb;
        this.isDeleted = isDeleted;
        this.classroomFloor = classroomFloor;
        this.classroomP1Lat = classroomP1Lat;
        this.classroomP2Lat = classroomP2Lat;
        this.classroomP3Lat = classroomP3Lat;
        this.classroomP4Lat = classroomP4Lat;
        this.classroomP1Lan = classroomP1Lan;
        this.classroomP2Lan = classroomP2Lan;
        this.classroomP3Lan = classroomP3Lan;
        this.classroomP4Lan = classroomP4Lan;
        this.classroomLat = classroomLat;
        this.classroomLan = classroomLan;
        this.schoolDivId = schoolDivId;
        this.divisionName = divisionName;
        this.divisionHasImage = divisionHasImage;
        this.divisionImageLink = divisionImageLink;
        this.divisionAbb = divisionAbb;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
    }

    public int getClassroomId() {
        return classroomId;
    }

    public int getIsOccupied() {
        return isOccupied;
    }

    public int getSchoolId() {
        return schoolId;
    }

    public String getSchoolName() {
        return schoolName;
    }

    public String getSchoolAbb() {
        return schoolAbb;
    }

    public int getSchoolHasImage() {
        return schoolHasImage;
    }

    public String getSchoolImageLink() {
        return schoolImageLink;
    }

    public String getClassroomTitle() {
        return classroomTitle;
    }

    public String getClassroomDescription() {
        return classroomDescription;
    }

    public int getClassroomHasImage() {
        return classroomHasImage;
    }

    public String getClassroomImageLink() {
        return classroomImageLink;
    }

    public String getClassroomAbb() {
        return classroomAbb;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public String getClassroomFloor() {
        return classroomFloor;
    }

    public double getClassroomP1Lat() {
        return classroomP1Lat;
    }

    public double getClassroomP2Lat() {
        return classroomP2Lat;
    }

    public double getClassroomP3Lat() {
        return classroomP3Lat;
    }

    public double getClassroomP4Lat() {
        return classroomP4Lat;
    }

    public double getClassroomP1Lan() {
        return classroomP1Lan;
    }

    public double getClassroomP2Lan() {
        return classroomP2Lan;
    }

    public double getClassroomP3Lan() {
        return classroomP3Lan;
    }

    public double getClassroomP4Lan() {
        return classroomP4Lan;
    }

    public double getClassroomLat() {
        return classroomLat;
    }

    public double getClassroomLan() {
        return classroomLan;
    }

    public int getSchoolDivId() {
        return schoolDivId;
    }

    public String getDivisionName() {
        return divisionName;
    }

    public int getDivisionHasImage() {
        return divisionHasImage;
    }

    public String getDivisionImageLink() {
        return divisionImageLink;
    }

    public String getDivisionAbb() {
        return divisionAbb;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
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
}
