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
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.browser.customtabs.CustomTabsIntent;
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
import in.thinktek.aayaa.ui.activity.createEditView.manageContent.CreateEditViewManageContentBooksActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageContentBooksSimpleItem extends ManageContentBooksAbstractModelItem<ManageContentBooksSimpleItem.ParentViewHolder>
        implements IFlexible<ManageContentBooksSimpleItem.ParentViewHolder>, IFilterable<String> {

    public static final String TAG = ManageContentBooksSimpleItem.class.getSimpleName();

    public ManageContentBooksSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_manage_content_library_books;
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
            holder.cardViewRootLayout.setVisibility(getManageContentBooksRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.cardViewRootLayout.getVisibility() == View.VISIBLE) {
            holder.cardViewRootLayout.setCardBackgroundColor(ContextCompat.getColor(
                    holder.cardViewRootLayout.getContext(),
                    ColorProvider.ColorCardBackground()));
            holder.cardViewRootLayout.setRadius(
                    holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_elevation));
            holder.cardViewRootLayout.setCardElevation(
                    holder.cardViewRootLayout.getContext().getResources().getDimension(R.dimen.card_radius));
            holder.cardViewRootLayout.setUseCompatPadding(false);


            holder.textViewManageContentBooksTitle.setText(getManageContentBookTitle());
            holder.textViewManageContentBooksTitle.setTypeface(AppConstants.mTypefaceHeading);
            holder.textViewManageContentBooksTitle.setTextColor(ContextCompat.getColor(holder.textViewManageContentBooksTitle.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

            holder.textViewManageContentBooksAuthor.setText(getManageContentBookAuthor());
            holder.textViewManageContentBooksAuthor.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewManageContentBooksAuthor.setTextColor(ContextCompat.getColor(holder.textViewManageContentBooksAuthor.getContext(), ColorProvider.ColorPrimaryText()));

            holder.textViewManageContentBooksPages.setText(String.valueOf(getManageContentBookNumberOfPages()));
            holder.textViewManageContentBooksPages.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewManageContentBooksPages.setTextColor(ContextCompat.getColor(holder.textViewManageContentBooksPages.getContext(), ColorProvider.ColorPrimaryText()));

            holder.textViewManageContentBooksDescription.setText(getManageContentBookDescription());
            holder.textViewManageContentBooksDescription.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewManageContentBooksDescription.setTextColor(ContextCompat.getColor(holder.textViewManageContentBooksDescription.getContext(), ColorProvider.ColorPrimaryText()));

            holder.textViewSchoolName.setText("Sch - " + getManageContentBookSchoolTitle());
            holder.textViewSchoolName.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSchoolName.setTextColor(ContextCompat.getColor(holder.textViewSchoolName.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewSubject.setText("Sub - " + getManageContentBookSubjectTitle());
            holder.textViewSubject.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewSubject.setTextColor(ContextCompat.getColor(holder.textViewSubject.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewUserDownloads.setText("Dwn - " + String.valueOf(getManageContentBookClickCount()));
            holder.textViewUserDownloads.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewUserDownloads.setTextColor(ContextCompat.getColor(holder.textViewUserDownloads.getContext(), ColorProvider.ColorSecondaryText()));

            holder.textViewUserDateCreated.setText("Dte - " + getDateCreated());
            holder.textViewUserDateCreated.setTypeface(AppConstants.mTypefaceSubHeading);
            holder.textViewUserDateCreated.setTextColor(ContextCompat.getColor(holder.textViewUserDateCreated.getContext(), ColorProvider.ColorSecondaryText()));

            if (getManageContentBookIsPublic() > 0) {
                holder.imageViewManageContentAppsIsPublic.setImageResource(R.drawable.ic_request_approved_24dp);
            } else {
                holder.imageViewManageContentAppsIsPublic.setVisibility(View.INVISIBLE);
            }

            String libraryBooksImage = getManageContentBookImageLink();
            if (libraryBooksImage != null) {
                if (libraryBooksImage.endsWith("gif")) {
                    Glide.with(holder.itemView.getContext())
                            .load(libraryBooksImage)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.imageViewManageContentBooksPic);
                } else {
                    Glide.with(holder.itemView.getContext())
                            .asBitmap()
                            .load(libraryBooksImage)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.imageViewManageContentBooksPic);
                }
            } else {
                Glide.with(holder.imageViewManageContentBooksPic.getContext()).clear(
                        holder.imageViewManageContentBooksPic.getRootView());
                holder.imageViewManageContentBooksPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }

            holder.imageViewManageContentBooksPic.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewManageContentBooksActivity.class);
                    launchNewIntent.putExtra("type", "edit");
                    launchNewIntent.putExtra("activity_title", getManageContentBookTitle());
                    launchNewIntent.putExtra("library_book_id", getManageContentBookId());
                    view.getContext().startActivity(launchNewIntent);
                }
            });

            holder.buttonManageContentBooksButton.setText(R.string.open);
            holder.buttonManageContentBooksButton.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Main")));
            /*
            boolean appInstalled = appInstalledOrNot(getManageContentBooksStoreId());

            if(appInstalled){
                holder.buttonManageContentBooksButton.setText(R.string.open);
                holder.buttonManageContentBooksButton.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Main")));
            }else{
                holder.buttonManageContentBooksButton.setText(R.string.download);
                holder.buttonManageContentBooksButton.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Guest")));
            }
            */


            holder.buttonManageContentBooksButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    /*
                    if(appInstalledOrNot(getManageContentBooksStoreId())){
                        Intent LaunchIntent = view.getContext().getPackageManager()
                                .getLaunchIntentForPackage(getManageContentBooksStoreId());
                        view.getContext().startActivity(LaunchIntent);
                    }else{
                        try {
                            view.getContext().startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + getManageContentBooksStoreId())));
                        } catch (android.content.ActivityNotFoundException anfe) {
                            view.getContext().startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/books/details?id=" + getManageContentBooksStoreId())));
                        }
                    }
                    */
                    Uri uri = Uri.parse(getManageContentBookLink());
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

        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getManageContentBookTitle() != null && getManageContentBookTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewManageContentBooksTitle, getManageContentBookTitle(),
                            adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setManageContentBooksAdapterPosition(holder.getAdapterPosition());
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
        // Log.v(TAG, "filter called! "+getTitle().toLowerCase().trim().contains(constraint));
        String name = "";

        if (getManageContentBookTitle() != null) {
            name = getManageContentBookTitle();
            Log.v(TAG, "filter called! " + getManageContentBookTitle().toLowerCase().trim().contains(constraint));
        }

        return (getManageContentBookTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private TextView textViewManageContentBooksTitle, textViewManageContentBooksAuthor, textViewManageContentBooksPages,
                textViewManageContentBooksDescription;
        private CardView cardViewRootLayout;
        private LinearLayout rootLayoutManageContentBooks;
        private SquareLayout squareLayoutManageContentBooksPic;
        private ImageView imageViewManageContentBooksPic, imageViewManageContentAppsIsPublic;
        private Button buttonManageContentBooksButton;
        public Context mContext;
        private TextView textViewSchoolName, textViewSubject, textViewUserDownloads, textViewUserDateCreated;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.cardViewRootLayout = (CardView) view.findViewById(R.id.root_layout);
            this.squareLayoutManageContentBooksPic = (SquareLayout) view.findViewById(R.id.square_layout_library_books_pic);
            this.imageViewManageContentBooksPic = (ImageView) view.findViewById(R.id.image_view_library_books_pic);
            this.textViewManageContentBooksTitle = (TextView) view.findViewById(R.id.text_view_library_books_title);
            this.textViewManageContentBooksAuthor = (TextView) view.findViewById(R.id.text_view_library_books_author);
            this.textViewManageContentBooksPages = (TextView) view.findViewById(R.id.text_view_library_books_pages);
            this.textViewManageContentBooksDescription = (TextView) view.findViewById(R.id.text_view_library_books_description);
            this.buttonManageContentBooksButton = (Button) view.findViewById(R.id.button_library_books_button);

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
        return "ManageContentBooksSimpleItem[" + super.toString() + "]";
    }

}