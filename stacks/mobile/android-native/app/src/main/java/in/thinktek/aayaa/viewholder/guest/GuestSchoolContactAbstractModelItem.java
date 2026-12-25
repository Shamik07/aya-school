package in.thinktek.aayaa.viewholder.guest;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class GuestSchoolContactAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int guestContactId;
    private int rootLayout;
    private int guestContactAdapterPosition;
    private String guestContactType;
    private String guestContactDescription;
    private String guestContactName;

    GuestSchoolContactAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof GuestSchoolContactAbstractModelItem) {
            GuestSchoolContactAbstractModelItem inItem = (GuestSchoolContactAbstractModelItem) inObject;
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

    public int getGuestContactId() {
        return guestContactId;
    }

    public void setGuestContactId(int guestContactId) {
        this.guestContactId = guestContactId;
    }

    public int getGuestContactAdapterPosition() {
        return guestContactAdapterPosition;
    }

    public void setGuestContactAdapterPosition(int guestContactAdapterPosition) {
        this.guestContactAdapterPosition = guestContactAdapterPosition;
    }

    public String getGuestContactType() {
        return guestContactType;
    }

    public void setGuestContactType(String guestContactType) {
        this.guestContactType = guestContactType;
    }

    public String getGuestContactDescription() {
        return guestContactDescription;
    }

    public void setGuestContactDescription(String guestContactDescription) {
        this.guestContactDescription = guestContactDescription;
    }

    public String getGuestContactName() {
        return guestContactName;
    }

    public void setGuestContactName(String guestContactName) {
        this.guestContactName = guestContactName;
    }
}