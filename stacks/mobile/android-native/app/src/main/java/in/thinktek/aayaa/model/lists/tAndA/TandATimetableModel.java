package in.thinktek.aayaa.model.lists.tAndA;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * Created by Shamik on 29-09-2017.
 */

public class TandATimetableModel {
    @SerializedName("1")
    private final int numberOfLectures;
    @SerializedName("2")
    private final int isAHoliday;
    @SerializedName("3")
    private final String holidayTitle;
    @SerializedName("4")
    private final String holidayFrom;
    @SerializedName("5")
    private final String holidayTo;
    @SerializedName("6")
    private final String holidayDescription;
    @SerializedName("7")
    private final int holidayHasImage;
    @SerializedName("8")
    private final String holidayImageLink;
    @SerializedName("9")
    private final int hasLectureChat;
    @SerializedName("a")
    private final String lectureChatRoom;
    @SerializedName("b") // SessionId in MySql
    private final int lectureId;
    @SerializedName("c")
    private final List<TandATimetableLecturesModel> listOfTandATimetableLecturesModel;
    @SerializedName("d")
    private final int videoLectureStatus; // 0 = no video lecture, 1 = video lecture started, 2 video lecture not started
    @SerializedName("e")
    private final int videoLectureQuizStatus;  // 0 = no video lecture, 1 = video lecture started, 2 video lecture not started, 3 over, view leaderboard


    public TandATimetableModel(int numberOfLectures, int isAHoliday, String holidayTitle, String holidayFrom, String holidayTo,
                               String holidayDescription, int holidayHasImage, String holidayImageLink, int hasLectureChat, String lectureChatRoom,
                               int lectureId, List<TandATimetableLecturesModel> listOfTandATimetableLecturesModel,
                               int videoLectureStatus, int videoLectureQuizStatus) {
        this.numberOfLectures = numberOfLectures;
        this.isAHoliday = isAHoliday;
        this.holidayTitle = holidayTitle;
        this.holidayFrom = holidayFrom;
        this.holidayTo = holidayTo;
        this.holidayDescription = holidayDescription;
        this.holidayHasImage = holidayHasImage;
        this.holidayImageLink = holidayImageLink;
        this.hasLectureChat = hasLectureChat;
        this.lectureChatRoom = lectureChatRoom;
        this.lectureId = lectureId;
        this.listOfTandATimetableLecturesModel = listOfTandATimetableLecturesModel;
        this.videoLectureStatus = videoLectureStatus;
        this.videoLectureQuizStatus = videoLectureQuizStatus;
    }

    public int getNumberOfLectures() {
        return numberOfLectures;
    }

    public List<TandATimetableLecturesModel> getListOfTandATimetableLecturesModel() {
        return listOfTandATimetableLecturesModel;
    }

    public int getIsAHoliday() {
        return isAHoliday;
    }

    public String getHolidayTitle() {
        return holidayTitle;
    }

    public String getHolidayFrom() {
        return holidayFrom;
    }

    public String getHolidayTo() {
        return holidayTo;
    }

    public String getHolidayDescription() {
        return holidayDescription;
    }

    public int getHolidayHasImage() {
        return holidayHasImage;
    }

    public String getHolidayImageLink() {
        return holidayImageLink;
    }

    public int getHasLectureChat() {
        return hasLectureChat;
    }

    public String getLectureChatRoom() {
        return lectureChatRoom;
    }

    public int getLectureId() {
        return lectureId;
    }

    public int getVideoLectureStatus() {
        return videoLectureStatus;
    }

    public int getVideoLectureQuizStatus() {
        return videoLectureQuizStatus;
    }
}
