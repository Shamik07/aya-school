package in.thinktek.aayaa.viewholder.alumniManagement;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AlumniManagementBatchAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int rootLayout;
    private int adapterPosition;

    private int exStudentDivisionId;
    private String exStudentDivisionName;
    private String exStudentDivisionAbb;
    private int exStudentDivisionHasImage;
    private String exStudentDivisionImageLink;
    private int numberOfExStudents;
    private String exStudentYearName;
    private int hasExStudentDivisionChatRoom;
    private String exStudentDivisionChatRoom;

    AlumniManagementBatchAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AlumniManagementBatchAbstractModelItem) {
            AlumniManagementBatchAbstractModelItem inItem = (AlumniManagementBatchAbstractModelItem) inObject;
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

    public int getAdapterPosition() {
        return adapterPosition;
    }

    public void setAdapterPosition(int adapterPosition) {
        this.adapterPosition = adapterPosition;
    }

    public int getExStudentDivisionId() {
        return exStudentDivisionId;
    }

    public void setExStudentDivisionId(int exStudentDivisionId) {
        this.exStudentDivisionId = exStudentDivisionId;
    }

    public String getExStudentDivisionName() {
        return exStudentDivisionName;
    }

    public void setExStudentDivisionName(String exStudentDivisionName) {
        this.exStudentDivisionName = exStudentDivisionName;
    }

    public String getExStudentDivisionAbb() {
        return exStudentDivisionAbb;
    }

    public void setExStudentDivisionAbb(String exStudentDivisionAbb) {
        this.exStudentDivisionAbb = exStudentDivisionAbb;
    }

    public int getExStudentDivisionHasImage() {
        return exStudentDivisionHasImage;
    }

    public void setExStudentDivisionHasImage(int exStudentDivisionHasImage) {
        this.exStudentDivisionHasImage = exStudentDivisionHasImage;
    }

    public String getExStudentDivisionImageLink() {
        return exStudentDivisionImageLink;
    }

    public void setExStudentDivisionImageLink(String exStudentDivisionImageLink) {
        this.exStudentDivisionImageLink = exStudentDivisionImageLink;
    }

    public int getNumberOfExStudents() {
        return numberOfExStudents;
    }

    public void setNumberOfExStudents(int numberOfExStudents) {
        this.numberOfExStudents = numberOfExStudents;
    }

    public String getExStudentYearName() {
        return exStudentYearName;
    }

    public void setExStudentYearName(String exStudentYearName) {
        this.exStudentYearName = exStudentYearName;
    }

    public int getHasExStudentDivisionChatRoom() {
        return hasExStudentDivisionChatRoom;
    }

    public void setHasExStudentDivisionChatRoom(int hasExStudentDivisionChatRoom) {
        this.hasExStudentDivisionChatRoom = hasExStudentDivisionChatRoom;
    }

    public String getExStudentDivisionChatRoom() {
        return exStudentDivisionChatRoom;
    }

    public void setExStudentDivisionChatRoom(String exStudentDivisionChatRoom) {
        this.exStudentDivisionChatRoom = exStudentDivisionChatRoom;
    }
}