package in.thinktek.aayaa.viewholder.alumniManagement;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AlumniManagementYearAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int rootLayout;
    private int adapterPosition;

    private int exStudentClassId;
    private String exStudentClassName;
    private String exStudentClassAbb;
    private int exStudentClassHasImage;
    private String exStudentClassImageLink;
    private int numberOfExStudents;
    private String numberOfExStudentDivisions;

    private int hasExStudentClassChatRoom;
    private String exStudentClassChatRoom;

    AlumniManagementYearAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AlumniManagementYearAbstractModelItem) {
            AlumniManagementYearAbstractModelItem inItem = (AlumniManagementYearAbstractModelItem) inObject;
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

    public int getExStudentClassId() {
        return exStudentClassId;
    }

    public void setExStudentClassId(int exStudentClassId) {
        this.exStudentClassId = exStudentClassId;
    }

    public String getExStudentClassName() {
        return exStudentClassName;
    }

    public void setExStudentClassName(String exStudentClassName) {
        this.exStudentClassName = exStudentClassName;
    }

    public String getExStudentClassAbb() {
        return exStudentClassAbb;
    }

    public void setExStudentClassAbb(String exStudentClassAbb) {
        this.exStudentClassAbb = exStudentClassAbb;
    }

    public int getExStudentClassHasImage() {
        return exStudentClassHasImage;
    }

    public void setExStudentClassHasImage(int exStudentClassHasImage) {
        this.exStudentClassHasImage = exStudentClassHasImage;
    }

    public String getExStudentClassImageLink() {
        return exStudentClassImageLink;
    }

    public void setExStudentClassImageLink(String exStudentClassImageLink) {
        this.exStudentClassImageLink = exStudentClassImageLink;
    }

    public int getNumberOfExStudents() {
        return numberOfExStudents;
    }

    public void setNumberOfExStudents(int numberOfExStudents) {
        this.numberOfExStudents = numberOfExStudents;
    }

    public String getNumberOfExStudentDivisions() {
        return numberOfExStudentDivisions;
    }

    public void setNumberOfExStudentDivisions(String numberOfExStudentDivisions) {
        this.numberOfExStudentDivisions = numberOfExStudentDivisions;
    }

    public int getHasExStudentClassChatRoom() {
        return hasExStudentClassChatRoom;
    }

    public void setHasExStudentClassChatRoom(int hasExStudentClassChatRoom) {
        this.hasExStudentClassChatRoom = hasExStudentClassChatRoom;
    }

    public String getExStudentClassChatRoom() {
        return exStudentClassChatRoom;
    }

    public void setExStudentClassChatRoom(String exStudentClassChatRoom) {
        this.exStudentClassChatRoom = exStudentClassChatRoom;
    }
}