package in.thinktek.aayaa.model.lists.notice;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class NoticeMyObjectModel {
    @SerializedName("notice")
    private final List<NoticeMyModel> listOfNoticeMyModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public NoticeMyObjectModel(List<NoticeMyModel> listOfNoticeMyModel, String errorMessage, boolean error) {
        this.listOfNoticeMyModel = listOfNoticeMyModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<NoticeMyModel> getListOfNoticeMyModel() {
        return listOfNoticeMyModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
