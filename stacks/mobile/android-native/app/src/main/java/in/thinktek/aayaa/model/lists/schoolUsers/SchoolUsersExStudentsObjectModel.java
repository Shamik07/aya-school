package in.thinktek.aayaa.model.lists.schoolUsers;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolUsersExStudentsObjectModel {
    @SerializedName("ex_students")
    private final List<SchoolUsersExStudentListModel> listOfSchoolUsersExStudentListModel;
    @SerializedName("headers")
    private final List<SchoolUsersExStudentHeadersModel> listOfSchoolUsersExStudentHeadersModel;

    public SchoolUsersExStudentsObjectModel(List<SchoolUsersExStudentListModel> listOfSchoolUsersExStudentListModel,
                                            List<SchoolUsersExStudentHeadersModel> listOfSchoolUsersExStudentHeadersModel) {
        this.listOfSchoolUsersExStudentListModel = listOfSchoolUsersExStudentListModel;
        this.listOfSchoolUsersExStudentHeadersModel = listOfSchoolUsersExStudentHeadersModel;
    }

    public List<SchoolUsersExStudentListModel> getListOfSchoolUsersExStudentListModel() {
        return listOfSchoolUsersExStudentListModel;
    }

    public List<SchoolUsersExStudentHeadersModel> getListOfSchoolUsersExStudentHeadersModel() {
        return listOfSchoolUsersExStudentHeadersModel;
    }
}
