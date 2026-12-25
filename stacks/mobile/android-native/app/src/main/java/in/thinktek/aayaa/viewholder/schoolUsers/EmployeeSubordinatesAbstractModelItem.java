package in.thinktek.aayaa.viewholder.schoolUsers;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class EmployeeSubordinatesAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int employeeSubordinatesRootLayout;

    private int assignSubordinateId;
    private String employeeName;
    private String employeeJobTitle;
    private int employeeHasImage;
    private String employeeImageLink;
    private String employeeAbb;
    private String employeeUserSubAccountType;
    private int employeeUserIsOnline;
    private String employeeAttendanceTodayText;
    private View coordinatorLayout;

    EmployeeSubordinatesAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof EmployeeSubordinatesAbstractModelItem) {
            EmployeeSubordinatesAbstractModelItem inItem = (EmployeeSubordinatesAbstractModelItem) inObject;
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

    int getEmployeeSubordinatesRootLayout() {
        return employeeSubordinatesRootLayout;
    }

    public void setEmployeeSubordinatesRootLayout(int employeeSubordinatesRootLayout) {
        this.employeeSubordinatesRootLayout = employeeSubordinatesRootLayout;
    }

    void setEmployeeSubordinatesAdapterPosition(int employeeSubordinatesAdapterPosition) {
        int employeeSubordinatesAdapterPosition1 = employeeSubordinatesAdapterPosition;
    }

    public int getAssignSubordinateId() {
        return assignSubordinateId;
    }

    public void setAssignSubordinateId(int assignSubordinateId) {
        this.assignSubordinateId = assignSubordinateId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getEmployeeJobTitle() {
        return employeeJobTitle;
    }

    public void setEmployeeJobTitle(String employeeJobTitle) {
        this.employeeJobTitle = employeeJobTitle;
    }

    public int getEmployeeHasImage() {
        return employeeHasImage;
    }

    public void setEmployeeHasImage(int employeeHasImage) {
        this.employeeHasImage = employeeHasImage;
    }

    public String getEmployeeImageLink() {
        return employeeImageLink;
    }

    public void setEmployeeImageLink(String employeeImageLink) {
        this.employeeImageLink = employeeImageLink;
    }

    public String getEmployeeAbb() {
        return employeeAbb;
    }

    public void setEmployeeAbb(String employeeAbb) {
        this.employeeAbb = employeeAbb;
    }

    public String getEmployeeUserSubAccountType() {
        return employeeUserSubAccountType;
    }

    public void setEmployeeUserSubAccountType(String employeeUserSubAccountType) {
        this.employeeUserSubAccountType = employeeUserSubAccountType;
    }

    public int getEmployeeUserIsOnline() {
        return employeeUserIsOnline;
    }

    public void setEmployeeUserIsOnline(int employeeUserIsOnline) {
        this.employeeUserIsOnline = employeeUserIsOnline;
    }

    public String getEmployeeAttendanceTodayText() {
        return employeeAttendanceTodayText;
    }

    public void setEmployeeAttendanceTodayText(String employeeAttendanceTodayText) {
        this.employeeAttendanceTodayText = employeeAttendanceTodayText;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }
}