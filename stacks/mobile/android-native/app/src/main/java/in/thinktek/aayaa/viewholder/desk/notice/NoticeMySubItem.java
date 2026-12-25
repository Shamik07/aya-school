package in.thinktek.aayaa.viewholder.desk.notice;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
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
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.createEditView.CreateEditViewNoticeActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class NoticeMySubItem extends NoticeMyAbstractModelItem<NoticeMySubItem.ChildViewHolder>
        implements ISectionable<NoticeMySubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = NoticeMySubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public NoticeMySubItem(String id) {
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
        return R.layout.list_item_notice_my;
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
            holder.rootLayout.setVisibility(getNoticeRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(
                    ContextCompat.getColor(holder.rootLayout.getContext(),
                            ColorProvider.ColorCardBackground()));

            holder.textViewUserName.setText(getNoticeSentBy());
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
            if (getNoticeSentToUserAccountType() != null) {
                holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                        ColorProvider.ColorPrimary(getNoticeSentToUserAccountType())));
            }

            holder.textViewDescription.setText(String.valueOf(getNoticeDescription()));
            holder.textViewDescription.setVisibility(View.VISIBLE);
            holder.textViewDescription.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewDescription.setTextColor(ContextCompat.getColor(holder.textViewDescription.getContext(),
                    ColorProvider.ColorPrimaryText()));

            if (getNoticeSentDate() != null) {
                holder.textViewDate.setText("Date - " + getNoticeSentDate() + " or "
                        + General.timeAgo(getNoticeSentDate()));
                holder.textViewDate.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDate.setTextColor(ContextCompat.getColor(holder.textViewDate.getContext(),
                        ColorProvider.ColorSecondaryText()));
            }

            if (getNoticeSentToUserHasImage() > 0) {
                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewUserPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                holder.textViewUserAbb.setVisibility(View.GONE);

                String imageLink = getNoticeImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewUserPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewUserPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewUserPic.getContext()).clear(
                            holder.circleImageViewUserPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewUserPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewUserPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(getNoticeSentToUserAccountType())));

                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewUserPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewUserPic.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setVisibility(View.VISIBLE);

                holder.textViewUserAbb.setText(getNoticeSentToUserAbb());
                holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                holder.textViewUserAbb.setTextColor(ContextCompat.getColor(holder.textViewUserAbb.getContext()
                        , R.color.ColorWhite));
                holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewUserAbb.getContext(),
                        CircleProvider.ColorDark(getNoticeSentToUserAccountType())));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(),
                        CircleProvider.ColorPrimary(getNoticeSentToUserAccountType())));
            }

            if (getNoticeHasImage() > 0) {
                holder.squareLayoutNoticeImage.setVisibility(View.VISIBLE);
                holder.imageViewNoticeImage.setVisibility(View.VISIBLE);
                String imageLinkNews = getNoticeImageLink();
                if (imageLinkNews != null) {
                    if (imageLinkNews.endsWith("gif")) {
                        Glide.with(holder.imageViewNoticeImage.getContext())
                                .load(imageLinkNews)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewNoticeImage);
                    } else {
                        Glide.with(holder.imageViewNoticeImage.getContext())
                                .asBitmap()
                                .load(imageLinkNews)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewNoticeImage);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.imageViewNoticeImage.getContext()).clear(
                            holder.imageViewNoticeImage.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.imageViewNoticeImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.imageViewNoticeImage.setContentDescription("School notice image - " + getNoticeTitle());
            } else {
                holder.squareLayoutNoticeImage.setVisibility(View.GONE);
                holder.imageViewNoticeImage.setVisibility(View.GONE);
            }

            holder.textViewNoticeType.setText("Type - " + getNoticeType());
            holder.textViewNoticeType.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNoticeType.setTextColor(ContextCompat.getColor(holder.textViewNoticeType.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewNoticeActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("notify_id", getNoticeId());
                    launchNewIntent.putExtra("activity_title", getNoticeTitle());
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getNoticeSentBy() != null && getNoticeSentBy().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewUserName, getNoticeSentBy(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getNoticeTitle() != null) {
            name = getNoticeTitle();
            Log.v(TAG, "filter called! " + getNoticeTitle().toLowerCase().trim().contains(constraint));
        }
        return (getNoticeTitle() != null && name.toLowerCase().trim().contains(constraint));
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private TextView textViewUserName, textViewNoticeType,
                textViewDate, textViewUserAbb;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewUserPic,
                relativeLayoutInnerTextViewUserAbb;
        private CircleImageView circleImageViewUserPic;
        private ImageView imageViewNoticeImage;
        private CardView rootLayout;
        private TextView textViewDescription;
        private SquareLayout squareLayoutNoticeImage;


        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.view_news_root_layout);

            this.imageViewNoticeImage = view.findViewById(R.id.image_view_notice_image);
            this.squareLayoutNoticeImage = view.findViewById(R.id.square_layout_notice_image);

            this.relativeLayoutImageMain = view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewUserPic = view.findViewById(R.id.relative_layout_image_view_user_pic);
            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_user_pic);

            this.relativeLayoutInnerTextViewUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_user_abb);
            this.textViewUserAbb = view.findViewById(R.id.text_view_user_abb);

            this.textViewUserName = view.findViewById(R.id.text_view_user_name);
            this.textViewNoticeType = view.findViewById(R.id.text_view_notice_type);

            this.textViewDate = view.findViewById(R.id.text_view_date);
            this.textViewDescription = view.findViewById(R.id.text_view_description);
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
        return "NoticeMySubItem[" + super.toString() + "]";
    }

}