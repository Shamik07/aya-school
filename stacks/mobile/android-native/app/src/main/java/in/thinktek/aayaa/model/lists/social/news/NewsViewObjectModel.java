package in.thinktek.aayaa.model.lists.social.news;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class NewsViewObjectModel {
    @SerializedName("news_articles")
    private final List<NewsViewModel> listOfNewsViewModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public NewsViewObjectModel(List<NewsViewModel> listOfNewsViewModel, String errorMessage, boolean error) {
        this.listOfNewsViewModel = listOfNewsViewModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<NewsViewModel> getListOfNewsViewModel() {
        return listOfNewsViewModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
