package in.thinktek.aayaa.viewholder.schoolStructure.division;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class DivisionMonitorsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int divisionMonitorsRootLayout;
    private int divisionMonitorsAdapterPosition;

    private int divisionMonitorId;
    private String studentName;
    private String studentAbb;
    private int studentHasImage;
    private String studentImageLink;
    private String studentUserSubAccountType;
    private View coordinatorLayout;

    DivisionMonitorsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof DivisionMonitorsAbstractModelItem) {
            DivisionMonitorsAbstractModelItem inItem = (DivisionMonitorsAbstractModelItem) inObject;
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

    public int getDivisionMonitorsRootLayout() {
        return divisionMonitorsRootLayout;
    }

    public void setDivisionMonitorsRootLayout(int divisionMonitorsRootLayout) {
        this.divisionMonitorsRootLayout = divisionMonitorsRootLayout;
    }

    public int getDivisionMonitorsAdapterPosition() {
        return divisionMonitorsAdapterPosition;
    }

    public void setDivisionMonitorsAdapterPosition(int divisionMonitorsAdapterPosition) {
        this.divisionMonitorsAdapterPosition = divisionMonitorsAdapterPosition;
    }

    public int getDivisionMonitorId() {
        return divisionMonitorId;
    }

    public void setDivisionMonitorId(int divisionMonitorId) {
        this.divisionMonitorId = divisionMonitorId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentAbb() {
        return studentAbb;
    }

    public void setStudentAbb(String studentAbb) {
        this.studentAbb = studentAbb;
    }

    public int getStudentHasImage() {
        return studentHasImage;
    }

    public void setStudentHasImage(int studentHasImage) {
        this.studentHasImage = studentHasImage;
    }

    public String getStudentImageLink() {
        return studentImageLink;
    }

    public void setStudentImageLink(String studentImageLink) {
        this.studentImageLink = studentImageLink;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public void setStudentUserSubAccountType(String studentUserSubAccountType) {
        this.studentUserSubAccountType = studentUserSubAccountType;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }
}