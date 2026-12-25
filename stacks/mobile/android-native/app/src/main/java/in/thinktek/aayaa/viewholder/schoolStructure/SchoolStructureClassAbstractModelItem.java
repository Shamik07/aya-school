package in.thinktek.aayaa.viewholder.schoolStructure;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class SchoolStructureClassAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private String schoolClassHeaderType;
    private int rootLayout;
    private int schoolStructureClassAdapterPosition;

    private int schoolClassId;
    private String schoolClassName;
    private int schoolClassHasImage;
    private String schoolClassImage;
    private String schoolClassAbb;
    private String numberOfDivisions;
    private int numberOfStudents;
    private String numberOfTeachers;
    private int hasStudentChat;
    private int hasGuardianChat;
    private String expiringOn;
    private String headerTitle;
    private int isClassExpired;

    SchoolStructureClassAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof SchoolStructureClassAbstractModelItem) {
            SchoolStructureClassAbstractModelItem inItem = (SchoolStructureClassAbstractModelItem) inObject;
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

    public String getSchoolClassHeaderType() {
        return schoolClassHeaderType;
    }

    public void setSchoolClassHeaderType(String schoolClassHeaderType) {
        this.schoolClassHeaderType = schoolClassHeaderType;
    }

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public int getSchoolStructureClassAdapterPosition() {
        return schoolStructureClassAdapterPosition;
    }

    public void setSchoolStructureClassAdapterPosition(int schoolStructureClassAdapterPosition) {
        this.schoolStructureClassAdapterPosition = schoolStructureClassAdapterPosition;
    }

    public int getSchoolClassId() {
        return schoolClassId;
    }

    public void setSchoolClassId(int schoolClassId) {
        this.schoolClassId = schoolClassId;
    }

    public String getSchoolClassName() {
        return schoolClassName;
    }

    public void setSchoolClassName(String schoolClassName) {
        this.schoolClassName = schoolClassName;
    }

    public int getSchoolClassHasImage() {
        return schoolClassHasImage;
    }

    public void setSchoolClassHasImage(int schoolClassHasImage) {
        this.schoolClassHasImage = schoolClassHasImage;
    }

    public String getSchoolClassImage() {
        return schoolClassImage;
    }

    public void setSchoolClassImage(String schoolClassImage) {
        this.schoolClassImage = schoolClassImage;
    }

    public String getSchoolClassAbb() {
        return schoolClassAbb;
    }

    public void setSchoolClassAbb(String schoolClassAbb) {
        this.schoolClassAbb = schoolClassAbb;
    }

    public String getNumberOfDivisions() {
        return numberOfDivisions;
    }

    public void setNumberOfDivisions(String numberOfDivisions) {
        this.numberOfDivisions = numberOfDivisions;
    }

    public int getNumberOfStudents() {
        return numberOfStudents;
    }

    public void setNumberOfStudents(int numberOfStudents) {
        this.numberOfStudents = numberOfStudents;
    }

    public String getNumberOfTeachers() {
        return numberOfTeachers;
    }

    public void setNumberOfTeachers(String numberOfTeachers) {
        this.numberOfTeachers = numberOfTeachers;
    }

    public int getHasStudentChat() {
        return hasStudentChat;
    }

    public void setHasStudentChat(int hasStudentChat) {
        this.hasStudentChat = hasStudentChat;
    }

    public int getHasGuardianChat() {
        return hasGuardianChat;
    }

    public void setHasGuardianChat(int hasGuardianChat) {
        this.hasGuardianChat = hasGuardianChat;
    }

    public String getExpiringOn() {
        return expiringOn;
    }

    public void setExpiringOn(String expiringOn) {
        this.expiringOn = expiringOn;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }

    public int getIsClassExpired() {
        return isClassExpired;
    }

    public void setIsClassExpired(int isClassExpired) {
        this.isClassExpired = isClassExpired;
    }
}