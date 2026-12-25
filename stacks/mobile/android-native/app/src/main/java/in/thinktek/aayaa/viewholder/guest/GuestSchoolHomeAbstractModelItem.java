package in.thinktek.aayaa.viewholder.guest;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class GuestSchoolHomeAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int guestSchoolHomeId;
    private int guestSchoolRootLayout;
    private int guestSchoolAdapterPosition;
    private String guestSchoolImageLink;
    private String guestSchoolTitle;
    private String guestSchoolDescription;

    GuestSchoolHomeAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof GuestSchoolHomeAbstractModelItem) {
            GuestSchoolHomeAbstractModelItem inItem = (GuestSchoolHomeAbstractModelItem) inObject;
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

    public int getGuestSchoolRootLayout() {
        return guestSchoolRootLayout;
    }

    public void setGuestSchoolRootLayout(int guestSchoolRootLayout) {
        this.guestSchoolRootLayout = guestSchoolRootLayout;
    }

    public int getGuestSchoolHomeId() {
        return guestSchoolHomeId;
    }

    public void setGuestSchoolHomeId(int guestSchoolHomeId) {
        this.guestSchoolHomeId = guestSchoolHomeId;
    }

    public void setGuestSchoolAdapterPosition(int guestSchoolAdapterPosition) {
        this.guestSchoolAdapterPosition = guestSchoolAdapterPosition;
    }

    public String getGuestSchoolImageLink() {
        return guestSchoolImageLink;
    }

    public void setGuestSchoolImageLink(String guestSchoolImageLink) {
        this.guestSchoolImageLink = guestSchoolImageLink;
    }

    public String getGuestSchoolTitle() {
        return guestSchoolTitle;
    }

    public void setGuestSchoolTitle(String guestSchoolTitle) {
        this.guestSchoolTitle = guestSchoolTitle;
    }

    public String getGuestSchoolDescription() {
        return guestSchoolDescription;
    }

    public void setGuestSchoolDescription(String guestSchoolDescription) {
        this.guestSchoolDescription = guestSchoolDescription;
    }
}