package in.thinktek.aayaa.model.lists.desk;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class SubjectsDivisionsTeachersObjectModel {
    @SerializedName("subjects")
    private final List<SubjectsDivisionsTeachersModel> listOfSubjectsDivisionsTeachersModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public SubjectsDivisionsTeachersObjectModel(List<SubjectsDivisionsTeachersModel> listOfSubjectsDivisionsTeachersModel,
                                                String errorMessage, boolean error) {
        this.listOfSubjectsDivisionsTeachersModel = listOfSubjectsDivisionsTeachersModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<SubjectsDivisionsTeachersModel> getListOfSubjectsDivisionsTeachersModel() {
        return listOfSubjectsDivisionsTeachersModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
