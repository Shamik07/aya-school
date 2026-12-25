package in.thinktek.aayaa.viewholder.api.log;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ApiLogAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int apiLogRootLayout;
    private int apiLogId;

    private String apiLogName;
    private int apiLogVerificationSuccessful;
    private double apiLogProcessingTime;
    private int apiLogResponseSize;
    private String apiLogUserName;
    private String apiLogUserAbb;
    private int apiLogUserIsPrime;
    private String apiLogUserSubAccountType;
    private String apiLogUserImageLink;
    private int apiLogUserHasImage;
    private String apiLogHeaderType;
    private String dateCreatedTag;

    private int isSlaveCall;
    private int averageResponseSize;
    private double averageProcessingTime;

    ApiLogAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ApiLogAbstractModelItem) {
            ApiLogAbstractModelItem inItem = (ApiLogAbstractModelItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    int getApiLogRootLayout() {
        return apiLogRootLayout;
    }

    public void setApiLogRootLayout(int apiLogRootLayout) {
        this.apiLogRootLayout = apiLogRootLayout;
    }

    int getApiLogId() {
        return apiLogId;
    }

    public void setApiLogId(int apiLogId) {
        this.apiLogId = apiLogId;
    }

    String getApiLogName() {
        return apiLogName;
    }

    public void setApiLogName(String apiLogName) {
        this.apiLogName = apiLogName;
    }

    public int getApiLogVerificationSuccessful() {
        return apiLogVerificationSuccessful;
    }

    public void setApiLogVerificationSuccessful(int apiLogVerificationSuccessful) {
        this.apiLogVerificationSuccessful = apiLogVerificationSuccessful;
    }

    double getApiLogProcessingTime() {
        return apiLogProcessingTime;
    }

    public void setApiLogProcessingTime(double apiLogProcessingTime) {
        this.apiLogProcessingTime = apiLogProcessingTime;
    }



    String getApiLogUserName() {
        return apiLogUserName;
    }

    public void setApiLogUserName(String apiLogUserName) {
        this.apiLogUserName = apiLogUserName;
    }

    String getApiLogUserAbb() {
        return apiLogUserAbb;
    }

    public void setApiLogUserAbb(String apiLogUserAbb) {
        this.apiLogUserAbb = apiLogUserAbb;
    }


    int getApiLogUserIsPrime() {
        return apiLogUserIsPrime;
    }

    public void setApiLogUserIsPrime(int apiLogUserIsPrime) {
        this.apiLogUserIsPrime = apiLogUserIsPrime;
    }


    String getApiLogUserSubAccountType() {
        return apiLogUserSubAccountType;
    }

    public void setApiLogUserSubAccountType(String apiLogUserSubAccountType) {
        this.apiLogUserSubAccountType = apiLogUserSubAccountType;
    }

    String getApiLogUserImageLink() {
        return apiLogUserImageLink;
    }

    public void setApiLogUserImageLink(String apiLogUserImageLink) {
        this.apiLogUserImageLink = apiLogUserImageLink;
    }

    int getApiLogUserHasImage() {
        return apiLogUserHasImage;
    }

    public void setApiLogUserHasImage(int apiLogUserHasImage) {
        this.apiLogUserHasImage = apiLogUserHasImage;
    }

    String getApiLogHeaderType() {
        return apiLogHeaderType;
    }

    public void setApiLogHeaderType(String apiLogHeaderType) {
        this.apiLogHeaderType = apiLogHeaderType;
    }

    public String getDateCreatedTag() {
        return dateCreatedTag;
    }

    public void setDateCreatedTag(String dateCreatedTag) {
        this.dateCreatedTag = dateCreatedTag;
    }

    public int getApiLogResponseSize() {
        return apiLogResponseSize;
    }

    public void setApiLogResponseSize(int apiLogResponseSize) {
        this.apiLogResponseSize = apiLogResponseSize;
    }

    public int getIsSlaveCall() {
        return isSlaveCall;
    }

    public void setIsSlaveCall(int isSlaveCall) {
        this.isSlaveCall = isSlaveCall;
    }

    public int getAverageResponseSize() {
        return averageResponseSize;
    }

    public void setAverageResponseSize(int averageResponseSize) {
        this.averageResponseSize = averageResponseSize;
    }

    public double getAverageProcessingTime() {
        return averageProcessingTime;
    }

    public void setAverageProcessingTime(double averageProcessingTime) {
        this.averageProcessingTime = averageProcessingTime;
    }
}