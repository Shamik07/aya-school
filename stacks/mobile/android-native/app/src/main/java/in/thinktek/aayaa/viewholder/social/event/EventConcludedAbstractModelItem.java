package in.thinktek.aayaa.viewholder.social.event;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.model.lists.social.event.EventUserModel;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class EventConcludedAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int eventConcludedRootLayout;
    private String eventConcludedHeaderType;
    private int eventId;
    private String eventTitle;
    private String eventTitleImageLink;
    private String eventFrom;
    private String eventTo;
    private int eventIsOpenToPublic;
    private String eventFee;
    private int eventNumberOfItineraries;
    private String eventLocation;
    private String eventDescription;
    private int eventHadRsvp;
    private int eventNumberOfAttendees;
    private String eventAbb;
    private int eventHasImage;
    private String eventImageLink;
    private int eventIsEventCoordinator;
    private int eventStartTimeMilliseconds;
    private int isClubEvent;
    private int eventHasTitleImage;
    private String eventTitleAbb;
    private String eventShortDescription;
    private int eventIsLive;
    private int eventIsExpired;
    private String eventTimeStamp;
    private int eventCreatorId;
    private String eventCreatorName;
    private String distance;
    private int isOfIndividualSchool;
    private int isAdmin;
    private EventUserModel eventUserModel;

    EventConcludedAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof EventConcludedAbstractModelItem) {
            EventConcludedAbstractModelItem inItem = (EventConcludedAbstractModelItem) inObject;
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

    int getEventConcludedRootLayout() {
        return eventConcludedRootLayout;
    }

    public void setEventConcludedRootLayout(int eventConcludedRootLayout) {
        this.eventConcludedRootLayout = eventConcludedRootLayout;
    }

    String getEventConcludedHeaderType() {
        return eventConcludedHeaderType;
    }

    public void setEventConcludedHeaderType(String eventConcludedHeaderType) {
        this.eventConcludedHeaderType = eventConcludedHeaderType;
    }

    public int getEventId() {
        return eventId;
    }

    public void setEventId(int eventId) {
        this.eventId = eventId;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public void setEventTitle(String eventTitle) {
        this.eventTitle = eventTitle;
    }

    public String getEventTitleImageLink() {
        return eventTitleImageLink;
    }

    public void setEventTitleImageLink(String eventTitleImageLink) {
        this.eventTitleImageLink = eventTitleImageLink;
    }

    public String getEventFrom() {
        return eventFrom;
    }

    public void setEventFrom(String eventFrom) {
        this.eventFrom = eventFrom;
    }

    public String getEventTo() {
        return eventTo;
    }

    public void setEventTo(String eventTo) {
        this.eventTo = eventTo;
    }

    public int getEventIsOpenToPublic() {
        return eventIsOpenToPublic;
    }

    public void setEventIsOpenToPublic(int eventIsOpenToPublic) {
        this.eventIsOpenToPublic = eventIsOpenToPublic;
    }

    public String getEventFee() {
        return eventFee;
    }

    public void setEventFee(String eventFee) {
        this.eventFee = eventFee;
    }

    public int getEventNumberOfItineraries() {
        return eventNumberOfItineraries;
    }

    public void setEventNumberOfItineraries(int eventNumberOfItineraries) {
        this.eventNumberOfItineraries = eventNumberOfItineraries;
    }

    public String getEventLocation() {
        return eventLocation;
    }

    public void setEventLocation(String eventLocation) {
        this.eventLocation = eventLocation;
    }

    public String getEventDescription() {
        return eventDescription;
    }

    public void setEventDescription(String eventDescription) {
        this.eventDescription = eventDescription;
    }

    public int getEventHadRsvp() {
        return eventHadRsvp;
    }

    public void setEventHadRsvp(int eventHadRsvp) {
        this.eventHadRsvp = eventHadRsvp;
    }

    public int getEventNumberOfAttendees() {
        return eventNumberOfAttendees;
    }

    public void setEventNumberOfAttendees(int eventNumberOfAttendees) {
        this.eventNumberOfAttendees = eventNumberOfAttendees;
    }

    public String getEventAbb() {
        return eventAbb;
    }

    public void setEventAbb(String eventAbb) {
        this.eventAbb = eventAbb;
    }

    public int getEventHasImage() {
        return eventHasImage;
    }

    public void setEventHasImage(int eventHasImage) {
        this.eventHasImage = eventHasImage;
    }

    public String getEventImageLink() {
        return eventImageLink;
    }

    public void setEventImageLink(String eventImageLink) {
        this.eventImageLink = eventImageLink;
    }

    public int getEventIsEventCoordinator() {
        return eventIsEventCoordinator;
    }

    public void setEventIsEventCoordinator(int eventIsEventCoordinator) {
        this.eventIsEventCoordinator = eventIsEventCoordinator;
    }

    public int getEventStartTimeMilliseconds() {
        return eventStartTimeMilliseconds;
    }

    public void setEventStartTimeMilliseconds(int eventStartTimeMilliseconds) {
        this.eventStartTimeMilliseconds = eventStartTimeMilliseconds;
    }

    public int getIsClubEvent() {
        return isClubEvent;
    }

    public void setIsClubEvent(int isClubEvent) {
        this.isClubEvent = isClubEvent;
    }

    public int getEventHasTitleImage() {
        return eventHasTitleImage;
    }

    public void setEventHasTitleImage(int eventHasTitleImage) {
        this.eventHasTitleImage = eventHasTitleImage;
    }

    public String getEventTitleAbb() {
        return eventTitleAbb;
    }

    public void setEventTitleAbb(String eventTitleAbb) {
        this.eventTitleAbb = eventTitleAbb;
    }

    public String getEventShortDescription() {
        return eventShortDescription;
    }

    public void setEventShortDescription(String eventShortDescription) {
        this.eventShortDescription = eventShortDescription;
    }

    public int getEventIsLive() {
        return eventIsLive;
    }

    public void setEventIsLive(int eventIsLive) {
        this.eventIsLive = eventIsLive;
    }

    public int getEventIsExpired() {
        return eventIsExpired;
    }

    public void setEventIsExpired(int eventIsExpired) {
        this.eventIsExpired = eventIsExpired;
    }

    public String getEventTimeStamp() {
        return eventTimeStamp;
    }

    public void setEventTimeStamp(String eventTimeStamp) {
        this.eventTimeStamp = eventTimeStamp;
    }

    public int getEventCreatorId() {
        return eventCreatorId;
    }

    public void setEventCreatorId(int eventCreatorId) {
        this.eventCreatorId = eventCreatorId;
    }

    public String getEventCreatorName() {
        return eventCreatorName;
    }

    public void setEventCreatorName(String eventCreatorName) {
        this.eventCreatorName = eventCreatorName;
    }

    public String getDistance() {
        return distance;
    }

    public void setDistance(String distance) {
        this.distance = distance;
    }

    public int getIsOfIndividualSchool() {
        return isOfIndividualSchool;
    }

    public void setIsOfIndividualSchool(int isOfIndividualSchool) {
        this.isOfIndividualSchool = isOfIndividualSchool;
    }

    public int getIsAdmin() {
        return isAdmin;
    }

    public void setIsAdmin(int isAdmin) {
        this.isAdmin = isAdmin;
    }

    public EventUserModel getEventUserModel() {
        return eventUserModel;
    }

    public void setEventUserModel(EventUserModel eventUserModel) {
        this.eventUserModel = eventUserModel;
    }
}