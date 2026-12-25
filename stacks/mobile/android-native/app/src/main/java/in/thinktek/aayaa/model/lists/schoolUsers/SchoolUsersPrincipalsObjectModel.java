package in.thinktek.aayaa.model.lists.schoolUsers;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolUsersPrincipalsObjectModel {
    @SerializedName("school_principals")
    private final List<SchoolUsersPrincipalsModel> listOfSchoolUsersPrincipalsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public SchoolUsersPrincipalsObjectModel(List<SchoolUsersPrincipalsModel> listOfSchoolUsersPrincipalsModel,
                                            String errorMessage, boolean error) {
        this.listOfSchoolUsersPrincipalsModel = listOfSchoolUsersPrincipalsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<SchoolUsersPrincipalsModel> getListOfSchoolUsersPrincipalsModel() {
        return listOfSchoolUsersPrincipalsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
