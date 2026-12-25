package in.thinktek.aayaa.model.individual.manageContent;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class IndividualLessonPlanModel {
    @SerializedName("1")
    private final int lessonPlanId;
    @SerializedName("2")
    private final String title;
    @SerializedName("3")
    private final int isPublic;
    
    @SerializedName("4")
    private final int chapterId;
    @SerializedName("5")
    private final String chapterName;
    @SerializedName("6")
    private final String chapterAbb;
    @SerializedName("7")
    private final int chapterHasImage;
    @SerializedName("8")
    private final String chapterImageLink;

    @SerializedName("9")
    private final int subjectId;
    @SerializedName("a")
    private final String subjectTitle;
    @SerializedName("b")
    private final int subjectHasImage;
    @SerializedName("c")
    private final String subjectImageLink;
    @SerializedName("d")
    private final String subjectAbb;

    @SerializedName("e")
    private final int isDeleted;
    @SerializedName("f")
    private final String createdByUserName;
    @SerializedName("g")
    private final int createdByUserHasImage;
    @SerializedName("h")
    private final String createdByUserSubAccountType;
    @SerializedName("i")
    private final String createdByUserImageLink;
    @SerializedName("j")
    private final String createdByUserAbb;
    @SerializedName("k")
    private final String createdByUserDescription;
    @SerializedName("l")
    private final String dateCreated;
    @SerializedName("m")
    private final String dateModified;
    
    @SerializedName("n")
    private final int isCreator;

    public IndividualLessonPlanModel(int lessonPlanId, String title, int isPublic,
                                     int chapterId, String chapterName, String chapterAbb,
                                     int chapterHasImage, String chapterImageLink,
                                     int subjectId, String subjectTitle, int subjectHasImage,
                                     String subjectImageLink, String subjectAbb,
                                     int isDeleted, String createdByUserName,
                                     int createdByUserHasImage, String createdByUserSubAccountType,
                                     String createdByUserImageLink, String createdByUserAbb,
                                     String createdByUserDescription, String dateCreated,
                                     String dateModified, int isCreator) {
        this.lessonPlanId = lessonPlanId;
        this.title = title;
        this.isPublic = isPublic;
        this.chapterId = chapterId;
        this.chapterName = chapterName;
        this.chapterAbb = chapterAbb;
        this.chapterHasImage = chapterHasImage;
        this.chapterImageLink = chapterImageLink;
        this.subjectId = subjectId;
        this.subjectTitle = subjectTitle;
        this.subjectHasImage = subjectHasImage;
        this.subjectImageLink = subjectImageLink;
        this.subjectAbb = subjectAbb;
        this.isDeleted = isDeleted;
        this.createdByUserName = createdByUserName;
        this.createdByUserHasImage = createdByUserHasImage;
        this.createdByUserSubAccountType = createdByUserSubAccountType;
        this.createdByUserImageLink = createdByUserImageLink;
        this.createdByUserAbb = createdByUserAbb;
        this.createdByUserDescription = createdByUserDescription;
        this.dateCreated = dateCreated;
        this.dateModified = dateModified;
        this.isCreator = isCreator;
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

    public int getChapterId() {
        return chapterId;
    }

    public String getChapterName() {
        return chapterName;
    }

    public String getChapterAbb() {
        return chapterAbb;
    }

    public int getChapterHasImage() {
        return chapterHasImage;
    }

    public String getChapterImageLink() {
        return chapterImageLink;
    }

    public int getSubjectId() {
        return subjectId;
    }

    public String getSubjectTitle() {
        return subjectTitle;
    }

    public int getSubjectHasImage() {
        return subjectHasImage;
    }

    public String getSubjectImageLink() {
        return subjectImageLink;
    }

    public String getSubjectAbb() {
        return subjectAbb;
    }

    public int getIsDeleted() {
        return isDeleted;
    }

    public String getCreatedByUserName() {
        return createdByUserName;
    }

    public int getCreatedByUserHasImage() {
        return createdByUserHasImage;
    }

    public String getCreatedByUserSubAccountType() {
        return createdByUserSubAccountType;
    }

    public String getCreatedByUserImageLink() {
        return createdByUserImageLink;
    }

    public String getCreatedByUserAbb() {
        return createdByUserAbb;
    }

    public String getCreatedByUserDescription() {
        return createdByUserDescription;
    }

    public String getDateCreated() {
        return dateCreated;
    }

    public String getDateModified() {
        return dateModified;
    }

    public int getIsCreator() {
        return isCreator;
    }
}
