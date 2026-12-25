package in.thinktek.aayaa.model.lists;

import com.google.gson.annotations.SerializedName;

/**
 * Created by Shamik on 27-09-2017.
 */

public class ChaptersModel {
    @SerializedName("0")
    private final int examPracticeChapterId;
    @SerializedName("1")
    private final int chapterId;
    @SerializedName("2")
    private final String chapterTitle;
    @SerializedName("3")
    private final String chapterNumber;
    @SerializedName("4")
    private final String chapterDescription;

    public ChaptersModel(int examPracticeChapterId, int chapterId, String chapterTitle,
                         String chapterNumber, String chapterDescription) {
        this.examPracticeChapterId = examPracticeChapterId;
        this.chapterId = chapterId;
        this.chapterTitle = chapterTitle;
        this.chapterNumber = chapterNumber;
        this.chapterDescription = chapterDescription;
    }

    public int getChapterId() {
        return chapterId;
    }

    public String getChapterTitle() {
        return chapterTitle;
    }

    public String getChapterNumber() {
        return chapterNumber;
    }

    public String getChapterDescription() {
        return chapterDescription;
    }

    public int getExamPracticeChapterId() {
        return examPracticeChapterId;
    }
}
