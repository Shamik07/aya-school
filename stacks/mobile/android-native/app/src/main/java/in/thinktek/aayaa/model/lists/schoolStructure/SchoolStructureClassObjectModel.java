package in.thinktek.aayaa.model.lists.schoolStructure;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolStructureClassObjectModel {
    @SerializedName("list_of_classes")
    private final List<SchoolStructureClassListModel> listOfSchoolStructureClassListModel;
    @SerializedName("headers")
    private final List<SchoolStructureClassHeadersModel> listOfSchoolStructureClassHeadersModel;

    public SchoolStructureClassObjectModel(List<SchoolStructureClassListModel> listOfSchoolStructureClassListModel,
                                           List<SchoolStructureClassHeadersModel> listOfSchoolStructureClassHeadersModel) {
        this.listOfSchoolStructureClassListModel = listOfSchoolStructureClassListModel;
        this.listOfSchoolStructureClassHeadersModel = listOfSchoolStructureClassHeadersModel;
    }

    public List<SchoolStructureClassListModel> getListOfSchoolStructureClassListModel() {
        return listOfSchoolStructureClassListModel;
    }

    public List<SchoolStructureClassHeadersModel> getListOfSchoolStructureClassHeadersModel() {
        return listOfSchoolStructureClassHeadersModel;
    }
}
