package in.thinktek.aayaa.model.lists.api.log;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class ApiLogModel {
    @SerializedName("1")
    private final int apiLogId;
    @SerializedName("2")
    private final String apiLogName;
    @SerializedName("3")
    private final int apiLogVerificationSuccessful;
    @SerializedName("4")
    private final double apiLogProcessingTime;
    @SerializedName("5")
    private final int apiLogResponseSize;
    @SerializedName("6")
    private final int apiLogUserIsPrime;
    @SerializedName("7")
    private final String apiLogUserSubAccountType;
    @SerializedName("8")
    private final String apiLogUserName;
    @SerializedName("9")
    private final String apiLogUserAbb;
    @SerializedName("a")
    private final int apiLogUserHasImage;
    @SerializedName("b")
    private final String apiLogUserImageLink;
    @SerializedName("c")
    private final String dateCreatedTag;

    @SerializedName("f")
    private final int isSlaveCall;
    @SerializedName("g")
    private final int averageResponseSize;
    @SerializedName("h")
    private final double averageProcessingTime;

    public ApiLogModel(int apiLogId, String apiLogName, int apiLogVerificationSuccessful,
                       double apiLogProcessingTime, int apiLogResponseSize, int apiLogUserIsPrime,
                       String apiLogUserSubAccountType, String apiLogUserName, String apiLogUserAbb,
                       int apiLogUserHasImage, String apiLogUserImageLink, String dateCreatedTag,
                       int isSlaveCall, int averageResponseSize, double averageProcessingTime) {
        this.apiLogId = apiLogId;
        this.apiLogName = apiLogName;
        this.apiLogVerificationSuccessful = apiLogVerificationSuccessful;
        this.apiLogProcessingTime = apiLogProcessingTime;
        this.apiLogResponseSize = apiLogResponseSize;
        this.apiLogUserIsPrime = apiLogUserIsPrime;
        this.apiLogUserSubAccountType = apiLogUserSubAccountType;
        this.apiLogUserName = apiLogUserName;
        this.apiLogUserAbb = apiLogUserAbb;
        this.apiLogUserHasImage = apiLogUserHasImage;
        this.apiLogUserImageLink = apiLogUserImageLink;
        this.dateCreatedTag = dateCreatedTag;
        this.isSlaveCall = isSlaveCall;
        this.averageResponseSize = averageResponseSize;
        this.averageProcessingTime = averageProcessingTime;
    }

    public int getApiLogId() {
        return apiLogId;
    }

    public String getApiLogName() {
        return apiLogName;
    }

    public int getApiLogVerificationSuccessful() {
        return apiLogVerificationSuccessful;
    }

    public double getApiLogProcessingTime() {
        return apiLogProcessingTime;
    }

    public int getApiLogResponseSize() {
        return apiLogResponseSize;
    }

    public int getApiLogUserIsPrime() {
        return apiLogUserIsPrime;
    }

    public String getApiLogUserSubAccountType() {
        return apiLogUserSubAccountType;
    }

    public String getApiLogUserName() {
        return apiLogUserName;
    }

    public String getApiLogUserAbb() {
        return apiLogUserAbb;
    }

    public int getApiLogUserHasImage() {
        return apiLogUserHasImage;
    }

    public String getApiLogUserImageLink() {
        return apiLogUserImageLink;
    }

    public String getDateCreatedTag() {
        return dateCreatedTag;
    }

    public int getIsSlaveCall() {
        return isSlaveCall;
    }

    public int getAverageResponseSize() {
        return averageResponseSize;
    }

    public double getAverageProcessingTime() {
        return averageProcessingTime;
    }
}
