package in.thinktek.aayaa.viewholder.tAndA;

import java.util.List;
import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.model.lists.tAndA.TandAWeeksAttendanceDaysModel;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class TandAWeeksAttendanceAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int tandAWeeksAttendanceRootLayout;
    private String tandAWeeksAttendanceHeaderType;
    private List<TandAWeeksAttendanceDaysModel> tAndAWeeksAttendanceDaysModel;

    TandAWeeksAttendanceAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof TandAWeeksAttendanceAbstractModelItem) {
            TandAWeeksAttendanceAbstractModelItem inItem = (TandAWeeksAttendanceAbstractModelItem) inObject;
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

    int getTandAWeeksAttendanceRootLayout() {
        return tandAWeeksAttendanceRootLayout;
    }

    public void setTandAWeeksAttendanceRootLayout(int tandAWeeksAttendanceRootLayout) {
        this.tandAWeeksAttendanceRootLayout = tandAWeeksAttendanceRootLayout;
    }

    String getTandAWeeksAttendanceHeaderType() {
        return tandAWeeksAttendanceHeaderType;
    }

    public void setTandAWeeksAttendanceHeaderType(String tandAWeeksAttendanceHeaderType) {
        this.tandAWeeksAttendanceHeaderType = tandAWeeksAttendanceHeaderType;
    }

    List<TandAWeeksAttendanceDaysModel> gettAndAWeeksAttendanceDaysModel() {
        return tAndAWeeksAttendanceDaysModel;
    }

    public void settAndAWeeksAttendanceDaysModel(List<TandAWeeksAttendanceDaysModel> tAndAWeeksAttendanceDaysModel) {
        this.tAndAWeeksAttendanceDaysModel = tAndAWeeksAttendanceDaysModel;
    }
}