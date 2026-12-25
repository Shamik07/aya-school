package in.thinktek.aayaa.viewholder.vacancies;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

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
import in.thinktek.aayaa.viewholder.vacancies.VacanciesNearMeExpandableHeaderItem.VacanciesNearMeExpandableHeaderViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public class VacanciesNearMeExpandableHeaderItem extends VacanciesNearMeAbstractModelItem<VacanciesNearMeExpandableHeaderViewHolder>
        implements IExpandable<VacanciesNearMeExpandableHeaderViewHolder, VacanciesNearMeSubItem>,
        IHeader<VacanciesNearMeExpandableHeaderViewHolder> {

    public static final String TAG = VacanciesNearMeExpandableHeaderItem.class.getSimpleName();

    /* Flags for FlexibleAdapter */
    private boolean mExpanded = false;

    /* subItems list */
    private List<VacanciesNearMeSubItem> vacanciesNearMeSubItems;

    public VacanciesNearMeExpandableHeaderItem(String id) {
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
    public List<VacanciesNearMeSubItem> getSubItems() {
        return vacanciesNearMeSubItems;
    }

    public final boolean hasSubItems() {
        return vacanciesNearMeSubItems != null && vacanciesNearMeSubItems.size() > 0;
    }

    public boolean removeSubItem(VacanciesNearMeSubItem item) {
        return item != null && vacanciesNearMeSubItems.remove(item);
    }

    public boolean removeSubItem(int position) {
        if (vacanciesNearMeSubItems != null && position >= 0 && position < vacanciesNearMeSubItems.size()) {
            vacanciesNearMeSubItems.remove(position);
            return true;
        }
        return false;
    }

    public void addVacanciesNearMeSubItem(VacanciesNearMeSubItem vacanciesNearMeSubItem) {
        if (vacanciesNearMeSubItems == null)
            vacanciesNearMeSubItems = new ArrayList<VacanciesNearMeSubItem>();
        vacanciesNearMeSubItems.add(vacanciesNearMeSubItem);
    }

    public void addSubItem(int position, VacanciesNearMeSubItem subItem) {
        if (vacanciesNearMeSubItems != null && position >= 0 && position < vacanciesNearMeSubItems.size()) {
            vacanciesNearMeSubItems.add(position, subItem);
        } else
            addVacanciesNearMeSubItem(subItem);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.recycler_header_item;
    }

    @Override
    public VacanciesNearMeExpandableHeaderViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new VacanciesNearMeExpandableHeaderViewHolder(view, adapter);
    }

    @Override
    public void bindViewHolder(FlexibleAdapter adapter, VacanciesNearMeExpandableHeaderViewHolder holder,
                               int position, List payloads) {
        if (payloads.size() > 0) {
            Log.i(this.getClass().getSimpleName(), "GuestListOfSchoolsExpandableHeaderItem Payload " + payloads);
        } else {
            holder.mTitle.setText(getVacancyHeaderType());
            holder.mTitle.setTypeface(mTypefaceHeading);
            Log.d(TAG, "ColorFloatingHeaderText " + String.valueOf(ColorProvider.ColorFloatingHeaderText(USER_SUB_ACCOUNT_TYPE)));
            holder.mTitle.setTextColor(ContextCompat.getColor(holder.mTitle.getContext(),
                    ColorProvider.ColorFloatingHeaderText(USER_SUB_ACCOUNT_TYPE)));

            final VacanciesNearMeExpandableHeaderViewHolder vacanciesNearMeExpandableHeaderViewHolder = holder;
            setHeaderColors(vacanciesNearMeExpandableHeaderViewHolder, isExpanded());
            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Log.d(TAG, "onClick");
                    vacanciesNearMeExpandableHeaderViewHolder.toggleExpansion();
                    setHeaderColors(vacanciesNearMeExpandableHeaderViewHolder, isExpanded());
                }
            });
        }
    }

    private void setHeaderColors(VacanciesNearMeExpandableHeaderViewHolder holder,
                                 boolean isExpanded) {
        if(isExpanded){
            Drawable drawable = DrawableUtils.getSelectableBackgroundCompat(
                    ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorFloatingHeader(AppConstants.USER_SUB_ACCOUNT_TYPE)), // normal background
                    ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary(AppConstants.USER_SUB_ACCOUNT_TYPE)), // pressed background
                    ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorAccent(AppConstants.USER_SUB_ACCOUNT_TYPE)) // ripple color
            );
            DrawableUtils.setBackgroundCompat(holder.mRoot, drawable);
        }else{
            Drawable drawable = DrawableUtils.getSelectableBackgroundCompat(
                    ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorFloatingDarkHeader(AppConstants.USER_SUB_ACCOUNT_TYPE)), // normal background
                    ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary(AppConstants.USER_SUB_ACCOUNT_TYPE)), // pressed background
                    ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorAccent(AppConstants.USER_SUB_ACCOUNT_TYPE)) // ripple color
            );
            DrawableUtils.setBackgroundCompat(holder.mRoot, drawable);
        }
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static class VacanciesNearMeExpandableHeaderViewHolder extends ExpandableViewHolder {
        public TextView mTitle;
        private RelativeLayout mRoot;

        private VacanciesNearMeExpandableHeaderViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter, true);//True for sticky
            mTitle = view.findViewById(R.id.text_view_header_title);
            mRoot = view.findViewById(R.id.header_root_layout);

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
        return "VacanciesManageExpandableHeaderItem[" + super.toString()
                + "//VacanciesNearMeSubItems" + vacanciesNearMeSubItems + "]";
    }

}
