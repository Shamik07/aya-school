package in.thinktek.aayaa.viewholder.schoolStructure;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.view.ViewGroup;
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
import eu.davidea.flexibleadapter.items.IHeader;
import eu.davidea.flexibleadapter.items.ISectionable;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.createEditView.schoolStructure.CreateEditViewClassActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class SchoolStructureClassSubItem extends SchoolStructureClassAbstractModelItem<SchoolStructureClassSubItem.ChildViewHolder>
        implements ISectionable<SchoolStructureClassSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = SchoolStructureClassSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public SchoolStructureClassSubItem(String id) {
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
        return R.layout.list_item_school_structure_class;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, List<Object> payloads) {
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getSchoolClassName() != null && getSchoolClassName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewClassName, getSchoolClassName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        try {
            holder.rootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            holder.rootLayout.setBackgroundColor(
                    ContextCompat.getColor(holder.rootLayout.getContext(),
                            ColorProvider.ColorCardBackground()));

            holder.relativeLayoutImageMain.setVisibility(View.VISIBLE);
            holder.textViewClassName.setText(getSchoolClassName());
            holder.textViewClassName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewClassName.setTextColor(ContextCompat.getColor(holder.textViewClassName.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewNumberOfDivisions.setText("Number of divisions : " + getNumberOfDivisions());
            holder.textViewNumberOfDivisions.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfDivisions.setTextColor(ContextCompat.getColor(holder.textViewNumberOfDivisions.getContext(), ColorProvider.ColorPrimaryText()));

            holder.textViewNumberOfTeachers.setText("Number of teachers : " + getNumberOfTeachers());
            holder.textViewNumberOfTeachers.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfTeachers.setTextColor(ContextCompat.getColor(holder.textViewNumberOfTeachers.getContext(), ColorProvider.ColorPrimaryText()));

            if (getIsClassExpired() > 0) {
                holder.textViewExpiringOn.setText("Class expired " + getExpiringOn() + ". Please renew it !");
                holder.textViewExpiringOn.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewExpiringOn.setTextColor(ContextCompat.getColor(holder.textViewExpiringOn.getContext(), R.color.ColorWhite));
                holder.textViewExpiringOn.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.circle_attendance_absent));
            } else {
                holder.textViewExpiringOn.setText("Expiring in/on : " + getExpiringOn());
                holder.textViewExpiringOn.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewExpiringOn.setTextColor(ContextCompat.getColor(holder.textViewExpiringOn.getContext(), ColorProvider.ColorSecondaryText()));
            }

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(), ColorProvider.ColorBackground()));

            holder.textViewNumberOfStudents.setText(String.valueOf(getNumberOfStudents()));
            holder.textViewNumberOfStudents.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfStudents.setTextColor(ContextCompat.getColor(holder.textViewNumberOfStudents.getContext(), R.color.ColorWhite));
            holder.textViewNumberOfStudents.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(), CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            if (getNumberOfStudents() == 0) {
                holder.textViewNumberOfStudents.setTextSize(TypedValue.COMPLEX_UNIT_PX, holder.textViewNumberOfStudents.getContext().getResources().getDimension(R.dimen.list_item_sub_heading_text_size));

                ViewGroup.LayoutParams params = holder.textViewNumberOfStudents.getLayoutParams();
                int pixels = (int) (holder.textViewNumberOfStudents.getContext().getResources().getDimension(R.dimen.list_item_abb_text_size));

                params.width = pixels;
                params.height = pixels;
                holder.textViewNumberOfStudents.setLayoutParams(params);
            } else if (getNumberOfStudents() > 0 && getNumberOfStudents() < 99) {
                holder.textViewNumberOfStudents.setTextSize(TypedValue.COMPLEX_UNIT_PX, holder.textViewNumberOfStudents.getContext().getResources().getDimension(R.dimen.list_item_sub_heading_text_size));

                ViewGroup.LayoutParams params = holder.textViewNumberOfStudents.getLayoutParams();
                int pixels = (int) (holder.textViewNumberOfStudents.getContext().getResources().getDimension(R.dimen.list_item_abb_text_size));

                params.width = pixels;
                params.height = pixels;
                holder.textViewNumberOfStudents.setLayoutParams(params);
            } else {
                holder.textViewNumberOfStudents.setTextSize(TypedValue.COMPLEX_UNIT_PX, holder.textViewNumberOfStudents.getContext().getResources().getDimension(R.dimen.list_item_small_text_size));

                ViewGroup.LayoutParams params = holder.textViewNumberOfStudents.getLayoutParams();
                int pixels = (int) (holder.textViewNumberOfStudents.getContext().getResources().getDimension(R.dimen.list_item_abb_text_size));

                params.width = pixels;
                params.height = pixels;
                holder.textViewNumberOfStudents.setLayoutParams(params);
            }

            if (getHasStudentChat() > 0) {
                holder.squareLayoutHasStudentChat.setVisibility(View.VISIBLE);
            } else {
                holder.squareLayoutHasStudentChat.setVisibility(View.GONE);
            }

            if (getHasGuardianChat() > 0) {
                holder.squareLayoutHasGuardianChat.setVisibility(View.VISIBLE);
            } else {
                holder.squareLayoutHasGuardianChat.setVisibility(View.GONE);
            }

            if (getSchoolClassHasImage() > 0) {
                holder.circleImageViewClassPic.setVisibility(View.VISIBLE);
                holder.relativeLayoutImageViewClassPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewClassAbb.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewClassAbb.setVisibility(View.GONE);
                holder.textViewClassAbb.setVisibility(View.GONE);

                String imageLink = getSchoolClassImage();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewClassPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewClassPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewClassPic.getContext()).clear(
                            holder.circleImageViewClassPic.getRootView());
                    holder.circleImageViewClassPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewClassPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewClassPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewClassPic.setVisibility(View.GONE);
                holder.relativeLayoutImageViewClassPic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewClassAbb.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewClassAbb.setVisibility(View.VISIBLE);
                holder.textViewClassAbb.setVisibility(View.VISIBLE);

                holder.textViewClassAbb.setText(getSchoolClassAbb());
                holder.textViewClassAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewClassAbb.setBackground(
                        ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewClassAbb.getContext(),
                                CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewClassAbb.setBackground(ContextCompat.getDrawable(
                        holder.textViewClassAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }
        }

        setSchoolStructureClassAdapterPosition(holder.getAdapterPosition());

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewClassActivity.class);
                launchNewIntent.putExtra("type", "view");
                launchNewIntent.putExtra("activity_title", getSchoolClassName());
                launchNewIntent.putExtra("school_class_id", getSchoolClassId());
                view.getContext().startActivity(launchNewIntent);
            }
        });
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getSchoolClassName() != null) {
            name = getSchoolClassName();
            Log.v(TAG, "filter called! " + getSchoolClassName().toLowerCase().trim().contains(constraint));
        }
        return (getSchoolClassName() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends ExpandableViewHolder {

        private LinearLayout rootLayout;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewClassPic, relativeLayoutOuterTextViewClassAbb,
                relativeLayoutInnerTextViewClassAbb;
        private CircleImageView circleImageViewClassPic;
        private TextView textViewClassAbb, textViewNumberOfStudents, textViewClassName, textViewNumberOfDivisions,
                textViewNumberOfTeachers, textViewExpiringOn;
        private View viewDivider;

        private SquareLayout squareLayoutHasStudentChat, squareLayoutHasGuardianChat;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout_school_structure_class);

            this.relativeLayoutImageMain = view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewClassPic = view.findViewById(R.id.relative_layout_image_view_class_pic);
            this.circleImageViewClassPic = view.findViewById(R.id.circle_image_view_class_pic);

            this.relativeLayoutOuterTextViewClassAbb = view.findViewById(R.id.relative_layout_outer_text_view_class_abb);
            this.relativeLayoutInnerTextViewClassAbb = view.findViewById(R.id.relative_layout_inner_text_view_class_abb);
            this.textViewClassAbb = view.findViewById(R.id.text_view_class_abb);
            this.textViewNumberOfStudents = view.findViewById(R.id.text_view_number_of_students);

            this.textViewClassName = view.findViewById(R.id.text_view_class_name);
            this.textViewNumberOfDivisions = view.findViewById(R.id.text_view_number_of_divisions);
            this.textViewNumberOfTeachers = view.findViewById(R.id.text_view_number_of_teachers);
            this.textViewExpiringOn = view.findViewById(R.id.text_view_expiring_on);

            this.squareLayoutHasStudentChat = view.findViewById(R.id.square_layout_has_student_chat);
            this.squareLayoutHasGuardianChat = view.findViewById(R.id.square_layout_has_guardian_chat);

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
        return "AlumniManagementYearSubItem[" + super.toString() + "]";
    }

}