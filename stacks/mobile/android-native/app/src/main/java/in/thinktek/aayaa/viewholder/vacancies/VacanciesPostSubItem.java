package in.thinktek.aayaa.viewholder.vacancies;

import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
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
import eu.davidea.flexibleadapter.items.IHeader;
import eu.davidea.flexibleadapter.items.ISectionable;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.createEditView.CreateEditViewJobPostingActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class VacanciesPostSubItem extends VacanciesPostAbstractModelItem<VacanciesPostSubItem.ChildViewHolder>
        implements ISectionable<VacanciesPostSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = VacanciesPostSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public VacanciesPostSubItem(String id) {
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
        return R.layout.list_item_vacancies_post;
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

            holder.textViewTitleVacanciesPost.setText(getVacanciesTitle());
            holder.textViewTitleVacanciesPost.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTitleVacanciesPost.setTextColor(ContextCompat.getColor(
                    holder.textViewTitleVacanciesPost.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            if (USER_ACCOUNT_TYPE.equalsIgnoreCase("schooladmin")) {
                holder.textViewSubTitleVacanciesPost.setVisibility(View.VISIBLE);
                if (getIsClosed() > 0) {
                    holder.textViewSubTitleVacanciesPost.setText("Created by - " + getVacancyCreatedBy() + " and closed by - " + getVacancyClosedBy());
                } else {
                    holder.textViewSubTitleVacanciesPost.setText("Created by - " + getVacancyCreatedBy());
                }
                holder.textViewSubTitleVacanciesPost.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewSubTitleVacanciesPost.setTextColor(ContextCompat.getColor(
                        holder.textViewTitleVacanciesPost.getContext(), ColorProvider.ColorPrimaryText()));
            } else {
                holder.textViewSubTitleVacanciesPost.setVisibility(View.GONE);
            }

            holder.textViewForVacanciesPost.setText("For - " + getStreamCourseYearTag());
            holder.textViewForVacanciesPost.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewForVacanciesPost.setTextColor(ContextCompat.getColor(
                    holder.textViewTitleVacanciesPost.getContext(), ColorProvider.ColorPrimaryText()));

            holder.textViewSubjectVacanciesPost.setText("Subject - " + getVacanciesSubjectName());
            holder.textViewSubjectVacanciesPost.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSubjectVacanciesPost.setTextColor(ContextCompat.getColor(
                    holder.textViewSubjectVacanciesPost.getContext(), ColorProvider.ColorPrimaryText()));

            holder.textViewDurationVacanciesPost.setText(getVacanciesExperienceNeeded());
            holder.textViewDurationVacanciesPost.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDurationVacanciesPost.setTextColor(ContextCompat.getColor(
                    holder.textViewDurationVacanciesPost.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewRepliesVacanciesPost.setText(getVacanciesNumberOfReplies() + " replies");
            holder.textViewRepliesVacanciesPost.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewRepliesVacanciesPost.setTextColor(ContextCompat.getColor(
                    holder.textViewRepliesVacanciesPost.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewSalaryRangeVacanciesPost.setText(getVacanciesSalaryRange());
            holder.textViewSalaryRangeVacanciesPost.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSalaryRangeVacanciesPost.setTextColor(ContextCompat.getColor(
                    holder.textViewSalaryRangeVacanciesPost.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewNumberOfHoursVacanciesPost.setText(getVacancyNumberOfHours() + " hours per day");
            holder.textViewNumberOfHoursVacanciesPost.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfHoursVacanciesPost.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfHoursVacanciesPost.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewTimeRangeVacanciesPost.setText(getVacancyTimeRange());
            holder.textViewTimeRangeVacanciesPost.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewTimeRangeVacanciesPost.setTextColor(ContextCompat.getColor(
                    holder.textViewTimeRangeVacanciesPost.getContext(), ColorProvider.ColorSecondaryText()));

            if (getIsClosed() > 0) {
                holder.textViewDateCreatedVacanciesPost.setText("Closed - " + getVacancyDateCreated());
            } else {
                holder.textViewDateCreatedVacanciesPost.setText("Created - " + getVacancyDateCreated());
            }

            holder.textViewDateCreatedVacanciesPost.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDateCreatedVacanciesPost.setTextColor(ContextCompat.getColor(
                    holder.textViewDateCreatedVacanciesPost.getContext(), ColorProvider.ColorSecondaryText()));


            holder.textViewDescriptionVacanciesPost.setText(getVacanciesDescription());
            holder.textViewDescriptionVacanciesPost.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDescriptionVacanciesPost.setTextColor(ContextCompat.getColor(
                    holder.textViewDescriptionVacanciesPost.getContext(), ColorProvider.ColorSecondaryText()));

            if (getVacanciesHasPic() > 0) {
                holder.imageViewPicVacanciesPost.setVisibility(View.VISIBLE);
                holder.squareLayoutPicVacanciesPost.setVisibility(View.VISIBLE);

                String imageLink = getVacanciesPic();
                if (imageLink != null) {

                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewPicVacanciesPost);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewPicVacanciesPost);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.imageViewPicVacanciesPost.getContext()).clear(
                            holder.imageViewPicVacanciesPost.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.imageViewPicVacanciesPost.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

            } else {
                holder.imageViewPicVacanciesPost.setVisibility(View.GONE);
                holder.squareLayoutPicVacanciesPost.setVisibility(View.GONE);
            }


            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewJobPostingActivity.class);
                    launchNewIntent.putExtra("type", "update");
                    launchNewIntent.putExtra("activity_title", getVacanciesTitle());
                    launchNewIntent.putExtra("vacancy_id", getVacanciesId());
                    view.getContext().startActivity(launchNewIntent);
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if(filter != null){
                if(getVacanciesTitle() != null && getVacanciesTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewTitleVacanciesPost, getVacanciesTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setVacanciesAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        String name = "";

        if (getVacanciesTitle() != null) {
            name = getVacanciesTitle();
            Log.v(TAG, "filter called! " + getVacanciesTitle().toLowerCase().trim().contains(constraint));
        }

        return (getVacanciesTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends ExpandableViewHolder {

        private TextView textViewTitleVacanciesPost, textViewSubTitleVacanciesPost, textViewDurationVacanciesPost,
                textViewRepliesVacanciesPost, textViewSalaryRangeVacanciesPost, textViewDescriptionVacanciesPost,
                textViewSubjectVacanciesPost, textViewNumberOfHoursVacanciesPost, textViewTimeRangeVacanciesPost,
                textViewForVacanciesPost, textViewDateCreatedVacanciesPost;
        private CardView cardViewRootLayout;
        public Context mContext;
        private SquareLayout squareLayoutPicVacanciesPost;
        private ImageView imageViewPicVacanciesPost;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.squareLayoutPicVacanciesPost = view.findViewById(R.id.square_layout_pic_vacancies_post);
            this.imageViewPicVacanciesPost = view.findViewById(R.id.image_view_vacancies_post_pic);

            this.textViewTitleVacanciesPost = view.findViewById(R.id.text_view_title_vacancies_post);
            this.textViewSubTitleVacanciesPost = view.findViewById(R.id.text_view_sub_title);
            this.textViewForVacanciesPost = view.findViewById(R.id.text_view_vacancy_for);
            this.textViewSubjectVacanciesPost = view.findViewById(R.id.text_view_vacancy_subject);

            this.textViewDurationVacanciesPost = view.findViewById(R.id.text_view_vacancy_duration);
            this.textViewRepliesVacanciesPost = view.findViewById(R.id.text_view_vacancy_replies);
            this.textViewSalaryRangeVacanciesPost = view.findViewById(R.id.text_view_vacancy_salary_range);
            this.textViewNumberOfHoursVacanciesPost = view.findViewById(R.id.text_view_number_of_hours);
            this.textViewTimeRangeVacanciesPost = view.findViewById(R.id.text_view_time_range);
            this.textViewDateCreatedVacanciesPost = view.findViewById(R.id.text_view_date_created);

            this.textViewDescriptionVacanciesPost = view.findViewById(R.id.text_view_vacancy_description);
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
        return "ApplicationsPostsSubItem[" + super.toString() + "]";
    }

}