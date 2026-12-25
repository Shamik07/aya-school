package in.thinktek.aayaa.viewholder.guest;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class GuestSchoolAlumniAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int guestAlumniId;
    private int rootLayout;
    private int guestAlumniAdapterPosition;

    public String name;
    public String occupation;
    public String image;
    private String batch;
    public String description;
    private int isActiveExStudent;

    GuestSchoolAlumniAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof GuestSchoolAlumniAbstractModelItem) {
            GuestSchoolAlumniAbstractModelItem inItem = (GuestSchoolAlumniAbstractModelItem) inObject;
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

    public int getGuestAlumniId() {
        return guestAlumniId;
    }

    public void setGuestAlumniId(int guestAlumniId) {
        this.guestAlumniId = guestAlumniId;
    }

    public int getGuestAlumniAdapterPosition() {
        return guestAlumniAdapterPosition;
    }

    public void setGuestAlumniAdapterPosition(int guestAlumniAdapterPosition) {
        this.guestAlumniAdapterPosition = guestAlumniAdapterPosition;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getOccupation() {
        return occupation;
    }

    public void setOccupation(String occupation) {
        this.occupation = occupation;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public String getBatch() {
        return batch;
    }

    public void setBatch(String batch) {
        this.batch = batch;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public int getIsActiveExStudent() {
        return isActiveExStudent;
    }

    public void setIsActiveExStudent(int isActiveExStudent) {
        this.isActiveExStudent = isActiveExStudent;
    }
}