package in.thinktek.aayaa.model.lists.tAndA;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by Shamik on 29-09-2017.
 */

public class TandAResultModel {
    @SerializedName("1")
    private final TandATimetableModel tAndATimetableModel;
    @SerializedName("2")
    private final TandATodayAttendanceModel tAndATodayAttendanceModel;
    @SerializedName("3")
    private final TandAWeeksAttendanceModel tAndAWeeksAttendanceModel;
    @SerializedName("4")
    private final TandANextHolidayModel tAndANextHolidayModel;
    @SerializedName("5")
    private final TandANextExamModel tAndANextExamModel;
    @SerializedName("6")
    private final List<TandABirthdaysModel> tAndABirthdaysModel;
    @SerializedName("7")
    private final int isAHoliday;
    @SerializedName("8")
    private final String weekAttendanceTitle;

    public TandAResultModel(TandATimetableModel tAndATimetableModel, TandATodayAttendanceModel tAndATodayAttendanceModel,
                            TandAWeeksAttendanceModel tAndAWeeksAttendanceModel, TandANextHolidayModel tAndANextHolidayModel,
                            TandANextExamModel tAndANextExamModel, List<TandABirthdaysModel> tAndABirthdaysModel,
                            int isAHoliday, String weekAttendanceTitle) {
        this.tAndATimetableModel = tAndATimetableModel;
        this.tAndATodayAttendanceModel = tAndATodayAttendanceModel;
        this.tAndAWeeksAttendanceModel = tAndAWeeksAttendanceModel;
        this.tAndANextHolidayModel = tAndANextHolidayModel;
        this.tAndANextExamModel = tAndANextExamModel;
        this.tAndABirthdaysModel = tAndABirthdaysModel;
        this.isAHoliday = isAHoliday;
        this.weekAttendanceTitle = weekAttendanceTitle;
    }

    public TandATimetableModel gettAndATimetableModel() {
        return tAndATimetableModel;
    }

    public TandATodayAttendanceModel gettAndATodayAttendanceModel() {
        return tAndATodayAttendanceModel;
    }

    public TandAWeeksAttendanceModel gettAndAWeeksAttendanceModel() {
        return tAndAWeeksAttendanceModel;
    }

    public TandANextHolidayModel gettAndANextHolidayModel() {
        return tAndANextHolidayModel;
    }

    public TandANextExamModel gettAndANextExamModel() {
        return tAndANextExamModel;
    }

    public List<TandABirthdaysModel> gettAndABirthdaysModel() {
        return tAndABirthdaysModel;
    }

    public int getIsAHoliday() {
        return isAHoliday;
    }

    public String getWeekAttendanceTitle() {
        return weekAttendanceTitle;
    }
}
