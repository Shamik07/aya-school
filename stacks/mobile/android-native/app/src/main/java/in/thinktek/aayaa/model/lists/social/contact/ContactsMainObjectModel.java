package in.thinktek.aayaa.model.lists.social.contact;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class ContactsMainObjectModel {
    @SerializedName("my_contacts")
    private final ContactsObjectModel contactsObjectModel;
    @SerializedName("error_message")
    private final String errorMessage;
    @SerializedName("error")
    private final boolean error;

    public ContactsMainObjectModel(ContactsObjectModel contactsObjectModel, String errorMessage, boolean error) {
        this.contactsObjectModel = contactsObjectModel;
        this.errorMessage = errorMessage;
        this.error = error;
    }

    public ContactsObjectModel getContactsObjectModel() {
        return contactsObjectModel;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public boolean isError() {
        return error;
    }
}
