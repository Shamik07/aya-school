package in.thinktek.aayaa.viewholder.lessonPlan;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentTransaction;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.createEditView.lessonPlan.CreateEditViewLessonPlanPageActivity;
import in.thinktek.aayaa.ui.activity.list.lessonPlanReview.LessonPlanPagesListActivity;
import in.thinktek.aayaa.ui.fragment.SingleImageDialogFragment;

/**
 * Created by shamik on 20-07-2016.
 */

public class LessonPlanPagesListSimpleItem extends LessonPlanPagesListAbstractModelItem<LessonPlanPagesListSimpleItem.ParentViewHolder>
        implements IFlexible<LessonPlanPagesListSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = LessonPlanPagesListSimpleItem.class.getSimpleName();

    public LessonPlanPagesListSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public String toString() {
        return "KidsFriendsTeachersSimpleItem[" + super.toString() + "]";
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_lesson_plan_page_list;
    }

    @Override
    public ParentViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ParentViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ParentViewHolder holder,
                               int position, List<Object> payloads) {
        try {
            holder.cardViewRootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewRootLayout.getVisibility() == View.VISIBLE) {
            holder.cardViewRootLayout.setCardBackgroundColor(ContextCompat.getColor(
                    holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(
                    holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(
                    holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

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
        }

        holder.imageViewImage.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Bundle bundle = new Bundle();
                bundle.putSerializable("image", getImageLink());
                bundle.putString("name", "");
                bundle.putString("date", "");

                LessonPlanPagesListActivity lessonPlanPagesListActivity = (LessonPlanPagesListActivity) view.getContext();
                FragmentTransaction ft = lessonPlanPagesListActivity.getSupportFragmentManager().beginTransaction();
                SingleImageDialogFragment newFragment = SingleImageDialogFragment.newInstance();
                newFragment.setArguments(bundle);
                newFragment.show(ft, "slideshow");
            }
        });

        if(getIsCreator() > 0){
            holder.fabEdit.show();
        }else{
            holder.fabEdit.hide();
        }

        holder.fabEdit.setBackgroundColor(ContextCompat.getColor(holder.fabEdit.getContext(), ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
        holder.fabEdit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewLessonPlanPageActivity.class);
                launchNewIntent.putExtra("type", "view"); // int
                launchNewIntent.putExtra("lesson_plan_page_id", getLessonPlanPageId()); // string
                launchNewIntent.putExtra("has_image", getHasImage());
                launchNewIntent.putExtra("image_link", getImageLink());
                launchNewIntent.putExtra("has_text", getHasText());
                launchNewIntent.putExtra("text", getText());
                launchNewIntent.putExtra("is_deleted", getIsDeleted());
                launchNewIntent.putExtra("is_creator", getIsCreator());
                view.getContext().startActivity(launchNewIntent);
            }
        });


        /*holder.cardViewRootLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

            }
        });*/

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getText() != null && getText().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewText, getText(),
                            adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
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
        public Context mContext;
        private CardView cardViewRootLayout;
        private FloatingActionButton fabEdit;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();

            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.squareLayoutImage = view.findViewById(R.id.square_layout_image);
            this.imageViewImage = view.findViewById(R.id.image_view_image);

            this.textViewText = view.findViewById(R.id.text_view_text);

            this.fabEdit = view.findViewById(R.id.fab_edit);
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