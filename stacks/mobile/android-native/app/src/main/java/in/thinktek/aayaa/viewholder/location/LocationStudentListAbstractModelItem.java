package in.thinktek.aayaa.viewholder.location;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class LocationStudentListAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int rootLayout;

    private String studentLectureAttendance1;
    private String studentLectureAttendance2;
    private String studentLectureAttendance3;
    private String studentLectureAttendance4;
    private String studentLectureAttendance5;
    private String studentLectureAttendance6;
    private String studentLectureAttendance7;
    private String studentLectureAttendance8;
    private String studentLectureAttendance9;
    private String studentLectureAttendance10;

    private int isInsideSchool;
    private String attendanceTag;
    private int studentIsExpected;
    private String studentUserName;
    private int studentUserHasImage;
    private String studentUserImageLink;
    private String studentUserAbb;
    private String studentRollNumber;
    private String studentUserSubAccountType;
    private int attendanceTaken;
    private int numberOfLectures;
    private int studentId;
    private String distanceTag;
    private String classDivisionTag;
    private int isStudents;
    private double userLat;
    private double userLan;

    private String attendanceEmployeeDayTag1;
    private String attendanceEmployeeDayTag2;
    private String attendanceEmployeeDayTag3;
    private String attendanceEmployeeDayTag4;
    private String attendanceEmployeeDayTag5;
    private String attendanceEmployeeDayTag6;
    private String attendanceEmployeeDayTag7;
    private String attendanceEmployeeDayTag8;
    private String attendanceEmployeeDayTag9;
    private String attendanceEmployeeDayTag10;

    private String headerTitle;

    LocationStudentListAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof LocationStudentListAbstractModelItem) {
            LocationStudentListAbstractModelItem inItem = (LocationStudentListAbstractModelItem) inObject;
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

    String getStudentLectureAttendance1() {
        return studentLectureAttendance1;
    }

    public void setStudentLectureAttendance1(String studentLectureAttendance1) {
        this.studentLectureAttendance1 = studentLectureAttendance1;
    }

    public String getStudentLectureAttendance2() {
        return studentLectureAttendance2;
    }

    public void setStudentLectureAttendance2(String studentLectureAttendance2) {
        this.studentLectureAttendance2 = studentLectureAttendance2;
    }

    public String getStudentLectureAttendance3() {
        return studentLectureAttendance3;
    }

    public void setStudentLectureAttendance3(String studentLectureAttendance3) {
        this.studentLectureAttendance3 = studentLectureAttendance3;
    }

    public String getStudentLectureAttendance4() {
        return studentLectureAttendance4;
    }

    public void setStudentLectureAttendance4(String studentLectureAttendance4) {
        this.studentLectureAttendance4 = studentLectureAttendance4;
    }

    public String getStudentLectureAttendance5() {
        return studentLectureAttendance5;
    }

    public void setStudentLectureAttendance5(String studentLectureAttendance5) {
        this.studentLectureAttendance5 = studentLectureAttendance5;
    }

    public String getStudentLectureAttendance6() {
        return studentLectureAttendance6;
    }

    public void setStudentLectureAttendance6(String studentLectureAttendance6) {
        this.studentLectureAttendance6 = studentLectureAttendance6;
    }

    public String getStudentLectureAttendance7() {
        return studentLectureAttendance7;
    }

    public void setStudentLectureAttendance7(String studentLectureAttendance7) {
        this.studentLectureAttendance7 = studentLectureAttendance7;
    }

    public String getStudentLectureAttendance8() {
        return studentLectureAttendance8;
    }

    public void setStudentLectureAttendance8(String studentLectureAttendance8) {
        this.studentLectureAttendance8 = studentLectureAttendance8;
    }

    public String getStudentLectureAttendance9() {
        return studentLectureAttendance9;
    }

    public void setStudentLectureAttendance9(String studentLectureAttendance9) {
        this.studentLectureAttendance9 = studentLectureAttendance9;
    }

    public String getStudentLectureAttendance10() {
        return studentLectureAttendance10;
    }

    public void setStudentLectureAttendance10(String studentLectureAttendance10) {
        this.studentLectureAttendance10 = studentLectureAttendance10;
    }

    public int getIsInsideSchool() {
        return isInsideSchool;
    }

    public void setIsInsideSchool(int isInsideSchool) {
        this.isInsideSchool = isInsideSchool;
    }

    public String getAttendanceTag() {
        return attendanceTag;
    }

    public void setAttendanceTag(String attendanceTag) {
        this.attendanceTag = attendanceTag;
    }

    public int getStudentIsExpected() {
        return studentIsExpected;
    }

    public void setStudentIsExpected(int studentIsExpected) {
        this.studentIsExpected = studentIsExpected;
    }

    public String getStudentUserName() {
        return studentUserName;
    }

    public void setStudentUserName(String studentUserName) {
        this.studentUserName = studentUserName;
    }

    public int getStudentUserHasImage() {
        return studentUserHasImage;
    }

    public void setStudentUserHasImage(int studentUserHasImage) {
        this.studentUserHasImage = studentUserHasImage;
    }

    public String getStudentUserImageLink() {
        return studentUserImageLink;
    }

    public void setStudentUserImageLink(String studentUserImageLink) {
        this.studentUserImageLink = studentUserImageLink;
    }

    public String getStudentUserAbb() {
        return studentUserAbb;
    }

    public void setStudentUserAbb(String studentUserAbb) {
        this.studentUserAbb = studentUserAbb;
    }

    public String getStudentRollNumber() {
        return studentRollNumber;
    }

    public void setStudentRollNumber(String studentRollNumber) {
        this.studentRollNumber = studentRollNumber;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public void setStudentUserSubAccountType(String studentUserSubAccountType) {
        this.studentUserSubAccountType = studentUserSubAccountType;
    }

    public int getAttendanceTaken() {
        return attendanceTaken;
    }

    public void setAttendanceTaken(int attendanceTaken) {
        this.attendanceTaken = attendanceTaken;
    }

    public int getNumberOfLectures() {
        return numberOfLectures;
    }

    public void setNumberOfLectures(int numberOfLectures) {
        this.numberOfLectures = numberOfLectures;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getDistanceTag() {
        return distanceTag;
    }

    public void setDistanceTag(String distanceTag) {
        this.distanceTag = distanceTag;
    }

    public String getClassDivisionTag() {
        return classDivisionTag;
    }

    public void setClassDivisionTag(String classDivisionTag) {
        this.classDivisionTag = classDivisionTag;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }

    public int getIsStudents() {
        return isStudents;
    }

    public void setIsStudents(int isStudents) {
        this.isStudents = isStudents;
    }

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public double getUserLat() {
        return userLat;
    }

    public void setUserLat(double userLat) {
        this.userLat = userLat;
    }

    public double getUserLan() {
        return userLan;
    }

    public void setUserLan(double userLan) {
        this.userLan = userLan;
    }

    public String getAttendanceEmployeeDayTag1() {
        return attendanceEmployeeDayTag1;
    }

    public void setAttendanceEmployeeDayTag1(String attendanceEmployeeDayTag1) {
        this.attendanceEmployeeDayTag1 = attendanceEmployeeDayTag1;
    }

    public String getAttendanceEmployeeDayTag2() {
        return attendanceEmployeeDayTag2;
    }

    public void setAttendanceEmployeeDayTag2(String attendanceEmployeeDayTag2) {
        this.attendanceEmployeeDayTag2 = attendanceEmployeeDayTag2;
    }

    public String getAttendanceEmployeeDayTag3() {
        return attendanceEmployeeDayTag3;
    }

    public void setAttendanceEmployeeDayTag3(String attendanceEmployeeDayTag3) {
        this.attendanceEmployeeDayTag3 = attendanceEmployeeDayTag3;
    }

    public String getAttendanceEmployeeDayTag4() {
        return attendanceEmployeeDayTag4;
    }

    public void setAttendanceEmployeeDayTag4(String attendanceEmployeeDayTag4) {
        this.attendanceEmployeeDayTag4 = attendanceEmployeeDayTag4;
    }

    public String getAttendanceEmployeeDayTag5() {
        return attendanceEmployeeDayTag5;
    }

    public void setAttendanceEmployeeDayTag5(String attendanceEmployeeDayTag5) {
        this.attendanceEmployeeDayTag5 = attendanceEmployeeDayTag5;
    }

    public String getAttendanceEmployeeDayTag6() {
        return attendanceEmployeeDayTag6;
    }

    public void setAttendanceEmployeeDayTag6(String attendanceEmployeeDayTag6) {
        this.attendanceEmployeeDayTag6 = attendanceEmployeeDayTag6;
    }

    public String getAttendanceEmployeeDayTag7() {
        return attendanceEmployeeDayTag7;
    }

    public void setAttendanceEmployeeDayTag7(String attendanceEmployeeDayTag7) {
        this.attendanceEmployeeDayTag7 = attendanceEmployeeDayTag7;
    }

    public String getAttendanceEmployeeDayTag8() {
        return attendanceEmployeeDayTag8;
    }

    public void setAttendanceEmployeeDayTag8(String attendanceEmployeeDayTag8) {
        this.attendanceEmployeeDayTag8 = attendanceEmployeeDayTag8;
    }

    public String getAttendanceEmployeeDayTag9() {
        return attendanceEmployeeDayTag9;
    }

    public void setAttendanceEmployeeDayTag9(String attendanceEmployeeDayTag9) {
        this.attendanceEmployeeDayTag9 = attendanceEmployeeDayTag9;
    }

    public String getAttendanceEmployeeDayTag10() {
        return attendanceEmployeeDayTag10;
    }

    public void setAttendanceEmployeeDayTag10(String attendanceEmployeeDayTag10) {
        this.attendanceEmployeeDayTag10 = attendanceEmployeeDayTag10;
    }
}