package in.thinktek.aayaa.model.individual;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualGuestSchoolModel {
    @SerializedName("1")
    private final int guestSchoolId;
    @SerializedName("2")
    private final String schoolTitle;
    @SerializedName("3")
    private final String schoolDescription;
    @SerializedName("4")
    private final String schoolAbb;
    @SerializedName("5")
    private final int schoolHasImage;
    @SerializedName("6")
    private final String schoolImageLink;

    @SerializedName("7")
    private final int isPrime;
    @SerializedName("8")
    private final int isCoaching;
    @SerializedName("9")
    private final String schoolAddress;
    @SerializedName("a")
    private final String schoolPhone;
    @SerializedName("b")
    private final String schoolWebsite;
    @SerializedName("c")
    private final String principal;
    @SerializedName("d")
    private final String vicePrincipal;

    @SerializedName("e")
    private final double schoolLat;
    @SerializedName("f")
    private final double schoolLan;

    @SerializedName("g")
    private final double schoolLatX1;
    @SerializedName("h")
    private final double schoolLatX2;
    @SerializedName("i")
    private final double schoolLatX3;
    @SerializedName("j")
    private final double schoolLatX4;

    @SerializedName("k")
    private final double schoolLanX1;
    @SerializedName("l")
    private final double schoolLanX2;
    @SerializedName("m")
    private final double schoolLanX3;
    @SerializedName("n")
    private final double schoolLanX4;

    @SerializedName("o")
    private final int isDeleted;
    @SerializedName("p")
    private final String createdByUserName;
    @SerializedName("q")
    private final int createdByUserHasImage;
    @SerializedName("r")
    private final String createdByUserImageLink;
    @SerializedName("s")
    private final String createdByUserAbb;
    @SerializedName("t")
    private final String createdByUserSubAccountType;
    @SerializedName("u")
    private final String dateCreated;
    @SerializedName("v")
    private final String dateModified;

    @SerializedName("w")
    private final int streamId;
    @SerializedName("x")
    private final String streamTitle;
    @SerializedName("y")
    private final String streamAbb;
    @SerializedName("z")
    private final int streamHasImage;
    @SerializedName("a1")
    private final String streamImageLink;

    public IndividualGuestSchoolModel(int guestSchoolId, String schoolTitle, String schoolDescription,
                                      String schoolAbb, int schoolHasImage, String schoolImageLink,
                                      int isPrime, int isCoaching, String schoolAddress, String schoolPhone,
                                      String schoolWebsite, String principal, String vicePrincipal,
                                      double schoolLat, double schoolLan, double schoolLatX1,
                                      double schoolLatX2, double schoolLatX3, double schoolLatX4,
                                      double schoolLanX1, double schoolLanX2, double schoolLanX3,
                                      double schoolLanX4, int isDeleted, String createdByUserName,
                                      int createdByUserHasImage, String createdByUserImageLink,
                                      String createdByUserAbb, String createdByUserSubAccountType,
                                      String dateCreated, String dateModified, int streamId,
                                      String streamTitle, String streamAbb, int streamHasImage,
                                      String streamImageLink) {
        this.guestSchoolId = guestSchoolId;
        this.schoolTitle = schoolTitle;
        this.schoolDescription = schoolDescription;
        this.schoolAbb = schoolAbb;
        this.schoolHasImage = schoolHasImage;
        this.schoolImageLink = schoolImageLink;
        this.isPrime = isPrime;
        this.isCoaching = isCoaching;
        this.schoolAddress = schoolAddress;
        this.schoolPhone = schoolPhone;
        this.schoolWebsite = schoolWebsite;
        this.principal = principal;
        this.vicePrincipal = vicePrincipal;
        this.schoolLat = schoolLat;
        this.schoolLan = schoolLan;
        this.schoolLatX1 = schoolLatX1;
        this.schoolLatX2 = schoolLatX2;
        this.schoolLatX3 = schoolLatX3;
        this.schoolLatX4 = schoolLatX4;
        this.schoolLanX1 = schoolLanX1;
        this.schoolLanX2 = schoolLanX2;
        this.schoolLanX3 = schoolLanX3;
        this.schoolLanX4 = schoolLanX4;
        this.isDeleted = isDeleted;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.streamId = streamId;
        this.streamTitle = streamTitle;
        this.streamAbb = streamAbb;
        this.streamHasImage = streamHasImage;
        this.streamImageLink = streamImageLink;
    }

    public int getGuestSchoolId() {
        return guestSchoolId;
    }

    public String getSchoolTitle() {
        return schoolTitle;
    }

    public String getSchoolDescription() {
        return schoolDescription;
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

    public int getIsPrime() {
        return isPrime;
    }

    public int getIsCoaching() {
        return isCoaching;
    }

    public String getSchoolAddress() {
        return schoolAddress;
    }

    public String getSchoolPhone() {
        return schoolPhone;
    }

    public String getSchoolWebsite() {
        return schoolWebsite;
    }

    public String getPrincipal() {
        return principal;
    }

    public String getVicePrincipal() {
        return vicePrincipal;
    }

    public double getSchoolLat() {
        return schoolLat;
    }

    public double getSchoolLan() {
        return schoolLan;
    }

    public double getSchoolLatX1() {
        return schoolLatX1;
    }

    public double getSchoolLatX2() {
        return schoolLatX2;
    }

    public double getSchoolLatX3() {
        return schoolLatX3;
    }

    public double getSchoolLatX4() {
        return schoolLatX4;
    }

    public double getSchoolLanX1() {
        return schoolLanX1;
    }

    public double getSchoolLanX2() {
        return schoolLanX2;
    }

    public double getSchoolLanX3() {
        return schoolLanX3;
    }

    public double getSchoolLanX4() {
        return schoolLanX4;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getDateModified() {
        return dateModified;
    }

    public int getStreamId() {
        return streamId;
    }

    public String getStreamTitle() {
        return streamTitle;
    }

    public String getStreamAbb() {
        return streamAbb;
    }

    public int getStreamHasImage() {
        return streamHasImage;
    }

    public String getStreamImageLink() {
        return streamImageLink;
    }
}
