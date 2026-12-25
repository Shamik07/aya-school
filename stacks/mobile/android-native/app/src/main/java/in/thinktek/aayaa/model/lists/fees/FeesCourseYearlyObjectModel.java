package in.thinktek.aayaa.model.lists.fees;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class FeesCourseYearlyObjectModel {
    @SerializedName("plans")
    private final List<FeesCourseYearlyModel> listOfFeesCourseYearlyModel;
    @SerializedName("headers")
    private final List<FeesCourseYearlyHeadersModel> listOfFeesCourseYearlyHeadersModel;

    public FeesCourseYearlyObjectModel(List<FeesCourseYearlyModel> listOfFeesCourseYearlyModel, List<FeesCourseYearlyHeadersModel> listOfFeesCourseYearlyHeadersModel) {
        this.listOfFeesCourseYearlyModel = listOfFeesCourseYearlyModel;
        this.listOfFeesCourseYearlyHeadersModel = listOfFeesCourseYearlyHeadersModel;
    }

    public List<FeesCourseYearlyModel> getListOfFeesCourseYearlyModel() {
        return listOfFeesCourseYearlyModel;
    }

    public List<FeesCourseYearlyHeadersModel> getListOfFeesCourseYearlyHeadersModel() {
        return listOfFeesCourseYearlyHeadersModel;
    }
}
