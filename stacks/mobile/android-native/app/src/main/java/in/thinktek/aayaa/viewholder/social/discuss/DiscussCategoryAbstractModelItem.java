package in.thinktek.aayaa.viewholder.social.discuss;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class DiscussCategoryAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int discussCategoryId;
    private String discussCategoryTitle;
    private int discussCategoryHasImage;
    private String discussCategoryImageLink;
    private String discussCategoryAbb;
    private String discussCategoryType;
    private int rootLayout;

    private String discussCategoryHeaderTitle;

    DiscussCategoryAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof DiscussCategoryAbstractModelItem) {
            DiscussCategoryAbstractModelItem inItem = (DiscussCategoryAbstractModelItem) inObject;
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

    public int getDiscussCategoryId() {
        return discussCategoryId;
    }

    public void setDiscussCategoryId(int discussCategoryId) {
        this.discussCategoryId = discussCategoryId;
    }

    public String getDiscussCategoryHeaderTitle() {
        return discussCategoryHeaderTitle;
    }

    public void setDiscussCategoryHeaderTitle(String discussCategoryHeaderTitle) {
        this.discussCategoryHeaderTitle = discussCategoryHeaderTitle;
    }

    public String getDiscussCategoryTitle() {
        return discussCategoryTitle;
    }

    public void setDiscussCategoryTitle(String discussCategoryTitle) {
        this.discussCategoryTitle = discussCategoryTitle;
    }

    public int getDiscussCategoryHasImage() {
        return discussCategoryHasImage;
    }

    public void setDiscussCategoryHasImage(int discussCategoryHasImage) {
        this.discussCategoryHasImage = discussCategoryHasImage;
    }

    public String getDiscussCategoryImageLink() {
        return discussCategoryImageLink;
    }

    public void setDiscussCategoryImageLink(String discussCategoryImageLink) {
        this.discussCategoryImageLink = discussCategoryImageLink;
    }

    public String getDiscussCategoryAbb() {
        return discussCategoryAbb;
    }

    public void setDiscussCategoryAbb(String discussCategoryAbb) {
        this.discussCategoryAbb = discussCategoryAbb;
    }

    public String getDiscussCategoryType() {
        return discussCategoryType;
    }

    public void setDiscussCategoryType(String discussCategoryType) {
        this.discussCategoryType = discussCategoryType;
    }
}