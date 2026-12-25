package in.thinktek.aayaa.viewholder.desk;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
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
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.createEditView.CreateEditViewNoticeActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class NotifySubItem extends NotifyAbstractModelItem<NotifySubItem.ChildViewHolder>
        implements ISectionable<NotifySubItem.ChildViewHolder, IHeader>,  IFilterable<String> {

    public static final String TAG = NotifySubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public NotifySubItem(String id) {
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
        return R.layout.list_item_notify;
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
                holder.cardViewNotify.setVisibility(getRootLayout());
            } catch (Exception e) {
                Log.d(TAG, "Unable to set UI");
            }

            if (holder.cardViewNotify.getVisibility() == View.VISIBLE) {
                holder.cardViewNotify.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewNotify.getContext(),
                        ColorProvider.ColorCardBackground()));
                holder.cardViewNotify.setRadius(holder.cardViewNotify.getContext().getResources().getDimension(R.dimen.card_elevation));
                holder.cardViewNotify.setCardElevation(holder.cardViewNotify.getContext().getResources().getDimension(R.dimen.card_radius));
                holder.cardViewNotify.setUseCompatPadding(false);

                holder.linearLayoutMainContent.setVisibility(View.VISIBLE);

                holder.textViewTitleNotify.setText(getNotifyTitle());
                holder.textViewTitleNotify.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTitleNotify.setTextColor(ContextCompat.getColor(holder.textViewTitleNotify.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                if (String.valueOf(getNotifyType()).equalsIgnoreCase("individual")) {
                    holder.textViewTitleNotify.setTextColor(ContextCompat.getColor(holder.textViewTitleNotify.getContext(),
                            ColorProvider.ColorPrimary(getNotifySentToUserAccountType())));
                } else if (String.valueOf(getNotifyType()).equalsIgnoreCase("teachers")) {
                    holder.textViewTitleNotify.setTextColor(ContextCompat.getColor(holder.textViewTitleNotify.getContext(),
                            ColorProvider.ColorPrimary("teacher")));
                } else if (String.valueOf(getNotifyType()).equalsIgnoreCase("staff")) {
                    holder.textViewTitleNotify.setTextColor(ContextCompat.getColor(holder.textViewTitleNotify.getContext(),
                            ColorProvider.ColorPrimary("staff")));
                } else if (String.valueOf(getNotifyType()).equalsIgnoreCase("guardians")) {
                    holder.textViewTitleNotify.setTextColor(ContextCompat.getColor(holder.textViewTitleNotify.getContext(),
                            ColorProvider.ColorPrimary("guardian")));
                } else if (String.valueOf(getNotifyType()).equalsIgnoreCase("students")) {
                    holder.textViewTitleNotify.setTextColor(ContextCompat.getColor(holder.textViewTitleNotify.getContext(),
                            ColorProvider.ColorPrimary("student")));
                } else if (String.valueOf(getNotifyType()).equalsIgnoreCase("ex_students")) {
                    holder.textViewTitleNotify.setTextColor(ContextCompat.getColor(holder.textViewTitleNotify.getContext(),
                            ColorProvider.ColorPrimary("exstudent")));
                } else {
                    holder.textViewTitleNotify.setTextColor(ContextCompat.getColor(holder.textViewTitleNotify.getContext(),
                            ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                }

                if (getNotifyHasImage() > 0) {
                    holder.squareLayoutPicNotify.setVisibility(View.VISIBLE);
                    holder.imageViewPicNotify.setVisibility(View.VISIBLE);

                    String imageLink = getNotifyImageLink();
                    if (imageLink != null) {
                        if (imageLink.endsWith("gif")) {
                            Glide.with(holder.itemView.getContext())
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.imageViewPicNotify);
                        } else {
                            Glide.with(holder.itemView.getContext())
                                    .asBitmap()
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.imageViewPicNotify);
                        }
                    } else {
                        // make sure Glide doesn't load anything into this view until told otherwise
                        Glide.with(holder.imageViewPicNotify.getContext()).clear(
                                holder.imageViewPicNotify.getRootView());
                        // remove the placeholder (optional); read comments below
                        holder.imageViewPicNotify.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }

                } else {
                    holder.squareLayoutPicNotify.setVisibility(View.GONE);
                    holder.imageViewPicNotify.setVisibility(View.GONE);
                }

                if (getNotifySentToUserHasImage() > 0) {
                    holder.relativeLayoutCircleImageViewUserNotify.setVisibility(View.VISIBLE);
                    holder.circleImageViewUserPicNotify.setVisibility(View.VISIBLE);

                    holder.relativeLayoutOuterTextViewAbbUserNotify.setVisibility(View.GONE);
                    holder.relativeLayoutInnerTextViewAbbUserNotify.setVisibility(View.GONE);
                    holder.textViewUserAbbNotify.setVisibility(View.GONE);

                    String imageLink = getNotifySentToUserImageLink();
                    if (imageLink != null) {
                        if (imageLink.endsWith("gif")) {
                            Glide.with(holder.itemView.getContext())
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewUserPicNotify);
                        } else {
                            Glide.with(holder.itemView.getContext())
                                    .asBitmap()
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewUserPicNotify);
                        }
                    } else {
                        // make sure Glide doesn't load anything into this view until told otherwise
                        Glide.with(holder.circleImageViewUserPicNotify.getContext()).clear(
                                holder.circleImageViewUserPicNotify.getRootView());
                        // remove the placeholder (optional); read comments below
                        holder.circleImageViewUserPicNotify.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }

                    if (String.valueOf(getNotifyType()).equalsIgnoreCase("individual")) {
                        holder.circleImageViewUserPicNotify.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                                ColorProvider.ColorPrimary(getNotifySentToUserAccountType())));
                    } else if (String.valueOf(getNotifyType()).equalsIgnoreCase("teachers")) {
                        holder.circleImageViewUserPicNotify.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                                ColorProvider.ColorPrimary("teacher")));
                    } else if (String.valueOf(getNotifyType()).equalsIgnoreCase("staff")) {
                        holder.circleImageViewUserPicNotify.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                                ColorProvider.ColorPrimary("staff")));
                    } else if (String.valueOf(getNotifyType()).equalsIgnoreCase("guardians")) {
                        holder.circleImageViewUserPicNotify.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                                ColorProvider.ColorPrimary("guardian")));
                    } else if (String.valueOf(getNotifyType()).equalsIgnoreCase("students")) {
                        holder.circleImageViewUserPicNotify.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                                ColorProvider.ColorPrimary("student")));
                    } else if (String.valueOf(getNotifyType()).equalsIgnoreCase("ex_students")) {
                        holder.circleImageViewUserPicNotify.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                                ColorProvider.ColorPrimary("exstudent")));
                    } else {
                        holder.circleImageViewUserPicNotify.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                                ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    }

                    holder.circleImageViewUserPicNotify.setBorderWidth(CIRCLE_STROKE_MEDIUM);

                } else {
                    holder.relativeLayoutCircleImageViewUserNotify.setVisibility(View.GONE);
                    holder.circleImageViewUserPicNotify.setVisibility(View.GONE);

                    holder.relativeLayoutOuterTextViewAbbUserNotify.setVisibility(View.VISIBLE);
                    holder.relativeLayoutInnerTextViewAbbUserNotify.setVisibility(View.VISIBLE);
                    holder.textViewUserAbbNotify.setVisibility(View.VISIBLE);

                    holder.textViewUserAbbNotify.setText(getNotifySentToUserAbb());
                    holder.textViewUserAbbNotify.setTypeface(AppConstants.mTypefaceHeading);

                    if (String.valueOf(getNotifyType()).equalsIgnoreCase("individual")) {
                        holder.relativeLayoutInnerTextViewAbbUserNotify.setBackground(ContextCompat.getDrawable(
                                holder.itemView.getContext(), CircleProvider.ColorDark(getNotifySentToUserAccountType())));
                        holder.textViewUserAbbNotify.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                                ColorProvider.ColorPrimary(getNotifySentToUserAccountType())));
                    } else if (String.valueOf(getNotifyType()).equalsIgnoreCase("teachers")) {
                        holder.relativeLayoutInnerTextViewAbbUserNotify.setBackground(ContextCompat.getDrawable(
                                holder.itemView.getContext(), CircleProvider.ColorDark(getNotifySentToUserAccountType())));
                        holder.textViewUserAbbNotify.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                                ColorProvider.ColorPrimary(getNotifySentToUserAccountType())));
                    } else if (String.valueOf(getNotifyType()).equalsIgnoreCase("staff")) {
                        holder.relativeLayoutInnerTextViewAbbUserNotify.setBackground(ContextCompat.getDrawable(
                                holder.itemView.getContext(), CircleProvider.ColorDark(getNotifySentToUserAccountType())));
                        holder.textViewUserAbbNotify.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                                ColorProvider.ColorPrimary(getNotifySentToUserAccountType())));
                    } else if (String.valueOf(getNotifyType()).equalsIgnoreCase("guardians")) {
                        holder.relativeLayoutInnerTextViewAbbUserNotify.setBackground(ContextCompat.getDrawable(
                                holder.itemView.getContext(), CircleProvider.ColorDark(getNotifySentToUserAccountType())));
                        holder.textViewUserAbbNotify.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                                ColorProvider.ColorPrimary(getNotifySentToUserAccountType())));
                    } else if (String.valueOf(getNotifyType()).equalsIgnoreCase("students")) {
                        holder.relativeLayoutInnerTextViewAbbUserNotify.setBackground(ContextCompat.getDrawable(
                                holder.itemView.getContext(), CircleProvider.ColorDark(getNotifySentToUserAccountType())));
                        holder.textViewUserAbbNotify.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                                ColorProvider.ColorPrimary(getNotifySentToUserAccountType())));
                    } else if (String.valueOf(getNotifyType()).equalsIgnoreCase("ex_students")) {
                        holder.relativeLayoutInnerTextViewAbbUserNotify.setBackground(ContextCompat.getDrawable(
                                holder.itemView.getContext(), CircleProvider.ColorDark(getNotifySentToUserAccountType())));
                        holder.textViewUserAbbNotify.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                                ColorProvider.ColorPrimary(getNotifySentToUserAccountType())));
                    } else {
                        holder.relativeLayoutInnerTextViewAbbUserNotify.setBackground(ContextCompat.getDrawable(
                                holder.itemView.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                        holder.textViewUserAbbNotify.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                                CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    }

                }

                holder.textViewSentToNotify.setText(getNotifySentTo());
                holder.textViewSentToNotify.setTypeface(AppConstants.mTypefaceSubHeading);

                holder.textViewSentDateNotify.setText("Date - " + getNotifySentDate());
                holder.textViewSentDateNotify.setTypeface(AppConstants.mTypefaceSubHeading);

                holder.textViewDescriptionNotify.setText(getNotifyDescription());
                holder.textViewDescriptionNotify.setTypeface(AppConstants.mTypefaceSubHeading);

                holder.textViewDateCreatedNotify.setText(getDateCreated());
                holder.textViewDateCreatedNotify.setTypeface(AppConstants.mTypefaceSubHeading);

                if (USER_ACCOUNT_TYPE.equalsIgnoreCase("SchoolAdmin")) {
                    if (getNotifySent() > 0) {
                        holder.itemView.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewNoticeActivity.class);
                                launchNewIntent.putExtra("type", "view");
                                launchNewIntent.putExtra("activity_title", getNotifyTitle());
                                launchNewIntent.putExtra("notify_id", getNotifyId());
                                view.getContext().startActivity(launchNewIntent);
                            }
                        });
                    } else {
                        holder.itemView.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewNoticeActivity.class);
                                launchNewIntent.putExtra("type", "edit");
                                launchNewIntent.putExtra("activity_title", getNotifyTitle());
                                launchNewIntent.putExtra("notify_id", getNotifyId());
                                view.getContext().startActivity(launchNewIntent);
                            }
                        });
                    }
                } else {
                    if (USER_ACCOUNT_TYPE.equalsIgnoreCase("Teacher")) {
                        if (getNotifyType().equalsIgnoreCase("class_teacher") || getNotifyType().equalsIgnoreCase("subject_teacher")) {
                            if (getNotifySent() > 0) {
                                holder.itemView.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewNoticeActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("activity_title", getNotifyTitle());
                                        launchNewIntent.putExtra("notify_id", getNotifyId());
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.itemView.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewNoticeActivity.class);
                                        launchNewIntent.putExtra("type", "edit");
                                        launchNewIntent.putExtra("activity_title", getNotifyTitle());
                                        launchNewIntent.putExtra("notify_id", getNotifyId());
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        } else {
                            holder.itemView.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewNoticeActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("activity_title", getNotifyTitle());
                                    launchNewIntent.putExtra("notify_id", getNotifyId());
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });
                        }
                    } else {
                        holder.itemView.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewNoticeActivity.class);
                                launchNewIntent.putExtra("type", "view");
                                launchNewIntent.putExtra("activity_title", getNotifyTitle());
                                launchNewIntent.putExtra("notify_id", getNotifyId());
                                view.getContext().startActivity(launchNewIntent);
                            }
                        });
                    }
                }

            }
            
        setNotifyAdapterPosition(holder.getAdapterPosition());
            
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if(filter != null){
                if(getNotifyTitle() != null && getNotifyTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewTitleNotify, getNotifyTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getNotifyTitle() != null) {
            name = getNotifyTitle();
            Log.v(TAG, "filter called! " + getNotifyTitle().toLowerCase().trim().contains(constraint));
        }
        return (getNotifyTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private TextView textViewUserAbbNotify, textViewTitleNotify, textViewSentToNotify, textViewSentDateNotify;
        private TextView textViewDescriptionNotify, textViewDateCreatedNotify;
        private LinearLayout linearLayoutMainContent;
        private CircleImageView circleImageViewUserPicNotify;
        private ImageView imageViewPicNotify;
        private RelativeLayout relativeLayoutCircleImageViewUserNotify, relativeLayoutOuterTextViewAbbUserNotify,
                relativeLayoutInnerTextViewAbbUserNotify;
        public Context mContext;
        private CardView cardViewNotify;
        private SquareLayout squareLayoutPicNotify;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();

            this.cardViewNotify = view.findViewById(R.id.root_layout_notify);

            this.linearLayoutMainContent = view.findViewById(R.id.linear_layout_main_content);

            this.squareLayoutPicNotify = view.findViewById(R.id.square_layout_pic_notify);
            this.imageViewPicNotify = view.findViewById(R.id.image_view_pic_notify);

            this.relativeLayoutCircleImageViewUserNotify = view.findViewById(R.id.relative_layout_circle_image_view_user_notify);
            this.circleImageViewUserPicNotify = view.findViewById(R.id.circle_image_view_user_pic_notify);

            this.relativeLayoutOuterTextViewAbbUserNotify = view.findViewById(R.id.relative_layout_outer_text_view_user_abb_notify);
            this.relativeLayoutInnerTextViewAbbUserNotify = view.findViewById(R.id.relative_layout_inner_text_view_user_abb_notify);
            this.textViewUserAbbNotify = view.findViewById(R.id.text_view_user_abb_notify);

            this.textViewTitleNotify = view.findViewById(R.id.text_view_title_notify);
            this.textViewSentToNotify = view.findViewById(R.id.text_view_sent_to_notify);
            this.textViewSentDateNotify = view.findViewById(R.id.text_view_date_sent_notify);
            this.textViewDescriptionNotify = view.findViewById(R.id.text_view_description_notify);
            this.textViewDateCreatedNotify = view.findViewById(R.id.text_view_date_created_notify);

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
        return "NotifySubItem[" + super.toString() + "]";
    }

}