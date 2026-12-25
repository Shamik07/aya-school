package in.thinktek.aayaa.viewholder.attendance;

import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import java.util.List;

import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.flexibleadapter.items.IHeader;
import eu.davidea.flexibleadapter.items.ISectionable;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.list.attendance.AttendanceDefaulterStudentsListActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class AttendanceDefaultersListSubItem extends AttendanceDefaultersListAbstractModelItem<AttendanceDefaultersListSubItem.ChildViewHolder>
        implements ISectionable<AttendanceDefaultersListSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = AttendanceDefaultersListSubItem.class.getSimpleName();

    private IHeader header;

    public AttendanceDefaultersListSubItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public IHeader getHeader() {
        return header;
    }

    @Override
    public void setHeader(IHeader header) {
        this.header = header;
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_attendance_defaulters_list;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, List<Object> payloads) {
        // this will be highlighted
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getTitle() != null && getTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewTitle, getTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        try {
            holder.rootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.rootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));

            holder.textViewTitle.setText(getTitle());
            holder.textViewTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTitle.setTextColor(ContextCompat.getColor(holder.textViewTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            holder.relativeLayoutInnerTextViewAbbUser.setVisibility(View.VISIBLE);
            holder.textViewUserAbb.setVisibility(View.VISIBLE);
            holder.textViewUserAbb.setText(getNumberOfStudents());
            holder.textViewUserAbb.setTypeface(AppConstants.mTypefaceSubHeading);

            holder.relativeLayoutInnerTextViewAbbUser.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                    CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewDate.setText("From - " + getStartTime()+"\nTo - "+getEndTime());
            holder.textViewDate.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDate.setTextColor(ContextCompat.getColor(holder.textViewTitle.getContext(),
                    ColorProvider.ColorPrimaryText()));

            if(USER_ACCOUNT_TYPE.equalsIgnoreCase("student") ||
                    USER_ACCOUNT_TYPE.equalsIgnoreCase("guardian")){
                holder.textViewStudentExists.setVisibility(View.VISIBLE);
                if (getStudentExistsInDefaultersList() > 0) {
                    holder.textViewStudentExists.setText("Featured on the list - Yes");
                    holder.textViewStudentExists.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewStudentExists.setTextColor(ContextCompat.getColor(
                            holder.textViewStudentExists.getContext(), R.color.ColorWhite));
                    holder.textViewStudentExists.setBackground(ContextCompat.getDrawable(
                            holder.textViewStudentExists.getContext(), R.drawable.bg_bubble_attendance_absent));
                } else {
                    holder.textViewStudentExists.setText("Featured on the list - No");
                    holder.textViewStudentExists.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewStudentExists.setTextColor(ContextCompat.getColor(
                            holder.textViewStudentExists.getContext(), R.color.ColorWhite));
                    holder.textViewStudentExists.setBackground(ContextCompat.getDrawable(
                            holder.textViewStudentExists.getContext(), R.drawable.bg_bubble_attendance_present));
                }
            }else{
                holder.textViewStudentExists.setVisibility(View.GONE);
            }

            holder.rootLayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), AttendanceDefaulterStudentsListActivity.class);
                    launchNewIntent.putExtra("activity_title", getTitle());
                    launchNewIntent.putExtra("defaulters_list_id", getDefaultersListId());
                    Log.d(TAG, "defaulters_list_id " + String.valueOf(getDefaultersListId()));
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        }

    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getTitle() != null) {
            name = getTitle();
            Log.v(TAG, "filter called! " + getTitle().toLowerCase().trim().contains(constraint));
        }
        return (getTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout rootLayout;
        private RelativeLayout relativeLayoutInnerTextViewAbbUser, relativeLayoutUserImageMain;

        private TextView textViewUserAbb, textViewTitle, textViewStudentExists;

        private LinearLayout linearLayoutMain;
        private TextView textViewDate;

        private View viewDivider;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout);

            this.relativeLayoutUserImageMain = view.findViewById(R.id.relative_layout_user_image_main);

            this.relativeLayoutInnerTextViewAbbUser = view.findViewById(R.id.relative_layout_inner_text_view_user_abb);
            this.textViewUserAbb = view.findViewById(R.id.text_view_user_abb);

            this.linearLayoutMain = view.findViewById(R.id.linear_layout_main);

            this.textViewTitle = view.findViewById(R.id.text_view_title);
            this.textViewDate = view.findViewById(R.id.text_view_date);
            this.textViewStudentExists = view.findViewById(R.id.text_view_student_exists);

            this.viewDivider = view.findViewById(R.id.view_divider);
        }

        @Override
        public float getActivationElevation() {
            return in.thinktek.aayaa.tools.Utils.dpToPx(itemView.getContext(), 4f);
        }

        @Override
        public void scrollAnimators(@NonNull List<Animator> animators, int position, boolean isForward) {
            AnimatorHelper.scaleAnimator(animators, itemView, 0f);
        }
    }

    @Override
    public String toString() {
        return "AttendanceDefaultersListSubItem[" + super.toString() + "]";
    }

}