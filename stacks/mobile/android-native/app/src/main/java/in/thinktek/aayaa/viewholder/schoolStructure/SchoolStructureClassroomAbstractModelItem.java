package in.thinktek.aayaa.viewholder.schoolStructure;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class SchoolStructureClassroomAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int rootLayout;
    private int classroomAdapterPosition;
    private int classroomId;
    private String classroomTitle;
    private int classroomHasPic;
    private String classroomPic;
    private String classroomAbb;
    private int isOccupied;
    private String occupiedBy;

    private String classroomFloor;
    private String classroomHeaderType;

    SchoolStructureClassroomAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof SchoolStructureClassroomAbstractModelItem) {
            SchoolStructureClassroomAbstractModelItem inItem = (SchoolStructureClassroomAbstractModelItem) inObject;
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

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public int getClassroomAdapterPosition() {
        return classroomAdapterPosition;
    }

    public void setClassroomAdapterPosition(int classroomAdapterPosition) {
        this.classroomAdapterPosition = classroomAdapterPosition;
    }

    public int getClassroomId() {
        return classroomId;
    }

    public void setClassroomId(int classroomId) {
        this.classroomId = classroomId;
    }

    public String getClassroomTitle() {
        return classroomTitle;
    }

    public void setClassroomTitle(String classroomTitle) {
        this.classroomTitle = classroomTitle;
    }

    public int getClassroomHasPic() {
        return classroomHasPic;
    }

    public void setClassroomHasPic(int classroomHasPic) {
        this.classroomHasPic = classroomHasPic;
    }

    public String getClassroomPic() {
        return classroomPic;
    }

    public void setClassroomPic(String classroomPic) {
        this.classroomPic = classroomPic;
    }

    public String getClassroomAbb() {
        return classroomAbb;
    }

    public void setClassroomAbb(String classroomAbb) {
        this.classroomAbb = classroomAbb;
    }

    public int getIsOccupied() {
        return isOccupied;
    }

    public void setIsOccupied(int isOccupied) {
        this.isOccupied = isOccupied;
    }

    public String getOccupiedBy() {
        return occupiedBy;
    }

    public void setOccupiedBy(String occupiedBy) {
        this.occupiedBy = occupiedBy;
    }

    public String getClassroomFloor() {
        return classroomFloor;
    }

    public void setClassroomFloor(String classroomFloor) {
        this.classroomFloor = classroomFloor;
    }

    public String getClassroomHeaderType() {
        return classroomHeaderType;
    }

    public void setClassroomHeaderType(String classroomHeaderType) {
        this.classroomHeaderType = classroomHeaderType;
    }
}