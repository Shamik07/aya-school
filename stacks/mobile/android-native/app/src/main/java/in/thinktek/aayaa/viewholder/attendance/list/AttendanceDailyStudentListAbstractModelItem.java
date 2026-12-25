package in.thinktek.aayaa.viewholder.attendance.list;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AttendanceDailyStudentListAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int attendanceDailyStudentListId;
    private int rootLayout;
    private int adapterPosition;

    private String studentUserName;
    private String studentUserAbb;
    private int studentUserHasImage;
    private String studentUserImageLink;
    private String studentUserSubAccountType;
    private int studentIsExpected;
    private String studentRollNumber;

    private String studentDayAttendance1;
    private String studentDayAttendance2;
    private String studentDayAttendance3;
    private String studentDayAttendance4;
    private String studentDayAttendance5;
    private String studentDayAttendance6;
    private String studentDayAttendance7;
    private String studentDayAttendance8;
    private String studentDayAttendance9;
    private String studentDayAttendance10;

    private int studentDayTag1;
    private int studentDayTag2;
    private int studentDayTag3;
    private int studentDayTag4;
    private int studentDayTag5;
    private int studentDayTag6;
    private int studentDayTag7;
    private int studentDayTag8;
    private int studentDayTag9;
    private int studentDayTag10;

    private int attendanceTaken;
    private int studentIsPresent;

    private View coordinatorLayout;


    AttendanceDailyStudentListAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AttendanceDailyStudentListAbstractModelItem) {
            AttendanceDailyStudentListAbstractModelItem inItem = (AttendanceDailyStudentListAbstractModelItem) inObject;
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

    int getAttendanceDailyStudentListId() {
        return attendanceDailyStudentListId;
    }

    public void setAttendanceDailyStudentListId(int attendanceDailyStudentListId) {
        this.attendanceDailyStudentListId = attendanceDailyStudentListId;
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

    void setAdapterPosition(int adapterPosition) {
        this.adapterPosition = adapterPosition;
    }

    String getStudentUserName() {
        return studentUserName;
    }

    public void setStudentUserName(String studentUserName) {
        this.studentUserName = studentUserName;
    }

    String getStudentUserAbb() {
        return studentUserAbb;
    }

    public void setStudentUserAbb(String studentUserAbb) {
        this.studentUserAbb = studentUserAbb;
    }

    int getStudentUserHasImage() {
        return studentUserHasImage;
    }

    public void setStudentUserHasImage(int studentUserHasImage) {
        this.studentUserHasImage = studentUserHasImage;
    }

    String getStudentUserImageLink() {
        return studentUserImageLink;
    }

    public void setStudentUserImageLink(String studentUserImageLink) {
        this.studentUserImageLink = studentUserImageLink;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public void setStudentUserSubAccountType(String studentUserSubAccountType) {
        this.studentUserSubAccountType = studentUserSubAccountType;
    }

    int getStudentIsExpected() {
        return studentIsExpected;
    }

    public void setStudentIsExpected(int studentIsExpected) {
        this.studentIsExpected = studentIsExpected;
    }

    public String getStudentRollNumber() {
        return studentRollNumber;
    }

    public void setStudentRollNumber(String studentRollNumber) {
        this.studentRollNumber = studentRollNumber;
    }

    String getStudentDayAttendance1() {
        return studentDayAttendance1;
    }

    public void setStudentDayAttendance1(String studentDayAttendance1) {
        this.studentDayAttendance1 = studentDayAttendance1;
    }

    String getStudentDayAttendance2() {
        return studentDayAttendance2;
    }

    public void setStudentDayAttendance2(String studentDayAttendance2) {
        this.studentDayAttendance2 = studentDayAttendance2;
    }

    String getStudentDayAttendance3() {
        return studentDayAttendance3;
    }

    public void setStudentDayAttendance3(String studentDayAttendance3) {
        this.studentDayAttendance3 = studentDayAttendance3;
    }

    String getStudentDayAttendance4() {
        return studentDayAttendance4;
    }

    public void setStudentDayAttendance4(String studentDayAttendance4) {
        this.studentDayAttendance4 = studentDayAttendance4;
    }

    String getStudentDayAttendance5() {
        return studentDayAttendance5;
    }

    public void setStudentDayAttendance5(String studentDayAttendance5) {
        this.studentDayAttendance5 = studentDayAttendance5;
    }

    String getStudentDayAttendance6() {
        return studentDayAttendance6;
    }

    public void setStudentDayAttendance6(String studentDayAttendance6) {
        this.studentDayAttendance6 = studentDayAttendance6;
    }

    String getStudentDayAttendance7() {
        return studentDayAttendance7;
    }

    public void setStudentDayAttendance7(String studentDayAttendance7) {
        this.studentDayAttendance7 = studentDayAttendance7;
    }

    String getStudentDayAttendance8() {
        return studentDayAttendance8;
    }

    public void setStudentDayAttendance8(String studentDayAttendance8) {
        this.studentDayAttendance8 = studentDayAttendance8;
    }

    String getStudentDayAttendance9() {
        return studentDayAttendance9;
    }

    public void setStudentDayAttendance9(String studentDayAttendance9) {
        this.studentDayAttendance9 = studentDayAttendance9;
    }

    String getStudentDayAttendance10() {
        return studentDayAttendance10;
    }

    public void setStudentDayAttendance10(String studentDayAttendance10) {
        this.studentDayAttendance10 = studentDayAttendance10;
    }

    int getStudentDayTag1() {
        return studentDayTag1;
    }

    public void setStudentDayTag1(int studentDayTag1) {
        this.studentDayTag1 = studentDayTag1;
    }

    int getStudentDayTag2() {
        return studentDayTag2;
    }

    public void setStudentDayTag2(int studentDayTag2) {
        this.studentDayTag2 = studentDayTag2;
    }

    int getStudentDayTag3() {
        return studentDayTag3;
    }

    public void setStudentDayTag3(int studentDayTag3) {
        this.studentDayTag3 = studentDayTag3;
    }

    int getStudentDayTag4() {
        return studentDayTag4;
    }

    public void setStudentDayTag4(int studentDayTag4) {
        this.studentDayTag4 = studentDayTag4;
    }

    int getStudentDayTag5() {
        return studentDayTag5;
    }

    public void setStudentDayTag5(int studentDayTag5) {
        this.studentDayTag5 = studentDayTag5;
    }

    int getStudentDayTag6() {
        return studentDayTag6;
    }

    public void setStudentDayTag6(int studentDayTag6) {
        this.studentDayTag6 = studentDayTag6;
    }

    int getStudentDayTag7() {
        return studentDayTag7;
    }

    public void setStudentDayTag7(int studentDayTag7) {
        this.studentDayTag7 = studentDayTag7;
    }

    int getStudentDayTag8() {
        return studentDayTag8;
    }

    public void setStudentDayTag8(int studentDayTag8) {
        this.studentDayTag8 = studentDayTag8;
    }

    int getStudentDayTag9() {
        return studentDayTag9;
    }

    public void setStudentDayTag9(int studentDayTag9) {
        this.studentDayTag9 = studentDayTag9;
    }

    int getStudentDayTag10() {
        return studentDayTag10;
    }

    public void setStudentDayTag10(int studentDayTag10) {
        this.studentDayTag10 = studentDayTag10;
    }

    public int getAttendanceTaken() {
        return attendanceTaken;
    }

    public void setAttendanceTaken(int attendanceTaken) {
        this.attendanceTaken = attendanceTaken;
    }

    int getStudentIsPresent() {
        return studentIsPresent;
    }

    public void setStudentIsPresent(int studentIsPresent) {
        this.studentIsPresent = studentIsPresent;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }
}