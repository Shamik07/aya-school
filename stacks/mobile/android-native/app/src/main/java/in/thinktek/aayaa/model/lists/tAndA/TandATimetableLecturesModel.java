package in.thinktek.aayaa.model.lists.tAndA;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class TandATimetableLecturesModel {
    @SerializedName("1")
    private final String lectureNumber;
    @SerializedName("2")
    private final int lectureSessionId;
    @SerializedName("3")
    private final String subjectAbb;
    @SerializedName("4")
    private final int lectureState;
    @SerializedName("5")
    private final int teacherHasImage;
    @SerializedName("6")
    private final String teacherImageLink;
    @SerializedName("7")
    private final String teacherAbb;
    @SerializedName("8")
    private final int teacherContactId;
    @SerializedName("9")
    private final int isBreak;

    @SerializedName("a")
    private final String teacherDivisionTag;

    public TandATimetableLecturesModel(String lectureNumber, int lectureSessionId, String subjectAbb,
                                       int lectureState, int teacherHasImage, String teacherImageLink,
                                       String teacherAbb, int teacherContactId, int isBreak,
                                       String teacherDivisionTag) {
        this.lectureNumber = lectureNumber;
        this.lectureSessionId = lectureSessionId;
        this.subjectAbb = subjectAbb;
        this.lectureState = lectureState;
        this.teacherHasImage = teacherHasImage;
        this.teacherImageLink = teacherImageLink;
        this.teacherAbb = teacherAbb;
        this.teacherContactId = teacherContactId;
        this.isBreak = isBreak;
        this.teacherDivisionTag = teacherDivisionTag;
    }

    public String getLectureNumber() {
        return lectureNumber;
    }

    public int getLectureSessionId() {
        return lectureSessionId;
    }

    public String getSubjectAbb() {
        return subjectAbb;
    }

    public int getLectureState() {
        return lectureState;
    }

    public int getTeacherHasImage() {
        return teacherHasImage;
    }

    public String getTeacherImageLink() {
        return teacherImageLink;
    }

    public String getTeacherAbb() {
        return teacherAbb;
    }

    public int getTeacherContactId() {
        return teacherContactId;
    }

    public int getIsBreak() {
        return isBreak;
    }

    public String getTeacherDivisionTag() {
        return teacherDivisionTag;
    }
}
