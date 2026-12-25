package in.thinktek.aayaa.model.lists.schoolStructure;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolStructureDivisionObjectModel {
    @SerializedName("divisions")
    private final List<SchoolStructureDivisionListModel> listOfSchoolStructureDivisionListModel;
    @SerializedName("headers")
    private final List<SchoolStructureDivisionHeadersModel> listOfSchoolStructureDivisionHeadersModel;

    public SchoolStructureDivisionObjectModel(List<SchoolStructureDivisionListModel> listOfSchoolStructureDivisionListModel,
                                              List<SchoolStructureDivisionHeadersModel> listOfSchoolStructureDivisionHeadersModel) {
        this.listOfSchoolStructureDivisionListModel = listOfSchoolStructureDivisionListModel;
        this.listOfSchoolStructureDivisionHeadersModel = listOfSchoolStructureDivisionHeadersModel;
    }

    public List<SchoolStructureDivisionListModel> getListOfSchoolStructureDivisionListModel() {
        return listOfSchoolStructureDivisionListModel;
    }

    public List<SchoolStructureDivisionHeadersModel> getListOfSchoolStructureDivisionHeadersModel() {
        return listOfSchoolStructureDivisionHeadersModel;
    }
}
