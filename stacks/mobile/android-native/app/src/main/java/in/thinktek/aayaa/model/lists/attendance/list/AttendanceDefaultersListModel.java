package in.thinktek.aayaa.model.lists.attendance.list;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class AttendanceDefaultersListModel {
    @SerializedName("1")
    private final int defaultersListId;

    @SerializedName("2")
    private final int isFinal;
    @SerializedName("3")
    private final String startTime;
    @SerializedName("4")
    private final String endTime;
    @SerializedName("5")
    private final String numberOfStudents;

    @SerializedName("6")
    private final String title;
    @SerializedName("7")
    private final int studentExistsInDefaultersList;

    public AttendanceDefaultersListModel(int defaultersListId, int isFinal, String startTime,
                                         String endTime, String numberOfStudents, String title,
                                         int studentExistsInDefaultersList) {
        this.defaultersListId = defaultersListId;
        this.isFinal = isFinal;
        this.startTime = startTime;
        this.endTime = endTime;
        this.numberOfStudents = numberOfStudents;
        this.title = title;
        this.studentExistsInDefaultersList = studentExistsInDefaultersList;
    }

    public int getDefaultersListId() {
        return defaultersListId;
    }

    public int getIsFinal() {
        return isFinal;
    }

    public String getStartTime() {
        return startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public String getNumberOfStudents() {
        return numberOfStudents;
    }

    public String getTitle() {
        return title;
    }

    public int getStudentExistsInDefaultersList() {
        return studentExistsInDefaultersList;
    }
}
