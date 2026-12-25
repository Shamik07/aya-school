package in.thinktek.aayaa.model.lists.schoolUsers;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolUsersExStudentListModel {
    @SerializedName("1")
    private final int exStudentId;
    @SerializedName("2")
    private final String exStudentHeaderType;
    @SerializedName("3")
    private final String exStudentName;
    @SerializedName("4")
    private final int exStudentHasImage;
    @SerializedName("5")
    private final String exStudentImage;
    @SerializedName("6")
    private final String exStudentAbb;
    @SerializedName("7")
    private final String exStudentUserSubAccountType;
    @SerializedName("8")
    private final String exStudentPhoneNumber;
    @SerializedName("9")
    private final String className;
    @SerializedName("a")
    private final String divisionName;
    @SerializedName("b")
    private final String divisionAbb;

    public SchoolUsersExStudentListModel(int exStudentId, String exStudentHeaderType, String exStudentName,
                                         int exStudentHasImage, String exStudentImage, String exStudentAbb,
                                         String exStudentUserSubAccountType, String exStudentPhoneNumber,
                                         String className, String divisionName, String divisionAbb) {
        this.exStudentId = exStudentId;
        this.exStudentHeaderType = exStudentHeaderType;
        this.exStudentName = exStudentName;
        this.exStudentHasImage = exStudentHasImage;
        this.exStudentImage = exStudentImage;
        this.exStudentAbb = exStudentAbb;
        this.exStudentUserSubAccountType = exStudentUserSubAccountType;
        this.exStudentPhoneNumber = exStudentPhoneNumber;
        this.className = className;
        this.divisionName = divisionName;
        this.divisionAbb = divisionAbb;
    }

    public int getExStudentId() {
        return exStudentId;
    }

    public String getExStudentHeaderType() {
        return exStudentHeaderType;
    }

    public String getExStudentName() {
        return exStudentName;
    }

    public int getExStudentHasImage() {
        return exStudentHasImage;
    }

    public String getExStudentImage() {
        return exStudentImage;
    }

    public String getExStudentAbb() {
        return exStudentAbb;
    }

    public String getExStudentUserSubAccountType() {
        return exStudentUserSubAccountType;
    }

    public String getExStudentPhoneNumber() {
        return exStudentPhoneNumber;
    }

    public String getClassName() {
        return className;
    }

    public String getDivisionName() {
        return divisionName;
    }

    public String getDivisionAbb() {
        return divisionAbb;
    }
}
