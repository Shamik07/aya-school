package in.thinktek.aayaa.viewholder.manageContent;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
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
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.YoutubeVideoActivity;
import in.thinktek.aayaa.ui.activity.createEditView.manageContent.CreateEditViewManageContentVideosActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageContentVideosSimpleItem extends ManageContentVideosAbstractModelItem<ManageContentVideosSimpleItem.ParentViewHolder>
        implements IFlexible<ManageContentVideosSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = ManageContentVideosSimpleItem.class.getSimpleName();

    public ManageContentVideosSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_manage_content_library_videos;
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
            holder.cardViewRootLayout.setVisibility(getManageContentVideosRootLayout());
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

            holder.textViewManageContentVideosTitle.setText(getManageContentVideoTitle());
            holder.textViewManageContentVideosTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewManageContentVideosTitle.setTextColor(ContextCompat.getColor(
                    holder.textViewManageContentVideosTitle.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewManageContentVideosAuthor.setText(getManageContentVideoAuthor());
            holder.textViewManageContentVideosAuthor.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewManageContentVideosAuthor.setTextColor(ContextCompat.getColor(
                    holder.textViewManageContentVideosAuthor.getContext(), ColorProvider.ColorPrimaryText()));

            holder.textViewManageContentVideosDuration.setText(getManageContentVideoDuration());
            holder.textViewManageContentVideosDuration.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewManageContentVideosDuration.setTextColor(ContextCompat.getColor(
                    holder.textViewManageContentVideosDuration.getContext(), ColorProvider.ColorPrimaryText()));

            holder.textViewManageContentVideosDescription.setText(getManageContentVideoDescription());
            holder.textViewManageContentVideosDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewManageContentVideosDescription.setTextColor(ContextCompat.getColor(
                    holder.textViewManageContentVideosDescription.getContext(), ColorProvider.ColorPrimaryText()));

            holder.textViewSchoolName.setText("Sch - " + getManageContentVideoSchoolTitle());
            holder.textViewSchoolName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSchoolName.setTextColor(ContextCompat.getColor(
                    holder.textViewSchoolName.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewSubject.setText("Sub - " + getManageContentVideoSubjectTitle());
            holder.textViewSubject.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSubject.setTextColor(ContextCompat.getColor(
                    holder.textViewSubject.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewUserClicks.setText("Clk - " + String.valueOf(getManageContentVideoClickCount()));
            holder.textViewUserClicks.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewUserClicks.setTextColor(ContextCompat.getColor(
                    holder.textViewUserClicks.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewUserDateCreated.setText("Dte - " + getDateCreated());
            holder.textViewUserDateCreated.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewUserDateCreated.setTextColor(ContextCompat.getColor(
                    holder.textViewUserDateCreated.getContext(), ColorProvider.ColorSecondaryText()));

            if (getManageContentVideoIsPublic() > 0) {
                holder.imageViewManageContentGamesIsPublic.setImageResource(R.drawable.ic_request_approved_24dp);
            } else {
                holder.imageViewManageContentGamesIsPublic.setVisibility(View.INVISIBLE);
            }

            String libraryVideosImage = getManageContentVideoImageLink();
            if (libraryVideosImage != null) {
                if (libraryVideosImage.endsWith("gif")) {
                    Glide.with(holder.itemView.getContext())
                            .load(libraryVideosImage)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.imageViewManageContentVideosPic);
                } else {
                    Glide.with(holder.itemView.getContext())
                            .asBitmap()
                            .load(libraryVideosImage)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.imageViewManageContentVideosPic);
                }
            } else {
                Glide.with(holder.imageViewManageContentVideosPic.getContext()).clear(
                        holder.imageViewManageContentVideosPic.getRootView());
                holder.imageViewManageContentVideosPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
        }

        holder.imageViewManageContentVideosPic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewManageContentVideosActivity.class);
                launchNewIntent.putExtra("type", "edit");
                launchNewIntent.putExtra("activity_title", getManageContentVideoTitle());
                launchNewIntent.putExtra("library_video_id", getManageContentVideoId());
                view.getContext().startActivity(launchNewIntent);
            }
        });

        holder.imageViewManageContentVideosPic.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), YoutubeVideoActivity.class);
                launchNewIntent.putExtra("video_id", getManageContentVideoYoutubeId());
                view.getContext().startActivity(launchNewIntent);
            }
        });

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getManageContentVideoTitle() != null && getManageContentVideoTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewManageContentVideosTitle, getManageContentVideoTitle(),
                            adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setManageContentVideosAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getManageContentVideoTitle() != null) {
            name = getManageContentVideoTitle();
            Log.v(TAG, "filter called! " + getManageContentVideoTitle().toLowerCase().trim().contains(constraint));
        }
        return (getManageContentVideoTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private TextView textViewManageContentVideosTitle, textViewManageContentVideosAuthor, textViewManageContentVideosDuration,
                textViewManageContentVideosDescription, textViewSchoolName, textViewSubject, textViewUserClicks,
                textViewUserDateCreated;
        private CardView cardViewRootLayout;
        private SquareLayout squareLayoutManageContentVideosPic;
        private ImageView imageViewManageContentVideosPic, imageViewManageContentGamesIsPublic;
        public Context mContext;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.cardViewRootLayout = (CardView) view.findViewById(R.id.root_layout);
            this.squareLayoutManageContentVideosPic = (SquareLayout) view.findViewById(R.id.square_layout_library_videos_pic);
            this.imageViewManageContentVideosPic = (ImageView) view.findViewById(R.id.image_view_library_videos_pic);
            this.textViewManageContentVideosTitle = (TextView) view.findViewById(R.id.text_view_library_videos_title);
            this.textViewManageContentVideosAuthor = (TextView) view.findViewById(R.id.text_view_library_videos_author);
            this.textViewManageContentVideosDuration = (TextView) view.findViewById(R.id.text_view_library_videos_duration);
            this.textViewManageContentVideosDescription = (TextView) view.findViewById(R.id.text_view_library_videos_description);

            this.textViewSchoolName = (TextView) view.findViewById(R.id.text_view_school_name);
            this.textViewSubject = (TextView) view.findViewById(R.id.text_view_subject);
            this.textViewUserClicks = (TextView) view.findViewById(R.id.text_view_user_clicks);
            this.textViewUserDateCreated = (TextView) view.findViewById(R.id.text_view_user_date_created);
            this.imageViewManageContentGamesIsPublic = (ImageView) view.findViewById(R.id.image_view_is_public);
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
        return "ManageContentVideosSimpleItem[" + super.toString() + "]";
    }

}