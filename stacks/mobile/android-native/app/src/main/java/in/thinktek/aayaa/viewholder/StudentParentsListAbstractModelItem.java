package in.thinktek.aayaa.viewholder;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class StudentParentsListAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int rootLayout;
    private int adapterPosition;

    private int guardianId;
    private int guardianUserPrimeId;
    private String guardianName;
    private int guardianHasImage;
    private String guardianImageLink;
    private String guardianAbb;
    private int appActivated;
    private String guardianUserSubAccountType;
    private String guardianPhoneNumber;
    private String guardianEmail;

    StudentParentsListAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof StudentParentsListAbstractModelItem) {
            StudentParentsListAbstractModelItem inItem = (StudentParentsListAbstractModelItem) inObject;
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

    public int getAdapterPosition() {
        return adapterPosition;
    }

    public void setAdapterPosition(int adapterPosition) {
        this.adapterPosition = adapterPosition;
    }

    public int getGuardianId() {
        return guardianId;
    }

    public void setGuardianId(int guardianId) {
        this.guardianId = guardianId;
    }

    public int getGuardianUserPrimeId() {
        return guardianUserPrimeId;
    }

    public void setGuardianUserPrimeId(int guardianUserPrimeId) {
        this.guardianUserPrimeId = guardianUserPrimeId;
    }

    public String getGuardianName() {
        return guardianName;
    }

    public void setGuardianName(String guardianName) {
        this.guardianName = guardianName;
    }

    public int getGuardianHasImage() {
        return guardianHasImage;
    }

    public void setGuardianHasImage(int guardianHasImage) {
        this.guardianHasImage = guardianHasImage;
    }

    public String getGuardianImageLink() {
        return guardianImageLink;
    }

    public void setGuardianImageLink(String guardianImageLink) {
        this.guardianImageLink = guardianImageLink;
    }

    public String getGuardianAbb() {
        return guardianAbb;
    }

    public void setGuardianAbb(String guardianAbb) {
        this.guardianAbb = guardianAbb;
    }

    public int getAppActivated() {
        return appActivated;
    }

    public void setAppActivated(int appActivated) {
        this.appActivated = appActivated;
    }

    public String getGuardianUserSubAccountType() {
        return guardianUserSubAccountType;
    }

    public void setGuardianUserSubAccountType(String guardianUserSubAccountType) {
        this.guardianUserSubAccountType = guardianUserSubAccountType;
    }

    public String getGuardianPhoneNumber() {
        return guardianPhoneNumber;
    }

    public void setGuardianPhoneNumber(String guardianPhoneNumber) {
        this.guardianPhoneNumber = guardianPhoneNumber;
    }

    public String getGuardianEmail() {
        return guardianEmail;
    }

    public void setGuardianEmail(String guardianEmail) {
        this.guardianEmail = guardianEmail;
    }
}