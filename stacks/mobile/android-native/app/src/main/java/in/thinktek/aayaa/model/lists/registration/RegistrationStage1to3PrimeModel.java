package in.thinktek.aayaa.model.lists.registration;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class RegistrationStage1to3PrimeModel {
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
    @SerializedName("sex")
    private final String mSex;
    @SerializedName("user_id")
    private final String mUserId;
    @SerializedName("prime_id")
    private final int mPrimeId;
    @SerializedName("school_id")
    private final int mSchoolId;

    public RegistrationStage1to3PrimeModel(Boolean error, String error_message, Boolean is_prime,
                                           Boolean user_blocked, String user_blocked_message, String move_to,
                                           String user_account_type, String sex, String user_id,int prime_id,int school_id) {
        mError = error;
        mErrorMessage = error_message;
        mIsPrime = is_prime;
        mUserBlocked = user_blocked;
        mUserBlockedMessage = user_blocked_message;
        mMoveTo = move_to;
        mUserAccountType = user_account_type;
        mSex = sex;
        mUserId = user_id;
        mPrimeId = prime_id;
        mSchoolId = school_id;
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

    public String getSex() {
        return mSex;
    }

    public String getUserId() {
        return mUserId;
    }

    public int getPrimeId() {
        return mPrimeId;
    }

    public int getSchoolId() {
        return mSchoolId;
    }
}
