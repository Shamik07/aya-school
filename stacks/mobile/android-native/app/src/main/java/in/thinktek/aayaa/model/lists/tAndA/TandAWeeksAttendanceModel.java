package in.thinktek.aayaa.model.lists.tAndA;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by Shamik on 29-09-2017.
 */

public class TandAWeeksAttendanceModel {
    @SerializedName("1")
    private final List<TandAWeeksAttendanceDaysModel> tAndAWeeksAttendanceDaysModel;

    public TandAWeeksAttendanceModel(List<TandAWeeksAttendanceDaysModel> tAndAWeeksAttendanceDaysModel) {
        this.tAndAWeeksAttendanceDaysModel = tAndAWeeksAttendanceDaysModel;
    }

    public List<TandAWeeksAttendanceDaysModel> gettAndAWeeksAttendanceDaysModel() {
        return tAndAWeeksAttendanceDaysModel;
    }
}
