package in.thinktek.aayaa.viewholder.examSection;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_SMALL;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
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
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.createEditView.examSection.CreateEditViewExamCoachNotificationActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ExamSectionExamCoachNotificationsSubItem extends ExamSectionExamCoachNotificationsAbstractModelItem<ExamSectionExamCoachNotificationsSubItem.ChildViewHolder>
        implements ISectionable<ExamSectionExamCoachNotificationsSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = ExamSectionExamCoachNotificationsSubItem.class.getSimpleName();

    private IHeader header;

    public ExamSectionExamCoachNotificationsSubItem(String id) {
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
        return R.layout.list_item_exam_section_exam_coach_notifications;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, List<Object> payloads) {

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

            holder.textViewLevel1Title.setText(getNotificationTitle());
            holder.textViewLevel1Title.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewLevel1Title.setTextColor(ContextCompat.getColor(holder.textViewLevel1Title.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewLevel2Name.setText("Exam - " + getExamTitle());
            holder.textViewLevel2Name.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewLevel2Name.setTextColor(ContextCompat.getColor(holder.textViewLevel2Name.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewLevel3Name.setText("Subject - " + getSubjectTitle());
            holder.textViewLevel3Name.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewLevel3Name.setTextColor(ContextCompat.getColor(holder.textViewLevel2Name.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewLevel4Name.setText("Division - " + getDivisionName());
            holder.textViewLevel4Name.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewLevel4Name.setTextColor(ContextCompat.getColor(holder.textViewLevel2Name.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewLevel5Name.setText("Teacher - " + getTeacherName());
            holder.textViewLevel5Name.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewLevel5Name.setTextColor(ContextCompat.getColor(holder.textViewLevel2Name.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewDate.setText("Date : " + getNotificationDate());
            holder.textViewDate.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDate.setTextColor(ContextCompat.getColor(holder.textViewDate.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewTime.setText("Time : " + getNotificationTime());
            holder.textViewTime.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTime.setTextColor(ContextCompat.getColor(holder.textViewTime.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewNoDaysTag.setText("Days before exam - ");
            holder.textViewNoDaysTag.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNoDaysTag.setTextColor(ContextCompat.getColor(holder.textViewNoDaysTag.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewNoDays.setText(getDaysBeforeExam());
            holder.textViewNoDays.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNoDays.setTextColor(ContextCompat.getColor(holder.textViewNoDays.getContext(),
                    R.color.ColorWhite));
            holder.textViewNoDays.setBackground(ContextCompat.getDrawable(holder.textViewNoDays.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            if (getExamHasImage() > 0) {
                holder.circleImageViewLevel2Pic.setVisibility(View.VISIBLE);
                holder.relativeLayoutLevel2Pic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewLevel2Abb.setVisibility(View.GONE);
                holder.textViewLevel2Abb.setVisibility(View.GONE);

                String imageLink = getExamImageLink();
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

                holder.circleImageViewLevel2Pic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

                holder.circleImageViewLevel2Pic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewLevel2Pic.setVisibility(View.GONE);
                holder.relativeLayoutLevel2Pic.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewLevel2Abb.setVisibility(View.VISIBLE);
                holder.textViewLevel2Abb.setVisibility(View.VISIBLE);

                holder.textViewLevel2Abb.setText(getExamAbb());
                holder.textViewLevel2Abb.setTypeface(mTypefaceHeading);
                holder.textViewLevel2Abb.setTextColor(ContextCompat.getColor(holder.textViewLevel2Abb.getContext()
                        , R.color.ColorWhite));
                holder.relativeLayoutInnerTextViewLevel2Abb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLevel2Abb.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewLevel2Abb.setBackground(ContextCompat.getDrawable(holder.textViewLevel2Abb.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }

            holder.relativeLayoutLevel1And3Main.setVisibility(View.VISIBLE);

            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("student")) {
                holder.textViewMessages.setVisibility(View.VISIBLE);
                holder.textViewMessages.setText(getNotificationMessage());
                holder.textViewMessages.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewMessages.setTextColor(ContextCompat.getColor(holder.textViewMessages.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewMessagesTag.setVisibility(View.VISIBLE);
                holder.textViewMessagesTag.setText("Teacher's message - ");
                holder.textViewMessagesTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewMessagesTag.setTextColor(ContextCompat.getColor(holder.textViewMessagesTag.getContext(),
                        ColorProvider.ColorSecondaryText()));

                holder.textViewLevel1Abb.setText(getSubjectAbb());
                holder.textViewLevel1Abb.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewLevel1Abb.setTextColor(ContextCompat.getColor(holder.textViewLevel1Abb.getContext(),
                        R.color.ColorWhite));
                holder.textViewLevel1Abb.setBackground(ContextCompat.getDrawable(holder.textViewLevel1Abb.getContext(),
                        R.drawable.circle_attendance_present));

                if (getTeacherHasImage() > 0) {
                    holder.circleImageViewLevel3Pic.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLevel3Pic.setVisibility(View.VISIBLE);

                    holder.relativeLayoutOuterTextViewLevel3Abb.setVisibility(View.GONE);
                    holder.relativeLayoutInnerTextViewLevel3Abb.setVisibility(View.GONE);
                    holder.textViewLevel3Abb.setVisibility(View.GONE);

                    String imageLink = getTeacherImageLink();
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

                    holder.circleImageViewLevel3Pic.setBorderColor(ContextCompat.getColor(
                            holder.circleImageViewLevel3Pic.getContext(),
                            ColorProvider.ColorPrimary("Teacher")));
                    holder.circleImageViewLevel3Pic.setBorderWidth(CIRCLE_STROKE_SMALL);
                } else {
                    holder.circleImageViewLevel3Pic.setVisibility(View.GONE);
                    holder.relativeLayoutLevel3Pic.setVisibility(View.GONE);

                    holder.relativeLayoutOuterTextViewLevel3Abb.setVisibility(View.VISIBLE);
                    holder.relativeLayoutInnerTextViewLevel3Abb.setVisibility(View.VISIBLE);
                    holder.textViewLevel3Abb.setVisibility(View.VISIBLE);

                    holder.textViewLevel3Abb.setText(getTeacherAbb());
                    holder.textViewLevel3Abb.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLevel3Abb.setTextColor(ContextCompat.getColor(
                            holder.textViewLevel3Abb.getContext(), R.color.ColorWhite));
                    holder.textViewLevel3Abb.setBackground(ContextCompat.getDrawable(
                            holder.textViewLevel3Abb.getContext(), CircleProvider.ColorPrimary("Teacher")));
                    holder.relativeLayoutInnerTextViewLevel3Abb.setBackground(ContextCompat.getDrawable(
                            holder.itemView.getContext(), CircleProvider.ColorDark("Teacher")));
                }
            } else if (USER_ACCOUNT_TYPE.equalsIgnoreCase("guardian")) {
                holder.textViewMessages.setVisibility(View.VISIBLE);
                holder.textViewMessages.setText("Teacher's message - " + getNotificationMessage());
                holder.textViewMessages.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewMessages.setTextColor(ContextCompat.getColor(holder.textViewMessages.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewMessagesTag.setVisibility(View.VISIBLE);
                holder.textViewMessagesTag.setText("Teacher's message - ");
                holder.textViewMessagesTag.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewMessagesTag.setTextColor(ContextCompat.getColor(holder.textViewMessagesTag.getContext(),
                        ColorProvider.ColorSecondaryText()));

                holder.textViewLevel1Abb.setText(getSubjectAbb());
                holder.textViewLevel1Abb.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewLevel1Abb.setTextColor(ContextCompat.getColor(holder.textViewLevel1Abb.getContext(),
                        R.color.ColorWhite));
                holder.textViewLevel1Abb.setBackground(ContextCompat.getDrawable(holder.textViewLevel1Abb.getContext(),
                        R.drawable.circle_attendance_present));

                if (getTeacherHasImage() > 0) {
                    holder.circleImageViewLevel3Pic.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLevel3Pic.setVisibility(View.VISIBLE);

                    holder.relativeLayoutOuterTextViewLevel3Abb.setVisibility(View.GONE);
                    holder.relativeLayoutInnerTextViewLevel3Abb.setVisibility(View.GONE);
                    holder.textViewLevel3Abb.setVisibility(View.GONE);

                    String imageLink = getTeacherImageLink();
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

                    holder.circleImageViewLevel3Pic.setBorderColor(ContextCompat.getColor(holder.circleImageViewLevel3Pic.getContext(), ColorProvider.ColorPrimary("Teacher")));
                    holder.circleImageViewLevel3Pic.setBorderWidth(CIRCLE_STROKE_SMALL);
                } else {
                    holder.circleImageViewLevel3Pic.setVisibility(View.GONE);
                    holder.relativeLayoutLevel3Pic.setVisibility(View.GONE);

                    holder.relativeLayoutOuterTextViewLevel3Abb.setVisibility(View.VISIBLE);
                    holder.relativeLayoutInnerTextViewLevel3Abb.setVisibility(View.VISIBLE);
                    holder.textViewLevel3Abb.setVisibility(View.VISIBLE);

                    holder.textViewLevel3Abb.setText(getTeacherAbb());
                    holder.textViewLevel3Abb.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLevel3Abb.setTextColor(ContextCompat.getColor(holder.textViewLevel3Abb.getContext(), R.color.ColorWhite));
                    holder.textViewLevel3Abb.setBackground(ContextCompat.getDrawable(holder.textViewLevel3Abb.getContext(), CircleProvider.ColorPrimary("Teacher")));
                    holder.relativeLayoutInnerTextViewLevel3Abb.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorDark("Teacher")));
                }
            } else if (USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
                holder.textViewMessages.setVisibility(View.GONE);
                holder.textViewMessagesTag.setVisibility(View.GONE);

                holder.textViewLevel1Abb.setText(getSubjectAbb());
                holder.textViewLevel1Abb.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewLevel1Abb.setTextColor(ContextCompat.getColor(holder.textViewLevel1Abb.getContext(), R.color.ColorWhite));
                holder.textViewLevel1Abb.setBackground(ContextCompat.getDrawable(holder.textViewLevel1Abb.getContext(), R.drawable.circle_attendance_present));

                if (getDivisionHasImage() > 0) {
                    holder.circleImageViewLevel3Pic.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLevel3Pic.setVisibility(View.VISIBLE);

                    holder.relativeLayoutOuterTextViewLevel3Abb.setVisibility(View.GONE);
                    holder.relativeLayoutInnerTextViewLevel3Abb.setVisibility(View.GONE);
                    holder.textViewLevel3Abb.setVisibility(View.GONE);

                    String imageLink = getDivisionImageLink();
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

                    holder.circleImageViewLevel3Pic.setBorderColor(ContextCompat.getColor(holder.circleImageViewLevel3Pic.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    holder.circleImageViewLevel3Pic.setBorderWidth(CIRCLE_STROKE_SMALL);
                } else {
                    holder.circleImageViewLevel3Pic.setVisibility(View.GONE);
                    holder.relativeLayoutLevel3Pic.setVisibility(View.GONE);

                    holder.relativeLayoutOuterTextViewLevel3Abb.setVisibility(View.VISIBLE);
                    holder.relativeLayoutInnerTextViewLevel3Abb.setVisibility(View.VISIBLE);
                    holder.textViewLevel3Abb.setVisibility(View.VISIBLE);

                    holder.textViewLevel3Abb.setText(getDivisionAbb());
                    holder.textViewLevel3Abb.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLevel3Abb.setTextColor(ContextCompat.getColor(holder.textViewLevel3Abb.getContext(), R.color.ColorWhite));
                    holder.textViewLevel3Abb.setBackground(ContextCompat.getDrawable(holder.textViewLevel3Abb.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    holder.relativeLayoutInnerTextViewLevel3Abb.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                }
            } else if (USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")) {
                holder.textViewMessages.setVisibility(View.GONE);
                holder.textViewMessagesTag.setVisibility(View.GONE);

                holder.textViewLevel1Abb.setText(getDivisionAbb());
                holder.textViewLevel1Abb.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewLevel1Abb.setTextColor(ContextCompat.getColor(holder.textViewLevel1Abb.getContext(), R.color.ColorWhite));
                holder.textViewLevel1Abb.setBackground(ContextCompat.getDrawable(holder.textViewLevel1Abb.getContext(), R.drawable.circle_attendance_present));

                if (getTeacherHasImage() > 0) {
                    holder.circleImageViewLevel3Pic.setVisibility(View.VISIBLE);
                    holder.relativeLayoutLevel3Pic.setVisibility(View.VISIBLE);

                    holder.relativeLayoutOuterTextViewLevel3Abb.setVisibility(View.GONE);
                    holder.relativeLayoutInnerTextViewLevel3Abb.setVisibility(View.GONE);
                    holder.textViewLevel3Abb.setVisibility(View.GONE);

                    String imageLink = getTeacherImageLink();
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

                    holder.circleImageViewLevel3Pic.setBorderColor(ContextCompat.getColor(
                            holder.circleImageViewLevel3Pic.getContext(), ColorProvider.ColorPrimary("Teacher")));
                    holder.circleImageViewLevel3Pic.setBorderWidth(CIRCLE_STROKE_SMALL);
                } else {
                    holder.circleImageViewLevel3Pic.setVisibility(View.GONE);
                    holder.relativeLayoutLevel3Pic.setVisibility(View.GONE);

                    holder.relativeLayoutOuterTextViewLevel3Abb.setVisibility(View.VISIBLE);
                    holder.relativeLayoutInnerTextViewLevel3Abb.setVisibility(View.VISIBLE);
                    holder.textViewLevel3Abb.setVisibility(View.VISIBLE);

                    holder.textViewLevel3Abb.setText(getTeacherAbb());
                    holder.textViewLevel3Abb.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewLevel3Abb.setTextColor(ContextCompat.getColor(
                            holder.textViewLevel3Abb.getContext(), R.color.ColorWhite));
                    holder.textViewLevel3Abb.setBackground(ContextCompat.getDrawable(
                            holder.textViewLevel3Abb.getContext(), CircleProvider.ColorPrimary("Teacher")));
                    holder.relativeLayoutInnerTextViewLevel3Abb.setBackground(ContextCompat.getDrawable(
                            holder.itemView.getContext(), CircleProvider.ColorDark("Teacher")));
                }
            }

            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin") || USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewExamCoachNotificationActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("exam_coach_notification_id", getExamCoachNotificationId());
                        launchNewIntent.putExtra("notification_title", getNotificationTitle());
                        view.getContext().startActivity(launchNewIntent);
                        // ((Activity)view.getContext()).finish();
                    }
                });
            }
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getNotificationTitle() != null && getNotificationTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewLevel1Title, getNotificationTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getExamTitle() != null) {
            name = getExamTitle();
            Log.v(TAG, "filter called! " + getExamTitle().toLowerCase().trim().contains(constraint));
        }
        return (getExamTitle() != null && name.toLowerCase().trim().contains(constraint));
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

        TextView textViewLevel1Title;
        TextView textViewLevel2Name;
        TextView textViewLevel3Name;
        TextView textViewLevel4Name;
        TextView textViewLevel5Name;

        LinearLayout linearLayoutDateTime;
        TextView textViewDate, textViewTime;

        LinearLayout linearLayoutNoOfDays;
        TextView textViewNoDaysTag;
        TextView textViewNoDays;

        TextView textViewMessages;
        TextView textViewMessagesTag;

        private View viewDivider;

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

            this.textViewLevel1Title = view.findViewById(R.id.text_view_level_1_title);
            this.textViewLevel2Name = view.findViewById(R.id.text_view_level_2_name);
            this.textViewLevel3Name = view.findViewById(R.id.text_view_level_3_name);
            this.textViewLevel4Name = view.findViewById(R.id.text_view_level_4_name);
            this.textViewLevel5Name = view.findViewById(R.id.text_view_level_5_name);

            this.linearLayoutDateTime = view.findViewById(R.id.linear_layout_date_time);
            this.textViewDate = view.findViewById(R.id.text_view_date);
            this.textViewTime = view.findViewById(R.id.text_view_time);

            this.textViewMessages = view.findViewById(R.id.text_view_message);
            this.textViewMessagesTag = view.findViewById(R.id.text_view_message_tag);

            this.linearLayoutNoOfDays = view.findViewById(R.id.linear_layout_no_of_days);
            this.textViewNoDaysTag = view.findViewById(R.id.text_view_no_of_days_tag);
            this.textViewNoDays = view.findViewById(R.id.text_view_no_of_days);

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
        return "ExamSectionExamsSubItem[" + super.toString() + "]";
    }

}