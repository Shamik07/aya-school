package in.thinktek.aayaa.model.lists.social.club;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ClubMembersObjectModel {
    @SerializedName("club_members")
    private final List<ClubMembersModel> listOfClubMembersModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ClubMembersObjectModel(List<ClubMembersModel> listOfClubMembersModel, String errorMessage, boolean error) {
        this.listOfClubMembersModel = listOfClubMembersModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ClubMembersModel> getListOfClubMembersModel() {
        return listOfClubMembersModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
