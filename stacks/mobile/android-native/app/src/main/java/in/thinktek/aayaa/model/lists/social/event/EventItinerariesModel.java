package in.thinktek.aayaa.model.lists.social.event;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class EventItinerariesModel {
    @SerializedName("1")
    private final int eventItineraryId;
    @SerializedName("2")
    private final String eventItineraryTitle;
    @SerializedName("3")
    private final String eventItineraryDescription;
    @SerializedName("4")
    private final String eventItineraryStartDate;
    @SerializedName("5")
    private final String eventItineraryEndDate;
    @SerializedName("6")
    private final String eventItineraryFrom;
    @SerializedName("7")
    private final String eventItineraryTo;
    @SerializedName("8")
    private final int eventItineraryHasEntryFee;
    @SerializedName("9")
    private final String eventItineraryEntryFee;
    @SerializedName("a")
    private final int eventItineraryHasImage;
    @SerializedName("b")
    private final String eventItineraryImageLink;
    @SerializedName("c")
    private final int differenceInMilliSeconds;
    @SerializedName("d")
    private final int eventItineraryState;
    @SerializedName("e")
    private final String dateCreated;
    @SerializedName("f")
    private final int iterator;
    @SerializedName("g")
    private final String userName;
    @SerializedName("h")
    private final int userHasImage;
    @SerializedName("i")
    private final String userImageLink;
    @SerializedName("j")
    private final String userAbb;
    @SerializedName("k")
    private final int createdByUserPrimeId;
    @SerializedName("l")
    private final int createdByUserAccountId;
    @SerializedName("m")
    private final String createdByUserSubAccountType;
    @SerializedName("n")
    private final int eventItineraryCanEdit;

    public EventItinerariesModel(int eventItineraryId, String eventItineraryTitle, String eventItineraryDescription,
                                 String eventItineraryStartDate, String eventItineraryEndDate, String eventItineraryFrom,
                                 String eventItineraryTo, int eventItineraryHasEntryFee, String eventItineraryEntryFee,
                                 int eventItineraryHasImage, String eventItineraryImageLink, int differenceInMilliSeconds,
                                 int eventItineraryState, String dateCreated, int iterator, String userName,
                                 int userHasImage, String userImageLink, String userAbb, int createdByUserPrimeId,
                                 int createdByUserAccountId, String createdByUserSubAccountType,
                                 int eventItineraryCanEdit) {
        this.eventItineraryId = eventItineraryId;
        this.eventItineraryTitle = eventItineraryTitle;
        this.eventItineraryDescription = eventItineraryDescription;
        this.eventItineraryStartDate = eventItineraryStartDate;
        this.eventItineraryEndDate = eventItineraryEndDate;
        this.eventItineraryFrom = eventItineraryFrom;
        this.eventItineraryTo = eventItineraryTo;
        this.eventItineraryHasEntryFee = eventItineraryHasEntryFee;
        this.eventItineraryEntryFee = eventItineraryEntryFee;
        this.eventItineraryHasImage = eventItineraryHasImage;
        this.eventItineraryImageLink = eventItineraryImageLink;
        this.differenceInMilliSeconds = differenceInMilliSeconds;
        this.eventItineraryState = eventItineraryState;
        this.dateCreated = dateCreated;
        this.iterator = iterator;
        this.userName = userName;
        this.userHasImage = userHasImage;
        this.userImageLink = userImageLink;
        this.userAbb = userAbb;
        this.createdByUserPrimeId = createdByUserPrimeId;
        this.createdByUserAccountId = createdByUserAccountId;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.eventItineraryCanEdit = eventItineraryCanEdit;
    }

    public int getEventItineraryId() {
        return eventItineraryId;
    }

    public String getEventItineraryTitle() {
        return eventItineraryTitle;
    }

    public String getEventItineraryDescription() {
        return eventItineraryDescription;
    }

    public String getEventItineraryStartDate() {
        return eventItineraryStartDate;
    }

    public String getEventItineraryEndDate() {
        return eventItineraryEndDate;
    }

    public String getEventItineraryFrom() {
        return eventItineraryFrom;
    }

    public String getEventItineraryTo() {
        return eventItineraryTo;
    }

    public int getEventItineraryHasEntryFee() {
        return eventItineraryHasEntryFee;
    }

    public String getEventItineraryEntryFee() {
        return eventItineraryEntryFee;
    }

    public int getEventItineraryHasImage() {
        return eventItineraryHasImage;
    }

    public String getEventItineraryImageLink() {
        return eventItineraryImageLink;
    }

    public int getDifferenceInMilliSeconds() {
        return differenceInMilliSeconds;
    }

    public int getEventItineraryState() {
        return eventItineraryState;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public int getIterator() {
        return iterator;
    }

    public String getUserName() {
        return userName;
    }

    public int getUserHasImage() {
        return userHasImage;
    }

    public String getUserImageLink() {
        return userImageLink;
    }

    public String getUserAbb() {
        return userAbb;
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

    public int getEventItineraryCanEdit() {
        return eventItineraryCanEdit;
    }
}
