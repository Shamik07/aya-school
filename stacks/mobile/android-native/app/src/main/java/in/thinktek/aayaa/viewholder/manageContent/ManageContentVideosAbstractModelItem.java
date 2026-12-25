package in.thinktek.aayaa.viewholder.manageContent;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class ManageContentVideosAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int manageContentVideosRootLayout;
    private int manageContentVideosAdapterPosition;
    private int manageContentVideoId;
    private String manageContentVideoTitle;
    private String manageContentVideoDescription;
    private String manageContentVideoImageLink;
    private String manageContentVideoLink;
    private String manageContentVideoAuthor;
    private String manageContentVideoDuration;
    private int manageContentVideoIsPublic;
    private int manageContentVideoClickCount;
    private String manageContentVideoYoutubeId;

    private String manageContentVideoSubjectTitle;

    private String manageContentVideoSchoolTitle;

    private String dateCreated;

    ManageContentVideosAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof ManageContentVideosAbstractModelItem) {
            ManageContentVideosAbstractModelItem inItem = (ManageContentVideosAbstractModelItem) inObject;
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

    public int getManageContentVideosRootLayout() {
        return manageContentVideosRootLayout;
    }

    public void setManageContentVideosRootLayout(int manageContentVideosRootLayout) {
        this.manageContentVideosRootLayout = manageContentVideosRootLayout;
    }

    public int getManageContentVideosAdapterPosition() {
        return manageContentVideosAdapterPosition;
    }

    public void setManageContentVideosAdapterPosition(int manageContentVideosAdapterPosition) {
        this.manageContentVideosAdapterPosition = manageContentVideosAdapterPosition;
    }

    public int getManageContentVideoId() {
        return manageContentVideoId;
    }

    public void setManageContentVideoId(int manageContentVideoId) {
        this.manageContentVideoId = manageContentVideoId;
    }

    public String getManageContentVideoTitle() {
        return manageContentVideoTitle;
    }

    public void setManageContentVideoTitle(String manageContentVideoTitle) {
        this.manageContentVideoTitle = manageContentVideoTitle;
    }

    public String getManageContentVideoDescription() {
        return manageContentVideoDescription;
    }

    public void setManageContentVideoDescription(String manageContentVideoDescription) {
        this.manageContentVideoDescription = manageContentVideoDescription;
    }

    public String getManageContentVideoImageLink() {
        return manageContentVideoImageLink;
    }

    public void setManageContentVideoImageLink(String manageContentVideoImageLink) {
        this.manageContentVideoImageLink = manageContentVideoImageLink;
    }

    public String getManageContentVideoLink() {
        return manageContentVideoLink;
    }

    public void setManageContentVideoLink(String manageContentVideoLink) {
        this.manageContentVideoLink = manageContentVideoLink;
    }

    public String getManageContentVideoAuthor() {
        return manageContentVideoAuthor;
    }

    public void setManageContentVideoAuthor(String manageContentVideoAuthor) {
        this.manageContentVideoAuthor = manageContentVideoAuthor;
    }

    public String getManageContentVideoDuration() {
        return manageContentVideoDuration;
    }

    public void setManageContentVideoDuration(String manageContentVideoDuration) {
        this.manageContentVideoDuration = manageContentVideoDuration;
    }

    public int getManageContentVideoIsPublic() {
        return manageContentVideoIsPublic;
    }

    public void setManageContentVideoIsPublic(int manageContentVideoIsPublic) {
        this.manageContentVideoIsPublic = manageContentVideoIsPublic;
    }

    public String getManageContentVideoYoutubeId() {
        return manageContentVideoYoutubeId;
    }

    public void setManageContentVideoYoutubeId(String manageContentVideoYoutubeId) {
        this.manageContentVideoYoutubeId = manageContentVideoYoutubeId;
    }

    public int getManageContentVideoClickCount() {
        return manageContentVideoClickCount;
    }

    public void setManageContentVideoClickCount(int manageContentVideoClickCount) {
        this.manageContentVideoClickCount = manageContentVideoClickCount;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public void setDateCreated(String dateCreated) {
        this.dateCreated = dateCreated;
    }

    public String getManageContentVideoSubjectTitle() {
        return manageContentVideoSubjectTitle;
    }

    public void setManageContentVideoSubjectTitle(String manageContentVideoSubjectTitle) {
        this.manageContentVideoSubjectTitle = manageContentVideoSubjectTitle;
    }

    public String getManageContentVideoSchoolTitle() {
        return manageContentVideoSchoolTitle;
    }

    public void setManageContentVideoSchoolTitle(String manageContentVideoSchoolTitle) {
        this.manageContentVideoSchoolTitle = manageContentVideoSchoolTitle;
    }
}