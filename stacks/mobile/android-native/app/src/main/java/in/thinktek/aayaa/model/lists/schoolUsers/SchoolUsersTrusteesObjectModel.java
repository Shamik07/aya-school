package in.thinktek.aayaa.model.lists.schoolUsers;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolUsersTrusteesObjectModel {
    @SerializedName("school_trustees")
    private final List<SchoolUsersTrusteesModel> listOfSchoolUsersTrusteesModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public SchoolUsersTrusteesObjectModel(List<SchoolUsersTrusteesModel> listOfSchoolUsersTrusteesModel,
                                          String errorMessage, boolean error) {
        this.listOfSchoolUsersTrusteesModel = listOfSchoolUsersTrusteesModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<SchoolUsersTrusteesModel> getListOfSchoolUsersTrusteesModel() {
        return listOfSchoolUsersTrusteesModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
