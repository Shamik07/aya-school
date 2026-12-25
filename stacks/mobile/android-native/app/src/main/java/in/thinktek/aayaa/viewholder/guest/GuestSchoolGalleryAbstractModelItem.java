package in.thinktek.aayaa.viewholder.guest;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class GuestSchoolGalleryAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int guestGalleryId;
    private int guestGalleryRootLayout;
    private int guestGalleryAdapterPosition;

    private String guestGalleryImageLink;
    private String guestGalleryTitle;
    private String guestGalleryDescription;

    GuestSchoolGalleryAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof GuestSchoolGalleryAbstractModelItem) {
            GuestSchoolGalleryAbstractModelItem inItem = (GuestSchoolGalleryAbstractModelItem) inObject;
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

    public int getGuestGalleryRootLayout() {
        return guestGalleryRootLayout;
    }

    public void setGuestGalleryRootLayout(int guestGalleryRootLayout) {
        this.guestGalleryRootLayout = guestGalleryRootLayout;
    }

    public int getGuestGalleryId() {
        return guestGalleryId;
    }

    public void setGuestGalleryId(int guestGalleryId) {
        this.guestGalleryId = guestGalleryId;
    }

    public int getGuestGalleryAdapterPosition() {
        return guestGalleryAdapterPosition;
    }

    public void setGuestGalleryAdapterPosition(int guestGalleryAdapterPosition) {
        this.guestGalleryAdapterPosition = guestGalleryAdapterPosition;
    }

    public String getGuestGalleryImageLink() {
        return guestGalleryImageLink;
    }

    public void setGuestGalleryImageLink(String guestGalleryImageLink) {
        this.guestGalleryImageLink = guestGalleryImageLink;
    }

    public String getGuestGalleryTitle() {
        return guestGalleryTitle;
    }

    public void setGuestGalleryTitle(String guestGalleryTitle) {
        this.guestGalleryTitle = guestGalleryTitle;
    }

    public String getGuestGalleryDescription() {
        return guestGalleryDescription;
    }

    public void setGuestGalleryDescription(String guestGalleryDescription) {
        this.guestGalleryDescription = guestGalleryDescription;
    }
}