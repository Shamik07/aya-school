package in.thinktek.aayaa.viewholder.subscription.clientNote;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ClientReminderNotesAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int rootLayout;

    private int clientNoteId;
    private String title;
    private String description;
    private int isReminder;
    private String reminderDate;

    private String dateCreated;
    private String dateModified;

    private String createdByUserName;
    private int createdByUserHasImage;
    private String createdByUserImageLink;
    private String createdByUserAbb;
    private int reminderSent;

    private int guestSchoolId;
    private String guestSchoolTitle;
    private int guestSchoolHasImage;
    private String guestSchoolImageLink;
    private String guestSchoolAbb;

    private String headerTitle;

    ClientReminderNotesAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ClientReminderNotesAbstractModelItem) {
            ClientReminderNotesAbstractModelItem inItem = (ClientReminderNotesAbstractModelItem) inObject;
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

    public int getClientNoteId() {
        return clientNoteId;
    }

    public void setClientNoteId(int clientNoteId) {
        this.clientNoteId = clientNoteId;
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

    public int getIsReminder() {
        return isReminder;
    }

    public void setIsReminder(int isReminder) {
        this.isReminder = isReminder;
    }

    public String getReminderDate() {
        return reminderDate;
    }

    public void setReminderDate(String reminderDate) {
        this.reminderDate = reminderDate;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }

    public String getDateModified() {
        return dateModified;
    }

    public void setDateModified(String dateModified) {
        this.dateModified = dateModified;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public void setCreatedByUserName(String createdByUserName) {
        this.createdByUserName = createdByUserName;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public void setCreatedByUserHasImage(int createdByUserHasImage) {
        this.createdByUserHasImage = createdByUserHasImage;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public void setCreatedByUserImageLink(String createdByUserImageLink) {
        this.createdByUserImageLink = createdByUserImageLink;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public void setCreatedByUserAbb(String createdByUserAbb) {
        this.createdByUserAbb = createdByUserAbb;
    }

    public int getReminderSent() {
        return reminderSent;
    }

    public void setReminderSent(int reminderSent) {
        this.reminderSent = reminderSent;
    }

    public int getGuestSchoolId() {
        return guestSchoolId;
    }

    public void setGuestSchoolId(int guestSchoolId) {
        this.guestSchoolId = guestSchoolId;
    }

    public String getGuestSchoolTitle() {
        return guestSchoolTitle;
    }

    public void setGuestSchoolTitle(String guestSchoolTitle) {
        this.guestSchoolTitle = guestSchoolTitle;
    }

    public int getGuestSchoolHasImage() {
        return guestSchoolHasImage;
    }

    public void setGuestSchoolHasImage(int guestSchoolHasImage) {
        this.guestSchoolHasImage = guestSchoolHasImage;
    }

    public String getGuestSchoolImageLink() {
        return guestSchoolImageLink;
    }

    public void setGuestSchoolImageLink(String guestSchoolImageLink) {
        this.guestSchoolImageLink = guestSchoolImageLink;
    }

    public String getGuestSchoolAbb() {
        return guestSchoolAbb;
    }

    public void setGuestSchoolAbb(String guestSchoolAbb) {
        this.guestSchoolAbb = guestSchoolAbb;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }
}