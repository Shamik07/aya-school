package in.thinktek.aayaa.model.lists.tAndA;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class TandAWeeksAttendanceDaysModel {
    @SerializedName("1")
    private final int dayNumber;
    @SerializedName("2")
    private final int dayState;
    @SerializedName("3")
    private final int attendanceState;

    public TandAWeeksAttendanceDaysModel(int dayNumber, int dayState, int attendanceState) {
        this.dayNumber = dayNumber;
        this.dayState = dayState;
        this.attendanceState = attendanceState;
    }

    public int getDayNumber() {
        return dayNumber;
    }

    public int getDayState() {
        return dayState;
    }

    public int getAttendanceState() {
        return attendanceState;
    }
}
