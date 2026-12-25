package in.thinktek.aayaa.model.lists.social.club;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ClubImagesObjectModel {
    @SerializedName("club_images")
    private final List<ClubImagesModel> listOfClubImagesModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ClubImagesObjectModel(List<ClubImagesModel> listOfClubImagesModel, String errorMessage, boolean error) {
        this.listOfClubImagesModel = listOfClubImagesModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ClubImagesModel> getListOfClubImagesModel() {
        return listOfClubImagesModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
