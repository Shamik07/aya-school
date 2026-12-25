package in.thinktek.aayaa.model.lists.schoolStructure;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolStructureSchoolBusDriverObjectModel {
    @SerializedName("1")
    private final List<SchoolStructureSchoolBusDriverListModel> listOfSchoolStructureSchoolBusDriverListModel;
    @SerializedName("2")
    private final List<SchoolStructureSchoolBusDriverHeadersModel> listOfSchoolStructureSchoolBusDriverHeadersModel;

    public SchoolStructureSchoolBusDriverObjectModel(List<SchoolStructureSchoolBusDriverListModel> listOfSchoolStructureSchoolBusDriverListModel,
                                                     List<SchoolStructureSchoolBusDriverHeadersModel> listOfSchoolStructureSchoolBusDriverHeadersModel) {
        this.listOfSchoolStructureSchoolBusDriverListModel = listOfSchoolStructureSchoolBusDriverListModel;
        this.listOfSchoolStructureSchoolBusDriverHeadersModel = listOfSchoolStructureSchoolBusDriverHeadersModel;
    }

    public List<SchoolStructureSchoolBusDriverListModel> getListOfSchoolStructureSchoolBusDriverListModel() {
        return listOfSchoolStructureSchoolBusDriverListModel;
    }

    public List<SchoolStructureSchoolBusDriverHeadersModel> getListOfSchoolStructureSchoolBusDriverHeadersModel() {
        return listOfSchoolStructureSchoolBusDriverHeadersModel;
    }
}
