package in.thinktek.aayaa.viewholder.schoolUsers;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class SchoolUsersExStudentsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private String exStudentHeaderType;
    private int rootLayout;
    private int schoolUsersStudentAdapterPosition;

    private int exStudentId;
    private String exStudentName;
    private int exStudentHasImage;
    private String exStudentImage;
    private String exStudentAbb;
    private String exStudentUserSubAccountType;
    private String exStudentPhoneNumber;
    private String className;
    private String divisionName;
    private String divisionAbb;
    private String headerTitle;
    private String sendTo;
    private boolean showCallOption = true;

    SchoolUsersExStudentsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof SchoolUsersExStudentsAbstractModelItem) {
            SchoolUsersExStudentsAbstractModelItem inItem = (SchoolUsersExStudentsAbstractModelItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return super.hashCode();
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

    public String getExStudentHeaderType() {
        return exStudentHeaderType;
    }

    public void setExStudentHeaderType(String exStudentHeaderType) {
        this.exStudentHeaderType = exStudentHeaderType;
    }

    public int getSchoolUsersStudentAdapterPosition() {
        return schoolUsersStudentAdapterPosition;
    }

    public void setSchoolUsersStudentAdapterPosition(int schoolUsersStudentAdapterPosition) {
        this.schoolUsersStudentAdapterPosition = schoolUsersStudentAdapterPosition;
    }

    public int getExStudentId() {
        return exStudentId;
    }

    public void setExStudentId(int exStudentId) {
        this.exStudentId = exStudentId;
    }

    public String getExStudentName() {
        return exStudentName;
    }

    public void setExStudentName(String exStudentName) {
        this.exStudentName = exStudentName;
    }

    public int getExStudentHasImage() {
        return exStudentHasImage;
    }

    public void setExStudentHasImage(int exStudentHasImage) {
        this.exStudentHasImage = exStudentHasImage;
    }

    public String getExStudentImage() {
        return exStudentImage;
    }

    public void setExStudentImage(String exStudentImage) {
        this.exStudentImage = exStudentImage;
    }

    public String getExStudentAbb() {
        return exStudentAbb;
    }

    public void setExStudentAbb(String exStudentAbb) {
        this.exStudentAbb = exStudentAbb;
    }

    public String getExStudentUserSubAccountType() {
        return exStudentUserSubAccountType;
    }

    public void setExStudentUserSubAccountType(String exStudentUserSubAccountType) {
        this.exStudentUserSubAccountType = exStudentUserSubAccountType;
    }

    public String getExStudentPhoneNumber() {
        return exStudentPhoneNumber;
    }

    public void setExStudentPhoneNumber(String exStudentPhoneNumber) {
        this.exStudentPhoneNumber = exStudentPhoneNumber;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getDivisionName() {
        return divisionName;
    }

    public void setDivisionName(String divisionName) {
        this.divisionName = divisionName;
    }

    public String getDivisionAbb() {
        return divisionAbb;
    }

    public void setDivisionAbb(String divisionAbb) {
        this.divisionAbb = divisionAbb;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }

    public String getSendTo() {
        return sendTo;
    }

    public void setSendTo(String sendTo) {
        this.sendTo = sendTo;
    }

    public boolean isShowCallOption() {
        return showCallOption;
    }

    public void setShowCallOption(boolean showCallOption) {
        this.showCallOption = showCallOption;
    }
}