package in.thinktek.aayaa.model.lists.registration;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class RegistrationAccountGuest {
    @SerializedName("account_pic")
    private final String accountPic;
    @SerializedName("account_valid")
    private final Boolean accountValid;
    @SerializedName("user_sub_account_type")
    private final String userAccountSubType;
    @SerializedName("move_to")
    private final String moveTo;

    public RegistrationAccountGuest(String account_pic, Boolean account_valid, String user_sub_account_type,
                                    String move_to) {
        accountPic = account_pic;
        accountValid = account_valid;
        userAccountSubType = user_sub_account_type;
        moveTo = move_to;
    }

    public String getAccountPic() {
        return accountPic;
    }

    public Boolean getAccountValid() {
        return accountValid;
    }

    public String getUserAccountSubType() {
        return userAccountSubType;
    }

    public String getMoveTo() {
        return moveTo;
    }
}
