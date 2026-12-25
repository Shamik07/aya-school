package in.thinktek.aayaa.viewholder.kids;

import android.view.View;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class KidsAchievementsAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH>{

    private String id;
    private int rootLayout;
    private int adapterPosition;

    private String title;
    private int achievementHasImage;
    private String achievementImageLink;

    private View coordinatorLayout;

    KidsAchievementsAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof KidsAchievementsAbstractModelItem) {
            KidsAchievementsAbstractModelItem inItem = (KidsAchievementsAbstractModelItem) inObject;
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

    public int getRootLayout() {
        return rootLayout;
    }

    public void setRootLayout(int rootLayout) {
        this.rootLayout = rootLayout;
    }

    public int getAdapterPosition() {
        return adapterPosition;
    }

    public void setAdapterPosition(int adapterPosition) {
        this.adapterPosition = adapterPosition;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public int getAchievementHasImage() {
        return achievementHasImage;
    }

    public void setAchievementHasImage(int achievementHasImage) {
        this.achievementHasImage = achievementHasImage;
    }

    public String getAchievementImageLink() {
        return achievementImageLink;
    }

    public void setAchievementImageLink(String achievementImageLink) {
        this.achievementImageLink = achievementImageLink;
    }

    public View getCoordinatorLayout() {
        return coordinatorLayout;
    }

    public void setCoordinatorLayout(View coordinatorLayout) {
        this.coordinatorLayout = coordinatorLayout;
    }
}