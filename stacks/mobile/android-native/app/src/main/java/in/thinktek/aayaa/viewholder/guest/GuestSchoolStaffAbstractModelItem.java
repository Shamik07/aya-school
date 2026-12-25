package in.thinktek.aayaa.viewholder.guest;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class GuestSchoolStaffAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int guestStaffRootLayout;
    private int guestStaffAdapterPosition;

    private int staffId;
    public String name;
    public String title;
    public String description;
    private String image;

    GuestSchoolStaffAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof GuestSchoolStaffAbstractModelItem) {
            GuestSchoolStaffAbstractModelItem inItem = (GuestSchoolStaffAbstractModelItem) inObject;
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

    int getGuestStaffRootLayout() {
        return guestStaffRootLayout;
    }

    public void setGuestStaffRootLayout(int guestStaffRootLayout) {
        this.guestStaffRootLayout = guestStaffRootLayout;
    }

    public int getGuestStaffAdapterPosition() {
        return guestStaffAdapterPosition;
    }

    public void setGuestStaffAdapterPosition(int guestStaffAdapterPosition) {
        this.guestStaffAdapterPosition = guestStaffAdapterPosition;
    }

    public int getStaffId() {
        return staffId;
    }

    public void setStaffId(int staffId) {
        this.staffId = staffId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }
}