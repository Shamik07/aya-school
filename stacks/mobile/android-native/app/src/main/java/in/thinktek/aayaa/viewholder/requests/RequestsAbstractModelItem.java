package in.thinktek.aayaa.viewholder.requests;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class RequestsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int rootLayout;
    private int adapterPosition;
    private int requestId;
    private String requestTitle;
    private String requestDescription;
    private int isApproved;
    private int isReplied;
    private int isOnline;
    private String replyUserName;
    private int replyUserHasImage;
    private String replyUserImageLink;
    private String replyUserAbb;
    private String replyUserSubAccountType;

    private String replyTitle;
    private String dateReplied;
    private String createdByUserName;
    private int createdByUserHasImage;
    private String createdByUserAbb;
    private String createdByUserImageLink;
    private String createdByUserSubAccountType;
    private String dateCreated;

    private int isLeaveApplication;
    private String leaveFromDate;
    private String leaveToDate;
    private String leaveNumberOfDays;

    private String headerTitle;
    private String requestType;

    private int isCreator;

    RequestsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof RequestsAbstractModelItem) {
            RequestsAbstractModelItem inItem = (RequestsAbstractModelItem) inObject;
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

    public int getAdapterPosition() {
        return adapterPosition;
    }

    public void setAdapterPosition(int adapterPosition) {
        this.adapterPosition = adapterPosition;
    }

    public int getRequestId() {
        return requestId;
    }

    public void setRequestId(int requestId) {
        this.requestId = requestId;
    }

    public String getRequestTitle() {
        return requestTitle;
    }

    public void setRequestTitle(String requestTitle) {
        this.requestTitle = requestTitle;
    }

    public String getRequestDescription() {
        return requestDescription;
    }

    public void setRequestDescription(String requestDescription) {
        this.requestDescription = requestDescription;
    }

    public int getIsApproved() {
        return isApproved;
    }

    public void setIsApproved(int isApproved) {
        this.isApproved = isApproved;
    }

    public int getIsReplied() {
        return isReplied;
    }

    public void setIsReplied(int isReplied) {
        this.isReplied = isReplied;
    }

    public int getIsOnline() {
        return isOnline;
    }

    public void setIsOnline(int isOnline) {
        this.isOnline = isOnline;
    }

    public String getReplyUserName() {
        return replyUserName;
    }

    public void setReplyUserName(String replyUserName) {
        this.replyUserName = replyUserName;
    }

    public int getReplyUserHasImage() {
        return replyUserHasImage;
    }

    public void setReplyUserHasImage(int replyUserHasImage) {
        this.replyUserHasImage = replyUserHasImage;
    }

    public String getReplyUserImageLink() {
        return replyUserImageLink;
    }

    public void setReplyUserImageLink(String replyUserImageLink) {
        this.replyUserImageLink = replyUserImageLink;
    }

    public String getReplyUserAbb() {
        return replyUserAbb;
    }

    public void setReplyUserAbb(String replyUserAbb) {
        this.replyUserAbb = replyUserAbb;
    }

    public String getReplyUserSubAccountType() {
        return replyUserSubAccountType;
    }

    public void setReplyUserSubAccountType(String replyUserSubAccountType) {
        this.replyUserSubAccountType = replyUserSubAccountType;
    }

    public String getReplyTitle() {
        return replyTitle;
    }

    public void setReplyTitle(String replyTitle) {
        this.replyTitle = replyTitle;
    }

    public String getDateReplied() {
        return dateReplied;
    }

    public void setDateReplied(String dateReplied) {
        this.dateReplied = dateReplied;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public void setCreatedByUserName(String createdByUserName) {
        this.createdByUserName = createdByUserName;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public void setCreatedByUserHasImage(int createdByUserHasImage) {
        this.createdByUserHasImage = createdByUserHasImage;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public void setCreatedByUserAbb(String createdByUserAbb) {
        this.createdByUserAbb = createdByUserAbb;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public void setCreatedByUserImageLink(String createdByUserImageLink) {
        this.createdByUserImageLink = createdByUserImageLink;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public void setCreatedByUserSubAccountType(String createdByUserSubAccountType) {
        this.createdByUserSubAccountType = createdByUserSubAccountType;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }

    public int getIsLeaveApplication() {
        return isLeaveApplication;
    }

    public void setIsLeaveApplication(int isLeaveApplication) {
        this.isLeaveApplication = isLeaveApplication;
    }

    public String getLeaveFromDate() {
        return leaveFromDate;
    }

    public void setLeaveFromDate(String leaveFromDate) {
        this.leaveFromDate = leaveFromDate;
    }

    public String getLeaveToDate() {
        return leaveToDate;
    }

    public void setLeaveToDate(String leaveToDate) {
        this.leaveToDate = leaveToDate;
    }

    public String getLeaveNumberOfDays() {
        return leaveNumberOfDays;
    }

    public void setLeaveNumberOfDays(String leaveNumberOfDays) {
        this.leaveNumberOfDays = leaveNumberOfDays;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }

    public String getRequestType() {
        return requestType;
    }

    public void setRequestType(String requestType) {
        this.requestType = requestType;
    }

    public int getIsCreator() {
        return isCreator;
    }

    public void setIsCreator(int isCreator) {
        this.isCreator = isCreator;
    }
}