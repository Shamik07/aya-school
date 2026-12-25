package in.thinktek.aayaa.model.lists.desk;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class LessonPlanListModel {
    @SerializedName("1")
    private final int lessonPlanId;

    @SerializedName("2")
    private final String title;
    @SerializedName("3")
    private final int isPublic;
    @SerializedName("4")
    private final String schoolName;

    @SerializedName("5")
    private final String createdByUserName;
    @SerializedName("6")
    private final int createdByUserHasImage;
    @SerializedName("7")
    private final String createdByUserImageLink;
    @SerializedName("8")
    private final String createdByUserAbb;

    @SerializedName("9")
    private final String dateCreated;
    @SerializedName("a")
    private final String dateCreatedTag;

    @SerializedName("b")
    private final int isCreator;
    @SerializedName("c")
    private final String chapterName;
    @SerializedName("d")
    private final String subjectTitle;

    public LessonPlanListModel(int lessonPlanId, String title, int isPublic,
                               String schoolName, String createdByUserName,
                               int createdByUserHasImage, String createdByUserImageLink,
                               String createdByUserAbb, String dateCreated, String dateCreatedTag,
                               int isCreator, String chapterName, String subjectTitle) {
        this.lessonPlanId = lessonPlanId;
        this.title = title;
        this.isPublic = isPublic;
        this.schoolName = schoolName;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.dateCreated = dateCreated;
        this.dateCreatedTag = dateCreatedTag;
        this.isCreator = isCreator;
        this.chapterName = chapterName;
        this.subjectTitle = subjectTitle;
    }

    public int getLessonPlanId() {
        return lessonPlanId;
    }

    public String getTitle() {
        return title;
    }

    public int getIsPublic() {
        return isPublic;
    }

    public String getSchoolName() {
        return schoolName;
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

    public String getDateCreated() {
        return dateCreated;
    }

    public String getDateCreatedTag() {
        return dateCreatedTag;
    }

    public int getIsCreator() {
        return isCreator;
    }

    public String getChapterName() {
        return chapterName;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }
}
