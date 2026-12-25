package in.thinktek.aayaa.viewholder.tAndA;

import static in.thinktek.aayaa.tools.AppConstants.CIRCLE_STROKE_SMALL;
import static in.thinktek.aayaa.tools.AppConstants.TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO;
import static in.thinktek.aayaa.tools.AppConstants.TIMETABLE_VIEW_LECTURE_PROGRESS;
import static in.thinktek.aayaa.tools.AppConstants.USER_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Intent;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.snackbar.Snackbar;
import com.mikhaellopez.circularfillableloaders.CircularFillableLoaders;

import java.util.List;

import de.hdodenhof.circleimageview.CircleImageView;
import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.flexibleadapter.items.IHeader;
import eu.davidea.flexibleadapter.items.ISectionable;
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.lists.tAndA.TandATimetableLecturesModel;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.CircleProvider;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.UserProfileViewActivity;
import in.thinktek.aayaa.ui.activity.createEditView.desk.CreateEditViewSessionActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class TandATimetableSubItem extends TandATimetableAbstractModelItem<TandATimetableSubItem.ChildViewHolder>
        implements ISectionable<TandATimetableSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = TandATimetableSubItem.class.getSimpleName();
    private Snackbar snackbar;

    private IHeader header;

    public TandATimetableSubItem(String id) {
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
        return R.layout.list_item_t_and_a_timetable;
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
            holder.linearLayoutRootLayoutTandATimetable.setVisibility(gettAndATimetableRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.linearLayoutRootLayoutTandATimetable.getVisibility() == View.VISIBLE) {
            holder.linearLayoutRootLayoutTandATimetable.setBackgroundColor(
                    ContextCompat.getColor(holder.linearLayoutRootLayoutTandATimetable.getContext(),
                            ColorProvider.ColorCardBackground()));

            holder.viewDivider.setBackgroundColor(ContextCompat.getColor(holder.viewDivider.getContext(),
                    ColorProvider.ColorBackground()));

            if (getIsAHoliday() > 0) {
                holder.linearLayoutMainHoliday.setVisibility(View.VISIBLE);
                holder.squareLayoutImageHoliday.setVisibility(View.VISIBLE);
                holder.linearLayoutLectureNumberMain.setVisibility(View.GONE);
                holder.linearLayoutLectureAbbMain.setVisibility(View.GONE);
                holder.linearLayoutLectureImageMain.setVisibility(View.GONE);
                holder.buttonHasLectureChat.setVisibility(View.GONE);

                if (getHolidayHasImage() > 0) {
                    holder.relativeLayoutHasImageHoliday.setVisibility(View.VISIBLE);

                    LinearLayout.LayoutParams params = (LinearLayout.LayoutParams)
                            holder.relativeLayoutHasImageHoliday.getLayoutParams();
                    params.weight = 1.4f;
                    holder.relativeLayoutHasImageHoliday.setLayoutParams(params);

                    LinearLayout.LayoutParams paramsTwo = (LinearLayout.LayoutParams)
                            holder.linearLayoutMainDescriptionHoliday.getLayoutParams();
                    paramsTwo.weight = 2.6f;
                    holder.linearLayoutMainDescriptionHoliday.setLayoutParams(paramsTwo);

                    String imageLink = getHolidayImageLink();
                    Log.d("JSON", "imageLink Pre " + imageLink);
                    imageLink = getHolidayImageLink();
                    Log.d("JSON", "imageLink Post " + imageLink);

                    if (imageLink != null) {
                        if (imageLink.endsWith("gif")) {
                            Glide.with(holder.itemView.getContext())
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.imageViewImageHoliday);
                        } else {
                            Glide.with(holder.itemView.getContext())
                                    .asBitmap()
                                    .load(imageLink)
                                    .apply(new RequestOptions()
                                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                            .fitCenter())
                                    .into(holder.imageViewImageHoliday);
                        }
                    } else {
                        // make sure Glide doesn't load anything into this view until told otherwise
                        Glide.with(holder.imageViewImageHoliday.getContext()).clear(
                                holder.imageViewImageHoliday.getRootView());
                        // remove the placeholder (optional); read comments below
                        holder.imageViewImageHoliday.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                    }

                } else {
                    holder.relativeLayoutHasImageHoliday.setVisibility(View.GONE);
                    LinearLayout.LayoutParams params = (LinearLayout.LayoutParams)
                            holder.relativeLayoutHasImageHoliday.getLayoutParams();
                    params.weight = 0f;
                    holder.relativeLayoutHasImageHoliday.setLayoutParams(params);

                    LinearLayout.LayoutParams paramsTwo = (LinearLayout.LayoutParams)
                            holder.linearLayoutMainDescriptionHoliday.getLayoutParams();
                    paramsTwo.weight = 4f;
                    holder.linearLayoutMainDescriptionHoliday.setLayoutParams(paramsTwo);
                }

                holder.textViewHeadingHolidayToday.setText("Holiday Today !");
                holder.textViewHeadingHolidayToday.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewHeadingHolidayToday.setTextColor(ContextCompat.getColor(holder.textViewHeadingHolidayToday.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                holder.textViewTitleHoliday.setText(getHolidayTitle());
                holder.textViewTitleHoliday.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewTitleHoliday.setTextColor(ContextCompat.getColor(holder.textViewTitleHoliday.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                holder.textViewStartDateHoliday.setText("From - " + getHolidayFrom());
                holder.textViewStartDateHoliday.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewStartDateHoliday.setTextColor(ContextCompat.getColor(holder.textViewStartDateHoliday.getContext(), ColorProvider.ColorPrimaryText()));

                holder.textViewEndDateHoliday.setText("To - " + getHolidayTo());
                holder.textViewEndDateHoliday.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewEndDateHoliday.setTextColor(ContextCompat.getColor(holder.textViewEndDateHoliday.getContext(), ColorProvider.ColorPrimaryText()));

                holder.textViewDescriptionHoliday.setText("Description - " + getHolidayDescription());
                holder.textViewDescriptionHoliday.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewDescriptionHoliday.setTextColor(ContextCompat.getColor(holder.textViewEndDateHoliday.getContext(), ColorProvider.ColorSecondaryText()));

            } else {
                holder.linearLayoutMainHoliday.setVisibility(View.GONE);
                holder.squareLayoutImageHoliday.setVisibility(View.GONE);
                holder.linearLayoutLectureNumberMain.setVisibility(View.VISIBLE);
                holder.linearLayoutLectureAbbMain.setVisibility(View.VISIBLE);
                holder.linearLayoutLectureImageMain.setVisibility(View.VISIBLE);
                holder.buttonHasLectureChat.setVisibility(View.GONE);

                switch (gettAndANumberOfLectures()) {
                    case 0: {
                        holder.linearLayoutLectureNumberMain.setVisibility(View.GONE);
                        holder.linearLayoutLectureAbbMain.setVisibility(View.GONE);
                        holder.linearLayoutLectureImageMain.setVisibility(View.GONE);
                    }
                    break;

                    case 1: {
                        holder.linearLayoutLectureNumberMain.setVisibility(View.VISIBLE);
                        holder.linearLayoutLectureAbbMain.setVisibility(View.VISIBLE);
                        holder.linearLayoutLectureImageMain.setVisibility(View.VISIBLE);

                        List<TandATimetableLecturesModel> tandATimetableLecturesModel = gettAndATimetableLecturesModel();
                        TandATimetableLecturesModel modelLecture1 = tandATimetableLecturesModel.get(0);

                        holder.textViewLectureNumber1.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber2.setVisibility(View.GONE);
                        holder.textViewLectureNumber3.setVisibility(View.GONE);
                        holder.textViewLectureNumber4.setVisibility(View.GONE);
                        holder.textViewLectureNumber5.setVisibility(View.GONE);
                        holder.textViewLectureNumber6.setVisibility(View.GONE);
                        holder.textViewLectureNumber7.setVisibility(View.GONE);
                        holder.textViewLectureNumber8.setVisibility(View.GONE);

                        holder.relativeLayoutLectureAbb1.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb2.setVisibility(View.GONE);
                        holder.relativeLayoutLectureAbb3.setVisibility(View.GONE);
                        holder.relativeLayoutLectureAbb4.setVisibility(View.GONE);
                        holder.relativeLayoutLectureAbb5.setVisibility(View.GONE);
                        holder.relativeLayoutLectureAbb6.setVisibility(View.GONE);
                        holder.relativeLayoutLectureAbb7.setVisibility(View.GONE);
                        holder.relativeLayoutLectureAbb8.setVisibility(View.GONE);

                        holder.relativeLayoutLectureUserImageMain1.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain2.setVisibility(View.GONE);
                        holder.relativeLayoutLectureUserImageMain3.setVisibility(View.GONE);
                        holder.relativeLayoutLectureUserImageMain4.setVisibility(View.GONE);
                        holder.relativeLayoutLectureUserImageMain5.setVisibility(View.GONE);
                        holder.relativeLayoutLectureUserImageMain6.setVisibility(View.GONE);
                        holder.relativeLayoutLectureUserImageMain7.setVisibility(View.GONE);
                        holder.relativeLayoutLectureUserImageMain8.setVisibility(View.GONE);

                        holder.circularFillableLoadersLectureAbb1.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb1.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb1.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);

                        holder.textViewLectureNumber1.setText(modelLecture1.getLectureNumber());
                        holder.textViewLectureNumber1.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureAbb1.setText(modelLecture1.getSubjectAbb());
                        holder.textViewLectureAbb1.setTypeface(AppConstants.mTypefaceHeading);

                        holder.circularFillableLoadersLectureAbb1.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb1.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb1.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);

                        final int lectureSessionId = modelLecture1.getLectureSessionId();
                        final String teacherDivisionTag = modelLecture1.getTeacherDivisionTag();

                        switch (modelLecture1.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb1.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), R.color.ColorWhite));
                                if (modelLecture1.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionId,teacherDivisionTag);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionId,teacherDivisionTag);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionId,teacherDivisionTag);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }


                        if (modelLecture1.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage1.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage1.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb1.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb1.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb1.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb1.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionId);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTag);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture1.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage1.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage1.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb1.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb1.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb1.setVisibility(View.GONE);

                                String imageLink = modelLecture1.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "http:\\/\\/scontent-a-fra.cdninstagram.com\\/hphotos-xpf1\\/t51.2885-15\\/s306x306\\/e15\\/10665483_429615813855717_1490926670_n.jpg";
                                }
                                imageLink = modelLecture1.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage1);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage1);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage1.getContext()).clear(
                                            holder.circleImageViewLectureUserImage1.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage1.setImageResource(
                                            R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage1.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage1.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture1.getTeacherContactId();
                                holder.circleImageViewLectureUserImage1.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage1.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage1.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb1.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb1.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb1.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb1.setText(modelLecture1.getTeacherAbb());
                                holder.textViewLectureUserAbb1.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb1.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb1.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb1.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb1.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture1.getTeacherContactId();
                                holder.textViewLectureUserAbb1.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }
                    }
                    break;

                    case 2: {
                        holder.linearLayoutLectureNumberMain.setVisibility(View.VISIBLE);
                        holder.linearLayoutLectureAbbMain.setVisibility(View.VISIBLE);
                        holder.linearLayoutLectureImageMain.setVisibility(View.VISIBLE);

                        List<TandATimetableLecturesModel> tandATimetableLecturesModel = gettAndATimetableLecturesModel();
                        TandATimetableLecturesModel modelLecture1 = tandATimetableLecturesModel.get(0);
                        TandATimetableLecturesModel modelLecture2 = tandATimetableLecturesModel.get(1);

                        final int lectureSessionIdLecture1 = modelLecture1.getLectureSessionId();
                        final String teacherDivisionTagLecture1 = modelLecture1.getTeacherDivisionTag();

                        final int lectureSessionIdLecture2 = modelLecture2.getLectureSessionId();
                        final String teacherDivisionTagLecture2 = modelLecture2.getTeacherDivisionTag();

                        holder.textViewLectureNumber1.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber2.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber3.setVisibility(View.GONE);
                        holder.textViewLectureNumber4.setVisibility(View.GONE);
                        holder.textViewLectureNumber5.setVisibility(View.GONE);
                        holder.textViewLectureNumber6.setVisibility(View.GONE);
                        holder.textViewLectureNumber7.setVisibility(View.GONE);
                        holder.textViewLectureNumber8.setVisibility(View.GONE);

                        holder.relativeLayoutLectureAbb1.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb2.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb3.setVisibility(View.GONE);
                        holder.relativeLayoutLectureAbb4.setVisibility(View.GONE);
                        holder.relativeLayoutLectureAbb5.setVisibility(View.GONE);
                        holder.relativeLayoutLectureAbb6.setVisibility(View.GONE);
                        holder.relativeLayoutLectureAbb7.setVisibility(View.GONE);
                        holder.relativeLayoutLectureAbb8.setVisibility(View.GONE);

                        holder.relativeLayoutLectureUserImageMain1.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain2.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain3.setVisibility(View.GONE);
                        holder.relativeLayoutLectureUserImageMain4.setVisibility(View.GONE);
                        holder.relativeLayoutLectureUserImageMain5.setVisibility(View.GONE);
                        holder.relativeLayoutLectureUserImageMain6.setVisibility(View.GONE);
                        holder.relativeLayoutLectureUserImageMain7.setVisibility(View.GONE);
                        holder.relativeLayoutLectureUserImageMain8.setVisibility(View.GONE);

                        holder.textViewLectureNumber1.setText(modelLecture1.getLectureNumber());
                        holder.textViewLectureNumber1.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber2.setText(modelLecture2.getLectureNumber());
                        holder.textViewLectureNumber2.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureAbb1.setText(modelLecture1.getSubjectAbb());
                        holder.textViewLectureAbb1.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb1.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb1.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb1.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture1.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb1.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), R.color.ColorWhite));
                                if (modelLecture1.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture1,teacherDivisionTagLecture1);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture1,teacherDivisionTagLecture1);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture1,teacherDivisionTagLecture1);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.textViewLectureAbb2.setText(modelLecture2.getSubjectAbb());
                        holder.textViewLectureAbb2.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb2.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb2.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb2.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture2.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb2.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), R.color.ColorWhite));
                                if (modelLecture2.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture2,teacherDivisionTagLecture2);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture2,teacherDivisionTagLecture2);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture2,teacherDivisionTagLecture2);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        if (modelLecture1.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage1.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage1.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb1.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb1.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb1.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb1.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture1);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture1);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture1.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage1.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage1.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb1.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb1.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb1.setVisibility(View.GONE);

                                String imageLink = modelLecture1.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture1.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage1);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage1);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage1.getContext()).clear(
                                            holder.circleImageViewLectureUserImage1.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage1.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage1.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage1.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture1.getTeacherContactId();
                                holder.circleImageViewLectureUserImage1.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage1.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage1.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb1.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb1.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb1.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb1.setText(modelLecture1.getTeacherAbb());
                                holder.textViewLectureUserAbb1.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb1.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb1.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb1.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb1.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture1.getTeacherContactId();
                                holder.textViewLectureUserAbb1.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }

                        if (modelLecture2.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage2.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage2.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb2.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb2.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb2.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb2.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture2);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture2);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture2.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage2.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage2.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb2.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb2.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb2.setVisibility(View.GONE);

                                String imageLink = modelLecture2.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture2.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage2);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage2);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage2.getContext()).clear(
                                            holder.circleImageViewLectureUserImage2.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage2.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage2.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage2.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture2.getTeacherContactId();
                                holder.circleImageViewLectureUserImage2.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage2.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage2.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb2.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb2.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb2.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb2.setText(modelLecture2.getTeacherAbb());
                                holder.textViewLectureUserAbb2.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb2.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb2.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb2.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb2.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture2.getTeacherContactId();
                                holder.textViewLectureUserAbb2.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }
                    }
                    break;

                    case 3: {
                        holder.linearLayoutLectureNumberMain.setVisibility(View.VISIBLE);
                        holder.linearLayoutLectureAbbMain.setVisibility(View.VISIBLE);
                        holder.linearLayoutLectureImageMain.setVisibility(View.VISIBLE);

                        List<TandATimetableLecturesModel> tandATimetableLecturesModel = gettAndATimetableLecturesModel();
                        TandATimetableLecturesModel modelLecture1 = tandATimetableLecturesModel.get(0);
                        TandATimetableLecturesModel modelLecture2 = tandATimetableLecturesModel.get(1);
                        TandATimetableLecturesModel modelLecture3 = tandATimetableLecturesModel.get(2);

                        final int lectureSessionIdLecture1 = modelLecture1.getLectureSessionId();
                        final String teacherDivisionTagLecture1 = modelLecture1.getTeacherDivisionTag();

                        final int lectureSessionIdLecture2 = modelLecture2.getLectureSessionId();
                        final String teacherDivisionTagLecture2 = modelLecture2.getTeacherDivisionTag();

                        final int lectureSessionIdLecture3 = modelLecture3.getLectureSessionId();
                        final String teacherDivisionTagLecture3 = modelLecture3.getTeacherDivisionTag();

                        holder.textViewLectureNumber1.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber2.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber3.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber4.setVisibility(View.GONE);
                        holder.textViewLectureNumber5.setVisibility(View.GONE);
                        holder.textViewLectureNumber6.setVisibility(View.GONE);
                        holder.textViewLectureNumber7.setVisibility(View.GONE);
                        holder.textViewLectureNumber8.setVisibility(View.GONE);

                        holder.relativeLayoutLectureAbb1.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb2.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb3.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb4.setVisibility(View.GONE);
                        holder.relativeLayoutLectureAbb5.setVisibility(View.GONE);
                        holder.relativeLayoutLectureAbb6.setVisibility(View.GONE);
                        holder.relativeLayoutLectureAbb7.setVisibility(View.GONE);
                        holder.relativeLayoutLectureAbb8.setVisibility(View.GONE);

                        holder.relativeLayoutLectureUserImageMain1.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain2.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain3.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain4.setVisibility(View.GONE);
                        holder.relativeLayoutLectureUserImageMain5.setVisibility(View.GONE);
                        holder.relativeLayoutLectureUserImageMain6.setVisibility(View.GONE);
                        holder.relativeLayoutLectureUserImageMain7.setVisibility(View.GONE);
                        holder.relativeLayoutLectureUserImageMain8.setVisibility(View.GONE);

                        holder.textViewLectureNumber1.setText(modelLecture1.getLectureNumber());
                        holder.textViewLectureNumber1.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber2.setText(modelLecture2.getLectureNumber());
                        holder.textViewLectureNumber2.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber3.setText(modelLecture3.getLectureNumber());
                        holder.textViewLectureNumber3.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber3.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureAbb1.setText(modelLecture1.getSubjectAbb());
                        holder.textViewLectureAbb1.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb1.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb1.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb1.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture1.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb1.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), R.color.ColorWhite));
                                if (modelLecture1.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture1,teacherDivisionTagLecture1);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture1,teacherDivisionTagLecture1);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture1,teacherDivisionTagLecture1);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.textViewLectureAbb2.setText(modelLecture2.getSubjectAbb());
                        holder.textViewLectureAbb2.setTypeface(AppConstants.mTypefaceHeading);

                        holder.circularFillableLoadersLectureAbb2.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb2.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb2.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);

                        switch (modelLecture2.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb2.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), R.color.ColorWhite));
                                if (modelLecture2.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture2,teacherDivisionTagLecture2);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture2,teacherDivisionTagLecture2);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture2,teacherDivisionTagLecture2);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.circularFillableLoadersLectureAbb3.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb3.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb3.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);

                        holder.textViewLectureAbb3.setText(modelLecture3.getSubjectAbb());
                        holder.textViewLectureAbb3.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb3.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb3.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb3.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture3.getLectureState()) { //modelLecture3.getLectureState()
                            case 0: {
                                holder.textViewLectureAbb3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber3.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb3.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber3.getContext(), R.color.ColorWhite));

                                if (modelLecture3.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture3,teacherDivisionTagLecture3);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture3,teacherDivisionTagLecture3);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture3,teacherDivisionTagLecture3);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber3.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        if (modelLecture1.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage1.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage1.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb1.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb1.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb1.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb1.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture1);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture1);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture1.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage1.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage1.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb1.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb1.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb1.setVisibility(View.GONE);

                                String imageLink = modelLecture1.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture1.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage1);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage1);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage1.getContext()).clear(
                                            holder.circleImageViewLectureUserImage1.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage1.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage1.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage1.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture1.getTeacherContactId();
                                holder.circleImageViewLectureUserImage1.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage1.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage1.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb1.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb1.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb1.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb1.setText(modelLecture1.getTeacherAbb());
                                holder.textViewLectureUserAbb1.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb1.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb1.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb1.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb1.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture1.getTeacherContactId();
                                holder.textViewLectureUserAbb1.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }

                        if (modelLecture2.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage2.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage2.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb2.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb2.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb2.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb2.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture2);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture2);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture2.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage2.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage2.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb2.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb2.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb2.setVisibility(View.GONE);

                                String imageLink = modelLecture2.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture2.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage2);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage2);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage2.getContext()).clear(
                                            holder.circleImageViewLectureUserImage2.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage2.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage2.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage2.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture2.getTeacherContactId();
                                holder.circleImageViewLectureUserImage2.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage2.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage2.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb2.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb2.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb2.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb2.setText(modelLecture2.getTeacherAbb());
                                holder.textViewLectureUserAbb2.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb2.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb2.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb2.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb2.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture2.getTeacherContactId();
                                holder.textViewLectureUserAbb2.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }


                        if (modelLecture3.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage3.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage3.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb3.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb3.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb3.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb3.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture3);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture3);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture3.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage3.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage3.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb3.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb3.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb3.setVisibility(View.GONE);

                                String imageLink = modelLecture3.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture3.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage3);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage3);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage3.getContext()).clear(
                                            holder.circleImageViewLectureUserImage3.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage3.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage3.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage3.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture3.getTeacherContactId();
                                holder.circleImageViewLectureUserImage3.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage3.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage3.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb3.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb3.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb3.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb3.setText(modelLecture3.getTeacherAbb());
                                holder.textViewLectureUserAbb3.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb3.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb3.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb3.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb3.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture3.getTeacherContactId();
                                holder.textViewLectureUserAbb3.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }
                    }
                    break;

                    case 4: {
                        holder.linearLayoutLectureNumberMain.setVisibility(View.VISIBLE);
                        holder.linearLayoutLectureAbbMain.setVisibility(View.VISIBLE);
                        holder.linearLayoutLectureImageMain.setVisibility(View.VISIBLE);

                        List<TandATimetableLecturesModel> tandATimetableLecturesModel = gettAndATimetableLecturesModel();
                        TandATimetableLecturesModel modelLecture1 = tandATimetableLecturesModel.get(0);
                        TandATimetableLecturesModel modelLecture2 = tandATimetableLecturesModel.get(1);
                        TandATimetableLecturesModel modelLecture3 = tandATimetableLecturesModel.get(2);
                        TandATimetableLecturesModel modelLecture4 = tandATimetableLecturesModel.get(3);

                        final int lectureSessionIdLecture1 = modelLecture1.getLectureSessionId();
                        final String teacherDivisionTagLecture1 = modelLecture1.getTeacherDivisionTag();

                        final int lectureSessionIdLecture2 = modelLecture2.getLectureSessionId();
                        final String teacherDivisionTagLecture2 = modelLecture2.getTeacherDivisionTag();

                        final int lectureSessionIdLecture3 = modelLecture3.getLectureSessionId();
                        final String teacherDivisionTagLecture3 = modelLecture3.getTeacherDivisionTag();

                        final int lectureSessionIdLecture4 = modelLecture4.getLectureSessionId();
                        final String teacherDivisionTagLecture4 = modelLecture4.getTeacherDivisionTag();

                        holder.textViewLectureNumber1.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber2.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber3.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber4.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber5.setVisibility(View.GONE);
                        holder.textViewLectureNumber6.setVisibility(View.GONE);
                        holder.textViewLectureNumber7.setVisibility(View.GONE);
                        holder.textViewLectureNumber8.setVisibility(View.GONE);

                        holder.relativeLayoutLectureAbb1.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb2.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb3.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb4.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb5.setVisibility(View.GONE);
                        holder.relativeLayoutLectureAbb6.setVisibility(View.GONE);
                        holder.relativeLayoutLectureAbb7.setVisibility(View.GONE);
                        holder.relativeLayoutLectureAbb8.setVisibility(View.GONE);

                        holder.relativeLayoutLectureUserImageMain1.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain2.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain3.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain4.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain5.setVisibility(View.GONE);
                        holder.relativeLayoutLectureUserImageMain6.setVisibility(View.GONE);
                        holder.relativeLayoutLectureUserImageMain7.setVisibility(View.GONE);
                        holder.relativeLayoutLectureUserImageMain8.setVisibility(View.GONE);

                        holder.textViewLectureNumber1.setText(modelLecture1.getLectureNumber());
                        holder.textViewLectureNumber1.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber2.setText(modelLecture2.getLectureNumber());
                        holder.textViewLectureNumber2.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber3.setText(modelLecture3.getLectureNumber());
                        holder.textViewLectureNumber3.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber3.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber4.setText(modelLecture4.getLectureNumber());
                        holder.textViewLectureNumber4.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber4.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureAbb1.setText(modelLecture1.getSubjectAbb());
                        holder.textViewLectureAbb1.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb1.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb1.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb1.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture1.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb1.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), R.color.ColorWhite));
                                if (modelLecture1.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture1,teacherDivisionTagLecture1);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture1,teacherDivisionTagLecture1);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture1,teacherDivisionTagLecture1);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.textViewLectureAbb2.setText(modelLecture2.getSubjectAbb());
                        holder.textViewLectureAbb2.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb2.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb2.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb2.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture2.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb2.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), R.color.ColorWhite));
                                if (modelLecture2.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture2,teacherDivisionTagLecture2);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture2,teacherDivisionTagLecture2);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture2,teacherDivisionTagLecture2);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.textViewLectureAbb3.setText(modelLecture3.getSubjectAbb());
                        holder.textViewLectureAbb3.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb3.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb3.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb3.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture3.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber3.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb3.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber3.getContext(), R.color.ColorWhite));
                                if (modelLecture3.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture3,teacherDivisionTagLecture3);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture3,teacherDivisionTagLecture3);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture3,teacherDivisionTagLecture3);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber3.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.textViewLectureAbb4.setText(modelLecture4.getSubjectAbb());
                        holder.textViewLectureAbb4.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb4.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb4.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb4.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);

                        switch (modelLecture4.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber4.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb4.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber4.getContext(), R.color.ColorWhite));
                                if (modelLecture4.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture4,teacherDivisionTagLecture4);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture4,teacherDivisionTagLecture4);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture4,teacherDivisionTagLecture4);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber4.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        if (modelLecture1.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage1.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage1.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb1.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb1.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb1.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb1.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture1);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture1);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture1.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage1.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage1.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb1.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb1.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb1.setVisibility(View.GONE);

                                String imageLink = modelLecture1.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture1.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage1);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage1);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage1.getContext()).clear(
                                            holder.circleImageViewLectureUserImage1.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage1.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage1.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage1.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture1.getTeacherContactId();
                                holder.circleImageViewLectureUserImage1.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage1.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage1.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb1.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb1.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb1.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb1.setText(modelLecture1.getTeacherAbb());
                                holder.textViewLectureUserAbb1.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb1.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb1.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb1.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb1.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture1.getTeacherContactId();
                                holder.textViewLectureUserAbb1.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }

                        if (modelLecture2.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage2.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage2.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb2.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb2.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb2.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb2.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture2);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture2);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture2.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage2.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage2.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb2.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb2.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb2.setVisibility(View.GONE);

                                String imageLink = modelLecture2.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture2.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage2);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage2);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage2.getContext()).clear(
                                            holder.circleImageViewLectureUserImage2.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage2.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage2.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage2.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture2.getTeacherContactId();
                                holder.circleImageViewLectureUserImage2.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage2.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage2.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb2.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb2.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb2.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb2.setText(modelLecture2.getTeacherAbb());
                                holder.textViewLectureUserAbb2.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb2.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb2.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb2.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb2.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture2.getTeacherContactId();
                                holder.textViewLectureUserAbb2.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }


                        if (modelLecture3.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage3.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage3.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb3.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb3.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb3.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb3.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture3);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture3);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture3.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage3.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage3.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb3.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb3.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb3.setVisibility(View.GONE);

                                String imageLink = modelLecture3.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture3.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage3);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage3);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage3.getContext()).clear(
                                            holder.circleImageViewLectureUserImage3.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage3.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage3.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage3.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture3.getTeacherContactId();
                                holder.circleImageViewLectureUserImage3.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage3.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage3.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb3.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb3.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb3.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb3.setText(modelLecture3.getTeacherAbb());
                                holder.textViewLectureUserAbb3.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb3.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb3.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb3.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb3.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture3.getTeacherContactId();
                                holder.textViewLectureUserAbb3.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }

                        if (modelLecture4.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage4.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage4.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb4.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb4.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb4.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb4.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture4);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture4);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture4.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage4.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage4.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb4.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb4.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb4.setVisibility(View.GONE);

                                String imageLink = modelLecture4.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture4.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage4);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage4);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage4.getContext()).clear(
                                            holder.circleImageViewLectureUserImage4.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage4.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage4.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage4.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture4.getTeacherContactId();
                                holder.circleImageViewLectureUserImage4.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage4.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage4.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb4.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb4.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb4.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb4.setText(modelLecture4.getTeacherAbb());
                                holder.textViewLectureUserAbb4.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb4.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb4.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb4.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb4.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture4.getTeacherContactId();
                                holder.textViewLectureUserAbb4.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }
                    }
                    break;

                    case 5: {
                        holder.linearLayoutLectureNumberMain.setVisibility(View.VISIBLE);
                        holder.linearLayoutLectureAbbMain.setVisibility(View.VISIBLE);
                        holder.linearLayoutLectureImageMain.setVisibility(View.VISIBLE);

                        List<TandATimetableLecturesModel> tandATimetableLecturesModel = gettAndATimetableLecturesModel();
                        TandATimetableLecturesModel modelLecture1 = tandATimetableLecturesModel.get(0);
                        TandATimetableLecturesModel modelLecture2 = tandATimetableLecturesModel.get(1);
                        TandATimetableLecturesModel modelLecture3 = tandATimetableLecturesModel.get(2);
                        TandATimetableLecturesModel modelLecture4 = tandATimetableLecturesModel.get(3);
                        TandATimetableLecturesModel modelLecture5 = tandATimetableLecturesModel.get(4);

                        final int lectureSessionIdLecture1 = modelLecture1.getLectureSessionId();
                        final String teacherDivisionTagLecture1 = modelLecture1.getTeacherDivisionTag();

                        final int lectureSessionIdLecture2 = modelLecture2.getLectureSessionId();
                        final String teacherDivisionTagLecture2 = modelLecture2.getTeacherDivisionTag();

                        final int lectureSessionIdLecture3 = modelLecture3.getLectureSessionId();
                        final String teacherDivisionTagLecture3 = modelLecture3.getTeacherDivisionTag();

                        final int lectureSessionIdLecture4 = modelLecture4.getLectureSessionId();
                        final String teacherDivisionTagLecture4 = modelLecture4.getTeacherDivisionTag();

                        final int lectureSessionIdLecture5 = modelLecture5.getLectureSessionId();
                        final String teacherDivisionTagLecture5 = modelLecture5.getTeacherDivisionTag();

                        holder.textViewLectureNumber1.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber2.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber3.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber4.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber5.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber6.setVisibility(View.GONE);
                        holder.textViewLectureNumber7.setVisibility(View.GONE);
                        holder.textViewLectureNumber8.setVisibility(View.GONE);

                        holder.relativeLayoutLectureAbb1.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb2.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb3.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb4.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb5.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb6.setVisibility(View.GONE);
                        holder.relativeLayoutLectureAbb7.setVisibility(View.GONE);
                        holder.relativeLayoutLectureAbb8.setVisibility(View.GONE);

                        holder.relativeLayoutLectureUserImageMain1.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain2.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain3.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain4.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain5.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain6.setVisibility(View.GONE);
                        holder.relativeLayoutLectureUserImageMain7.setVisibility(View.GONE);
                        holder.relativeLayoutLectureUserImageMain8.setVisibility(View.GONE);

                        holder.textViewLectureNumber1.setText(modelLecture1.getLectureNumber());
                        holder.textViewLectureNumber1.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber2.setText(modelLecture2.getLectureNumber());
                        holder.textViewLectureNumber2.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber3.setText(modelLecture3.getLectureNumber());
                        holder.textViewLectureNumber3.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber3.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber4.setText(modelLecture4.getLectureNumber());
                        holder.textViewLectureNumber4.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber4.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber5.setText(modelLecture5.getLectureNumber());
                        holder.textViewLectureNumber5.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber5.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureAbb1.setText(modelLecture1.getSubjectAbb());
                        holder.textViewLectureAbb1.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb1.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb1.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb1.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture1.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb1.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), R.color.ColorWhite));
                                if (modelLecture1.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture1,teacherDivisionTagLecture1);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture1,teacherDivisionTagLecture1);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture1,teacherDivisionTagLecture1);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.textViewLectureAbb2.setText(modelLecture2.getSubjectAbb());
                        holder.textViewLectureAbb2.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb2.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb2.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb2.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture2.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb2.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), R.color.ColorWhite));
                                if (modelLecture2.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture2,teacherDivisionTagLecture2);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture2,teacherDivisionTagLecture2);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture2,teacherDivisionTagLecture2);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.textViewLectureAbb3.setText(modelLecture3.getSubjectAbb());
                        holder.textViewLectureAbb3.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb3.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb3.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb3.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture3.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber3.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb3.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber3.getContext(), R.color.ColorWhite));
                                if (modelLecture3.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture3,teacherDivisionTagLecture3);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture3,teacherDivisionTagLecture3);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture3,teacherDivisionTagLecture3);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber3.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.textViewLectureAbb4.setText(modelLecture4.getSubjectAbb());
                        holder.textViewLectureAbb4.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb4.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb4.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb4.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);

                        switch (modelLecture4.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber4.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb4.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber4.getContext(), R.color.ColorWhite));
                                if (modelLecture4.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture4,teacherDivisionTagLecture4);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture4,teacherDivisionTagLecture4);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture4,teacherDivisionTagLecture4);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber4.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.textViewLectureAbb5.setText(modelLecture5.getSubjectAbb());
                        holder.textViewLectureAbb5.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb5.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb5.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb5.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture5.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber5.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb5.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber5.getContext(), R.color.ColorWhite));
                                if (modelLecture5.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture5,teacherDivisionTagLecture5);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture5,teacherDivisionTagLecture5);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture5,teacherDivisionTagLecture5);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber5.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        if (modelLecture1.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage1.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage1.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb1.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb1.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb1.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb1.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture1);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture1);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture1.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage1.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage1.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb1.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb1.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb1.setVisibility(View.GONE);

                                String imageLink = modelLecture1.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture1.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage1);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage1);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage1.getContext()).clear(
                                            holder.circleImageViewLectureUserImage1.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage1.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage1.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage1.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture1.getTeacherContactId();
                                holder.circleImageViewLectureUserImage1.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage1.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage1.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb1.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb1.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb1.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb1.setText(modelLecture1.getTeacherAbb());
                                holder.textViewLectureUserAbb1.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb1.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb1.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb1.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb1.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture1.getTeacherContactId();
                                holder.textViewLectureUserAbb1.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }

                        if (modelLecture2.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage2.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage2.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb2.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb2.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb2.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb2.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture2);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture2);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture2.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage2.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage2.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb2.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb2.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb2.setVisibility(View.GONE);

                                String imageLink = modelLecture2.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture2.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage2);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage2);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage2.getContext()).clear(
                                            holder.circleImageViewLectureUserImage2.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage2.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage2.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage2.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture2.getTeacherContactId();
                                holder.circleImageViewLectureUserImage2.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage2.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage2.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb2.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb2.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb2.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb2.setText(modelLecture2.getTeacherAbb());
                                holder.textViewLectureUserAbb2.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb2.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb2.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb2.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb2.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture2.getTeacherContactId();
                                holder.textViewLectureUserAbb2.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }


                        if (modelLecture3.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage3.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage3.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb3.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb3.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb3.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb3.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture3);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture3);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture3.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage3.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage3.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb3.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb3.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb3.setVisibility(View.GONE);

                                String imageLink = modelLecture3.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture3.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage3);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage3);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage3.getContext()).clear(
                                            holder.circleImageViewLectureUserImage3.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage3.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage3.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage3.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture3.getTeacherContactId();
                                holder.circleImageViewLectureUserImage3.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage3.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage3.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb3.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb3.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb3.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb3.setText(modelLecture3.getTeacherAbb());
                                holder.textViewLectureUserAbb3.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb3.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb3.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb3.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb3.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture3.getTeacherContactId();
                                holder.textViewLectureUserAbb3.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }

                        if (modelLecture4.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage4.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage4.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb4.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb4.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb4.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb4.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture4);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture4);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture4.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage4.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage4.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb4.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb4.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb4.setVisibility(View.GONE);

                                String imageLink = modelLecture4.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture4.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage4);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage4);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage4.getContext()).clear(
                                            holder.circleImageViewLectureUserImage4.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage4.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage4.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage4.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture4.getTeacherContactId();
                                holder.circleImageViewLectureUserImage4.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage4.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage4.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb4.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb4.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb4.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb4.setText(modelLecture4.getTeacherAbb());
                                holder.textViewLectureUserAbb4.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb4.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb4.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb4.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb4.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture4.getTeacherContactId();
                                holder.textViewLectureUserAbb4.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }

                        if (modelLecture5.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage5.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage5.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb5.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb5.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb5.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb5.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture5);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture5);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture5.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage5.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage5.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb5.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb5.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb5.setVisibility(View.GONE);

                                String imageLink = modelLecture5.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture5.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage5);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage5);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage5.getContext()).clear(
                                            holder.circleImageViewLectureUserImage5.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage5.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage5.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage5.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture5.getTeacherContactId();
                                holder.circleImageViewLectureUserImage5.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage5.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage5.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb5.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb5.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb5.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb5.setText(modelLecture5.getTeacherAbb());
                                holder.textViewLectureUserAbb5.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb5.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb5.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb5.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb5.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture5.getTeacherContactId();
                                holder.textViewLectureUserAbb5.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }
                    }
                    break;

                    case 6: {
                        holder.linearLayoutLectureNumberMain.setVisibility(View.VISIBLE);
                        holder.linearLayoutLectureAbbMain.setVisibility(View.VISIBLE);
                        holder.linearLayoutLectureImageMain.setVisibility(View.VISIBLE);

                        List<TandATimetableLecturesModel> tandATimetableLecturesModel = gettAndATimetableLecturesModel();
                        TandATimetableLecturesModel modelLecture1 = tandATimetableLecturesModel.get(0);
                        TandATimetableLecturesModel modelLecture2 = tandATimetableLecturesModel.get(1);
                        TandATimetableLecturesModel modelLecture3 = tandATimetableLecturesModel.get(2);
                        TandATimetableLecturesModel modelLecture4 = tandATimetableLecturesModel.get(3);
                        TandATimetableLecturesModel modelLecture5 = tandATimetableLecturesModel.get(4);
                        TandATimetableLecturesModel modelLecture6 = tandATimetableLecturesModel.get(5);

                        final int lectureSessionIdLecture1 = modelLecture1.getLectureSessionId();
                        final String teacherDivisionTagLecture1 = modelLecture1.getTeacherDivisionTag();

                        final int lectureSessionIdLecture2 = modelLecture2.getLectureSessionId();
                        final String teacherDivisionTagLecture2 = modelLecture2.getTeacherDivisionTag();

                        final int lectureSessionIdLecture3 = modelLecture3.getLectureSessionId();
                        final String teacherDivisionTagLecture3 = modelLecture3.getTeacherDivisionTag();

                        final int lectureSessionIdLecture4 = modelLecture4.getLectureSessionId();
                        final String teacherDivisionTagLecture4 = modelLecture4.getTeacherDivisionTag();

                        final int lectureSessionIdLecture5 = modelLecture5.getLectureSessionId();
                        final String teacherDivisionTagLecture5 = modelLecture5.getTeacherDivisionTag();

                        final int lectureSessionIdLecture6 = modelLecture6.getLectureSessionId();
                        final String teacherDivisionTagLecture6 = modelLecture6.getTeacherDivisionTag();

                        holder.textViewLectureNumber1.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber2.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber3.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber4.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber5.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber6.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber7.setVisibility(View.GONE);
                        holder.textViewLectureNumber8.setVisibility(View.GONE);

                        holder.relativeLayoutLectureAbb1.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb2.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb3.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb4.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb5.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb6.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb7.setVisibility(View.GONE);
                        holder.relativeLayoutLectureAbb8.setVisibility(View.GONE);

                        holder.relativeLayoutLectureUserImageMain1.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain2.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain3.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain4.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain5.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain6.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain7.setVisibility(View.GONE);
                        holder.relativeLayoutLectureUserImageMain8.setVisibility(View.GONE);

                        holder.textViewLectureNumber1.setText(modelLecture1.getLectureNumber());
                        holder.textViewLectureNumber1.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber2.setText(modelLecture2.getLectureNumber());
                        holder.textViewLectureNumber2.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber3.setText(modelLecture3.getLectureNumber());
                        holder.textViewLectureNumber3.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber3.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber4.setText(modelLecture4.getLectureNumber());
                        holder.textViewLectureNumber4.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber4.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber5.setText(modelLecture5.getLectureNumber());
                        holder.textViewLectureNumber5.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber5.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber6.setText(modelLecture6.getLectureNumber());
                        holder.textViewLectureNumber6.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber6.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureAbb1.setText(modelLecture1.getSubjectAbb());
                        holder.textViewLectureAbb1.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb1.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb1.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb1.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture1.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb1.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), R.color.ColorWhite));
                                if (modelLecture1.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture1,teacherDivisionTagLecture1);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture1,teacherDivisionTagLecture1);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture1,teacherDivisionTagLecture1);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.textViewLectureAbb2.setText(modelLecture2.getSubjectAbb());
                        holder.textViewLectureAbb2.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb2.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb2.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb2.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture2.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb2.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), R.color.ColorWhite));
                                if (modelLecture2.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture2,teacherDivisionTagLecture2);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture2,teacherDivisionTagLecture2);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture2,teacherDivisionTagLecture2);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.textViewLectureAbb3.setText(modelLecture3.getSubjectAbb());
                        holder.textViewLectureAbb3.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb3.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb3.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb3.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture3.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber3.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb3.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber3.getContext(), R.color.ColorWhite));
                                if (modelLecture3.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture3,teacherDivisionTagLecture3);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture3,teacherDivisionTagLecture3);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture3,teacherDivisionTagLecture3);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber3.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.textViewLectureAbb4.setText(modelLecture4.getSubjectAbb());
                        holder.textViewLectureAbb4.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb4.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb4.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb4.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);

                        switch (modelLecture4.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber4.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb4.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber4.getContext(), R.color.ColorWhite));
                                if (modelLecture4.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture4,teacherDivisionTagLecture4);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture4,teacherDivisionTagLecture4);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture4,teacherDivisionTagLecture4);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber4.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.textViewLectureAbb5.setText(modelLecture5.getSubjectAbb());
                        holder.textViewLectureAbb5.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb5.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb5.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb5.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture5.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber5.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb5.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber5.getContext(), R.color.ColorWhite));
                                if (modelLecture5.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture5,teacherDivisionTagLecture5);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture5,teacherDivisionTagLecture5);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture5,teacherDivisionTagLecture5);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber5.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.textViewLectureAbb6.setText(modelLecture6.getSubjectAbb());
                        holder.textViewLectureAbb6.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb6.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb6.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb6.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture6.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber6.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb6.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber6.getContext(), R.color.ColorWhite));
                                if (modelLecture6.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture6,teacherDivisionTagLecture6);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture6,teacherDivisionTagLecture6);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture6,teacherDivisionTagLecture6);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber6.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        if (modelLecture1.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage1.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage1.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb1.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb1.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb1.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb1.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture1);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture1);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture1.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage1.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage1.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb1.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb1.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb1.setVisibility(View.GONE);

                                String imageLink = modelLecture1.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture1.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage1);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage1);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage1.getContext()).clear(
                                            holder.circleImageViewLectureUserImage1.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage1.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage1.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage1.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture1.getTeacherContactId();
                                holder.circleImageViewLectureUserImage1.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage1.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage1.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb1.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb1.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb1.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb1.setText(modelLecture1.getTeacherAbb());
                                holder.textViewLectureUserAbb1.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb1.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb1.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb1.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb1.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture1.getTeacherContactId();
                                holder.textViewLectureUserAbb1.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }

                        if (modelLecture2.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage2.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage2.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb2.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb2.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb2.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb2.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture2);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture2);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture2.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage2.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage2.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb2.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb2.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb2.setVisibility(View.GONE);

                                String imageLink = modelLecture2.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture2.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage2);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage2);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage2.getContext()).clear(
                                            holder.circleImageViewLectureUserImage2.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage2.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage2.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage2.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture2.getTeacherContactId();
                                holder.circleImageViewLectureUserImage2.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage2.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage2.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb2.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb2.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb2.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb2.setText(modelLecture2.getTeacherAbb());
                                holder.textViewLectureUserAbb2.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb2.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb2.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb2.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb2.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture2.getTeacherContactId();
                                holder.textViewLectureUserAbb2.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }

                        if (modelLecture3.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage3.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage3.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb3.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb3.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb3.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb3.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture3);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture3);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture3.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage3.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage3.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb3.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb3.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb3.setVisibility(View.GONE);

                                String imageLink = modelLecture3.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture3.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage3);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage3);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage3.getContext()).clear(
                                            holder.circleImageViewLectureUserImage3.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage3.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage3.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage3.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture3.getTeacherContactId();
                                holder.circleImageViewLectureUserImage3.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage3.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage3.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb3.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb3.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb3.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb3.setText(modelLecture3.getTeacherAbb());
                                holder.textViewLectureUserAbb3.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb3.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb3.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb3.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb3.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture3.getTeacherContactId();
                                holder.textViewLectureUserAbb3.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }


                        if (modelLecture4.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage4.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage4.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb4.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb4.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb4.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb4.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture4);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture4);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture4.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage4.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage4.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb4.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb4.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb4.setVisibility(View.GONE);

                                String imageLink = modelLecture4.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture4.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage4);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage4);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage4.getContext()).clear(
                                            holder.circleImageViewLectureUserImage4.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage4.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage4.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage4.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture4.getTeacherContactId();
                                holder.circleImageViewLectureUserImage4.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage4.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage4.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb4.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb4.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb4.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb4.setText(modelLecture4.getTeacherAbb());
                                holder.textViewLectureUserAbb4.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb4.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb4.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb4.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb4.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture4.getTeacherContactId();
                                holder.textViewLectureUserAbb4.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }

                        if (modelLecture5.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage5.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage5.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb5.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb5.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb5.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb5.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture5);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture5);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture5.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage5.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage5.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb5.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb5.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb5.setVisibility(View.GONE);

                                String imageLink = modelLecture5.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture5.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage5);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage5);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage5.getContext()).clear(
                                            holder.circleImageViewLectureUserImage5.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage5.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage5.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage5.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture5.getTeacherContactId();
                                holder.circleImageViewLectureUserImage5.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage5.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage5.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb5.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb5.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb5.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb5.setText(modelLecture5.getTeacherAbb());
                                holder.textViewLectureUserAbb5.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb5.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb5.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb5.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb5.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture5.getTeacherContactId();
                                holder.textViewLectureUserAbb5.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }

                        if (modelLecture6.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage6.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage6.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb6.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb6.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb6.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb6.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture6);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture6);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture6.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage6.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage6.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb6.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb6.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb6.setVisibility(View.GONE);

                                String imageLink = modelLecture6.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture6.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage6);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage6);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage6.getContext()).clear(
                                            holder.circleImageViewLectureUserImage6.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage6.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage6.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage6.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture6.getTeacherContactId();
                                holder.circleImageViewLectureUserImage6.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage6.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage6.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb6.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb6.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb6.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb6.setText(modelLecture6.getTeacherAbb());
                                holder.textViewLectureUserAbb6.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb6.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb6.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb6.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb6.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture6.getTeacherContactId();
                                holder.textViewLectureUserAbb6.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }
                    }
                    break;

                    case 7: {
                        holder.linearLayoutLectureNumberMain.setVisibility(View.VISIBLE);
                        holder.linearLayoutLectureAbbMain.setVisibility(View.VISIBLE);
                        holder.linearLayoutLectureImageMain.setVisibility(View.VISIBLE);

                        List<TandATimetableLecturesModel> tandATimetableLecturesModel = gettAndATimetableLecturesModel();
                        TandATimetableLecturesModel modelLecture1 = tandATimetableLecturesModel.get(0);
                        TandATimetableLecturesModel modelLecture2 = tandATimetableLecturesModel.get(1);
                        TandATimetableLecturesModel modelLecture3 = tandATimetableLecturesModel.get(2);
                        TandATimetableLecturesModel modelLecture4 = tandATimetableLecturesModel.get(3);
                        TandATimetableLecturesModel modelLecture5 = tandATimetableLecturesModel.get(4);
                        TandATimetableLecturesModel modelLecture6 = tandATimetableLecturesModel.get(5);
                        TandATimetableLecturesModel modelLecture7 = tandATimetableLecturesModel.get(6);

                        final int lectureSessionIdLecture1 = modelLecture1.getLectureSessionId();
                        final String teacherDivisionTagLecture1 = modelLecture1.getTeacherDivisionTag();

                        final int lectureSessionIdLecture2 = modelLecture2.getLectureSessionId();
                        final String teacherDivisionTagLecture2 = modelLecture2.getTeacherDivisionTag();

                        final int lectureSessionIdLecture3 = modelLecture3.getLectureSessionId();
                        final String teacherDivisionTagLecture3 = modelLecture3.getTeacherDivisionTag();

                        final int lectureSessionIdLecture4 = modelLecture4.getLectureSessionId();
                        final String teacherDivisionTagLecture4 = modelLecture4.getTeacherDivisionTag();

                        final int lectureSessionIdLecture5 = modelLecture5.getLectureSessionId();
                        final String teacherDivisionTagLecture5 = modelLecture5.getTeacherDivisionTag();

                        final int lectureSessionIdLecture6 = modelLecture6.getLectureSessionId();
                        final String teacherDivisionTagLecture6 = modelLecture6.getTeacherDivisionTag();

                        final int lectureSessionIdLecture7 = modelLecture7.getLectureSessionId();
                        final String teacherDivisionTagLecture7 = modelLecture7.getTeacherDivisionTag();

                        holder.textViewLectureNumber1.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber2.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber3.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber4.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber5.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber6.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber7.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber8.setVisibility(View.GONE);

                        holder.relativeLayoutLectureAbb1.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb2.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb3.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb4.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb5.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb6.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb7.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb8.setVisibility(View.GONE);

                        holder.relativeLayoutLectureUserImageMain1.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain2.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain3.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain4.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain5.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain6.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain7.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain8.setVisibility(View.GONE);

                        holder.textViewLectureNumber1.setText(modelLecture1.getLectureNumber());
                        holder.textViewLectureNumber1.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber2.setText(modelLecture2.getLectureNumber());
                        holder.textViewLectureNumber2.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber3.setText(modelLecture3.getLectureNumber());
                        holder.textViewLectureNumber3.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber3.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber4.setText(modelLecture4.getLectureNumber());
                        holder.textViewLectureNumber4.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber4.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber5.setText(modelLecture5.getLectureNumber());
                        holder.textViewLectureNumber5.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber5.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber6.setText(modelLecture6.getLectureNumber());
                        holder.textViewLectureNumber6.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber6.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber7.setText(modelLecture7.getLectureNumber());
                        holder.textViewLectureNumber7.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber7.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureAbb1.setText(modelLecture1.getSubjectAbb());
                        holder.textViewLectureAbb1.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb1.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb1.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb1.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture1.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb1.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), R.color.ColorWhite));
                                if (modelLecture1.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture1,teacherDivisionTagLecture1);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture1,teacherDivisionTagLecture1);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture1,teacherDivisionTagLecture1);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.textViewLectureAbb2.setText(modelLecture2.getSubjectAbb());
                        holder.textViewLectureAbb2.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb2.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb2.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb2.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture2.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb2.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), R.color.ColorWhite));
                                if (modelLecture2.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture2,teacherDivisionTagLecture2);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture2,teacherDivisionTagLecture2);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture2,teacherDivisionTagLecture2);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.textViewLectureAbb3.setText(modelLecture3.getSubjectAbb());
                        holder.textViewLectureAbb3.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb3.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb3.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb3.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture3.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber3.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb3.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber3.getContext(), R.color.ColorWhite));
                                if (modelLecture3.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture3,teacherDivisionTagLecture3);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture3,teacherDivisionTagLecture3);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture3,teacherDivisionTagLecture3);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber3.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.textViewLectureAbb4.setText(modelLecture4.getSubjectAbb());
                        holder.textViewLectureAbb4.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb4.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb4.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb4.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);

                        switch (modelLecture4.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber4.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb4.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber4.getContext(), R.color.ColorWhite));
                                if (modelLecture4.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture4,teacherDivisionTagLecture4);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture4,teacherDivisionTagLecture4);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture4,teacherDivisionTagLecture4);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber4.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.textViewLectureAbb5.setText(modelLecture5.getSubjectAbb());
                        holder.textViewLectureAbb5.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb5.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb5.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb5.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture5.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber5.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb5.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber5.getContext(), R.color.ColorWhite));
                                if (modelLecture5.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture5,teacherDivisionTagLecture5);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture5,teacherDivisionTagLecture5);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture5,teacherDivisionTagLecture5);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber5.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.textViewLectureAbb6.setText(modelLecture6.getSubjectAbb());
                        holder.textViewLectureAbb6.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb6.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb6.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb6.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture6.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber6.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb6.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber6.getContext(), R.color.ColorWhite));
                                if (modelLecture6.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture6,teacherDivisionTagLecture6);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture6,teacherDivisionTagLecture6);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture6,teacherDivisionTagLecture6);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber6.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.textViewLectureAbb7.setText(modelLecture7.getSubjectAbb());
                        holder.textViewLectureAbb7.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb7.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb7.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb7.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture7.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber7.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb7.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber7.getContext(), R.color.ColorWhite));
                                if (modelLecture7.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture7,teacherDivisionTagLecture7);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture7,teacherDivisionTagLecture7);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture7,teacherDivisionTagLecture7);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber7.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        if (modelLecture1.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage1.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage1.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb1.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb1.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb1.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb1.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture1);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture1);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture1.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage1.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage1.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb1.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb1.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb1.setVisibility(View.GONE);

                                String imageLink = modelLecture1.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture1.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage1);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage1);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage1.getContext()).clear(
                                            holder.circleImageViewLectureUserImage1.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage1.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage1.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage1.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture1.getTeacherContactId();
                                holder.circleImageViewLectureUserImage1.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage1.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage1.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb1.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb1.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb1.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb1.setText(modelLecture1.getTeacherAbb());
                                holder.textViewLectureUserAbb1.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb1.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb1.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb1.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb1.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture1.getTeacherContactId();
                                holder.textViewLectureUserAbb1.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }

                        if (modelLecture2.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage2.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage2.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb2.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb2.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb2.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb2.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture2);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture2);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture2.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage2.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage2.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb2.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb2.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb2.setVisibility(View.GONE);

                                String imageLink = modelLecture2.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture2.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage2);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage2);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage2.getContext()).clear(
                                            holder.circleImageViewLectureUserImage2.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage2.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage2.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage2.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture2.getTeacherContactId();
                                holder.circleImageViewLectureUserImage2.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage2.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage2.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb2.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb2.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb2.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb2.setText(modelLecture2.getTeacherAbb());
                                holder.textViewLectureUserAbb2.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb2.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb2.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb2.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb2.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture2.getTeacherContactId();
                                holder.textViewLectureUserAbb2.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }

                        if (modelLecture3.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage3.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage3.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb3.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb3.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb3.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb3.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture3);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture3);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture3.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage3.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage3.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb3.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb3.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb3.setVisibility(View.GONE);

                                String imageLink = modelLecture3.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture3.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage3);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage3);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage3.getContext()).clear(
                                            holder.circleImageViewLectureUserImage3.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage3.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage3.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage3.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture3.getTeacherContactId();
                                holder.circleImageViewLectureUserImage3.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage3.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage3.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb3.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb3.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb3.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb3.setText(modelLecture3.getTeacherAbb());
                                holder.textViewLectureUserAbb3.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb3.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb3.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb3.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb3.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture3.getTeacherContactId();
                                holder.textViewLectureUserAbb3.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }

                        if (modelLecture4.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage4.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage4.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb4.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb4.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb4.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb4.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture4);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture4);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture4.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage4.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage4.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb4.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb4.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb4.setVisibility(View.GONE);

                                String imageLink = modelLecture4.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture4.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage4);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage4);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage4.getContext()).clear(
                                            holder.circleImageViewLectureUserImage4.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage4.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage4.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage4.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture4.getTeacherContactId();
                                holder.circleImageViewLectureUserImage4.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage4.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage4.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb4.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb4.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb4.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb4.setText(modelLecture4.getTeacherAbb());
                                holder.textViewLectureUserAbb4.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb4.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb4.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb4.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb4.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture4.getTeacherContactId();
                                holder.textViewLectureUserAbb4.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }

                        if (modelLecture5.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage5.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage5.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb5.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb5.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb5.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb5.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture5);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture5);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture5.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage5.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage5.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb5.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb5.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb5.setVisibility(View.GONE);

                                String imageLink = modelLecture5.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture5.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage5);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage5);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage5.getContext()).clear(
                                            holder.circleImageViewLectureUserImage5.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage5.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage5.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage5.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture5.getTeacherContactId();
                                holder.circleImageViewLectureUserImage5.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage5.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage5.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb5.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb5.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb5.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb5.setText(modelLecture5.getTeacherAbb());
                                holder.textViewLectureUserAbb5.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb5.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb5.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb5.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb5.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture5.getTeacherContactId();
                                holder.textViewLectureUserAbb5.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }

                        if (modelLecture6.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage6.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage6.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb6.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb6.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb6.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb6.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture6);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture6);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture6.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage6.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage6.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb6.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb6.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb6.setVisibility(View.GONE);

                                String imageLink = modelLecture6.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture6.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage6);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage6);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage6.getContext()).clear(
                                            holder.circleImageViewLectureUserImage6.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage6.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage6.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage6.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture6.getTeacherContactId();
                                holder.circleImageViewLectureUserImage6.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage6.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage6.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb6.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb6.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb6.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb6.setText(modelLecture6.getTeacherAbb());
                                holder.textViewLectureUserAbb6.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb6.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb6.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb6.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb6.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture6.getTeacherContactId();
                                holder.textViewLectureUserAbb6.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }

                        if (modelLecture7.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage7.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage7.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb7.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb7.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb7.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb7.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture7);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture7);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture7.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage7.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage7.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb7.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb7.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb7.setVisibility(View.GONE);

                                String imageLink = modelLecture7.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture7.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage7);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage7);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage7.getContext()).clear(
                                            holder.circleImageViewLectureUserImage7.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage7.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage7.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage7.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture7.getTeacherContactId();
                                holder.circleImageViewLectureUserImage7.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage7.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage7.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb7.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb7.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb7.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb7.setText(modelLecture7.getTeacherAbb());
                                holder.textViewLectureUserAbb7.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb7.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb7.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb7.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb7.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture7.getTeacherContactId();
                                holder.textViewLectureUserAbb7.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }
                    }
                    break;

                    case 8: {
                        holder.linearLayoutLectureNumberMain.setVisibility(View.VISIBLE);
                        holder.linearLayoutLectureAbbMain.setVisibility(View.VISIBLE);
                        holder.linearLayoutLectureImageMain.setVisibility(View.VISIBLE);

                        List<TandATimetableLecturesModel> tandATimetableLecturesModel = gettAndATimetableLecturesModel();
                        TandATimetableLecturesModel modelLecture1 = tandATimetableLecturesModel.get(0);
                        TandATimetableLecturesModel modelLecture2 = tandATimetableLecturesModel.get(1);
                        TandATimetableLecturesModel modelLecture3 = tandATimetableLecturesModel.get(2);
                        TandATimetableLecturesModel modelLecture4 = tandATimetableLecturesModel.get(3);
                        TandATimetableLecturesModel modelLecture5 = tandATimetableLecturesModel.get(4);
                        TandATimetableLecturesModel modelLecture6 = tandATimetableLecturesModel.get(5);
                        TandATimetableLecturesModel modelLecture7 = tandATimetableLecturesModel.get(6);
                        TandATimetableLecturesModel modelLecture8 = tandATimetableLecturesModel.get(7);

                        final int lectureSessionIdLecture1 = modelLecture1.getLectureSessionId();
                        final String teacherDivisionTagLecture1 = modelLecture1.getTeacherDivisionTag();

                        final int lectureSessionIdLecture2 = modelLecture2.getLectureSessionId();
                        final String teacherDivisionTagLecture2 = modelLecture2.getTeacherDivisionTag();

                        final int lectureSessionIdLecture3 = modelLecture3.getLectureSessionId();
                        final String teacherDivisionTagLecture3 = modelLecture3.getTeacherDivisionTag();

                        final int lectureSessionIdLecture4 = modelLecture4.getLectureSessionId();
                        final String teacherDivisionTagLecture4 = modelLecture4.getTeacherDivisionTag();

                        final int lectureSessionIdLecture5 = modelLecture5.getLectureSessionId();
                        final String teacherDivisionTagLecture5 = modelLecture5.getTeacherDivisionTag();

                        final int lectureSessionIdLecture6 = modelLecture6.getLectureSessionId();
                        final String teacherDivisionTagLecture6 = modelLecture6.getTeacherDivisionTag();

                        final int lectureSessionIdLecture7 = modelLecture7.getLectureSessionId();
                        final String teacherDivisionTagLecture7 = modelLecture7.getTeacherDivisionTag();

                        final int lectureSessionIdLecture8 = modelLecture8.getLectureSessionId();
                        final String teacherDivisionTagLecture8 = modelLecture8.getTeacherDivisionTag();

                        holder.textViewLectureNumber1.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber2.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber3.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber4.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber5.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber6.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber7.setVisibility(View.VISIBLE);
                        holder.textViewLectureNumber8.setVisibility(View.VISIBLE);

                        holder.relativeLayoutLectureAbb1.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb2.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb3.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb4.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb5.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb6.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb7.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureAbb8.setVisibility(View.VISIBLE);

                        holder.relativeLayoutLectureUserImageMain1.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain2.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain3.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain4.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain5.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain6.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain7.setVisibility(View.VISIBLE);
                        holder.relativeLayoutLectureUserImageMain8.setVisibility(View.VISIBLE);

                        holder.textViewLectureNumber1.setText(modelLecture1.getLectureNumber());
                        holder.textViewLectureNumber1.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber2.setText(modelLecture2.getLectureNumber());
                        holder.textViewLectureNumber2.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber3.setText(modelLecture3.getLectureNumber());
                        holder.textViewLectureNumber3.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber3.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber4.setText(modelLecture4.getLectureNumber());
                        holder.textViewLectureNumber4.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber4.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber5.setText(modelLecture5.getLectureNumber());
                        holder.textViewLectureNumber5.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber5.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber6.setText(modelLecture6.getLectureNumber());
                        holder.textViewLectureNumber6.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber6.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber7.setText(modelLecture7.getLectureNumber());
                        holder.textViewLectureNumber7.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber7.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureNumber8.setText(modelLecture8.getLectureNumber());
                        holder.textViewLectureNumber8.setTypeface(AppConstants.mTypefaceHeading);
                        holder.textViewLectureNumber8.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber8.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                        holder.textViewLectureAbb1.setText(modelLecture1.getSubjectAbb());
                        holder.textViewLectureAbb1.setTypeface(AppConstants.mTypefaceHeading);

                        holder.circularFillableLoadersLectureAbb1.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb1.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb1.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);

                        switch (modelLecture1.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb1.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), R.color.ColorWhite));
                                if (modelLecture1.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture1,teacherDivisionTagLecture1);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture1,teacherDivisionTagLecture1);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture1,teacherDivisionTagLecture1);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb1.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber1.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.textViewLectureAbb2.setText(modelLecture2.getSubjectAbb());
                        holder.textViewLectureAbb2.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb2.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb2.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb2.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture2.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb2.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), R.color.ColorWhite));
                                if (modelLecture2.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture2,teacherDivisionTagLecture2);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture2,teacherDivisionTagLecture2);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture2,teacherDivisionTagLecture2);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb2.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber2.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.textViewLectureAbb3.setText(modelLecture3.getSubjectAbb());
                        holder.textViewLectureAbb3.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb3.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb3.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb3.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture3.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber3.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb3.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber3.getContext(), R.color.ColorWhite));
                                if (modelLecture3.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture3,teacherDivisionTagLecture3);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture3,teacherDivisionTagLecture3);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture3,teacherDivisionTagLecture3);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb3.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber3.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.textViewLectureAbb4.setText(modelLecture4.getSubjectAbb());
                        holder.textViewLectureAbb4.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb4.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb4.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb4.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);

                        switch (modelLecture4.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber4.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb4.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber4.getContext(), R.color.ColorWhite));
                                if (modelLecture4.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture4,teacherDivisionTagLecture4);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture4,teacherDivisionTagLecture4);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture4,teacherDivisionTagLecture4);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb4.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber4.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.textViewLectureAbb5.setText(modelLecture5.getSubjectAbb());
                        holder.textViewLectureAbb5.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb5.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb5.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb5.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture5.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber5.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb5.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber5.getContext(), R.color.ColorWhite));
                                if (modelLecture5.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture5,teacherDivisionTagLecture5);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture5,teacherDivisionTagLecture5);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture5,teacherDivisionTagLecture5);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb5.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber5.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.textViewLectureAbb6.setText(modelLecture6.getSubjectAbb());
                        holder.textViewLectureAbb6.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb6.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb6.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb6.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture6.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber6.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb6.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber6.getContext(), R.color.ColorWhite));
                                if (modelLecture6.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture6,teacherDivisionTagLecture6);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture6,teacherDivisionTagLecture6);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture6,teacherDivisionTagLecture6);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb6.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber6.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.textViewLectureAbb7.setText(modelLecture7.getSubjectAbb());
                        holder.textViewLectureAbb7.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb7.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb7.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb7.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture7.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber7.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb7.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber7.getContext(), R.color.ColorWhite));
                                if (modelLecture7.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture7,teacherDivisionTagLecture7);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture7,teacherDivisionTagLecture7);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture7,teacherDivisionTagLecture7);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb7.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber7.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        holder.textViewLectureAbb8.setText(modelLecture8.getSubjectAbb());
                        holder.textViewLectureAbb8.setTypeface(AppConstants.mTypefaceHeading);
                        
                        holder.circularFillableLoadersLectureAbb8.setVisibility(View.GONE);
                        holder.circularFillableLoadersLectureAbb8.setProgress(TIMETABLE_VIEW_LECTURE_PROGRESS);
                        holder.circularFillableLoadersLectureAbb8.setAmplitudeRatio(TIMETABLE_VIEW_LECTURE_AMPLITUDE_RATIO);
                        
                        switch (modelLecture8.getLectureState()) {
                            case 0: {
                                holder.textViewLectureAbb8.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber8.getContext(), R.color.ColorPrimaryText));
                            }
                            break;

                            case 1: {
                                holder.circularFillableLoadersLectureAbb8.setVisibility(View.VISIBLE);
                                holder.textViewLectureAbb8.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber8.getContext(), R.color.ColorWhite));
                                if (modelLecture8.getIsBreak() > 0) {
                                    holder.buttonHasLectureChat.setVisibility(View.GONE);
                                } else {
                                    if(getVideoLectureStatus() > 0){
                                        lectureVideoCode(getCoordinatorLayout(),getVideoLectureStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture8,teacherDivisionTagLecture8);
                                    }else if(getVideoLectureQuizStatus() > 0){
                                        lectureVideoQuizCode(getCoordinatorLayout(),getVideoLectureQuizStatus(),holder.buttonHasLectureChat,lectureSessionIdLecture8,teacherDivisionTagLecture8);
                                    }else if (getHasLectureChat() > 0){
                                        lectureChatCode(holder.buttonHasLectureChat,lectureSessionIdLecture8,teacherDivisionTagLecture8);
                                    } else {
                                        holder.buttonHasLectureChat.setVisibility(View.GONE);
                                    }
                                }
                            }
                            break;

                            case 2: {
                                holder.textViewLectureAbb8.setTextColor(ContextCompat.getColor(holder.textViewLectureNumber8.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            }
                            break;
                        }

                        if (modelLecture1.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage1.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage1.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb1.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb1.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb1.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb1.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture1);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture1);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture1.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage1.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage1.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb1.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb1.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb1.setVisibility(View.GONE);

                                String imageLink = modelLecture1.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture1.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage1);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage1);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage1.getContext()).clear(
                                            holder.circleImageViewLectureUserImage1.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage1.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage1.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage1.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture1.getTeacherContactId();
                                holder.circleImageViewLectureUserImage1.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage1.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage1.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb1.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb1.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb1.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb1.setText(modelLecture1.getTeacherAbb());
                                holder.textViewLectureUserAbb1.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb1.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb1.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb1.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb1.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture1.getTeacherContactId();
                                holder.textViewLectureUserAbb1.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }

                        if (modelLecture2.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage2.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage2.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb2.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb2.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb2.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb2.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture2);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture2);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture2.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage2.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage2.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb2.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb2.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb2.setVisibility(View.GONE);

                                String imageLink = modelLecture2.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture2.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage2);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage2);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage2.getContext()).clear(
                                            holder.circleImageViewLectureUserImage2.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage2.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage2.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage2.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture2.getTeacherContactId();
                                holder.circleImageViewLectureUserImage2.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage2.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage2.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb2.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb2.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb2.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb2.setText(modelLecture2.getTeacherAbb());
                                holder.textViewLectureUserAbb2.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb2.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb2.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb2.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb2.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture2.getTeacherContactId();
                                holder.textViewLectureUserAbb2.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }

                        if (modelLecture3.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage3.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage3.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb3.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb3.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb3.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb3.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture3);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture3);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture3.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage3.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage3.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb3.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb3.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb3.setVisibility(View.GONE);

                                String imageLink = modelLecture3.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture3.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage3);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage3);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage3.getContext()).clear(
                                            holder.circleImageViewLectureUserImage3.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage3.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage3.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage3.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture3.getTeacherContactId();
                                holder.circleImageViewLectureUserImage3.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage3.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage3.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb3.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb3.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb3.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb3.setText(modelLecture3.getTeacherAbb());
                                holder.textViewLectureUserAbb3.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb3.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb3.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb3.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb3.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture3.getTeacherContactId();
                                holder.textViewLectureUserAbb3.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }

                        if (modelLecture4.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage4.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage4.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb4.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb4.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb4.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb4.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture4);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture4);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture4.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage4.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage4.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb4.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb4.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb4.setVisibility(View.GONE);

                                String imageLink = modelLecture4.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture4.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage4);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage4);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage4.getContext()).clear(
                                            holder.circleImageViewLectureUserImage4.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage4.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage4.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage4.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture4.getTeacherContactId();
                                holder.circleImageViewLectureUserImage4.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage4.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage4.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb4.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb4.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb4.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb4.setText(modelLecture4.getTeacherAbb());
                                holder.textViewLectureUserAbb4.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb4.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb4.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb4.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb4.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture4.getTeacherContactId();
                                holder.textViewLectureUserAbb4.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }

                        if (modelLecture5.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage5.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage5.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb5.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb5.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb5.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb5.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture5);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture5);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture5.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage5.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage5.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb5.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb5.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb5.setVisibility(View.GONE);

                                String imageLink = modelLecture5.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture5.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage5);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage5);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage5.getContext()).clear(
                                            holder.circleImageViewLectureUserImage5.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage5.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage5.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage5.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture5.getTeacherContactId();
                                holder.circleImageViewLectureUserImage5.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage5.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage5.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb5.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb5.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb5.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb5.setText(modelLecture5.getTeacherAbb());
                                holder.textViewLectureUserAbb5.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb5.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb5.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb5.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb5.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture5.getTeacherContactId();
                                holder.textViewLectureUserAbb5.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }

                        if (modelLecture6.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage6.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage6.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb6.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb6.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb6.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb6.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture6);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture6);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture6.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage6.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage6.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb6.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb6.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb6.setVisibility(View.GONE);

                                String imageLink = modelLecture6.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture6.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage6);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage6);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage6.getContext()).clear(
                                            holder.circleImageViewLectureUserImage6.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage6.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage6.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage6.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture6.getTeacherContactId();
                                holder.circleImageViewLectureUserImage6.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage6.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage6.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb6.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb6.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb6.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb6.setText(modelLecture6.getTeacherAbb());
                                holder.textViewLectureUserAbb6.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb6.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb6.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb6.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb6.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture6.getTeacherContactId();
                                holder.textViewLectureUserAbb6.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }

                        if (modelLecture7.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage7.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage7.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb7.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb7.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb7.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb7.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture7);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture7);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture7.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage7.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage7.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb7.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb7.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb7.setVisibility(View.GONE);

                                String imageLink = modelLecture7.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture7.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage7);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage7);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage7.getContext()).clear(
                                            holder.circleImageViewLectureUserImage7.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage7.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage7.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage7.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture7.getTeacherContactId();
                                holder.circleImageViewLectureUserImage7.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage7.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage7.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb7.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb7.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb7.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb7.setText(modelLecture7.getTeacherAbb());
                                holder.textViewLectureUserAbb7.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb7.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb7.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb7.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb7.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture7.getTeacherContactId();
                                holder.textViewLectureUserAbb7.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }


                        if (modelLecture8.getIsBreak() > 0) {
                            /* Do nothing */
                            holder.circleImageViewLectureUserImage8.setVisibility(View.GONE);
                            holder.relativeLayoutLectureUserImage8.setVisibility(View.GONE);

                            holder.relativeLayoutOuterTextViewLectureUserAbb8.setVisibility(View.INVISIBLE);
                            holder.relativeLayoutInnerTextViewLectureUserAbb8.setVisibility(View.INVISIBLE);
                            holder.textViewLectureUserAbb8.setVisibility(View.INVISIBLE);
                        } else {
                            holder.textViewLectureAbb8.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View view) {
                                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                                    launchNewIntent.putExtra("type", "view");
                                    launchNewIntent.putExtra("session_id", lectureSessionIdLecture8);
                                    launchNewIntent.putExtra("activity_title", teacherDivisionTagLecture8);
                                    view.getContext().startActivity(launchNewIntent);
                                }
                            });

                            if (modelLecture8.getTeacherHasImage() > 0) {
                                holder.circleImageViewLectureUserImage8.setVisibility(View.VISIBLE);
                                holder.relativeLayoutLectureUserImage8.setVisibility(View.VISIBLE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb8.setVisibility(View.GONE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb8.setVisibility(View.GONE);
                                holder.textViewLectureUserAbb8.setVisibility(View.GONE);

                                String imageLink = modelLecture8.getTeacherImageLink();
                                Log.d("JSON", "imageLink Pre " + imageLink);
                                if (imageLink == null) {
                                    imageLink = "";
                                }
                                imageLink = modelLecture8.getTeacherImageLink();
                                Log.d("JSON", "imageLink Post " + imageLink);

                                if (imageLink != null) {

                                    if (imageLink.endsWith("gif")) {
                                        Glide.with(holder.itemView.getContext())
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage8);
                                    } else {
                                        Glide.with(holder.itemView.getContext())
                                                .asBitmap()
                                                .load(imageLink)
                                                .apply(new RequestOptions()
                                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                                        .fitCenter())
                                                .into(holder.circleImageViewLectureUserImage8);
                                    }
                                } else {
                                    // make sure Glide doesn't load anything into this view until told otherwise
                                    Glide.with(holder.circleImageViewLectureUserImage8.getContext()).clear(
                                            holder.circleImageViewLectureUserImage8.getRootView());
                                    // remove the placeholder (optional); read comments below
                                    holder.circleImageViewLectureUserImage8.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                                }

                                holder.circleImageViewLectureUserImage8.setBorderColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Teacher")));
                                holder.circleImageViewLectureUserImage8.setBorderWidth(CIRCLE_STROKE_SMALL);

                                final int contactId = modelLecture8.getTeacherContactId();
                                holder.circleImageViewLectureUserImage8.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            } else {
                                holder.circleImageViewLectureUserImage8.setVisibility(View.GONE);
                                holder.relativeLayoutLectureUserImage8.setVisibility(View.GONE);

                                holder.relativeLayoutOuterTextViewLectureUserAbb8.setVisibility(View.VISIBLE);
                                holder.relativeLayoutInnerTextViewLectureUserAbb8.setVisibility(View.VISIBLE);
                                holder.textViewLectureUserAbb8.setVisibility(View.VISIBLE);

                                holder.textViewLectureUserAbb8.setText(modelLecture8.getTeacherAbb());
                                holder.textViewLectureUserAbb8.setTypeface(mTypefaceHeading);
                                holder.relativeLayoutInnerTextViewLectureUserAbb8.setBackground(ContextCompat.getDrawable(holder.relativeLayoutInnerTextViewLectureUserAbb8.getContext(), CircleProvider.ColorDark("Teacher")));
                                holder.textViewLectureUserAbb8.setBackground(ContextCompat.getDrawable(holder.textViewLectureUserAbb8.getContext(), CircleProvider.ColorDark("Teacher")));

                                final int contactId = modelLecture8.getTeacherContactId();
                                holder.textViewLectureUserAbb8.setOnClickListener(new View.OnClickListener() {
                                    @Override
                                    public void onClick(View view) {
                                        Intent launchNewIntent = new Intent(view.getContext(), UserProfileViewActivity.class);
                                        launchNewIntent.putExtra("type", "view");
                                        launchNewIntent.putExtra("has_contact_id", 1);
                                        launchNewIntent.putExtra("contact_id", contactId);
                                        view.getContext().startActivity(launchNewIntent);
                                    }
                                });
                            }
                        }
                    }
                    break;
                }
            }
        }
    }

    private void lectureVideoQuizCode(View coordinatorLayout, int videoLectureQuizStatus, Button buttonHasLectureChat,
                                  int lectureSessionId, String teacherDivisionTag) {
        buttonHasLectureChat.setVisibility(View.VISIBLE);
        buttonHasLectureChat.setTypeface(AppConstants.mTypefaceHeading);
        buttonHasLectureChat.setTextColor(ContextCompat.getColor(buttonHasLectureChat.getContext(), R.color.ColorWhite));

        // 1 = video lecture started, 2 video lecture not started
        if (USER_ACCOUNT_TYPE.equalsIgnoreCase("student")) {
            if(videoLectureQuizStatus > 1){
                buttonHasLectureChat.setText("Video Quiz Starting ...");
                buttonHasLectureChat.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        setSnackbar(coordinatorLayout, "Please wait for teacher to start the quiz", "alert");
                    }
                });
            }else{
                buttonHasLectureChat.setText("Click to enter Video Quiz!");
                buttonHasLectureChat.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("session_id", lectureSessionId);
                        launchNewIntent.putExtra("activity_title", teacherDivisionTag);
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            }
        } else if (USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
            if(videoLectureQuizStatus > 1){
                buttonHasLectureChat.setText("Start Video Quiz");
                buttonHasLectureChat.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("session_id", lectureSessionId);
                        launchNewIntent.putExtra("activity_title", teacherDivisionTag);
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            }else{
                buttonHasLectureChat.setText("Click to enter Video Quiz!");
                buttonHasLectureChat.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("session_id", lectureSessionId);
                        launchNewIntent.putExtra("activity_title", teacherDivisionTag);
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            }
        }
    }

    private void lectureVideoCode(View coordinatorLayout, int videoLectureStatus, Button buttonHasLectureChat,
                                  int lectureSessionId, String teacherDivisionTag) {
        buttonHasLectureChat.setVisibility(View.VISIBLE);
        buttonHasLectureChat.setTypeface(AppConstants.mTypefaceHeading);
        buttonHasLectureChat.setTextColor(ContextCompat.getColor(buttonHasLectureChat.getContext(), R.color.ColorWhite));

        // 1 = video lecture started, 2 video lecture not started
        if (USER_ACCOUNT_TYPE.equalsIgnoreCase("student")) {
            if(videoLectureStatus > 1){
                buttonHasLectureChat.setText("Video Lecture Starting ...");
                buttonHasLectureChat.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        setSnackbar(coordinatorLayout, "Please wait for teacher to start the lecture", "alert");
                    }
                });
            }else{
                buttonHasLectureChat.setText("Click to enter Video Lecture!");
                buttonHasLectureChat.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("session_id", lectureSessionId);
                        launchNewIntent.putExtra("activity_title", teacherDivisionTag);
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            }
        } else if (USER_ACCOUNT_TYPE.equalsIgnoreCase("teacher")) {
            if(videoLectureStatus > 1){
                buttonHasLectureChat.setText("Start Video Lecture");
                buttonHasLectureChat.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("session_id", lectureSessionId);
                        launchNewIntent.putExtra("activity_title", teacherDivisionTag);
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            }else{
                buttonHasLectureChat.setText("Click to enter Video Lecture!");
                buttonHasLectureChat.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                        launchNewIntent.putExtra("type", "view");
                        launchNewIntent.putExtra("session_id", lectureSessionId);
                        launchNewIntent.putExtra("activity_title", teacherDivisionTag);
                        view.getContext().startActivity(launchNewIntent);
                    }
                });
            }
        }
    }

    private void lectureChatCode(Button buttonHasLectureChat, int lectureSessionId, String teacherDivisionTag) {
        buttonHasLectureChat.setVisibility(View.VISIBLE);
        buttonHasLectureChat.setText("Lecture Chat");
        buttonHasLectureChat.setTypeface(AppConstants.mTypefaceHeading);
        buttonHasLectureChat.setTextColor(ContextCompat.getColor(buttonHasLectureChat.getContext(), R.color.ColorWhite));
        buttonHasLectureChat.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewSessionActivity.class);
                launchNewIntent.putExtra("type", "view");
                launchNewIntent.putExtra("session_id", lectureSessionId);
                launchNewIntent.putExtra("activity_title", teacherDivisionTag);
                view.getContext().startActivity(launchNewIntent);
            }
        });
    }

    public void setSnackbar(final View coordinatorLayout, final String message, String type) {
        switch (type) {
            case "alert":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.alert(snackbar).show();
                break;
            case "info":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.info(snackbar).show();
                break;
            case "info_long":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_INDEFINITE)
                        .setAction("Action", null);
                General.ColoredSnackbar.info(snackbar).show();
                break;
            case "warning":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.warning(snackbar).show();
                break;
            case "confirm":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.confirm(snackbar).show();
                break;
            case "undo":
                Snackbar snackbarLeaveApplied = Snackbar
                        .make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("UNDO", new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                Snackbar snackbarLeaveCancelled = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_SHORT);
                                General.ColoredSnackbar.alert(snackbarLeaveCancelled).show();
                            }
                        });
                General.ColoredSnackbar.confirm(snackbarLeaveApplied).show();
                break;
            default:
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.info(snackbar).show();
                break;
        }
    }

    @Override
    public boolean filter(String constraint) {
        return false;
    }

    static final class ChildViewHolder extends FlexibleViewHolder {

        private final LinearLayout linearLayoutRootLayoutTandATimetable, linearLayoutLectureNumberMain, linearLayoutLectureAbbMain,
                linearLayoutLectureImageMain;
        private final TextView textViewLectureNumber1, textViewLectureNumber2, textViewLectureNumber3, textViewLectureNumber4,
                textViewLectureNumber5, textViewLectureNumber6, textViewLectureNumber7, textViewLectureNumber8;

        private final RelativeLayout relativeLayoutLectureAbb1, relativeLayoutLectureAbb2, relativeLayoutLectureAbb3, relativeLayoutLectureAbb4,
                relativeLayoutLectureAbb5, relativeLayoutLectureAbb6, relativeLayoutLectureAbb7, relativeLayoutLectureAbb8;

        private final TextView textViewLectureAbb1, textViewLectureAbb2, textViewLectureAbb3, textViewLectureAbb4,
                textViewLectureAbb5, textViewLectureAbb6, textViewLectureAbb7, textViewLectureAbb8;

        private final RelativeLayout relativeLayoutLectureUserImageMain1, relativeLayoutLectureUserImageMain2, relativeLayoutLectureUserImageMain3,
                relativeLayoutLectureUserImageMain4, relativeLayoutLectureUserImageMain5, relativeLayoutLectureUserImageMain6,
                relativeLayoutLectureUserImageMain7, relativeLayoutLectureUserImageMain8;

        private final RelativeLayout relativeLayoutLectureUserImage1, relativeLayoutLectureUserImage2, relativeLayoutLectureUserImage3,
                relativeLayoutLectureUserImage4, relativeLayoutLectureUserImage5, relativeLayoutLectureUserImage6,
                relativeLayoutLectureUserImage7, relativeLayoutLectureUserImage8;

        private final CircleImageView circleImageViewLectureUserImage1, circleImageViewLectureUserImage2, circleImageViewLectureUserImage3, circleImageViewLectureUserImage4,
                circleImageViewLectureUserImage5, circleImageViewLectureUserImage6, circleImageViewLectureUserImage7, circleImageViewLectureUserImage8;

        private final RelativeLayout relativeLayoutOuterTextViewLectureUserAbb1, relativeLayoutOuterTextViewLectureUserAbb2, relativeLayoutOuterTextViewLectureUserAbb3,
                relativeLayoutOuterTextViewLectureUserAbb4, relativeLayoutOuterTextViewLectureUserAbb5, relativeLayoutOuterTextViewLectureUserAbb6,
                relativeLayoutOuterTextViewLectureUserAbb7, relativeLayoutOuterTextViewLectureUserAbb8;

        private final RelativeLayout relativeLayoutInnerTextViewLectureUserAbb1, relativeLayoutInnerTextViewLectureUserAbb2, relativeLayoutInnerTextViewLectureUserAbb3,
                relativeLayoutInnerTextViewLectureUserAbb4, relativeLayoutInnerTextViewLectureUserAbb5, relativeLayoutInnerTextViewLectureUserAbb6,
                relativeLayoutInnerTextViewLectureUserAbb7, relativeLayoutInnerTextViewLectureUserAbb8;

        private final TextView textViewLectureUserAbb1, textViewLectureUserAbb2, textViewLectureUserAbb3, textViewLectureUserAbb4,
                textViewLectureUserAbb5, textViewLectureUserAbb6, textViewLectureUserAbb7, textViewLectureUserAbb8;

        private final LinearLayout linearLayoutMainHoliday, linearLayoutMainDescriptionHoliday;
        private final RelativeLayout relativeLayoutHasImageHoliday;
        private final SquareLayout squareLayoutImageHoliday;
        private final ImageView imageViewImageHoliday;
        private final TextView textViewHeadingHolidayToday, textViewTitleHoliday, textViewStartDateHoliday,
                textViewEndDateHoliday, textViewDescriptionHoliday;

        private final Button buttonHasLectureChat;
        private final View viewDivider;


        private final CircularFillableLoaders circularFillableLoadersLectureAbb1,circularFillableLoadersLectureAbb2,circularFillableLoadersLectureAbb3,
                circularFillableLoadersLectureAbb4,circularFillableLoadersLectureAbb5,circularFillableLoadersLectureAbb6,
                circularFillableLoadersLectureAbb7,circularFillableLoadersLectureAbb8;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.circularFillableLoadersLectureAbb1 = view.findViewById(R.id.circular_fillable_loader_lecture_abb_1);
            this.circularFillableLoadersLectureAbb2 = view.findViewById(R.id.circular_fillable_loader_lecture_abb_2);
            this.circularFillableLoadersLectureAbb3 = view.findViewById(R.id.circular_fillable_loader_lecture_abb_3);
            this.circularFillableLoadersLectureAbb4 = view.findViewById(R.id.circular_fillable_loader_lecture_abb_4);
            this.circularFillableLoadersLectureAbb5 = view.findViewById(R.id.circular_fillable_loader_lecture_abb_5);
            this.circularFillableLoadersLectureAbb6 = view.findViewById(R.id.circular_fillable_loader_lecture_abb_6);
            this.circularFillableLoadersLectureAbb7 = view.findViewById(R.id.circular_fillable_loader_lecture_abb_7);
            this.circularFillableLoadersLectureAbb8 = view.findViewById(R.id.circular_fillable_loader_lecture_abb_8);

            this.linearLayoutRootLayoutTandATimetable = view.findViewById(R.id.root_layout_t_and_a_timetable);

            this.linearLayoutMainHoliday = view.findViewById(R.id.linear_layout_main_holiday);
            this.relativeLayoutHasImageHoliday = view.findViewById(R.id.relative_layout_has_image_holiday);
            this.squareLayoutImageHoliday = view.findViewById(R.id.square_layout_image_holiday);
            this.imageViewImageHoliday = view.findViewById(R.id.image_view_image_holiday);

            this.linearLayoutMainDescriptionHoliday = view.findViewById(R.id.linear_layout_main_description_holiday);
            this.textViewHeadingHolidayToday = view.findViewById(R.id.text_view_heading_holiday_today);
            this.textViewTitleHoliday = view.findViewById(R.id.text_view_title_holiday);
            this.textViewStartDateHoliday = view.findViewById(R.id.text_view_start_date_holiday);
            this.textViewEndDateHoliday = view.findViewById(R.id.text_view_end_date_holiday);
            this.textViewDescriptionHoliday = view.findViewById(R.id.text_view_description_holiday);

            this.linearLayoutLectureNumberMain = view.findViewById(R.id.linear_layout_lecture_number_main);
            this.textViewLectureNumber1 = view.findViewById(R.id.text_view_lecture_number_1);
            this.textViewLectureNumber2 = view.findViewById(R.id.text_view_lecture_number_2);
            this.textViewLectureNumber3 = view.findViewById(R.id.text_view_lecture_number_3);
            this.textViewLectureNumber4 = view.findViewById(R.id.text_view_lecture_number_4);
            this.textViewLectureNumber5 = view.findViewById(R.id.text_view_lecture_number_5);
            this.textViewLectureNumber6 = view.findViewById(R.id.text_view_lecture_number_6);
            this.textViewLectureNumber7 = view.findViewById(R.id.text_view_lecture_number_7);
            this.textViewLectureNumber8 = view.findViewById(R.id.text_view_lecture_number_8);

            this.linearLayoutLectureAbbMain = view.findViewById(R.id.linear_layout_lecture_abb_main);
            this.relativeLayoutLectureAbb1 = view.findViewById(R.id.linear_layout_lecture_abb_1);
            this.relativeLayoutLectureAbb2 = view.findViewById(R.id.linear_layout_lecture_abb_2);
            this.relativeLayoutLectureAbb3 = view.findViewById(R.id.linear_layout_lecture_abb_3);
            this.relativeLayoutLectureAbb4 = view.findViewById(R.id.linear_layout_lecture_abb_4);
            this.relativeLayoutLectureAbb5 = view.findViewById(R.id.linear_layout_lecture_abb_5);
            this.relativeLayoutLectureAbb6 = view.findViewById(R.id.linear_layout_lecture_abb_6);
            this.relativeLayoutLectureAbb7 = view.findViewById(R.id.linear_layout_lecture_abb_7);
            this.relativeLayoutLectureAbb8 = view.findViewById(R.id.linear_layout_lecture_abb_8);
            this.textViewLectureAbb1 = view.findViewById(R.id.text_view_lecture_abb_1);
            this.textViewLectureAbb2 = view.findViewById(R.id.text_view_lecture_abb_2);
            this.textViewLectureAbb3 = view.findViewById(R.id.text_view_lecture_abb_3);
            this.textViewLectureAbb4 = view.findViewById(R.id.text_view_lecture_abb_4);
            this.textViewLectureAbb5 = view.findViewById(R.id.text_view_lecture_abb_5);
            this.textViewLectureAbb6 = view.findViewById(R.id.text_view_lecture_abb_6);
            this.textViewLectureAbb7 = view.findViewById(R.id.text_view_lecture_abb_7);
            this.textViewLectureAbb8 = view.findViewById(R.id.text_view_lecture_abb_8);

            this.linearLayoutLectureImageMain = view.findViewById(R.id.linear_layout_lecture_image_main);
            this.relativeLayoutLectureUserImageMain1 = view.findViewById(R.id.relative_layout_lecture_user_image_main_1);
            this.relativeLayoutLectureUserImageMain2 = view.findViewById(R.id.relative_layout_lecture_user_image_main_2);
            this.relativeLayoutLectureUserImageMain3 = view.findViewById(R.id.relative_layout_lecture_user_image_main_3);
            this.relativeLayoutLectureUserImageMain4 = view.findViewById(R.id.relative_layout_lecture_user_image_main_4);
            this.relativeLayoutLectureUserImageMain5 = view.findViewById(R.id.relative_layout_lecture_user_image_main_5);
            this.relativeLayoutLectureUserImageMain6 = view.findViewById(R.id.relative_layout_lecture_user_image_main_6);
            this.relativeLayoutLectureUserImageMain7 = view.findViewById(R.id.relative_layout_lecture_user_image_main_7);
            this.relativeLayoutLectureUserImageMain8 = view.findViewById(R.id.relative_layout_lecture_user_image_main_8);

            this.relativeLayoutLectureUserImage1 = view.findViewById(R.id.relative_layout_image_view_lecture_user_image_1);
            this.relativeLayoutLectureUserImage2 = view.findViewById(R.id.relative_layout_image_view_lecture_user_image_2);
            this.relativeLayoutLectureUserImage3 = view.findViewById(R.id.relative_layout_image_view_lecture_user_image_3);
            this.relativeLayoutLectureUserImage4 = view.findViewById(R.id.relative_layout_image_view_lecture_user_image_4);
            this.relativeLayoutLectureUserImage5 = view.findViewById(R.id.relative_layout_image_view_lecture_user_image_5);
            this.relativeLayoutLectureUserImage6 = view.findViewById(R.id.relative_layout_image_view_lecture_user_image_6);
            this.relativeLayoutLectureUserImage7 = view.findViewById(R.id.relative_layout_image_view_lecture_user_image_7);
            this.relativeLayoutLectureUserImage8 = view.findViewById(R.id.relative_layout_image_view_lecture_user_image_8);

            this.circleImageViewLectureUserImage1 = view.findViewById(R.id.circle_image_view_lecture_user_image_1);
            this.circleImageViewLectureUserImage2 = view.findViewById(R.id.circle_image_view_lecture_user_image_2);
            this.circleImageViewLectureUserImage3 = view.findViewById(R.id.circle_image_view_lecture_user_image_3);
            this.circleImageViewLectureUserImage4 = view.findViewById(R.id.circle_image_view_lecture_user_image_4);
            this.circleImageViewLectureUserImage5 = view.findViewById(R.id.circle_image_view_lecture_user_image_5);
            this.circleImageViewLectureUserImage6 = view.findViewById(R.id.circle_image_view_lecture_user_image_6);
            this.circleImageViewLectureUserImage7 = view.findViewById(R.id.circle_image_view_lecture_user_image_7);
            this.circleImageViewLectureUserImage8 = view.findViewById(R.id.circle_image_view_lecture_user_image_8);

            this.relativeLayoutOuterTextViewLectureUserAbb1 = view.findViewById(R.id.relative_layout_outer_text_view_lecture_user_abb_1);
            this.relativeLayoutOuterTextViewLectureUserAbb2 = view.findViewById(R.id.relative_layout_outer_text_view_lecture_user_abb_2);
            this.relativeLayoutOuterTextViewLectureUserAbb3 = view.findViewById(R.id.relative_layout_outer_text_view_lecture_user_abb_3);
            this.relativeLayoutOuterTextViewLectureUserAbb4 = view.findViewById(R.id.relative_layout_outer_text_view_lecture_user_abb_4);
            this.relativeLayoutOuterTextViewLectureUserAbb5 = view.findViewById(R.id.relative_layout_outer_text_view_lecture_user_abb_5);
            this.relativeLayoutOuterTextViewLectureUserAbb6 = view.findViewById(R.id.relative_layout_outer_text_view_lecture_user_abb_6);
            this.relativeLayoutOuterTextViewLectureUserAbb7 = view.findViewById(R.id.relative_layout_outer_text_view_lecture_user_abb_7);
            this.relativeLayoutOuterTextViewLectureUserAbb8 = view.findViewById(R.id.relative_layout_outer_text_view_lecture_user_abb_8);

            this.relativeLayoutInnerTextViewLectureUserAbb1 = view.findViewById(R.id.relative_layout_inner_text_view_lecture_user_abb_1);
            this.relativeLayoutInnerTextViewLectureUserAbb2 = view.findViewById(R.id.relative_layout_inner_text_view_lecture_user_abb_2);
            this.relativeLayoutInnerTextViewLectureUserAbb3 = view.findViewById(R.id.relative_layout_inner_text_view_lecture_user_abb_3);
            this.relativeLayoutInnerTextViewLectureUserAbb4 = view.findViewById(R.id.relative_layout_inner_text_view_lecture_user_abb_4);
            this.relativeLayoutInnerTextViewLectureUserAbb5 = view.findViewById(R.id.relative_layout_inner_text_view_lecture_user_abb_5);
            this.relativeLayoutInnerTextViewLectureUserAbb6 = view.findViewById(R.id.relative_layout_inner_text_view_lecture_user_abb_6);
            this.relativeLayoutInnerTextViewLectureUserAbb7 = view.findViewById(R.id.relative_layout_inner_text_view_lecture_user_abb_7);
            this.relativeLayoutInnerTextViewLectureUserAbb8 = view.findViewById(R.id.relative_layout_inner_text_view_lecture_user_abb_8);

            this.textViewLectureUserAbb1 = view.findViewById(R.id.text_view_lecture_user_abb_1);
            this.textViewLectureUserAbb2 = view.findViewById(R.id.text_view_lecture_user_abb_2);
            this.textViewLectureUserAbb3 = view.findViewById(R.id.text_view_lecture_user_abb_3);
            this.textViewLectureUserAbb4 = view.findViewById(R.id.text_view_lecture_user_abb_4);
            this.textViewLectureUserAbb5 = view.findViewById(R.id.text_view_lecture_user_abb_5);
            this.textViewLectureUserAbb6 = view.findViewById(R.id.text_view_lecture_user_abb_6);
            this.textViewLectureUserAbb7 = view.findViewById(R.id.text_view_lecture_user_abb_7);
            this.textViewLectureUserAbb8 = view.findViewById(R.id.text_view_lecture_user_abb_8);

            this.buttonHasLectureChat = view.findViewById(R.id.button_active_lecture_chat);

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
        return "VacanciesMessagesSubItem[" + super.toString() + "]";
    }

}