package in.thinktek.aayaa.viewholder.tAndA;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class TandASchoolBusAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int rootLayout;
    private String headerTitle;
    private int schoolBusServiceIsActive;
    private int schoolBusId;
    private int guestSchoolId;
    private View coordinatorLayout;
    private int schoolBusHasImage;
    private String schoolBusImageLink;
    private String schoolBusAbb;
    private double schoolBusLat, schoolBusLon;
    private String schoolBusTitle;

    TandASchoolBusAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof TandASchoolBusAbstractModelItem) {
            TandASchoolBusAbstractModelItem inItem = (TandASchoolBusAbstractModelItem) inObject;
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

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }

    public int getSchoolBusServiceIsActive() {
        return schoolBusServiceIsActive;
    }

    public void setSchoolBusServiceIsActive(int schoolBusServiceIsActive) {
        this.schoolBusServiceIsActive = schoolBusServiceIsActive;
    }

    public int getSchoolBusId() {
        return schoolBusId;
    }

    public void setSchoolBusId(int schoolBusId) {
        this.schoolBusId = schoolBusId;
    }

    public int getGuestSchoolId() {
        return guestSchoolId;
    }

    public void setGuestSchoolId(int guestSchoolId) {
        this.guestSchoolId = guestSchoolId;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }

    public int getSchoolBusHasImage() {
        return schoolBusHasImage;
    }

    public void setSchoolBusHasImage(int schoolBusHasImage) {
        this.schoolBusHasImage = schoolBusHasImage;
    }

    public String getSchoolBusImageLink() {
        return schoolBusImageLink;
    }

    public void setSchoolBusImageLink(String schoolBusImageLink) {
        this.schoolBusImageLink = schoolBusImageLink;
    }

    public String getSchoolBusAbb() {
        return schoolBusAbb;
    }

    public void setSchoolBusAbb(String schoolBusAbb) {
        this.schoolBusAbb = schoolBusAbb;
    }

    public double getSchoolBusLat() {
        return schoolBusLat;
    }

    public void setSchoolBusLat(double schoolBusLat) {
        this.schoolBusLat = schoolBusLat;
    }

    public double getSchoolBusLon() {
        return schoolBusLon;
    }

    public void setSchoolBusLon(double schoolBusLon) {
        this.schoolBusLon = schoolBusLon;
    }

    public String getSchoolBusTitle() {
        return schoolBusTitle;
    }

    public void setSchoolBusTitle(String schoolBusTitle) {
        this.schoolBusTitle = schoolBusTitle;
    }
}