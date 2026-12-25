package in.thinktek.aayaa.model.lists.social.club;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class ClubChatsModel {
    @SerializedName("1")
    private final int clubMemberId;
    @SerializedName("2")
    private final String message;
    @SerializedName("3")
    private final String messageType;
    @SerializedName("4")
    private final int isCreator;
    @SerializedName("5")
    private final String dateCreated;
    @SerializedName("6")
    private final String userName;
    @SerializedName("7")
    private final String userImageLink;
    @SerializedName("8")
    private final int isAdmin;
    @SerializedName("9")
    private final int createdByUserPrimeId;
    @SerializedName("a")
    private final int createdByUserAccountId;
    @SerializedName("b")
    private final String createdByUserSubAccountType;

    public ClubChatsModel(int clubMemberId, String message, String messageType,
                          int isCreator, String dateCreated, String userName,
                          String userImageLink, int isAdmin, int createdByUserPrimeId,
                          int createdByUserAccountId, String createdByUserSubAccountType) {
        this.clubMemberId = clubMemberId;
        this.message = message;
        this.messageType = messageType;
        this.isCreator = isCreator;
        this.dateCreated = dateCreated;
        this.userName = userName;
        this.userImageLink = userImageLink;
        this.isAdmin = isAdmin;
        this.createdByUserPrimeId = createdByUserPrimeId;
        this.createdByUserAccountId = createdByUserAccountId;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
    }

    public int getClubMemberId() {
        return clubMemberId;
    }

    public String getMessage() {
        return message;
    }

    public String getMessageType() {
        return messageType;
    }

    public int getIsCreator() {
        return isCreator;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getUserName() {
        return userName;
    }

    public String getUserImageLink() {
        return userImageLink;
    }

    public int getIsAdmin() {
        return isAdmin;
    }

    public int getCreatedByUserPrimeId() {
        return createdByUserPrimeId;
    }

    public int getCreatedByUserAccountId() {
        return createdByUserAccountId;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }
}
