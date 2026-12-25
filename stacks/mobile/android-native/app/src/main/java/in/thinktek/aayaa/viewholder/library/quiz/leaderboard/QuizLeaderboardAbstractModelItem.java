package in.thinktek.aayaa.viewholder.library.quiz.leaderboard;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class QuizLeaderboardAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int studentId;
    private String rank;
    private int points;
    private int studentUserPrimeId;
    private String studentDivisionSchoolTag;
    private String studentUserSubAccountType;
    private String studentName;
    private int studentHasImage;
    private String studentImageLink;
    private String studentAbb;

    private int isCurrentStudent;
    private int isCurrentSchool;
    private int isAppRank;

    private String headerTitle;
    private int rootLayout;

    QuizLeaderboardAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof QuizLeaderboardAbstractModelItem) {
            QuizLeaderboardAbstractModelItem inItem = (QuizLeaderboardAbstractModelItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getRank() {
        return rank;
    }

    public void setRank(String rank) {
        this.rank = rank;
    }

    public int getPoints() {
        return points;
    }

    public void setPoints(int points) {
        this.points = points;
    }

    public int getStudentUserPrimeId() {
        return studentUserPrimeId;
    }

    public void setStudentUserPrimeId(int studentUserPrimeId) {
        this.studentUserPrimeId = studentUserPrimeId;
    }

    public String getStudentDivisionSchoolTag() {
        return studentDivisionSchoolTag;
    }

    public void setStudentDivisionSchoolTag(String studentDivisionSchoolTag) {
        this.studentDivisionSchoolTag = studentDivisionSchoolTag;
    }

    public String getStudentUserSubAccountType() {
        return studentUserSubAccountType;
    }

    public void setStudentUserSubAccountType(String studentUserSubAccountType) {
        this.studentUserSubAccountType = studentUserSubAccountType;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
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

    public int getIsCurrentStudent() {
        return isCurrentStudent;
    }

    public void setIsCurrentStudent(int isCurrentStudent) {
        this.isCurrentStudent = isCurrentStudent;
    }

    public int getIsAppRank() {
        return isAppRank;
    }

    public void setIsAppRank(int isAppRank) {
        this.isAppRank = isAppRank;
    }

    public String getHeaderTitle() {
        return headerTitle;
    }

    public void setHeaderTitle(String headerTitle) {
        this.headerTitle = headerTitle;
    }

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public int getIsCurrentSchool() {
        return isCurrentSchool;
    }

    public void setIsCurrentSchool(int isCurrentSchool) {
        this.isCurrentSchool = isCurrentSchool;
    }
}