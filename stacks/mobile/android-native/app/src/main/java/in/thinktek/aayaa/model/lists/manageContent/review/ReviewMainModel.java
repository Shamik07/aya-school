package in.thinktek.aayaa.model.lists.manageContent.review;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ReviewMainModel {
    @SerializedName("1")
    private final List<ReviewMainSubjectListModel> listOfReviewMainSubjectListModel;
    @SerializedName("2")
    private final ReviewMainFavoritesModel reviewMainFavoritesModel;

    public ReviewMainModel(List<ReviewMainSubjectListModel> listOfReviewMainSubjectListModel, ReviewMainFavoritesModel reviewMainFavoritesModel) {
        this.listOfReviewMainSubjectListModel = listOfReviewMainSubjectListModel;
        this.reviewMainFavoritesModel = reviewMainFavoritesModel;
    }

    public List<ReviewMainSubjectListModel> getListOfReviewMainSubjectListModel() {
        return listOfReviewMainSubjectListModel;
    }

    public ReviewMainFavoritesModel getReviewMainFavoritesModel() {
        return reviewMainFavoritesModel;
    }
}
