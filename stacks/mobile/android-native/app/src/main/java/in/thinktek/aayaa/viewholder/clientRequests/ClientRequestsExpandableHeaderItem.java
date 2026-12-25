package in.thinktek.aayaa.viewholder.clientRequests;

import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.graphics.drawable.Drawable;
import android.util.Log;
import android.view.View;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.StaggeredGridLayoutManager;

import java.util.ArrayList;
import java.util.List;

import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.items.IExpandable;
import eu.davidea.flexibleadapter.items.IHeader;
import eu.davidea.flexibleadapter.utils.DrawableUtils;
import eu.davidea.viewholders.ExpandableViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.AppConstants;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.viewholder.clientRequests.ClientRequestsExpandableHeaderItem.ClientRequestsExpandableHeaderViewHolder;

/**
 * Created by shamik on 20-07-2016.
 */

public class ClientRequestsExpandableHeaderItem extends ClientRequestsAbstractModelItem<ClientRequestsExpandableHeaderViewHolder>
        implements IExpandable<ClientRequestsExpandableHeaderViewHolder, ClientRequestsSubItem>,
        IHeader<ClientRequestsExpandableHeaderViewHolder> {

    public static final String TAG = ClientRequestsExpandableHeaderItem.class.getSimpleName();

    /* Flags for FlexibleAdapter */
    private boolean mExpanded = false;

    /* subItems list */
    private List<ClientRequestsSubItem> clientRequestsSubItems;

    public ClientRequestsExpandableHeaderItem(String id) {
        super(id);
        setDraggable(false);
        setHidden(false);
        setExpanded(true);
        setSelectable(false);
    }
    

    @Override
    public boolean isExpanded() {
        return mExpanded;
    }

    @Override
    public void setExpanded(boolean expanded) {
        mExpanded = expanded;
    }

    @Override
    public int getExpansionLevel() {
        return 0;
    }

    @Override
    public List<ClientRequestsSubItem> getSubItems() {
        return clientRequestsSubItems;
    }

    public final boolean hasSubItems() {
        return clientRequestsSubItems!= null && clientRequestsSubItems.size() > 0;
    }

    public boolean removeSubItem(ClientRequestsSubItem item) {
        return item != null && clientRequestsSubItems.remove(item);
    }

    public boolean removeSubItem(int position) {
        if (clientRequestsSubItems != null && position >= 0 && position < clientRequestsSubItems.size()) {
            clientRequestsSubItems.remove(position);
            return true;
        }
        return false;
    }

    public void addClientRequestsSubItem(ClientRequestsSubItem clientRequestsSubItem) {
        if (clientRequestsSubItems == null)
            clientRequestsSubItems = new ArrayList<ClientRequestsSubItem>();
        clientRequestsSubItems.add(clientRequestsSubItem);
    }

    public void addSubItem(int position, ClientRequestsSubItem subItem) {
        if (clientRequestsSubItems != null && position >= 0 && position < clientRequestsSubItems.size()) {
            clientRequestsSubItems.add(position, subItem);
        } else
            addClientRequestsSubItem(subItem);
    }

    @Override
    public int getLayoutRes() {
        return R.layout.recycler_header_item;
    }

    @Override
    public ClientRequestsExpandableHeaderViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ClientRequestsExpandableHeaderViewHolder(view, adapter);
    }

    @Override
    public void bindViewHolder(FlexibleAdapter adapter, ClientRequestsExpandableHeaderViewHolder holder,
                               int position, List payloads) {
        if (payloads.size() > 0) {
            Log.i(this.getClass().getSimpleName(), "ClientRequestsExpandableHeaderItem Payload " + payloads);
        } else {
            holder.mTitle.setText(getClientRequestHeaderType());
            holder.mTitle.setTypeface(mTypefaceHeading);
            Log.d(TAG, "ColorFloatingHeaderText " + String.valueOf(
                    ColorProvider.ColorFloatingHeaderText(AppConstants.USER_SUB_ACCOUNT_TYPE)));
            holder.mTitle.setTextColor(ContextCompat.getColor(holder.itemView.getContext(),
                    ColorProvider.ColorFloatingHeaderText(AppConstants.USER_SUB_ACCOUNT_TYPE)));

            final ClientRequestsExpandableHeaderViewHolder clientRequestsExpandableHeaderViewHolder = holder;

            setHeaderColors(clientRequestsExpandableHeaderViewHolder, isExpanded());
            holder.itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Log.d(TAG, "onClick");
                    clientRequestsExpandableHeaderViewHolder.toggleExpansion();
                    setHeaderColors(clientRequestsExpandableHeaderViewHolder, isExpanded());
                }
            });
        }
    }

    private void setHeaderColors(ClientRequestsExpandableHeaderViewHolder holder,
                                 boolean isExpanded) {
        if(isExpanded){
            Drawable drawable = DrawableUtils.getSelectableBackgroundCompat(
                    ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorFloatingHeader(AppConstants.USER_SUB_ACCOUNT_TYPE)), // normal background
                    ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary(AppConstants.USER_SUB_ACCOUNT_TYPE)), // pressed background
                    ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorAccent(AppConstants.USER_SUB_ACCOUNT_TYPE)) // ripple color
            );
            DrawableUtils.setBackgroundCompat(holder.mRoot, drawable);
        }else{
            Drawable drawable = DrawableUtils.getSelectableBackgroundCompat(
                    ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorFloatingDarkHeader(AppConstants.USER_SUB_ACCOUNT_TYPE)), // normal background
                    ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorPrimary(AppConstants.USER_SUB_ACCOUNT_TYPE)), // pressed background
                    ContextCompat.getColor(holder.itemView.getContext(),
                            ColorProvider.ColorAccent(AppConstants.USER_SUB_ACCOUNT_TYPE)) // ripple color
            );
            DrawableUtils.setBackgroundCompat(holder.mRoot, drawable);
        }
    }

    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static class ClientRequestsExpandableHeaderViewHolder extends ExpandableViewHolder {
        public TextView mTitle;
        private RelativeLayout mRoot;

        private ClientRequestsExpandableHeaderViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter, true);//True for sticky
            mTitle = view.findViewById(R.id.text_view_header_title);
            mRoot = view.findViewById(R.id.header_root_layout);

            if (itemView.getLayoutParams() instanceof StaggeredGridLayoutManager.LayoutParams) {
                ((StaggeredGridLayoutManager.LayoutParams) itemView.getLayoutParams()).setFullSpan(true);
            }
        }

        @Override
        protected boolean isViewExpandableOnClick() {
            return true;//true by default
        }

        @Override
        protected void expandView(int position) {
            super.expandView(position);
            //Let's notify the item has been expanded
            if (mAdapter.isExpanded(position)) mAdapter.notifyItemChanged(position, true);
        }

        @Override
        protected void collapseView(int position) {
            super.collapseView(position);
            //Let's notify the item has been collapsed
            if (!mAdapter.isExpanded(position)) mAdapter.notifyItemChanged(position, true);
        }

        @Override
        protected boolean isViewCollapsibleOnClick() {
            return true;//default=true
        }

        @Override
        protected boolean isViewCollapsibleOnLongClick() {
            return true;//default=true
        }

        @Override
        protected boolean shouldNotifyParentOnClick() {
            return true;//default=false
        }

        @Override
        protected void toggleExpansion() {
            super.toggleExpansion(); //If overridden, you must call the super method
        }
    }

    @Override
    public String toString() {
        return "ClientRequestsExpandableHeaderItem[" + super.toString()
                + "//ClientRequestsSubItems" + clientRequestsSubItems + "]";
    }

}
