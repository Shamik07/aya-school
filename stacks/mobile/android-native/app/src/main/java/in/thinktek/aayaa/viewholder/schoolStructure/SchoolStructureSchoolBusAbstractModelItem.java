package in.thinktek.aayaa.viewholder.schoolStructure;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class SchoolStructureSchoolBusAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int schoolStructureSchoolBusRootLayout;
    private int schoolStructureSchoolBusAdapterPosition;

    private int schoolBusId;
    private String busName;
    private String modelName;
    private String manufactureName;
    private int isOperational;
    private int hasDriver;
    private int busHasImage;
    private String busImageLink;
    private String busAbb;
    private String capacity;

    private int useBusDriverLocation;
    private double busLat;
    private double busLan;
    private String distanceTag;
    private String dateOfManufacture;
    private int isInsideSchool;

    SchoolStructureSchoolBusAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof SchoolStructureSchoolBusAbstractModelItem) {
            SchoolStructureSchoolBusAbstractModelItem inItem = (SchoolStructureSchoolBusAbstractModelItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getSchoolUsersTrusteesRootLayout() {
        return schoolStructureSchoolBusRootLayout;
    }

    public void setSchoolUsersTrusteesRootLayout(int schoolStructureSchoolBusRootLayout) {
        this.schoolStructureSchoolBusRootLayout = schoolStructureSchoolBusRootLayout;
    }

    public int getSchoolUsersTrusteesAdapterPosition() {
        return schoolStructureSchoolBusAdapterPosition;
    }

    public void setSchoolUsersTrusteesAdapterPosition(int schoolStructureSchoolBusAdapterPosition) {
        this.schoolStructureSchoolBusAdapterPosition = schoolStructureSchoolBusAdapterPosition;
    }

    public int getSchoolStructureSchoolBusRootLayout() {
        return schoolStructureSchoolBusRootLayout;
    }

    public void setSchoolStructureSchoolBusRootLayout(int schoolStructureSchoolBusRootLayout) {
        this.schoolStructureSchoolBusRootLayout = schoolStructureSchoolBusRootLayout;
    }

    public int getSchoolStructureSchoolBusAdapterPosition() {
        return schoolStructureSchoolBusAdapterPosition;
    }

    public void setSchoolStructureSchoolBusAdapterPosition(int schoolStructureSchoolBusAdapterPosition) {
        this.schoolStructureSchoolBusAdapterPosition = schoolStructureSchoolBusAdapterPosition;
    }

    public int getSchoolBusId() {
        return schoolBusId;
    }

    public void setSchoolBusId(int schoolBusId) {
        this.schoolBusId = schoolBusId;
    }

    public String getBusName() {
        return busName;
    }

    public void setBusName(String busName) {
        this.busName = busName;
    }

    public String getModelName() {
        return modelName;
    }

    public void setModelName(String modelName) {
        this.modelName = modelName;
    }

    public String getManufactureName() {
        return manufactureName;
    }

    public void setManufactureName(String manufactureName) {
        this.manufactureName = manufactureName;
    }

    public int getIsOperational() {
        return isOperational;
    }

    public void setIsOperational(int isOperational) {
        this.isOperational = isOperational;
    }

    public int getHasDriver() {
        return hasDriver;
    }

    public void setHasDriver(int hasDriver) {
        this.hasDriver = hasDriver;
    }

    public int getBusHasImage() {
        return busHasImage;
    }

    public void setBusHasImage(int busHasImage) {
        this.busHasImage = busHasImage;
    }

    public String getBusImageLink() {
        return busImageLink;
    }

    public void setBusImageLink(String busImageLink) {
        this.busImageLink = busImageLink;
    }

    public String getBusAbb() {
        return busAbb;
    }

    public void setBusAbb(String busAbb) {
        this.busAbb = busAbb;
    }

    public String getCapacity() {
        return capacity;
    }

    public void setCapacity(String capacity) {
        this.capacity = capacity;
    }

    public int getUseBusDriverLocation() {
        return useBusDriverLocation;
    }

    public void setUseBusDriverLocation(int useBusDriverLocation) {
        this.useBusDriverLocation = useBusDriverLocation;
    }

    public double getBusLat() {
        return busLat;
    }

    public void setBusLat(double busLat) {
        this.busLat = busLat;
    }

    public double getBusLan() {
        return busLan;
    }

    public void setBusLan(double busLan) {
        this.busLan = busLan;
    }

    public String getDistanceTag() {
        return distanceTag;
    }

    public void setDistanceTag(String distanceTag) {
        this.distanceTag = distanceTag;
    }

    public String getDateOfManufacture() {
        return dateOfManufacture;
    }

    public void setDateOfManufacture(String dateOfManufacture) {
        this.dateOfManufacture = dateOfManufacture;
    }

    public int getIsInsideSchool() {
        return isInsideSchool;
    }

    public void setIsInsideSchool(int isInsideSchool) {
        this.isInsideSchool = isInsideSchool;
    }
}