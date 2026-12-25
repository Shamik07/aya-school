package in.thinktek.aayaa.model.lists.desk;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class TimetableMyTimetableTemplateObjectModel {
    @SerializedName("list_of_timetables")
    private final List<TimetableMyObjectModel> listOfTimetableMyTemplateObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public TimetableMyTimetableTemplateObjectModel(List<TimetableMyObjectModel> listOfTimetableMyTemplateObjectModel, String errorMessage, boolean error) {
        this.listOfTimetableMyTemplateObjectModel = listOfTimetableMyTemplateObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<TimetableMyObjectModel> getListOfTimetableMyTemplateObjectModel() {
        return listOfTimetableMyTemplateObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
