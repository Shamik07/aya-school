package in.thinktek.aayaa.model;

/**
 * Created by shamik on 24-10-2016.
 */

import java.io.Serializable;

public class Message implements Serializable {

    private String chatId;
    private String chatMsg;
    private String chatMsgType;
    private String chatUserId;
    private String chatUserName;
    private String chatUserImageLink;
    private String chatUserSubAccountType;
    private String chatMessageCreatedAt;

    public Message() {
    }

    public Message(String chatId, String chatMsg, String chatMsgType, String chatUserId, String chatUserName,
                   String chatUserImageLink, String chatUserSubAccountType, String chatMessageCreatedAt) {
        this.chatId = chatId;
        this.chatMsg = chatMsg;
        this.chatMsgType = chatMsgType;
        this.chatUserId = chatUserId;
        this.chatUserName = chatUserName;
        this.chatUserImageLink = chatUserImageLink;
        this.chatUserSubAccountType = chatUserSubAccountType;
        this.chatMessageCreatedAt = chatMessageCreatedAt;
    }

    public String getChatId() {
        return chatId;
    }

    public void setChatId(String chatId) {
        this.chatId = chatId;
    }

    public String getChatMsg() {
        return chatMsg;
    }

    public void setChatMsg(String chatMsg) {
        this.chatMsg = chatMsg;
    }

    public String getChatMsgType() {
        return chatMsgType;
    }

    public void setChatMsgType(String chatMsgType) {
        this.chatMsgType = chatMsgType;
    }

    public String getChatUserId() {
        return chatUserId;
    }

    public void setChatUserId(String chatUserId) {
        this.chatUserId = chatUserId;
    }

    public String getChatUserName() {
        return chatUserName;
    }

    public void setChatUserName(String chatUserName) {
        this.chatUserName = chatUserName;
    }

    public String getChatUserImageLink() {
        return chatUserImageLink;
    }

    public void setChatUserImageLink(String chatUserImageLink) {
        this.chatUserImageLink = chatUserImageLink;
    }

    public String getChatUserSubAccountType() {
        return chatUserSubAccountType;
    }

    public void setChatUserSubAccountType(String chatUserSubAccountType) {
        this.chatUserSubAccountType = chatUserSubAccountType;
    }

    public String getChatMessageCreatedAt() {
        return chatMessageCreatedAt;
    }

    public void setChatMessageCreatedAt(String chatMessageCreatedAt) {
        this.chatMessageCreatedAt = chatMessageCreatedAt;
    }
}
