package in.thinktek.aayaa.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ListOfGifsObjectModel {
    @SerializedName("gifs")
    private final List<ListOfGifsModel> listOfGifsModels;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ListOfGifsObjectModel(List<ListOfGifsModel> listOfGifsModels, String errorMessage, boolean error) {
        this.listOfGifsModels = listOfGifsModels;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ListOfGifsModel> getListOfGifsModels() {
        return listOfGifsModels;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
