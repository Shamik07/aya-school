package in.thinktek.aayaa.model.lists.social.news;

import com.google.gson.annotations.SerializedName;

/**
 * Created by shamik on 20-07-2016.
 */

public class NewsViewModel {
    @SerializedName("1")
    private final int newsPublishedId;
    @SerializedName("2")
    private final int isCreator;
    @SerializedName("3")
    private final int hasLiked;
    @SerializedName("4")
    private final int hasViewed;
    @SerializedName("5")
    private final int hasCommented;
    @SerializedName("6")
    private final int isMute;
    @SerializedName("7")
    private final int hasFav;
    @SerializedName("8")
    private final String articleHeadline;
    @SerializedName("9")
    private final String articleHeadlineImageLink;
    @SerializedName("10")
    private final String room;
    @SerializedName("11")
    private final String studentName;
    @SerializedName("12")
    private final String studentUserSubAccountType;
    @SerializedName("13")
    private final int studentHasImage;
    @SerializedName("14")
    private final String studentImageLink;
    @SerializedName("15")
    private final String studentAbb;
    @SerializedName("16")
    private final String schoolName;
    @SerializedName("17")
    private final String className;
    @SerializedName("18")
    private final String divName;
    @SerializedName("19")
    private final int likeCount;
    @SerializedName("20")
    private final int commentCount;
    @SerializedName("21")
    private final String datePublished;

    @SerializedName("a")
    private final int isPublished;
    @SerializedName("b")
    private final int isReviewed;
    @SerializedName("c")
    private final int isSubmitted;
    @SerializedName("d")
    private final int headerType;

    @SerializedName("e")
    private final int newsId;
    @SerializedName("f")
    private final int studentIsOnline;
    @SerializedName("g")
    private final int studentId;
    @SerializedName("h")
    private final int studentUserPrimeId;
    @SerializedName("i")
    private final int canReview;
    @SerializedName("j")
    private final String reviewText;

    public NewsViewModel(int newsPublishedId, int isCreator, int hasLiked,
                         int hasViewed, int hasCommented, int isMute,
                         int hasFav, String articleHeadline, String articleHeadlineImageLink,
                         String room, String studentName, String studentUserSubAccountType,
                         int studentHasImage, String studentImageLink, String studentAbb,
                         String schoolName, String className, String divName,
                         int likeCount, int commentCount, String datePublished,
                         int isPublished, int isReviewed, int isSubmitted,
                         int headerType, int newsId, int studentIsOnline,
                         int studentId, int studentUserPrimeId, int canReview,
                         String reviewText) {
        this.newsPublishedId = newsPublishedId;
        this.isCreator = isCreator;
        this.hasLiked = hasLiked;
        this.hasViewed = hasViewed;
        this.hasCommented = hasCommented;
        this.isMute = isMute;
        this.hasFav = hasFav;
        this.articleHeadline = articleHeadline;
        this.articleHeadlineImageLink = articleHeadlineImageLink;
        this.room = room;
        this.studentName = studentName;
        this.studentUserSubAccountType = studentUserSubAccountType;
        this.studentHasImage = studentHasImage;
        this.studentImageLink = studentImageLink;
        this.studentAbb = studentAbb;
        this.schoolName = schoolName;
        this.className = className;
        this.divName = divName;
        this.likeCount = likeCount;
        this.commentCount = commentCount;
        this.datePublished = datePublished;
        this.isPublished = isPublished;
        this.isReviewed = isReviewed;
        this.isSubmitted = isSubmitted;
        this.headerType = headerType;
        this.newsId = newsId;
        this.studentIsOnline = studentIsOnline;
        this.studentId = studentId;
        this.studentUserPrimeId = studentUserPrimeId;
        this.canReview = canReview;
        this.reviewText = reviewText;
    }

    public int getNewsPublishedId() {
        return newsPublishedId;
    }

    public int getIsCreator() {
        return isCreator;
    }

    public int getHasLiked() {
        return hasLiked;
    }

    public int getHasViewed() {
        return hasViewed;
    }

    public int getHasCommented() {
        return hasCommented;
    }

    public int getIsMute() {
        return isMute;
    }

    public int getHasFav() {
        return hasFav;
    }

    public String getArticleHeadline() {
        return articleHeadline;
    }

    public String getArticleHeadlineImageLink() {
        return articleHeadlineImageLink;
    }

    public String getRoom() {
        return room;
    }

    public String getStudentName() {
        return studentName;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public int getStudentHasImage() {
        return studentHasImage;
    }

    public String getStudentImageLink() {
        return studentImageLink;
    }

    public String getStudentAbb() {
        return studentAbb;
    }

    public String getSchoolName() {
        return schoolName;
    }

    public String getClassName() {
        return className;
    }

    public String getDivName() {
        return divName;
    }

    public int getLikeCount() {
        return likeCount;
    }

    public int getCommentCount() {
        return commentCount;
    }

    public String getDatePublished() {
        return datePublished;
    }

    public int getIsPublished() {
        return isPublished;
    }

    public int getIsReviewed() {
        return isReviewed;
    }

    public int getIsSubmitted() {
        return isSubmitted;
    }

    public int getHeaderType() {
        return headerType;
    }

    public int getNewsId() {
        return newsId;
    }

    public int getStudentIsOnline() {
        return studentIsOnline;
    }

    public int getStudentId() {
        return studentId;
    }

    public int getStudentUserPrimeId() {
        return studentUserPrimeId;
    }

    public int getCanReview() {
        return canReview;
    }

    public String getReviewText() {
        return reviewText;
    }
}
