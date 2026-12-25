package in.thinktek.aayaa.viewholder.manageSchools;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ManageSchoolsGuestSchoolsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int manageSchoolsGuestSchoolId;
    private int manageSchoolsGuestSchoolRootLayout;
    private int manageSchoolsGuestSchoolAdapterPosition;
    private int manageSchoolsGuestSchoolIsPrime;
    private int manageSchoolsGuestSchoolIsCoaching;
    private String manageSchoolsGuestSchoolAbb;
    private int manageSchoolsGuestSchoolHasImage;
    private String manageSchoolsGuestSchoolImageLink;

    private String manageSchoolsGuestSchoolLocalAddress;
    private String manageSchoolsGuestSchoolTitle;

    private String manageSchoolsGuestSchoolStreamName;
    private String manageSchoolsGuestSchoolHeaderType;

    ManageSchoolsGuestSchoolsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ManageSchoolsGuestSchoolsAbstractModelItem) {
            ManageSchoolsGuestSchoolsAbstractModelItem inItem = (ManageSchoolsGuestSchoolsAbstractModelItem) inObject;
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

    int getManageSchoolsGuestSchoolId() {
        return manageSchoolsGuestSchoolId;
    }

    public void setManageSchoolsGuestSchoolId(int manageSchoolsGuestSchoolId) {
        this.manageSchoolsGuestSchoolId = manageSchoolsGuestSchoolId;
    }

    int getManageSchoolsGuestSchoolRootLayout() {
        return manageSchoolsGuestSchoolRootLayout;
    }

    public void setManageSchoolsGuestSchoolRootLayout(int manageSchoolsGuestSchoolRootLayout) {
        this.manageSchoolsGuestSchoolRootLayout = manageSchoolsGuestSchoolRootLayout;
    }

    public int getManageSchoolsGuestSchoolAdapterPosition() {
        return manageSchoolsGuestSchoolAdapterPosition;
    }

    public void setManageSchoolsGuestSchoolAdapterPosition(int manageSchoolsGuestSchoolAdapterPosition) {
        this.manageSchoolsGuestSchoolAdapterPosition = manageSchoolsGuestSchoolAdapterPosition;
    }

    public int getManageSchoolsGuestSchoolIsPrime() {
        return manageSchoolsGuestSchoolIsPrime;
    }

    public void setManageSchoolsGuestSchoolIsPrime(int manageSchoolsGuestSchoolIsPrime) {
        this.manageSchoolsGuestSchoolIsPrime = manageSchoolsGuestSchoolIsPrime;
    }

    public int getManageSchoolsGuestSchoolIsCoaching() {
        return manageSchoolsGuestSchoolIsCoaching;
    }

    public void setManageSchoolsGuestSchoolIsCoaching(int manageSchoolsGuestSchoolIsCoaching) {
        this.manageSchoolsGuestSchoolIsCoaching = manageSchoolsGuestSchoolIsCoaching;
    }

    public String getManageSchoolsGuestSchoolAbb() {
        return manageSchoolsGuestSchoolAbb;
    }

    public void setManageSchoolsGuestSchoolAbb(String manageSchoolsGuestSchoolAbb) {
        this.manageSchoolsGuestSchoolAbb = manageSchoolsGuestSchoolAbb;
    }

    public int getManageSchoolsGuestSchoolHasImage() {
        return manageSchoolsGuestSchoolHasImage;
    }

    public void setManageSchoolsGuestSchoolHasImage(int manageSchoolsGuestSchoolHasImage) {
        this.manageSchoolsGuestSchoolHasImage = manageSchoolsGuestSchoolHasImage;
    }

    public String getManageSchoolsGuestSchoolImageLink() {
        return manageSchoolsGuestSchoolImageLink;
    }

    public void setManageSchoolsGuestSchoolImageLink(String manageSchoolsGuestSchoolImageLink) {
        this.manageSchoolsGuestSchoolImageLink = manageSchoolsGuestSchoolImageLink;
    }

    public String getManageSchoolsGuestSchoolLocalAddress() {
        return manageSchoolsGuestSchoolLocalAddress;
    }

    public void setManageSchoolsGuestSchoolLocalAddress(String manageSchoolsGuestSchoolLocalAddress) {
        this.manageSchoolsGuestSchoolLocalAddress = manageSchoolsGuestSchoolLocalAddress;
    }

    public String getManageSchoolsGuestSchoolTitle() {
        return manageSchoolsGuestSchoolTitle;
    }

    public void setManageSchoolsGuestSchoolTitle(String manageSchoolsGuestSchoolTitle) {
        this.manageSchoolsGuestSchoolTitle = manageSchoolsGuestSchoolTitle;
    }

    public String getManageSchoolsGuestSchoolStreamName() {
        return manageSchoolsGuestSchoolStreamName;
    }

    public void setManageSchoolsGuestSchoolStreamName(String manageSchoolsGuestSchoolStreamName) {
        this.manageSchoolsGuestSchoolStreamName = manageSchoolsGuestSchoolStreamName;
    }

    public String getManageSchoolsGuestSchoolHeaderType() {
        return manageSchoolsGuestSchoolHeaderType;
    }

    public void setManageSchoolsGuestSchoolHeaderType(String manageSchoolsGuestSchoolHeaderType) {
        this.manageSchoolsGuestSchoolHeaderType = manageSchoolsGuestSchoolHeaderType;
    }
}