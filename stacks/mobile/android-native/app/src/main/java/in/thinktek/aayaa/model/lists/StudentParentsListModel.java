package in.thinktek.aayaa.model.lists;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class StudentParentsListModel {
    @SerializedName("1")
    private final int guardianId;
    @SerializedName("2")
    private final int guardianUserPrimeId;
    @SerializedName("3")
    private final String guardianName;
    @SerializedName("4")
    private final int guardianHasImage;
    @SerializedName("5")
    private final String guardianImageLink;
    @SerializedName("6")
    private final String guardianAbb;
    @SerializedName("7")
    private final int appActivated;
    @SerializedName("8")
    private final String guardianUserSubAccountType;
    @SerializedName("9")
    private final String guardianPhoneNumber;
    @SerializedName("a")
    private final String guardianEmail;

    public StudentParentsListModel(int guardianId, int guardianUserPrimeId,
                                   String guardianName, int guardianHasImage,
                                   String guardianImageLink, String guardianAbb,
                                   int appActivated, String guardianUserSubAccountType,
                                   String guardianPhoneNumber,String guardianEmail) {
        this.guardianId = guardianId;
        this.guardianUserPrimeId = guardianUserPrimeId;
        this.guardianName = guardianName;
        this.guardianHasImage = guardianHasImage;
        this.guardianImageLink = guardianImageLink;
        this.guardianAbb = guardianAbb;
        this.appActivated = appActivated;
        this.guardianUserSubAccountType = guardianUserSubAccountType;
        this.guardianPhoneNumber = guardianPhoneNumber;
        this.guardianEmail = guardianEmail;
    }

    public int getGuardianId() {
        return guardianId;
    }

    public int getGuardianUserPrimeId() {
        return guardianUserPrimeId;
    }

    public String getGuardianName() {
        return guardianName;
    }

    public int getGuardianHasImage() {
        return guardianHasImage;
    }

    public String getGuardianImageLink() {
        return guardianImageLink;
    }

    public String getGuardianAbb() {
        return guardianAbb;
    }

    public int getAppActivated() {
        return appActivated;
    }

    public String getGuardianUserSubAccountType() {
        return guardianUserSubAccountType;
    }

    public String getGuardianPhoneNumber() {
        return guardianPhoneNumber;
    }

    public String getGuardianEmail() {
        return guardianEmail;
    }
}
