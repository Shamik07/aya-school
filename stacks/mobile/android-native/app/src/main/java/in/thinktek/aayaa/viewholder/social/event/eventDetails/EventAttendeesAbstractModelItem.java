package in.thinktek.aayaa.viewholder.social.event.eventDetails;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class EventAttendeesAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int rootLayout;
    private String headerType;

    private int eventAttendeeId;
    private int isCoordinator;
    private String eventUserId;
    private int eventUserIsPrime;
    private int eventUserPrimeId;
    private int eventUserAccountId;
    private String eventAttendeeUserSubAccountType;
    private String eventAttendeeUserName;
    private String eventAttendeeUserAbb;
    private int eventAttendeeUserHasImage;
    private String eventAttendeeUserImageLink;
    private int userIsOnline;
    private int canEdit;
    private String eventAttendeeUserLastSeen;
    private View coordinatorLayout;


    EventAttendeesAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof EventAttendeesAbstractModelItem) {
            EventAttendeesAbstractModelItem inItem = (EventAttendeesAbstractModelItem) inObject;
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

    public int getEventAttendeeId() {
        return eventAttendeeId;
    }

    public void setEventAttendeeId(int eventAttendeeId) {
        this.eventAttendeeId = eventAttendeeId;
    }

    public int getIsCoordinator() {
        return isCoordinator;
    }

    public void setIsCoordinator(int isCoordinator) {
        this.isCoordinator = isCoordinator;
    }

    public String getEventAttendeeUserSubAccountType() {
        return eventAttendeeUserSubAccountType;
    }

    public void setEventAttendeeUserSubAccountType(String eventAttendeeUserSubAccountType) {
        this.eventAttendeeUserSubAccountType = eventAttendeeUserSubAccountType;
    }

    public String getEventAttendeeUserName() {
        return eventAttendeeUserName;
    }

    public void setEventAttendeeUserName(String eventAttendeeUserName) {
        this.eventAttendeeUserName = eventAttendeeUserName;
    }

    public String getEventAttendeeUserLastSeen() {
        return eventAttendeeUserLastSeen;
    }

    public void setEventAttendeeUserLastSeen(String eventAttendeeUserLastSeen) {
        this.eventAttendeeUserLastSeen = eventAttendeeUserLastSeen;
    }

    public String getEventAttendeeUserAbb() {
        return eventAttendeeUserAbb;
    }

    public void setEventAttendeeUserAbb(String eventAttendeeUserAbb) {
        this.eventAttendeeUserAbb = eventAttendeeUserAbb;
    }

    public int getEventAttendeeUserHasImage() {
        return eventAttendeeUserHasImage;
    }

    public void setEventAttendeeUserHasImage(int eventAttendeeUserHasImage) {
        this.eventAttendeeUserHasImage = eventAttendeeUserHasImage;
    }

    public String getEventAttendeeUserImageLink() {
        return eventAttendeeUserImageLink;
    }

    public void setEventAttendeeUserImageLink(String eventAttendeeUserImageLink) {
        this.eventAttendeeUserImageLink = eventAttendeeUserImageLink;
    }

    public int getCanEdit() {
        return canEdit;
    }

    public void setCanEdit(int canEdit) {
        this.canEdit = canEdit;
    }

    public String getEventUserId() {
        return eventUserId;
    }

    public void setEventUserId(String eventUserId) {
        this.eventUserId = eventUserId;
    }

    public int getEventUserIsPrime() {
        return eventUserIsPrime;
    }

    public void setEventUserIsPrime(int eventUserIsPrime) {
        this.eventUserIsPrime = eventUserIsPrime;
    }

    public int getEventUserPrimeId() {
        return eventUserPrimeId;
    }

    public void setEventUserPrimeId(int eventUserPrimeId) {
        this.eventUserPrimeId = eventUserPrimeId;
    }

    public int getEventUserAccountId() {
        return eventUserAccountId;
    }

    public void setEventUserAccountId(int eventUserAccountId) {
        this.eventUserAccountId = eventUserAccountId;
    }

    public int getUserIsOnline() {
        return userIsOnline;
    }

    public void setUserIsOnline(int userIsOnline) {
        this.userIsOnline = userIsOnline;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }
}