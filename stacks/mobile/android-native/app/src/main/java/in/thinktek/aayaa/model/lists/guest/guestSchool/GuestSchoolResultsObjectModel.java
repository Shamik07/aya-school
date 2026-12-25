package in.thinktek.aayaa.model.lists.guest.guestSchool;

import com.google.gson.annotations.SerializedName;

import java.util.List;

import in.thinktek.aayaa.model.lists.examSection.ExamSectionMainExamResultsModel;
import in.thinktek.aayaa.model.lists.examSection.ExamSectionResultsModel;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolResultsObjectModel {
    @SerializedName("1")
    private final List<ExamSectionMainExamResultsModel> listOfExamSectionMainExamResultsModel;
    @SerializedName("2")
    private final List<ExamSectionResultsModel> listOfExamSectionResultsModel;

    public GuestSchoolResultsObjectModel(List<ExamSectionMainExamResultsModel> listOfExamSectionMainExamResultsModel,
                                         List<ExamSectionResultsModel> listOfExamSectionResultsModel) {
        this.listOfExamSectionMainExamResultsModel = listOfExamSectionMainExamResultsModel;
        this.listOfExamSectionResultsModel = listOfExamSectionResultsModel;
    }

    public List<ExamSectionMainExamResultsModel> getListOfExamSectionMainExamResultsModel() {
        return listOfExamSectionMainExamResultsModel;
    }

    public List<ExamSectionResultsModel> getListOfExamSectionResultsModel() {
        return listOfExamSectionResultsModel;
    }
}
