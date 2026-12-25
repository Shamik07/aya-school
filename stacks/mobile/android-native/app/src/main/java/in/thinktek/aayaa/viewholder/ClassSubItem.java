package in.thinktek.aayaa.viewholder;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_MEDIUM;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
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
import in.thinktek.aayaa.ui.activity.createEditView.CreateEditViewRequestActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ClassSubItem extends ClassAbstractModelItem<ClassSubItem.ChildViewHolder>
        implements ISectionable<ClassSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = ClassSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public ClassSubItem(String id) {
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
        return R.layout.list_item_class;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder, int position,
                               List<Object> payloads) {
        Context context = holder.itemView.getContext();
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            if (filter != null) {
                switch (getClassHeaderType().toLowerCase()) {
                    case "birthdays": {
                        if (getStudentName() != null && getStudentName().toLowerCase().trim().contains(filter)) {
                            FlexibleUtils.highlightText(holder.textViewUserName, getStudentName(),
                                    adapter.getFilter(String.class),
                                    context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                        }
                    }
                    break;

                    case "open requests":
                    case "closed requests":
                    case "open leave applications":
                    case "closed leave applications": {
                        if (getRequestTitle() != null && getRequestTitle().toLowerCase().trim().contains(filter)) {
                            FlexibleUtils.highlightText(holder.textViewClassRequestTitle, getRequestTitle(),
                                    adapter.getFilter(String.class),
                                    context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                        }
                    }
                    break;
                }
            }
        }

        try {
            holder.rootLayoutClass.setVisibility(getClassRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayoutClass.getVisibility() == View.VISIBLE) {
            holder.rootLayoutClass.setBackgroundColor(ContextCompat.getColor(holder.rootLayoutClass.getContext(),
                    ColorProvider.ColorCardBackground()));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            switch (getClassHeaderType().toLowerCase()) {
                case "birthdays": {
                    holder.rootLayoutClassBirthday.setVisibility(View.VISIBLE);
                    holder.rootLayoutClassRequest.setVisibility(View.GONE);

                    holder.textViewUserName.setText(getStudentName());
                    holder.textViewUserName.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewUserName.setTextColor(ContextCompat.getColor(holder.textViewUserName.getContext(),
                            ColorProvider.ColorPrimary(getUserSubAccountType())));

                    holder.imageViewClassBirthdayCake.setImageDrawable(ContextCompat.getDrawable(holder.imageViewClassBirthdayCake.getContext(),
                            R.drawable.ic_cake_white_24dp));
                    holder.imageViewClassBirthdayCake.setBackground(ContextCompat.getDrawable(holder.imageViewClassBirthdayCake.getContext(),
                            CircleProvider.ColorPrimary(getUserSubAccountType())));
                    holder.imageViewClassBirthdayCake.setScaleX(0.75f);
                    holder.imageViewClassBirthdayCake.setScaleY(0.75f);

                    holder.textViewRollNumber.setText(String.valueOf(getRollNumber()));
                    holder.textViewRollNumber.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewRollNumber.setTextColor(ContextCompat.getColor(holder.textViewRollNumber.getContext(),
                            R.color.ColorWhite));
                    holder.textViewRollNumber.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                            CircleProvider.ColorPrimary(getUserSubAccountType())));


                    if (getStudentHasImage() > 0) {
                        holder.circleImageViewUserPic.setVisibility(View.VISIBLE);
                        holder.relativeLayoutImageViewUserPic.setVisibility(View.VISIBLE);

                        holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.GONE);
                        holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                        holder.textViewUserAbb.setVisibility(View.GONE);

                        String imageLink = getStudentImageLink();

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
                                ColorProvider.ColorPrimary(getUserSubAccountType())));
                        holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                    } else {
                        holder.circleImageViewUserPic.setVisibility(View.GONE);
                        holder.relativeLayoutImageViewUserPic.setVisibility(View.GONE);

                        holder.relativeLayoutOuterTextViewUserAbb.setVisibility(View.VISIBLE);
                        holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                        holder.textViewUserAbb.setVisibility(View.VISIBLE);

                        holder.textViewUserAbb.setText(getStudentAbb());
                        holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                        holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewUserAbb.getContext(),
                                CircleProvider.ColorDark(getUserSubAccountType())));
                        holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(),
                                CircleProvider.ColorDark(getUserSubAccountType())));
                    }
                }break;

                case "open requests": {
                    holder.rootLayoutClassBirthday.setVisibility(View.GONE);
                    holder.rootLayoutClassRequest.setVisibility(View.VISIBLE);

                    holder.imageViewClassRequestApproved.setVisibility(View.GONE);

                    Log.d(TAG, "Reached getReplyTitle " + getReplyTitle());
                    Log.d(TAG, "Reached getCreatedByUserSubAccountType " + getCreatedByUserSubAccountType());

                    holder.textViewClassRequestTitle.setVisibility(View.VISIBLE);
                    holder.textViewClassRequestTitle.setText(getReplyTitle());
                    holder.textViewClassRequestTitle.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewClassRequestTitle.setTextColor(ContextCompat.getColor(
                            holder.textViewClassRequestTitle.getContext(),
                            ColorProvider.ColorPrimary(getCreatedByUserSubAccountType())));

                    holder.textViewClassRequestUserName.setText(getCreatedByUserName());
                    holder.textViewClassRequestUserName.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewClassRequestUserName.setTextColor(ContextCompat.getColor(
                            holder.textViewClassRequestUserName.getContext(),
                            ColorProvider.ColorPrimaryText()));

                    holder.textViewClassRequestDescription.setText("Description - " + getRequestDescription());
                    holder.textViewClassRequestDescription.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewClassRequestUserName.setTextColor(ContextCompat.getColor(
                            holder.textViewClassRequestUserName.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    holder.textViewClassRequestStartDate.setVisibility(View.GONE);
                    holder.textViewClassRequestEndDate.setVisibility(View.GONE);

                    holder.textViewClassRequestNumberOfDays.setText("Date - " + getDateCreated());
                    holder.textViewClassRequestNumberOfDays.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewClassRequestNumberOfDays.setTextColor(ContextCompat.getColor(
                            holder.textViewClassRequestNumberOfDays.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    holder.textViewDateCreatedTimeStamp.setText(getDateCreatedTimeStamp());
                    holder.textViewDateCreatedTimeStamp.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewDateCreatedTimeStamp.setTextColor(ContextCompat.getColor(
                            holder.textViewDateCreatedTimeStamp.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    if (getIsOnline() > 0) {
                        holder.textViewClassRequestUserOnline.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                                R.drawable.circle_user_available));
                    } else {
                        holder.textViewClassRequestUserOnline.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                                R.drawable.circle_user_not_available));
                    }

                    if (getCreatedByUserHasImage() > 0) {
                        holder.circleImageViewClassRequestUserPic.setVisibility(View.VISIBLE);
                        holder.relativeLayoutImageViewClassRequestUserPic.setVisibility(View.VISIBLE);

                        holder.relativeLayoutOuterTextViewRequestUserAbb.setVisibility(View.GONE);
                        holder.relativeLayoutInnerTextViewRequestUserAbb.setVisibility(View.GONE);
                        holder.textViewRequestUserAbb.setVisibility(View.GONE);

                        String imageLink = getCreatedByUserImageLink();

                        if (imageLink != null) {

                            if (imageLink.endsWith("gif")) {
                                Glide.with(holder.itemView.getContext())
                                        .load(imageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.circleImageViewClassRequestUserPic);
                            } else {
                                Glide.with(holder.itemView.getContext())
                                        .asBitmap()
                                        .load(imageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.circleImageViewClassRequestUserPic);
                            }
                        } else {
                            // make sure Glide doesn't load anything into this view until told otherwise
                            Glide.with(holder.circleImageViewClassRequestUserPic.getContext()).clear(
                                    holder.circleImageViewClassRequestUserPic.getRootView());
                            // remove the placeholder (optional); read comments below
                            holder.circleImageViewClassRequestUserPic.setImageResource(
                                    R.drawable.ic_account_circle_grey_400_24dp);
                        }

                        holder.circleImageViewClassRequestUserPic.setBorderColor(ContextCompat.getColor(holder.circleImageViewClassRequestUserPic.getContext(),
                                ColorProvider.ColorPrimary(getCreatedByUserSubAccountType())));
                        holder.circleImageViewClassRequestUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                    } else {
                        holder.circleImageViewClassRequestUserPic.setVisibility(View.GONE);
                        holder.relativeLayoutImageViewClassRequestUserPic.setVisibility(View.GONE);

                        holder.relativeLayoutOuterTextViewRequestUserAbb.setVisibility(View.VISIBLE);
                        holder.relativeLayoutInnerTextViewRequestUserAbb.setVisibility(View.VISIBLE);
                        holder.textViewRequestUserAbb.setVisibility(View.VISIBLE);

                        holder.textViewRequestUserAbb.setText(getStudentAbb());
                        holder.textViewRequestUserAbb.setTypeface(mTypefaceHeading);
                        holder.relativeLayoutInnerTextViewRequestUserAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewRequestUserAbb.getContext(),
                                CircleProvider.ColorDark(getCreatedByUserSubAccountType())));
                        holder.textViewRequestUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewRequestUserAbb.getContext(),
                                CircleProvider.ColorDark(getCreatedByUserSubAccountType())));
                    }
                }
                break;


                case "closed requests": {
                    holder.rootLayoutClassBirthday.setVisibility(View.GONE);
                    holder.rootLayoutClassRequest.setVisibility(View.VISIBLE);

                    holder.imageViewClassRequestApproved.setVisibility(View.GONE);

                    holder.textViewClassRequestTitle.setText(getReplyTitle());
                    holder.textViewClassRequestTitle.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewClassRequestTitle.setTextColor(ContextCompat.getColor(
                            holder.textViewClassRequestTitle.getContext(),
                            ColorProvider.ColorPrimary(getCreatedByUserSubAccountType())));

                    holder.textViewClassRequestUserName.setText(getCreatedByUserName());
                    holder.textViewClassRequestUserName.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewClassRequestUserName.setTextColor(ContextCompat.getColor(
                            holder.textViewClassRequestUserName.getContext(),
                            ColorProvider.ColorPrimaryText()));

                    holder.textViewClassRequestDescription.setText("Description - " + getRequestDescription());
                    holder.textViewClassRequestDescription.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewClassRequestUserName.setTextColor(ContextCompat.getColor(
                            holder.textViewClassRequestUserName.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    holder.textViewClassRequestStartDate.setVisibility(View.GONE);
                    holder.textViewClassRequestEndDate.setVisibility(View.GONE);

                    holder.textViewClassRequestNumberOfDays.setText("Date - " + getDateCreated());
                    holder.textViewClassRequestNumberOfDays.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewClassRequestNumberOfDays.setTextColor(ContextCompat.getColor(
                            holder.textViewClassRequestNumberOfDays.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    holder.textViewDateCreatedTimeStamp.setText(getDateCreatedTimeStamp());
                    holder.textViewDateCreatedTimeStamp.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewDateCreatedTimeStamp.setTextColor(ContextCompat.getColor(
                            holder.textViewDateCreatedTimeStamp.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    if (getIsOnline() > 0) {
                        holder.textViewClassRequestUserOnline.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                                R.drawable.circle_user_available));
                    } else {
                        holder.textViewClassRequestUserOnline.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                                R.drawable.circle_user_not_available));
                    }

                    if (getIsApproved() > 0) {
                        holder.imageViewClassRequestApproved.setVisibility(View.VISIBLE);
                        holder.imageViewClassRequestApproved.setImageDrawable(ContextCompat.getDrawable(holder.imageViewClassRequestApproved.getContext(),
                                R.drawable.ic_request_approved_24dp));
                    } else {
                        holder.imageViewClassRequestApproved.setVisibility(View.VISIBLE);
                        holder.imageViewClassRequestApproved.setImageDrawable(ContextCompat.getDrawable(holder.imageViewClassRequestApproved.getContext(),
                                R.drawable.ic_request_denied_24dp));
                    }

                    if (getCreatedByUserHasImage() > 0) {
                        holder.circleImageViewClassRequestUserPic.setVisibility(View.VISIBLE);
                        holder.relativeLayoutImageViewClassRequestUserPic.setVisibility(View.VISIBLE);

                        holder.relativeLayoutOuterTextViewRequestUserAbb.setVisibility(View.GONE);
                        holder.relativeLayoutInnerTextViewRequestUserAbb.setVisibility(View.GONE);
                        holder.textViewRequestUserAbb.setVisibility(View.GONE);

                        String imageLink = getCreatedByUserImageLink();

                        if (imageLink != null) {

                            if (imageLink.endsWith("gif")) {
                                Glide.with(holder.itemView.getContext())
                                        .load(imageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.circleImageViewClassRequestUserPic);
                            } else {
                                Glide.with(holder.itemView.getContext())
                                        .asBitmap()
                                        .load(imageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.circleImageViewClassRequestUserPic);
                            }
                        } else {
                            // make sure Glide doesn't load anything into this view until told otherwise
                            Glide.with(holder.circleImageViewClassRequestUserPic.getContext()).clear(
                                    holder.circleImageViewClassRequestUserPic.getRootView());
                            // remove the placeholder (optional); read comments below
                            holder.circleImageViewClassRequestUserPic.setImageResource(
                                    R.drawable.ic_account_circle_grey_400_24dp);
                        }

                        holder.circleImageViewClassRequestUserPic.setBorderColor(ContextCompat.getColor(holder.circleImageViewClassRequestUserPic.getContext(),
                                ColorProvider.ColorPrimary(getCreatedByUserSubAccountType())));
                        holder.circleImageViewClassRequestUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                    } else {
                        holder.circleImageViewClassRequestUserPic.setVisibility(View.GONE);
                        holder.relativeLayoutImageViewClassRequestUserPic.setVisibility(View.GONE);

                        holder.relativeLayoutOuterTextViewRequestUserAbb.setVisibility(View.VISIBLE);
                        holder.relativeLayoutInnerTextViewRequestUserAbb.setVisibility(View.VISIBLE);
                        holder.textViewRequestUserAbb.setVisibility(View.VISIBLE);

                        holder.textViewRequestUserAbb.setText(getStudentAbb());
                        holder.textViewRequestUserAbb.setTypeface(mTypefaceHeading);
                        holder.relativeLayoutInnerTextViewRequestUserAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewRequestUserAbb.getContext(),
                                CircleProvider.ColorDark(getCreatedByUserSubAccountType())));
                        holder.textViewRequestUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewRequestUserAbb.getContext(),
                                CircleProvider.ColorDark(getCreatedByUserSubAccountType())));
                    }
                }
                break;

                case "open leave applications": {
                    holder.rootLayoutClassBirthday.setVisibility(View.GONE);
                    holder.rootLayoutClassRequest.setVisibility(View.VISIBLE);

                    holder.imageViewClassRequestApproved.setVisibility(View.GONE);

                    holder.textViewClassRequestTitle.setText(getReplyTitle());
                    holder.textViewClassRequestTitle.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewClassRequestTitle.setTextColor(ContextCompat.getColor(
                            holder.textViewClassRequestTitle.getContext(),
                            ColorProvider.ColorPrimary(getCreatedByUserSubAccountType())));

                    holder.textViewClassRequestUserName.setText(getCreatedByUserName());
                    holder.textViewClassRequestUserName.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewClassRequestUserName.setTextColor(ContextCompat.getColor(
                            holder.textViewClassRequestUserName.getContext(),
                            ColorProvider.ColorPrimaryText()));

                    holder.textViewClassRequestDescription.setText("Date - " + getDateCreated());
                    holder.textViewClassRequestDescription.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewClassRequestUserName.setTextColor(ContextCompat.getColor(
                            holder.textViewClassRequestUserName.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    holder.textViewClassRequestStartDate.setVisibility(View.GONE);
                    holder.textViewClassRequestEndDate.setVisibility(View.GONE);

                    holder.textViewClassRequestStartDate.setText("From - " + getStartDate());
                    holder.textViewClassRequestStartDate.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewClassRequestStartDate.setTextColor(ContextCompat.getColor(
                            holder.textViewClassRequestStartDate.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    holder.textViewClassRequestEndDate.setText("To - " + getEndDate());
                    holder.textViewClassRequestEndDate.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewClassRequestEndDate.setTextColor(ContextCompat.getColor(
                            holder.textViewClassRequestEndDate.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    holder.textViewClassRequestNumberOfDays.setText("Number of days - " + getNumberOfDays());
                    holder.textViewClassRequestNumberOfDays.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewClassRequestNumberOfDays.setTextColor(ContextCompat.getColor(
                            holder.textViewClassRequestNumberOfDays.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    holder.textViewDateCreatedTimeStamp.setText(getDateCreatedTimeStamp());
                    holder.textViewDateCreatedTimeStamp.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewDateCreatedTimeStamp.setTextColor(ContextCompat.getColor(
                            holder.textViewDateCreatedTimeStamp.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    if (getIsOnline() > 0) {
                        holder.textViewClassRequestUserOnline.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                                R.drawable.circle_user_available));
                    } else {
                        holder.textViewClassRequestUserOnline.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                                R.drawable.circle_user_not_available));
                    }

                    if (getCreatedByUserHasImage() > 0) {
                        holder.circleImageViewClassRequestUserPic.setVisibility(View.VISIBLE);
                        holder.relativeLayoutImageViewClassRequestUserPic.setVisibility(View.VISIBLE);

                        holder.relativeLayoutOuterTextViewRequestUserAbb.setVisibility(View.GONE);
                        holder.relativeLayoutInnerTextViewRequestUserAbb.setVisibility(View.GONE);
                        holder.textViewRequestUserAbb.setVisibility(View.GONE);

                        String imageLink = getCreatedByUserImageLink();

                        Log.d("JSON", "imageLink Pre " + imageLink);
                        if (imageLink == null) {
                            imageLink = "http:\\/\\/scontent-a-fra.cdninstagram.com\\/hphotos-xpf1\\/t51.2885-15\\/s306x306\\/e15\\/10665483_429615813855717_1490926670_n.jpg";
                        }

                        imageLink = getCreatedByUserImageLink();
                        Log.d("JSON", "imageLink Post " + imageLink);

                        if (imageLink != null) {

                            if (imageLink.endsWith("gif")) {
                                Glide.with(holder.itemView.getContext())
                                        .load(imageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.circleImageViewClassRequestUserPic);
                            } else {
                                Glide.with(holder.itemView.getContext())
                                        .asBitmap()
                                        .load(imageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.circleImageViewClassRequestUserPic);
                            }
                        } else {
                            // make sure Glide doesn't load anything into this view until told otherwise
                            Glide.with(holder.circleImageViewClassRequestUserPic.getContext()).clear(
                                    holder.circleImageViewClassRequestUserPic.getRootView());
                            // remove the placeholder (optional); read comments below
                            holder.circleImageViewClassRequestUserPic.setImageResource(
                                    R.drawable.ic_account_circle_grey_400_24dp);
                        }

                        holder.circleImageViewClassRequestUserPic.setBorderColor(ContextCompat.getColor(holder.circleImageViewClassRequestUserPic.getContext(),
                                ColorProvider.ColorPrimary(getCreatedByUserSubAccountType())));
                        holder.circleImageViewClassRequestUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                    } else {
                        holder.circleImageViewClassRequestUserPic.setVisibility(View.GONE);
                        holder.relativeLayoutImageViewClassRequestUserPic.setVisibility(View.GONE);

                        holder.relativeLayoutOuterTextViewRequestUserAbb.setVisibility(View.VISIBLE);
                        holder.relativeLayoutInnerTextViewRequestUserAbb.setVisibility(View.VISIBLE);
                        holder.textViewRequestUserAbb.setVisibility(View.VISIBLE);

                        holder.textViewRequestUserAbb.setText(getStudentAbb());
                        holder.textViewRequestUserAbb.setTypeface(mTypefaceHeading);
                        holder.relativeLayoutInnerTextViewRequestUserAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewRequestUserAbb.getContext(),
                                CircleProvider.ColorDark(getCreatedByUserSubAccountType())));
                        holder.textViewRequestUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewRequestUserAbb.getContext(),
                                CircleProvider.ColorDark(getCreatedByUserSubAccountType())));
                    }
                }
                break;

                case "closed leave applications": {
                    holder.rootLayoutClassBirthday.setVisibility(View.GONE);
                    holder.rootLayoutClassRequest.setVisibility(View.VISIBLE);

                    holder.imageViewClassRequestApproved.setVisibility(View.VISIBLE);

                    holder.textViewClassRequestTitle.setText(getReplyTitle());
                    holder.textViewClassRequestTitle.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewClassRequestTitle.setTextColor(ContextCompat.getColor(
                            holder.textViewClassRequestTitle.getContext(),
                            ColorProvider.ColorPrimary(getCreatedByUserSubAccountType())));

                    holder.textViewClassRequestUserName.setText(getCreatedByUserName());
                    holder.textViewClassRequestUserName.setTypeface(AppConstants.mTypefaceHeading);
                    holder.textViewClassRequestUserName.setTextColor(ContextCompat.getColor(
                            holder.textViewClassRequestUserName.getContext(),
                            ColorProvider.ColorPrimaryText()));

                    holder.textViewClassRequestDescription.setText("Date - " + getDateCreated());
                    holder.textViewClassRequestDescription.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewClassRequestUserName.setTextColor(ContextCompat.getColor(
                            holder.textViewClassRequestUserName.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    holder.textViewClassRequestStartDate.setVisibility(View.GONE);
                    holder.textViewClassRequestEndDate.setVisibility(View.GONE);

                    holder.textViewClassRequestStartDate.setText("From - " + getStartDate());
                    holder.textViewClassRequestStartDate.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewClassRequestStartDate.setTextColor(ContextCompat.getColor(
                            holder.textViewClassRequestStartDate.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    holder.textViewClassRequestEndDate.setText("To - " + getEndDate());
                    holder.textViewClassRequestEndDate.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewClassRequestEndDate.setTextColor(ContextCompat.getColor(
                            holder.textViewClassRequestEndDate.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    holder.textViewClassRequestNumberOfDays.setText("Number of days - " + getNumberOfDays());
                    holder.textViewClassRequestNumberOfDays.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewClassRequestNumberOfDays.setTextColor(ContextCompat.getColor(
                            holder.textViewClassRequestNumberOfDays.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    holder.textViewDateCreatedTimeStamp.setText(getDateCreatedTimeStamp());
                    holder.textViewDateCreatedTimeStamp.setTypeface(AppConstants.mTypefaceSubHeading);
                    holder.textViewDateCreatedTimeStamp.setTextColor(ContextCompat.getColor(
                            holder.textViewDateCreatedTimeStamp.getContext(),
                            ColorProvider.ColorSecondaryText()));

                    if (getIsApproved() > 0) {
                        holder.imageViewClassRequestApproved.setVisibility(View.VISIBLE);
                        holder.imageViewClassRequestApproved.setImageDrawable(ContextCompat.getDrawable(holder.imageViewClassRequestApproved.getContext(),
                                R.drawable.ic_request_approved_24dp));
                    } else {
                        holder.imageViewClassRequestApproved.setVisibility(View.VISIBLE);
                        holder.imageViewClassRequestApproved.setImageDrawable(ContextCompat.getDrawable(holder.imageViewClassRequestApproved.getContext(),
                                R.drawable.ic_request_denied_24dp));
                    }

                    if (getIsOnline() > 0) {
                        holder.textViewClassRequestUserOnline.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                                R.drawable.circle_user_available));
                    } else {
                        holder.textViewClassRequestUserOnline.setBackground(ContextCompat.getDrawable(holder.itemView.getContext(),
                                R.drawable.circle_user_not_available));
                    }

                    if (getCreatedByUserHasImage() > 0) {
                        holder.circleImageViewClassRequestUserPic.setVisibility(View.VISIBLE);
                        holder.relativeLayoutImageViewClassRequestUserPic.setVisibility(View.VISIBLE);

                        holder.relativeLayoutOuterTextViewRequestUserAbb.setVisibility(View.GONE);
                        holder.relativeLayoutInnerTextViewRequestUserAbb.setVisibility(View.GONE);
                        holder.textViewRequestUserAbb.setVisibility(View.GONE);

                        String imageLink = getCreatedByUserImageLink();

                        if (imageLink != null) {

                            if (imageLink.endsWith("gif")) {
                                Glide.with(holder.itemView.getContext())
                                        .load(imageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.circleImageViewClassRequestUserPic);
                            } else {
                                Glide.with(holder.itemView.getContext())
                                        .asBitmap()
                                        .load(imageLink)
                                        .apply(new RequestOptions()
                                                .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                .fitCenter())
                                        .into(holder.circleImageViewClassRequestUserPic);
                            }
                        } else {
                            // make sure Glide doesn't load anything into this view until told otherwise
                            Glide.with(holder.circleImageViewClassRequestUserPic.getContext()).clear(
                                    holder.circleImageViewClassRequestUserPic.getRootView());
                            // remove the placeholder (optional); read comments below
                            holder.circleImageViewClassRequestUserPic.setImageResource(
                                    R.drawable.ic_account_circle_grey_400_24dp);
                        }

                        holder.circleImageViewClassRequestUserPic.setBorderColor(ContextCompat.getColor(holder.circleImageViewClassRequestUserPic.getContext(),
                                ColorProvider.ColorPrimary(getCreatedByUserSubAccountType())));
                        holder.circleImageViewClassRequestUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
                    } else {
                        holder.circleImageViewClassRequestUserPic.setVisibility(View.GONE);
                        holder.relativeLayoutImageViewClassRequestUserPic.setVisibility(View.GONE);

                        holder.relativeLayoutOuterTextViewRequestUserAbb.setVisibility(View.VISIBLE);
                        holder.relativeLayoutInnerTextViewRequestUserAbb.setVisibility(View.VISIBLE);
                        holder.textViewRequestUserAbb.setVisibility(View.VISIBLE);

                        holder.textViewRequestUserAbb.setText(getStudentAbb());
                        holder.textViewRequestUserAbb.setTypeface(mTypefaceHeading);
                        holder.relativeLayoutInnerTextViewRequestUserAbb.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewRequestUserAbb.getContext(),
                                CircleProvider.ColorDark(getCreatedByUserSubAccountType())));
                        holder.textViewRequestUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewRequestUserAbb.getContext(),
                                CircleProvider.ColorDark(getCreatedByUserSubAccountType())));
                    }
                }
                break;
            }
        }

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                switch (getClassHeaderType().toLowerCase()) {
                    case "birthdays": {
                        /*Contacts activity*/
                    }
                    break;

                    case "open requests":
                    case "closed requests": {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewRequestActivity.class);
                        launchNewIntent.putExtra("type", "edit");
                        launchNewIntent.putExtra("request_type", "class_teacher");
                        launchNewIntent.putExtra("activity_title", getRequestTitle());
                        launchNewIntent.putExtra("request_id", getRequestClassTeacherId());
                        view.getContext().startActivity(launchNewIntent);
                    }
                    break;

                    case "open leave applications":
                    case "closed leave applications": {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewRequestActivity.class);
                        launchNewIntent.putExtra("type", "edit");
                        launchNewIntent.putExtra("request_type", "student_leave_application");
                        launchNewIntent.putExtra("activity_title", getRequestTitle());
                        launchNewIntent.putExtra("request_id", getRequestClassTeacherId());
                        view.getContext().startActivity(launchNewIntent);
                    }
                    break;
                }

            }
        });
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        switch (getClassHeaderType().toLowerCase()) {
            case "birthdays": {
                if (getStudentName() != null) {
                    name = getStudentName();
                    Log.v(TAG, "filter called! " + getStudentName().toLowerCase().trim().contains(constraint));
                }
            }
            break;

            case "open requests":
            case "closed requests":
            case "open leave applications":
            case "closed leave applications": {
                if (getRequestTitle() != null) {
                    name = getRequestTitle();
                    Log.v(TAG, "filter called! " + getRequestTitle().toLowerCase().trim().contains(constraint));
                }
            }
            break;
        }
        return (name != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private TextView textViewClassRequestUserName, textViewClassRequestTitle, textViewClassRequestUserOnline;
        private CircleImageView circleImageViewClassRequestUserPic;
        private ImageView imageViewClassRequestApproved;
        private LinearLayout rootLayoutClass, rootLayoutClassBirthday, rootLayoutClassRequest;

        private RelativeLayout relativeLayoutImageMain, relativeLayoutImageViewUserPic, relativeLayoutOuterTextViewUserAbb,
                relativeLayoutInnerTextViewUserAbb;
        private CircleImageView circleImageViewUserPic;
        private TextView textViewUserAbb, textViewRollNumber, textViewUserName;
        private ImageView imageViewClassBirthdayCake;

        private RelativeLayout relativeLayoutImageViewClassRequestUserPic, relativeLayoutOuterTextViewRequestUserAbb,
                relativeLayoutInnerTextViewRequestUserAbb;
        private TextView textViewRequestUserAbb, textViewClassRequestStartDate, textViewClassRequestEndDate,
                textViewClassRequestNumberOfDays, textViewClassRequestDescription, textViewDateCreatedTimeStamp;

        private View viewDivider;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);
            this.rootLayoutClass = view.findViewById(R.id.root_layout_class);


            this.rootLayoutClassRequest = view.findViewById(R.id.linear_layout_class_request_main);
            this.relativeLayoutImageViewClassRequestUserPic = view.findViewById(R.id.relative_layout_image_view_request_user_pic);
            this.circleImageViewClassRequestUserPic = view.findViewById(R.id.circle_image_view_request_user_pic);

            this.relativeLayoutOuterTextViewRequestUserAbb = view.findViewById(R.id.relative_layout_outer_text_view_request_user_abb);
            this.relativeLayoutInnerTextViewRequestUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_request_user_abb);
            this.textViewRequestUserAbb = view.findViewById(R.id.text_view_request_user_abb);
            this.textViewClassRequestUserOnline = view.findViewById(R.id.text_view_user_online);

            this.textViewClassRequestUserName = view.findViewById(R.id.text_view_user_name);
            this.textViewClassRequestTitle = view.findViewById(R.id.text_view_request_title);
            this.textViewClassRequestStartDate = view.findViewById(R.id.text_view_start_date);
            this.textViewClassRequestEndDate = view.findViewById(R.id.text_view_end_date);
            this.textViewClassRequestNumberOfDays = view.findViewById(R.id.text_view_number_of_days);
            this.textViewClassRequestDescription = view.findViewById(R.id.text_view_request_description);

            this.imageViewClassRequestApproved = view.findViewById(R.id.image_view_class_request_approved);
            this.textViewDateCreatedTimeStamp = view.findViewById(R.id.text_view_date_created);


            this.rootLayoutClassBirthday = view.findViewById(R.id.linear_layout_class_birthday_main);
            this.relativeLayoutImageMain = view.findViewById(R.id.relative_layout_image_main);

            this.relativeLayoutImageViewUserPic = view.findViewById(R.id.relative_layout_image_view_user_pic);
            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_user_pic);

            this.relativeLayoutOuterTextViewUserAbb = view.findViewById(R.id.relative_layout_outer_text_view_user_abb);
            this.relativeLayoutInnerTextViewUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_user_abb);
            this.textViewUserAbb = view.findViewById(R.id.text_view_user_abb);

            this.textViewRollNumber = view.findViewById(R.id.text_view_roll_number);
            this.imageViewClassBirthdayCake = view.findViewById(R.id.image_view_class_birthday_cake);

            this.textViewUserName = view.findViewById(R.id.text_view_class_birthday_user_name);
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
        return "ClassSubItem[" + super.toString() + "]";
    }

}