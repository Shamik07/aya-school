package in.thinktek.aayaa.model.lists.subscription;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ClientNotesModel {
    @SerializedName("1")
    private final int clientNoteId;

    @SerializedName("2")
    private final String title;
    @SerializedName("3")
    private final String description;

    @SerializedName("4")
    private final int isReminder;
    @SerializedName("5")
    private final String reminderDate;
    @SerializedName("6")
    private final String dateCreated;
    @SerializedName("7")
    private final String dateModified;

    @SerializedName("8")
    private final String createdByUserName;
    @SerializedName("9")
    private final int createdByUserHasImage;
    @SerializedName("a")
    private final String createdByUserImageLink;
    @SerializedName("b")
    private final String createdByUserAbb;

    @SerializedName("c")
    private final int reminderSent;

    @SerializedName("d")
    private final String guestSchoolTitle;
    @SerializedName("e")
    private final int guestSchoolHasImage;
    @SerializedName("f")
    private final String guestSchoolImageLink;
    @SerializedName("g")
    private final String guestSchoolAbb;
    @SerializedName("h")
    private final int guestSchoolId;

    public ClientNotesModel(int clientNoteId, String title, String description,
                            int isReminder, String reminderDate, String dateCreated,
                            String dateModified, String createdByUserName, int createdByUserHasImage,
                            String createdByUserImageLink, String createdByUserAbb, int reminderSent,
                            String guestSchoolTitle, int guestSchoolHasImage, String guestSchoolImageLink,
                            String guestSchoolAbb, int guestSchoolId) {
        this.clientNoteId = clientNoteId;
        this.title = title;
        this.description = description;
        this.isReminder = isReminder;
        this.reminderDate = reminderDate;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.reminderSent = reminderSent;
        this.guestSchoolTitle = guestSchoolTitle;
        this.guestSchoolHasImage = guestSchoolHasImage;
        this.guestSchoolImageLink = guestSchoolImageLink;
        this.guestSchoolAbb = guestSchoolAbb;
        this.guestSchoolId = guestSchoolId;
    }

    public int getClientNoteId() {
        return clientNoteId;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public int getIsReminder() {
        return isReminder;
    }

    public String getReminderDate() {
        return reminderDate;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getDateModified() {
        return dateModified;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public int getReminderSent() {
        return reminderSent;
    }

    public String getGuestSchoolTitle() {
        return guestSchoolTitle;
    }

    public int getGuestSchoolHasImage() {
        return guestSchoolHasImage;
    }

    public String getGuestSchoolImageLink() {
        return guestSchoolImageLink;
    }

    public String getGuestSchoolAbb() {
        return guestSchoolAbb;
    }

    public int getGuestSchoolId() {
        return guestSchoolId;
    }
}
