package in.thinktek.aayaa.model.lists.vacancy;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ApplicationsPostsObjectModel {
    @SerializedName("applications")
    private final List<ApplicationsPostsModel> listOfApplicationsPosts;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ApplicationsPostsObjectModel(List<ApplicationsPostsModel> listOfApplicationsPosts, String errorMessage, boolean error) {
        this.listOfApplicationsPosts = listOfApplicationsPosts;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ApplicationsPostsModel> getListOfApplicationsPosts() {
        return listOfApplicationsPosts;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
