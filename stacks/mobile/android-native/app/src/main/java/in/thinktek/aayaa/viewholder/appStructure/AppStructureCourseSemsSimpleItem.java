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
import in.thinktek.aayaa.ui.activity.createEditView.appStructure.CreateEditAppStructureCourseSemActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class AppStructureCourseSemsSimpleItem extends AppStructureCourseSemsAbstractModelItem<AppStructureCourseSemsSimpleItem.ParentViewHolder>
        implements IFlexible<AppStructureCourseSemsSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = AppStructureCourseSemsSimpleItem.class.getSimpleName();

    public AppStructureCourseSemsSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_app_structure_course_sem;
    }

    @Override
    public ParentViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ParentViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ParentViewHolder holder, int position, List<Object> payloads) {
        try {
            holder.linearLayoutRootLayoutAppStructureCourse.setVisibility(getAppStructureCourseSemsRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.linearLayoutRootLayoutAppStructureCourse.getVisibility() == View.VISIBLE) {
            holder.linearLayoutRootLayoutAppStructureCourse.setBackgroundColor(ContextCompat.getColor(
                    holder.linearLayoutRootLayoutAppStructureCourse.getContext(), ColorProvider.ColorCardBackground()));

            holder.relativeLayoutImageMain.setVisibility(View.VISIBLE);
            holder.textViewCourseSemName.setText(getAppStructureCourseSemTitle());
            holder.textViewCourseSemName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewCourseSemName.setTextColor(ContextCompat.getColor(
                    holder.textViewCourseSemName.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            holder.textViewCourseName.setText("Course - " + getAppStructureCourseTitle());
            holder.textViewCourseName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewCourseName.setTextColor(ContextCompat.getColor(holder.textViewCourseName.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewCourseYearName.setText("Year - " + getAppStructureCourseYearTitle());
            holder.textViewCourseYearName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewCourseYearName.setTextColor(ContextCompat.getColor(holder.textViewCourseYearName.getContext(),
                    ColorProvider.ColorPrimaryText()));

            if (getAppStructureCourseSemNumberOfUnits() > 0) {
                holder.textViewNumberOfCourseUnits.setVisibility(View.VISIBLE);
                holder.textViewNumberOfCourseUnits.setText(String.valueOf(getAppStructureCourseSemNumberOfUnits()));
                holder.textViewNumberOfCourseUnits.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewNumberOfCourseUnits.setTextColor(ContextCompat.getColor(
                        holder.textViewNumberOfCourseUnits.getContext(), R.color.ColorWhite));
                holder.textViewNumberOfCourseUnits.setBackground(ContextCompat.getDrawable(
                        holder.textViewNumberOfCourseUnits.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            } else {
                holder.textViewNumberOfCourseUnits.setVisibility(View.INVISIBLE);
            }

            if (getAppStructureCourseSemHasImage() > 0) {
                holder.circleImageViewCoursePic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewCoursePic.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewCourseAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewCourseAbb.setVisibility(View.GONE);
                holder.textViewCourseAbb.setVisibility(View.GONE);

                String imageLink = getAppStructureCourseSemImageLink();
                Log.d("JSON", "imageLink Post " + imageLink);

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
                    Glide.with(holder.circleImageViewCoursePic.getContext()).clear(
                            holder.circleImageViewCoursePic.getRootView());
                    holder.circleImageViewCoursePic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewCoursePic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewCoursePic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewCoursePic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewCoursePic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewCourseAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewCourseAbb.setVisibility(View.VISIBLE);
                holder.textViewCourseAbb.setVisibility(View.VISIBLE);

                holder.textViewCourseAbb.setText(getAppStructureCourseSemAbb());
                holder.textViewCourseAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewCourseAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewCourseAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewCourseAbb.setBackground(ContextCompat.getDrawable(holder.textViewCourseAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getAppStructureCourseTitle() != null && getAppStructureCourseTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewCourseSemName, getAppStructureCourseTitle(),
                            adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditAppStructureCourseSemActivity.class);
                launchNewIntent.putExtra("type", "edit");
                launchNewIntent.putExtra("activity_title", getAppStructureCourseSemTitle());
                launchNewIntent.putExtra("course_sem_id", getAppStructureCourseSemId());
                view.getContext().startActivity(launchNewIntent);
            }
        });

        setAppStructureCourseSemsAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        String name = "";

        if (getAppStructureCourseSemTitle() != null) {
            name = getAppStructureCourseSemTitle();
            Log.v(TAG, "filter called! " + getAppStructureCourseSemTitle().toLowerCase().trim().contains(constraint));
        }

        return (getAppStructureCourseSemTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private LinearLayout linearLayoutRootLayoutAppStructureCourse;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewCoursePic, relativeLayoutOuterTextViewCourseAbb,
                relativeLayoutInnerTextViewCourseAbb;
        private CircleImageView circleImageViewCoursePic;
        private TextView textViewCourseAbb, textViewNumberOfCourseUnits, textViewCourseSemName, textViewCourseName,
                textViewCourseYearName;
        private View viewDivider;


        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.linearLayoutRootLayoutAppStructureCourse = (LinearLayout) view.findViewById(R.id.root_layout_app_structure_course_sem);

            this.relativeLayoutImageMain = (RelativeLayout) view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewCoursePic = (RelativeLayout) view.findViewById(R.id.relative_layout_image_view_course_sem_pic);
            this.circleImageViewCoursePic = (CircleImageView) view.findViewById(R.id.circle_image_view_course_sem_pic);

            this.relativeLayoutOuterTextViewCourseAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_outer_text_view_course_sem_abb);
            this.relativeLayoutInnerTextViewCourseAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_course_sem_abb);
            this.textViewCourseAbb = (TextView) view.findViewById(R.id.text_view_course_sem_abb);
            this.textViewNumberOfCourseUnits = (TextView) view.findViewById(R.id.text_view_number_of_course_units);

            this.textViewCourseSemName = (TextView) view.findViewById(R.id.text_view_course_sem_name);
            this.textViewCourseName = (TextView) view.findViewById(R.id.text_view_course_name);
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
        return "AppStructureCourseSemsSimpleItem[" + super.toString() + "]";
    }

}