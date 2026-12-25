package in.thinktek.aayaa.model.lists.registration;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class RegistrationStage1to5NonPrimeModel {
    @SerializedName("error")
    private final Boolean mError;
    @SerializedName("error_message")
    private final String mErrorMessage;
    @SerializedName("is_prime")
    private final Boolean mIsPrime;
    @SerializedName("user_blocked")
    private final Boolean mUserBlocked;
    @SerializedName("user_blocked_message")
    private final String mUserBlockedMessage;
    @SerializedName("move_to")
    private final String mMoveTo;
    @SerializedName("user_account_type")
    private final String mUserAccountType;
    @SerializedName("user_id")
    private final int mUserId;
    @SerializedName("accounts")
    private final List<RegistrationAccountsModel> mRegistrationAccountsModel;

    public RegistrationStage1to5NonPrimeModel(Boolean error, String error_message, Boolean is_prime,
                                              Boolean user_blocked, String user_blocked_message, String move_to,
                                              String user_account_type, int user_id,
                                              List<RegistrationAccountsModel> accounts) {
        mError = error;
        mErrorMessage = error_message;
        mIsPrime = is_prime;
        mUserBlocked = user_blocked;
        mUserBlockedMessage = user_blocked_message;
        mMoveTo = move_to;
        mUserAccountType = user_account_type;
        mUserId = user_id;
        mRegistrationAccountsModel = accounts;
    }

    public Boolean getError() {
        return mError;
    }

    public String getErrorMessage() {
        return mErrorMessage;
    }

    public Boolean getIsPrime() {
        return mIsPrime;
    }

    public Boolean getUserBlocked() {
        return mUserBlocked;
    }

    public String getUserBlockedMessage() {
        return mUserBlockedMessage;
    }

    public String getMoveTo() {
        return mMoveTo;
    }

    public String getUserAccountType() {
        return mUserAccountType;
    }

    public int getUserId() {
        return mUserId;
    }

    public List<RegistrationAccountsModel> getRegistrationAccountsModel() {
        return mRegistrationAccountsModel;
    }
}
