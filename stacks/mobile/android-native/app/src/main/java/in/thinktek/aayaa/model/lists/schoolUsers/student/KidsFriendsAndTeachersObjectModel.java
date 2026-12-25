package in.thinktek.aayaa.model.lists.schoolUsers.student;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class KidsFriendsAndTeachersObjectModel {
    @SerializedName("list")
    private final List<KidsFriendsAndTeachersModel> listOfKidsFriendsAndTeachersModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public KidsFriendsAndTeachersObjectModel(List<KidsFriendsAndTeachersModel> listOfKidsFriendsAndTeachersModel, String errorMessage, boolean error) {
        this.listOfKidsFriendsAndTeachersModel = listOfKidsFriendsAndTeachersModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<KidsFriendsAndTeachersModel> getListOfKidsFriendsAndTeachersModel() {
        return listOfKidsFriendsAndTeachersModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
