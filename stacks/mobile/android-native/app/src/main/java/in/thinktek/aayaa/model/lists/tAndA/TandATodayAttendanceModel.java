package in.thinktek.aayaa.model.lists.tAndA;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by Shamik on 29-09-2017.
 */

public class TandATodayAttendanceModel {
    @SerializedName("1")
    private final int numberOfLectures;
    @SerializedName("2")
    private final List<TandATodayAttendanceLecturesModel> listOfTAndATodayAttendanceLecturesModel;
    @SerializedName("3")
    private final int isCheckInActive;
    @SerializedName("4")
    private final String isCheckInType;
    @SerializedName("5")
    private final int isCheckInId;
    @SerializedName("6")
    private final String checkingMessage;

    public TandATodayAttendanceModel(int numberOfLectures,
                                     List<TandATodayAttendanceLecturesModel> listOfTAndATodayAttendanceLecturesModel,
                                     int isCheckInActive, String isCheckInType,
                                     int isCheckInId, String checkingMessage) {
        this.numberOfLectures = numberOfLectures;
        this.listOfTAndATodayAttendanceLecturesModel = listOfTAndATodayAttendanceLecturesModel;
        this.isCheckInActive = isCheckInActive;
        this.isCheckInType = isCheckInType;
        this.isCheckInId = isCheckInId;
        this.checkingMessage = checkingMessage;
    }

    public int getNumberOfLectures() {
        return numberOfLectures;
    }

    public List<TandATodayAttendanceLecturesModel> getListOfTAndATodayAttendanceLecturesModel() {
        return listOfTAndATodayAttendanceLecturesModel;
    }

    public int getIsCheckInActive() {
        return isCheckInActive;
    }

    public String getIsCheckInType() {
        return isCheckInType;
    }

    public int getIsCheckInId() {
        return isCheckInId;
    }

    public String getCheckingMessage() {
        return checkingMessage;
    }
}
