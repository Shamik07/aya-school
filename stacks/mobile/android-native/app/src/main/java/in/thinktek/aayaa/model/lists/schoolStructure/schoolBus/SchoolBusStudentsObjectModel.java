package in.thinktek.aayaa.model.lists.schoolStructure.schoolBus;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolBusStudentsObjectModel {
    @SerializedName("students")
    private final List<SchoolBusStudentsModel> listOfSchoolBusStudentsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public SchoolBusStudentsObjectModel(List<SchoolBusStudentsModel> listOfSchoolBusStudentsModel, String errorMessage, boolean error) {
        this.listOfSchoolBusStudentsModel = listOfSchoolBusStudentsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<SchoolBusStudentsModel> getListOfSchoolBusStudentsModel() {
        return listOfSchoolBusStudentsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
