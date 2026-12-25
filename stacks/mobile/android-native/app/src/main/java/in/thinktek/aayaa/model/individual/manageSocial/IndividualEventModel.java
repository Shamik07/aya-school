package in.thinktek.aayaa.model.individual.manageSocial;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualEventModel {
    @SerializedName("1")
    private final String eventTitle;
    @SerializedName("2")
    private final String eventAbb;
    @SerializedName("3")
    private final int eventHasImage;
    @SerializedName("4")
    private final String eventImageLink;
    @SerializedName("5")
    private final String eventDescription;
    @SerializedName("6")
    private final String eventShortDescription;
    @SerializedName("7")
    private final String eventLocation;
    @SerializedName("8")
    private final String eventStartDate;
    @SerializedName("9")
    private final String eventEndDate;

    @SerializedName("a")
    private final int isPublic;
    @SerializedName("b")
    private final int hasEntryFee;
    @SerializedName("c")
    private final String entryFee;
    @SerializedName("d")
    private final int isExpired;
    @SerializedName("e")
    private final int isLive;
    @SerializedName("f")
    private final String eventAttendeesCount;
    @SerializedName("g")
    private final int hasItinerary;

    @SerializedName("h")
    private final int oneHourNotificationSent;
    @SerializedName("i")
    private final int oneDayNotificationSent;
    @SerializedName("j")
    private final int eventStartNotificationSent;
    @SerializedName("k")
    private final int eventEndNotificationSent;

    @SerializedName("l")
    private final String schoolTitle;
    @SerializedName("m")
    private final String schoolAbb;
    @SerializedName("n")
    private final int schoolHasImage;
    @SerializedName("o")
    private final String schoolImageLink;

    @SerializedName("p")
    private final String clubName;
    @SerializedName("q")
    private final String clubAbb;
    @SerializedName("r")
    private final int clubHasImage;
    @SerializedName("s")
    private final String clubImageLink;

    @SerializedName("t")
    private final int isDeleted;

    @SerializedName("u")
    private final String createdByAdminName;
    @SerializedName("v")
    private final int createdByAdminHasImage;
    @SerializedName("w")
    private final String createdByAdminImageLink;
    @SerializedName("x")
    private final String createdByAdminAbb;
    @SerializedName("y")
    private final String createdByUserSubAccountType;

    @SerializedName("z")
    private final String dateCreated;
    @SerializedName("a1")
    private final String dateModified;
    @SerializedName("a2")
    private final int isClubEvent;

    public IndividualEventModel(String eventTitle, String eventAbb, int eventHasImage,
                                String eventImageLink, String eventDescription, String eventShortDescription,
                                String eventLocation, String eventStartDate, String eventEndDate,
                                int isPublic, int hasEntryFee, String entryFee, int isExpired,
                                int isLive, String eventAttendeesCount, int hasItinerary,
                                int oneHourNotificationSent, int oneDayNotificationSent, int eventStartNotificationSent,
                                int eventEndNotificationSent, String schoolTitle, String schoolAbb,
                                int schoolHasImage, String schoolImageLink, String clubName, String clubAbb,
                                int clubHasImage, String clubImageLink, int isDeleted, String createdByAdminName,
                                int createdByAdminHasImage, String createdByAdminImageLink, String createdByAdminAbb,
                                String createdByUserSubAccountType, String dateCreated, String dateModified,
                                int isClubEvent) {
        this.eventTitle = eventTitle;
        this.eventAbb = eventAbb;
        this.eventHasImage = eventHasImage;
        this.eventImageLink = eventImageLink;
        this.eventDescription = eventDescription;
        this.eventShortDescription = eventShortDescription;
        this.eventLocation = eventLocation;
        this.eventStartDate = eventStartDate;
        this.eventEndDate = eventEndDate;
        this.isPublic = isPublic;
        this.hasEntryFee = hasEntryFee;
        this.entryFee = entryFee;
        this.isExpired = isExpired;
        this.isLive = isLive;
        this.eventAttendeesCount = eventAttendeesCount;
        this.hasItinerary = hasItinerary;
        this.oneHourNotificationSent = oneHourNotificationSent;
        this.oneDayNotificationSent = oneDayNotificationSent;
        this.eventStartNotificationSent = eventStartNotificationSent;
        this.eventEndNotificationSent = eventEndNotificationSent;
        this.schoolTitle = schoolTitle;
        this.schoolAbb = schoolAbb;
        this.schoolHasImage = schoolHasImage;
        this.schoolImageLink = schoolImageLink;
        this.clubName = clubName;
        this.clubAbb = clubAbb;
        this.clubHasImage = clubHasImage;
        this.clubImageLink = clubImageLink;
        this.isDeleted = isDeleted;
        this.createdByAdminName = createdByAdminName;
        this.createdByAdminHasImage = createdByAdminHasImage;
        this.createdByAdminImageLink = createdByAdminImageLink;
        this.createdByAdminAbb = createdByAdminAbb;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.isClubEvent = isClubEvent;
    }

    public String getEventTitle() {
        return eventTitle;
    }

    public String getEventAbb() {
        return eventAbb;
    }

    public int getEventHasImage() {
        return eventHasImage;
    }

    public String getEventImageLink() {
        return eventImageLink;
    }

    public String getEventDescription() {
        return eventDescription;
    }

    public String getEventShortDescription() {
        return eventShortDescription;
    }

    public String getEventLocation() {
        return eventLocation;
    }

    public String getEventStartDate() {
        return eventStartDate;
    }

    public String getEventEndDate() {
        return eventEndDate;
    }

    public int getIsPublic() {
        return isPublic;
    }

    public int getHasEntryFee() {
        return hasEntryFee;
    }

    public String getEntryFee() {
        return entryFee;
    }

    public int getIsExpired() {
        return isExpired;
    }

    public int getIsLive() {
        return isLive;
    }

    public String getEventAttendeesCount() {
        return eventAttendeesCount;
    }

    public int getHasItinerary() {
        return hasItinerary;
    }

    public int getOneHourNotificationSent() {
        return oneHourNotificationSent;
    }

    public int getOneDayNotificationSent() {
        return oneDayNotificationSent;
    }

    public int getEventStartNotificationSent() {
        return eventStartNotificationSent;
    }

    public int getEventEndNotificationSent() {
        return eventEndNotificationSent;
    }

    public String getSchoolTitle() {
        return schoolTitle;
    }

    public String getSchoolAbb() {
        return schoolAbb;
    }

    public int getSchoolHasImage() {
        return schoolHasImage;
    }

    public String getSchoolImageLink() {
        return schoolImageLink;
    }

    public String getClubName() {
        return clubName;
    }

    public String getClubAbb() {
        return clubAbb;
    }

    public int getClubHasImage() {
        return clubHasImage;
    }

    public String getClubImageLink() {
        return clubImageLink;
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

    public String getDateModified() {
        return dateModified;
    }

    public int getIsClubEvent() {
        return isClubEvent;
    }
}
