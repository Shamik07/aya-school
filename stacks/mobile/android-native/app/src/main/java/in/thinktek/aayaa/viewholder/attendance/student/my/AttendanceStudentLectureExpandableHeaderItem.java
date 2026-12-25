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
import in.thinktek.aayaa.viewholder.attendance.student.my.AttendanceStudentLectureExpandableHeaderItem.AttendanceStudentLectureExpandableHeaderViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceStudentLectureExpandableHeaderItem extends AttendanceStudentLectureAbstractModelItem<AttendanceStudentLectureExpandableHeaderViewHolder>
        implements IExpandable<AttendanceStudentLectureExpandableHeaderViewHolder, AttendanceStudentLectureSubItem>,
        IHeader<AttendanceStudentLectureExpandableHeaderViewHolder> {
    
    public static final String TAG = AttendanceStudentLectureExpandableHeaderItem.class.getSimpleName();

    /* Flags for FlexibleAdapter */
    private boolean mExpanded = false;

    /* subItems list */
    private List<AttendanceStudentLectureSubItem> attendanceStudentLectureSubItem;

    public AttendanceStudentLectureExpandableHeaderItem(String id) {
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
    public List<AttendanceStudentLectureSubItem> getSubItems() {
        return attendanceStudentLectureSubItem;
    }

    public final boolean hasSubItems() {
        return attendanceStudentLectureSubItem!= null && attendanceStudentLectureSubItem.size() > 0;
    }

    public boolean removeSubItem(AttendanceStudentLectureSubItem item) {
        return item != null && attendanceStudentLectureSubItem.remove(item);
    }

    public boolean removeSubItem(int position) {
        if (attendanceStudentLectureSubItem != null && position >= 0 && position < attendanceStudentLectureSubItem.size()) {
            attendanceStudentLectureSubItem.remove(position);
            return true;
        }
        return false;
    }

    public void addAttendanceStudentLectureSubItem(AttendanceStudentLectureSubItem carmelTakeAttendanceSubItem) {
        if (attendanceStudentLectureSubItem == null)
            attendanceStudentLectureSubItem = new ArrayList<AttendanceStudentLectureSubItem>();
        attendanceStudentLectureSubItem.add(carmelTakeAttendanceSubItem);
    }

    public void addSubItem(int position, AttendanceStudentLectureSubItem subItem) {
        if (attendanceStudentLectureSubItem != null && position >= 0 && position < attendanceStudentLectureSubItem.size()) {
            attendanceStudentLectureSubItem.add(position, subItem);
        } else
            addAttendanceStudentLectureSubItem(subItem);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.recycler_header_item;
    }

    @Override
    public AttendanceStudentLectureExpandableHeaderViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new AttendanceStudentLectureExpandableHeaderViewHolder(view, adapter);
    }

    @Override
    public void bindViewHolder(FlexibleAdapter adapter, final AttendanceStudentLectureExpandableHeaderViewHolder holder,
                               final int position, List payloads) {
        if (payloads.size() > 0) {
            Log.i(this.getClass().getSimpleName(), "AttendanceStudentLectureExpandableHeaderItem Payload " + payloads);
        } else {
            holder.mTitle.setText(getHeaderTitle());
            holder.mTitle.setTypeface(mTypefaceHeading);
            Log.d(TAG, "ColorFloatingHeaderText " + String.valueOf(ColorProvider.ColorFloatingHeaderText(AppConstants.USER_SUB_ACCOUNT_TYPE)));

            holder.mTitle.setTextColor(ContextCompat.getColor(holder.itemView.getContext(),
                    R.color.ColorWhite));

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
                            R.color.ColorAttendanceTransparentPending));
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
    static class AttendanceStudentLectureExpandableHeaderViewHolder extends ExpandableViewHolder {
        public TextView mTitle;
        private RelativeLayout mRoot;

        private AttendanceStudentLectureExpandableHeaderViewHolder(View view, FlexibleAdapter adapter) {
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
        return "AttendanceStudentLectureExpandableHeaderItem[" + super.toString()
                + "//AttendanceStudentLectureSubItem" + attendanceStudentLectureSubItem + "]";
    }

}
