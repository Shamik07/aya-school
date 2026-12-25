package in.thinktek.aayaa.viewholder.evaluate.student.attendance;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AttendanceEvaluateStudentOverallAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;

    private int totalOverall;
    private int totalOverallStudentAttendance;
    private double totalOverallStudentAttendancePercentage;
    private double totalOverallDivisionAttendancePercentage;
    private double totalOverallClassAttendancePercentage;
    private double totalOverallSchoolAttendancePercentage;

    private int rootLayout;
    private int adapterPosition;
    private String headerTitle;
    private String studentFirstName = "";
    private String studentUserSubAccountType = "";

    AttendanceEvaluateStudentOverallAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AttendanceEvaluateStudentOverallAbstractModelItem) {
            AttendanceEvaluateStudentOverallAbstractModelItem inItem = (AttendanceEvaluateStudentOverallAbstractModelItem) inObject;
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

    public int getTotalOverall() {
        return totalOverall;
    }

    public void setTotalOverall(int totalOverall) {
        this.totalOverall = totalOverall;
    }

    public int getTotalOverallStudentAttendance() {
        return totalOverallStudentAttendance;
    }

    public void setTotalOverallStudentAttendance(int totalOverallStudentAttendance) {
        this.totalOverallStudentAttendance = totalOverallStudentAttendance;
    }

    public double getTotalOverallStudentAttendancePercentage() {
        return totalOverallStudentAttendancePercentage;
    }

    public void setTotalOverallStudentAttendancePercentage(double totalOverallStudentAttendancePercentage) {
        this.totalOverallStudentAttendancePercentage = totalOverallStudentAttendancePercentage;
    }

    public double getTotalOverallDivisionAttendancePercentage() {
        return totalOverallDivisionAttendancePercentage;
    }

    public void setTotalOverallDivisionAttendancePercentage(double totalOverallDivisionAttendancePercentage) {
        this.totalOverallDivisionAttendancePercentage = totalOverallDivisionAttendancePercentage;
    }

    public double getTotalOverallClassAttendancePercentage() {
        return totalOverallClassAttendancePercentage;
    }

    public void setTotalOverallClassAttendancePercentage(double totalOverallClassAttendancePercentage) {
        this.totalOverallClassAttendancePercentage = totalOverallClassAttendancePercentage;
    }

    public double getTotalOverallSchoolAttendancePercentage() {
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

    public String getStudentFirstName() {
        return studentFirstName;
    }

    public void setStudentFirstName(String studentFirstName) {
        this.studentFirstName = studentFirstName;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public void setStudentUserSubAccountType(String studentUserSubAccountType) {
        this.studentUserSubAccountType = studentUserSubAccountType;
    }
}