package in.thinktek.aayaa.model.lists;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class StudentParentsListObjectModel {
    @SerializedName("parents")
    private final List<StudentParentsListModel> listOfStudentParentsListModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public StudentParentsListObjectModel(List<StudentParentsListModel> listOfStudentParentsListModel, String errorMessage, boolean error) {
        this.listOfStudentParentsListModel = listOfStudentParentsListModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<StudentParentsListModel> getListOfStudentParentsListModel() {
        return listOfStudentParentsListModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
