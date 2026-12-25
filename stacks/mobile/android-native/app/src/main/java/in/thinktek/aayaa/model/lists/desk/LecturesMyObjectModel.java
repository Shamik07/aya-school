package in.thinktek.aayaa.model.lists.desk;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class LecturesMyObjectModel {
    @SerializedName("sessions")
    private final List<SessionsMyModel> listOfSessionsMyModel;
    @SerializedName("headers")
    private final List<LecturesMyHeaders> listOfLecturesMyHeaders;

    public LecturesMyObjectModel(List<SessionsMyModel> listOfSessionsMyModel, List<LecturesMyHeaders> listOfLecturesMyHeaders) {
        this.listOfSessionsMyModel = listOfSessionsMyModel;
        this.listOfLecturesMyHeaders = listOfLecturesMyHeaders;
    }

    public List<SessionsMyModel> getListOfSessionsMyModel() {
        return listOfSessionsMyModel;
    }

    public List<LecturesMyHeaders> getListOfLecturesMyHeaders() {
        return listOfLecturesMyHeaders;
    }
}
