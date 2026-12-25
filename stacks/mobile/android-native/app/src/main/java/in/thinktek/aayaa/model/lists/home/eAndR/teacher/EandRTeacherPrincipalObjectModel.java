package in.thinktek.aayaa.model.lists.home.eAndR.teacher;

import com.google.gson.annotations.SerializedName;

import java.util.List;

import in.thinktek.aayaa.model.lists.examSection.ExamSectionExamsModel;
import in.thinktek.aayaa.model.lists.examSection.ExamSectionMainExamResultsModel;
import in.thinktek.aayaa.model.lists.examSection.ExamSectionMainExamsModel;
import in.thinktek.aayaa.model.lists.examSection.ExamSectionResultsModel;

/**
 * Created by shamik on 20-07-2016.
 */

public class EandRTeacherPrincipalObjectModel {
    @SerializedName("1")
    private final List<ExamSectionMainExamsModel> listOfExamSectionMainExamsModel;
    @SerializedName("2")
    private final List<ExamSectionExamsModel> listOfExamSectionExamsModel;
    @SerializedName("3")
    private final List<ExamSectionMainExamResultsModel> listOfExamSectionMainExamResultsModel;
    @SerializedName("4")
    private final List<ExamSectionResultsModel> listOfExamSectionResultsModel;

    public EandRTeacherPrincipalObjectModel(List<ExamSectionMainExamsModel> listOfExamSectionMainExamsModel,
                                            List<ExamSectionExamsModel> listOfExamSectionExamsModel,
                                            List<ExamSectionMainExamResultsModel> listOfExamSectionMainExamResultsModel,
                                            List<ExamSectionResultsModel> listOfExamSectionResultsModel) {
        this.listOfExamSectionMainExamsModel = listOfExamSectionMainExamsModel;
        this.listOfExamSectionExamsModel = listOfExamSectionExamsModel;
        this.listOfExamSectionMainExamResultsModel = listOfExamSectionMainExamResultsModel;
        this.listOfExamSectionResultsModel = listOfExamSectionResultsModel;
    }

    public List<ExamSectionMainExamsModel> getListOfExamSectionMainExamsModel() {
        return listOfExamSectionMainExamsModel;
    }

    public List<ExamSectionExamsModel> getListOfExamSectionExamsModel() {
        return listOfExamSectionExamsModel;
    }

    public List<ExamSectionMainExamResultsModel> getListOfExamSectionMainExamResultsModel() {
        return listOfExamSectionMainExamResultsModel;
    }

    public List<ExamSectionResultsModel> getListOfExamSectionResultsModel() {
        return listOfExamSectionResultsModel;
    }
}
