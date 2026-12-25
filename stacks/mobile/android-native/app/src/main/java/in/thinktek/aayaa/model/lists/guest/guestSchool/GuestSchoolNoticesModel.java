package in.thinktek.aayaa.model.lists.guest.guestSchool;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolNoticesModel {
    @SerializedName("school_notices_id")
    private final int mSchoolNoticesId;
    @SerializedName("school_notices_image_link")
    public String mSchoolNoticesImageLink;
    @SerializedName("school_notices_title")
    public String mSchoolNoticesTitle;
    @SerializedName("school_notices_heading")
    public String mSchoolNoticesHeading;
    @SerializedName("school_notices_date")
    private final String mSchoolNoticesDate;
    @SerializedName("school_notices_description")
    public String mSchoolNoticesDescription;

    public GuestSchoolNoticesModel(int school_notices_id, String school_notices_image_link, String school_notices_title,
                                   String school_notices_heading, String school_notices_date, String school_notices_description) {
        mSchoolNoticesId = school_notices_id;
        mSchoolNoticesImageLink = school_notices_image_link;
        mSchoolNoticesTitle = school_notices_title;
        mSchoolNoticesHeading = school_notices_heading;
        mSchoolNoticesDate = school_notices_date;
        mSchoolNoticesDescription = school_notices_description;
    }

    public int getSchoolNoticesId() {
        return mSchoolNoticesId;
    }

    public String getSchoolNoticesImageLink() {
        return mSchoolNoticesImageLink;
    }

    public String getSchoolNoticesTitle() {
        return mSchoolNoticesTitle;
    }

    public String getSchoolNoticesHeading() {
        return mSchoolNoticesHeading;
    }

    public String getSchoolNoticesDate() {
        return mSchoolNoticesDate;
    }

    public String getSchoolNoticesDescription() {
        return mSchoolNoticesDescription;
    }
}
