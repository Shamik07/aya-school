package in.thinktek.aayaa.viewholder.applications;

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
import in.thinktek.aayaa.ui.activity.createEditView.applications.CreateEditApplicationSubject;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestTeacherSubjectSimpleItem extends GuestTeacherSubjectAbstractModelItem<GuestTeacherSubjectSimpleItem.ParentViewHolder>
        implements IFlexible<GuestTeacherSubjectSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = GuestTeacherSubjectSimpleItem.class.getSimpleName();

    public GuestTeacherSubjectSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_guest_teacher_subject;
    }

    @Override
    public ParentViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ParentViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ParentViewHolder holder, int position, List<Object> payloads) {
        // this will be highlighted
        try {
            holder.linearLayoutRootLayout.setVisibility(getGuestTeacherSubjectRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.linearLayoutRootLayout.getVisibility() == View.VISIBLE) {
            holder.linearLayoutRootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.linearLayoutRootLayout.getContext(), ColorProvider.ColorCardBackground()));

            holder.textViewSubjectTitle.setText(getSubjectTitle());
            holder.textViewSubjectTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewSubjectTitle.setTextColor(ContextCompat.getColor(holder.textViewSubjectTitle.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            if (getExp() == 1) {
                holder.textViewExperience.setText("Experience - " + String.valueOf(getExp()) + " year");
            } else {
                holder.textViewExperience.setText("Experience - " + String.valueOf(getExp()) + " years");
            }
            holder.textViewExperience.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewExperience.setTextColor(ContextCompat.getColor(holder.textViewExperience.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewSalaryPerLecture.setText("Salary per lecture - " + String.valueOf(getSalaryPerLecture()) + " ₹");
            holder.textViewSalaryPerLecture.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSalaryPerLecture.setTextColor(ContextCompat.getColor(holder.textViewSalaryPerLecture.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            if (getSubjectHasImage() > 0) {
                holder.circleImageViewSubjectPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewAbb.setVisibility(View.GONE);
                holder.textViewSubjectAbb.setVisibility(View.GONE);

                String imageLink = getSubjectImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewSubjectPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewSubjectPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewSubjectPic.getContext()).clear(
                            holder.circleImageViewSubjectPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewSubjectPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewSubjectPic.setBorderColor(ContextCompat.getColor(
                        holder.itemView.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewSubjectPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewSubjectPic.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewAbb.setVisibility(View.VISIBLE);
                holder.textViewSubjectAbb.setVisibility(View.VISIBLE);

                holder.textViewSubjectAbb.setText(getSubjectAbb());
                holder.textViewSubjectAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewSubjectAbb.setBackground(ContextCompat.getDrawable(
                        holder.textViewSubjectAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }

            String filter = adapter.getFilter(String.class);
            if (adapter.hasFilter()) {
                Context context = holder.itemView.getContext();
                if(filter != null){
                    if(getSubjectTitle() != null && getSubjectTitle().toLowerCase().trim().contains(filter)) {
                        FlexibleUtils.highlightText(holder.textViewSubjectTitle, getSubjectTitle(), adapter.getFilter(String.class),
                                context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                    }
                }
            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditApplicationSubject.class);
                launchNewIntent.putExtra("type", "update");
                launchNewIntent.putExtra("activity_title", getSubjectTitle());
                launchNewIntent.putExtra("guest_teacher_subject_id", getGuestTeacherSubjectId());
                view.getContext().startActivity(launchNewIntent);
            }
        });

        setGuestTeacherSubjectAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getSubjectTitle() != null) {
            name = getSubjectTitle();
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

        private TextView textViewSubjectTitle, textViewExperience, textViewSalaryPerLecture, textViewSubjectAbb;
        private CircleImageView circleImageViewSubjectPic;
        private RelativeLayout  relativeLayoutInnerTextViewAbb;
        private LinearLayout linearLayoutRootLayout;
        public Context mContext;
        private View viewDivider;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.linearLayoutRootLayout = view.findViewById(R.id.root_layout);

            this.circleImageViewSubjectPic = view.findViewById(R.id.circle_image_view_pic);

            this.relativeLayoutInnerTextViewAbb = view.findViewById(R.id.relative_layout_inner_text_view_abb);
            this.textViewSubjectAbb = view.findViewById(R.id.text_view_abb);

            this.textViewSubjectTitle = view.findViewById(R.id.text_view_name);
            this.textViewExperience = view.findViewById(R.id.text_view_experience);
            this.textViewSalaryPerLecture = view.findViewById(R.id.text_view_salary_per_lecture);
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
        return "GuestTeacherSubjectSimpleItem[" + super.toString() + "]";
    }

}