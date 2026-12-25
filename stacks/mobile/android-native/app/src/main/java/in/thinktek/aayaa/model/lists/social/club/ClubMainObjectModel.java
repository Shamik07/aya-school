package in.thinktek.aayaa.model.lists.social.club;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ClubMainObjectModel {
    @SerializedName("clubs")
    private final ClubObjectModel clubObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ClubMainObjectModel(ClubObjectModel clubObjectModel, String errorMessage, boolean error) {
        this.clubObjectModel = clubObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public ClubObjectModel getClubObjectModel() {
        return clubObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
