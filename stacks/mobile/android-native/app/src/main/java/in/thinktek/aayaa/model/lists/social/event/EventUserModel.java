package in.thinktek.aayaa.model.lists.social.event;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class EventUserModel {
    @SerializedName("1")
    private final int eventId;
    @SerializedName("2")
    private final int isClubEvent;
    @SerializedName("3")
    private final String eventFrom;
    @SerializedName("4")
    private final String eventTo;

    @SerializedName("5")
    private final String eventTitle;
    @SerializedName("6")
    private final int eventHasTitleImage;
    @SerializedName("7")
    private final String eventTitleImageLink;
    @SerializedName("8")
    private final String eventTitleAbb;

    @SerializedName("9")
    private final int eventHasImage;
    @SerializedName("a")
    private final String eventImageLink;
    @SerializedName("b")
    private final String eventAbb;

    @SerializedName("c")
    private final String eventLocation;
    @SerializedName("d")
    private final String eventShortDescription;
    @SerializedName("e")
    private final String eventDescription;


    @SerializedName("f")
    private final int eventIsOpenToPublic;
    @SerializedName("g")
    private final String eventFee;
    @SerializedName("h")
    private final int eventNumberOfItineraries;

    @SerializedName("i")
    private final int eventIsLive;
    @SerializedName("j")
    private final int eventIsExpired;

    @SerializedName("k")
    private final int eventHasRsvp;
    @SerializedName("l")
    private final int eventNumberOfAttendees;

    @SerializedName("m")
    private final String eventTimeStamp;

    @SerializedName("n")
    private final int eventIsEventCoordinator;
    @SerializedName("o")
    private final int eventStartTimeMilliseconds;

    @SerializedName("p")
    private final int eventCreatorId;
    @SerializedName("q")
    private final String eventCreatorName;
    @SerializedName("r")
    private final String distance;
    @SerializedName("s")
    private final int isAdmin;

    public EventUserModel(int eventId, int isClubEvent, String eventFrom,
                          String eventTo, String eventTitle, int eventHasTitleImage,
                          String eventTitleImageLink, String eventTitleAbb, int eventHasImage,
                          String eventImageLink, String eventAbb, String eventLocation,
                          String eventShortDescription, String eventDescription, int eventIsOpenToPublic,
                          String eventFee, int eventNumberOfItineraries, int eventIsLive,
                          int eventIsExpired, int eventHasRsvp, int eventNumberOfAttendees,
                          String eventTimeStamp, int eventIsEventCoordinator, int eventStartTimeMilliseconds,
                          int eventCreatorId, String eventCreatorName,
                          String distance, int isAdmin) {
        this.eventId = eventId;
        this.isClubEvent = isClubEvent;
        this.eventFrom = eventFrom;
        this.eventTo = eventTo;
        this.eventTitle = eventTitle;
        this.eventHasTitleImage = eventHasTitleImage;
        this.eventTitleImageLink = eventTitleImageLink;
        this.eventTitleAbb = eventTitleAbb;
        this.eventHasImage = eventHasImage;
        this.eventImageLink = eventImageLink;
        this.eventAbb = eventAbb;
        this.eventLocation = eventLocation;
        this.eventShortDescription = eventShortDescription;
        this.eventDescription = eventDescription;
        this.eventIsOpenToPublic = eventIsOpenToPublic;
        this.eventFee = eventFee;
        this.eventNumberOfItineraries = eventNumberOfItineraries;
        this.eventIsLive = eventIsLive;
        this.eventIsExpired = eventIsExpired;
        this.eventHasRsvp = eventHasRsvp;
        this.eventNumberOfAttendees = eventNumberOfAttendees;
        this.eventTimeStamp = eventTimeStamp;
        this.eventIsEventCoordinator = eventIsEventCoordinator;
        this.eventStartTimeMilliseconds = eventStartTimeMilliseconds;
        this.eventCreatorId = eventCreatorId;
        this.eventCreatorName = eventCreatorName;
        this.distance = distance;
        this.isAdmin = isAdmin;
    }

    public int getEventId() {
        return eventId;
    }

    public int getIsClubEvent() {
        return isClubEvent;
    }

    public String getEventFrom() {
        return eventFrom;
    }

    public String getEventTo() {
        return eventTo;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public int getEventHasTitleImage() {
        return eventHasTitleImage;
    }

    public String getEventTitleImageLink() {
        return eventTitleImageLink;
    }

    public String getEventTitleAbb() {
        return eventTitleAbb;
    }

    public int getEventHasImage() {
        return eventHasImage;
    }

    public String getEventImageLink() {
        return eventImageLink;
    }

    public String getEventAbb() {
        return eventAbb;
    }

    public String getEventLocation() {
        return eventLocation;
    }

    public String getEventShortDescription() {
        return eventShortDescription;
    }

    public String getEventDescription() {
        return eventDescription;
    }

    public int getEventIsOpenToPublic() {
        return eventIsOpenToPublic;
    }

    public String getEventFee() {
        return eventFee;
    }

    public int getEventNumberOfItineraries() {
        return eventNumberOfItineraries;
    }

    public int getEventIsLive() {
        return eventIsLive;
    }

    public int getEventIsExpired() {
        return eventIsExpired;
    }

    public int getEventHasRsvp() {
        return eventHasRsvp;
    }

    public int getEventNumberOfAttendees() {
        return eventNumberOfAttendees;
    }

    public String getEventTimeStamp() {
        return eventTimeStamp;
    }

    public int getEventIsEventCoordinator() {
        return eventIsEventCoordinator;
    }

    public int getEventStartTimeMilliseconds() {
        return eventStartTimeMilliseconds;
    }

    public int getEventCreatorId() {
        return eventCreatorId;
    }

    public String getEventCreatorName() {
        return eventCreatorName;
    }

    public String getDistance() {
        return distance;
    }

    public int getIsAdmin() {
        return isAdmin;
    }
}
