package in.thinktek.aayaa.viewholder.select;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class SelectAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int selectId;
    private int selectRootLayout;
    private int selectAdapterPosition;
    private String selectName;
    private int selectHasImage;
    private String selectImageLink;
    private String selectAbb;
    private String selectDescription;
    private String selectUserSubAccountType;
    private int selectUserIsOnline;
    private int selectAttendanceToday;
    private boolean selectHasExtras;

    SelectAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof SelectAbstractModelItem) {
            SelectAbstractModelItem inItem = (SelectAbstractModelItem) inObject;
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

    int getSelectId() {
        return selectId;
    }

    public void setSelectId(int selectId) {
        this.selectId = selectId;
    }

    int getSelectRootLayout() {
        return selectRootLayout;
    }

    public void setSelectRootLayout(int selectRootLayout) {
        this.selectRootLayout = selectRootLayout;
    }

    public int getSelectAdapterPosition() {
        return selectAdapterPosition;
    }

    void setSelectAdapterPosition(int selectAdapterPosition) {
        this.selectAdapterPosition = selectAdapterPosition;
    }

    String getSelectName() {
        return selectName;
    }

    public void setSelectName(String selectName) {
        this.selectName = selectName;
    }

    public int getSelectHasImage() {
        return selectHasImage;
    }

    public void setSelectHasImage(int selectHasImage) {
        this.selectHasImage = selectHasImage;
    }

    String getSelectImageLink() {
        return selectImageLink;
    }

    public void setSelectImageLink(String selectImageLink) {
        this.selectImageLink = selectImageLink;
    }

    String getSelectAbb() {
        return selectAbb;
    }

    public void setSelectAbb(String selectAbb) {
        this.selectAbb = selectAbb;
    }

    String getSelectDescription() {
        return selectDescription;
    }

    public void setSelectDescription(String selectDescription) {
        this.selectDescription = selectDescription;
    }

    public String getSelectUserSubAccountType() {
        return selectUserSubAccountType;
    }

    public void setSelectUserSubAccountType(String selectUserSubAccountType) {
        this.selectUserSubAccountType = selectUserSubAccountType;
    }

    public int getSelectUserIsOnline() {
        return selectUserIsOnline;
    }

    public void setSelectUserIsOnline(int selectUserIsOnline) {
        this.selectUserIsOnline = selectUserIsOnline;
    }

    public int getSelectAttendanceToday() {
        return selectAttendanceToday;
    }

    public void setSelectAttendanceToday(int selectAttendanceToday) {
        this.selectAttendanceToday = selectAttendanceToday;
    }

    public boolean isSelectHasExtras() {
        return selectHasExtras;
    }

    public void setSelectHasExtras(boolean selectHasExtras) {
        this.selectHasExtras = selectHasExtras;
    }
}