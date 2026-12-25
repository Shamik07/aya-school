package in.thinktek.aayaa.viewholder.vacancies;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.content.Context;
import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import java.util.ArrayList;
import java.util.List;

import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.items.IExpandable;
import eu.davidea.flexibleadapter.items.IHeader;
import eu.davidea.flexibleadapter.utils.DrawableUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.viewholder.vacancies.VacanciesPostExpandableHeaderItem.VacanciesPostExpandableHeaderViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public class VacanciesPostExpandableHeaderItem extends VacanciesPostAbstractModelItem<VacanciesPostExpandableHeaderViewHolder>
        implements IExpandable<VacanciesPostExpandableHeaderViewHolder, VacanciesPostSubItem>,
        IHeader<VacanciesPostExpandableHeaderViewHolder> {

    public static final String TAG = VacanciesPostExpandableHeaderItem.class.getSimpleName();
    /* Flags for FlexibleAdapter */
    private boolean mExpanded = false;
    /* subItems list */
    private List<VacanciesPostSubItem> vacanciesPostSubItems;

    public VacanciesPostExpandableHeaderItem(String id) {
        super(id);
        setDraggable(false);
        setHidden(false);
        setExpanded(true);
        setSelectable(false);
    }

    @Override
    public boolean isExpanded() {
        return mExpanded;
    }

    @Override
    public void setExpanded(boolean expanded) {
        mExpanded = expanded;
    }

    @Override
    public int getExpansionLevel() {
        return 0;
    }

    @Override
    public List<VacanciesPostSubItem> getSubItems() {
        return vacanciesPostSubItems;
    }

    public final boolean hasSubItems() {
        return vacanciesPostSubItems!= null && vacanciesPostSubItems.size() > 0;
    }

    public boolean removeSubItem(VacanciesPostSubItem item) {
        return item != null && vacanciesPostSubItems.remove(item);
    }

    public boolean removeSubItem(int position) {
        if (vacanciesPostSubItems != null && position >= 0 && position < vacanciesPostSubItems.size()) {
            vacanciesPostSubItems.remove(position);
            return true;
        }
        return false;
    }

    public void addVacanciesPostSubItem(VacanciesPostSubItem vacanciesPostSubItem) {
        if (vacanciesPostSubItems == null)
            vacanciesPostSubItems = new ArrayList<VacanciesPostSubItem>();
        vacanciesPostSubItems.add(vacanciesPostSubItem);
    }

    public void addSubItem(int position, VacanciesPostSubItem subItem) {
        if (vacanciesPostSubItems != null && position >= 0 && position < vacanciesPostSubItems.size()) {
            vacanciesPostSubItems.add(position, subItem);
        } else
            addVacanciesPostSubItem(subItem);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.recycler_header_item;
    }

    @Override
    public VacanciesPostExpandableHeaderViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new VacanciesPostExpandableHeaderViewHolder(view, adapter);
    }

    @Override
    public void bindViewHolder(FlexibleAdapter adapter, VacanciesPostExpandableHeaderViewHolder holder,
                               int position, List payloads) {
        if (payloads.size() > 0) {
            Log.i(this.getClass().getSimpleName(), "ApplicationsPostsExpandableHeaderItem Payload " + payloads);
        } else {
            holder.mTitle.setText(getVacanciesPostHeaderType());
            holder.mTitle.setTypeface(mTypefaceHeading);
            Log.d(TAG, "ColorFloatingHeaderText " + String.valueOf(ColorProvider.ColorFloatingHeaderText(AppConstants.USER_SUB_ACCOUNT_TYPE)));
            holder.mTitle.setTextColor(ContextCompat.getColor(holder.itemView.getContext(),
                    ColorProvider.ColorFloatingHeaderText(AppConstants.USER_SUB_ACCOUNT_TYPE)));

            final VacanciesPostExpandableHeaderViewHolder vacanciesPostExpandableHeaderViewHolder = holder;
            setHeaderColors(holder.mRoot.getContext(),
                    holder.mRoot, isExpanded());

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Log.d(TAG, "onClick");
                    vacanciesPostExpandableHeaderViewHolder.toggleExpansion();
                    setHeaderColors(vacanciesPostExpandableHeaderViewHolder.mRoot.getContext(),
                            vacanciesPostExpandableHeaderViewHolder.mRoot,
                            isExpanded());
                }
            });
        }
    }

    private void setHeaderColors(Context context, RelativeLayout relativeLayout, boolean isExpanded) {
        if(isExpanded){
            Drawable drawable = DrawableUtils.getSelectableBackgroundCompat(
                    ContextCompat.getColor(context,
                            ColorProvider.ColorFloatingHeader(USER_SUB_ACCOUNT_TYPE)), // normal background
                    ContextCompat.getColor(context,
                            ColorProvider.ColorPrimary(AppConstants.USER_SUB_ACCOUNT_TYPE)), // pressed background
                    ContextCompat.getColor(context,
                            ColorProvider.ColorAccent(AppConstants.USER_SUB_ACCOUNT_TYPE)) // ripple color
            );
            DrawableUtils.setBackgroundCompat(relativeLayout, drawable);
        }else{
            Drawable drawable = DrawableUtils.getSelectableBackgroundCompat(
                    ContextCompat.getColor(context,
                            ColorProvider.ColorFloatingDarkHeader(USER_SUB_ACCOUNT_TYPE)), // normal background
                    ContextCompat.getColor(context,
                            ColorProvider.ColorPrimary(AppConstants.USER_SUB_ACCOUNT_TYPE)), // pressed background
                    ContextCompat.getColor(context,
                            ColorProvider.ColorAccent(AppConstants.USER_SUB_ACCOUNT_TYPE)) // ripple color
            );
            DrawableUtils.setBackgroundCompat(relativeLayout, drawable);
        }
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static class VacanciesPostExpandableHeaderViewHolder extends ExpandableViewHolder {

        public TextView mTitle;
        private RelativeLayout mRoot;
        //public TextView mSubtitle;
        //public ImageView mHandleView;

        private VacanciesPostExpandableHeaderViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter, true);//True for sticky
            mTitle = view.findViewById(R.id.text_view_header_title);
            mRoot = view.findViewById(R.id.header_root_layout);

            //Support for StaggeredGridLayoutManager
            if (itemView.getLayoutParams() instanceof StaggeredGridLayoutManager.LayoutParams) {
                ((StaggeredGridLayoutManager.LayoutParams) itemView.getLayoutParams()).setFullSpan(true);
            }
        }

        @Override
        protected boolean isViewExpandableOnClick() {
            return true;//true by default
        }

        @Override
        protected void expandView(int position) {
            super.expandView(position);
            //Let's notify the item has been expanded
            if (mAdapter.isExpanded(position)) mAdapter.notifyItemChanged(position, true);
        }

        @Override
        protected void collapseView(int position) {
            super.collapseView(position);
            //Let's notify the item has been collapsed
            if (!mAdapter.isExpanded(position)) mAdapter.notifyItemChanged(position, true);
        }

        @Override
        protected boolean isViewCollapsibleOnClick() {
            return true;//default=true
        }

        @Override
        protected boolean isViewCollapsibleOnLongClick() {
            return true;//default=true
        }

        @Override
        protected boolean shouldNotifyParentOnClick() {
            return true;//default=false
        }

        @Override
        protected void toggleExpansion() {
            super.toggleExpansion(); //If overridden, you must call the super method
        }
    }

    @Override
    public String toString() {
        return "ApplicationsPostsExpandableHeaderItem[" + super.toString()
                + "//VacanciesPostSubItems" + vacanciesPostSubItems + "]";
    }

}
