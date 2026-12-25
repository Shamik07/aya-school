package in.thinktek.aayaa.model.lists.social.club;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ClubChatsObjectModel {
    @SerializedName("club_chats")
    private final List<ClubChatsModel> listOfClubChatsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ClubChatsObjectModel(List<ClubChatsModel> listOfClubChatsModel, String errorMessage, boolean error) {
        this.listOfClubChatsModel = listOfClubChatsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ClubChatsModel> getListOfClubChatsModel() {
        return listOfClubChatsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
