package in.thinktek.aayaa.viewholder.social.discuss;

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
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.list.social.discuss.DiscussListActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class DiscussCategorySubItem extends DiscussCategoryAbstractModelItem<DiscussCategorySubItem.ChildViewHolder>
        implements ISectionable<DiscussCategorySubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = DiscussCategorySubItem.class.getSimpleName();

    private IHeader header;

    public DiscussCategorySubItem(String id) {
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
        return R.layout.list_item_discuss_main;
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
                if (getDiscussCategoryTitle() != null && getDiscussCategoryTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewDiscussCategoryTitle, getDiscussCategoryTitle(), adapter.getFilter(String.class),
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

            holder.textViewDiscussCategoryTitle.setText(getDiscussCategoryTitle());
            holder.textViewDiscussCategoryTitle.setTextColor(ContextCompat.getColor(holder.itemView.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            holder.textViewDiscussCategoryTitle.setTypeface(AppConstants.mTypefaceHeading);

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(), ColorProvider.ColorBackground()));

            if (getDiscussCategoryHasImage() > 0) {
                holder.relativeLayoutImageViewDiscussCategory.setVisibility(View.VISIBLE);

                holder.relativeLayoutTextViewDiscussCategory.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewDiscussCategory.setVisibility(View.GONE);

                String imageLink = getDiscussCategoryImageLink();
                Log.d(TAG, "imageLink Pre " + imageLink);
                if (imageLink == null) {
                    imageLink = "http:\\/\\/scontent-a-fra.cdninstagram.com\\/hphotos-xpf1\\/t51.2885-15\\/s306x306\\/e15\\/10665483_429615813855717_1490926670_n.jpg";
                }
                imageLink = getDiscussCategoryImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewDiscussCategoryPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewDiscussCategoryPic);
                    }
                } else {
                    Glide.with(holder.circleImageViewDiscussCategoryPic.getContext()).clear(
                            holder.circleImageViewDiscussCategoryPic.getRootView());
                    holder.circleImageViewDiscussCategoryPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
                holder.circleImageViewDiscussCategoryPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewDiscussCategoryPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.relativeLayoutImageViewDiscussCategory.setVisibility(View.GONE);

                holder.relativeLayoutTextViewDiscussCategory.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewDiscussCategory.setVisibility(View.VISIBLE);

                holder.textViewDiscussCategory.setText(getDiscussCategoryAbb());
                holder.textViewDiscussCategory.setTypeface(mTypefaceHeading);

                holder.relativeLayoutInnerTextViewDiscussCategory.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewDiscussCategory.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                        CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), DiscussListActivity.class);
                if (getDiscussCategoryHeaderTitle().toLowerCase().equals("categories")) {
                    launchNewIntent.putExtra("can_create", 1);
                } else {
                    launchNewIntent.putExtra("can_create", 0);
                }

                launchNewIntent.putExtra("activity_title", getDiscussCategoryTitle());
                launchNewIntent.putExtra("type", getDiscussCategoryType());
                launchNewIntent.putExtra("select_id", getDiscussCategoryId());

                view.getContext().startActivity(launchNewIntent);

            }
        });
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getDiscussCategoryTitle() != null) {
            name = getDiscussCategoryTitle();
            Log.v(TAG, "filter called! " + getDiscussCategoryTitle().toLowerCase().trim().contains(constraint));
        }
        return (getDiscussCategoryTitle() != null && name.toLowerCase().trim().contains(constraint));
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private TextView textViewDiscussCategory, textViewDiscussCategoryTitle;
        private CircleImageView circleImageViewDiscussCategoryPic;
        private RelativeLayout relativeLayoutImageViewDiscussCategory, relativeLayoutTextViewDiscussCategory,
                relativeLayoutInnerTextViewDiscussCategory;
        private LinearLayout rootLayout;
        private View viewDivider;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);
            this.rootLayout = view.findViewById(R.id.root_layout);

            this.relativeLayoutImageViewDiscussCategory = view.findViewById(R.id.relative_layout_image_view_discuss_category);
            this.circleImageViewDiscussCategoryPic = view.findViewById(R.id.image_view_discuss_category_pic);

            this.relativeLayoutTextViewDiscussCategory = view.findViewById(R.id.relative_layout_text_view_discuss_category);
            this.relativeLayoutInnerTextViewDiscussCategory = view.findViewById(R.id.relative_layout_inner_text_view_discuss_category);
            this.textViewDiscussCategory = view.findViewById(R.id.text_view_discuss_category);

            this.textViewDiscussCategoryTitle = view.findViewById(R.id.text_view_discuss_category_title);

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
        return "DiscussCategorySubItem[" + super.toString() + "]";
    }

}