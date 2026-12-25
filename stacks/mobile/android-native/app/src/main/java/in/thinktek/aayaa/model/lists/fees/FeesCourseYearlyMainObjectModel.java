package in.thinktek.aayaa.model.lists.fees;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeesCourseYearlyMainObjectModel {
    @SerializedName("course_year_fees")
    private final FeesCourseYearlyObjectModel feesCourseYearlyObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public FeesCourseYearlyMainObjectModel(FeesCourseYearlyObjectModel feesCourseYearlyObjectModel, String errorMessage, boolean error) {
        this.feesCourseYearlyObjectModel = feesCourseYearlyObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public FeesCourseYearlyObjectModel getFeesCourseYearlyObjectModel() {
        return feesCourseYearlyObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
