package in.thinktek.aayaa.viewholder.attendance.list;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AttendanceDefaulterStudentsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int attendanceDefaulterStudentsRootLayout;
    private int attendanceDefaulterStudentsAdapterPosition;

    private int defaultersListStudentId;
    private int studentId;
    private int totalLectures;
    int lecturesAttended;
    private String studentName;
    private String studentUserSubAccountType;
    String studentAbb;
    private int studentHasImage;
    private String studentImageLink;
    String studentPhoneNumber;
    private int attendancePercentage;

    AttendanceDefaulterStudentsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AttendanceDefaulterStudentsAbstractModelItem) {
            AttendanceDefaulterStudentsAbstractModelItem inItem = (AttendanceDefaulterStudentsAbstractModelItem) inObject;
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

    int getAttendanceDefaulterStudentsRootLayout() {
        return attendanceDefaulterStudentsRootLayout;
    }

    public void setAttendanceDefaulterStudentsRootLayout(int attendanceDefaulterStudentsRootLayout) {
        this.attendanceDefaulterStudentsRootLayout = attendanceDefaulterStudentsRootLayout;
    }

    public int getAttendanceDefaulterStudentsAdapterPosition() {
        return attendanceDefaulterStudentsAdapterPosition;
    }

    public void setAttendanceDefaulterStudentsAdapterPosition(int attendanceDefaulterStudentsAdapterPosition) {
        this.attendanceDefaulterStudentsAdapterPosition = attendanceDefaulterStudentsAdapterPosition;
    }

    public int getDefaultersListStudentId() {
        return defaultersListStudentId;
    }

    public void setDefaultersListStudentId(int defaultersListStudentId) {
        this.defaultersListStudentId = defaultersListStudentId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getTotalLectures() {
        return totalLectures;
    }

    public void setTotalLectures(int totalLectures) {
        this.totalLectures = totalLectures;
    }

    public int getLecturesAttended() {
        return lecturesAttended;
    }

    public void setLecturesAttended(int lecturesAttended) {
        this.lecturesAttended = lecturesAttended;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public void setStudentUserSubAccountType(String studentUserSubAccountType) {
        this.studentUserSubAccountType = studentUserSubAccountType;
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

    public String getStudentPhoneNumber() {
        return studentPhoneNumber;
    }

    public void setStudentPhoneNumber(String studentPhoneNumber) {
        this.studentPhoneNumber = studentPhoneNumber;
    }

    public int getAttendancePercentage() {
        return attendancePercentage;
    }

    public void setAttendancePercentage(int attendancePercentage) {
        this.attendancePercentage = attendancePercentage;
    }
}