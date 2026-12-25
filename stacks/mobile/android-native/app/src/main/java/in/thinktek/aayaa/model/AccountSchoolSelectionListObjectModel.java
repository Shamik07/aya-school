package in.thinktek.aayaa.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class AccountSchoolSelectionListObjectModel {
    @SerializedName("schools")
    private final  List<AccountSchoolSelectionListModel> listOfAccountSchoolSelectionListModel;
    @SerializedName("error_message")
    private final  String errorMessage;
    @SerializedName("error")
    private final  boolean error;

    public AccountSchoolSelectionListObjectModel(List<AccountSchoolSelectionListModel> listOfAccountSchoolSelectionListModel,
                                                 String errorMessage, boolean error) {
        this.listOfAccountSchoolSelectionListModel = listOfAccountSchoolSelectionListModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<AccountSchoolSelectionListModel> getListOfAccountSchoolSelectionListModel() {
        return listOfAccountSchoolSelectionListModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
