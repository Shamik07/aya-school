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
import eu.davidea.flexibleadapter.items.IHeader;
import eu.davidea.flexibleadapter.items.ISectionable;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.createEditView.alumniManagement.CreateEditViewExStudentDivisionActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class AlumniManagementBatchSubItem extends AlumniManagementBatchAbstractModelItem<AlumniManagementBatchSubItem.ChildViewHolder>
        implements ISectionable<AlumniManagementBatchSubItem.ChildViewHolder, IHeader>, IFilterable<String>{

    public static final String TAG = AlumniManagementBatchSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public AlumniManagementBatchSubItem(String id) {
        super(id);
        setDraggable(false); /// NOTICE ME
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
        return R.layout.list_item_alumni_management_batch;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position,  List<Object> payloads) {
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
            holder.textViewBatchName.setText(getExStudentDivisionName());
            holder.textViewBatchName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewBatchName.setTextColor(ContextCompat.getColor(holder.textViewBatchName.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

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

            if (getHasExStudentDivisionChatRoom() > 0) {
                holder.squareLayoutHasExStudentChat.setVisibility(View.VISIBLE);
            } else {
                holder.squareLayoutHasExStudentChat.setVisibility(View.GONE);
            }

            if (getExStudentDivisionHasImage() > 0) {
                holder.circleImageViewBatchPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewBatchAbb.setVisibility(View.GONE);
                holder.textViewBatchAbb.setVisibility(View.GONE);

                String imageLink = getExStudentDivisionImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewBatchPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewBatchPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewBatchPic.getContext()).clear(
                            holder.circleImageViewBatchPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewBatchPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewBatchPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewBatchPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewBatchPic.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewBatchAbb.setVisibility(View.VISIBLE);
                holder.textViewBatchAbb.setVisibility(View.VISIBLE);

                holder.textViewBatchAbb.setText(getExStudentDivisionAbb());
                holder.textViewBatchAbb.setTypeface(mTypefaceHeading);

                holder.textViewBatchAbb.setBackground(ContextCompat.getDrawable(holder.textViewBatchAbb.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.relativeLayoutInnerTextViewBatchAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewBatchAbb.getContext(), CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }

            if (getHasExStudentDivisionChatRoom() > 0) {
                holder.squareLayoutHasExStudentChat.setVisibility(View.VISIBLE);
            } else {
                holder.squareLayoutHasExStudentChat.setVisibility(View.GONE);
            }

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewExStudentDivisionActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("activity_title", getExStudentDivisionName());
                    launchNewIntent.putExtra("ex_student_division_id", getExStudentDivisionId());
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        }

        setAdapterPosition(holder.getAdapterPosition());

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if(filter != null){
                if(getExStudentDivisionName() != null && getExStudentDivisionName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewBatchName, getExStudentDivisionName(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getExStudentDivisionName() != null) {
            name = getExStudentDivisionName();
            Log.v(TAG, "filter called! " + getExStudentDivisionName().toLowerCase().trim().contains(constraint));
        }
        return (getExStudentDivisionName() != null && name.toLowerCase().trim().contains(constraint));
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends ExpandableViewHolder {

        private LinearLayout rootLayout;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutInnerTextViewBatchAbb;
        private CircleImageView circleImageViewBatchPic;
        private TextView textViewBatchAbb, textViewNumberOfStudents, textViewBatchName;
        private View viewDivider;

        private SquareLayout squareLayoutHasExStudentChat;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout);

            this.relativeLayoutImageMain = view.findViewById(R.id.relative_layout_image_main);
            this.circleImageViewBatchPic = view.findViewById(R.id.circle_image_view_batch_pic);

            this.relativeLayoutInnerTextViewBatchAbb = view.findViewById(R.id.relative_layout_inner_text_view_batch_abb);
            this.textViewBatchAbb = view.findViewById(R.id.text_view_batch_abb);
            this.textViewNumberOfStudents = view.findViewById(R.id.text_view_number_of_students);

            this.textViewBatchName = view.findViewById(R.id.text_view_batch_name);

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
        return "AlumniManagementBatchSubItem[" + super.toString() + "]";
    }
}