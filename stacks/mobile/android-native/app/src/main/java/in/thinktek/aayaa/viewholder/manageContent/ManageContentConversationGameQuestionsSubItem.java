package in.thinktek.aayaa.viewholder.manageContent;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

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
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.createEditView.conversation.CreateEditViewConversationGameQuestionActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageContentConversationGameQuestionsSubItem extends ManageContentConversationGameQuestionsAbstractModelItem<ManageContentConversationGameQuestionsSubItem.ChildViewHolder>
        implements ISectionable<ManageContentConversationGameQuestionsSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = ManageContentConversationGameQuestionsSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public ManageContentConversationGameQuestionsSubItem(String id) {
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
        return R.layout.list_item_manage_content_conversation_game_question;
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
        try {
            holder.cardViewRootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewRootLayout.getVisibility() == View.VISIBLE) {
            holder.cardViewRootLayout.setCardBackgroundColor(ContextCompat.getColor(
                    holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(holder.cardViewRootLayout.getContext().getResources().getDimension(
                    R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(holder.cardViewRootLayout.getContext().getResources().getDimension(
                    R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            holder.linearLayoutQuestion.setVisibility(View.VISIBLE);

            holder.textViewWord.setText(getWord());
            holder.textViewWord.setVisibility(View.VISIBLE);
            holder.textViewWord.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewWord.setTextColor(ContextCompat.getColor(holder.textViewWord.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewUsedCount.setText("Used count - " + String.valueOf(getUsedCount()));
            holder.textViewUsedCount.setVisibility(View.VISIBLE);
            holder.textViewUsedCount.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewUsedCount.setTextColor(ContextCompat.getColor(holder.textViewWord.getContext(),
                    ColorProvider.ColorPrimaryText()));

            if (getHasImage() > 0) {
                holder.linearLayoutQuestion.setWeightSum(10);
                holder.squareLayoutPic.setVisibility(View.VISIBLE);
                holder.imageViewPic.setVisibility(View.VISIBLE);

                String imageLink = getImageLink();
                Log.d("JSON", "imageLink Post " + imageLink);

                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewPic);
                    }
                } else {
                    Glide.with(holder.imageViewPic.getContext()).clear(
                            holder.imageViewPic.getRootView());
                    holder.imageViewPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }
            } else {
                holder.linearLayoutQuestion.setWeightSum(6);
                holder.squareLayoutPic.setVisibility(View.GONE);
            }

        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getWord() != null && getWord().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewWord, getWord(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewConversationGameQuestionActivity.class);
                launchNewIntent.putExtra("type", "edit");
                launchNewIntent.putExtra("activity_title", getWord());
                launchNewIntent.putExtra("word_type", getWordCategory());
                launchNewIntent.putExtra("word", getWord());
                launchNewIntent.putExtra("has_image", getHasImage());
                launchNewIntent.putExtra("image_link", getImageLink());
                launchNewIntent.putExtra("conversation_question_id", getConversationQuestionId());
                launchNewIntent.putExtra("is_deleted", getIsDeleted());
                view.getContext().startActivity(launchNewIntent);
                //((Activity)view.getContext()).finish();
            }
        });

        setAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getWord() != null) {
            name = getWord();
            Log.v(TAG, "filter called! " + getWord().toLowerCase().trim().contains(constraint));
        }
        return (getWord() != null && name.toLowerCase().trim().contains(constraint));
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private CardView cardViewRootLayout;

        private LinearLayout linearLayoutQuestion;
        private SquareLayout squareLayoutPic;
        private ImageView imageViewPic;
        private TextView textViewWord;
        private TextView textViewUsedCount;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.linearLayoutQuestion = view.findViewById(R.id.linear_layout_question);
            this.squareLayoutPic = view.findViewById(R.id.square_layout_pic);
            this.imageViewPic = view.findViewById(R.id.image_view_pic);
            this.textViewWord = view.findViewById(R.id.text_view_word);
            this.textViewUsedCount = view.findViewById(R.id.text_view_used_count);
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
        return "ManageSchoolsGuestSchoolEnquirySubItem[" + super.toString() + "]";
    }

}