package in.thinktek.aayaa.model.lists.social.event;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class EventAttendeesModel {
    @SerializedName("1")
    private final int eventAttendeeId;
    @SerializedName("2")
    private final int isCoordinator;
    @SerializedName("3")
    private final String eventUserId;
    @SerializedName("4")
    private final int eventUserIsPrime;
    @SerializedName("5")
    private final int eventUserPrimeId;
    @SerializedName("6")
    private final int eventUserAccountId;
    @SerializedName("7")
    private final String eventAttendeeUserSubAccountType;

    @SerializedName("8")
    private final String eventAttendeeUserName;
    @SerializedName("9")
    private final String eventAttendeeUserAbb;
    @SerializedName("a")
    private final int eventAttendeeUserHasImage;
    @SerializedName("b")
    private final String eventAttendeeUserImageLink;
    @SerializedName("c")
    private final int userIsOnline;
    @SerializedName("d")
    private final int canEdit;
    @SerializedName("e")
    private final String eventAttendeeUserLastSeen;

    public EventAttendeesModel(int eventAttendeeId, int isCoordinator, String eventUserId,
                               int eventUserIsPrime, int eventUserPrimeId, int eventUserAccountId,
                               String eventAttendeeUserSubAccountType, String eventAttendeeUserName,
                               String eventAttendeeUserAbb, int eventAttendeeUserHasImage,
                               String eventAttendeeUserImageLink, int userIsOnline,
                               int canEdit,
                               String eventAttendeeUserLastSeen) {
        this.eventAttendeeId = eventAttendeeId;
        this.isCoordinator = isCoordinator;
        this.eventUserId = eventUserId;
        this.eventUserIsPrime = eventUserIsPrime;
        this.eventUserPrimeId = eventUserPrimeId;
        this.eventUserAccountId = eventUserAccountId;
        this.eventAttendeeUserSubAccountType = eventAttendeeUserSubAccountType;
        this.eventAttendeeUserName = eventAttendeeUserName;
        this.eventAttendeeUserAbb = eventAttendeeUserAbb;
        this.eventAttendeeUserHasImage = eventAttendeeUserHasImage;
        this.eventAttendeeUserImageLink = eventAttendeeUserImageLink;
        this.userIsOnline = userIsOnline;
        this.canEdit = canEdit;
        this.eventAttendeeUserLastSeen = eventAttendeeUserLastSeen;
    }

    public int getEventAttendeeId() {
        return eventAttendeeId;
    }

    public int getIsCoordinator() {
        return isCoordinator;
    }

    public String getEventUserId() {
        return eventUserId;
    }

    public int getEventUserIsPrime() {
        return eventUserIsPrime;
    }

    public int getEventUserPrimeId() {
        return eventUserPrimeId;
    }

    public int getEventUserAccountId() {
        return eventUserAccountId;
    }

    public String getEventAttendeeUserSubAccountType() {
        return eventAttendeeUserSubAccountType;
    }

    public String getEventAttendeeUserName() {
        return eventAttendeeUserName;
    }

    public String getEventAttendeeUserAbb() {
        return eventAttendeeUserAbb;
    }

    public int getEventAttendeeUserHasImage() {
        return eventAttendeeUserHasImage;
    }

    public String getEventAttendeeUserImageLink() {
        return eventAttendeeUserImageLink;
    }

    public int getUserIsOnline() {
        return userIsOnline;
    }

    public int getCanEdit() {
        return canEdit;
    }

    public String getEventAttendeeUserLastSeen() {
        return eventAttendeeUserLastSeen;
    }
}
