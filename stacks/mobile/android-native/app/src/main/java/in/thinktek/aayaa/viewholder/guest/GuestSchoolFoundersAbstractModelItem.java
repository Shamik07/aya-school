package in.thinktek.aayaa.viewholder.guest;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class GuestSchoolFoundersAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int guestFoundersId;
    private int guestFoundersRootLayout;
    private int guestFoundersAdapterPosition;

    private String guestFoundersImageLink;
    private String guestFoundersName;
    private String guestFoundersTitle;
    private String guestFoundersDescription;

    GuestSchoolFoundersAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof GuestSchoolFoundersAbstractModelItem) {
            GuestSchoolFoundersAbstractModelItem inItem = (GuestSchoolFoundersAbstractModelItem) inObject;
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

    int getGuestFoundersRootLayout() {
        return guestFoundersRootLayout;
    }

    public void setGuestFoundersRootLayout(int guestFoundersRootLayout) {
        this.guestFoundersRootLayout = guestFoundersRootLayout;
    }

    public int getGuestFoundersId() {
        return guestFoundersId;
    }

    public void setGuestFoundersId(int guestFoundersId) {
        this.guestFoundersId = guestFoundersId;
    }

    public int getGuestFoundersAdapterPosition() {
        return guestFoundersAdapterPosition;
    }

    public void setGuestFoundersAdapterPosition(int guestFoundersAdapterPosition) {
        this.guestFoundersAdapterPosition = guestFoundersAdapterPosition;
    }

    public String getGuestFoundersImageLink() {
        return guestFoundersImageLink;
    }

    public void setGuestFoundersImageLink(String guestFoundersImageLink) {
        this.guestFoundersImageLink = guestFoundersImageLink;
    }

    public String getGuestFoundersName() {
        return guestFoundersName;
    }

    public void setGuestFoundersName(String guestFoundersName) {
        this.guestFoundersName = guestFoundersName;
    }

    public String getGuestFoundersTitle() {
        return guestFoundersTitle;
    }

    public void setGuestFoundersTitle(String guestFoundersTitle) {
        this.guestFoundersTitle = guestFoundersTitle;
    }

    public String getGuestFoundersDescription() {
        return guestFoundersDescription;
    }

    public void setGuestFoundersDescription(String guestFoundersDescription) {
        this.guestFoundersDescription = guestFoundersDescription;
    }
}