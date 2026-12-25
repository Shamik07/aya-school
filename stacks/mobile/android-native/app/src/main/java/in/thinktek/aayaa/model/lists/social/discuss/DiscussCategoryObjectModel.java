package in.thinktek.aayaa.model.lists.social.discuss;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class DiscussCategoryObjectModel {
    @SerializedName("1")
    private final List<DiscussCategoryModel> listOfGeneralDiscussCategoryModel;
    @SerializedName("2")
    private final List<DiscussCategoryModel> listOfCategoriesDiscussCategoryModel;

    public DiscussCategoryObjectModel(List<DiscussCategoryModel> listOfGeneralDiscussCategoryModel, List<DiscussCategoryModel> listOfCategoriesDiscussCategoryModel) {
        this.listOfGeneralDiscussCategoryModel = listOfGeneralDiscussCategoryModel;
        this.listOfCategoriesDiscussCategoryModel = listOfCategoriesDiscussCategoryModel;
    }

    public List<DiscussCategoryModel> getListOfGeneralDiscussCategoryModel() {
        return listOfGeneralDiscussCategoryModel;
    }

    public List<DiscussCategoryModel> getListOfCategoriesDiscussCategoryModel() {
        return listOfCategoriesDiscussCategoryModel;
    }
}
