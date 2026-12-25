package in.thinktek.aayaa.viewholder.guest;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class GuestSchoolCoursesAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int guestCoursesId;
    private int guestCoursesRootLayout;
    private int guestCoursesAdapterPosition;
    private String guestCoursesImageLink;   
    private String guestCoursesTitle;
    private String guestCoursesHeading;
    private String guestCoursesDescription;
    private String guestCoursesDuration;

    GuestSchoolCoursesAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof GuestSchoolCoursesAbstractModelItem) {
            GuestSchoolCoursesAbstractModelItem inItem = (GuestSchoolCoursesAbstractModelItem) inObject;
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

    public int getGuestCoursesRootLayout() {
        return guestCoursesRootLayout;
    }

    public void setGuestCoursesRootLayout(int guestCoursesRootLayout) {
        this.guestCoursesRootLayout = guestCoursesRootLayout;
    }

    public int getGuestCoursesId() {
        return guestCoursesId;
    }

    public void setGuestCoursesId(int guestCoursesId) {
        this.guestCoursesId = guestCoursesId;
    }

    public int getGuestCoursesAdapterPosition() {
        return guestCoursesAdapterPosition;
    }

    public void setGuestCoursesAdapterPosition(int guestCoursesAdapterPosition) {
        this.guestCoursesAdapterPosition = guestCoursesAdapterPosition;
    }

    public String getGuestCoursesImageLink() {
        return guestCoursesImageLink;
    }

    public void setGuestCoursesImageLink(String guestCoursesImageLink) {
        this.guestCoursesImageLink = guestCoursesImageLink;
    }

    public String getGuestCoursesTitle() {
        return guestCoursesTitle;
    }

    public void setGuestCoursesTitle(String guestCoursesTitle) {
        this.guestCoursesTitle = guestCoursesTitle;
    }

    public String getGuestCoursesHeading() {
        return guestCoursesHeading;
    }

    public void setGuestCoursesHeading(String guestCoursesHeading) {
        this.guestCoursesHeading = guestCoursesHeading;
    }

    public String getGuestCoursesDescription() {
        return guestCoursesDescription;
    }

    public void setGuestCoursesDescription(String guestCoursesDescription) {
        this.guestCoursesDescription = guestCoursesDescription;
    }

    public String getGuestCoursesDuration() {
        return guestCoursesDuration;
    }

    public void setGuestCoursesDuration(String guestCoursesDuration) {
        this.guestCoursesDuration = guestCoursesDuration;
    }
}