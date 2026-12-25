package in.thinktek.aayaa.viewholder.manageContent;

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;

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
import in.thinktek.aayaa.tools.MyApplication;
import in.thinktek.aayaa.tools.SquareLayout;
import in.thinktek.aayaa.ui.activity.createEditView.manageContent.CreateEditViewManageContentAppsActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageContentAppsSimpleItem extends ManageContentAppsAbstractModelItem<ManageContentAppsSimpleItem.ParentViewHolder>
        implements IFlexible<ManageContentAppsSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = ManageContentAppsSimpleItem.class.getSimpleName();

    public ManageContentAppsSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_manage_content_library_apps;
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
            holder.cardViewRootLayout.setVisibility(getManageContentAppsRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewRootLayout.getVisibility() == View.VISIBLE) {

            holder.cardViewRootLayout.setCardBackgroundColor(ContextCompat.getColor(
                    holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(holder.cardViewRootLayout.getContext().getResources()
                    .getDimension(R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(holder.cardViewRootLayout.getContext().getResources()
                    .getDimension(R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);

            holder.textViewManageContentAppsTitle.setText(getManageContentAppTitle());
            holder.textViewManageContentAppsTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewManageContentAppsTitle.setTextColor(ContextCompat.getColor(
                    holder.textViewManageContentAppsTitle.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewManageContentAppsAuthor.setText(getManageContentAppAuthor());
            holder.textViewManageContentAppsAuthor.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewManageContentAppsAuthor.setTextColor(ContextCompat.getColor(
                    holder.textViewManageContentAppsAuthor.getContext(), ColorProvider.ColorPrimaryText()));

            holder.textViewManageContentAppsRatings.setText(getManageContentAppRating());
            holder.textViewManageContentAppsRatings.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewManageContentAppsRatings.setTextColor(ContextCompat.getColor(
                    holder.textViewManageContentAppsRatings.getContext(), ColorProvider.ColorPrimaryText()));

            holder.textViewManageContentAppsDescription.setText(getManageContentAppDescription());
            holder.textViewManageContentAppsDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewManageContentAppsDescription.setTextColor(ContextCompat.getColor(
                    holder.textViewManageContentAppsDescription.getContext(), ColorProvider.ColorPrimaryText()));

            holder.textViewSchoolName.setText("Sch - " + getManageContentAppSchoolTitle());
            holder.textViewSchoolName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSchoolName.setTextColor(ContextCompat.getColor(
                    holder.textViewSchoolName.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewSubject.setText("Sub - " + getManageContentAppSubjectTitle());
            holder.textViewSubject.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSubject.setTextColor(ContextCompat.getColor(
                    holder.textViewSubject.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewUserDownloads.setText("Dwn - " + String.valueOf(getManageContentAppClickCount()));
            holder.textViewUserDownloads.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewUserDownloads.setTextColor(ContextCompat.getColor(
                    holder.textViewUserDownloads.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewUserDateCreated.setText("Dte - " + getDateCreated());
            holder.textViewUserDateCreated.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewUserDateCreated.setTextColor(ContextCompat.getColor(
                    holder.textViewUserDateCreated.getContext(), ColorProvider.ColorSecondaryText()));

            if (getManageContentAppIsPublic() > 0) {
                holder.imageViewManageContentAppsIsPublic.setImageResource(R.drawable.ic_request_approved_24dp);
            } else {
                holder.imageViewManageContentAppsIsPublic.setVisibility(View.INVISIBLE);
            }


            String libraryAppsImage = getManageContentAppImageLink();
            if (libraryAppsImage != null) {
                if (libraryAppsImage.endsWith("gif")) {
                    Glide.with(holder.itemView.getContext())
                            .load(libraryAppsImage)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.imageViewManageContentAppsPic);
                } else {
                    Glide.with(holder.itemView.getContext())
                            .asBitmap()
                            .load(libraryAppsImage)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.imageViewManageContentAppsPic);
                }
            } else {
                Glide.with(holder.imageViewManageContentAppsPic.getContext()).clear(
                        holder.imageViewManageContentAppsPic.getRootView());
                holder.imageViewManageContentAppsPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }

            boolean appInstalled = appInstalledOrNot(getManageContentAppPackageName());

            if (appInstalled) {
                holder.buttonManageContentAppsButton.setText(R.string.open);
                holder.buttonManageContentAppsButton.setBackgroundColor(ContextCompat.getColor(
                        holder.itemView.getContext(), ColorProvider.ColorPrimary("Main")));
            } else {
                holder.buttonManageContentAppsButton.setText(R.string.download);
                holder.buttonManageContentAppsButton.setBackgroundColor(ContextCompat.getColor(
                        holder.itemView.getContext(), ColorProvider.ColorPrimary("Guest")));
            }

            holder.imageViewManageContentAppsPic.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewManageContentAppsActivity.class);
                    launchNewIntent.putExtra("type", "edit");
                    launchNewIntent.putExtra("activity_title", getManageContentAppTitle());
                    launchNewIntent.putExtra("library_app_id", getManageContentAppId());
                    view.getContext().startActivity(launchNewIntent);
                }
            });

            holder.buttonManageContentAppsButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if (appInstalledOrNot(getManageContentAppPackageName())) {
                        Intent LaunchIntent = view.getContext().getPackageManager()
                                .getLaunchIntentForPackage(getManageContentAppPackageName());
                        view.getContext().startActivity(LaunchIntent);
                    } else {
                        try {
                            view.getContext().startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + getManageContentAppPackageName())));
                        } catch (android.content.ActivityNotFoundException anfe) {
                            view.getContext().startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/apps/details?id=" + getManageContentAppPackageName())));
                        }
                    }
                }
            });
        }

        // this will be highlighted
        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getManageContentAppTitle() != null && getManageContentAppTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewManageContentAppsTitle, getManageContentAppTitle(), adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setManageContentAppsAdapterPosition(holder.getAdapterPosition());
    }

    private boolean appInstalledOrNot(String uri) {
        PackageManager pm = MyApplication.getAppContext().getPackageManager();
        boolean app_installed;
        try {
            pm.getPackageInfo(uri, PackageManager.GET_ACTIVITIES);
            app_installed = true;
        } catch (PackageManager.NameNotFoundException e) {
            app_installed = false;
        }
        return app_installed;
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getManageContentAppTitle() != null) {
            name = getManageContentAppTitle();
            Log.v(TAG, "filter called! " + getManageContentAppTitle().toLowerCase().trim().contains(constraint));
        }
        return (getManageContentAppTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private TextView textViewManageContentAppsTitle, textViewManageContentAppsAuthor, textViewManageContentAppsRatings,
                textViewManageContentAppsDescription;
        private CardView cardViewRootLayout;
        private SquareLayout squareLayoutManageContentAppsPic;
        private ImageView imageViewManageContentAppsPic, imageViewManageContentAppsIsPublic;
        private Button buttonManageContentAppsButton;
        public Context mContext;
        private TextView textViewSchoolName, textViewSubject, textViewUserDownloads, textViewUserDateCreated;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.cardViewRootLayout = (CardView) view.findViewById(R.id.root_layout);
            this.squareLayoutManageContentAppsPic = (SquareLayout) view.findViewById(R.id.square_layout_library_apps_pic);
            this.imageViewManageContentAppsPic = (ImageView) view.findViewById(R.id.image_view_library_apps_pic);
            this.textViewManageContentAppsTitle = (TextView) view.findViewById(R.id.text_view_library_apps_title);
            this.textViewManageContentAppsAuthor = (TextView) view.findViewById(R.id.text_view_library_apps_author);
            this.textViewManageContentAppsRatings = (TextView) view.findViewById(R.id.text_view_library_apps_ratings);
            this.textViewManageContentAppsDescription = (TextView) view.findViewById(R.id.text_view_library_apps_description);
            this.buttonManageContentAppsButton = (Button) view.findViewById(R.id.button_library_apps_button);
            this.textViewSchoolName = (TextView) view.findViewById(R.id.text_view_school_name);
            this.textViewSubject = (TextView) view.findViewById(R.id.text_view_subject);
            this.textViewUserDownloads = (TextView) view.findViewById(R.id.text_view_user_downloads);
            this.textViewUserDateCreated = (TextView) view.findViewById(R.id.text_view_user_date_created);
            this.imageViewManageContentAppsIsPublic = (ImageView) view.findViewById(R.id.image_view_is_public);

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
        return "ManageContentAppsSimpleItem[" + super.toString() + "]";
    }

}