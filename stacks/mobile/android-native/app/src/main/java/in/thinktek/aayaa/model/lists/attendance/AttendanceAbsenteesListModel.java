package in.thinktek.aayaa.model.lists.attendance;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceAbsenteesListModel {

    @SerializedName("1")
    private final String absenteeDayAttendance1;
    @SerializedName("2")
    private final String absenteeDayAttendance2;
    @SerializedName("3")
    private final String absenteeDayAttendance3;
    @SerializedName("4")
    private final String absenteeDayAttendance4;
    @SerializedName("5")
    private final String absenteeDayAttendance5;
    @SerializedName("6")
    private final String absenteeDayAttendance6;
    @SerializedName("7")
    private final String absenteeDayAttendance7;
    @SerializedName("8")
    private final String absenteeDayAttendance8;
    @SerializedName("9")
    private final String absenteeDayAttendance9;
    @SerializedName("a")
    private final String absenteeDayAttendance10;

    @SerializedName("b")
    private final int absenteeDayTag1;
    @SerializedName("c")
    private final int absenteeDayTag2;
    @SerializedName("d")
    private final int absenteeDayTag3;
    @SerializedName("e")
    private final int absenteeDayTag4;
    @SerializedName("f")
    private final int absenteeDayTag5;
    @SerializedName("g")
    private final int absenteeDayTag6;
    @SerializedName("h")
    private final int absenteeDayTag7;
    @SerializedName("i")
    private final int absenteeDayTag8;
    @SerializedName("j")
    private final int absenteeDayTag9;
    @SerializedName("k")
    private final int absenteeDayTag10;

    @SerializedName("l")
    private final String absenteeUserName;
    @SerializedName("m")
    private final String absenteeUserSubtitle;
    @SerializedName("n")
    private final String absenteeUserAbb;
    @SerializedName("o")
    private final int absenteeUserHasImage;
    @SerializedName("p")
    private final String absenteeUserImageLink;
    @SerializedName("q")
    private final String absenteeUserSubAccountType;
    @SerializedName("r")
    private final int absenteeUserPrimeId;
    @SerializedName("s")
    private final int absenteeUserAccountId;
    @SerializedName("t")
    private final int absenteeUserIsOnline;
    @SerializedName("u")
    private final int typeDaily;
    @SerializedName("v")
    private final int absenteeUserIsExpected;
    @SerializedName("w")
    private final String absenteeUserRollNumber;

    @SerializedName("x")
    private final String absenteeHeaderType;
    @SerializedName("y")
    private final int attendanceId;

    public AttendanceAbsenteesListModel(String absenteeDayAttendance1, String absenteeDayAttendance2,
                                        String absenteeDayAttendance3, String absenteeDayAttendance4,
                                        String absenteeDayAttendance5, String absenteeDayAttendance6,
                                        String absenteeDayAttendance7, String absenteeDayAttendance8,
                                        String absenteeDayAttendance9, String absenteeDayAttendance10,
                                        int absenteeDayTag1, int absenteeDayTag2, int absenteeDayTag3,
                                        int absenteeDayTag4, int absenteeDayTag5, int absenteeDayTag6,
                                        int absenteeDayTag7, int absenteeDayTag8, int absenteeDayTag9,
                                        int absenteeDayTag10, String absenteeUserName, String absenteeUserSubtitle,
                                        String absenteeUserAbb, int absenteeUserHasImage, String absenteeUserImageLink,
                                        String absenteeUserSubAccountType, int absenteeUserPrimeId, int absenteeUserAccountId,
                                        int absenteeUserIsOnline, int typeDaily, int absenteeUserIsExpected,
                                        String absenteeUserRollNumber, String absenteeHeaderType,
                                        int attendanceId) {
        this.absenteeDayAttendance1 = absenteeDayAttendance1;
        this.absenteeDayAttendance2 = absenteeDayAttendance2;
        this.absenteeDayAttendance3 = absenteeDayAttendance3;
        this.absenteeDayAttendance4 = absenteeDayAttendance4;
        this.absenteeDayAttendance5 = absenteeDayAttendance5;
        this.absenteeDayAttendance6 = absenteeDayAttendance6;
        this.absenteeDayAttendance7 = absenteeDayAttendance7;
        this.absenteeDayAttendance8 = absenteeDayAttendance8;
        this.absenteeDayAttendance9 = absenteeDayAttendance9;
        this.absenteeDayAttendance10 = absenteeDayAttendance10;
        this.absenteeDayTag1 = absenteeDayTag1;
        this.absenteeDayTag2 = absenteeDayTag2;
        this.absenteeDayTag3 = absenteeDayTag3;
        this.absenteeDayTag4 = absenteeDayTag4;
        this.absenteeDayTag5 = absenteeDayTag5;
        this.absenteeDayTag6 = absenteeDayTag6;
        this.absenteeDayTag7 = absenteeDayTag7;
        this.absenteeDayTag8 = absenteeDayTag8;
        this.absenteeDayTag9 = absenteeDayTag9;
        this.absenteeDayTag10 = absenteeDayTag10;
        this.absenteeUserName = absenteeUserName;
        this.absenteeUserSubtitle = absenteeUserSubtitle;
        this.absenteeUserAbb = absenteeUserAbb;
        this.absenteeUserHasImage = absenteeUserHasImage;
        this.absenteeUserImageLink = absenteeUserImageLink;
        this.absenteeUserSubAccountType = absenteeUserSubAccountType;
        this.absenteeUserPrimeId = absenteeUserPrimeId;
        this.absenteeUserAccountId = absenteeUserAccountId;
        this.absenteeUserIsOnline = absenteeUserIsOnline;
        this.typeDaily = typeDaily;
        this.absenteeUserIsExpected = absenteeUserIsExpected;
        this.absenteeUserRollNumber = absenteeUserRollNumber;
        this.absenteeHeaderType = absenteeHeaderType;
        this.attendanceId = attendanceId;
    }

    public String getAbsenteeDayAttendance1() {
        return absenteeDayAttendance1;
    }

    public String getAbsenteeDayAttendance2() {
        return absenteeDayAttendance2;
    }

    public String getAbsenteeDayAttendance3() {
        return absenteeDayAttendance3;
    }

    public String getAbsenteeDayAttendance4() {
        return absenteeDayAttendance4;
    }

    public String getAbsenteeDayAttendance5() {
        return absenteeDayAttendance5;
    }

    public String getAbsenteeDayAttendance6() {
        return absenteeDayAttendance6;
    }

    public String getAbsenteeDayAttendance7() {
        return absenteeDayAttendance7;
    }

    public String getAbsenteeDayAttendance8() {
        return absenteeDayAttendance8;
    }

    public String getAbsenteeDayAttendance9() {
        return absenteeDayAttendance9;
    }

    public String getAbsenteeDayAttendance10() {
        return absenteeDayAttendance10;
    }

    public int getAbsenteeDayTag1() {
        return absenteeDayTag1;
    }

    public int getAbsenteeDayTag2() {
        return absenteeDayTag2;
    }

    public int getAbsenteeDayTag3() {
        return absenteeDayTag3;
    }

    public int getAbsenteeDayTag4() {
        return absenteeDayTag4;
    }

    public int getAbsenteeDayTag5() {
        return absenteeDayTag5;
    }

    public int getAbsenteeDayTag6() {
        return absenteeDayTag6;
    }

    public int getAbsenteeDayTag7() {
        return absenteeDayTag7;
    }

    public int getAbsenteeDayTag8() {
        return absenteeDayTag8;
    }

    public int getAbsenteeDayTag9() {
        return absenteeDayTag9;
    }

    public int getAbsenteeDayTag10() {
        return absenteeDayTag10;
    }

    public String getAbsenteeUserName() {
        return absenteeUserName;
    }

    public String getAbsenteeUserSubtitle() {
        return absenteeUserSubtitle;
    }

    public String getAbsenteeUserAbb() {
        return absenteeUserAbb;
    }

    public int getAbsenteeUserHasImage() {
        return absenteeUserHasImage;
    }

    public String getAbsenteeUserImageLink() {
        return absenteeUserImageLink;
    }

    public String getAbsenteeUserSubAccountType() {
        return absenteeUserSubAccountType;
    }

    public int getAbsenteeUserPrimeId() {
        return absenteeUserPrimeId;
    }

    public int getAbsenteeUserAccountId() {
        return absenteeUserAccountId;
    }

    public int getAbsenteeUserIsOnline() {
        return absenteeUserIsOnline;
    }

    public int getAbsenteeUserIsExpected() {
        return absenteeUserIsExpected;
    }

    public String getAbsenteeUserRollNumber() {
        return absenteeUserRollNumber;
    }

    public String getAbsenteeHeaderType() {
        return absenteeHeaderType;
    }

    public int getTypeDaily() {
        return typeDaily;
    }

    public int getAttendanceId() {
        return attendanceId;
    }
}
