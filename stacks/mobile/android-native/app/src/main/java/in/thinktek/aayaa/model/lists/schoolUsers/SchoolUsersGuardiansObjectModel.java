package in.thinktek.aayaa.model.lists.schoolUsers;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolUsersGuardiansObjectModel {
    @SerializedName("guardians")
    private final List<SchoolUsersGuardianListModel> listOfSchoolUsersGuardianListModel;
    @SerializedName("headers")
    private final List<SchoolUsersGuardianHeadersModel> listOfSchoolUsersGuardianHeadersModel;

    public SchoolUsersGuardiansObjectModel(List<SchoolUsersGuardianListModel> listOfSchoolUsersGuardianListModel,
                                           List<SchoolUsersGuardianHeadersModel> listOfSchoolUsersGuardianHeadersModel) {
        this.listOfSchoolUsersGuardianListModel = listOfSchoolUsersGuardianListModel;
        this.listOfSchoolUsersGuardianHeadersModel = listOfSchoolUsersGuardianHeadersModel;
    }

    public List<SchoolUsersGuardianListModel> getListOfSchoolUsersGuardianListModel() {
        return listOfSchoolUsersGuardianListModel;
    }

    public List<SchoolUsersGuardianHeadersModel> getListOfSchoolUsersGuardianHeadersModel() {
        return listOfSchoolUsersGuardianHeadersModel;
    }
}
