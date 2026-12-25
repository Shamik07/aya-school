package in.thinktek.aayaa.viewholder.manageSchools;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ManageSchoolsPrimeSchoolsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int manageSchoolsPrimeSchoolRootLayout;
    private int manageSchoolsPrimeSchoolAdapterPosition;

    private int primeSchoolId;
    private int isCoaching;
    private String schoolAbb;
    private int schoolHasImage;
    private String schoolImageLink;
    private String schoolLocalAddress;
    private String schoolTitle;
    private String streamName;

    private int isActive;

    private String reasonForDeactivation;
    private String referenceContactName;
    private String referenceContactPhoneNumber;
    private String dateCreated;

    private String manageSchoolsPrimeSchoolHeaderType;

    ManageSchoolsPrimeSchoolsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ManageSchoolsPrimeSchoolsAbstractModelItem) {
            ManageSchoolsPrimeSchoolsAbstractModelItem inItem = (ManageSchoolsPrimeSchoolsAbstractModelItem) inObject;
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


    public int getManageSchoolsPrimeSchoolRootLayout() {
        return manageSchoolsPrimeSchoolRootLayout;
    }

    public void setManageSchoolsPrimeSchoolRootLayout(int manageSchoolsPrimeSchoolRootLayout) {
        this.manageSchoolsPrimeSchoolRootLayout = manageSchoolsPrimeSchoolRootLayout;
    }

    public int getManageSchoolsPrimeSchoolAdapterPosition() {
        return manageSchoolsPrimeSchoolAdapterPosition;
    }

    public void setManageSchoolsPrimeSchoolAdapterPosition(int manageSchoolsPrimeSchoolAdapterPosition) {
        this.manageSchoolsPrimeSchoolAdapterPosition = manageSchoolsPrimeSchoolAdapterPosition;
    }

    public int getPrimeSchoolId() {
        return primeSchoolId;
    }

    public void setPrimeSchoolId(int primeSchoolId) {
        this.primeSchoolId = primeSchoolId;
    }

    public int getIsCoaching() {
        return isCoaching;
    }

    public void setIsCoaching(int isCoaching) {
        this.isCoaching = isCoaching;
    }

    public String getSchoolAbb() {
        return schoolAbb;
    }

    public void setSchoolAbb(String schoolAbb) {
        this.schoolAbb = schoolAbb;
    }

    public int getSchoolHasImage() {
        return schoolHasImage;
    }

    public void setSchoolHasImage(int schoolHasImage) {
        this.schoolHasImage = schoolHasImage;
    }

    public String getSchoolImageLink() {
        return schoolImageLink;
    }

    public void setSchoolImageLink(String schoolImageLink) {
        this.schoolImageLink = schoolImageLink;
    }

    public String getSchoolLocalAddress() {
        return schoolLocalAddress;
    }

    public void setSchoolLocalAddress(String schoolLocalAddress) {
        this.schoolLocalAddress = schoolLocalAddress;
    }

    public String getSchoolTitle() {
        return schoolTitle;
    }

    public void setSchoolTitle(String schoolTitle) {
        this.schoolTitle = schoolTitle;
    }

    public String getStreamName() {
        return streamName;
    }

    public void setStreamName(String streamName) {
        this.streamName = streamName;
    }

    public int getIsActive() {
        return isActive;
    }

    public void setIsActive(int isActive) {
        this.isActive = isActive;
    }

    public String getReasonForDeactivation() {
        return reasonForDeactivation;
    }

    public void setReasonForDeactivation(String reasonForDeactivation) {
        this.reasonForDeactivation = reasonForDeactivation;
    }

    public String getReferenceContactName() {
        return referenceContactName;
    }

    public void setReferenceContactName(String referenceContactName) {
        this.referenceContactName = referenceContactName;
    }

    public String getReferenceContactPhoneNumber() {
        return referenceContactPhoneNumber;
    }

    public void setReferenceContactPhoneNumber(String referenceContactPhoneNumber) {
        this.referenceContactPhoneNumber = referenceContactPhoneNumber;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }

    public String getManageSchoolsPrimeSchoolHeaderType() {
        return manageSchoolsPrimeSchoolHeaderType;
    }

    public void setManageSchoolsPrimeSchoolHeaderType(String manageSchoolsPrimeSchoolHeaderType) {
        this.manageSchoolsPrimeSchoolHeaderType = manageSchoolsPrimeSchoolHeaderType;
    }
}