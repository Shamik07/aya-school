package in.thinktek.aayaa.model.lists.schoolUsers;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolUsersStudentsObjectModel {
    @SerializedName("students")
    private final List<SchoolUsersStudentListModel> listOfSchoolUsersStudentListModel;
    @SerializedName("headers")
    private final List<SchoolUsersStudentHeadersModel> listOfSchoolUsersStudentHeadersModel;

    public SchoolUsersStudentsObjectModel(List<SchoolUsersStudentListModel> listOfSchoolUsersStudentListModel,
                                          List<SchoolUsersStudentHeadersModel> listOfSchoolUsersStudentHeadersModel) {
        this.listOfSchoolUsersStudentListModel = listOfSchoolUsersStudentListModel;
        this.listOfSchoolUsersStudentHeadersModel = listOfSchoolUsersStudentHeadersModel;
    }

    public List<SchoolUsersStudentListModel> getListOfSchoolUsersStudentListModel() {
        return listOfSchoolUsersStudentListModel;
    }

    public List<SchoolUsersStudentHeadersModel> getListOfSchoolUsersStudentHeadersModel() {
        return listOfSchoolUsersStudentHeadersModel;
    }
}
