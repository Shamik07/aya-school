package in.thinktek.aayaa.viewholder.subscription.clientNote;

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
import in.thinktek.aayaa.ui.activity.createEditView.manageSubscriptions.CreateEditViewClientNoteActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ClientReminderNotesSubItem extends ClientReminderNotesAbstractModelItem<ClientReminderNotesSubItem.ChildViewHolder>
        implements ISectionable<ClientReminderNotesSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = ClientReminderNotesSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;

    public ClientReminderNotesSubItem(String id) {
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
        return R.layout.list_item_client_notes;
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
            holder.cardViewRootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewRootLayout.getVisibility() == View.VISIBLE) {
            holder.cardViewRootLayout.setCardBackgroundColor(
                    ContextCompat.getColor(holder.cardViewRootLayout.getContext(),
                            ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(
                    holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(
                    holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            holder.textViewTitle.setText(getGuestSchoolTitle());
            holder.textViewTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewTitle.setTextColor(ContextCompat.getColor(holder.textViewTitle.getContext(),
                    ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewSchoolName.setText(getGuestSchoolTitle());
            holder.textViewSchoolName.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewSchoolName.setTextColor(ContextCompat.getColor(holder.textViewSchoolName.getContext(),
                    ColorProvider.ColorPrimaryText()));

            holder.textViewDateCreated.setText(getDateCreated());
            holder.textViewDateCreated.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDateCreated.setTextColor(ContextCompat.getColor(holder.textViewDateCreated.getContext(),
                    ColorProvider.ColorSecondaryText()));

            holder.textViewCreatedBy.setText(getCreatedByUserName());
            holder.textViewCreatedBy.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewCreatedBy.setTextColor(ContextCompat.getColor(holder.textViewCreatedBy.getContext(),
                    ColorProvider.ColorSecondaryText()));

            if(getIsReminder() > 0){
                holder.textViewReminderDate.setText("Date - "+getReminderDate());
                holder.textViewReminderDate.setVisibility(View.VISIBLE);
                holder.textViewReminderDate.setTypeface(AppConstants.mTypefaceSubHeading);
                if(getReminderSent() > 0){
                    holder.textViewReminderDate.setTextColor(ContextCompat.getColor(holder.textViewCreatedBy.getContext(),
                            R.color.ColorGreen));
                }else{
                    holder.textViewReminderDate.setTextColor(ContextCompat.getColor(holder.textViewCreatedBy.getContext(),
                            R.color.ColorRed));
                }
            }else{
                holder.textViewReminderDate.setVisibility(View.GONE);
            }

            holder.textViewDescription.setText("Description - "+getDescription());
            holder.textViewDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewDescription.setTextColor(ContextCompat.getColor(holder.textViewDescription.getContext(),
                    ColorProvider.ColorSecondaryText()));
            holder.textViewDescription.setVisibility(View.VISIBLE);

            if (getGuestSchoolHasImage() > 0) {
                holder.circleImageViewUserPic.setVisibility(View.VISIBLE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.GONE);
                holder.textViewUserAbb.setVisibility(View.GONE);

                String imageLink = getGuestSchoolImageLink();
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
                        ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                holder.circleImageViewUserPic.setBorderWidth(CIRCLE_STROKE_MEDIUM);
            } else {
                holder.circleImageViewUserPic.setVisibility(View.GONE);

                holder.relativeLayoutInnerTextViewUserAbb.setVisibility(View.VISIBLE);
                holder.textViewUserAbb.setVisibility(View.VISIBLE);

                holder.textViewUserAbb.setText(getGuestSchoolAbb());
                holder.textViewUserAbb.setTypeface(mTypefaceHeading);
                holder.relativeLayoutInnerTextViewUserAbb.setBackground(ContextCompat.getDrawable(
                        holder.relativeLayoutInnerTextViewUserAbb.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
                holder.textViewUserAbb.setBackground(ContextCompat.getDrawable(holder.textViewUserAbb.getContext(),
                        CircleProvider.ColorDark(USER_SUB_ACCOUNT_TYPE)));
            }


            holder.linearLayoutMain.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewClientNoteActivity.class);
                    launchNewIntent.putExtra("type", "view");
                    launchNewIntent.putExtra("client_note_id", getClientNoteId());
                    launchNewIntent.putExtra("title", getTitle());
                    launchNewIntent.putExtra("description", getDescription());
                    launchNewIntent.putExtra("is_reminder", getIsReminder());
                    launchNewIntent.putExtra("reminder_date", getReminderDate());
                    launchNewIntent.putExtra("date_created", getDateCreated());
                    launchNewIntent.putExtra("date_modified", getDateModified());
                    launchNewIntent.putExtra("user_name", getCreatedByUserName());
                    launchNewIntent.putExtra("user_has_image", getCreatedByUserHasImage());
                    launchNewIntent.putExtra("user_image_link", getCreatedByUserImageLink());
                    launchNewIntent.putExtra("user_abb", getCreatedByUserAbb());
                    launchNewIntent.putExtra("reminder_sent", getReminderSent());
                    launchNewIntent.putExtra("reminder_sent", getReminderSent());
                    launchNewIntent.putExtra("guest_school_title", getGuestSchoolTitle());
                    launchNewIntent.putExtra("guest_school_has_image", getGuestSchoolHasImage());
                    launchNewIntent.putExtra("guest_school_image_link", getGuestSchoolImageLink());
                    launchNewIntent.putExtra("guest_school_abb", getGuestSchoolAbb());
                    view.getContext().startActivity(launchNewIntent);
                }
            });
        }

        // this will be highlighted
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getTitle() != null && getTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewTitle, getTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getTitle() != null) {
            name = getTitle();
            Log.v(TAG, "filter called! " + getTitle().toLowerCase().trim().contains(constraint));
        }
        return (getTitle() != null && name.toLowerCase().trim().contains(constraint));
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private CardView cardViewRootLayout;
        private LinearLayout linearLayoutMain;
        private TextView textViewTitle;
        private RelativeLayout relativeLayoutImageMain, relativeLayoutInnerTextViewUserAbb;
        private CircleImageView circleImageViewUserPic;
        private TextView textViewUserAbb, textViewSchoolName, textViewDateCreated,
                textViewCreatedBy, textViewDescription, textViewReminderDate;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.linearLayoutMain = view.findViewById(R.id.linear_layout_main);

            this.textViewTitle = view.findViewById(R.id.text_view_title);

            this.relativeLayoutImageMain = view.findViewById(R.id.relative_layout_image_main);

            this.circleImageViewUserPic = view.findViewById(R.id.circle_image_view_user_pic);


            this.relativeLayoutInnerTextViewUserAbb = view.findViewById(R.id.relative_layout_inner_text_view_user_abb);
            this.textViewUserAbb = view.findViewById(R.id.text_view_user_abb);

            this.textViewSchoolName = view.findViewById(R.id.text_view_school_name);
            this.textViewCreatedBy = view.findViewById(R.id.text_view_created_by);
            this.textViewReminderDate = view.findViewById(R.id.text_view_reminder_date);
            this.textViewDescription = view.findViewById(R.id.text_view_description);

            this.textViewDateCreated = view.findViewById(R.id.text_view_date_created);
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
        return "ClientReminderNotesSubItem[" + super.toString() + "]";
    }

}