package in.thinktek.aayaa.viewholder.evaluate.student.attendance;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AttendanceEvaluateStudentSubjectTeacherAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;

    private int totalSubject;
    private int totalSubjectStudentAttendance;
    private double totalSubjectStudentAttendancePercentage;
    private double totalSubjectDivisionAttendancePercentage;
    private double totalSubjectClassAttendancePercentage;
    private String subjectTitle;
    private String teacherName;
    private int teacherHasImage;
    private String teacherAbb;
    private String teacherImageLink;
    private int teacherId;
    private int teacherUserPrimeId;
    private String teacherUserSubAccountType;

    private int rootLayout;
    private int adapterPosition;
    private String headerTitle;

    private String studentFirstName = "";
    private String studentUserSubAccountType = "";

    AttendanceEvaluateStudentSubjectTeacherAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AttendanceEvaluateStudentSubjectTeacherAbstractModelItem) {
            AttendanceEvaluateStudentSubjectTeacherAbstractModelItem inItem = (AttendanceEvaluateStudentSubjectTeacherAbstractModelItem) inObject;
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

    public int getTotalSubject() {
        return totalSubject;
    }

    public void setTotalSubject(int totalSubject) {
        this.totalSubject = totalSubject;
    }

    public int getTotalSubjectStudentAttendance() {
        return totalSubjectStudentAttendance;
    }

    public void setTotalSubjectStudentAttendance(int totalSubjectStudentAttendance) {
        this.totalSubjectStudentAttendance = totalSubjectStudentAttendance;
    }

    public double getTotalSubjectStudentAttendancePercentage() {
        return totalSubjectStudentAttendancePercentage;
    }

    public void setTotalSubjectStudentAttendancePercentage(double totalSubjectStudentAttendancePercentage) {
        this.totalSubjectStudentAttendancePercentage = totalSubjectStudentAttendancePercentage;
    }

    public double getTotalSubjectDivisionAttendancePercentage() {
        return totalSubjectDivisionAttendancePercentage;
    }

    public void setTotalSubjectDivisionAttendancePercentage(double totalSubjectDivisionAttendancePercentage) {
        this.totalSubjectDivisionAttendancePercentage = totalSubjectDivisionAttendancePercentage;
    }

    public double getTotalSubjectClassAttendancePercentage() {
        return totalSubjectClassAttendancePercentage;
    }

    public void setTotalSubjectClassAttendancePercentage(double totalSubjectClassAttendancePercentage) {
        this.totalSubjectClassAttendancePercentage = totalSubjectClassAttendancePercentage;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public void setSubjectTitle(String subjectTitle) {
        this.subjectTitle = subjectTitle;
    }

    public String getTeacherName() {
        return teacherName;
    }

    public void setTeacherName(String teacherName) {
        this.teacherName = teacherName;
    }

    public int getTeacherHasImage() {
        return teacherHasImage;
    }

    public void setTeacherHasImage(int teacherHasImage) {
        this.teacherHasImage = teacherHasImage;
    }

    public String getTeacherAbb() {
        return teacherAbb;
    }

    public void setTeacherAbb(String teacherAbb) {
        this.teacherAbb = teacherAbb;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }

    public void setTeacherImageLink(String teacherImageLink) {
        this.teacherImageLink = teacherImageLink;
    }

    public int getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(int teacherId) {
        this.teacherId = teacherId;
    }

    public int getTeacherUserPrimeId() {
        return teacherUserPrimeId;
    }

    public void setTeacherUserPrimeId(int teacherUserPrimeId) {
        this.teacherUserPrimeId = teacherUserPrimeId;
    }

    public String getTeacherUserSubAccountType() {
        return teacherUserSubAccountType;
    }

    public void setTeacherUserSubAccountType(String teacherUserSubAccountType) {
        this.teacherUserSubAccountType = teacherUserSubAccountType;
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