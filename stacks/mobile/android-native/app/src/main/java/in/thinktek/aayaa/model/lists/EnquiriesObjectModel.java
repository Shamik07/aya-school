package in.thinktek.aayaa.model.lists;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class EnquiriesObjectModel {
    @SerializedName("enquiries")
    private final List<EnquiriesModel> listOfEnquiriesModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public EnquiriesObjectModel(List<EnquiriesModel> listOfEnquiriesModel, String errorMessage, boolean error) {
        this.listOfEnquiriesModel = listOfEnquiriesModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public List<EnquiriesModel> getListOfEnquiriesModel() {
        return listOfEnquiriesModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
