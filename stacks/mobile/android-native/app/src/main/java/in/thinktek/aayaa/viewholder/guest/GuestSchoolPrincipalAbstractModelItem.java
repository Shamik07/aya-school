package in.thinktek.aayaa.viewholder.guest;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class GuestSchoolPrincipalAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int guestPrincipalId;
    private int guestPrincipalRootLayout;
    private int guestPrincipalAdapterPosition;
    private String guestPrincipalImageLink;
    private String guestPrincipalName;
    private String guestPrincipalTitle;
    private String guestPrincipalMessage;
    private String guestPrincipalDescription;

    GuestSchoolPrincipalAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof GuestSchoolPrincipalAbstractModelItem) {
            GuestSchoolPrincipalAbstractModelItem inItem = (GuestSchoolPrincipalAbstractModelItem) inObject;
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

    int getGuestPrincipalRootLayout() {
        return guestPrincipalRootLayout;
    }

    public void setGuestPrincipalRootLayout(int guestPrincipalRootLayout) {
        this.guestPrincipalRootLayout = guestPrincipalRootLayout;
    }

    public int getGuestPrincipalId() {
        return guestPrincipalId;
    }

    public void setGuestPrincipalId(int guestPrincipalId) {
        this.guestPrincipalId = guestPrincipalId;
    }

    public int getGuestPrincipalAdapterPosition() {
        return guestPrincipalAdapterPosition;
    }

    public void setGuestPrincipalAdapterPosition(int guestPrincipalAdapterPosition) {
        this.guestPrincipalAdapterPosition = guestPrincipalAdapterPosition;
    }

    public String getGuestPrincipalImageLink() {
        return guestPrincipalImageLink;
    }

    public void setGuestPrincipalImageLink(String guestPrincipalImageLink) {
        this.guestPrincipalImageLink = guestPrincipalImageLink;
    }

    public String getGuestPrincipalName() {
        return guestPrincipalName;
    }

    public void setGuestPrincipalName(String guestPrincipalName) {
        this.guestPrincipalName = guestPrincipalName;
    }

    public String getGuestPrincipalTitle() {
        return guestPrincipalTitle;
    }

    public void setGuestPrincipalTitle(String guestPrincipalTitle) {
        this.guestPrincipalTitle = guestPrincipalTitle;
    }

    public String getGuestPrincipalMessage() {
        return guestPrincipalMessage;
    }

    public void setGuestPrincipalMessage(String guestPrincipalMessage) {
        this.guestPrincipalMessage = guestPrincipalMessage;
    }

    public String getGuestPrincipalDescription() {
        return guestPrincipalDescription;
    }

    public void setGuestPrincipalDescription(String guestPrincipalDescription) {
        this.guestPrincipalDescription = guestPrincipalDescription;
    }
}