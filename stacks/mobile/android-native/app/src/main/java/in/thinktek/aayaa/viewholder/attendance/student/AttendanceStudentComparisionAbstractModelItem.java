package in.thinktek.aayaa.viewholder.attendance.student;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AttendanceStudentComparisionAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int rootLayout;
    private int totalNumberOfDays;
    private int presentCount;
    private int absentCount;
    private double divisionUser;
    private double divisionAverage;
    private double divisionLower;
    private double divisionHighest;
    private double classUser;
    private double classAverage;
    private double classLower;
    private double classHighest;
    private String attendanceStudentHeaderType;
    private int attendanceStudentComparisionAdapterPosition;

    AttendanceStudentComparisionAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AttendanceStudentComparisionAbstractModelItem) {
            AttendanceStudentComparisionAbstractModelItem inItem = (AttendanceStudentComparisionAbstractModelItem) inObject;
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

    public int getTotalNumberOfDays() {
        return totalNumberOfDays;
    }

    public void setTotalNumberOfDays(int totalNumberOfDays) {
        this.totalNumberOfDays = totalNumberOfDays;
    }

    public int getPresentCount() {
        return presentCount;
    }

    public void setPresentCount(int presentCount) {
        this.presentCount = presentCount;
    }

    public int getAbsentCount() {
        return absentCount;
    }

    public void setAbsentCount(int absentCount) {
        this.absentCount = absentCount;
    }

    public double getDivisionUser() {
        return divisionUser;
    }

    public void setDivisionUser(double divisionUser) {
        this.divisionUser = divisionUser;
    }

    public double getDivisionAverage() {
        return divisionAverage;
    }

    public void setDivisionAverage(double divisionAverage) {
        this.divisionAverage = divisionAverage;
    }

    public double getDivisionLower() {
        return divisionLower;
    }

    public void setDivisionLower(double divisionLower) {
        this.divisionLower = divisionLower;
    }

    public double getDivisionHighest() {
        return divisionHighest;
    }

    public void setDivisionHighest(double divisionHighest) {
        this.divisionHighest = divisionHighest;
    }

    public double getClassUser() {
        return classUser;
    }

    public void setClassUser(double classUser) {
        this.classUser = classUser;
    }

    public double getClassAverage() {
        return classAverage;
    }

    public void setClassAverage(double classAverage) {
        this.classAverage = classAverage;
    }

    public double getClassLower() {
        return classLower;
    }

    public void setClassLower(double classLower) {
        this.classLower = classLower;
    }

    public double getClassHighest() {
        return classHighest;
    }

    public void setClassHighest(double classHighest) {
        this.classHighest = classHighest;
    }

    public int getAttendanceStudentComparisionAdapterPosition() {
        return attendanceStudentComparisionAdapterPosition;
    }

    public void setAttendanceStudentComparisionAdapterPosition(int attendanceStudentComparisionAdapterPosition) {
        this.attendanceStudentComparisionAdapterPosition = attendanceStudentComparisionAdapterPosition;
    }

    public String getAttendanceStudentHeaderType() {
        return attendanceStudentHeaderType;
    }

    public void setAttendanceStudentHeaderType(String attendanceStudentHeaderType) {
        this.attendanceStudentHeaderType = attendanceStudentHeaderType;
    }
}