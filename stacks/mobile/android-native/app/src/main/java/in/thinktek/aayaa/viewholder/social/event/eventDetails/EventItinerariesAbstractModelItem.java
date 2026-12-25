package in.thinktek.aayaa.viewholder.social.event.eventDetails;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class EventItinerariesAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int rootLayout;
    private String headerType;

    private int eventItineraryId;
    private String eventItineraryTitle;
    private String eventItineraryDescription;
    private String eventItineraryStartDate;
    private String eventItineraryEndDate;
    private String eventItineraryFrom;
    private String eventItineraryTo;
    private int eventItineraryHasEntryFee;
    private String eventItineraryEntryFee;
    private int eventItineraryHasImage;
    private String eventItineraryImageLink;
    private int differenceInMilliSeconds;
    private int eventItineraryState;
    private String dateCreated;
    private int iterator;
    private String userName;
    private int userHasImage;
    private String userImageLink;
    private String userAbb;
    private int createdByUserPrimeId;
    private int createdByUserAccountId;
    private String createdByUserSubAccountType;
    private int eventItineraryCanEdit;

    private int eventId;
    private int eventHasImage;
    private String eventAbb;
    private String eventTitle;
    private String eventImageLink;
    private int isAdmin;

    EventItinerariesAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof EventItinerariesAbstractModelItem) {
            EventItinerariesAbstractModelItem inItem = (EventItinerariesAbstractModelItem) inObject;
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

    public String getHeaderType() {
        return headerType;
    }

    public void setHeaderType(String headerType) {
        this.headerType = headerType;
    }

    public int getEventItineraryId() {
        return eventItineraryId;
    }

    public void setEventItineraryId(int eventItineraryId) {
        this.eventItineraryId = eventItineraryId;
    }

    public String getEventItineraryTitle() {
        return eventItineraryTitle;
    }

    public void setEventItineraryTitle(String eventItineraryTitle) {
        this.eventItineraryTitle = eventItineraryTitle;
    }

    public String getEventItineraryDescription() {
        return eventItineraryDescription;
    }

    public void setEventItineraryDescription(String eventItineraryDescription) {
        this.eventItineraryDescription = eventItineraryDescription;
    }

    public String getEventItineraryStartDate() {
        return eventItineraryStartDate;
    }

    public void setEventItineraryStartDate(String eventItineraryStartDate) {
        this.eventItineraryStartDate = eventItineraryStartDate;
    }

    public String getEventItineraryEndDate() {
        return eventItineraryEndDate;
    }

    public void setEventItineraryEndDate(String eventItineraryEndDate) {
        this.eventItineraryEndDate = eventItineraryEndDate;
    }

    public String getEventItineraryFrom() {
        return eventItineraryFrom;
    }

    public void setEventItineraryFrom(String eventItineraryFrom) {
        this.eventItineraryFrom = eventItineraryFrom;
    }

    public String getEventItineraryTo() {
        return eventItineraryTo;
    }

    public void setEventItineraryTo(String eventItineraryTo) {
        this.eventItineraryTo = eventItineraryTo;
    }

    public int getEventItineraryHasEntryFee() {
        return eventItineraryHasEntryFee;
    }

    public void setEventItineraryHasEntryFee(int eventItineraryHasEntryFee) {
        this.eventItineraryHasEntryFee = eventItineraryHasEntryFee;
    }

    public String getEventItineraryEntryFee() {
        return eventItineraryEntryFee;
    }

    public void setEventItineraryEntryFee(String eventItineraryEntryFee) {
        this.eventItineraryEntryFee = eventItineraryEntryFee;
    }

    public int getEventItineraryHasImage() {
        return eventItineraryHasImage;
    }

    public void setEventItineraryHasImage(int eventItineraryHasImage) {
        this.eventItineraryHasImage = eventItineraryHasImage;
    }

    public String getEventItineraryImageLink() {
        return eventItineraryImageLink;
    }

    public void setEventItineraryImageLink(String eventItineraryImageLink) {
        this.eventItineraryImageLink = eventItineraryImageLink;
    }

    public int getDifferenceInMilliSeconds() {
        return differenceInMilliSeconds;
    }

    public void setDifferenceInMilliSeconds(int differenceInMilliSeconds) {
        this.differenceInMilliSeconds = differenceInMilliSeconds;
    }

    public int getEventItineraryState() {
        return eventItineraryState;
    }

    public void setEventItineraryState(int eventItineraryState) {
        this.eventItineraryState = eventItineraryState;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }

    public int getIterator() {
        return iterator;
    }

    public void setIterator(int iterator) {
        this.iterator = iterator;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public int getUserHasImage() {
        return userHasImage;
    }

    public void setUserHasImage(int userHasImage) {
        this.userHasImage = userHasImage;
    }

    public String getUserImageLink() {
        return userImageLink;
    }

    public void setUserImageLink(String userImageLink) {
        this.userImageLink = userImageLink;
    }

    public String getUserAbb() {
        return userAbb;
    }

    public void setUserAbb(String userAbb) {
        this.userAbb = userAbb;
    }

    public int getCreatedByUserPrimeId() {
        return createdByUserPrimeId;
    }

    public void setCreatedByUserPrimeId(int createdByUserPrimeId) {
        this.createdByUserPrimeId = createdByUserPrimeId;
    }

    public int getCreatedByUserAccountId() {
        return createdByUserAccountId;
    }

    public void setCreatedByUserAccountId(int createdByUserAccountId) {
        this.createdByUserAccountId = createdByUserAccountId;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public void setCreatedByUserSubAccountType(String createdByUserSubAccountType) {
        this.createdByUserSubAccountType = createdByUserSubAccountType;
    }

    public int getEventItineraryCanEdit() {
        return eventItineraryCanEdit;
    }

    public void setEventItineraryCanEdit(int eventItineraryCanEdit) {
        this.eventItineraryCanEdit = eventItineraryCanEdit;
    }

    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public int getEventHasImage() {
        return eventHasImage;
    }

    public void setEventHasImage(int eventHasImage) {
        this.eventHasImage = eventHasImage;
    }

    public String getEventAbb() {
        return eventAbb;
    }

    public void setEventAbb(String eventAbb) {
        this.eventAbb = eventAbb;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public void setEventTitle(String eventTitle) {
        this.eventTitle = eventTitle;
    }

    public String getEventImageLink() {
        return eventImageLink;
    }

    public void setEventImageLink(String eventImageLink) {
        this.eventImageLink = eventImageLink;
    }

    public int getIsAdmin() {
        return isAdmin;
    }

    public void setIsAdmin(int isAdmin) {
        this.isAdmin = isAdmin;
    }
}