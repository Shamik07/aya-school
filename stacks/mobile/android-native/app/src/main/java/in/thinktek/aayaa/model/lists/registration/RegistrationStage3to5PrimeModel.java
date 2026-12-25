package in.thinktek.aayaa.model.lists.registration;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class RegistrationStage3to5PrimeModel {
    @SerializedName("is_prime")
    private final Boolean mIsPrime;
    @SerializedName("user_blocked")
    private final Boolean mUserBlocked;
    @SerializedName("user_blocked_message")
    private final String mUserBlockedMessage;
    @SerializedName("move_to")
    private final String mMoveTo;
    @SerializedName("user_id")
    private final String mUserId;
    @SerializedName("error")
    private final Boolean mError;
    @SerializedName("error_message")
    private final String mErrorMessage;
    @SerializedName("prime_id")
    private final int mPrimeId;
    @SerializedName("profile")
    private final List<RegistrationPrimeAccountsModel> mRegistrationPrimeAccountsModel;

    public RegistrationStage3to5PrimeModel(Boolean is_prime, Boolean user_blocked, String user_blocked_message,
                                           String move_to, String user_id, Boolean error,
                                           String error_message, int prime_id,
                                           List<RegistrationPrimeAccountsModel> profile) {

        mIsPrime = is_prime;
        mUserBlocked = user_blocked;
        mUserBlockedMessage = user_blocked_message;
        mMoveTo = move_to;
        mUserId = user_id;
        mError = error;
        mErrorMessage = error_message;
        mPrimeId = prime_id;
        mRegistrationPrimeAccountsModel = profile;
        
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

    public String getUserId() {
        return mUserId;
    }

    public Boolean getError() {
        return mError;
    }

    public String getErrorMessage() {
        return mErrorMessage;
    }

    public int getPrimeId() {
        return mPrimeId;
    }

    public List<RegistrationPrimeAccountsModel> getRegistrationProfileModel() {
        return mRegistrationPrimeAccountsModel;
    }
}
