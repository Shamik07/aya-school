package in.thinktek.aayaa.viewholder.home;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class GuestListOfSchoolsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int guestListOfSchoolsRootLayout;
    private String guestListOfSchoolsHeaderType;

    private int guestSchoolId;
    private int schoolHasImage;
    private String schoolImage;
    private String schoolAbb;
    private int courseId;
    private int isPrime;
    private String address;
    private int isCoaching;
    private String schoolTitle;
    private String distanceTag;
    private String courseTitle;

    private String schoolLat;
    private String schoolLng;

    GuestListOfSchoolsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof GuestListOfSchoolsAbstractModelItem) {
            GuestListOfSchoolsAbstractModelItem inItem = (GuestListOfSchoolsAbstractModelItem) inObject;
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

    int getGuestListOfSchoolsRootLayout() {
        return guestListOfSchoolsRootLayout;
    }

    public void setGuestListOfSchoolsRootLayout(int guestListOfSchoolsRootLayout) {
        this.guestListOfSchoolsRootLayout = guestListOfSchoolsRootLayout;
    }

    String getGuestListOfSchoolsHeaderType() {
        return guestListOfSchoolsHeaderType;
    }

    public void setGuestListOfSchoolsHeaderType(String guestListOfSchoolsHeaderType) {
        this.guestListOfSchoolsHeaderType = guestListOfSchoolsHeaderType;
    }

    public int getGuestSchoolId() {
        return guestSchoolId;
    }

    public void setGuestSchoolId(int guestSchoolId) {
        this.guestSchoolId = guestSchoolId;
    }

    public int getSchoolHasImage() {
        return schoolHasImage;
    }

    public void setSchoolHasImage(int schoolHasImage) {
        this.schoolHasImage = schoolHasImage;
    }

    String getSchoolImage() {
        return schoolImage;
    }

    public void setSchoolImage(String schoolImage) {
        this.schoolImage = schoolImage;
    }

    public String getSchoolAbb() {
        return schoolAbb;
    }

    public void setSchoolAbb(String schoolAbb) {
        this.schoolAbb = schoolAbb;
    }

    public int getCourseId() {
        return courseId;
    }

    public void setCourseId(int courseId) {
        this.courseId = courseId;
    }

    public int getIsPrime() {
        return isPrime;
    }

    public void setIsPrime(int isPrime) {
        this.isPrime = isPrime;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public int getIsCoaching() {
        return isCoaching;
    }

    public void setIsCoaching(int isCoaching) {
        this.isCoaching = isCoaching;
    }

    public String getSchoolTitle() {
        return schoolTitle;
    }

    public void setSchoolTitle(String schoolTitle) {
        this.schoolTitle = schoolTitle;
    }

    public String getDistanceTag() {
        return distanceTag;
    }

    public void setDistanceTag(String distanceTag) {
        this.distanceTag = distanceTag;
    }

    public String getCourseTitle() {
        return courseTitle;
    }

    public void setCourseTitle(String courseTitle) {
        this.courseTitle = courseTitle;
    }

    public String getSchoolLat() {
        return schoolLat;
    }

    public void setSchoolLat(String schoolLat) {
        this.schoolLat = schoolLat;
    }

    public String getSchoolLng() {
        return schoolLng;
    }

    public void setSchoolLng(String schoolLng) {
        this.schoolLng = schoolLng;
    }
}