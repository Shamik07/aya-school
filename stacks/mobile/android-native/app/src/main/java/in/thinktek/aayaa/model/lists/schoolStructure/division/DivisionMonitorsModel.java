package in.thinktek.aayaa.model.lists.schoolStructure.division;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class DivisionMonitorsModel {
    @SerializedName("1")
    private final int divisionMonitorId;
    @SerializedName("2")
    private final String studentName;
    @SerializedName("3")
    private final String studentAbb;
    @SerializedName("4")
    private final int studentHasImage;
    @SerializedName("5")
    private final String studentImageLink;
    @SerializedName("6")
    private final String studentUserSubAccountType;

    public DivisionMonitorsModel(int divisionMonitorId, String studentName,
                                 String studentAbb, int studentHasImage,
                                 String studentImageLink,
                                 String studentUserSubAccountType) {
        this.divisionMonitorId = divisionMonitorId;
        this.studentName = studentName;
        this.studentAbb = studentAbb;
        this.studentHasImage = studentHasImage;
        this.studentImageLink = studentImageLink;
        this.studentUserSubAccountType = studentUserSubAccountType;
    }

    public int getDivisionMonitorId() {
        return divisionMonitorId;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getStudentAbb() {
        return studentAbb;
    }

    public int getStudentHasImage() {
        return studentHasImage;
    }

    public String getStudentImageLink() {
        return studentImageLink;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }
}
