package in.thinktek.aayaa.viewholder.assignment;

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
import eu.davidea.flexibleadapter.items.IHeader;
import eu.davidea.flexibleadapter.items.ISectionable;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.ui.activity.createEditView.desk.CreateEditViewAssignmentActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class AssignmentGiveSubItem extends AssignmentGiveAbstractModelItem<AssignmentGiveSubItem.ChildViewHolder>
        implements ISectionable<AssignmentGiveSubItem.ChildViewHolder, IHeader>, IFilterable<String>{

    public static final String TAG = AssignmentGiveSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public AssignmentGiveSubItem(String id) {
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
        return R.layout.list_item_assignment_give;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, List<Object> payloads) {
            try {
                holder.rootLayout.setVisibility(getRootLayout());
            }catch (Exception e){
                Log.d(TAG, "Unable to set UI");
            }

            if(holder.rootLayout.getVisibility() == View.VISIBLE){
                holder.rootLayout.setBackgroundColor(ContextCompat.getColor(holder.rootLayout.getContext(),
                        ColorProvider.ColorCardBackground()));

                holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                        ColorProvider.ColorBackground()));

                holder.textViewTitle.setText(getAssignmentTitle());
                holder.textViewTitle.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTitle.setTextColor(ContextCompat.getColor(holder.textViewTitle.getContext(),
                        ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                holder.textViewSubject.setText(getSubjectTitle());
                holder.textViewSubject.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewSubject.setTextColor(ContextCompat.getColor(holder.textViewSubject.getContext(),
                        ColorProvider.ColorPrimaryText()));

                holder.textViewDivision.setText(getSchoolDivName());
                holder.textViewDivision.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDivision.setTextColor(ContextCompat.getColor(holder.textViewDivision.getContext(),
                        ColorProvider.ColorPrimaryText()));

                if(getAssignmentHasStudentOnlineSubmission() > 0){
                    holder.textViewHasStudentSubmission.setText("Has online submission - Yes");
                }else{
                    holder.textViewHasStudentSubmission.setText("Has online submission - No");
                }
                holder.textViewHasStudentSubmission.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewHasStudentSubmission.setTextColor(ContextCompat.getColor(holder.textViewHasStudentSubmission.getContext(),
                        ColorProvider.ColorSecondaryText()));

                holder.textViewStartDate.setText("Assigned on - "+getAssignmentStartDate());
                holder.textViewStartDate.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewStartDate.setTextColor(ContextCompat.getColor(holder.textViewStartDate.getContext(),
                        ColorProvider.ColorSecondaryText()));

                int uncheckedCount = getAssignmentTotalNumberOfStudents() - getAssignmentCheckNumberOfStudents();

                holder.textViewCheckedStudentCount.setText("Checked - "+String.valueOf(getAssignmentCheckNumberOfStudents()));
                holder.textViewUnCheckedStudentCount.setText("Unchecked - "+String.valueOf(uncheckedCount));

                holder.textViewCheckedStudentCount.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewCheckedStudentCount.setTextColor(ContextCompat.getColor(holder.textViewCheckedStudentCount.getContext(),
                        R.color.ColorWhite));

                holder.textViewUnCheckedStudentCount.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewUnCheckedStudentCount.setTextColor(ContextCompat.getColor(holder.textViewUnCheckedStudentCount.getContext(),
                        R.color.ColorWhite));

                holder.textViewCheckedStudentCount.setBackground(ContextCompat.getDrawable(holder.textViewCheckedStudentCount.getContext(),R.drawable.bg_bubble_attendance_present));
                holder.textViewUnCheckedStudentCount.setBackground(ContextCompat.getDrawable(holder.textViewUnCheckedStudentCount.getContext(),R.drawable.bg_bubble_attendance_absent));

                switch (getType()){
                    case 0:{
                        /*Upcoming*/
                        holder.textViewExpiryDate.setText("Expiring in -\n\n"+getAssignmentExpiryDate());
                    }break;

                    case 1:{
                        /*Pending*/
                        holder.textViewExpiryDate.setText("Expired -\n\n"+getAssignmentExpiryDate());
                    }break;

                    case 2:{
                        /*Assigned*/
                        holder.textViewExpiryDate.setText("Expires on -\n\n"+getAssignmentExpiryDate());
                    }break;

                    case 3:{
                        /*Checked*/
                        holder.textViewExpiryDate.setText("Expired on -\n\n"+getAssignmentExpiryDate());
                    }break;
                }

                holder.textViewExpiryDate.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewExpiryDate.setTextColor(ContextCompat.getColor(holder.textViewExpiryDate.getContext(),
                        ColorProvider.ColorSecondaryText()));

                if(getSchoolDivHasImage() > 0) {
                    holder.circleImageViewDivision.setVisibility(View.VISIBLE);
                    holder.relativeLayoutDivision.setVisibility(View.VISIBLE);

                    holder.relativeLayoutOuterTextViewDivision.setVisibility(View.GONE);
                    holder.relativeLayoutInnerTextViewDivision.setVisibility(View.GONE);
                    holder.textViewAbbDivision.setVisibility(View.GONE);

                    String imageLink = getSchoolDivImageLink();

                    Log.d("JSON", "imageLink Pre " + imageLink);
                    if (imageLink == null) {
                        imageLink = "http:\\/\\/scontent-a-fra.cdninstagram.com\\/hphotos-xpf1\\/t51.2885-15\\/s306x306\\/e15\\/10665483_429615813855717_1490926670_n.jpg";
                    }

                    imageLink = getSchoolDivImageLink();
                    Log.d("JSON", "imageLink Post " + imageLink);

                    if (imageLink != null) {

                        if (imageLink.endsWith("gif")) {
                            Glide.with(holder.itemView.getContext())
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewDivision);
                        } else {
                            Glide.with(holder.itemView.getContext())
                                    .asBitmap()
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewDivision);
                        }
                    } else {
                        Glide.with(holder.circleImageViewDivision.getContext()).clear(
                                holder.circleImageViewDivision.getRootView());
                        holder.circleImageViewDivision.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }

                    holder.circleImageViewDivision.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    holder.circleImageViewDivision.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                }else{
                    holder.circleImageViewDivision.setVisibility(View.GONE);
                    holder.relativeLayoutDivision.setVisibility(View.GONE);

                    holder.relativeLayoutOuterTextViewDivision.setVisibility(View.VISIBLE);
                    holder.relativeLayoutInnerTextViewDivision.setVisibility(View.VISIBLE);
                    holder.textViewAbbDivision.setVisibility(View.VISIBLE);

                    holder.textViewAbbDivision.setText(getSchoolDivAbb());
                    holder.textViewAbbDivision.setTypeface(mTypefaceHeading);
                    holder.textViewAbbDivision.setTextColor(ContextCompat.getColor(holder.textViewAbbDivision.getContext()
                            ,R.color.ColorWhite));
                    holder.relativeLayoutInnerTextViewDivision.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewDivision.getContext(), 
                            CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                    holder.textViewAbbDivision.setBackground(ContextCompat.getDrawable(holder.textViewAbbDivision.getContext(), 
                            CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                }

                if(getSubjectHasImage() > 0) {
                    holder.circleImageViewSubject.setVisibility(View.VISIBLE);
                    holder.relativeLayoutImageViewSubject.setVisibility(View.VISIBLE);

                    holder.relativeLayoutOuterTextViewSubject.setVisibility(View.GONE);
                    holder.relativeLayoutInnerTextViewSubject.setVisibility(View.GONE);
                    holder.textViewAbbSubject.setVisibility(View.GONE);

                    String imageLink = getSubjectImageLink();

                    Log.d("JSON", "imageLink Pre " + imageLink);
                    if (imageLink == null) {
                        imageLink = "http:\\/\\/scontent-a-fra.cdninstagram.com\\/hphotos-xpf1\\/t51.2885-15\\/s306x306\\/e15\\/10665483_429615813855717_1490926670_n.jpg";
                    }

                    imageLink = getSubjectImageLink();
                    Log.d("JSON", "imageLink Post " + imageLink);

                    if (imageLink != null) {

                        if (imageLink.endsWith("gif")) {
                            Glide.with(holder.itemView.getContext())
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewSubject);
                        } else {
                            Glide.with(holder.itemView.getContext())
                                    .asBitmap()
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.circleImageViewSubject);
                        }
                    } else {
                        Glide.with(holder.circleImageViewSubject.getContext()).clear(
                                holder.circleImageViewSubject.getRootView());
                        holder.circleImageViewSubject.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }

                    holder.circleImageViewSubject.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                    holder.circleImageViewSubject.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                }else{
                    holder.circleImageViewSubject.setVisibility(View.GONE);
                    holder.relativeLayoutImageViewSubject.setVisibility(View.GONE);

                    holder.relativeLayoutOuterTextViewSubject.setVisibility(View.VISIBLE);
                    holder.relativeLayoutInnerTextViewSubject.setVisibility(View.VISIBLE);
                    holder.textViewAbbSubject.setVisibility(View.VISIBLE);

                    holder.textViewAbbSubject.setText(getSubjectAbb());
                    holder.textViewAbbSubject.setTypeface(mTypefaceHeading);
                    holder.textViewAbbSubject.setTextColor(ContextCompat.getColor(holder.textViewAbbSubject.getContext()
                            ,R.color.ColorWhite));
                    holder.relativeLayoutInnerTextViewSubject.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewSubject.getContext(),
                            CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                    holder.textViewAbbSubject.setBackground(ContextCompat.getDrawable(holder.textViewAbbSubject.getContext(),
                            CircleProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                }

                holder.itemView.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewAssignmentActivity.class);
                        launchNewIntent.putExtra("assignment_id", getAssignmentId());
                        launchNewIntent.putExtra("type", "edit");
                        launchNewIntent.putExtra("activity_title", getAssignmentTitle());
                        view.getContext().startActivity(launchNewIntent);
                        //((Activity) view.getContext()).finish();
                    }
                });
            }

            String filter = adapter.getFilter(String.class);
            if (adapter.hasFilter()) {
                Context context = holder.itemView.getContext();
                if(filter != null){
                    if(getAssignmentTitle() != null && getAssignmentTitle().toLowerCase().trim().contains(filter)) {
                        FlexibleUtils.highlightText(holder.textViewTitle, getAssignmentTitle(), adapter.getFilter(String.class),
                                context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                    }
                }
            }

    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getAssignmentTitle() != null) {
            name = getAssignmentTitle();
            Log.v(TAG, "filter called! " + getAssignmentTitle().toLowerCase().trim().contains(constraint));
        }
        return (getAssignmentTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private LinearLayout rootLayout;
        private RelativeLayout relativeLayoutMainDivision;
        private RelativeLayout relativeLayoutDivision;
        private CircleImageView circleImageViewDivision;
        private RelativeLayout relativeLayoutOuterTextViewDivision;
        private RelativeLayout relativeLayoutInnerTextViewDivision;
        private TextView textViewAbbDivision;

        private RelativeLayout relativeLayoutMainSubject;
        private RelativeLayout relativeLayoutImageViewSubject;
        private CircleImageView circleImageViewSubject;
        private RelativeLayout relativeLayoutOuterTextViewSubject;
        private RelativeLayout relativeLayoutInnerTextViewSubject;
        private TextView textViewAbbSubject;

        private TextView textViewTitle;
        private TextView textViewSubject;
        private TextView textViewDivision;
        private TextView textViewHasStudentSubmission;
        private TextView textViewStartDate;

        private TextView textViewCheckedStudentCount;
        private TextView textViewUnCheckedStudentCount;

        private TextView textViewExpiryDate;

        private View viewDivider;


        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);
            this.rootLayout = view.findViewById(R.id.root_layout);

            this.relativeLayoutMainDivision = view.findViewById(R.id.relative_layout_main_division);
            this.relativeLayoutDivision = view.findViewById(R.id.relative_layout_division);
            this.circleImageViewDivision = view.findViewById(R.id.circle_image_view_division);
            this.relativeLayoutOuterTextViewDivision = view.findViewById(R.id.relative_layout_outer_text_view_division);
            this.relativeLayoutInnerTextViewDivision = view.findViewById(R.id.relative_layout_inner_text_view_division);
            this.textViewAbbDivision = view.findViewById(R.id.text_view_abb_division);

            this.relativeLayoutMainSubject = view.findViewById(R.id.relative_layout_image_main_subject);
            this.relativeLayoutImageViewSubject = view.findViewById(R.id.relative_layout_image_view_subject);
            this.circleImageViewSubject = view.findViewById(R.id.circle_image_view_subject);
            this.relativeLayoutOuterTextViewSubject = view.findViewById(R.id.relative_layout_outer_text_view_subject);
            this.relativeLayoutInnerTextViewSubject = view.findViewById(R.id.relative_layout_inner_text_view_subject);
            this.textViewAbbSubject = view.findViewById(R.id.text_view_abb_subject);

            this.textViewTitle = view.findViewById(R.id.text_view_title);
            this.textViewSubject = view.findViewById(R.id.text_view_subject);
            this.textViewDivision = view.findViewById(R.id.text_view_division);
            this.textViewHasStudentSubmission = view.findViewById(R.id.text_view_has_student_submission);
            this.textViewStartDate = view.findViewById(R.id.text_view_start_date);

            this.textViewCheckedStudentCount = view.findViewById(R.id.text_view_checked_student_count);
            this.textViewUnCheckedStudentCount = view.findViewById(R.id.text_view_unchecked_student_count);

            this.textViewExpiryDate = view.findViewById(R.id.text_view_expiry_date);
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
        return "AssignmentGiveSubItem[" + super.toString() + "]";
    }

}