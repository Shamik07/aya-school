package in.thinktek.aayaa.model.lists.social;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class NewsPagesListObjectModel {
    @SerializedName("news_pages")
    private final List<NewsPagesListModel> listOfNewsPagesListModels;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public NewsPagesListObjectModel(List<NewsPagesListModel> listOfNewsPagesListModels,
                                    String errorMessage, boolean error) {
        this.listOfNewsPagesListModels = listOfNewsPagesListModels;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<NewsPagesListModel> getListOfNewsPagesListModels() {
        return listOfNewsPagesListModels;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
