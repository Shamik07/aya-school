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
import in.thinktek.aayaa.ui.activity.createEditView.manageContent.CreateEditViewManageContentGamesActivity;

/**
 * Created by shamik on 20-07-2016.
 */

public class ManageContentGamesSimpleItem extends ManageContentGamesAbstractModelItem<ManageContentGamesSimpleItem.ParentViewHolder>
        implements IFlexible<ManageContentGamesSimpleItem.ParentViewHolder>, IFilterable<String>{

    public static final String TAG = ManageContentGamesSimpleItem.class.getSimpleName();

    public ManageContentGamesSimpleItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_manage_content_library_games;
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
            holder.cardViewRootLayout.setVisibility(getManageContentGamesRootLayout());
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

                holder.textViewManageContentGamesTitle.setText(getManageContentGameTitle());
                holder.textViewManageContentGamesTitle.setTypeface(AppConstants.mTypefaceHeading);
                holder.textViewManageContentGamesTitle.setTextColor(ContextCompat.getColor(holder.textViewManageContentGamesTitle.getContext(), ColorProvider.ColorUserPrimaryText(USER_SUB_ACCOUNT_TYPE)));

                holder.textViewManageContentGamesAuthor.setText(getManageContentGameAuthor());
                holder.textViewManageContentGamesAuthor.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewManageContentGamesAuthor.setTextColor(ContextCompat.getColor(holder.textViewManageContentGamesAuthor.getContext(), ColorProvider.ColorPrimaryText()));

                holder.textViewManageContentGamesRatings.setText(getManageContentGameRating());
                holder.textViewManageContentGamesRatings.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewManageContentGamesRatings.setTextColor(ContextCompat.getColor(holder.textViewManageContentGamesRatings.getContext(), ColorProvider.ColorPrimaryText()));

                holder.textViewManageContentGamesDescription.setText(getManageContentGameDescription());
                holder.textViewManageContentGamesDescription.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewManageContentGamesDescription.setTextColor(ContextCompat.getColor(holder.textViewManageContentGamesDescription.getContext(), ColorProvider.ColorPrimaryText()));

                holder.textViewSchoolName.setText("School - "+getManageContentGameSchoolTitle());
                holder.textViewSchoolName.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewSchoolName.setTextColor(ContextCompat.getColor(holder.textViewSchoolName.getContext(), ColorProvider.ColorSecondaryText()));

                holder.textViewSubject.setText("Subject - "+getManageContentGameSubjectTitle());
                holder.textViewSubject.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewSubject.setTextColor(ContextCompat.getColor(holder.textViewSubject.getContext(), ColorProvider.ColorSecondaryText()));

                holder.textViewUserDownloads.setText("Click count - "+String.valueOf(getManageContentGameClickCount()));
                holder.textViewUserDownloads.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewUserDownloads.setTextColor(ContextCompat.getColor(holder.textViewUserDownloads.getContext(), ColorProvider.ColorSecondaryText()));

                holder.textViewUserDateCreated.setText("Date - "+getDateCreated());
                holder.textViewUserDateCreated.setTypeface(AppConstants.mTypefaceSubHeading);
                holder.textViewUserDateCreated.setTextColor(ContextCompat.getColor(holder.textViewUserDateCreated.getContext(), ColorProvider.ColorSecondaryText()));

                if(getManageContentGameIsPublic() > 0){
                    holder.imageViewManageContentGamesIsPublic.setImageResource(R.drawable.ic_request_approved_24dp);
                }else{
                    holder.imageViewManageContentGamesIsPublic.setVisibility(View.INVISIBLE);
                }

                String libraryGamesImage = getManageContentGameImageLink();
                if (libraryGamesImage != null) {
                    if (libraryGamesImage.endsWith("gif")) {
                        Glide.with(holder.itemView.getContext())
                                .load(libraryGamesImage)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewManageContentGamesPic);
                    } else {
                        Glide.with(holder.itemView.getContext())
                                .asBitmap()
                                .load(libraryGamesImage)
                                .apply(new RequestOptions()
                                        .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                        .fitCenter())
                                .into(holder.imageViewManageContentGamesPic);
                    }
                } else {
                    Glide.with(holder.imageViewManageContentGamesPic.getContext()).clear(
                            holder.imageViewManageContentGamesPic.getRootView());
                    holder.imageViewManageContentGamesPic.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
                }

                boolean appInstalled = appInstalledOrNot(getManageContentGamePackageName());

                if(appInstalled){
                    holder.buttonManageContentGamesButton.setText(R.string.open);
                    holder.buttonManageContentGamesButton.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Main")));
                }else{
                    holder.buttonManageContentGamesButton.setText(R.string.download);
                    holder.buttonManageContentGamesButton.setBackgroundColor(ContextCompat.getColor(holder.itemView.getContext(), ColorProvider.ColorPrimary("Guest")));
                }

                holder.imageViewManageContentGamesPic.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        Intent launchNewIntent = new Intent(view.getContext(), CreateEditViewManageContentGamesActivity.class);
                        launchNewIntent.putExtra("type","edit");
                        launchNewIntent.putExtra("activity_title",getManageContentGameTitle());
                        launchNewIntent.putExtra("library_game_id",getManageContentGameId());
                        view.getContext().startActivity(launchNewIntent);
                    }
                });

                holder.buttonManageContentGamesButton.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if(appInstalledOrNot(getManageContentGamePackageName())){
                            Intent LaunchIntent = view.getContext().getPackageManager()
                                    .getLaunchIntentForPackage(getManageContentGamePackageName());
                            view.getContext().startActivity(LaunchIntent);
                        }else{
                            try {
                                view.getContext().startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=" + getManageContentGamePackageName())));
                            } catch (android.content.ActivityNotFoundException anfe) {
                                view.getContext().startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://play.google.com/store/games/details?id=" + getManageContentGamePackageName())));
                            }
                        }
                    }
                });
            }


        String filter = adapter.getFilter(String.class);
        if (adapter.hasFilter()) {
            Context context = holder.itemView.getContext();
            if (filter != null) {
                if (getManageContentGameTitle() != null && getManageContentGameTitle().toLowerCase().trim().contains(filter)) {
                    FlexibleUtils.highlightText(holder.textViewManageContentGamesTitle, getManageContentGameTitle(),
                            adapter.getFilter(String.class),
                            context.getResources().getColor(ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
                }
            }
        }

        setManageContentGamesAdapterPosition(holder.getAdapterPosition());
    }

    private boolean appInstalledOrNot(String uri) {
        PackageManager pm = MyApplication.getAppContext().getPackageManager();
        boolean app_installed;
        try {
            pm.getPackageInfo(uri, PackageManager.GET_ACTIVITIES);
            app_installed = true;
        }
        catch (PackageManager.NameNotFoundException e) {
            app_installed = false;
        }
        return app_installed;
    }

    @Override
    public boolean filter(String constraint) {
        String name = "";
        if (getManageContentGameTitle() != null) {
            name = getManageContentGameTitle();
            Log.v(TAG, "filter called! " + getManageContentGameTitle().toLowerCase().trim().contains(constraint));
        }
        return (getManageContentGameTitle() != null && name.toLowerCase().trim().contains(constraint));
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ParentViewHolder extends ExpandableViewHolder {

        private TextView textViewManageContentGamesTitle,textViewManageContentGamesAuthor,textViewManageContentGamesRatings,
                textViewManageContentGamesDescription;
        private CardView cardViewRootLayout;
        private SquareLayout squareLayoutManageContentGamesPic;
        private ImageView imageViewManageContentGamesPic,imageViewManageContentGamesIsPublic;
        private Button buttonManageContentGamesButton;
        public Context mContext;
        private TextView textViewSchoolName, textViewSubject, textViewUserDownloads, textViewUserDateCreated;

        private ParentViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.mContext = view.getContext();
            this.cardViewRootLayout = (CardView) view.findViewById(R.id.root_layout);
            this.squareLayoutManageContentGamesPic = (SquareLayout) view.findViewById(R.id.square_layout_library_games_pic);
            this.imageViewManageContentGamesPic = (ImageView) view.findViewById(R.id.image_view_library_games_pic);
            this.textViewManageContentGamesTitle = (TextView) view.findViewById(R.id.text_view_library_games_title);
            this.textViewManageContentGamesAuthor = (TextView) view.findViewById(R.id.text_view_library_games_author);
            this.textViewManageContentGamesRatings = (TextView) view.findViewById(R.id.text_view_library_games_ratings);
            this.textViewManageContentGamesDescription = (TextView) view.findViewById(R.id.text_view_library_games_description);
            this.buttonManageContentGamesButton = (Button) view.findViewById(R.id.button_library_games_button);
            this.textViewSchoolName = (TextView) view.findViewById(R.id.text_view_school_name);
            this.textViewSubject = (TextView) view.findViewById(R.id.text_view_course_year);
            this.textViewUserDownloads = (TextView) view.findViewById(R.id.text_view_user_downloads);
            this.textViewUserDateCreated = (TextView) view.findViewById(R.id.text_view_user_date_created);
            this.imageViewManageContentGamesIsPublic = (ImageView) view.findViewById(R.id.image_view_is_public);
            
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
        return "ManageContentConversationGameQuestionsSimpleItem[" + super.toString() + "]";
    }

}