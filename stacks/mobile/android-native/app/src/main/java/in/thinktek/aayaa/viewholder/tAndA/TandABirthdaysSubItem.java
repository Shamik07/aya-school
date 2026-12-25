package in.thinktek.aayaa.viewholder.tAndA;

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
import in.thinktek.aayaa.ui.activity.UserProfileViewActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class TandABirthdaysSubItem extends TandABirthdaysAbstractModelItem<TandABirthdaysSubItem.ChildViewHolder>
        implements ISectionable<TandABirthdaysSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = TandABirthdaysSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public TandABirthdaysSubItem(String id) {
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
        return R.layout.list_item_t_and_a_birthdays;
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
                if (getUserName() != null && getUserName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewUserName, getUserName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        try {
            holder.linearLayoutRootLayoutTandABirthdays.setVisibility(getTandABirthdaysRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.linearLayoutRootLayoutTandABirthdays.getVisibility() == View.VISIBLE) {
            holder.linearLayoutRootLayoutTandABirthdays.setBackgroundColor(ContextCompat.getColor(
                    holder.linearLayoutRootLayoutTandABirthdays.getContext(), ColorProvider.ColorCardBackground()));

            holder.textViewUserName.setText(getUserName());
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewUserName.setTextColor(ContextCompat.getColor(
                    holder.textViewUserName.getContext(), ColorProvider.ColorUserPrimaryText(getUserSubAccountType())));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(
                    holder.viewDivider.getContext(), ColorProvider.ColorBackground()));

            if (getUserOnline() > 0) {
                holder.imageViewUserIsOnline.setBackground(ContextCompat.getDrawable(
                        holder.imageViewUserIsOnline.getContext(), R.drawable.circle_user_available));
                holder.imageViewUserIsOnline.setImageDrawable(ContextCompat.getDrawable(
                        holder.imageViewUserIsOnline.getContext(), R.drawable.ic_cake_white_24dp));
            } else {
                holder.imageViewUserIsOnline.setBackground(ContextCompat.getDrawable(
                        holder.imageViewUserIsOnline.getContext(), R.drawable.circle_user_not_available));
                holder.imageViewUserIsOnline.setImageDrawable(ContextCompat.getDrawable(
                        holder.imageViewUserIsOnline.getContext(), R.drawable.ic_cake_white_24dp));
            }

            if (getUserHasProfilePic() > 0) {
                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewUserPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                holder.textViewUserAbb.setVisibility(View.GONE);

                String imageLink = getUserProfilePic();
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
                        ColorProvider.ColorPrimary(getUserSubAccountType())));
                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewUserPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewUserPic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setVisibility(View.VISIBLE);

                holder.textViewUserAbb.setText(getUserAbb());
                holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewUserAbb.getContext(), CircleProvider.ColorDark(getUserSubAccountType())));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(),
                        CircleProvider.ColorDark(getUserSubAccountType())));
            }

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("contact_id", getContactId());
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getUserName() != null) {
            name = getUserName();
            Log.v(TAG, "filter called! " + getUserName().toLowerCase().trim().contains(constraint));
        }
        return (getUserName() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout linearLayoutRootLayoutTandABirthdays;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewUserPic, relativeLayoutOuterTextViewUserAbb,
                relativeLayoutInnerTextViewUserAbb;
        private CircleImageView circleImageViewUserPic;
        private TextView textViewUserAbb, textViewUserName;
        private View viewDivider;
        private ImageView imageViewUserIsOnline;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.linearLayoutRootLayoutTandABirthdays = (LinearLayout) view.findViewById(R.id.root_layout_t_and_a_birthdays);

            this.relativeLayoutImageMain = (RelativeLayout) view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewUserPic = (RelativeLayout) view.findViewById(R.id.relative_layout_image_view_user_pic);
            this.circleImageViewUserPic = (CircleImageView) view.findViewById(R.id.circle_image_view_user_pic);

            this.relativeLayoutOuterTextViewUserAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_outer_text_view_user_abb);
            this.relativeLayoutInnerTextViewUserAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_user_abb);
            this.textViewUserAbb = (TextView) view.findViewById(R.id.text_view_user_abb);
            this.imageViewUserIsOnline = (ImageView) view.findViewById(R.id.image_view_user_online);

            this.textViewUserName = (TextView) view.findViewById(R.id.text_view_user_name);
            this.viewDivider = (View) view.findViewById(R.id.view_divider);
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
        return "VacanciesMessagesSubItem[" + super.toString() + "]";
    }

}