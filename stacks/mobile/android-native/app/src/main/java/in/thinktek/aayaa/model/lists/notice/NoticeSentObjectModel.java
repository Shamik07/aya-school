package in.thinktek.aayaa.model.lists.notice;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class NoticeSentObjectModel {
    @SerializedName("notice")
    private final List<NoticeSentModel> listOfNoticeSentModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public NoticeSentObjectModel(List<NoticeSentModel> listOfNoticeSentModel, String errorMessage, boolean error) {
        this.listOfNoticeSentModel = listOfNoticeSentModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<NoticeSentModel> getListOfNoticeSentModel() {
        return listOfNoticeSentModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
