package in.thinktek.aayaa.viewholder.evaluate.employee;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AttendanceEvaluateEmployeeOverallAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;

    private int totalOverall;
    private int totalOverallEmployeeAttendance;
    private double totalOverallEmployeeAttendancePercentage;
    private double totalOverallSchoolAttendancePercentage;

    private int rootLayout;
    private int adapterPosition;
    private String headerTitle;

    AttendanceEvaluateEmployeeOverallAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AttendanceEvaluateEmployeeOverallAbstractModelItem) {
            AttendanceEvaluateEmployeeOverallAbstractModelItem inItem = (AttendanceEvaluateEmployeeOverallAbstractModelItem) inObject;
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

    int getTotalOverall() {
        return totalOverall;
    }

    public void setTotalOverall(int totalOverall) {
        this.totalOverall = totalOverall;
    }

    int getTotalOverallEmployeeAttendance() {
        return totalOverallEmployeeAttendance;
    }

    public void setTotalOverallEmployeeAttendance(int totalOverallEmployeeAttendance) {
        this.totalOverallEmployeeAttendance = totalOverallEmployeeAttendance;
    }

    double getTotalOverallEmployeeAttendancePercentage() {
        return totalOverallEmployeeAttendancePercentage;
    }

    public void setTotalOverallEmployeeAttendancePercentage(double totalOverallEmployeeAttendancePercentage) {
        this.totalOverallEmployeeAttendancePercentage = totalOverallEmployeeAttendancePercentage;
    }

    double getTotalOverallSchoolAttendancePercentage() {
        return totalOverallSchoolAttendancePercentage;
    }

    public void setTotalOverallSchoolAttendancePercentage(double totalOverallSchoolAttendancePercentage) {
        this.totalOverallSchoolAttendancePercentage = totalOverallSchoolAttendancePercentage;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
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
}