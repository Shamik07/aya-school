package in.thinktek.aayaa.model.lists.guest.guestSchool;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolNoticesObjectModel {
    @SerializedName("guest_school_notices")
    private final List<GuestSchoolNoticesModel> mGuestSchoolNoticesModel;

    public GuestSchoolNoticesObjectModel(List<GuestSchoolNoticesModel> guest_school_notices) {
        mGuestSchoolNoticesModel = guest_school_notices;

    }
    public List<GuestSchoolNoticesModel> getGuestSchoolNoticesModel() {
        return mGuestSchoolNoticesModel;
    }
}
