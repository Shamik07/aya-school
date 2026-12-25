package in.thinktek.aayaa.model.lists.home.eAndR.student;

import com.google.gson.annotations.SerializedName;

import java.util.List;

import in.thinktek.aayaa.model.ResultsExamStudentModel;
import in.thinktek.aayaa.model.lists.examSection.student.ExamMainStudentModel;
import in.thinktek.aayaa.model.lists.examSection.student.ExamStudentModel;

/**
 * Created by shamik on 20-07-2016.
 */

public class EandRStudentObjectModel {
    @SerializedName("1")
    private final List<ExamMainStudentModel> listOfUpcomingExamMainStudentModel;
    @SerializedName("2")
    private final List<ExamStudentModel> listOfUpcomingExamStudentModel;
    @SerializedName("3")
    private final List<ResultsExamStudentModel> listOfRecentResultsMainExamStudentModelList;
    @SerializedName("4")
    private final List<ResultsExamStudentModel> listOfRecentResultsExamStudentModelList;

    public EandRStudentObjectModel(List<ExamMainStudentModel> listOfUpcomingExamMainStudentModel,
                                   List<ExamStudentModel> listOfUpcomingExamStudentModel,
                                   List<ResultsExamStudentModel> listOfRecentResultsMainExamStudentModelList,
                                   List<ResultsExamStudentModel> listOfRecentResultsExamStudentModelList) {
        this.listOfUpcomingExamMainStudentModel = listOfUpcomingExamMainStudentModel;
        this.listOfUpcomingExamStudentModel = listOfUpcomingExamStudentModel;
        this.listOfRecentResultsMainExamStudentModelList = listOfRecentResultsMainExamStudentModelList;
        this.listOfRecentResultsExamStudentModelList = listOfRecentResultsExamStudentModelList;
    }

    public List<ExamMainStudentModel> getListOfUpcomingExamMainStudentModel() {
        return listOfUpcomingExamMainStudentModel;
    }

    public List<ExamStudentModel> getListOfUpcomingExamStudentModel() {
        return listOfUpcomingExamStudentModel;
    }

    public List<ResultsExamStudentModel> getListOfRecentResultsMainExamStudentModelList() {
        return listOfRecentResultsMainExamStudentModelList;
    }

    public List<ResultsExamStudentModel> getListOfRecentResultsExamStudentModelList() {
        return listOfRecentResultsExamStudentModelList;
    }
}
