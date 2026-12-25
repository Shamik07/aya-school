package in.thinktek.aayaa.viewholder.desk.achievement;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AchievementMyStudentAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int studentAchievementsRootLayout;
    private String studentAchievementsHeaderType;
    private int studentAchievementId;
    private int studentAchievementHasImage;
    private String studentAchievementImageLink;
    private String studentAchievementAbb;
    private String studentAchievementDescription;
    private String studentAchievementAwardedBy;
    private String studentAchievementDate;
    private String studentAchievementPoints;
    private String studentAchievementTitle;
    private String isAwardedByName;
    private int isAwardedByHasImage;
    private String isAwardedByImageLink;
    private String isAwardedByAbb;
    private int isAwardedBySchool;
    
    AchievementMyStudentAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AchievementMyStudentAbstractModelItem) {
            AchievementMyStudentAbstractModelItem inItem = (AchievementMyStudentAbstractModelItem) inObject;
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

    public int getStudentAchievementsRootLayout() {
        return studentAchievementsRootLayout;
    }

    public void setStudentAchievementsRootLayout(int studentAchievementsRootLayout) {
        this.studentAchievementsRootLayout = studentAchievementsRootLayout;
    }

    public String getStudentAchievementsHeaderType() {
        return studentAchievementsHeaderType;
    }

    public void setStudentAchievementsHeaderType(String studentAchievementsHeaderType) {
        this.studentAchievementsHeaderType = studentAchievementsHeaderType;
    }

    public int getStudentAchievementId() {
        return studentAchievementId;
    }

    public void setStudentAchievementId(int studentAchievementId) {
        this.studentAchievementId = studentAchievementId;
    }

    public int getStudentAchievementHasImage() {
        return studentAchievementHasImage;
    }

    public void setStudentAchievementHasImage(int studentAchievementHasImage) {
        this.studentAchievementHasImage = studentAchievementHasImage;
    }

    public String getStudentAchievementImageLink() {
        return studentAchievementImageLink;
    }

    public void setStudentAchievementImageLink(String studentAchievementImageLink) {
        this.studentAchievementImageLink = studentAchievementImageLink;
    }

    public String getStudentAchievementAbb() {
        return studentAchievementAbb;
    }

    public void setStudentAchievementAbb(String studentAchievementAbb) {
        this.studentAchievementAbb = studentAchievementAbb;
    }

    public String getStudentAchievementDescription() {
        return studentAchievementDescription;
    }

    public void setStudentAchievementDescription(String studentAchievementDescription) {
        this.studentAchievementDescription = studentAchievementDescription;
    }

    public String getStudentAchievementAwardedBy() {
        return studentAchievementAwardedBy;
    }

    public void setStudentAchievementAwardedBy(String studentAchievementAwardedBy) {
        this.studentAchievementAwardedBy = studentAchievementAwardedBy;
    }

    public String getStudentAchievementDate() {
        return studentAchievementDate;
    }

    public void setStudentAchievementDate(String studentAchievementDate) {
        this.studentAchievementDate = studentAchievementDate;
    }

    public String getStudentAchievementPoints() {
        return studentAchievementPoints;
    }

    public void setStudentAchievementPoints(String studentAchievementPoints) {
        this.studentAchievementPoints = studentAchievementPoints;
    }

    public String getStudentAchievementTitle() {
        return studentAchievementTitle;
    }

    public void setStudentAchievementTitle(String studentAchievementTitle) {
        this.studentAchievementTitle = studentAchievementTitle;
    }

    public String getIsAwardedByName() {
        return isAwardedByName;
    }

    public void setIsAwardedByName(String isAwardedByName) {
        this.isAwardedByName = isAwardedByName;
    }

    public int getIsAwardedByHasImage() {
        return isAwardedByHasImage;
    }

    public void setIsAwardedByHasImage(int isAwardedByHasImage) {
        this.isAwardedByHasImage = isAwardedByHasImage;
    }

    public String getIsAwardedByImageLink() {
        return isAwardedByImageLink;
    }

    public void setIsAwardedByImageLink(String isAwardedByImageLink) {
        this.isAwardedByImageLink = isAwardedByImageLink;
    }

    public String getIsAwardedByAbb() {
        return isAwardedByAbb;
    }

    public void setIsAwardedByAbb(String isAwardedByAbb) {
        this.isAwardedByAbb = isAwardedByAbb;
    }

    public int getIsAwardedBySchool() {
        return isAwardedBySchool;
    }

    public void setIsAwardedBySchool(int isAwardedBySchool) {
        this.isAwardedBySchool = isAwardedBySchool;
    }
}