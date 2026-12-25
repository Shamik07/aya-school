package in.thinktek.aayaa.viewholder.guest;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

import org.sufficientlysecure.htmltextview.HtmlTextView;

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

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolCoursesSimpleItem extends GuestSchoolCoursesAbstractModelItem<GuestSchoolCoursesSimpleItem.ParentViewHolder>
        implements IFlexible<GuestSchoolCoursesSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = GuestSchoolCoursesSimpleItem.class.getSimpleName();

    public GuestSchoolCoursesSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_guest_courses;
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
            holder.linearLayoutGuestCoursesRootLayout.setVisibility(getGuestCoursesRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        holder.textViewGuestCoursesTitle.setText(getGuestCoursesTitle());
        holder.textViewGuestCoursesTitle.setTypeface(AppConstants.mTypefaceHeading);

        holder.textViewGuestCoursesHeading.setText(getGuestCoursesHeading());
        holder.textViewGuestCoursesHeading.setTypeface(AppConstants.mTypefaceSubHeading);

        holder.textViewGuestCoursesDuration.setText(getGuestCoursesDuration());
        holder.textViewGuestCoursesDuration.setTypeface(AppConstants.mTypefaceSubHeading);

        holder.textViewGuestCoursesDescription.setText(String.valueOf(getGuestCoursesDescription()));
        holder.textViewGuestCoursesDescription.setTypeface(AppConstants.mTypefaceSubHeading);

        String imageLink = getGuestCoursesImageLink();
        if (imageLink != null) {
            if (imageLink.endsWith("gif")) {
                Glide.with(holder.itemView.getContext())
                        .load(imageLink)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                .fitCenter())
                        .into(holder.imageViewGuestCoursesPic);
            } else {
                Glide.with(holder.itemView.getContext())
                        .asBitmap()
                        .load(imageLink)
                        .apply(new RequestOptions()
                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                .fitCenter())
                        .into(holder.imageViewGuestCoursesPic);
            }
        } else {
            // make sure Glide doesn't load anything into this view until told otherwise
            Glide.with(holder.imageViewGuestCoursesPic.getContext()).clear(
                    holder.imageViewGuestCoursesPic.getRootView());
            // remove the placeholder (optional); read comments below
            holder.imageViewGuestCoursesPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
        }


        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getGuestCoursesTitle() != null && getGuestCoursesTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewGuestCoursesTitle, getGuestCoursesTitle(),
                            adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setGuestCoursesAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        String name = "";

        if (getGuestCoursesTitle() != null) {
            name = getGuestCoursesTitle();
            Log.v(TAG, "filter called! " + getGuestCoursesTitle().toLowerCase().trim().contains(constraint));
        }

        return (getGuestCoursesTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private TextView textViewGuestCoursesTitle, textViewGuestCoursesHeading, textViewGuestCoursesDuration;
        private HtmlTextView textViewGuestCoursesDescription;
        private CardView cardViewGuestCourses;
        private SquareLayout squareLayoutGuestCoursesPic;
        private ImageView imageViewGuestCoursesPic;
        private LinearLayout linearLayoutGuestCoursesRootLayout;
        public Context mContext;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.linearLayoutGuestCoursesRootLayout = (LinearLayout) view.findViewById(R.id.root_layout_guest_courses);
            this.cardViewGuestCourses = (CardView) view.findViewById(R.id.card_view_guest_courses);

            this.squareLayoutGuestCoursesPic = (SquareLayout) view.findViewById(R.id.square_layout_guest_courses_pic);
            this.imageViewGuestCoursesPic = (ImageView) view.findViewById(R.id.image_view_guest_courses_pic);

            this.textViewGuestCoursesTitle = (TextView) view.findViewById(R.id.text_view_guest_courses_title);
            this.textViewGuestCoursesHeading = (TextView) view.findViewById(R.id.text_view_guest_courses_heading);
            this.textViewGuestCoursesDuration = (TextView) view.findViewById(R.id.text_view_guest_courses_duration);

            this.textViewGuestCoursesDescription = (HtmlTextView) view.findViewById(R.id.text_view_guest_courses_description);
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
        return "GuestSchoolCoursesSimpleItem[" + super.toString() + "]";
    }

}