package in.thinktek.aayaa.viewholder.tAndA;

import android.view.View;

import java.util.List;
import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.model.lists.tAndA.TandATodayAttendanceLecturesModel;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class TandATodayAttendanceAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int tandATodayAttendanceRootLayout;
    private String tandATodayAttendanceHeaderType;
    private int numberOfLectures;
    private List<TandATodayAttendanceLecturesModel> tAndATodayAttendanceLecturesModel;
    private int isCheckInActive;
    private String isCheckInType;
    private int isCheckInId;
    private String checkingMessage;
    private View coordinatorLayout;


    TandATodayAttendanceAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof TandATodayAttendanceAbstractModelItem) {
            TandATodayAttendanceAbstractModelItem inItem = (TandATodayAttendanceAbstractModelItem) inObject;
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

    public int getTandATodayAttendanceRootLayout() {
        return tandATodayAttendanceRootLayout;
    }

    public void setTandATodayAttendanceRootLayout(int tandATodayAttendanceRootLayout) {
        this.tandATodayAttendanceRootLayout = tandATodayAttendanceRootLayout;
    }

    public String getTandATodayAttendanceHeaderType() {
        return tandATodayAttendanceHeaderType;
    }

    public void setTandATodayAttendanceHeaderType(String tandATodayAttendanceHeaderType) {
        this.tandATodayAttendanceHeaderType = tandATodayAttendanceHeaderType;
    }

    public int getNumberOfLectures() {
        return numberOfLectures;
    }

    public void setNumberOfLectures(int numberOfLectures) {
        this.numberOfLectures = numberOfLectures;
    }

    public List<TandATodayAttendanceLecturesModel> gettAndATodayAttendanceLecturesModel() {
        return tAndATodayAttendanceLecturesModel;
    }

    public void settAndATodayAttendanceLecturesModel(List<TandATodayAttendanceLecturesModel> tAndATodayAttendanceLecturesModel) {
        this.tAndATodayAttendanceLecturesModel = tAndATodayAttendanceLecturesModel;
    }

    public int getIsCheckInActive() {
        return isCheckInActive;
    }

    public void setIsCheckInActive(int isCheckInActive) {
        this.isCheckInActive = isCheckInActive;
    }

    public String getIsCheckInType() {
        return isCheckInType;
    }

    public void setIsCheckInType(String isCheckInType) {
        this.isCheckInType = isCheckInType;
    }

    public int getIsCheckInId() {
        return isCheckInId;
    }

    public void setIsCheckInId(int isCheckInId) {
        this.isCheckInId = isCheckInId;
    }

    public String getCheckingMessage() {
        return checkingMessage;
    }

    public void setCheckingMessage(String checkingMessage) {
        this.checkingMessage = checkingMessage;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }
}