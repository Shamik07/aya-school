package in.thinktek.aayaa.model.lists.registration;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class RegistrationBasicModel {
    @SerializedName("error")
    private final Boolean error;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("is_prime")
    private final boolean isPrime;
    @SerializedName("user_blocked")
    private final Boolean userBlocked;
    @SerializedName("user_blocked_message")
    private final String userBlockedMessage;
    @SerializedName("move_to")
    private final String moveTo;
    @SerializedName("user_id")
    private final String userId;
    @SerializedName("public_api_token")
    private final String publicApiToken;
    @SerializedName("app_update")
    private final String appUpdate;
    @SerializedName("app_update_image_link")
    private final String appUpdateImageLink;
    @SerializedName("otp_passed")
    private final Boolean otpPassed;
    @SerializedName("sex")
    private final String sex;
    @SerializedName("prime_id")
    private final int primeId;
    @SerializedName("school_id")
    private final int schoolId;
    @SerializedName("prime_accounts")
    private final RegistrationPrimeAccountsModel registrationPrimeAccountsModel;
    @SerializedName("accounts")
    private final RegistrationAccountsModel registrationAccountsModel;
    @SerializedName("has_resume")
    private final int hasResume;
    @SerializedName("has_job_profile")
    private final int hasJobProfile;
    @SerializedName("job_profile_id")
    private final int jobProfileId;
    @SerializedName("resume_link")
    private final String resumeLink;
    @SerializedName("guest_school_id")
    private final int guestSchoolId;

    public RegistrationBasicModel(Boolean error, String errorMessage, boolean isPrime, Boolean userBlocked,
                                  String userBlockedMessage, String moveTo, String userId, String publicApiToken,
                                  String appUpdate, String appUpdateImageLink, Boolean otpPassed, String sex,
                                  int primeId, int schoolId, RegistrationPrimeAccountsModel registrationPrimeAccountsModel,
                                  RegistrationAccountsModel registrationAccountsModel, int hasResume,
                                  int hasJobProfile, int jobProfileId, String resumeLink
            , int guestSchoolId) {
        this.error = error;
        this.errorMessage = errorMessage;
        this.isPrime = isPrime;
        this.userBlocked = userBlocked;
        this.userBlockedMessage = userBlockedMessage;
        this.moveTo = moveTo;
        this.userId = userId;
        this.publicApiToken = publicApiToken;
        this.appUpdate = appUpdate;
        this.appUpdateImageLink = appUpdateImageLink;
        this.otpPassed = otpPassed;
        this.sex = sex;
        this.primeId = primeId;
        this.schoolId = schoolId;
        this.registrationPrimeAccountsModel = registrationPrimeAccountsModel;
        this.registrationAccountsModel = registrationAccountsModel;
        this.hasResume = hasResume;
        this.hasJobProfile = hasJobProfile;
        this.jobProfileId = jobProfileId;
        this.resumeLink = resumeLink;
        this.guestSchoolId = guestSchoolId;
    }

    public Boolean getError() {
        return error;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean getIsPrime() {
        return isPrime;
    }

    public Boolean getUserBlocked() {
        return userBlocked;
    }

    public String getUserBlockedMessage() {
        return userBlockedMessage;
    }

    public String getMoveTo() {
        return moveTo;
    }

    public String getUserId() {
        return userId;
    }

    public String getPublicApiToken() {
        return publicApiToken;
    }

    public String getAppUpdate() {
        return appUpdate;
    }

    public String getAppUpdateImageLink() {
        return appUpdateImageLink;
    }

    public Boolean getOtpPassed() {
        return otpPassed;
    }

    public String getSex() {
        return sex;
    }

    public int getPrimeId() {
        return primeId;
    }

    public int getSchoolId() {
        return schoolId;
    }

    public RegistrationPrimeAccountsModel getRegistrationPrimeAccountsModel() {
        return registrationPrimeAccountsModel;
    }

    public RegistrationAccountsModel getRegistrationAccountsModel() {
        return registrationAccountsModel;
    }

    public int getHasResume() {
        return hasResume;
    }

    public int getHasJobProfile() {
        return hasJobProfile;
    }

    public int getJobProfileId() {
        return jobProfileId;
    }

    public String getResumeLink() {
        return resumeLink;
    }

    public int getGuestSchoolId() {
        return guestSchoolId;
    }
}
