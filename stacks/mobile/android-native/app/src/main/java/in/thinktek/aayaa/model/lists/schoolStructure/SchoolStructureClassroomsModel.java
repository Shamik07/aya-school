package in.thinktek.aayaa.model.lists.schoolStructure;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class SchoolStructureClassroomsModel {
    @SerializedName("1")
    private final int classroomId;
    @SerializedName("2")
    private final String classroomTitle;
    @SerializedName("3")
    private final String classroomFloor;
    @SerializedName("4")
    private final String classroomAbb;
    @SerializedName("5")
    private final int isOccupied;
    @SerializedName("6")
    private final String occupiedBy;
    @SerializedName("7")
    private final int classroomHasImage;
    @SerializedName("8")
    private final String classroomImageLink;

    public SchoolStructureClassroomsModel(int classroomId, String classroomTitle, String classroomFloor,
                                          String classroomAbb, int isOccupied, String occupiedBy,
                                          int classroomHasImage, String classroomImageLink) {
        this.classroomId = classroomId;
        this.classroomTitle = classroomTitle;
        this.classroomFloor = classroomFloor;
        this.classroomAbb = classroomAbb;
        this.isOccupied = isOccupied;
        this.occupiedBy = occupiedBy;
        this.classroomHasImage = classroomHasImage;
        this.classroomImageLink = classroomImageLink;
    }

    public int getClassroomId() {
        return classroomId;
    }

    public String getClassroomTitle() {
        return classroomTitle;
    }

    public String getClassroomFloor() {
        return classroomFloor;
    }

    public String getClassroomAbb() {
        return classroomAbb;
    }

    public int getIsOccupied() {
        return isOccupied;
    }

    public String getOccupiedBy() {
        return occupiedBy;
    }

    public int getClassroomHasImage() {
        return classroomHasImage;
    }

    public String getClassroomImageLink() {
        return classroomImageLink;
    }
}
