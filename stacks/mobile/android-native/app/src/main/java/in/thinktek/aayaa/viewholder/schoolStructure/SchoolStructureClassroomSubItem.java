package in.thinktek.aayaa.viewholder.schoolStructure;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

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

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;
import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.flexibleadapter.items.IHeader;
import eu.davidea.flexibleadapter.items.ISectionable;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.createEditView.schoolStructure.CreateEditViewClassroomActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolStructureClassroomSubItem extends SchoolStructureClassroomAbstractModelItem<SchoolStructureClassroomSubItem.ChildViewHolder>
        implements ISectionable<SchoolStructureClassroomSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = SchoolStructureClassroomSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public SchoolStructureClassroomSubItem(String id) {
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
        return R.layout.list_item_school_structure_classroom;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, List<Object> payloads) {
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getClassroomTitle() != null && getClassroomTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewClassroomTitle, getClassroomTitle(), adapter.getFilter(String.class),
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
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(holder.rootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));

            holder.textViewClassroomTitle.setText(getClassroomTitle());
            holder.textViewClassroomTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewClassroomTitle.setTextColor(ContextCompat.getColor(holder.textViewClassroomTitle.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewClassroomFloor.setText("Floor - " + getClassroomFloor());
            holder.textViewClassroomFloor.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewClassroomFloor.setTextColor(ContextCompat.getColor(holder.textViewClassroomFloor.getContext(),
                    ColorProvider.ColorPrimaryText()));

            if (getIsOccupied() > 0) {
                holder.textViewClassroomOccupiedBy.setVisibility(View.VISIBLE);
                holder.textViewClassroomOccupiedBy.setText("Occupied by - " + getOccupiedBy());
                holder.textViewClassroomOccupiedBy.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewClassroomOccupiedBy.setTextColor(ContextCompat.getColor(holder.textViewClassroomOccupiedBy.getContext(),
                        ColorProvider.ColorPrimaryText()));
            } else {
                holder.textViewClassroomOccupiedBy.setVisibility(View.GONE);
            }

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(), ColorProvider.ColorBackground()));

            if (getClassroomHasPic() > 0) {
                holder.circleImageViewClassroomUserPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutCircleImageViewClassroom.setVisibility(View.VISIBLE);
                holder.relativeLayoutOuterTextViewAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewAbb.setVisibility(View.GONE);
                holder.textViewClassroomAbb.setVisibility(View.GONE);

                String imageLink = getClassroomPic();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewClassroomUserPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewClassroomUserPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewClassroomUserPic.getContext()).clear(
                            holder.circleImageViewClassroomUserPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewClassroomUserPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewClassroomUserPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewClassroomUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewClassroomUserPic.setVisibility(View.GONE);
                holder.relativeLayoutCircleImageViewClassroom.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewAbb.setVisibility(View.VISIBLE);
                holder.textViewClassroomAbb.setVisibility(View.VISIBLE);

                holder.textViewClassroomAbb.setText(getClassroomAbb());
                holder.textViewClassroomAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewClassroomAbb.setBackground(ContextCompat.getDrawable(holder.textViewClassroomAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }

        }

        setClassroomAdapterPosition(holder.getAdapterPosition());

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewClassroomActivity.class);
                launchNewIntent.putExtra("type", "view");
                launchNewIntent.putExtra("activity_title", getClassroomTitle());
                launchNewIntent.putExtra("classroom_id", getClassroomId());
                view.getContext().startActivity(launchNewIntent);
            }
        });
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getClassroomTitle() != null) {
            name = getClassroomTitle();
            Log.v(TAG, "filter called! " + getClassroomTitle().toLowerCase().trim().contains(constraint));
        }
        return (getClassroomTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends ExpandableViewHolder {

        private TextView textViewClassroomTitle, textViewClassroomFloor, textViewClassroomOccupiedBy, textViewClassroomAbb;
        private CircleImageView circleImageViewClassroomUserPic;
        private RelativeLayout relativeLayoutCircleImageViewClassroom, relativeLayoutOuterTextViewAbb, relativeLayoutInnerTextViewAbb;
        private LinearLayout rootLayout;
        public Context mContext;
        private View viewDivider;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.rootLayout = view.findViewById(R.id.root_layout_select);

            this.circleImageViewClassroomUserPic = view.findViewById(R.id.circle_image_view_pic);
            this.relativeLayoutCircleImageViewClassroom = view.findViewById(R.id.relative_layout_circle_image_view_pic);

            this.relativeLayoutOuterTextViewAbb = view.findViewById(R.id.relative_layout_text_view_abb);
            this.relativeLayoutInnerTextViewAbb = view.findViewById(R.id.relative_layout_inner_text_view_abb);
            this.textViewClassroomAbb = view.findViewById(R.id.text_view_abb);

            this.textViewClassroomTitle = view.findViewById(R.id.text_view_name);
            this.textViewClassroomFloor = view.findViewById(R.id.text_view_floor);
            this.textViewClassroomOccupiedBy = view.findViewById(R.id.text_view_occupied_by);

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
        return "EmployeePerformanceReviewSubItem[" + super.toString() + "]";
    }

}