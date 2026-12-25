package in.thinktek.aayaa.model.lists.manageUsers;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageUsersPrimePrincipalsObjectModel {
    @SerializedName("school_principals")
    private final List<ManageUsersPrimePrincipalsModel> listOfManageUsersPrimePrincipalsModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ManageUsersPrimePrincipalsObjectModel(List<ManageUsersPrimePrincipalsModel> listOfManageUsersPrimePrincipalsModel,
                                                 String errorMessage, boolean error) {
        this.listOfManageUsersPrimePrincipalsModel = listOfManageUsersPrimePrincipalsModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<ManageUsersPrimePrincipalsModel> getListOfManageUsersPrimePrincipalsModel() {
        return listOfManageUsersPrimePrincipalsModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}

