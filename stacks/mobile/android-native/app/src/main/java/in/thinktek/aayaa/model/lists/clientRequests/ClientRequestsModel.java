package in.thinktek.aayaa.model.lists.clientRequests;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ClientRequestsModel {
    @SerializedName("1")
    private final int clientSupportId;

    @SerializedName("2")
    private final String clientSupportTitle;
    @SerializedName("3")
    private final String clientSupportDescription;
    @SerializedName("4")
    private final String clientSupportRoom;
    @SerializedName("5")
    private final int clientSupportUnReadMessageNumber;
    @SerializedName("6")
    private final String clientSupportLastMessage;
    @SerializedName("7")
    private final int clientSupportHasImage;
    @SerializedName("8")
    private final String clientSupportImageLink;
    @SerializedName("9")
    private final int clientSupportUrgencyLevel;
    @SerializedName("a")
    private final int clientSupportIsClosed;
    @SerializedName("b")
    private final String dateCreated;
    @SerializedName("c")
    private final String dateClosed;

    @SerializedName("d")
    private final String createdByUserName;
    @SerializedName("e")
    private final String createdByUserSubAccountType;
    @SerializedName("f")
    private final String createdByUserAbb;
    @SerializedName("g")
    private final int createdByUserHasImage;
    @SerializedName("h")
    private final String createdByUserImageLink;

    @SerializedName("i")
    private final int clientSupportIsOnline;
    @SerializedName("j")
    private final String schoolName;

    @SerializedName("k")
    private final String closedByUserName;
    @SerializedName("l")
    private final String closedByUserSubAccountType;
    @SerializedName("m")
    private final String closedByUserAbb;
    @SerializedName("n")
    private final int closedByUserHasImage;
    @SerializedName("o")
    private final String closedByUserImageLink;

    @SerializedName("z")
    private final int clientSupportSchoolId;

    public ClientRequestsModel(int clientSupportId, String clientSupportTitle, String clientSupportDescription,
                               String clientSupportRoom, int clientSupportUnReadMessageNumber, String clientSupportLastMessage,
                               int clientSupportHasImage, String clientSupportImageLink, int clientSupportUrgencyLevel,
                               int clientSupportIsClosed, String dateCreated, String dateClosed, String createdByUserName,
                               String createdByUserSubAccountType, String createdByUserAbb, int createdByUserHasImage,
                               String createdByUserImageLink, int clientSupportIsOnline, String schoolName, String closedByUserName,
                               String closedByUserSubAccountType, String closedByUserAbb, int closedByUserHasImage,
                               String closedByUserImageLink,int clientSupportSchoolId) {

        this.clientSupportId = clientSupportId;
        this.clientSupportTitle = clientSupportTitle;
        this.clientSupportDescription = clientSupportDescription;
        this.clientSupportRoom = clientSupportRoom;
        this.clientSupportUnReadMessageNumber = clientSupportUnReadMessageNumber;
        this.clientSupportLastMessage = clientSupportLastMessage;
        this.clientSupportHasImage = clientSupportHasImage;
        this.clientSupportImageLink = clientSupportImageLink;
        this.clientSupportUrgencyLevel = clientSupportUrgencyLevel;
        this.clientSupportIsClosed = clientSupportIsClosed;
        this.dateCreated = dateCreated;
        this.dateClosed = dateClosed;
        this.createdByUserName = createdByUserName;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.clientSupportIsOnline = clientSupportIsOnline;
        this.schoolName = schoolName;
        this.closedByUserName = closedByUserName;
        this.closedByUserSubAccountType = closedByUserSubAccountType;
        this.closedByUserAbb = closedByUserAbb;
        this.closedByUserHasImage = closedByUserHasImage;
        this.closedByUserImageLink = closedByUserImageLink;
        this.clientSupportSchoolId = clientSupportSchoolId;
    }

    public int getClientSupportId() {
        return clientSupportId;
    }

    public String getClientSupportTitle() {
        return clientSupportTitle;
    }

    public String getClientSupportDescription() {
        return clientSupportDescription;
    }

    public String getClientSupportRoom() {
        return clientSupportRoom;
    }

    public int getClientSupportUnReadMessageNumber() {
        return clientSupportUnReadMessageNumber;
    }

    public String getClientSupportLastMessage() {
        return clientSupportLastMessage;
    }

    public int getClientSupportHasImage() {
        return clientSupportHasImage;
    }

    public String getClientSupportImageLink() {
        return clientSupportImageLink;
    }

    public int getClientSupportUrgencyLevel() {
        return clientSupportUrgencyLevel;
    }

    public int getClientSupportIsClosed() {
        return clientSupportIsClosed;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getDateClosed() {
        return dateClosed;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public int getClientSupportIsOnline() {
        return clientSupportIsOnline;
    }

    public String getSchoolName() {
        return schoolName;
    }

    public String getClosedByUserName() {
        return closedByUserName;
    }

    public String getClosedByUserSubAccountType() {
        return closedByUserSubAccountType;
    }

    public String getClosedByUserAbb() {
        return closedByUserAbb;
    }

    public int getClosedByUserHasImage() {
        return closedByUserHasImage;
    }

    public String getClosedByUserImageLink() {
        return closedByUserImageLink;
    }

    public int getClientSupportSchoolId() {
        return clientSupportSchoolId;
    }
}
