package in.thinktek.aayaa.viewholder.alumniManagement;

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
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.createEditView.alumniManagement.CreateEditViewExStudentClassActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class AlumniManagementYearSimpleItem extends AlumniManagementYearAbstractModelItem<AlumniManagementYearSimpleItem.ParentViewHolder>
        implements IFlexible<AlumniManagementYearSimpleItem.ParentViewHolder>, IFilterable<String>{

    public static final String TAG = AlumniManagementYearSimpleItem.class.getSimpleName();

    public AlumniManagementYearSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_alumni_management_year;
    }

    @Override
    public ParentViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ParentViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ParentViewHolder holder,
                               int position, List<Object> payloads) {
        // this will be highlighted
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
            holder.textViewYearName.setText(getExStudentClassName());
            holder.textViewYearName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewYearName.setTextColor(ContextCompat.getColor(holder.textViewYearName.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewNumberOfDivisions.setText("Number of divisions : " + getNumberOfExStudentDivisions());
            holder.textViewNumberOfDivisions.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewNumberOfDivisions.setTextColor(ContextCompat.getColor(holder.textViewNumberOfDivisions.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            holder.textViewNumberOfStudents.setText(String.valueOf(getNumberOfExStudents()));
            holder.textViewNumberOfStudents.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewNumberOfStudents.setTextColor(ContextCompat.getColor(
                    holder.textViewNumberOfStudents.getContext(), R.color.ColorWhite));
            holder.textViewNumberOfStudents.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                    CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            if (getNumberOfExStudents() == 0) {
                holder.textViewNumberOfStudents.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                        holder.textViewNumberOfStudents.getContext().getResources().getDimension(R.dimen.list_item_sub_heading_text_size));

                ViewGroup.LayoutParams params = holder.textViewNumberOfStudents.getLayoutParams();
                int pixels = (int) (holder.textViewNumberOfStudents.getContext().getResources().getDimension(R.dimen.list_item_abb_text_size));

                params.width = pixels;
                params.height = pixels;
                holder.textViewNumberOfStudents.setLayoutParams(params);
            } else if (getNumberOfExStudents() > 0 && getNumberOfExStudents() < 99) {
                holder.textViewNumberOfStudents.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                        holder.textViewNumberOfStudents.getContext().getResources().getDimension(R.dimen.list_item_sub_heading_text_size));

                ViewGroup.LayoutParams params = holder.textViewNumberOfStudents.getLayoutParams();
                int pixels = (int) (holder.textViewNumberOfStudents.getContext().getResources().getDimension(R.dimen.list_item_abb_text_size));

                params.width = pixels;
                params.height = pixels;
                holder.textViewNumberOfStudents.setLayoutParams(params);
            } else {
                holder.textViewNumberOfStudents.setTextSize(TypedValue.COMPLEX_UNIT_PX,
                        holder.textViewNumberOfStudents.getContext().getResources().getDimension(R.dimen.list_item_small_text_size));

                ViewGroup.LayoutParams params = holder.textViewNumberOfStudents.getLayoutParams();
                int pixels = (int) (holder.textViewNumberOfStudents.getContext().getResources().getDimension(R.dimen.list_item_abb_text_size));

                params.width = pixels;
                params.height = pixels;
                holder.textViewNumberOfStudents.setLayoutParams(params);
            }

            if (getHasExStudentClassChatRoom() > 0) {
                holder.squareLayoutHasExStudentChat.setVisibility(View.VISIBLE);
            } else {
                holder.squareLayoutHasExStudentChat.setVisibility(View.GONE);
            }

            if (getExStudentClassHasImage() > 0) {
                holder.circleImageViewYearPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewYearAbb.setVisibility(View.GONE);
                holder.textViewYearAbb.setVisibility(View.GONE);

                String imageLink = getExStudentClassImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewYearPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewYearPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewYearPic.getContext()).clear(
                            holder.circleImageViewYearPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewYearPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewYearPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewYearPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewYearPic.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewYearAbb.setVisibility(View.VISIBLE);
                holder.textViewYearAbb.setVisibility(View.VISIBLE);

                holder.textViewYearAbb.setText(getExStudentClassAbb());
                holder.textViewYearAbb.setTypeface(mTypefaceHeading);

                holder.textViewYearAbb.setBackground(ContextCompat.getDrawable(holder.textViewYearAbb.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.relativeLayoutInnerTextViewYearAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewYearAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }

            if (getHasExStudentClassChatRoom() > 0) {
                holder.squareLayoutHasExStudentChat.setVisibility(View.VISIBLE);
            } else {
                holder.squareLayoutHasExStudentChat.setVisibility(View.GONE);
            }

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewExStudentClassActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("activity_title", getExStudentClassName());
                    launchNewIntent.putExtra("ex_student_class_id", getExStudentClassId());
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if(filter != null){
                if(getExStudentClassName() != null && getExStudentClassName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewYearName, getExStudentClassName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getExStudentClassName() != null) {
            name = getExStudentClassName();
            Log.v(TAG, "filter called! " + getExStudentClassName().toLowerCase().trim().contains(constraint));
        }
        return (getExStudentClassName() != null && name.toLowerCase().trim().contains(constraint));
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private LinearLayout rootLayout;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutInnerTextViewYearAbb;
        private CircleImageView circleImageViewYearPic;
        private TextView textViewYearAbb, textViewNumberOfStudents, textViewYearName, textViewNumberOfDivisions;
        private View viewDivider;

        private SquareLayout squareLayoutHasExStudentChat;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout);

            this.relativeLayoutImageMain = view.findViewById(R.id.relative_layout_image_main);
            this.circleImageViewYearPic = view.findViewById(R.id.circle_image_view_year_pic);

            this.relativeLayoutInnerTextViewYearAbb = view.findViewById(R.id.relative_layout_inner_text_view_year_abb);
            this.textViewYearAbb = view.findViewById(R.id.text_view_year_abb);
            this.textViewNumberOfStudents = view.findViewById(R.id.text_view_number_of_students);

            this.textViewYearName = view.findViewById(R.id.text_view_year_name);
            this.textViewNumberOfDivisions = view.findViewById(R.id.text_view_number_of_divisions);

            this.squareLayoutHasExStudentChat = view.findViewById(R.id.square_layout_has_ex_student_chat);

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
        return "AlumniManagementYearSimpleItem[" + super.toString() + "]";
    }

}