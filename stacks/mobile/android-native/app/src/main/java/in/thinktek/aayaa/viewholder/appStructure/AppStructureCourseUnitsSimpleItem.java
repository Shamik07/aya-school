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
import in.thinktek.aayaa.ui.activity.createEditView.appStructure.CreateEditAppStructureCourseUnitActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class AppStructureCourseUnitsSimpleItem extends AppStructureCourseUnitsAbstractModelItem<AppStructureCourseUnitsSimpleItem.ParentViewHolder>
        implements IFlexible<AppStructureCourseUnitsSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = AppStructureCourseUnitsSimpleItem.class.getSimpleName();

    public AppStructureCourseUnitsSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_app_structure_course_unit;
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
            holder.rootLayout.setVisibility(getAppStructureCourseUnitsRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.rootLayout.getContext(), ColorProvider.ColorCardBackground()));

            holder.relativeLayoutImageMain.setVisibility(View.VISIBLE);
            holder.textViewCourseUnitName.setText(getAppStructureCourseUnitTitle());
            holder.textViewCourseUnitName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewCourseUnitName.setTextColor(ContextCompat.getColor(
                    holder.textViewCourseUnitName.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            holder.textViewCourseSemName.setText("Sem - " + getAppStructureCourseSemTitle());
            holder.textViewCourseSemName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewCourseSemName.setTextColor(ContextCompat.getColor(holder.textViewCourseSemName.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewCourseYearName.setText("Year - " + getAppStructureCourseYearTitle());
            holder.textViewCourseYearName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewCourseYearName.setTextColor(ContextCompat.getColor(holder.textViewCourseYearName.getContext(),
                    ColorProvider.ColorPrimaryText()));

            if (getAppStructureCourseUnitHasImage() > 0) {
                holder.circleImageViewCoursePic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewCoursePic.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewCourseAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewCourseAbb.setVisibility(View.GONE);
                holder.textViewCourseAbb.setVisibility(View.GONE);

                String imageLink = getAppStructureCourseUnitImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewCoursePic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewCoursePic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewCoursePic.getContext()).clear(
                            holder.circleImageViewCoursePic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewCoursePic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewCoursePic.setBorderColor(ContextCompat.getColor(
                        holder.itemView.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewCoursePic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewCoursePic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewCoursePic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewCourseAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewCourseAbb.setVisibility(View.VISIBLE);
                holder.textViewCourseAbb.setVisibility(View.VISIBLE);

                holder.textViewCourseAbb.setText(getAppStructureCourseUnitAbb());
                holder.textViewCourseAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewCourseAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewCourseAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewCourseAbb.setBackground(ContextCompat.getDrawable(
                        holder.textViewCourseAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getAppStructureCourseUnitTitle() != null && getAppStructureCourseUnitTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewCourseUnitName, getAppStructureCourseUnitTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }


        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditAppStructureCourseUnitActivity.class);
                launchNewIntent.putExtra("type", "edit");
                launchNewIntent.putExtra("activity_title", getAppStructureCourseUnitTitle());
                launchNewIntent.putExtra("course_unit_id", getAppStructureCourseUnitId());
                view.getContext().startActivity(launchNewIntent);
            }
        });

        setAppStructureCourseUnitsAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        String name = "";

        if (getAppStructureCourseUnitTitle() != null) {
            name = getAppStructureCourseUnitTitle();
            Log.v(TAG, "filter called! " + getAppStructureCourseUnitTitle().toLowerCase().trim().contains(constraint));
        }

        return (getAppStructureCourseUnitTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private LinearLayout rootLayout;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewCoursePic, relativeLayoutOuterTextViewCourseAbb,
                relativeLayoutInnerTextViewCourseAbb;
        private CircleImageView circleImageViewCoursePic;
        private TextView textViewCourseAbb, textViewCourseUnitName, textViewCourseSemName,
                textViewCourseYearName;
        private View viewDivider;


        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = (LinearLayout) view.findViewById(R.id.root_layout_app_structure_course_unit);

            this.relativeLayoutImageMain = (RelativeLayout) view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewCoursePic = (RelativeLayout) view.findViewById(R.id.relative_layout_image_view_course_unit_pic);
            this.circleImageViewCoursePic = (CircleImageView) view.findViewById(R.id.circle_image_view_course_unit_pic);

            this.relativeLayoutOuterTextViewCourseAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_outer_text_view_course_unit_abb);
            this.relativeLayoutInnerTextViewCourseAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_course_unit_abb);
            this.textViewCourseAbb = (TextView) view.findViewById(R.id.text_view_course_unit_abb);

            this.textViewCourseUnitName = (TextView) view.findViewById(R.id.text_view_course_unit_name);
            this.textViewCourseSemName = (TextView) view.findViewById(R.id.text_view_course_sem_name);
            this.textViewCourseYearName = (TextView) view.findViewById(R.id.text_view_course_year_name);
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
        return "AppStructureCourseUnitsSimpleItem[" + super.toString() + "]";
    }

}