package in.thinktek.aayaa.viewholder.attendance.employee;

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
import in.thinktek.aayaa.viewholder.attendance.employee.AttendanceEmployeeHourlyExpandableHeaderItem.LectureTakeAttendanceExpandableHeaderViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceEmployeeHourlyExpandableHeaderItem extends AttendanceEmployeeHourlyAbstractModelItem<LectureTakeAttendanceExpandableHeaderViewHolder>
        implements IExpandable<LectureTakeAttendanceExpandableHeaderViewHolder, AttendanceEmployeeHourlySubItem>,
        IHeader<LectureTakeAttendanceExpandableHeaderViewHolder> {

    public static final String TAG = AttendanceEmployeeHourlyExpandableHeaderItem.class.getSimpleName();

    /* Flags for FlexibleAdapter */
    private boolean mExpanded = false;

    /* subItems list */
    private List<AttendanceEmployeeHourlySubItem> attendanceEmployeeHourlySubItem;

    public AttendanceEmployeeHourlyExpandableHeaderItem(String id) {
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
    public List<AttendanceEmployeeHourlySubItem> getSubItems() {
        return attendanceEmployeeHourlySubItem;
    }

    public final boolean hasSubItems() {
        return attendanceEmployeeHourlySubItem!= null && attendanceEmployeeHourlySubItem.size() > 0;
    }

    public boolean removeSubItem(AttendanceEmployeeHourlySubItem item) {
        return item != null && attendanceEmployeeHourlySubItem.remove(item);
    }

    public boolean removeSubItem(int position) {
        if (attendanceEmployeeHourlySubItem != null && position >= 0 && position < attendanceEmployeeHourlySubItem.size()) {
            attendanceEmployeeHourlySubItem.remove(position);
            return true;
        }
        return false;
    }

    public void addAttendanceEmployeeHourlySubItem(AttendanceEmployeeHourlySubItem carmelTakeAttendanceSubItem) {
        if (attendanceEmployeeHourlySubItem == null)
            attendanceEmployeeHourlySubItem = new ArrayList<AttendanceEmployeeHourlySubItem>();
        attendanceEmployeeHourlySubItem.add(carmelTakeAttendanceSubItem);
    }

    public void addSubItem(int position, AttendanceEmployeeHourlySubItem subItem) {
        if (attendanceEmployeeHourlySubItem != null && position >= 0 && position < attendanceEmployeeHourlySubItem.size()) {
            attendanceEmployeeHourlySubItem.add(position, subItem);
        } else
            addAttendanceEmployeeHourlySubItem(subItem);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.recycler_header_item;
    }

    @Override
    public LectureTakeAttendanceExpandableHeaderViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new LectureTakeAttendanceExpandableHeaderViewHolder(view, adapter);
    }

    @Override
    public void bindViewHolder(FlexibleAdapter adapter, LectureTakeAttendanceExpandableHeaderViewHolder holder,
                               int position, List payloads) {
        if (payloads.size() > 0) {
            Log.i(this.getClass().getSimpleName(), "AttendanceStudentLectureExpandableHeaderItem Payload " + payloads);
        } else {
            holder.mTitle.setText(getHeaderTitle());
            holder.mTitle.setTypeface(mTypefaceHeading);
            Log.d(TAG, "ColorFloatingHeaderText " + String.valueOf(ColorProvider.ColorFloatingHeaderText(AppConstants.USER_SUB_ACCOUNT_TYPE)));

            holder.mTitle.setTextColor(ContextCompat.getColor(holder.itemView.getContext(),
                    R.color.ColorWhite));

            final LectureTakeAttendanceExpandableHeaderViewHolder lectureTakeAttendanceExpandableHeaderViewHolder = holder;

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Log.d(TAG, "onClick");
                    lectureTakeAttendanceExpandableHeaderViewHolder.toggleExpansion();
                }
            });

            switch(getDailyAttendanceState()){
                case 0:{
                    holder.mRoot.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(),
                            R.color.ColorAttendanceTransparentAbsent));
                }break;

                case 1:{
                    holder.mRoot.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(),
                            R.color.ColorAttendanceTransparentPresent));
                }break;

                case 2:{
                    holder.mRoot.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(),
                            R.color.ColorAttendanceTransparentLate));
                }break;

                case 3:{
                    holder.mRoot.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(),
                            R.color.ColorAttendanceTransparentFuture));
                }break;

                case 4:{
                    holder.mRoot.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(),
                            R.color.ColorAttendanceTransparentNA));
                }break;

                case 5:{
                    holder.mRoot.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorFloatingHeader(AppConstants.USER_SUB_ACCOUNT_TYPE)));
                }break;

                default:{
                    holder.mRoot.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorFloatingHeader(AppConstants.USER_SUB_ACCOUNT_TYPE)));
                }break;
            }

        }
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static class LectureTakeAttendanceExpandableHeaderViewHolder extends ExpandableViewHolder {
        public TextView mTitle;
        private RelativeLayout mRoot;

        private LectureTakeAttendanceExpandableHeaderViewHolder(View view, FlexibleAdapter adapter) {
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
        return "AttendanceStudentLectureExpandableHeaderItem[" + super.toString()
                + "//AttendanceStudentLectureSubItem" + attendanceEmployeeHourlySubItem + "]";
    }

}
