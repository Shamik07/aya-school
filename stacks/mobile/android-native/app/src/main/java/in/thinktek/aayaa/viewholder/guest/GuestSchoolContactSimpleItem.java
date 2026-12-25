package in.thinktek.aayaa.viewholder.guest;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.Manifest;
import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.browser.customtabs.CustomTabsIntent;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import org.sufficientlysecure.htmltextview.HtmlTextView;

import java.util.List;

import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.flexibleadapter.utils.FlexibleUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;

/**
 * Created by shamik on 20-07-2016.
 */

public class GuestSchoolContactSimpleItem extends GuestSchoolContactAbstractModelItem<GuestSchoolContactSimpleItem.ParentViewHolder>
        implements IFlexible<GuestSchoolContactSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = GuestSchoolContactSimpleItem.class.getSimpleName();

    public GuestSchoolContactSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_guest_contacts;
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
            holder.cardViewRootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewRootLayout.getVisibility() == View.VISIBLE) {
            holder.cardViewRootLayout.setCardBackgroundColor(ContextCompat.getColor(
                    holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(holder.cardViewRootLayout.getContext().getResources().getDimension(
                    R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(holder.cardViewRootLayout.getContext().getResources().getDimension(
                    R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            holder.textViewGuestContactTitle.setText(getGuestContactName());
            holder.textViewGuestContactTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewGuestContactTitle.setTextColor(ContextCompat.getColor(holder.textViewGuestContactTitle.getContext(),
                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));

            holder.htmlTextViewGuestContactDescription.setHtml(getGuestContactDescription());
            holder.htmlTextViewGuestContactDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.htmlTextViewGuestContactDescription.setTextColor(ContextCompat.getColor(
                    holder.htmlTextViewGuestContactDescription.getContext(),
                    ColorProvider.ColorSecondaryText()));

            switch (getGuestContactType().toLowerCase()) {
                case "phone": // Phone
                {
                    holder.itemView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent callIntent = new Intent(Intent.ACTION_CALL);
                            callIntent.setData(Uri.parse(getGuestContactDescription()));
                            if (ActivityCompat.checkSelfPermission(view.getContext(),
                                    Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
                                return;
                            }
                            view.getContext().startActivity(callIntent);
                        }
                    });
                    holder.imageViewGuestContact.setImageDrawable(ContextCompat.getDrawable(
                            holder.itemView.getContext(), R.drawable.ic_call_grey_800_24dp));
                }
                break;

                case "website":  // Website
                {
                    holder.imageViewGuestContact.setImageDrawable(ContextCompat.getDrawable(
                            holder.itemView.getContext(), R.drawable.ic_web_grey_800_24dp));
                    holder.itemView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Uri uri = Uri.parse(getGuestContactDescription());
                            // create an intent builder
                            CustomTabsIntent.Builder intentBuilder = new CustomTabsIntent.Builder();
                            // Begin customizing
                            // set toolbar colors
                            intentBuilder.setToolbarColor(ContextCompat.getColor(view.getContext(),
                                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            intentBuilder.setSecondaryToolbarColor(ContextCompat.getColor(view.getContext(),
                                    ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            // set start and exit animations
                            intentBuilder.setStartAnimations(view.getContext(), android.R.anim.slide_out_right,
                                    android.R.anim.slide_in_left);
                            intentBuilder.setExitAnimations(view.getContext(), android.R.anim.slide_in_left,
                                    android.R.anim.slide_out_right);
                            // build custom tabs intent
                            CustomTabsIntent customTabsIntent = intentBuilder.build();
                            // launch the url
                            customTabsIntent.launchUrl(view.getContext(), uri);
                        }
                    });
                }
                break;

                case "email": // Email
                {
                    holder.imageViewGuestContact.setImageDrawable(ContextCompat.getDrawable(holder.itemView.getContext(),
                            R.drawable.ic_email_grey_800_24dp));
                    holder.itemView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Intent intent = new Intent(Intent.ACTION_SEND);
                            intent.setData(Uri.parse("mailto:"));
                            intent.setType("text/plain");
                            intent.putExtra(Intent.EXTRA_EMAIL, new String[]{getGuestContactDescription()});
                            intent.putExtra(Intent.EXTRA_SUBJECT, "Hi there !");
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);//Min SDK 15
                            view.getContext().startActivity(Intent.createChooser(intent, "Send mail..."));
                        }
                    });
                }
                break;

                case "twitter": // Twitter
                {
                    holder.imageViewGuestContact.setImageDrawable(ContextCompat.getDrawable(holder.itemView.getContext(),
                            R.drawable.ic_twitter_icon));
                    holder.itemView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Uri uri = Uri.parse(getGuestContactDescription());
                            // create an intent builder
                            CustomTabsIntent.Builder intentBuilder = new CustomTabsIntent.Builder();
                            // Begin customizing
                            // set toolbar colors
                            intentBuilder.setToolbarColor(ContextCompat.getColor(view.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            intentBuilder.setSecondaryToolbarColor(ContextCompat.getColor(view.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            // set start and exit animations
                            intentBuilder.setStartAnimations(view.getContext(), android.R.anim.slide_out_right, android.R.anim.slide_in_left);
                            intentBuilder.setExitAnimations(view.getContext(), android.R.anim.slide_in_left,
                                    android.R.anim.slide_out_right);
                            // build custom tabs intent
                            CustomTabsIntent customTabsIntent = intentBuilder.build();
                            // launch the url
                            customTabsIntent.launchUrl(view.getContext(), uri);
                        }
                    });
                }
                break;

                case "facebook": // Facebook
                {
                    holder.imageViewGuestContact.setImageDrawable(ContextCompat.getDrawable(holder.itemView.getContext(),
                            R.drawable.ic_facebook_icon));
                    holder.itemView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            Uri uri = Uri.parse(getGuestContactDescription());
                            // create an intent builder
                            CustomTabsIntent.Builder intentBuilder = new CustomTabsIntent.Builder();
                            // Begin customizing
                            // set toolbar colors
                            intentBuilder.setToolbarColor(ContextCompat.getColor(view.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            intentBuilder.setSecondaryToolbarColor(ContextCompat.getColor(view.getContext(), ColorProvider.ColorPrimary(USER_SUB_ACCOUNT_TYPE)));
                            // set start and exit animations
                            intentBuilder.setStartAnimations(view.getContext(), android.R.anim.slide_out_right, android.R.anim.slide_in_left);
                            intentBuilder.setExitAnimations(view.getContext(), android.R.anim.slide_in_left,
                                    android.R.anim.slide_out_right);
                            // build custom tabs intent
                            CustomTabsIntent customTabsIntent = intentBuilder.build();
                            // launch the url
                            customTabsIntent.launchUrl(view.getContext(), uri);
                        }
                    });
                }
                break;

                case "whatsapp": // WhatsApp
                {
                    holder.itemView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            String url = "https://api.whatsapp.com/send?phone=" + getGuestContactDescription();
                            Intent intent = new Intent(Intent.ACTION_VIEW);
                            intent.setData(Uri.parse(url));
                            view.getContext().startActivity(Intent.createChooser(intent, "Send mail..."));
                        }
                    });
                    holder.imageViewGuestContact.setImageDrawable(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.ic_whatsapp));
                }
                break;

                case "share": // Share
                {
                    holder.imageViewGuestContact.setImageDrawable(ContextCompat.getDrawable(holder.itemView.getContext(), R.drawable.ic_share_grey_800_24dp));
                    holder.itemView.setOnClickListener(new View.OnClickListener() {
                        @Override
                        public void onClick(View view) {
                            String message = getGuestContactDescription() + "\n\n" + view.getContext().getResources().getString(R.string.sent_via_message) + " " +
                                    view.getContext().getResources().getString(R.string.app_name) + ". " + view.getContext().getResources().getString(R.string.download) + " " + view.getContext().getResources().getString(R.string.app_name) +
                                    " " + view.getContext().getResources().getString(R.string.at) + " " + view.getContext().getResources().getString(R.string.google_play_url);
                            Intent shareIntent = new Intent(Intent.ACTION_SEND);
                            shareIntent.setType("text/plain");
                            //shareIntent.putExtra(Intent.EXTRA_SUBJECT, mLocationName);
                            shareIntent.putExtra(Intent.EXTRA_TEXT, message);
                            view.getContext().startActivity(Intent.createChooser(shareIntent, view.getContext().getResources().getString(R.string.share_to)));
                        }
                    });
                }
                break;
            }
        }

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getGuestContactName() != null && getGuestContactName().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewGuestContactTitle, getGuestContactName(),
                            adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setGuestContactAdapterPosition(holder.getAdapterPosition());
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getGuestContactName() != null) {
            name = getGuestContactName();
            Log.v(TAG, "filter called! " + getGuestContactName().toLowerCase().trim().contains(constraint));
        }
        return (getGuestContactName() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private TextView textViewGuestContactTitle;
        private HtmlTextView htmlTextViewGuestContactDescription;
        private ImageView imageViewGuestContact;
        private CardView cardViewRootLayout;
        public Context mContext;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.cardViewRootLayout = view.findViewById(R.id.root_layout);

            this.textViewGuestContactTitle = view.findViewById(R.id.text_view_guest_contacts_title);
            this.htmlTextViewGuestContactDescription = view.findViewById(R.id.html_text_view_guest_contacts_description);

            this.imageViewGuestContact = view.findViewById(R.id.image_view_guest_contacts);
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
        return "GuestSchoolContactSimpleItem[" + super.toString() + "]";
    }

}