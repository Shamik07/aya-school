package in.thinktek.aayaa.model.lists.alumniManagement;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class AlumniManagementBatchHeadersModel {
    @SerializedName("1")
    private final String exStudentYearName;

    public AlumniManagementBatchHeadersModel(String exStudentYearName) {
        this.exStudentYearName = exStudentYearName;
    }

    public String getExStudentYearName() {
        return exStudentYearName;
    }
}
