package in.thinktek.aayaa.model.lists.schoolStructure;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolStructureClassroomsObjectModel {
    @SerializedName("classrooms")
    private final List<SchoolStructureClassroomsModel> schoolStructureClassroomsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public SchoolStructureClassroomsObjectModel(List<SchoolStructureClassroomsModel> schoolStructureClassroomsModel,
                                                String errorMessage, boolean error) {
        this.schoolStructureClassroomsModel = schoolStructureClassroomsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<SchoolStructureClassroomsModel> getSchoolStructureClassroomsModel() {
        return schoolStructureClassroomsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
