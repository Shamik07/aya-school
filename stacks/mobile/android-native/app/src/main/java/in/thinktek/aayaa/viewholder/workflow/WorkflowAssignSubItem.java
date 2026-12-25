package in.thinktek.aayaa.viewholder.workflow;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_SMALL;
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
import com.daasuu.ahp.AnimateHorizontalProgressBar;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;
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
import in.thinktek.aayaa.ui.activity.chat.AssignChatActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class WorkflowAssignSubItem extends WorkflowAssignAbstractModelItem<WorkflowAssignSubItem.ChildViewHolder>
        implements ISectionable<WorkflowAssignSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = WorkflowAssignSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;
    private String id;

    public WorkflowAssignSubItem(String id) {
        super(id);
        this.id = id;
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
        return R.layout.list_item_workflow_plans;
    }

    @Override
    public int hashCode() {
        return id.hashCode();
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @Override
    public boolean equals(Object inObject) {
        if (inObject instanceof WorkflowAssignSubItem) {
            WorkflowAssignSubItem inItem = (WorkflowAssignSubItem) inObject;
            return this.id.equals(inItem.id);
        }
        return false;
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, List<Object> payloads) {
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getAssignTaskTitle() != null && getAssignTaskTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewAssignTaskTitle, getAssignTaskTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }

                if (getUserName() != null && getUserName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewAssignTaskCreatorName, getUserName(), adapter.getFilter(String.class),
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
            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(holder.rootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));

            holder.textViewAssignTaskTitle.setText(getAssignTaskTitle());
            holder.textViewAssignTaskTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewAssignTaskTitle.setTextColor(ContextCompat.getColor(holder.textViewAssignTaskTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            if (getAssignTaskLastMessage().isEmpty() || getAssignTaskLastMessage().equalsIgnoreCase("")) {
                holder.textViewLastMessage.setVisibility(View.GONE);
            } else {
                holder.textViewLastMessage.setVisibility(View.VISIBLE);
                holder.textViewLastMessage.setText(getAssignTaskLastMessage());
                holder.textViewLastMessage.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewLastMessage.setTextColor(ContextCompat.getColor(holder.textViewLastMessage.getContext(),
                        ColorProvider.ColorSecondaryText()));
            }

            holder.textViewDateStarted.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDateStarted.setTextColor(ContextCompat.getColor(holder.textViewDateStarted.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewExpiringIn.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewExpiringIn.setTextColor(ContextCompat.getColor(holder.textViewExpiringIn.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getAssignTaskState() == 0) {
                holder.textViewLastMessage.setVisibility(View.VISIBLE);
                holder.textViewDateStarted.setText("Started - " + getAssignTaskStartDate());
                holder.textViewExpiringIn.setText("Expiring in - " + getAssignTaskExpiryDate());
            } else if (getAssignTaskState() == 1) {
                holder.textViewLastMessage.setVisibility(View.GONE);
                holder.textViewDateStarted.setText("Starting in - " + getAssignTaskStartDate());
                holder.textViewExpiringIn.setText("Expiring in - " + getAssignTaskExpiryDate());
            } else if (getAssignTaskState() == 2) {
                holder.textViewLastMessage.setVisibility(View.VISIBLE);
                holder.textViewDateStarted.setText("Started - " + getAssignTaskStartDate());
                holder.textViewExpiringIn.setText("Expired - " + getAssignTaskExpiryDate());
            } else if (getAssignTaskState() == 3) {
                holder.textViewLastMessage.setVisibility(View.VISIBLE);
                holder.textViewDateStarted.setText("Started - " + getAssignTaskStartDate());
                holder.textViewExpiringIn.setText("Expired - " + getAssignTaskExpiryDate());
            }

            holder.textViewTask0Percent.setText("0 %");
            holder.textViewTask0Percent.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTask0Percent.setTextColor(ContextCompat.getColor(holder.textViewTask0Percent.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewTask100Percent.setText("100 %");
            holder.textViewTask100Percent.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTask100Percent.setTextColor(ContextCompat.getColor(holder.textViewTask100Percent.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getAssignTaskHasSteps() > 0) {
                holder.linearLayoutSteps.setVisibility(View.VISIBLE);
                holder.textViewNumberOfSteps.setText("Number of steps - " + String.valueOf(getAssignTaskTotalNumberOfSteps()));
                holder.textViewNumberOfSteps.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewNumberOfSteps.setTextColor(ContextCompat.getColor(
                        holder.textViewNumberOfSteps.getContext(),
                        ColorProvider.ColorSecondaryText()));

                holder.textViewCompletedSteps.setText("Completed steps - " + String.valueOf(getAssignTaskTotalNumberOfCompletedSteps()));
                holder.textViewCompletedSteps.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewCompletedSteps.setTextColor(ContextCompat.getColor(
                        holder.textViewCompletedSteps.getContext(),
                        ColorProvider.ColorSecondaryText()));

                holder.animateHorizontalProgressBar.setMaxWithAnim(getAssignTaskTotalNumberOfSteps());
                holder.animateHorizontalProgressBar.setProgressWithAnim(getAssignTaskTotalNumberOfCompletedSteps());
            } else {
                holder.linearLayoutSteps.setVisibility(View.GONE);
                if (getAssignTaskState() == 3) {
                    holder.animateHorizontalProgressBar.setMaxWithAnim(100);
                    holder.animateHorizontalProgressBar.setProgressWithAnim(100);
                } else {
                    holder.animateHorizontalProgressBar.setMaxWithAnim(100);
                    holder.animateHorizontalProgressBar.setProgressWithAnim(0);
                }
            }

            holder.textViewNoPeopleTag.setText("No of people");
            holder.textViewNoPeopleTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNoPeopleTag.setTextColor(ContextCompat.getColor(holder.textViewNoPeopleTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewNoPeople.setText(getNumberOfPeopleAssignTask());
            holder.textViewNoPeople.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNoPeople.setTextColor(ContextCompat.getColor(holder.textViewNoPeople.getContext(),
                    R.color.ColorWhite));
            holder.textViewNoPeople.setBackground(ContextCompat.getDrawable(holder.textViewNoPeople.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            if (getAssignTaskHasImage() > 0) {
                holder.circleImageViewLevel2Pic.setVisibility(View.VISIBLE);
                holder.relativeLayoutLevel2Pic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewLevel2Abb.setVisibility(View.GONE);
                holder.textViewLevel2Abb.setVisibility(View.GONE);

                String imageLink = getAssignTaskImageLink();

                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewLevel2Pic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewLevel2Pic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewLevel2Pic.getContext()).clear(
                            holder.circleImageViewLevel2Pic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewLevel2Pic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                if (getIsCreator() > 0) {
                    holder.circleImageViewLevel2Pic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                } else {
                    holder.circleImageViewLevel2Pic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary(getAssignTaskUserSubAccountType())));
                }

                holder.circleImageViewLevel2Pic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewLevel2Pic.setVisibility(View.GONE);
                holder.relativeLayoutLevel2Pic.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewLevel2Abb.setVisibility(View.VISIBLE);
                holder.textViewLevel2Abb.setVisibility(View.VISIBLE);

                holder.textViewLevel2Abb.setText(getAssignTaskAbb());
                holder.textViewLevel2Abb.setTypeface(mTypefaceHeading);
                holder.textViewLevel2Abb.setTextColor(ContextCompat.getColor(holder.textViewLevel2Abb.getContext()
                        , R.color.ColorWhite));
                if (getIsCreator() > 0) {
                    holder.textViewLevel2Abb.setBackground(ContextCompat.getDrawable(holder.textViewLevel2Abb.getContext(),
                            CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    holder.relativeLayoutInnerTextViewLevel2Abb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLevel2Abb.getContext(),
                            CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                } else {
                    holder.textViewLevel2Abb.setBackground(ContextCompat.getDrawable(holder.textViewLevel2Abb.getContext(),
                            CircleProvider.ColorPrimary(getAssignTaskUserSubAccountType())));
                    holder.relativeLayoutInnerTextViewLevel2Abb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLevel2Abb.getContext(),
                            CircleProvider.ColorDark(getAssignTaskUserSubAccountType())));
                }
            }

            holder.relativeLayoutLevel1And3Main.setVisibility(View.VISIBLE);

            if (Integer.parseInt(getAssignTaskTotalMessageCount()) > 0) {
                holder.textViewLevel1Abb.setText(getAssignTaskTotalMessageCount());
                holder.textViewLevel1Abb.setVisibility(View.VISIBLE);
            } else {
                holder.textViewLevel1Abb.setVisibility(View.GONE);
            }

            holder.textViewLevel1Abb.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewLevel1Abb.setTextColor(ContextCompat.getColor(holder.textViewLevel1Abb.getContext(), R.color.ColorWhite));
            holder.textViewLevel1Abb.setBackground(ContextCompat.getDrawable(holder.textViewLevel1Abb.getContext(),
                    R.drawable.circle_attendance_present));

            if (getIsCreator() > 0) {
                holder.textViewAssignTaskCreatorName.setVisibility(View.GONE);

                holder.circleImageViewLevel3Pic.setVisibility(View.GONE);
                holder.relativeLayoutLevel3Pic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewLevel3Abb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewLevel3Abb.setVisibility(View.GONE);
                holder.textViewLevel3Abb.setVisibility(View.GONE);
            } else {
                holder.textViewAssignTaskCreatorName.setText(getUserName());
                holder.textViewAssignTaskCreatorName.setVisibility(View.VISIBLE);
                holder.textViewAssignTaskCreatorName.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewAssignTaskCreatorName.setTextColor(ContextCompat.getColor(
                        holder.textViewAssignTaskCreatorName.getContext(),
                        ColorProvider.ColorUserPrimaryText(getAssignTaskUserSubAccountType())));

                if (getUserHasImage() > 0) {
                    holder.circleImageViewLevel3Pic.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLevel3Pic.setVisibility(View.VISIBLE);

                    holder.relativeLayoutOuterTextViewLevel3Abb.setVisibility(View.GONE);
                    holder.relativeLayoutInnerTextViewLevel3Abb.setVisibility(View.GONE);
                    holder.textViewLevel3Abb.setVisibility(View.GONE);

                    String imageLink = getUserImageLink();
                    Log.d("JSON", "imageLink Pre " + imageLink);
                    if (imageLink == null) {
                        imageLink = "http:\\/\\/scontent-a-fra.cdninstagram.com\\/hphotos-xpf1\\/t51.2885-15\\/s306x306\\/e15\\/10665483_429615813855717_1490926670_n.jpg";
                    }
                    imageLink = getUserImageLink();
                    if (imageLink != null) {

                        if (imageLink.endsWith("gif")) {
                            Glide.with(holder.circleImageViewLevel3Pic.getContext())
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewLevel3Pic);
                        } else {
                            Glide.with(holder.circleImageViewLevel3Pic.getContext())
                                    .asBitmap()
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewLevel3Pic);
                        }
                    } else {
                        Glide.with(holder.circleImageViewLevel3Pic.getContext()).clear(
                                holder.circleImageViewLevel3Pic.getRootView());
                        holder.circleImageViewLevel3Pic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }

                    holder.circleImageViewLevel3Pic.setBorderColor(ContextCompat.getColor(holder.circleImageViewLevel3Pic.getContext(), ColorProvider.ColorPrimary(getAssignTaskUserSubAccountType())));
                    holder.circleImageViewLevel3Pic.setBorderWidth(CIRCLE_STROKE_SMALL);
                } else {
                    holder.circleImageViewLevel3Pic.setVisibility(View.GONE);
                    holder.relativeLayoutLevel3Pic.setVisibility(View.GONE);

                    holder.relativeLayoutOuterTextViewLevel3Abb.setVisibility(View.VISIBLE);
                    holder.relativeLayoutInnerTextViewLevel3Abb.setVisibility(View.VISIBLE);
                    holder.textViewLevel3Abb.setVisibility(View.VISIBLE);

                    holder.textViewLevel3Abb.setText(getUserAbb());
                    holder.textViewLevel3Abb.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLevel3Abb.setTextColor(ContextCompat.getColor(holder.textViewLevel3Abb.getContext(), R.color.ColorWhite));
                    holder.textViewLevel3Abb.setBackground(ContextCompat.getDrawable(holder.textViewLevel3Abb.getContext(), CircleProvider.ColorPrimary(getAssignTaskUserSubAccountType())));
                    holder.relativeLayoutInnerTextViewLevel3Abb.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorDark(getAssignTaskUserSubAccountType())));
                }
            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), AssignChatActivity.class);
                launchNewIntent.putExtra("assign_title", getAssignTaskTitle());
                launchNewIntent.putExtra("room", getAssignTaskRoom());
                launchNewIntent.putExtra("assign_task_id", getAssignTaskId());
                switch (getAssignTaskState()) {
                    case 0: {
                        launchNewIntent.putExtra("is_closed", 0);
                        launchNewIntent.putExtra("assign_sub_title", "Task is live");
                        launchNewIntent.putExtra("date_created", "Expiring in " + getAssignTaskExpiryDate());
                    }
                    break;

                    case 1: {
                        launchNewIntent.putExtra("is_closed", 0);
                        launchNewIntent.putExtra("assign_sub_title", "Task is proposed");
                        launchNewIntent.putExtra("date_created", "Starts in " + getAssignTaskStartDate());
                    }
                    break;

                    case 2: {
                        launchNewIntent.putExtra("is_closed", 0);
                        launchNewIntent.putExtra("assign_sub_title", "Task is expired");
                        launchNewIntent.putExtra("date_created", "Expired " + getAssignTaskExpiryDate());
                    }
                    break;

                    case 3: {
                        launchNewIntent.putExtra("is_closed", 1);
                        launchNewIntent.putExtra("assign_sub_title", "Task is closed");
                        launchNewIntent.putExtra("date_created", "Started " + getAssignTaskStartDate());
                    }
                    break;
                }
                launchNewIntent.putExtra("is_creator", getIsCreator());
                launchNewIntent.putExtra("is_mute", getIsMute());
                launchNewIntent.putExtra("assign_has_image", getAssignTaskHasImage());
                launchNewIntent.putExtra("assign_image_link", getAssignTaskImageLink());
                launchNewIntent.putExtra("assign_abb", getAssignTaskAbb());
                launchNewIntent.putExtra("assign_user_sub_account_type", getAssignTaskUserSubAccountType());
                launchNewIntent.putExtra("assign_description", getAssignTaskDescription());
                view.getContext().startActivity(launchNewIntent);
            }
        });


        setAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        String name = "";
        if (getAssignTaskTitle() != null) {
            name = getAssignTaskTitle();
            Log.v(TAG, "filter called! " + getAssignTaskTitle().toLowerCase().trim().contains(constraint));
        }
        return (getAssignTaskTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout rootLayout, linearLayoutMainContent;

        RelativeLayout relativeLayoutLevel2PicMain, relativeLayoutLevel2Pic;
        CircleImageView circleImageViewLevel2Pic;
        RelativeLayout relativeLayoutOuterTextViewLevel2Abb, relativeLayoutInnerTextViewLevel2Abb;
        TextView textViewLevel2Abb;

        RelativeLayout relativeLayoutLevel1And3Main;
        TextView textViewLevel1Abb;
        RelativeLayout relativeLayoutLevel3ImageMain, relativeLayoutLevel3Pic;
        CircleImageView circleImageViewLevel3Pic;
        RelativeLayout relativeLayoutOuterTextViewLevel3Abb, relativeLayoutInnerTextViewLevel3Abb;
        TextView textViewLevel3Abb;

        TextView textViewAssignTaskTitle;
        TextView textViewAssignTaskCreatorName;
        TextView textViewLastMessage;

        LinearLayout linearLayoutSteps;
        TextView textViewNumberOfSteps;
        TextView textViewCompletedSteps;

        LinearLayout linearLayoutDates;
        TextView textViewDateStarted, textViewExpiringIn;

        LinearLayout linearLayoutNoOfPeople;
        TextView textViewNoPeopleTag;
        TextView textViewNoPeople;

        private View viewDivider;

        private AnimateHorizontalProgressBar animateHorizontalProgressBar;
        LinearLayout linearLayoutProgressBar;
        TextView textViewTask0Percent, textViewTask100Percent;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout);

            this.linearLayoutMainContent = view.findViewById(R.id.linear_layout_main_content);

            this.relativeLayoutLevel2PicMain = view.findViewById(R.id.relative_layout_level_2_pic_main);
            this.relativeLayoutLevel2Pic = view.findViewById(R.id.relative_layout_level_2_pic);
            this.circleImageViewLevel2Pic = view.findViewById(R.id.circle_image_view_level_2_pic);
            this.relativeLayoutOuterTextViewLevel2Abb = view.findViewById(R.id.relative_layout_outer_text_view_level_2_abb);
            this.relativeLayoutInnerTextViewLevel2Abb = view.findViewById(R.id.relative_layout_inner_text_view_level_2_abb);
            this.textViewLevel2Abb = view.findViewById(R.id.text_view_level_2_abb);

            this.relativeLayoutLevel1And3Main = view.findViewById(R.id.relative_layout_level_1_3_main);

            this.textViewLevel1Abb = view.findViewById(R.id.text_view_level_1_abb);
            this.relativeLayoutLevel3ImageMain = view.findViewById(R.id.relative_layout_level_3_image_main);
            this.relativeLayoutLevel3Pic = view.findViewById(R.id.relative_layout_image_view_level_3_pic);
            this.circleImageViewLevel3Pic = view.findViewById(R.id.circle_image_view_level_3_pic);

            this.relativeLayoutOuterTextViewLevel3Abb = view.findViewById(R.id.relative_layout_outer_text_view_level_3_abb);
            this.relativeLayoutInnerTextViewLevel3Abb = view.findViewById(R.id.relative_layout_inner_text_view_level_3_abb);
            this.textViewLevel3Abb = view.findViewById(R.id.text_view_level_3_abb);

            this.textViewAssignTaskTitle = view.findViewById(R.id.text_view_plan_title);
            this.textViewAssignTaskCreatorName = view.findViewById(R.id.text_view_plan_creator_name);
            this.textViewLastMessage = view.findViewById(R.id.text_view_last_message);

            this.linearLayoutSteps = view.findViewById(R.id.linear_layout_steps);
            this.textViewNumberOfSteps = view.findViewById(R.id.text_view_number_of_steps);
            this.textViewCompletedSteps = view.findViewById(R.id.text_view_completed_steps);

            this.linearLayoutNoOfPeople = view.findViewById(R.id.linear_layout_no_of_people);
            this.textViewNoPeopleTag = view.findViewById(R.id.text_view_no_of_people_tag);
            this.textViewNoPeople = view.findViewById(R.id.text_view_no_of_days);

            this.linearLayoutDates = view.findViewById(R.id.linear_layout_dates);
            this.textViewDateStarted = view.findViewById(R.id.text_view_date_created);
            this.textViewExpiringIn = view.findViewById(R.id.text_view_expiring_in);

            this.animateHorizontalProgressBar = view.findViewById(R.id.animate_progress_bar);
            this.linearLayoutProgressBar = view.findViewById(R.id.linear_layout_progress_bar);
            this.textViewTask0Percent = view.findViewById(R.id.text_view_task_0_percent);
            this.textViewTask100Percent = view.findViewById(R.id.text_view_task_100_percent);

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
        return "WorkflowAssignSubItem[" + super.toString() + "]";
    }

}