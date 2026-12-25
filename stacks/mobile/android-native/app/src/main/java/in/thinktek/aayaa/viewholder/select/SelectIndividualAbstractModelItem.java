package in.thinktek.aayaa.viewholder.select;

import java.util.UUID;

import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;
import eu.davidea.viewholders.FlexibleViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public abstract class SelectIndividualAbstractModelItem<VH extends FlexibleViewHolder>
        extends AbstractFlexibleItem<VH> {

    private String id;
    private int selectIndividualId;
    private int selectIndividualRootLayout;
    private int selectIndividualAdapterPosition;
    private String selectIndividualName;
    private int selectIndividualHasImage;
    private String selectIndividualImageLink;
    private String selectIndividualAbb;
    private String selectIndividualAccountType;

    SelectIndividualAbstractModelItem(String id) {
        this.id = UUID.randomUUID().toString();
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof SelectIndividualAbstractModelItem) {
            SelectIndividualAbstractModelItem inItem = (SelectIndividualAbstractModelItem) inObject;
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

    public int getSelectIndividualId() {
        return selectIndividualId;
    }

    public void setSelectIndividualId(int selectIndividualId) {
        this.selectIndividualId = selectIndividualId;
    }

    public int getSelectIndividualRootLayout() {
        return selectIndividualRootLayout;
    }

    public void setSelectIndividualRootLayout(int selectIndividualRootLayout) {
        this.selectIndividualRootLayout = selectIndividualRootLayout;
    }

    public int getSelectIndividualAdapterPosition() {
        return selectIndividualAdapterPosition;
    }

    public void setSelectIndividualAdapterPosition(int selectIndividualAdapterPosition) {
        this.selectIndividualAdapterPosition = selectIndividualAdapterPosition;
    }

    public String getSelectIndividualName() {
        return selectIndividualName;
    }

    public void setSelectIndividualName(String selectIndividualName) {
        this.selectIndividualName = selectIndividualName;
    }

    public int getSelectIndividualHasImage() {
        return selectIndividualHasImage;
    }

    public void setSelectIndividualHasImage(int selectIndividualHasImage) {
        this.selectIndividualHasImage = selectIndividualHasImage;
    }

    public String getSelectIndividualImageLink() {
        return selectIndividualImageLink;
    }

    public void setSelectIndividualImageLink(String selectIndividualImageLink) {
        this.selectIndividualImageLink = selectIndividualImageLink;
    }

    public String getSelectIndividualAbb() {
        return selectIndividualAbb;
    }

    public void setSelectIndividualAbb(String selectIndividualAbb) {
        this.selectIndividualAbb = selectIndividualAbb;
    }

    public String getSelectIndividualAccountType() {
        return selectIndividualAccountType;
    }

    public void setSelectIndividualAccountType(String selectIndividualAccountType) {
        this.selectIndividualAccountType = selectIndividualAccountType;
    }
}