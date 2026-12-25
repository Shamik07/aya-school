package in.thinktek.aayaa.viewholder.social.news;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentTransaction;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.textfield.TextInputLayout;

import java.util.List;

import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AnimationHelper;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.createEditView.social.news.CreateEditViewNewsPageActivity;
import in.thinktek.aayaa.ui.activity.list.social.NewsPagesListActivity;
import in.thinktek.aayaa.ui.fragment.SingleImageDialogFragment;

/**
 * Created by shamik on 20-07-2016.
 */

public class NewsPagesListSimpleItem extends NewsPagesListAbstractModelItem<NewsPagesListSimpleItem.ParentViewHolder>
        implements IFlexible<NewsPagesListSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = NewsPagesListSimpleItem.class.getSimpleName();

    public NewsPagesListSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public String toString() {
        return "NewsPagesListSimpleItem[" + super.toString() + "]";
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_news_page_list;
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
                if (getText() != null && getText().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewText, getText(), adapter.getFilter(String.class),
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
                    ColorProvider.ColorBackground()));

            holder.cardViewNewsPage.setBackgroundColor(ContextCompat.getColor(holder.cardViewNewsPage.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewNewsPage.setRadius(holder.cardViewNewsPage.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewNewsPage.setCardElevation(holder.cardViewNewsPage.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewNewsPage.setUseCompatPadding(false);

            if (getHasText() > 0) {
                holder.textViewText.setVisibility(View.VISIBLE);
                holder.textViewText.setText(getText());
                holder.textViewText.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewText.setTextColor(ContextCompat.getColor(holder.textViewText.getContext(),
                        ColorProvider.ColorPrimaryText()));
            } else {
                holder.textViewText.setVisibility(View.GONE);
            }

            if (getHasImage() > 0) {
                holder.squareLayoutImage.setVisibility(View.VISIBLE);
                holder.imageViewImage.setVisibility(View.VISIBLE);

                String imageLink = getImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewImage);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewImage);
                    }
                } else {
                    Glide.with(holder.imageViewImage.getContext()).clear(
                            holder.imageViewImage.getRootView());
                    holder.imageViewImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
            } else {
                holder.squareLayoutImage.setVisibility(View.GONE);
                holder.imageViewImage.setVisibility(View.GONE);
            }

            if (getIsPublished() > 0) {
                holder.linearLayoutFlag.setVisibility(View.GONE);
                holder.buttonFlag.setVisibility(View.GONE);
            } else {
                if (getIsFlagged() > 0) {
                    holder.linearLayoutFlag.setVisibility(View.VISIBLE);
                    holder.buttonFlag.setVisibility(View.VISIBLE);

                    AnimationHelper.expand(holder.linearLayoutFlag);

                    holder.buttonFlag.setEnabled(false);
                    holder.buttonFlag.setBackgroundColor(ContextCompat.getColor(holder.buttonFlag.getContext(), R.color.ColorWarning));
                    holder.buttonFlag.setText("Flagged");
                    holder.buttonFlag.setTypeface(AppConstants.mTypefaceHeading);
                    holder.buttonFlag.setTextColor(ContextCompat.getColor(holder.buttonFlag.getContext(),
                            R.color.ColorWhite));

                    SharedPreferences sharedPreferences = holder.buttonFlag.getContext().getSharedPreferences(AppConstants.PREFERENCE_FILE, 0);
                    final int settingTheme = sharedPreferences.getInt("settings_theme", 1);
                    Log.d(TAG, "settingTheme " + String.valueOf(settingTheme));

                    holder.textInputLayoutFlagReason.setCounterEnabled(true);
                    holder.textInputLayoutFlagReason.setErrorEnabled(true);
                    holder.textInputLayoutFlagReason.setCounterMaxLength(500);
                    holder.textInputLayoutFlagReason.setTypeface(mTypefaceHeading);

                    holder.editTextFlagReason.setTypeface(mTypefaceSubHeading);
                    holder.editTextFlagReason.setTextColor(ContextCompat.getColor(holder.editTextFlagReason.getContext(),
                            ColorProvider.ColorPrimaryText()));
                    if (settingTheme == 2) {
                        holder.textInputLayoutFlagReason.setHint("");
                        holder.editTextFlagReason.setHint("Reason");
                        holder.editTextFlagReason.setHintTextColor(ContextCompat.getColor(holder.editTextFlagReason.getContext(),
                                ColorProvider.ColorSecondaryText()));
                    } else {
                        holder.editTextFlagReason.setHint("");
                        holder.textInputLayoutFlagReason.setHint("Reason");
                    }

                    holder.textInputLayoutFlagReason.setEnabled(false);
                    holder.editTextFlagReason.setEnabled(false);

                    holder.editTextFlagReason.setText(getFlaggedReason());
                } else {
                    holder.linearLayoutFlag.setVisibility(View.GONE);
                    holder.buttonFlag.setVisibility(View.GONE);
                }
            }
        }

        holder.squareLayoutImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Bundle bundle = new Bundle();
                bundle.putSerializable("image", getImageLink());
                bundle.putString("name", "");
                bundle.putString("date", "");

                NewsPagesListActivity newsPagesListActivity = (NewsPagesListActivity) view.getContext();
                FragmentTransaction ft = newsPagesListActivity.getSupportFragmentManager().beginTransaction();
                SingleImageDialogFragment newFragment = SingleImageDialogFragment.newInstance();
                newFragment.setArguments(bundle);
                newFragment.show(ft, "slideshow");
            }
        });

        if (getIsPublished() > 0) {
            /*Do nothing*/
        } else {
            holder.rootLayout.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewNewsPageActivity.class);
                    launchNewIntent.putExtra("type", "view"); // int
                    launchNewIntent.putExtra("activity_title", "Edit - News page " + getText());
                    launchNewIntent.putExtra("news_page_id", getNewsPageId()); // string
                    launchNewIntent.putExtra("has_image", getHasImage());
                    launchNewIntent.putExtra("image_link", getImageLink());
                    launchNewIntent.putExtra("has_text", getHasText());
                    launchNewIntent.putExtra("text", getText());
                    launchNewIntent.putExtra("is_deleted", getIsDeleted());
                    launchNewIntent.putExtra("is_creator", getIsCreator());
                    launchNewIntent.putExtra("is_flagged", getIsFlagged());
                    launchNewIntent.putExtra("flag_text", getFlaggedReason());
                    launchNewIntent.putExtra("can_review_news", getCanReviewNews());
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        }

        setAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getText() != null) {
            name = getText();
            Log.v(TAG, "filter called! " + name.toLowerCase().trim().contains(constraint));
        }
        return (name != null && name.toLowerCase().trim().contains(constraint));
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private TextView textViewText;
        private SquareLayout squareLayoutImage;
        private ImageView imageViewImage;
        private LinearLayout rootLayout;
        public Context mContext;
        private CardView cardViewNewsPage;
        private LinearLayout linearLayoutFlag;
        private TextInputLayout textInputLayoutFlagReason;
        private EditText editTextFlagReason;
        private Button buttonFlag;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.rootLayout = view.findViewById(R.id.root_layout);

            this.cardViewNewsPage = view.findViewById(R.id.card_view_news_page);

            this.squareLayoutImage = view.findViewById(R.id.square_layout_image);
            this.imageViewImage = view.findViewById(R.id.image_view_image);

            this.textViewText = view.findViewById(R.id.text_view_text);

            this.linearLayoutFlag = view.findViewById(R.id.linear_layout_flag);
            this.textInputLayoutFlagReason = view.findViewById(R.id.text_input_layout_flag);
            this.editTextFlagReason = view.findViewById(R.id.edit_text_flag);
            this.buttonFlag = view.findViewById(R.id.button_flag);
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