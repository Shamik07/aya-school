package in.thinktek.aayaa.viewholder.desk.achievement;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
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
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.createEditView.desk.CreateEditViewAchievementActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class AchievementMyTeacherSchoolSubItem extends AchievementMyTeacherSchoolAbstractModelItem<AchievementMyTeacherSchoolSubItem.ChildViewHolder>
        implements ISectionable<AchievementMyTeacherSchoolSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = AchievementMyTeacherSchoolSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public AchievementMyTeacherSchoolSubItem(String id) {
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
        return R.layout.list_item_achievement_school_teacher;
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
                if (getAchievementTitle() != null && getAchievementTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewUserName, getAchievementTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        try {
            holder.cardViewAchievement.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewAchievement.getVisibility() == View.VISIBLE) {
            holder.cardViewAchievement.setCardBackgroundColor(ContextCompat.getColor(holder.cardViewAchievement.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewAchievement.setRadius(holder.cardViewAchievement.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewAchievement.setCardElevation(holder.cardViewAchievement.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewAchievement.setUseCompatPadding(false);


            holder.textViewUserName.setText(getAchievementAwardedBy());
            holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                    ColorProvider.ColorUserPrimaryText(getStudentUserSubAccountType())));

            holder.textViewTitle.setText(getAchievementTitle());
            holder.textViewTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTitle.setTextColor(ContextCompat.getColor(holder.textViewTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            if (getAchievementHasImage() > 0) {
                holder.squareLayoutPicAchievement.setVisibility(View.VISIBLE);
                holder.imageViewPicAchievement.setVisibility(View.VISIBLE);

                String imageLink = getAchievementImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewPicAchievement);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewPicAchievement);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.imageViewPicAchievement.getContext()).clear(
                            holder.imageViewPicAchievement.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.imageViewPicAchievement.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

            } else {
                holder.squareLayoutPicAchievement.setVisibility(View.GONE);
                holder.imageViewPicAchievement.setVisibility(View.GONE);
            }


            if (getStudentUserHasImage() > 0) {
                holder.relativeLayoutCircleImageViewUser.setVisibility(View.VISIBLE);
                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutOuterTextViewAbbUser.setVisibility(View.GONE);
                holder.relativeLayoutInnerTextViewAbbUser.setVisibility(View.GONE);
                holder.textViewUserAbbStudent.setVisibility(View.GONE);

                String imageLink = getStudentUserImageLink();
                if (imageLink != null) {
                    if (imageLink.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewUserPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(imageLink)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.circleImageViewUserPic);
                    }
                } else {
                    // make sure Glide doesn't load anything into this view until told otherwise
                    Glide.with(holder.circleImageViewUserPic.getContext()).clear(
                            holder.circleImageViewUserPic.getRootView());
                    // remove the placeholder (optional); read comments below
                    holder.circleImageViewUserPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                holder.circleImageViewUserPic.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(),
                        ColorProvider.ColorPrimary(getStudentUserSubAccountType())));
                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.relativeLayoutCircleImageViewUser.setVisibility(View.GONE);
                holder.circleImageViewUserPic.setVisibility(View.GONE);

                holder.relativeLayoutOuterTextViewAbbUser.setVisibility(View.VISIBLE);
                holder.relativeLayoutInnerTextViewAbbUser.setVisibility(View.VISIBLE);
                holder.textViewUserAbbStudent.setVisibility(View.VISIBLE);

                holder.textViewUserAbbStudent.setText(getStudentUserAbb());
                holder.textViewUserAbbStudent.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewUserAbbStudent.setTextColor(ContextCompat.getColor(holder.textViewUserAbbStudent.getContext(),
                        R.color.ColorWhite));

                holder.relativeLayoutInnerTextViewAbbUser.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                        CircleProvider.ColorDark(getStudentUserSubAccountType())));
                holder.textViewUserAbbStudent.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                        CircleProvider.ColorPrimary(getStudentUserSubAccountType())));
            }

            holder.textViewClassDivision.setText(getClassDivisionTag());
            holder.textViewClassDivision.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewClassDivision.setTextColor(ContextCompat.getColor(holder.textViewClassDivision.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewRollNumberStudent.setText(getStudentRollNumber());
            holder.textViewRollNumberStudent.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewRollNumberStudent.setTextColor(ContextCompat.getColor(holder.textViewRollNumberStudent.getContext(),
                    R.color.ColorWhite));

            holder.textViewPoints.setText("Points - " + getAchievementPoints());
            holder.textViewPoints.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewPoints.setTextColor(ContextCompat.getColor(holder.textViewPoints.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewDescription.setText(getAchievementDescription());
            holder.textViewDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDescription.setTextColor(ContextCompat.getColor(holder.textViewDescription.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if (getIsAwarded() > 0) {
                holder.relativeLayoutUserImageMain.setVisibility(View.VISIBLE);
                holder.textViewUserName.setVisibility(View.VISIBLE);
            } else {
                holder.relativeLayoutUserImageMain.setVisibility(View.GONE);
                holder.textViewUserName.setVisibility(View.GONE);
            }

            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewAchievementActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("activity_title", getAchievementTitle());
                    launchNewIntent.putExtra("achievement_id", getAchievementId());
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getAchievementTitle() != null) {
            name = getAchievementTitle();
            Log.v(TAG, "filter called! " + getAchievementTitle().toLowerCase().trim().contains(constraint));
        }
        return (getAchievementTitle() != null && name.toLowerCase().trim().contains(constraint));

    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private TextView textViewUserAbbStudent, textViewUserName, textViewClassDivision, textViewPoints;
        private TextView textViewDescription, textViewRollNumberStudent, textViewTitle;
        private CircleImageView circleImageViewUserPic;
        private ImageView imageViewPicAchievement;
        private RelativeLayout relativeLayoutCircleImageViewUser, relativeLayoutOuterTextViewAbbUser,
                relativeLayoutInnerTextViewAbbUser, relativeLayoutUserImageMain;
        public Context mContext;
        private CardView cardViewAchievement;
        private SquareLayout squareLayoutPicAchievement;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();

            this.cardViewAchievement = view.findViewById(R.id.root_layout);

            this.textViewTitle = view.findViewById(R.id.text_view_title);

            this.squareLayoutPicAchievement = view.findViewById(R.id.square_layout_pic_achievement);
            this.imageViewPicAchievement = view.findViewById(R.id.image_view_pic_achievement);

            this.relativeLayoutUserImageMain = view.findViewById(R.id.relative_layout_user_image_main);

            this.relativeLayoutCircleImageViewUser = view.findViewById(R.id.relative_layout_circle_image_view_user_student);
            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_user_pic_student);

            this.relativeLayoutOuterTextViewAbbUser = view.findViewById(R.id.relative_layout_outer_text_view_user_abb_student);
            this.relativeLayoutInnerTextViewAbbUser = view.findViewById(R.id.relative_layout_inner_text_view_user_abb_student);
            this.textViewUserAbbStudent = view.findViewById(R.id.text_view_user_abb_student);

            this.textViewRollNumberStudent = view.findViewById(R.id.text_view_roll_number_student);

            this.textViewUserName = view.findViewById(R.id.text_view_user_name);
            this.textViewClassDivision = view.findViewById(R.id.text_view_class_division);
            this.textViewPoints = view.findViewById(R.id.text_view_points);
            this.textViewDescription = view.findViewById(R.id.text_view_description);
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
        return "AchievementMyTeacherSchoolSubItem[" + super.toString() + "]";
    }

}