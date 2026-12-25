package in.thinktek.aayaa.viewholder.attendance;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AttendanceAbsenteesAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private String absenteeDayAttendance1;
    private String absenteeDayAttendance2;
    private String absenteeDayAttendance3;
    private String absenteeDayAttendance4;
    private String absenteeDayAttendance5;
    private String absenteeDayAttendance6;
    private String absenteeDayAttendance7;
    private String absenteeDayAttendance8;
    private String absenteeDayAttendance9;
    private String absenteeDayAttendance10;
    private int absenteeDayTag1;
    private int absenteeDayTag2;
    private int absenteeDayTag3;
    private int absenteeDayTag4;
    private int absenteeDayTag5;
    private int absenteeDayTag6;
    private int absenteeDayTag7;
    private int absenteeDayTag8;
    private int absenteeDayTag9;
    private int absenteeDayTag10;

    private String absenteeUserName;
    private String absenteeUserSubtitle;
    private String absenteeUserAbb;
    private int absenteeUserHasImage;
    private String absenteeUserImageLink;
    private String absenteeUserSubAccountType;
    private int absenteeUserPrimeId;
    private int absenteeUserAccountId;
    private int absenteeUserIsOnline;
    private int absenteeUserIsStudent;
    private int absenteeUserIsExpected;
    private String absenteeUserRollNumber;
    private int typeDaily;
    private int attendanceId;

    private boolean noAbsenteesFound;
    private int absenteeRootLayout;
    private String absenteeHeaderType;

    AttendanceAbsenteesAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AttendanceAbsenteesAbstractModelItem) {
            AttendanceAbsenteesAbstractModelItem inItem = (AttendanceAbsenteesAbstractModelItem) inObject;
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

    public String getAbsenteeDayAttendance1() {
        return absenteeDayAttendance1;
    }

    public void setAbsenteeDayAttendance1(String absenteeDayAttendance1) {
        this.absenteeDayAttendance1 = absenteeDayAttendance1;
    }

    public String getAbsenteeDayAttendance2() {
        return absenteeDayAttendance2;
    }

    public void setAbsenteeDayAttendance2(String absenteeDayAttendance2) {
        this.absenteeDayAttendance2 = absenteeDayAttendance2;
    }

    public String getAbsenteeDayAttendance3() {
        return absenteeDayAttendance3;
    }

    public void setAbsenteeDayAttendance3(String absenteeDayAttendance3) {
        this.absenteeDayAttendance3 = absenteeDayAttendance3;
    }

    public String getAbsenteeDayAttendance4() {
        return absenteeDayAttendance4;
    }

    public void setAbsenteeDayAttendance4(String absenteeDayAttendance4) {
        this.absenteeDayAttendance4 = absenteeDayAttendance4;
    }

    public String getAbsenteeDayAttendance5() {
        return absenteeDayAttendance5;
    }

    public void setAbsenteeDayAttendance5(String absenteeDayAttendance5) {
        this.absenteeDayAttendance5 = absenteeDayAttendance5;
    }

    public String getAbsenteeDayAttendance6() {
        return absenteeDayAttendance6;
    }

    public void setAbsenteeDayAttendance6(String absenteeDayAttendance6) {
        this.absenteeDayAttendance6 = absenteeDayAttendance6;
    }

    public String getAbsenteeDayAttendance7() {
        return absenteeDayAttendance7;
    }

    public void setAbsenteeDayAttendance7(String absenteeDayAttendance7) {
        this.absenteeDayAttendance7 = absenteeDayAttendance7;
    }

    public String getAbsenteeDayAttendance8() {
        return absenteeDayAttendance8;
    }

    public void setAbsenteeDayAttendance8(String absenteeDayAttendance8) {
        this.absenteeDayAttendance8 = absenteeDayAttendance8;
    }

    public String getAbsenteeDayAttendance9() {
        return absenteeDayAttendance9;
    }

    public void setAbsenteeDayAttendance9(String absenteeDayAttendance9) {
        this.absenteeDayAttendance9 = absenteeDayAttendance9;
    }

    public String getAbsenteeDayAttendance10() {
        return absenteeDayAttendance10;
    }

    public void setAbsenteeDayAttendance10(String absenteeDayAttendance10) {
        this.absenteeDayAttendance10 = absenteeDayAttendance10;
    }

    public int getAbsenteeDayTag1() {
        return absenteeDayTag1;
    }

    public void setAbsenteeDayTag1(int absenteeDayTag1) {
        this.absenteeDayTag1 = absenteeDayTag1;
    }

    public int getAbsenteeDayTag2() {
        return absenteeDayTag2;
    }

    public void setAbsenteeDayTag2(int absenteeDayTag2) {
        this.absenteeDayTag2 = absenteeDayTag2;
    }

    public int getAbsenteeDayTag3() {
        return absenteeDayTag3;
    }

    public void setAbsenteeDayTag3(int absenteeDayTag3) {
        this.absenteeDayTag3 = absenteeDayTag3;
    }

    public int getAbsenteeDayTag4() {
        return absenteeDayTag4;
    }

    public void setAbsenteeDayTag4(int absenteeDayTag4) {
        this.absenteeDayTag4 = absenteeDayTag4;
    }

    public int getAbsenteeDayTag5() {
        return absenteeDayTag5;
    }

    public void setAbsenteeDayTag5(int absenteeDayTag5) {
        this.absenteeDayTag5 = absenteeDayTag5;
    }

    public int getAbsenteeDayTag6() {
        return absenteeDayTag6;
    }

    public void setAbsenteeDayTag6(int absenteeDayTag6) {
        this.absenteeDayTag6 = absenteeDayTag6;
    }

    public int getAbsenteeDayTag7() {
        return absenteeDayTag7;
    }

    public void setAbsenteeDayTag7(int absenteeDayTag7) {
        this.absenteeDayTag7 = absenteeDayTag7;
    }

    public int getAbsenteeDayTag8() {
        return absenteeDayTag8;
    }

    public void setAbsenteeDayTag8(int absenteeDayTag8) {
        this.absenteeDayTag8 = absenteeDayTag8;
    }

    public int getAbsenteeDayTag9() {
        return absenteeDayTag9;
    }

    public void setAbsenteeDayTag9(int absenteeDayTag9) {
        this.absenteeDayTag9 = absenteeDayTag9;
    }

    public int getAbsenteeDayTag10() {
        return absenteeDayTag10;
    }

    public void setAbsenteeDayTag10(int absenteeDayTag10) {
        this.absenteeDayTag10 = absenteeDayTag10;
    }

    public String getAbsenteeUserName() {
        return absenteeUserName;
    }

    public void setAbsenteeUserName(String absenteeUserName) {
        this.absenteeUserName = absenteeUserName;
    }

    public String getAbsenteeUserAbb() {
        return absenteeUserAbb;
    }

    public void setAbsenteeUserAbb(String absenteeUserAbb) {
        this.absenteeUserAbb = absenteeUserAbb;
    }

    public int getAbsenteeUserHasImage() {
        return absenteeUserHasImage;
    }

    public void setAbsenteeUserHasImage(int absenteeUserHasImage) {
        this.absenteeUserHasImage = absenteeUserHasImage;
    }

    public String getAbsenteeUserImageLink() {
        return absenteeUserImageLink;
    }

    public void setAbsenteeUserImageLink(String absenteeUserImageLink) {
        this.absenteeUserImageLink = absenteeUserImageLink;
    }

    public String getAbsenteeUserSubAccountType() {
        return absenteeUserSubAccountType;
    }

    public void setAbsenteeUserSubAccountType(String absenteeUserSubAccountType) {
        this.absenteeUserSubAccountType = absenteeUserSubAccountType;
    }

    public int getAbsenteeUserIsOnline() {
        return absenteeUserIsOnline;
    }

    public void setAbsenteeUserIsOnline(int absenteeUserIsOnline) {
        this.absenteeUserIsOnline = absenteeUserIsOnline;
    }

    public int getAbsenteeUserIsStudent() {
        return absenteeUserIsStudent;
    }

    public void setAbsenteeUserIsStudent(int absenteeUserIsStudent) {
        this.absenteeUserIsStudent = absenteeUserIsStudent;
    }

    public int getAbsenteeUserIsExpected() {
        return absenteeUserIsExpected;
    }

    public void setAbsenteeUserIsExpected(int absenteeUserIsExpected) {
        this.absenteeUserIsExpected = absenteeUserIsExpected;
    }

    public String getAbsenteeUserRollNumber() {
        return absenteeUserRollNumber;
    }

    public void setAbsenteeUserRollNumber(String absenteeUserRollNumber) {
        this.absenteeUserRollNumber = absenteeUserRollNumber;
    }

    public boolean isNoAbsenteesFound() {
        return noAbsenteesFound;
    }

    public void setNoAbsenteesFound(boolean noAbsenteesFound) {
        this.noAbsenteesFound = noAbsenteesFound;
    }

    public int getAbsenteeRootLayout() {
        return absenteeRootLayout;
    }

    public void setAbsenteeRootLayout(int absenteeRootLayout) {
        this.absenteeRootLayout = absenteeRootLayout;
    }

    public String getAbsenteeHeaderType() {
        return absenteeHeaderType;
    }

    public void setAbsenteeHeaderType(String absenteeHeaderType) {
        this.absenteeHeaderType = absenteeHeaderType;
    }

    public int getAbsenteeUserPrimeId() {
        return absenteeUserPrimeId;
    }

    public void setAbsenteeUserPrimeId(int absenteeUserPrimeId) {
        this.absenteeUserPrimeId = absenteeUserPrimeId;
    }

    public int getAbsenteeUserAccountId() {
        return absenteeUserAccountId;
    }

    public void setAbsenteeUserAccountId(int absenteeUserAccountId) {
        this.absenteeUserAccountId = absenteeUserAccountId;
    }

    public String getAbsenteeUserSubtitle() {
        return absenteeUserSubtitle;
    }

    public void setAbsenteeUserSubtitle(String absenteeUserSubtitle) {
        this.absenteeUserSubtitle = absenteeUserSubtitle;
    }

    public int getTypeDaily() {
        return typeDaily;
    }

    public void setTypeDaily(int typeDaily) {
        this.typeDaily = typeDaily;
    }

    public int getAttendanceId() {
        return attendanceId;
    }

    public void setAttendanceId(int attendanceId) {
        this.attendanceId = attendanceId;
    }
}