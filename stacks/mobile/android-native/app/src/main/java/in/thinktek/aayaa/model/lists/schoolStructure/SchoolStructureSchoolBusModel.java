package in.thinktek.aayaa.model.lists.schoolStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolStructureSchoolBusModel {
    @SerializedName("1")
    private final int schoolBusId;
    @SerializedName("2")
    private final String busName;
    @SerializedName("3")
    private final String modelName;
    @SerializedName("4")
    private final String manufactureName;
    @SerializedName("5")
    private final int isOperational;
    @SerializedName("6")
    private final int hasDriver;
    @SerializedName("7")
    private final int busHasImage;
    @SerializedName("8")
    private final String busImageLink;
    @SerializedName("9")
    private final String busAbb;
    @SerializedName("a")
    private final String capacity;

    @SerializedName("b")
    private final int useBusDriverLocation;
    @SerializedName("c")
    private final double busLat;
    @SerializedName("d")
    private final double busLan;
    @SerializedName("e")
    private final String distanceTag;
    @SerializedName("f")
    private final String dateOfManufacture;
    @SerializedName("g")
    private final int isInsideSchool;

    public SchoolStructureSchoolBusModel(int schoolBusId, String busName, String modelName,
                                         String manufactureName, int isOperational, int hasDriver,
                                         int busHasImage, String busImageLink, String busAbb,
                                         String capacity, int useBusDriverLocation, double busLat,
                                         double busLan, String distanceTag, String dateOfManufacture,
                                         int isInsideSchool) {
        this.schoolBusId = schoolBusId;
        this.busName = busName;
        this.modelName = modelName;
        this.manufactureName = manufactureName;
        this.isOperational = isOperational;
        this.hasDriver = hasDriver;
        this.busHasImage = busHasImage;
        this.busImageLink = busImageLink;
        this.busAbb = busAbb;
        this.capacity = capacity;
        this.useBusDriverLocation = useBusDriverLocation;
        this.busLat = busLat;
        this.busLan = busLan;
        this.distanceTag = distanceTag;
        this.dateOfManufacture = dateOfManufacture;
        this.isInsideSchool = isInsideSchool;
    }

    public int getSchoolBusId() {
        return schoolBusId;
    }

    public String getBusName() {
        return busName;
    }

    public String getModelName() {
        return modelName;
    }

    public String getManufactureName() {
        return manufactureName;
    }

    public int getIsOperational() {
        return isOperational;
    }

    public int getHasDriver() {
        return hasDriver;
    }

    public int getBusHasImage() {
        return busHasImage;
    }

    public String getBusImageLink() {
        return busImageLink;
    }

    public String getBusAbb() {
        return busAbb;
    }

    public String getCapacity() {
        return capacity;
    }

    public int getUseBusDriverLocation() {
        return useBusDriverLocation;
    }

    public double getBusLat() {
        return busLat;
    }

    public double getBusLan() {
        return busLan;
    }

    public String getDistanceTag() {
        return distanceTag;
    }

    public String getDateOfManufacture() {
        return dateOfManufacture;
    }

    public int getIsInsideSchool() {
        return isInsideSchool;
    }
}
