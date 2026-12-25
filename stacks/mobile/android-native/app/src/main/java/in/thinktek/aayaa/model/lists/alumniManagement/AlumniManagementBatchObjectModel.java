package in.thinktek.aayaa.model.lists.alumniManagement;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AlumniManagementBatchObjectModel {
    @SerializedName("batches")
    private final List<AlumniManagementBatchListModel> listOfAlumniManagementBatchListModel;
    @SerializedName("headers")
    private final List<AlumniManagementBatchHeadersModel> listOfAlumniManagementBatchHeadersModel;

    public AlumniManagementBatchObjectModel(List<AlumniManagementBatchListModel> listOfAlumniManagementBatchListModel,
                                            List<AlumniManagementBatchHeadersModel> listOfAlumniManagementBatchHeadersModel) {
        this.listOfAlumniManagementBatchListModel = listOfAlumniManagementBatchListModel;
        this.listOfAlumniManagementBatchHeadersModel = listOfAlumniManagementBatchHeadersModel;
    }

    public List<AlumniManagementBatchListModel> getListOfAlumniManagementBatchListModel() {
        return listOfAlumniManagementBatchListModel;
    }

    public List<AlumniManagementBatchHeadersModel> getListOfAlumniManagementBatchHeadersModel() {
        return listOfAlumniManagementBatchHeadersModel;
    }
}
