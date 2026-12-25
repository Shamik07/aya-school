package in.thinktek.aayaa.model.lists.social.chat;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by shamik on 20-07-2016.
 */

public class ChatListObjectModel {
    @SerializedName("1")
    private final List<ChatListModel> listOfChatListFixedModel;
    @SerializedName("2")
    private final List<ChatListModel> listOfChatListYourModel;

    public ChatListObjectModel(List<ChatListModel> listOfChatListFixedModel, List<ChatListModel> listOfChatListYourModel) {
        this.listOfChatListFixedModel = listOfChatListFixedModel;
        this.listOfChatListYourModel = listOfChatListYourModel;
    }

    public List<ChatListModel> getListOfChatListFixedModel() {
        return listOfChatListFixedModel;
    }

    public List<ChatListModel> getListOfChatListYourModel() {
        return listOfChatListYourModel;
    }
}
