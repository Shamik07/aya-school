package in.thinktek.aayaa.viewholder.guest;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class GuestSchoolTeacherAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int guestTeacherId;
    private int guestTeacherRootLayout;
    private int guestTeacherAdapterPosition;

    private int teacherId;
    public String name;
    public String title;
    public String description;
    private String image;

    GuestSchoolTeacherAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof GuestSchoolTeacherAbstractModelItem) {
            GuestSchoolTeacherAbstractModelItem inItem = (GuestSchoolTeacherAbstractModelItem) inObject;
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

    int getGuestTeacherRootLayout() {
        return guestTeacherRootLayout;
    }

    public void setGuestTeacherRootLayout(int guestTeacherRootLayout) {
        this.guestTeacherRootLayout = guestTeacherRootLayout;
    }

    public int getGuestTeacherId() {
        return guestTeacherId;
    }

    public void setGuestTeacherId(int guestTeacherId) {
        this.guestTeacherId = guestTeacherId;
    }

    public int getGuestTeacherAdapterPosition() {
        return guestTeacherAdapterPosition;
    }

    public void setGuestTeacherAdapterPosition(int guestTeacherAdapterPosition) {
        this.guestTeacherAdapterPosition = guestTeacherAdapterPosition;
    }

    public int getTeacherId() {
        return teacherId;
    }

    public void setTeacherId(int teacherId) {
        this.teacherId = teacherId;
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