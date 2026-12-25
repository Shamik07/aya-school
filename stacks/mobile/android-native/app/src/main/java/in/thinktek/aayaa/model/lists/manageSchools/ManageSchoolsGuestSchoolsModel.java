package in.thinktek.aayaa.model.lists.manageSchools;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 28-09-2017.
 */

public class ManageSchoolsGuestSchoolsModel {
    @SerializedName("1")
    private final int manageSchoolsGuestSchoolId;
    @SerializedName("2")
    private final int manageSchoolsGuestSchoolIsPrime;
    @SerializedName("3")
    private final int manageSchoolsGuestSchoolIsCoaching;
    @SerializedName("4")
    private final String manageSchoolsGuestSchoolAbb;
    @SerializedName("5")
    private final int manageSchoolsGuestSchoolHasImage;
    @SerializedName("6")
    private final String manageSchoolsGuestSchoolImageLink;
    @SerializedName("7")
    private final String manageSchoolsGuestSchoolLocalAddress;
    @SerializedName("8")
    private final String manageSchoolsGuestSchoolTitle;
    @SerializedName("9")
    private final String manageSchoolsGuestSchoolStreamName;

    public ManageSchoolsGuestSchoolsModel(int manageSchoolsGuestSchoolId, int manageSchoolsGuestSchoolIsPrime,
                                          int manageSchoolsGuestSchoolIsCoaching, String manageSchoolsGuestSchoolAbb,
                                          int manageSchoolsGuestSchoolHasImage, String manageSchoolsGuestSchoolImageLink,
                                          String manageSchoolsGuestSchoolLocalAddress, String manageSchoolsGuestSchoolTitle,
                                          String manageSchoolsGuestSchoolStreamName) {
        this.manageSchoolsGuestSchoolId = manageSchoolsGuestSchoolId;
        this.manageSchoolsGuestSchoolIsPrime = manageSchoolsGuestSchoolIsPrime;
        this.manageSchoolsGuestSchoolIsCoaching = manageSchoolsGuestSchoolIsCoaching;
        this.manageSchoolsGuestSchoolAbb = manageSchoolsGuestSchoolAbb;
        this.manageSchoolsGuestSchoolHasImage = manageSchoolsGuestSchoolHasImage;
        this.manageSchoolsGuestSchoolImageLink = manageSchoolsGuestSchoolImageLink;
        this.manageSchoolsGuestSchoolLocalAddress = manageSchoolsGuestSchoolLocalAddress;
        this.manageSchoolsGuestSchoolTitle = manageSchoolsGuestSchoolTitle;
        this.manageSchoolsGuestSchoolStreamName = manageSchoolsGuestSchoolStreamName;
    }

    public int getManageSchoolsGuestSchoolId() {
        return manageSchoolsGuestSchoolId;
    }

    public int getManageSchoolsGuestSchoolIsPrime() {
        return manageSchoolsGuestSchoolIsPrime;
    }

    public int getManageSchoolsGuestSchoolIsCoaching() {
        return manageSchoolsGuestSchoolIsCoaching;
    }

    public String getManageSchoolsGuestSchoolAbb() {
        return manageSchoolsGuestSchoolAbb;
    }

    public int getManageSchoolsGuestSchoolHasImage() {
        return manageSchoolsGuestSchoolHasImage;
    }

    public String getManageSchoolsGuestSchoolImageLink() {
        return manageSchoolsGuestSchoolImageLink;
    }

    public String getManageSchoolsGuestSchoolLocalAddress() {
        return manageSchoolsGuestSchoolLocalAddress;
    }

    public String getManageSchoolsGuestSchoolTitle() {
        return manageSchoolsGuestSchoolTitle;
    }

    public String getManageSchoolsGuestSchoolStreamName() {
        return manageSchoolsGuestSchoolStreamName;
    }
}
