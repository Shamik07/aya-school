package in.thinktek.aayaa.viewholder.appStructure;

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
import in.thinktek.aayaa.ui.activity.createEditView.appStructure.CreateEditAppStructureChaptersActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class AppStructureChaptersSimpleItem extends AppStructureChaptersAbstractModelItem<AppStructureChaptersSimpleItem.ParentViewHolder>
        implements IFlexible<AppStructureChaptersSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = AppStructureChaptersSimpleItem.class.getSimpleName();

    public AppStructureChaptersSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_app_structure_chapter;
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
            holder.linearLayoutRootLayoutAppStructureChapter.setVisibility(getAppStructureChaptersRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.linearLayoutRootLayoutAppStructureChapter.getVisibility() == View.VISIBLE) {
            holder.linearLayoutRootLayoutAppStructureChapter.setBackgroundColor(ContextCompat.getColor(
                    holder.linearLayoutRootLayoutAppStructureChapter.getContext(),
                    ColorProvider.ColorCardBackground()));

            holder.relativeLayoutImageMain.setVisibility(View.VISIBLE);

            holder.textViewChapterName.setText(getChapterTitle());
            holder.textViewChapterName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewChapterName.setTextColor(ContextCompat.getColor(holder.textViewChapterName.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            holder.textViewSubjectName.setText("Subject - " + getSubjectTitle());
            holder.textViewSubjectName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSubjectName.setTextColor(ContextCompat.getColor(holder.textViewSubjectName.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewChapterNumber.setText(String.valueOf(getChapterPosition()));
            holder.textViewChapterNumber.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewChapterNumber.setTextColor(ContextCompat.getColor(
                    holder.textViewChapterNumber.getContext(), R.color.ColorWhite));
            holder.textViewChapterNumber.setBackground(ContextCompat.getDrawable(
                    holder.textViewChapterNumber.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));


            holder.textViewCourseTitle.setText("Course - " + getCourseTitle());
            holder.textViewCourseTitle.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewCourseTitle.setTextColor(ContextCompat.getColor(
                    holder.textViewCourseTitle.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewCourseYearTitle.setText("Year - " + getCourseYearTitle());
            holder.textViewCourseYearTitle.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewCourseYearTitle.setTextColor(ContextCompat.getColor(
                    holder.textViewCourseYearTitle.getContext(), ColorProvider.ColorSecondaryText()));

            if (getSubjectHasImage() > 0) {
                holder.circleImageViewChapterPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewChapterPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewChapterAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewChapterAbb.setVisibility(View.GONE);
                holder.textViewChapterAbb.setVisibility(View.GONE);

                String imageLink = getSubjectImageLink();
                Log.d("JSON", "imageLink Post " + imageLink);

                if (imageLink != null) {

                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewChapterPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewChapterPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewChapterPic.getContext()).clear(
                            holder.circleImageViewChapterPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewChapterPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewChapterPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

                holder.circleImageViewChapterPic.setBorderWidth(12);
            } else {
                holder.circleImageViewChapterPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewChapterPic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewChapterAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewChapterAbb.setVisibility(View.VISIBLE);
                holder.textViewChapterAbb.setVisibility(View.VISIBLE);

                holder.textViewChapterAbb.setText(getSubjectAbb());
                holder.textViewChapterAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewChapterAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewChapterAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewChapterAbb.setBackground(ContextCompat.getDrawable(holder.textViewChapterAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getChapterTitle() != null && getChapterTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewChapterName, getChapterTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditAppStructureChaptersActivity.class);
                launchNewIntent.putExtra("type", "edit");
                launchNewIntent.putExtra("activity_title", getChapterTitle());
                launchNewIntent.putExtra("chapter_id", getChapterId());
                view.getContext().startActivity(launchNewIntent);
            }
        });

        setAppStructureChaptersAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        String name = "";

        if (getChapterTitle() != null) {
            name = getChapterTitle();
            Log.v(TAG, "filter called! " + getChapterTitle().toLowerCase().trim().contains(constraint));
        }

        return (getChapterTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private LinearLayout linearLayoutRootLayoutAppStructureChapter;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewChapterPic, relativeLayoutOuterTextViewChapterAbb,
                relativeLayoutInnerTextViewChapterAbb;
        private CircleImageView circleImageViewChapterPic;
        private TextView textViewChapterAbb, textViewChapterNumber, textViewChapterName, textViewSubjectName,
                textViewCourseYearTitle, textViewCourseTitle;
        private View viewDivider;


        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.linearLayoutRootLayoutAppStructureChapter = (LinearLayout) view.findViewById(R.id.root_layout_app_structure_chapter);

            this.relativeLayoutImageMain = (RelativeLayout) view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewChapterPic = (RelativeLayout) view.findViewById(R.id.relative_layout_image_view_chapter_pic);
            this.circleImageViewChapterPic = (CircleImageView) view.findViewById(R.id.circle_image_view_chapter_pic);

            this.relativeLayoutOuterTextViewChapterAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_outer_text_view_chapter_abb);
            this.relativeLayoutInnerTextViewChapterAbb = (RelativeLayout) view.findViewById(R.id.relative_layout_inner_text_view_chapter_abb);
            this.textViewChapterAbb = (TextView) view.findViewById(R.id.text_view_chapter_abb);
            this.textViewChapterNumber = (TextView) view.findViewById(R.id.text_view_chapter_number);

            this.textViewChapterName = (TextView) view.findViewById(R.id.text_view_chapter_name);
            this.textViewSubjectName = (TextView) view.findViewById(R.id.text_view_subject_name);
            this.textViewCourseYearTitle = (TextView) view.findViewById(R.id.text_view_course_year);
            this.textViewCourseTitle = (TextView) view.findViewById(R.id.text_view_course);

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
        return "AlumniManagementYearSimpleItem[" + super.toString() + "]";
    }

}