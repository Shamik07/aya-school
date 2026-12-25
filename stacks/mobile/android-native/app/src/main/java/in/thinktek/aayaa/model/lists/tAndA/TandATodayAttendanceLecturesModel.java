package in.thinktek.aayaa.model.lists.tAndA;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class TandATodayAttendanceLecturesModel {
    @SerializedName("1")
    private final String lectureNumber;
    @SerializedName("2")
    private final int lectureAttendance;
    @SerializedName("3")
    private final int lectureState;

    public TandATodayAttendanceLecturesModel(String lectureNumber, int lectureAttendance, int lectureState) {
        this.lectureNumber = lectureNumber;
        this.lectureAttendance = lectureAttendance;
        this.lectureState = lectureState;
    }

    public String getLectureNumber() {
        return lectureNumber;
    }

    public int getLectureAttendance() {
        return lectureAttendance;
    }

    public int getLectureState() {
        return lectureState;
    }
}
