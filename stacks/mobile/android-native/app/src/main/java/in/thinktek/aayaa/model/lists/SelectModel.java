package in.thinktek.aayaa.model.lists;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class SelectModel {
    @SerializedName("1")
    private final int selectId;
    @SerializedName("2")
    private final String selectName;
    @SerializedName("3")
    private final String selectDescription;
    @SerializedName("4")
    private final int selectHasPic;
    @SerializedName("5")
    private final String selectImageLink;
    @SerializedName("6")
    private final String selectAbb;
    @SerializedName("7")
    private final String selectUserSubAccountType;
    @SerializedName("8")
    private final int selectUserIsOnline;
    @SerializedName("9")
    private final int selectAttendanceToday;

    public SelectModel(int selectId, String selectName, String selectDescription,
                       int selectHasPic, String selectImageLink, String selectAbb,
                       String selectUserSubAccountType, int selectUserIsOnline,
                       int selectAttendanceToday) {
        this.selectId = selectId;
        this.selectName = selectName;
        this.selectDescription = selectDescription;
        this.selectHasPic = selectHasPic;
        this.selectImageLink = selectImageLink;
        this.selectAbb = selectAbb;
        this.selectUserSubAccountType = selectUserSubAccountType;
        this.selectUserIsOnline = selectUserIsOnline;
        this.selectAttendanceToday = selectAttendanceToday;
    }

    public int getSelectId() {
        return selectId;
    }

    public String getSelectName() {
        return selectName;
    }

    public String getSelectDescription() {
        return selectDescription;
    }

    public int getSelectHasPic() {
        return selectHasPic;
    }

    public String getSelectImageLink() {
        return selectImageLink;
    }

    public String getSelectAbb() {
        return selectAbb;
    }

    public String getSelectUserSubAccountType() {
        return selectUserSubAccountType;
    }

    public int getSelectUserIsOnline() {
        return selectUserIsOnline;
    }

    public int getSelectAttendanceToday() {
        return selectAttendanceToday;
    }
}
