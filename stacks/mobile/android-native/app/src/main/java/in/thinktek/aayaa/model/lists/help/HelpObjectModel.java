package in.thinktek.aayaa.model.lists.help;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class HelpObjectModel {
    @SerializedName("1")
    private final List<HelpHeadersModel> listOfHelpHeadersModel;
    @SerializedName("2")
    private final List<HelpModel> listOfHelpModel;

    public HelpObjectModel(List<HelpHeadersModel> listOfHelpHeadersModel,
                           List<HelpModel> listOfHelpModel) {
        this.listOfHelpHeadersModel = listOfHelpHeadersModel;
        this.listOfHelpModel = listOfHelpModel;
    }

    public List<HelpHeadersModel> getListOfHelpHeadersModel() {
        return listOfHelpHeadersModel;
    }

    public List<HelpModel> getListOfHelpModel() {
        return listOfHelpModel;
    }
}
