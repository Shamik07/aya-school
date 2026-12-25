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
import in.thinktek.aayaa.ui.activity.createEditView.appStructure.CreateEditAppStructureCourseYearActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class AppStructureCourseYearsSimpleItem extends AppStructureCourseYearsAbstractModelItem<AppStructureCourseYearsSimpleItem.ParentViewHolder>
        implements IFlexible<AppStructureCourseYearsSimpleItem.ParentViewHolder>, IFilterable<String>{

    public static final String TAG = AppStructureCourseYearsSimpleItem.class.getSimpleName();

    public AppStructureCourseYearsSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_app_structure_course_year;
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
                holder.rootLayout.setVisibility(getAppStructureCourseYearsRootLayout());
            }catch (Exception e){
                Log.d(TAG, "Unable to set UI");
            }

            if(holder.rootLayout.getVisibility() == View.VISIBLE){
                holder.rootLayout.setBackgroundColor(ContextCompat.getColor(
                        holder.rootLayout.getContext(),
                        ColorProvider.ColorCardBackground()));

                holder.relativeLayoutImageMain.setVisibility(View.VISIBLE);
                holder.textViewCourseYearName.setText(getAppStructureCourseYearTitle());
                holder.textViewCourseYearName.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewCourseYearName.setTextColor(ContextCompat.getColor(holder.textViewCourseYearName.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                        ColorProvider.ColorBackground()));

                holder.textViewCourseName.setText("Course - "+getAppStructureCourseTitle());
                holder.textViewCourseName.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewCourseName.setTextColor(ContextCompat.getColor(holder.textViewCourseName.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewNumberOfCourseSems.setVisibility(View.VISIBLE);
                holder.textViewNumberOfCourseSems.setText(String.valueOf(getAppStructureCourseNumberOfSems()));
                holder.textViewNumberOfCourseSems.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewNumberOfCourseSems.setTextColor(ContextCompat.getColor(
                        holder.textViewNumberOfCourseSems.getContext(), R.color.ColorWhite));
                holder.textViewNumberOfCourseSems.setBackground(ContextCompat.getDrawable(
                        holder.textViewNumberOfCourseSems.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));

                if(getAppStructureCourseYearHasImage() > 0) {
                    holder.circleImageViewCoursePic.setVisibility(View.VISIBLE);
                    holder.relativeLayoutImageViewCoursePic.setVisibility(View.VISIBLE);

                    holder.relativeLayoutOuterTextViewCourseAbb.setVisibility(View.GONE);
                    holder.relativeLayoutInnerTextViewCourseAbb.setVisibility(View.GONE);
                    holder.textViewCourseAbb.setVisibility(View.GONE);

                    String imageLink = getAppStructureCourseYearImageLink();

                    Log.d("JSON", "imageLink Pre " + imageLink);
                    if (imageLink == null) {
                        imageLink = "http:\\/\\/scontent-a-fra.cdninstagram.com\\/hphotos-xpf1\\/t51.2885-15\\/s306x306\\/e15\\/10665483_429615813855717_1490926670_n.jpg";
                    }

                    imageLink = getAppStructureCourseYearImageLink();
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
                        // make sure Glide doesn't load anything into this view until told otherwise
                        Glide.with(holder.circleImageViewCoursePic.getContext()).clear(
                                holder.circleImageViewCoursePic.getRootView());
                        // remove the placeholder (optional); read comments below
                        holder.circleImageViewCoursePic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }

                    holder.circleImageViewCoursePic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    holder.circleImageViewCoursePic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                }else{
                    holder.circleImageViewCoursePic.setVisibility(View.GONE);
                    holder.relativeLayoutImageViewCoursePic.setVisibility(View.GONE);

                    holder.relativeLayoutOuterTextViewCourseAbb.setVisibility(View.VISIBLE);
                    holder.relativeLayoutInnerTextViewCourseAbb.setVisibility(View.VISIBLE);
                    holder.textViewCourseAbb.setVisibility(View.VISIBLE);

                    holder.textViewCourseAbb.setText(getAppStructureCourseYearAbb());
                    holder.textViewCourseAbb.setTypeface(mTypefaceHeading);
                    holder.relativeLayoutInnerTextViewCourseAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewCourseAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                    holder.textViewCourseAbb.setBackground(ContextCompat.getDrawable(holder.textViewCourseAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                }
            }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if(filter != null){
                if(getAppStructureCourseTitle() != null && getAppStructureCourseTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewCourseYearName, getAppStructureCourseTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditAppStructureCourseYearActivity.class);
                launchNewIntent.putExtra("type","edit");
                launchNewIntent.putExtra("activity_title",getAppStructureCourseYearTitle());
                launchNewIntent.putExtra("course_year_id",getAppStructureCourseYearId());
                view.getContext().startActivity(launchNewIntent);
            }
        });

        setAppStructureCourseYearsAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        String name = "";

        if (getAppStructureCourseTitle() != null) {
            name = getAppStructureCourseTitle();
            Log.v(TAG, "filter called! " + getAppStructureCourseTitle().toLowerCase().trim().contains(constraint));
        }

        return (getAppStructureCourseTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private LinearLayout rootLayout;
        private RelativeLayout relativeLayoutImageMain,relativeLayoutImageViewCoursePic,relativeLayoutOuterTextViewCourseAbb,
        relativeLayoutInnerTextViewCourseAbb;
        private CircleImageView circleImageViewCoursePic;
        private TextView textViewCourseAbb,textViewNumberOfCourseSems,textViewCourseYearName,textViewCourseName;
        private View viewDivider;



        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = (LinearLayout) view.findViewById(R.id.root_layout_app_structure_course_year);

            this.relativeLayoutImageMain = (RelativeLayout) view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewCoursePic = (RelativeLayout) view.findViewById(R.id.relative_layout_image_view_course_year_pic);
            this.circleImageViewCoursePic = (CircleImageView) view.findViewById(R.id.circle_image_view_course_year_pic);

            this.relativeLayoutOuterTextViewCourseAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_outer_text_view_course_year_abb);
            this.relativeLayoutInnerTextViewCourseAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_course_year_abb);
            this.textViewCourseAbb = (TextView) view.findViewById(R.id.text_view_course_year_abb);
            this.textViewNumberOfCourseSems = (TextView) view.findViewById(R.id.text_view_number_of_course_sems);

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
        return "AppStructureCourseYearsSimpleItem[" + super.toString() + "]";
    }

}