package in.thinktek.aayaa.viewholder.desk.achievement;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class AchievementMyPointsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int studentAchievementPointsRootLayout;
    private String studentAchievementPointsHeaderType;
    private int achievementRankingHasImage;
    private String achievementRankingImageLink;
    private String achievementRankingAbb;
    private String achievementRankingPoints;
    private String achievementRankingRank;
    private String type;
    
    AchievementMyPointsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof AchievementMyPointsAbstractModelItem) {
            AchievementMyPointsAbstractModelItem inItem = (AchievementMyPointsAbstractModelItem) inObject;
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

    int getStudentAchievementPointsRootLayout() {
        return studentAchievementPointsRootLayout;
    }

    public void setStudentAchievementPointsRootLayout(int studentAchievementPointsRootLayout) {
        this.studentAchievementPointsRootLayout = studentAchievementPointsRootLayout;
    }

    String getStudentAchievementPointsHeaderType() {
        return studentAchievementPointsHeaderType;
    }

    public void setStudentAchievementPointsHeaderType(String studentAchievementPointsHeaderType) {
        this.studentAchievementPointsHeaderType = studentAchievementPointsHeaderType;
    }

    public int getAchievementRankingHasImage() {
        return achievementRankingHasImage;
    }

    public void setAchievementRankingHasImage(int achievementRankingHasImage) {
        this.achievementRankingHasImage = achievementRankingHasImage;
    }

    public String getAchievementRankingImageLink() {
        return achievementRankingImageLink;
    }

    public void setAchievementRankingImageLink(String achievementRankingImageLink) {
        this.achievementRankingImageLink = achievementRankingImageLink;
    }

    public String getAchievementRankingAbb() {
        return achievementRankingAbb;
    }

    public void setAchievementRankingAbb(String achievementRankingAbb) {
        this.achievementRankingAbb = achievementRankingAbb;
    }

    public String getAchievementRankingPoints() {
        return achievementRankingPoints;
    }

    public void setAchievementRankingPoints(String achievementRankingPoints) {
        this.achievementRankingPoints = achievementRankingPoints;
    }

    public String getAchievementRankingRank() {
        return achievementRankingRank;
    }

    public void setAchievementRankingRank(String achievementRankingRank) {
        this.achievementRankingRank = achievementRankingRank;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}