package in.thinktek.aayaa.viewholder.appStructure;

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
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.createEditView.appStructure.CreateEditAppStructureStreamActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class AppStructureStreamsSimpleItem extends AppStructureStreamsAbstractModelItem<AppStructureStreamsSimpleItem.ParentViewHolder>
        implements IFlexible<AppStructureStreamsSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = AppStructureStreamsSimpleItem.class.getSimpleName();

    public AppStructureStreamsSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_app_structure_stream;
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
            holder.rootLayout.setVisibility(getAppStructureStreamsRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.rootLayout.getContext(), ColorProvider.ColorCardBackground()));

            holder.relativeLayoutImageMain.setVisibility(View.VISIBLE);

            holder.textViewStreamTitle.setText(getAppStructureStreamTitle());
            holder.textViewStreamTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewStreamTitle.setTextColor(ContextCompat.getColor(
                    holder.textViewStreamTitle.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(
                    holder.viewDivider.getContext(), ColorProvider.ColorBackground()));

            holder.textViewStreamCreatedBy.setText("Created by - " + getAppStructureStreamCreatedByUserName());
            holder.textViewStreamCreatedBy.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewStreamCreatedBy.setTextColor(ContextCompat.getColor(
                    holder.textViewStreamCreatedBy.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewNumberOfSchools.setText(String.valueOf(getAppStructureStreamsNumberOfSchools()));
            holder.textViewNumberOfSchools.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfSchools.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfSchools.getContext(),
                    R.color.ColorWhite));
            holder.textViewNumberOfSchools.setBackground(ContextCompat.getDrawable(
                    holder.textViewNumberOfSchools.getContext(), R.drawable.rounded_background));

            if (getAppStructureStreamHasImage() > 0) {
                holder.circleImageViewStreamPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewStreamPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewStreamAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewStreamAbb.setVisibility(View.GONE);
                holder.textViewStreamAbb.setVisibility(View.GONE);

                String imageLink = getAppStructureStreamImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewStreamPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewStreamPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewStreamPic.getContext()).clear(
                            holder.circleImageViewStreamPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewStreamPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewStreamPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewStreamPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewStreamPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewStreamPic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewStreamAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewStreamAbb.setVisibility(View.VISIBLE);
                holder.textViewStreamAbb.setVisibility(View.VISIBLE);

                holder.textViewStreamAbb.setText(getAppStructureStreamAbb());
                holder.textViewStreamAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewStreamAbb.setBackground(
                        ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewStreamAbb.getContext(),
                                CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewStreamAbb.setBackground(ContextCompat.getDrawable(
                        holder.textViewStreamAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditAppStructureStreamActivity.class);
                launchNewIntent.putExtra("type", "edit");
                launchNewIntent.putExtra("activity_title", getAppStructureStreamTitle());
                launchNewIntent.putExtra("stream_id", getAppStructureStreamsId());
                view.getContext().startActivity(launchNewIntent);
                //((Activity)view.getContext()).finish();
            }
        });

        // this will be highlighted
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getAppStructureStreamTitle() != null && getAppStructureStreamTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewStreamTitle, getAppStructureStreamTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setAppStructureStreamsAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getAppStructureStreamTitle() != null) {
            name = getAppStructureStreamTitle();
            Log.v(TAG, "filter called! " + getAppStructureStreamTitle().toLowerCase().trim().contains(constraint));
        }
        return (getAppStructureStreamTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private LinearLayout rootLayout;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewStreamPic, relativeLayoutOuterTextViewStreamAbb,
                relativeLayoutInnerTextViewStreamAbb;
        private CircleImageView circleImageViewStreamPic;
        private TextView textViewStreamAbb, textViewStreamTitle, textViewStreamCreatedBy, textViewNumberOfSchools;
        private View viewDivider;


        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = (LinearLayout) view.findViewById(R.id.root_layout_app_structure_streams);

            this.relativeLayoutImageMain = (RelativeLayout) view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewStreamPic = (RelativeLayout) view.findViewById(R.id.relative_layout_image_view_stream_pic);
            this.circleImageViewStreamPic = (CircleImageView) view.findViewById(R.id.circle_image_view_stream_pic);

            this.relativeLayoutOuterTextViewStreamAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_outer_text_view_stream_abb);
            this.relativeLayoutInnerTextViewStreamAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_stream_abb);
            this.textViewStreamAbb = (TextView) view.findViewById(R.id.text_view_stream_abb);

            this.textViewStreamTitle = (TextView) view.findViewById(R.id.text_view_stream_title);
            this.textViewStreamCreatedBy = (TextView) view.findViewById(R.id.text_view_created_by);
            this.textViewNumberOfSchools = (TextView) view.findViewById(R.id.text_view_number_of_schools);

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
        return "AppStructureStreamsListSimpleItem[" + super.toString() + "]";
    }

}