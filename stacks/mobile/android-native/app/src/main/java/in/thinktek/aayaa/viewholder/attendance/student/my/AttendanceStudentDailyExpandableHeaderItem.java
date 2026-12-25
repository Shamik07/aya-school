package in.thinktek.aayaa.viewholder.attendance.student.my;

import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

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
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.viewholder.attendance.student.my.AttendanceStudentDailyExpandableHeaderItem.AttendanceStudentDailyExpandableHeaderViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceStudentDailyExpandableHeaderItem extends AttendanceStudentDailyAbstractModelItem<AttendanceStudentDailyExpandableHeaderViewHolder>
        implements IExpandable<AttendanceStudentDailyExpandableHeaderViewHolder, AttendanceStudentDailySubItem>,
        IHeader<AttendanceStudentDailyExpandableHeaderViewHolder> {

    public static final String TAG = AttendanceStudentDailyExpandableHeaderItem.class.getSimpleName();

    /* Flags for FlexibleAdapter */
    private boolean mExpanded = false;

    /* subItems list */
    private List<AttendanceStudentDailySubItem> attendanceStudentDailySubItem;

    public AttendanceStudentDailyExpandableHeaderItem(String id) {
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
    public List<AttendanceStudentDailySubItem> getSubItems() {
        return attendanceStudentDailySubItem;
    }

    public final boolean hasSubItems() {
        return attendanceStudentDailySubItem!= null && attendanceStudentDailySubItem.size() > 0;
    }

    public boolean removeSubItem(AttendanceStudentDailySubItem item) {
        return item != null && attendanceStudentDailySubItem.remove(item);
    }

    public boolean removeSubItem(int position) {
        if (attendanceStudentDailySubItem != null && position >= 0 && position < attendanceStudentDailySubItem.size()) {
            attendanceStudentDailySubItem.remove(position);
            return true;
        }
        return false;
    }

    public void addAttendanceStudentDailySubItem(AttendanceStudentDailySubItem carmelTakeAttendanceSubItem) {
        if (attendanceStudentDailySubItem == null)
            attendanceStudentDailySubItem = new ArrayList<AttendanceStudentDailySubItem>();
        attendanceStudentDailySubItem.add(carmelTakeAttendanceSubItem);
    }

    public void addSubItem(int position, AttendanceStudentDailySubItem subItem) {
        if (attendanceStudentDailySubItem != null && position >= 0 && position < attendanceStudentDailySubItem.size()) {
            attendanceStudentDailySubItem.add(position, subItem);
        } else
            addAttendanceStudentDailySubItem(subItem);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.recycler_header_item;
    }

    @Override
    public AttendanceStudentDailyExpandableHeaderViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new AttendanceStudentDailyExpandableHeaderViewHolder(view, adapter);
    }

    @Override
    public void bindViewHolder(FlexibleAdapter adapter, final AttendanceStudentDailyExpandableHeaderViewHolder holder,
                               final int position, List payloads) {
        if (payloads.size() > 0) {
            Log.i(this.getClass().getSimpleName(), "AttendanceStudentDailyExpandableHeaderItem Payload " + payloads);
        } else {
            holder.mTitle.setText(getHeaderTitle()); // getTakeAttendanceHeaderTitle()
            holder.mTitle.setTypeface(mTypefaceHeading);
            holder.mTitle.setTextColor(ContextCompat.getColor(holder.itemView.getContext(),
                    ColorProvider.ColorFloatingHeaderText(AppConstants.USER_SUB_ACCOUNT_TYPE)));
            holder.mRoot.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(),
                    ColorProvider.ColorFloatingHeader(AppConstants.USER_SUB_ACCOUNT_TYPE)));

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Log.d(TAG, "onClick");
                    if(isExpanded()){
                        holder.collapseView(position);
                        Log.d(TAG, "onClick here 1");
                    }else{
                        holder.expandView(position);
                        Log.d(TAG, "onClick here 2");
                    }
                }
            });
        }
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static class AttendanceStudentDailyExpandableHeaderViewHolder extends ExpandableViewHolder {
        public TextView mTitle;
        private RelativeLayout mRoot;

        private AttendanceStudentDailyExpandableHeaderViewHolder(View view, FlexibleAdapter adapter) {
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

    }

    @Override
    public String toString() {
        return "AttendanceStudentDailyExpandableHeaderItem[" + super.toString()
                + "//AttendanceStudentDailySubItem" + attendanceStudentDailySubItem + "]";
    }

}
