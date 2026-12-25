package in.thinktek.aayaa.model.lists.home.teacherClass;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ClassObjectModel {
    @SerializedName("1")
    private final List<ClassBirthdayListModel> listOfClassBirthdayListModel;
    @SerializedName("2")
    private final List<ClassRequestModel> listOfClassRequestUnreadModel;
    @SerializedName("3")
    private final List<ClassRequestModel> listOfClassRequestReadModel;
    @SerializedName("4")
    private final List<ClassRequestModel> listOfClassUnreadLeaveApplicationModel;
    @SerializedName("5")
    private final List<ClassRequestModel> listOfClassReadLeaveApplicationModel;

    public ClassObjectModel(List<ClassBirthdayListModel> listOfClassBirthdayListModel,
                            List<ClassRequestModel> listOfClassRequestUnreadModel,
                            List<ClassRequestModel> listOfClassRequestReadModel,
                            List<ClassRequestModel> listOfClassUnreadLeaveApplicationModel,
                            List<ClassRequestModel> listOfClassReadLeaveApplicationModel) {
        this.listOfClassBirthdayListModel = listOfClassBirthdayListModel;
        this.listOfClassRequestUnreadModel = listOfClassRequestUnreadModel;
        this.listOfClassRequestReadModel = listOfClassRequestReadModel;
        this.listOfClassUnreadLeaveApplicationModel = listOfClassUnreadLeaveApplicationModel;
        this.listOfClassReadLeaveApplicationModel = listOfClassReadLeaveApplicationModel;
    }

    public List<ClassBirthdayListModel> getListOfClassBirthdayListModel() {
        return listOfClassBirthdayListModel;
    }

    public List<ClassRequestModel> getListOfClassRequestUnreadModel() {
        return listOfClassRequestUnreadModel;
    }

    public List<ClassRequestModel> getListOfClassRequestReadModel() {
        return listOfClassRequestReadModel;
    }

    public List<ClassRequestModel> getListOfClassUnreadLeaveApplicationModel() {
        return listOfClassUnreadLeaveApplicationModel;
    }

    public List<ClassRequestModel> getListOfClassReadLeaveApplicationModel() {
        return listOfClassReadLeaveApplicationModel;
    }
}
