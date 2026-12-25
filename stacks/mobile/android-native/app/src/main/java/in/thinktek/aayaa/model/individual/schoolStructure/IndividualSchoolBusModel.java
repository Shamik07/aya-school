package in.thinktek.aayaa.model.individual.schoolStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualSchoolBusModel {
    @SerializedName("1")
    private final String busName;
    @SerializedName("2")
    private final String busAbb;
    @SerializedName("3")
    private final int busHasImage;
    @SerializedName("4")
    private final String busImageLink;

    @SerializedName("5")
    private final int isOperational;
    @SerializedName("6")
    private final int hasDriver;
    @SerializedName("7")
    private final String capacity;
    @SerializedName("8")
    private final int useBusDriverLocation;
    @SerializedName("9")
    private final String manufactureName;
    @SerializedName("a")
    private final String modelName;

    @SerializedName("b")
    private final int schoolBusDriverSelected;
    @SerializedName("c")
    private final int schoolBusDriverStaffId;
    @SerializedName("d")
    private final String schoolBusDriverStaffName;
    @SerializedName("e")
    private final int schoolBusDriverStaffHasImage;
    @SerializedName("f")
    private final String schoolBusDriverStaffImageLink;
    @SerializedName("g")
    private final String schoolBusDriverStaffAbb;

    @SerializedName("h")
    private final int isDeleted;

    @SerializedName("i")
    private final String createdByUserName;
    @SerializedName("j")
    private final int createdByUserHasImage;
    @SerializedName("k")
    private final String createdByUserAbb;
    @SerializedName("l")
    private final String createdByUserImageLink;
    @SerializedName("m")
    private final String createdByUserSubAccountType;
    @SerializedName("n")
    private final String dateCreated;
    @SerializedName("o")
    private final String dateModified;

    public IndividualSchoolBusModel(String busName, String busAbb, int busHasImage,
                                    String busImageLink, int isOperational, int hasDriver,
                                    String capacity, int useBusDriverLocation, String manufactureName,
                                    String modelName, int schoolBusDriverSelected, int schoolBusDriverStaffId,
                                    String schoolBusDriverStaffName, int schoolBusDriverStaffHasImage,
                                    String schoolBusDriverStaffImageLink, String schoolBusDriverStaffAbb,
                                    int isDeleted, String createdByUserName, int createdByUserHasImage,
                                    String createdByUserAbb, String createdByUserImageLink,
                                    String createdByUserSubAccountType, String dateCreated,
                                    String dateModified) {
        this.busName = busName;
        this.busAbb = busAbb;
        this.busHasImage = busHasImage;
        this.busImageLink = busImageLink;
        this.isOperational = isOperational;
        this.hasDriver = hasDriver;
        this.capacity = capacity;
        this.useBusDriverLocation = useBusDriverLocation;
        this.manufactureName = manufactureName;
        this.modelName = modelName;
        this.schoolBusDriverSelected = schoolBusDriverSelected;
        this.schoolBusDriverStaffId = schoolBusDriverStaffId;
        this.schoolBusDriverStaffName = schoolBusDriverStaffName;
        this.schoolBusDriverStaffHasImage = schoolBusDriverStaffHasImage;
        this.schoolBusDriverStaffImageLink = schoolBusDriverStaffImageLink;
        this.schoolBusDriverStaffAbb = schoolBusDriverStaffAbb;
        this.isDeleted = isDeleted;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
    }

    public String getBusName() {
        return busName;
    }

    public String getBusAbb() {
        return busAbb;
    }

    public int getBusHasImage() {
        return busHasImage;
    }

    public String getBusImageLink() {
        return busImageLink;
    }

    public int getIsOperational() {
        return isOperational;
    }

    public int getHasDriver() {
        return hasDriver;
    }

    public String getCapacity() {
        return capacity;
    }

    public int getUseBusDriverLocation() {
        return useBusDriverLocation;
    }

    public String getManufactureName() {
        return manufactureName;
    }

    public String getModelName() {
        return modelName;
    }

    public int getSchoolBusDriverSelected() {
        return schoolBusDriverSelected;
    }

    public int getSchoolBusDriverStaffId() {
        return schoolBusDriverStaffId;
    }

    public String getSchoolBusDriverStaffName() {
        return schoolBusDriverStaffName;
    }

    public int getSchoolBusDriverStaffHasImage() {
        return schoolBusDriverStaffHasImage;
    }

    public String getSchoolBusDriverStaffImageLink() {
        return schoolBusDriverStaffImageLink;
    }

    public String getSchoolBusDriverStaffAbb() {
        return schoolBusDriverStaffAbb;
    }

    public int getIsDeleted() {
        return isDeleted;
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
}
