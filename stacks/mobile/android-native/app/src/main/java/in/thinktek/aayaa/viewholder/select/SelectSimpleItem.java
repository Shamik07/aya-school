package in.thinktek.aayaa.viewholder.select;

import static android.app.Activity.RESULT_OK;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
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
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.ui.activity.list.SelectActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class SelectSimpleItem extends SelectAbstractModelItem<SelectSimpleItem.ParentViewHolder>
        implements IFlexible<SelectSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = SelectSimpleItem.class.getSimpleName();

    public SelectSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public String toString() {
        return "SelectSimpleItem[" + super.toString() + "]";
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_select;
    }

    @Override
    public ParentViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ParentViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ParentViewHolder holder,
                               int position, List<Object> payloads) {
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getSelectName() != null && getSelectName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewSelectName, getSelectName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        try {
            holder.linearLayoutSelectRootLayout.setVisibility(getSelectRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.linearLayoutSelectRootLayout.getVisibility() == View.VISIBLE) {
            final ParentViewHolder parentViewHolder = holder;

            holder.linearLayoutSelectRootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.linearLayoutSelectRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));

            holder.textViewSelectName.setText(getSelectName());
            holder.textViewSelectName.setTypeface(AppConstants.mTypefaceHeading);
            if (isSelectHasExtras()) {
                holder.textViewSelectName.setTextColor(ContextCompat.getColor(holder.textViewSelectName.getContext(),
                        ColorProvider.ColorPrimary(getSelectUserSubAccountType())));
            } else {
                holder.textViewSelectName.setTextColor(ContextCompat.getColor(holder.textViewSelectName.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            holder.textViewSelectDescription.setText(getSelectDescription());
            holder.textViewSelectDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSelectDescription.setTextColor(ContextCompat.getColor(holder.textViewSelectDescription.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(), ColorProvider.ColorBackground()));

            if (isSelectHasExtras()) {
                holder.imageViewUserOnline.setVisibility(View.VISIBLE);
                holder.textViewAttendance.setVisibility(View.VISIBLE);
                if (getSelectUserIsOnline() > 0) {
                    holder.imageViewUserOnline.setImageDrawable(ContextCompat.getDrawable(holder.imageViewUserOnline.getContext(),
                            R.drawable.circle_user_available));
                } else {
                    holder.imageViewUserOnline.setImageDrawable(ContextCompat.getDrawable(holder.imageViewUserOnline.getContext(),
                            R.drawable.circle_user_not_available));
                }

                String selectUserAccountType = General.getUserAccountTypeFromUserSubAccountType(getSelectUserSubAccountType());
                holder.textViewAttendance.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewAttendance.setTextColor(ContextCompat.getColor(holder.textViewAttendance.getContext(), R.color.ColorWhite));

                if (selectUserAccountType.equalsIgnoreCase("student")) {
                    switch (getSelectAttendanceToday()) {
                        case 0: {
                            /*NA*/
                            holder.textViewAttendance.setText("NA");
                            holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                                    R.drawable.bg_bubble_attendance_na));
                        }
                        break;

                        case 1: {
                            /*Absent*/
                            holder.textViewAttendance.setText("Absent");
                            holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                                    R.drawable.bg_bubble_attendance_absent));
                        }
                        break;

                        case 2: {
                            /*Present*/
                            holder.textViewAttendance.setText("Present");
                            holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                                    R.drawable.bg_bubble_attendance_present));
                        }
                        break;

                        case 3: {
                            /*Late*/
                            holder.textViewAttendance.setText("Late");
                            holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                                    R.drawable.bg_bubble_attendance_late));
                        }
                        break;

                        case 4: {
                            /*Pending*/
                            holder.textViewAttendance.setText("Pending");
                            holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                                    R.drawable.bg_bubble_attendance_pending));
                        }
                        break;

                        case 5: {
                            /*Holiday*/
                            holder.textViewAttendance.setText("Holiday");
                            holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                                    R.drawable.bg_bubble_attendance_holiday));
                        }
                        break;

                        case 6: {
                            /*Don't show*/
                            holder.textViewAttendance.setVisibility(View.GONE);
                        }
                        break;
                    }
                } else {
                    switch (getSelectAttendanceToday()) {
                        case 0: {
                            /*Absent*/
                            holder.textViewAttendance.setText("Absent");
                            holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                                    R.drawable.bg_bubble_attendance_absent));
                        }
                        break;

                        case 1: {
                            /*Present*/
                            holder.textViewAttendance.setText("Present");
                            holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                                    R.drawable.bg_bubble_attendance_present));
                        }
                        break;

                        case 2: {
                            /*Late*/
                            holder.textViewAttendance.setText("Late");
                            holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                                    R.drawable.bg_bubble_attendance_late));
                        }
                        break;

                        case 3: {
                            /*Pending*/
                            holder.textViewAttendance.setText("Pending");
                            holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                                    R.drawable.bg_bubble_attendance_pending));
                        }
                        break;

                        case 4: {
                            /*Holiday*/
                            holder.textViewAttendance.setText("Holiday");
                            holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                                    R.drawable.bg_bubble_attendance_holiday));
                        }
                        break;

                        case 5: {
                            /*NA*/
                            holder.textViewAttendance.setText("NA");
                            holder.textViewAttendance.setBackground(ContextCompat.getDrawable(holder.textViewAttendance.getContext(),
                                    R.drawable.bg_bubble_attendance_na));
                        }
                        break;

                        case 6: {
                            /*Don't show*/
                            holder.textViewAttendance.setVisibility(View.GONE);
                        }
                        break;
                    }
                }
            } else {
                holder.imageViewUserOnline.setVisibility(View.GONE);
                holder.textViewAttendance.setVisibility(View.GONE);
            }

            if (getSelectHasImage() > 0) {
                holder.circleImageViewSelectUserPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutCircleImageViewSelect.setVisibility(View.VISIBLE);
                holder.relativeLayoutOuterTextViewAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewAbb.setVisibility(View.GONE);
                holder.textViewSelectAbb.setVisibility(View.GONE);

                String imageLink = getSelectImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewSelectUserPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewSelectUserPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewSelectUserPic.getContext()).clear(
                            holder.circleImageViewSelectUserPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewSelectUserPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                if (isSelectHasExtras()) {
                    holder.circleImageViewSelectUserPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary(getSelectUserSubAccountType())));
                } else {
                    holder.circleImageViewSelectUserPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                }

                holder.circleImageViewSelectUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewSelectUserPic.setVisibility(View.GONE);
                holder.relativeLayoutCircleImageViewSelect.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewAbb.setVisibility(View.VISIBLE);
                holder.textViewSelectAbb.setVisibility(View.VISIBLE);

                holder.textViewSelectAbb.setText(getSelectAbb());
                holder.textViewSelectAbb.setTypeface(mTypefaceHeading);

                if (isSelectHasExtras()) {
                    holder.relativeLayoutInnerTextViewAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewAbb.getContext(), CircleProvider.ColorDark(getSelectUserSubAccountType())));
                    holder.textViewSelectAbb.setBackground(ContextCompat.getDrawable(holder.textViewSelectAbb.getContext(), CircleProvider.ColorDark(getSelectUserSubAccountType())));
                } else {
                    holder.relativeLayoutInnerTextViewAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                    holder.textViewSelectAbb.setBackground(ContextCompat.getDrawable(holder.textViewSelectAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                }
            }

            holder.linearLayoutSelectRootLayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), SelectActivity.class);
                    launchNewIntent.putExtra("select_id", getSelectId());
                    launchNewIntent.putExtra("select_title", getSelectName());
                    launchNewIntent.putExtra("select_description", getSelectDescription());
                    launchNewIntent.putExtra("select_has_image", getSelectHasImage());
                    launchNewIntent.putExtra("select_abb", getSelectAbb());
                    launchNewIntent.putExtra("select_image_link", getSelectImageLink());
                    if (isSelectHasExtras()) {
                        launchNewIntent.putExtra("select_user_sub_account_type", getSelectUserSubAccountType());
                    }
                    ((Activity) view.getContext()).setResult(RESULT_OK, launchNewIntent);
                    ((Activity) view.getContext()).finish();
                }
            });
        }

        setSelectAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getSelectName() != null) {
            name = getSelectName();
            Log.v(TAG, "filter called! " + name.toLowerCase().trim().contains(constraint));
        }
        return (getSelectName() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private TextView textViewSelectName, textViewSelectDescription, textViewSelectAbb, textViewAttendance;
        private CircleImageView circleImageViewSelectUserPic;
        private RelativeLayout relativeLayoutCircleImageViewSelect, relativeLayoutOuterTextViewAbb, relativeLayoutInnerTextViewAbb;
        private LinearLayout linearLayoutSelectRootLayout;
        public Context mContext;
        private View viewDivider;
        private ImageView imageViewUserOnline;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.linearLayoutSelectRootLayout = view.findViewById(R.id.root_layout_select);

            this.circleImageViewSelectUserPic = view.findViewById(R.id.circle_image_view_pic);
            this.relativeLayoutCircleImageViewSelect = view.findViewById(R.id.relative_layout_circle_image_view_pic);

            this.relativeLayoutOuterTextViewAbb = view.findViewById(R.id.relative_layout_text_view_abb);
            this.relativeLayoutInnerTextViewAbb = view.findViewById(R.id.relative_layout_inner_text_view_abb);
            this.textViewSelectAbb = view.findViewById(R.id.text_view_abb);

            this.imageViewUserOnline = view.findViewById(R.id.image_view_user_online);

            this.textViewSelectName = view.findViewById(R.id.text_view_name);
            this.textViewSelectDescription = view.findViewById(R.id.text_view_description);
            this.textViewAttendance = view.findViewById(R.id.text_view_attendance);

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
}