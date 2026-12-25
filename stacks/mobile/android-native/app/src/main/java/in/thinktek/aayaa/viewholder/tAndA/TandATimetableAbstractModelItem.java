package in.thinktek.aayaa.viewholder.tAndA;

import android.view.View;

import java.util.List;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.model.lists.tAndA.TandATimetableLecturesModel;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class TandATimetableAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int tAndATimetableRootLayout;
    private String tAndATimetableHeaderType;
    private int tAndANumberOfLectures;

    private int isAHoliday;
    private String holidayTitle;
    private String holidayFrom;
    private String holidayTo;
    private String holidayDescription;
    private int holidayHasImage;
    private String holidayImageLink;

    private int hasLectureChat;
    private String lectureChatRoom;
    private int lectureId;

    private int videoLectureStatus;
    private int videoLectureQuizStatus;

    private List<TandATimetableLecturesModel> tAndATimetableLecturesModel;

    private View coordinatorLayout;

    TandATimetableAbstractModelItem(String id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof TandATimetableAbstractModelItem) {
            TandATimetableAbstractModelItem inItem = (TandATimetableAbstractModelItem) inObject;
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

    public int gettAndATimetableRootLayout() {
        return tAndATimetableRootLayout;
    }

    public void settAndATimetableRootLayout(int tAndATimetableRootLayout) {
        this.tAndATimetableRootLayout = tAndATimetableRootLayout;
    }

    public String gettAndATimetableHeaderType() {
        return tAndATimetableHeaderType;
    }

    public void settAndATimetableHeaderType(String tAndATimetableHeaderType) {
        this.tAndATimetableHeaderType = tAndATimetableHeaderType;
    }

    public int gettAndANumberOfLectures() {
        return tAndANumberOfLectures;
    }

    public void settAndANumberOfLectures(int tAndANumberOfLectures) {
        this.tAndANumberOfLectures = tAndANumberOfLectures;
    }

    public List<TandATimetableLecturesModel> gettAndATimetableLecturesModel() {
        return tAndATimetableLecturesModel;
    }

    public void settAndATimetableLecturesModel(List<TandATimetableLecturesModel> tAndATimetableLecturesModel) {
        this.tAndATimetableLecturesModel = tAndATimetableLecturesModel;
    }

    public int getIsAHoliday() {
        return isAHoliday;
    }

    public void setIsAHoliday(int isAHoliday) {
        this.isAHoliday = isAHoliday;
    }

    public String getHolidayTitle() {
        return holidayTitle;
    }

    public void setHolidayTitle(String holidayTitle) {
        this.holidayTitle = holidayTitle;
    }

    public String getHolidayFrom() {
        return holidayFrom;
    }

    public void setHolidayFrom(String holidayFrom) {
        this.holidayFrom = holidayFrom;
    }

    public String getHolidayTo() {
        return holidayTo;
    }

    public void setHolidayTo(String holidayTo) {
        this.holidayTo = holidayTo;
    }

    public String getHolidayDescription() {
        return holidayDescription;
    }

    public void setHolidayDescription(String holidayDescription) {
        this.holidayDescription = holidayDescription;
    }

    public int getHolidayHasImage() {
        return holidayHasImage;
    }

    public void setHolidayHasImage(int holidayHasImage) {
        this.holidayHasImage = holidayHasImage;
    }

    public String getHolidayImageLink() {
        return holidayImageLink;
    }

    public void setHolidayImageLink(String holidayImageLink) {
        this.holidayImageLink = holidayImageLink;
    }

    public int getHasLectureChat() {
        return hasLectureChat;
    }

    public void setHasLectureChat(int hasLectureChat) {
        this.hasLectureChat = hasLectureChat;
    }

    public String getLectureChatRoom() {
        return lectureChatRoom;
    }

    public void setLectureChatRoom(String lectureChatRoom) {
        this.lectureChatRoom = lectureChatRoom;
    }

    public int getLectureId() {
        return lectureId;
    }

    public void setLectureId(int lectureId) {
        this.lectureId = lectureId;
    }

    public int getVideoLectureStatus() {
        return videoLectureStatus;
    }

    public void setVideoLectureStatus(int videoLectureStatus) {
        this.videoLectureStatus = videoLectureStatus;
    }

    public int getVideoLectureQuizStatus() {
        return videoLectureQuizStatus;
    }

    public void setVideoLectureQuizStatus(int videoLectureQuizStatus) {
        this.videoLectureQuizStatus = videoLectureQuizStatus;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }
}