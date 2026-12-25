package in.thinktek.aayaa.viewholder.select;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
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
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;

/**
 * Created by shamik on 20-07-2016.
 */

public class SelectIndividualSimpleItem extends SelectIndividualAbstractModelItem<SelectIndividualSimpleItem.ParentViewHolder>
        implements IFlexible<SelectIndividualSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = SelectIndividualSimpleItem.class.getSimpleName();

    public SelectIndividualSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_select_individual;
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
                if (getSelectIndividualName() != null && getSelectIndividualName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewSelectIndividualName, getSelectIndividualName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        try {
            holder.linearLayoutSelectIndividualRootLayout.setVisibility(getSelectIndividualRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        holder.textViewSelectIndividualName.setText(getSelectIndividualName());
        holder.textViewSelectIndividualName.setTypeface(AppConstants.mTypefaceHeading);
        holder.textViewSelectIndividualName.setTextColor(ContextCompat.getColor(
                holder.textViewSelectIndividualName.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

        holder.textViewSelectIndividualAccountType.setText(getSelectIndividualAccountType());
        holder.textViewSelectIndividualAccountType.setTypeface(AppConstants.mTypefaceSubHeading);

        if (getSelectIndividualHasImage() > 0) {
            holder.circleImageViewSelectIndividualUserPic.setVisibility(View.VISIBLE);
            holder.relativeLayoutCircleImageViewSelectIndividual.setVisibility(View.VISIBLE);

            holder.relativeLayoutOuterTextViewStudentsAbb.setVisibility(View.GONE);
            holder.relativeLayoutInnerTextViewStudentsAbb.setVisibility(View.GONE);
            holder.textViewSelectIndividualAbb.setVisibility(View.GONE);

            String imageLink = getSelectIndividualImageLink();
            if (imageLink != null) {
                if (imageLink.endsWith("gif")) {
                    Glide.with(holder.itemView.getContext())
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.circleImageViewSelectIndividualUserPic);
                } else {
                    Glide.with(holder.itemView.getContext())
                            .asBitmap()
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.circleImageViewSelectIndividualUserPic);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(holder.circleImageViewSelectIndividualUserPic.getContext()).clear(
                        holder.circleImageViewSelectIndividualUserPic.getRootView());
                // remove the placeholder (optional); read comments below
                holder.circleImageViewSelectIndividualUserPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }

            holder.circleImageViewSelectIndividualUserPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
            holder.circleImageViewSelectIndividualUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
        } else {
            holder.circleImageViewSelectIndividualUserPic.setVisibility(View.GONE);
            holder.relativeLayoutCircleImageViewSelectIndividual.setVisibility(View.GONE);

            holder.relativeLayoutOuterTextViewStudentsAbb.setVisibility(View.VISIBLE);
            holder.relativeLayoutInnerTextViewStudentsAbb.setVisibility(View.VISIBLE);
            holder.textViewSelectIndividualAbb.setVisibility(View.VISIBLE);

            holder.textViewSelectIndividualAbb.setText(getSelectIndividualAbb());
            holder.textViewSelectIndividualAbb.setTypeface(mTypefaceHeading);
            holder.relativeLayoutInnerTextViewStudentsAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewStudentsAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            holder.textViewSelectIndividualAbb.setBackground(ContextCompat.getDrawable(holder.textViewSelectIndividualAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
        }


        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
            }
        });

        setSelectIndividualAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getSelectIndividualName() != null) {
            name = getSelectIndividualName();
            Log.v(TAG, "filter called! " + name.toLowerCase().trim().contains(constraint));
        }
        return (getSelectIndividualName() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private TextView textViewSelectIndividualName, textViewSelectIndividualAccountType, textViewSelectIndividualAbb;
        private CircleImageView circleImageViewSelectIndividualUserPic;
        private RelativeLayout relativeLayoutCircleImageViewSelectIndividual, relativeLayoutOuterTextViewStudentsAbb, relativeLayoutInnerTextViewStudentsAbb;
        private LinearLayout linearLayoutSelectIndividualRootLayout;
        public Context mContext;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.linearLayoutSelectIndividualRootLayout = (LinearLayout) view.findViewById(R.id.root_layout_select_individual);

            this.circleImageViewSelectIndividualUserPic = (CircleImageView) view.findViewById(R.id.circle_image_view_individual_pic);
            this.relativeLayoutCircleImageViewSelectIndividual = (RelativeLayout) view.findViewById(R.id.relative_layout_circle_image_view_individual_pic);

            this.relativeLayoutOuterTextViewStudentsAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_text_view_individual_abb);
            this.relativeLayoutInnerTextViewStudentsAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_individual_abb);
            this.textViewSelectIndividualAbb = (TextView) view.findViewById(R.id.text_view_individual_abb);

            this.textViewSelectIndividualName = (TextView) view.findViewById(R.id.text_view_individual_name);
            this.textViewSelectIndividualAccountType = (TextView) view.findViewById(R.id.text_view_individual_account_type);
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
        return "SelectIndividualSimpleItem[" + super.toString() + "]";
    }

}