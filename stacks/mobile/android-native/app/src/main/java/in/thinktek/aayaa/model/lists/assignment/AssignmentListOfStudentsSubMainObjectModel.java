package in.thinktek.aayaa.model.lists.assignment;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AssignmentListOfStudentsSubMainObjectModel {
    @SerializedName("0")
    private final List<AssignmentListOfStudentsModel> listOfAssignmentListOfStudentsModel;

    public AssignmentListOfStudentsSubMainObjectModel(List<AssignmentListOfStudentsModel> listOfAssignmentListOfStudentsModel) {
        this.listOfAssignmentListOfStudentsModel = listOfAssignmentListOfStudentsModel;
    }

    public List<AssignmentListOfStudentsModel> getListOfAssignmentListOfStudentsModel() {
        return listOfAssignmentListOfStudentsModel;
    }
}
