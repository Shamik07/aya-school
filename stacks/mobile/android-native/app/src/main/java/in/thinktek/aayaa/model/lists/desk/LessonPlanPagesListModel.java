package in.thinktek.aayaa.model.lists.desk;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 29-09-2017.
 */

public class LessonPlanPagesListModel {
    @SerializedName("1")
    private final int lessonPlanPageId;

    @SerializedName("2")
    private final int hasImage;
    @SerializedName("3")
    private final String imageLink;
    @SerializedName("4")
    private final int hasText;
    @SerializedName("5")
    private final String text;

    @SerializedName("6")
    private final int isDeleted;
    @SerializedName("7")
    private final String dateCreatedTag;
    @SerializedName("8")
    private final int isCreator;

    public LessonPlanPagesListModel(int lessonPlanPageId, int hasImage,
                                    String imageLink, int hasText, String text,
                                    int isDeleted, String dateCreatedTag,
                                    int isCreator) {
        this.lessonPlanPageId = lessonPlanPageId;
        this.hasImage = hasImage;
        this.imageLink = imageLink;
        this.hasText = hasText;
        this.text = text;
        this.isDeleted = isDeleted;
        this.dateCreatedTag = dateCreatedTag;
        this.isCreator = isCreator;
    }

    public int getLessonPlanPageId() {
        return lessonPlanPageId;
    }

    public int getHasImage() {
        return hasImage;
    }

    public String getImageLink() {
        return imageLink;
    }

    public int getHasText() {
        return hasText;
    }

    public String getText() {
        return text;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public String getDateCreatedTag() {
        return dateCreatedTag;
    }

    public int getIsCreator() {
        return isCreator;
    }
}
