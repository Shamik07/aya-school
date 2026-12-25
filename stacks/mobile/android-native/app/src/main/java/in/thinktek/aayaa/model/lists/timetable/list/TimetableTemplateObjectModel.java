package in.thinktek.aayaa.model.lists.timetable.list;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class TimetableTemplateObjectModel {
    @SerializedName("list_of_timetables")
    private final List<TimetableTemplateModel> timetableTemplateModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public TimetableTemplateObjectModel(List<TimetableTemplateModel> timetableTemplateModel,
                                        String errorMessage, boolean error) {
        this.timetableTemplateModel = timetableTemplateModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<TimetableTemplateModel> getTimetableTemplateModel() {
        return timetableTemplateModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
