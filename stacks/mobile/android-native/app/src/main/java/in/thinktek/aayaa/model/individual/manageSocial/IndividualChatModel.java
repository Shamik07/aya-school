package in.thinktek.aayaa.model.individual.manageSocial;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualChatModel {
    @SerializedName("1")
    private final String chatTitle;
    @SerializedName("2")
    private final int isCreator;
    @SerializedName("3")
    private final int isAdmin;
    @SerializedName("4")
    private final String chatImageLink;
    @SerializedName("5")
    private final String description;
    @SerializedName("6")
    private final int isDeleted;
    @SerializedName("7")
    private final String createdByAdminName;
    @SerializedName("8")
    private final int createdByAdminHasImage;
    @SerializedName("9")
    private final String createdByAdminImageLink;
    @SerializedName("a")
    private final String createdByAdminAbb;
    @SerializedName("b")
    private final String createdByUserSubAccountType;

    @SerializedName("c")
    private final String dateCreated;
    @SerializedName("d")
    private final String dateCreatedTag;
    @SerializedName("e")
    private final int chatIsActive;

    public IndividualChatModel(String chatTitle, int isCreator, int isAdmin,
                               String chatImageLink, String description,
                               int isDeleted, String createdByAdminName,
                               int createdByAdminHasImage, String createdByAdminImageLink,
                               String createdByAdminAbb, String createdByUserSubAccountType,
                               String dateCreated, String dateCreatedTag,
                               int chatIsActive) {
        this.chatTitle = chatTitle;
        this.isCreator = isCreator;
        this.isAdmin = isAdmin;
        this.chatImageLink = chatImageLink;
        this.description = description;
        this.isDeleted = isDeleted;
        this.createdByAdminName = createdByAdminName;
        this.createdByAdminHasImage = createdByAdminHasImage;
        this.createdByAdminImageLink = createdByAdminImageLink;
        this.createdByAdminAbb = createdByAdminAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateCreatedTag = dateCreatedTag;
        this.chatIsActive = chatIsActive;
    }

    public String getChatTitle() {
        return chatTitle;
    }

    public int getIsCreator() {
        return isCreator;
    }

    public int getIsAdmin() {
        return isAdmin;
    }

    public String getChatImageLink() {
        return chatImageLink;
    }

    public String getDescription() {
        return description;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public String getCreatedByAdminName() {
        return createdByAdminName;
    }

    public int getCreatedByAdminHasImage() {
        return createdByAdminHasImage;
    }

    public String getCreatedByAdminImageLink() {
        return createdByAdminImageLink;
    }

    public String getCreatedByAdminAbb() {
        return createdByAdminAbb;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getDateCreatedTag() {
        return dateCreatedTag;
    }

    public int getChatIsActive() {
        return chatIsActive;
    }
}
