package in.thinktek.aayaa.viewholder.schoolStructure;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class SchoolStructureSchoolBusDriverAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int rootLayout;
    private int adapterPosition;

    private int schoolBusId;
    private String busName;
    private int staffId;
    private int staffUserPrimeId;
    private String staffUserSubAccountType;
    private int isOnline;
    private int employeeIsPresentToday;
    private String staffUserName;
    private int staffUserHasImage;
    private String staffUserImageLink;
    private String staffUserAbb;
    private String phoneNumber;
    private View coordinatorLayout;

    SchoolStructureSchoolBusDriverAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof SchoolStructureSchoolBusDriverAbstractModelItem) {
            SchoolStructureSchoolBusDriverAbstractModelItem inItem = (SchoolStructureSchoolBusDriverAbstractModelItem) inObject;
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

    public int getStaffId() {
        return staffId;
    }

    public void setStaffId(int staffId) {
        this.staffId = staffId;
    }

    public int getStaffUserPrimeId() {
        return staffUserPrimeId;
    }

    public void setStaffUserPrimeId(int staffUserPrimeId) {
        this.staffUserPrimeId = staffUserPrimeId;
    }

    public String getStaffUserSubAccountType() {
        return staffUserSubAccountType;
    }

    public void setStaffUserSubAccountType(String staffUserSubAccountType) {
        this.staffUserSubAccountType = staffUserSubAccountType;
    }

    public int getIsOnline() {
        return isOnline;
    }

    public void setIsOnline(int isOnline) {
        this.isOnline = isOnline;
    }

    public int getEmployeeIsPresentToday() {
        return employeeIsPresentToday;
    }

    public void setEmployeeIsPresentToday(int employeeIsPresentToday) {
        this.employeeIsPresentToday = employeeIsPresentToday;
    }

    public String getStaffUserName() {
        return staffUserName;
    }

    public void setStaffUserName(String staffUserName) {
        this.staffUserName = staffUserName;
    }

    public int getStaffUserHasImage() {
        return staffUserHasImage;
    }

    public void setStaffUserHasImage(int staffUserHasImage) {
        this.staffUserHasImage = staffUserHasImage;
    }

    public String getStaffUserImageLink() {
        return staffUserImageLink;
    }

    public void setStaffUserImageLink(String staffUserImageLink) {
        this.staffUserImageLink = staffUserImageLink;
    }

    public String getStaffUserAbb() {
        return staffUserAbb;
    }

    public void setStaffUserAbb(String staffUserAbb) {
        this.staffUserAbb = staffUserAbb;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }
}