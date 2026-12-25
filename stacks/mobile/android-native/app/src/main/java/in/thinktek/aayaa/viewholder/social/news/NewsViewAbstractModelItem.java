package in.thinktek.aayaa.viewholder.social.news;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class NewsViewAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int newsRootLayout;
    private int newsAdapterPosition;
    private int newsPublishedId;
    private int isCreator;
    private int hasLiked;
    private int hasViewed;
    private int hasCommented;
    private int isMute;
    private int hasFav;
    private String articleHeadline;
    private String articleHeadlineImageLink;
    private String room;
    public String studentName;
    private String studentUserSubAccountType;
    private int studentHasImage;
    private String studentImageLink;
    public String studentAbb;
    public String schoolName;
    private String className;
    private String divName;
    private int likeCount;
    private int commentCount;
    private String datePublished;
    private String newsType;

    private int isPublished = 1;
    private int isReviewed;
    private int isSubmitted;
    private int headerType;
    private boolean hasFloatingHeadline = true;
    private int newsId;
    private int studentIsOnline;
    private int studentId;
    private int studentUserPrimeId;

    private int canReview;
    private String reviewText;

    private View coordinatorLayout;

    NewsViewAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof NewsViewAbstractModelItem) {
            NewsViewAbstractModelItem inItem = (NewsViewAbstractModelItem) inObject;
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

    int getNewsRootLayout() {
        return newsRootLayout;
    }

    public void setNewsRootLayout(int newsRootLayout) {
        this.newsRootLayout = newsRootLayout;
    }

    int getNewsPublishedId() {
        return newsPublishedId;
    }

    public void setNewsPublishedId(int newsPublishedId) {
        this.newsPublishedId = newsPublishedId;
    }

    public int getIsCreator() {
        return isCreator;
    }

    public void setIsCreator(int isCreator) {
        this.isCreator = isCreator;
    }

    public int getHasLiked() {
        return hasLiked;
    }

    public void setHasLiked(int hasLiked) {
        this.hasLiked = hasLiked;
    }

    public int getHasViewed() {
        return hasViewed;
    }

    public void setHasViewed(int hasViewed) {
        this.hasViewed = hasViewed;
    }

    public int getHasCommented() {
        return hasCommented;
    }

    public void setHasCommented(int hasCommented) {
        this.hasCommented = hasCommented;
    }

    public int getIsMute() {
        return isMute;
    }

    public void setIsMute(int isMute) {
        this.isMute = isMute;
    }

    public int getHasFav() {
        return hasFav;
    }

    public void setHasFav(int hasFav) {
        this.hasFav = hasFav;
    }

    public String getArticleHeadline() {
        return articleHeadline;
    }

    public void setArticleHeadline(String articleHeadline) {
        this.articleHeadline = articleHeadline;
    }

    public String getArticleHeadlineImageLink() {
        return articleHeadlineImageLink;
    }

    public void setArticleHeadlineImageLink(String articleHeadlineImageLink) {
        this.articleHeadlineImageLink = articleHeadlineImageLink;
    }

    public String getRoom() {
        return room;
    }

    public void setRoom(String room) {
        this.room = room;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public void setStudentUserSubAccountType(String studentUserSubAccountType) {
        this.studentUserSubAccountType = studentUserSubAccountType;
    }

    public int getStudentHasImage() {
        return studentHasImage;
    }

    public void setStudentHasImage(int studentHasImage) {
        this.studentHasImage = studentHasImage;
    }

    public String getStudentImageLink() {
        return studentImageLink;
    }

    public void setStudentImageLink(String studentImageLink) {
        this.studentImageLink = studentImageLink;
    }

    public String getStudentAbb() {
        return studentAbb;
    }

    public void setStudentAbb(String studentAbb) {
        this.studentAbb = studentAbb;
    }

    public String getSchoolName() {
        return schoolName;
    }

    public void setSchoolName(String schoolName) {
        this.schoolName = schoolName;
    }

    public String getClassName() {
        return className;
    }

    public void setClassName(String className) {
        this.className = className;
    }

    public String getDivName() {
        return divName;
    }

    public void setDivName(String divName) {
        this.divName = divName;
    }

    public int getLikeCount() {
        return likeCount;
    }

    public void setLikeCount(int likeCount) {
        this.likeCount = likeCount;
    }

    public int getCommentCount() {
        return commentCount;
    }

    public void setCommentCount(int commentCount) {
        this.commentCount = commentCount;
    }

    public String getDatePublished() {
        return datePublished;
    }

    public void setDatePublished(String datePublished) {
        this.datePublished = datePublished;
    }

    public String getNewsType() {
        return newsType;
    }

    public void setNewsType(String newsType) {
        this.newsType = newsType;
    }

    public int getIsPublished() {
        return isPublished;
    }

    public void setIsPublished(int isPublished) {
        this.isPublished = isPublished;
    }

    public int getIsReviewed() {
        return isReviewed;
    }

    public void setIsReviewed(int isReviewed) {
        this.isReviewed = isReviewed;
    }

    public int getIsSubmitted() {
        return isSubmitted;
    }

    public void setIsSubmitted(int isSubmitted) {
        this.isSubmitted = isSubmitted;
    }

    public int getHeaderType() {
        return headerType;
    }

    public void setHeaderType(int headerType) {
        this.headerType = headerType;
    }

    public boolean getHasFloatingHeadline() {
        return hasFloatingHeadline;
    }

    public void setHasFloatingHeadline(boolean hasFloatingHeadline) {
        this.hasFloatingHeadline = hasFloatingHeadline;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }

    public int getNewsId() {
        return newsId;
    }

    public void setNewsId(int newsId) {
        this.newsId = newsId;
    }

    public int getStudentIsOnline() {
        return studentIsOnline;
    }

    public void setStudentIsOnline(int studentIsOnline) {
        this.studentIsOnline = studentIsOnline;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getStudentUserPrimeId() {
        return studentUserPrimeId;
    }

    public void setStudentUserPrimeId(int studentUserPrimeId) {
        this.studentUserPrimeId = studentUserPrimeId;
    }

    public int getCanReview() {
        return canReview;
    }

    public void setCanReview(int canReview) {
        this.canReview = canReview;
    }

    public String getReviewText() {
        return reviewText;
    }

    public void setReviewText(String reviewText) {
        this.reviewText = reviewText;
    }
}