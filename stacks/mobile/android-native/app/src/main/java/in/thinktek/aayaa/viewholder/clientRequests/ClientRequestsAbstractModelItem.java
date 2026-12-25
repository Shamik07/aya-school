package in.thinktek.aayaa.viewholder.clientRequests;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ClientRequestsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int rootLayout;
    private int clientRequestAdapterPosition;

    private int clientSupportId;
    private String clientSupportTitle;
    private String clientSupportDescription;
    private String clientSupportRoom;
    private int clientSupportUnReadMessageNumber;
    private String clientSupportLastMessage;
    private int clientSupportHasImage;
    private String clientSupportImageLink;
    private int clientSupportUrgencyLevel;
    private int clientSupportIsClosed;
    private String dateCreated;
    private String dateClosed;
    private String createdByUserName;
    private String createdByUserSubAccountType;
    private String createdByUserAbb;
    private int createdByUserHasImage;
    private String createdByUserImageLink;
    private int clientSupportIsOnline;
    private String schoolName;
    private String closedByUserName;
    private String closedByUserSubAccountType;
    private String closedByUserAbb;
    private int closedByUserHasImage;
    private String closedByUserImageLink;
    private String clientRequestHeaderType;
    private int schoolId;

    ClientRequestsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ClientRequestsAbstractModelItem) {
            ClientRequestsAbstractModelItem inItem = (ClientRequestsAbstractModelItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public int getClientRequestAdapterPosition() {
        return clientRequestAdapterPosition;
    }

    void setClientRequestAdapterPosition(int clientRequestAdapterPosition) {
        this.clientRequestAdapterPosition = clientRequestAdapterPosition;
    }

    public int getClientSupportId() {
        return clientSupportId;
    }

    public void setClientSupportId(int clientSupportId) {
        this.clientSupportId = clientSupportId;
    }

    public String getClientSupportTitle() {
        return clientSupportTitle;
    }

    public void setClientSupportTitle(String clientSupportTitle) {
        this.clientSupportTitle = clientSupportTitle;
    }

    public String getClientSupportDescription() {
        return clientSupportDescription;
    }

    public void setClientSupportDescription(String clientSupportDescription) {
        this.clientSupportDescription = clientSupportDescription;
    }

    public String getClientSupportRoom() {
        return clientSupportRoom;
    }

    public void setClientSupportRoom(String clientSupportRoom) {
        this.clientSupportRoom = clientSupportRoom;
    }

    public int getClientSupportUnReadMessageNumber() {
        return clientSupportUnReadMessageNumber;
    }

    public void setClientSupportUnReadMessageNumber(int clientSupportUnReadMessageNumber) {
        this.clientSupportUnReadMessageNumber = clientSupportUnReadMessageNumber;
    }

    public String getClientSupportLastMessage() {
        return clientSupportLastMessage;
    }

    public void setClientSupportLastMessage(String clientSupportLastMessage) {
        this.clientSupportLastMessage = clientSupportLastMessage;
    }

    public int getClientSupportHasImage() {
        return clientSupportHasImage;
    }

    public void setClientSupportHasImage(int clientSupportHasImage) {
        this.clientSupportHasImage = clientSupportHasImage;
    }

    public String getClientSupportImageLink() {
        return clientSupportImageLink;
    }

    public void setClientSupportImageLink(String clientSupportImageLink) {
        this.clientSupportImageLink = clientSupportImageLink;
    }

    public int getClientSupportUrgencyLevel() {
        return clientSupportUrgencyLevel;
    }

    public void setClientSupportUrgencyLevel(int clientSupportUrgencyLevel) {
        this.clientSupportUrgencyLevel = clientSupportUrgencyLevel;
    }

    public int getClientSupportIsClosed() {
        return clientSupportIsClosed;
    }

    public void setClientSupportIsClosed(int clientSupportIsClosed) {
        this.clientSupportIsClosed = clientSupportIsClosed;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }

    public String getDateClosed() {
        return dateClosed;
    }

    public void setDateClosed(String dateClosed) {
        this.dateClosed = dateClosed;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public void setCreatedByUserName(String createdByUserName) {
        this.createdByUserName = createdByUserName;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public void setCreatedByUserSubAccountType(String createdByUserSubAccountType) {
        this.createdByUserSubAccountType = createdByUserSubAccountType;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public void setCreatedByUserAbb(String createdByUserAbb) {
        this.createdByUserAbb = createdByUserAbb;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public void setCreatedByUserHasImage(int createdByUserHasImage) {
        this.createdByUserHasImage = createdByUserHasImage;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public void setCreatedByUserImageLink(String createdByUserImageLink) {
        this.createdByUserImageLink = createdByUserImageLink;
    }

    public int getClientSupportIsOnline() {
        return clientSupportIsOnline;
    }

    public void setClientSupportIsOnline(int clientSupportIsOnline) {
        this.clientSupportIsOnline = clientSupportIsOnline;
    }

    public String getSchoolName() {
        return schoolName;
    }

    public void setSchoolName(String schoolName) {
        this.schoolName = schoolName;
    }

    public String getClosedByUserName() {
        return closedByUserName;
    }

    public void setClosedByUserName(String closedByUserName) {
        this.closedByUserName = closedByUserName;
    }

    public String getClosedByUserSubAccountType() {
        return closedByUserSubAccountType;
    }

    public void setClosedByUserSubAccountType(String closedByUserSubAccountType) {
        this.closedByUserSubAccountType = closedByUserSubAccountType;
    }

    public String getClosedByUserAbb() {
        return closedByUserAbb;
    }

    public void setClosedByUserAbb(String closedByUserAbb) {
        this.closedByUserAbb = closedByUserAbb;
    }

    public int getClosedByUserHasImage() {
        return closedByUserHasImage;
    }

    public void setClosedByUserHasImage(int closedByUserHasImage) {
        this.closedByUserHasImage = closedByUserHasImage;
    }

    public String getClosedByUserImageLink() {
        return closedByUserImageLink;
    }

    public void setClosedByUserImageLink(String closedByUserImageLink) {
        this.closedByUserImageLink = closedByUserImageLink;
    }

    String getClientRequestHeaderType() {
        return clientRequestHeaderType;
    }

    public void setClientRequestHeaderType(String clientRequestHeaderType) {
        this.clientRequestHeaderType = clientRequestHeaderType;
    }

    public int getSchoolId() {
        return schoolId;
    }

    public void setSchoolId(int schoolId) {
        this.schoolId = schoolId;
    }
}