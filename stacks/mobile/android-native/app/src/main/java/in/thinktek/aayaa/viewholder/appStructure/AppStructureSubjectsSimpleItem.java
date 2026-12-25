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
import in.thinktek.aayaa.ui.activity.createEditView.appStructure.CreateEditAppStructureSubjectActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class AppStructureSubjectsSimpleItem extends AppStructureSubjectsAbstractModelItem<AppStructureSubjectsSimpleItem.ParentViewHolder>
        implements IFlexible<AppStructureSubjectsSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = AppStructureSubjectsSimpleItem.class.getSimpleName();

    public AppStructureSubjectsSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_app_structure_subject;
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
            holder.rootLayout.setVisibility(getAppStructureSubjectsRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.rootLayout.getContext(), ColorProvider.ColorCardBackground()));

            holder.relativeLayoutImageMain.setVisibility(View.VISIBLE);

            holder.textViewSubjectName.setText(getAppStructureSubjectTitle());
            holder.textViewSubjectName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewSubjectName.setTextColor(ContextCompat.getColor(
                    holder.textViewSubjectName.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            holder.textViewCourseYearName.setText("Year - " + getAppStructureSubjectCourseYearTitle());
            holder.textViewCourseYearName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewCourseYearName.setTextColor(ContextCompat.getColor(holder.textViewCourseYearName.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewCourseName.setText("Course - " + getAppStructureSubjectCourseTitle());
            holder.textViewCourseName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewCourseName.setTextColor(ContextCompat.getColor(holder.textViewCourseName.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfChapters.setText(String.valueOf(getAppStructureSubjectNumberOfChapters()));
            holder.textViewNumberOfChapters.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfChapters.setTextColor(ContextCompat.getColor(holder.textViewNumberOfChapters.getContext(),
                    R.color.ColorWhite));
            holder.textViewNumberOfChapters.setBackground(ContextCompat.getDrawable(
                    holder.textViewNumberOfChapters.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            if (getAppStructureSubjectCourseHasSem() > 0) {
                holder.textViewCourseSemName.setText("Sem - " + getAppStructureSubjectCourseSemTitle());
                holder.textViewCourseSemName.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewCourseSemName.setTextColor(ContextCompat.getColor(holder.textViewCourseSemName.getContext(),
                        ColorProvider.ColorSecondaryText()));
                holder.textViewCourseSemName.setVisibility(View.VISIBLE);
            } else {
                holder.textViewCourseSemName.setVisibility(View.GONE);
            }

            if (getAppStructureSubjectCourseHasUnit() > 0) {
                holder.textViewCourseUnitName.setText("Unit - " + getAppStructureSubjectCourseUnitTitle());
                holder.textViewCourseUnitName.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewCourseUnitName.setTextColor(ContextCompat.getColor(holder.textViewCourseUnitName.getContext(),
                        ColorProvider.ColorSecondaryText()));
                holder.textViewCourseSemName.setVisibility(View.VISIBLE);
            } else {
                holder.textViewCourseSemName.setVisibility(View.GONE);
            }

            if (getAppStructureSubjectHasImage() > 0) {
                holder.circleImageViewSubjectPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewSubjectPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewSubjectAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewSubjectAbb.setVisibility(View.GONE);
                holder.textViewSubjectAbb.setVisibility(View.GONE);

                String imageLink = getAppStructureSubjectImageLink();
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

                holder.circleImageViewSubjectPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewSubjectPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewSubjectPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewSubjectPic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewSubjectAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewSubjectAbb.setVisibility(View.VISIBLE);
                holder.textViewSubjectAbb.setVisibility(View.VISIBLE);

                holder.textViewSubjectAbb.setText(getAppStructureSubjectAbb());
                holder.textViewSubjectAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewSubjectAbb.setBackground(
                        ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewSubjectAbb.getContext(),
                                CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewSubjectAbb.setBackground(ContextCompat.getDrawable(holder.textViewSubjectAbb.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }
        }


        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditAppStructureSubjectActivity.class);
                /*launchNewIntent.putExtra("type","edit");
                launchNewIntent.putExtra("has_circle",true);
                launchNewIntent.putExtra("activity_title",getAppStructureSubjectTitle());
                launchNewIntent.putExtra("has_sub_title",false);
                launchNewIntent.putExtra("subject_id",getAppStructureSubjectId());
                launchNewIntent.putExtra("subject_title",getAppStructureSubjectTitle());
                launchNewIntent.putExtra("subject_abb",getAppStructureSubjectAbb());
                launchNewIntent.putExtra("subject_has_image",getAppStructureSubjectHasImage());
                launchNewIntent.putExtra("subject_image_link",getAppStructureSubjectImageLink());
                launchNewIntent.putExtra("course_title",getAppStructureSubjectCourseTitle());
                launchNewIntent.putExtra("course_year_title",getAppStructureSubjectCourseYearTitle());
                launchNewIntent.putExtra("course_sem_title",getAppStructureSubjectCourseSemTitle());
                launchNewIntent.putExtra("course_has_unit",getAppStructureSubjectCourseHasUnit());

                launchNewIntent.putExtra("course_unit_title",getAppStructureSubjectCourseUnitTitle());
                launchNewIntent.putExtra("number_of_chapters",getAppStructureSubjectNumberOfChapters());
                view.getContext().startActivity(launchNewIntent);*/

                launchNewIntent.putExtra("type", "edit");
                launchNewIntent.putExtra("activity_title", getAppStructureSubjectTitle());
                launchNewIntent.putExtra("subject_id", getAppStructureSubjectId());
                view.getContext().startActivity(launchNewIntent);
            }
        });


        // this will be highlighted
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getAppStructureSubjectTitle() != null && getAppStructureSubjectTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewSubjectName, getAppStructureSubjectTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setAppStructureSubjectsAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getAppStructureSubjectTitle() != null) {
            name = getAppStructureSubjectTitle();
            Log.v(TAG, "filter called! " + getAppStructureSubjectTitle().toLowerCase().trim().contains(constraint));
        }
        return (getAppStructureSubjectTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private LinearLayout rootLayout;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewSubjectPic, relativeLayoutOuterTextViewSubjectAbb,
                relativeLayoutInnerTextViewSubjectAbb;
        private CircleImageView circleImageViewSubjectPic;
        private TextView textViewSubjectAbb, textViewNumberOfChapters, textViewSubjectName, textViewCourseYearName,
                textViewCourseName, textViewCourseUnitName, textViewCourseSemName;
        private View viewDivider;


        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = (LinearLayout) view.findViewById(R.id.root_layout_app_structure_subject);

            this.relativeLayoutImageMain = (RelativeLayout) view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewSubjectPic = (RelativeLayout) view.findViewById(R.id.relative_layout_image_view_subject_pic);
            this.circleImageViewSubjectPic = (CircleImageView) view.findViewById(R.id.circle_image_view_subject_pic);

            this.relativeLayoutOuterTextViewSubjectAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_outer_text_view_subject_abb);
            this.relativeLayoutInnerTextViewSubjectAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_subject_abb);
            this.textViewSubjectAbb = (TextView) view.findViewById(R.id.text_view_subject_abb);
            this.textViewNumberOfChapters = (TextView) view.findViewById(R.id.text_view_number_of_chapters);

            this.textViewSubjectName = (TextView) view.findViewById(R.id.text_view_subject_name);
            this.textViewCourseUnitName = (TextView) view.findViewById(R.id.text_view_course_unit_name);
            this.textViewCourseSemName = (TextView) view.findViewById(R.id.text_view_course_sem_name);

            this.textViewCourseYearName = (TextView) view.findViewById(R.id.text_view_course_year_name);
            this.textViewCourseName = (TextView) view.findViewById(R.id.text_view_course_name);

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
        return "AppStructureSubjectsSimpleItem[" + super.toString() + "]";
    }

}