package in.thinktek.aayaa.viewholder.attendance.list;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AttendanceDailyEmployeeListAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int attendanceDailyEmployeeListId;
    private int rootLayout;
    private int adapterPosition;

    private String employeeUserName;
    private String employeeUserAbb;
    private int employeeUserHasImage;
    private String employeeUserImageLink;
    private String employeeUserSubAccountType;
    private int employeeIsExpected;
    private String shiftStartFinal;
    private String employeeJobTitle;
    private int userIsOnline;

    private String employeeDayAttendance1;
    private String employeeDayAttendance2;
    private String employeeDayAttendance3;
    private String employeeDayAttendance4;
    private String employeeDayAttendance5;
    private String employeeDayAttendance6;
    private String employeeDayAttendance7;
    private String employeeDayAttendance8;
    private String employeeDayAttendance9;
    private String employeeDayAttendance10;

    private int employeeDayTag1;
    private int employeeDayTag2;
    private int employeeDayTag3;
    private int employeeDayTag4;
    private int employeeDayTag5;
    private int employeeDayTag6;
    private int employeeDayTag7;
    private int employeeDayTag8;
    private int employeeDayTag9;
    private int employeeDayTag10;

    private int attendanceTaken;
    private int employeeIsPresent;

    private int isExpired;
    private int isLive;
    private int isPending;
    private int isLate;

    private View coordinatorLayout;

    AttendanceDailyEmployeeListAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AttendanceDailyEmployeeListAbstractModelItem) {
            AttendanceDailyEmployeeListAbstractModelItem inItem = (AttendanceDailyEmployeeListAbstractModelItem) inObject;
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

    int getAttendanceDailyEmployeeListId() {
        return attendanceDailyEmployeeListId;
    }

    public void setAttendanceDailyEmployeeListId(int attendanceDailyEmployeeListId) {
        this.attendanceDailyEmployeeListId = attendanceDailyEmployeeListId;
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

    String getEmployeeUserName() {
        return employeeUserName;
    }

    public void setEmployeeUserName(String employeeUserName) {
        this.employeeUserName = employeeUserName;
    }

    String getEmployeeUserAbb() {
        return employeeUserAbb;
    }

    public void setEmployeeUserAbb(String employeeUserAbb) {
        this.employeeUserAbb = employeeUserAbb;
    }

    int getEmployeeUserHasImage() {
        return employeeUserHasImage;
    }

    public void setEmployeeUserHasImage(int employeeUserHasImage) {
        this.employeeUserHasImage = employeeUserHasImage;
    }

    String getEmployeeUserImageLink() {
        return employeeUserImageLink;
    }

    public void setEmployeeUserImageLink(String employeeUserImageLink) {
        this.employeeUserImageLink = employeeUserImageLink;
    }

    public String getEmployeeUserSubAccountType() {
        return employeeUserSubAccountType;
    }

    public void setEmployeeUserSubAccountType(String employeeUserSubAccountType) {
        this.employeeUserSubAccountType = employeeUserSubAccountType;
    }

    int getEmployeeIsExpected() {
        return employeeIsExpected;
    }

    public void setEmployeeIsExpected(int employeeIsExpected) {
        this.employeeIsExpected = employeeIsExpected;
    }

    public String getShiftStartFinal() {
        return shiftStartFinal;
    }

    public void setShiftStartFinal(String shiftStartFinal) {
        this.shiftStartFinal = shiftStartFinal;
    }

    public String getEmployeeJobTitle() {
        return employeeJobTitle;
    }

    public void setEmployeeJobTitle(String employeeJobTitle) {
        this.employeeJobTitle = employeeJobTitle;
    }

    String getEmployeeDayAttendance1() {
        return employeeDayAttendance1;
    }

    public void setEmployeeDayAttendance1(String employeeDayAttendance1) {
        this.employeeDayAttendance1 = employeeDayAttendance1;
    }

    String getEmployeeDayAttendance2() {
        return employeeDayAttendance2;
    }

    public void setEmployeeDayAttendance2(String employeeDayAttendance2) {
        this.employeeDayAttendance2 = employeeDayAttendance2;
    }

    String getEmployeeDayAttendance3() {
        return employeeDayAttendance3;
    }

    public void setEmployeeDayAttendance3(String employeeDayAttendance3) {
        this.employeeDayAttendance3 = employeeDayAttendance3;
    }

    String getEmployeeDayAttendance4() {
        return employeeDayAttendance4;
    }

    public void setEmployeeDayAttendance4(String employeeDayAttendance4) {
        this.employeeDayAttendance4 = employeeDayAttendance4;
    }

    String getEmployeeDayAttendance5() {
        return employeeDayAttendance5;
    }

    public void setEmployeeDayAttendance5(String employeeDayAttendance5) {
        this.employeeDayAttendance5 = employeeDayAttendance5;
    }

    String getEmployeeDayAttendance6() {
        return employeeDayAttendance6;
    }

    public void setEmployeeDayAttendance6(String employeeDayAttendance6) {
        this.employeeDayAttendance6 = employeeDayAttendance6;
    }

    String getEmployeeDayAttendance7() {
        return employeeDayAttendance7;
    }

    public void setEmployeeDayAttendance7(String employeeDayAttendance7) {
        this.employeeDayAttendance7 = employeeDayAttendance7;
    }

    String getEmployeeDayAttendance8() {
        return employeeDayAttendance8;
    }

    public void setEmployeeDayAttendance8(String employeeDayAttendance8) {
        this.employeeDayAttendance8 = employeeDayAttendance8;
    }

    String getEmployeeDayAttendance9() {
        return employeeDayAttendance9;
    }

    public void setEmployeeDayAttendance9(String employeeDayAttendance9) {
        this.employeeDayAttendance9 = employeeDayAttendance9;
    }

    String getEmployeeDayAttendance10() {
        return employeeDayAttendance10;
    }

    public void setEmployeeDayAttendance10(String employeeDayAttendance10) {
        this.employeeDayAttendance10 = employeeDayAttendance10;
    }

    int getEmployeeDayTag1() {
        return employeeDayTag1;
    }

    public void setEmployeeDayTag1(int employeeDayTag1) {
        this.employeeDayTag1 = employeeDayTag1;
    }

    int getEmployeeDayTag2() {
        return employeeDayTag2;
    }

    public void setEmployeeDayTag2(int employeeDayTag2) {
        this.employeeDayTag2 = employeeDayTag2;
    }

    int getEmployeeDayTag3() {
        return employeeDayTag3;
    }

    public void setEmployeeDayTag3(int employeeDayTag3) {
        this.employeeDayTag3 = employeeDayTag3;
    }

    int getEmployeeDayTag4() {
        return employeeDayTag4;
    }

    public void setEmployeeDayTag4(int employeeDayTag4) {
        this.employeeDayTag4 = employeeDayTag4;
    }

    int getEmployeeDayTag5() {
        return employeeDayTag5;
    }

    public void setEmployeeDayTag5(int employeeDayTag5) {
        this.employeeDayTag5 = employeeDayTag5;
    }

    int getEmployeeDayTag6() {
        return employeeDayTag6;
    }

    public void setEmployeeDayTag6(int employeeDayTag6) {
        this.employeeDayTag6 = employeeDayTag6;
    }

    int getEmployeeDayTag7() {
        return employeeDayTag7;
    }

    public void setEmployeeDayTag7(int employeeDayTag7) {
        this.employeeDayTag7 = employeeDayTag7;
    }

    int getEmployeeDayTag8() {
        return employeeDayTag8;
    }

    public void setEmployeeDayTag8(int employeeDayTag8) {
        this.employeeDayTag8 = employeeDayTag8;
    }

    int getEmployeeDayTag9() {
        return employeeDayTag9;
    }

    public void setEmployeeDayTag9(int employeeDayTag9) {
        this.employeeDayTag9 = employeeDayTag9;
    }

    int getEmployeeDayTag10() {
        return employeeDayTag10;
    }

    public void setEmployeeDayTag10(int employeeDayTag10) {
        this.employeeDayTag10 = employeeDayTag10;
    }

    public int getAttendanceTaken() {
        return attendanceTaken;
    }

    public void setAttendanceTaken(int attendanceTaken) {
        this.attendanceTaken = attendanceTaken;
    }

    int getEmployeeIsPresent() {
        return employeeIsPresent;
    }

    public void setEmployeeIsPresent(int employeeIsPresent) {
        this.employeeIsPresent = employeeIsPresent;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }

    public int getUserIsOnline() {
        return userIsOnline;
    }

    public void setUserIsOnline(int userIsOnline) {
        this.userIsOnline = userIsOnline;
    }

    public int getIsExpired() {
        return isExpired;
    }

    public int getIsLive() {
        return isLive;
    }

    public int getIsPending() {
        return isPending;
    }

    public void setIsExpired(int isExpired) {
        this.isExpired = isExpired;
    }

    public void setIsLive(int isLive) {
        this.isLive = isLive;
    }

    public void setIsPending(int isPending) {
        this.isPending = isPending;
    }

    public int getIsLate() {
        return isLate;
    }

    public void setIsLate(int isLate) {
        this.isLate = isLate;
    }
}