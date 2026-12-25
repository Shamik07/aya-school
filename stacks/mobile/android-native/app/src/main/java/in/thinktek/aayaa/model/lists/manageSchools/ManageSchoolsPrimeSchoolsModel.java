package in.thinktek.aayaa.model.lists.manageSchools;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 28-09-2017.
 */

public class ManageSchoolsPrimeSchoolsModel {
    @SerializedName("1")
    private final int primeSchoolId;
    @SerializedName("2")
    private final int isCoaching;
    @SerializedName("3")
    private final String schoolAbb;
    @SerializedName("4")
    private final int schoolHasImage;
    @SerializedName("5")
    private final String schoolImageLink;
    @SerializedName("6")
    private final String schoolLocalAddress;
    @SerializedName("7")
    private final String schoolTitle;
    @SerializedName("8")
    private final String streamName;

    @SerializedName("9")
    private final int isActive;

    @SerializedName("a")
    private final String reasonForDeactivation;
    @SerializedName("b")
    private final String referenceContactName;
    @SerializedName("c")
    private final String referenceContactPhoneNumber;
    @SerializedName("d")
    private final String dateCreated;

    public ManageSchoolsPrimeSchoolsModel(int primeSchoolId, int isCoaching, String schoolAbb,
                                          int schoolHasImage, String schoolImageLink,
                                          String schoolLocalAddress, String schoolTitle,
                                          String streamName, int isActive, String reasonForDeactivation,
                                          String referenceContactName, String referenceContactPhoneNumber,
                                          String dateCreated) {
        this.primeSchoolId = primeSchoolId;
        this.isCoaching = isCoaching;
        this.schoolAbb = schoolAbb;
        this.schoolHasImage = schoolHasImage;
        this.schoolImageLink = schoolImageLink;
        this.schoolLocalAddress = schoolLocalAddress;
        this.schoolTitle = schoolTitle;
        this.streamName = streamName;
        this.isActive = isActive;
        this.reasonForDeactivation = reasonForDeactivation;
        this.referenceContactName = referenceContactName;
        this.referenceContactPhoneNumber = referenceContactPhoneNumber;
        this.dateCreated = dateCreated;
    }

    public int getPrimeSchoolId() {
        return primeSchoolId;
    }

    public int getIsCoaching() {
        return isCoaching;
    }

    public String getSchoolAbb() {
        return schoolAbb;
    }

    public int getSchoolHasImage() {
        return schoolHasImage;
    }

    public String getSchoolImageLink() {
        return schoolImageLink;
    }

    public String getSchoolLocalAddress() {
        return schoolLocalAddress;
    }

    public String getSchoolTitle() {
        return schoolTitle;
    }

    public String getStreamName() {
        return streamName;
    }

    public int getIsActive() {
        return isActive;
    }

    public String getReasonForDeactivation() {
        return reasonForDeactivation;
    }

    public String getReferenceContactName() {
        return referenceContactName;
    }

    public String getReferenceContactPhoneNumber() {
        return referenceContactPhoneNumber;
    }

    public String getDateCreated() {
        return dateCreated;
    }
}
