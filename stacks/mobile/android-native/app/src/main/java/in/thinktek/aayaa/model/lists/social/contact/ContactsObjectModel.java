package in.thinktek.aayaa.model.lists.social.contact;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ContactsObjectModel {
    @SerializedName("1")
    private final List<ContactsUserModel> listOfContactsUserModel;
    @SerializedName("2")
    private final List<ContactsUserModel> listOfContactsOtherModel;
    @SerializedName("3")
    private final List<ContactsRequestsModel> listOfContactsRequestsModel;

    public ContactsObjectModel(List<ContactsUserModel> listOfContactsUserModel,
                               List<ContactsUserModel> listOfContactsOtherModel,
                               List<ContactsRequestsModel> listOfContactsRequestsModel) {
        this.listOfContactsUserModel = listOfContactsUserModel;
        this.listOfContactsOtherModel = listOfContactsOtherModel;
        this.listOfContactsRequestsModel = listOfContactsRequestsModel;
    }

    public List<ContactsUserModel> getListOfContactsUserModel() {
        return listOfContactsUserModel;
    }

    public List<ContactsUserModel> getListOfContactsOtherModel() {
        return listOfContactsOtherModel;
    }

    public List<ContactsRequestsModel> getListOfContactsRequestsModel() {
        return listOfContactsRequestsModel;
    }
}
