package in.thinktek.aayaa.adapter;

import java.util.List;

import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.items.AbstractFlexibleItem;

/**
 * Created by shamik on 20-07-2016.
 */

public class AppFlexibleAdapter extends FlexibleAdapter<AbstractFlexibleItem> {

    public AppFlexibleAdapter(List<AbstractFlexibleItem> items, Object listeners) {
        super(items, listeners, true);
    }

    /*@Override
    public void updateDataSet(List<AbstractFlexibleItem> items, boolean animate) {
        super.updateDataSet(items, animate);
    }

    @Override
    public long getItemId(int position) {
        return super.getItemId(position);
    }

    @Override
    public synchronized void filterItems(@NonNull List<AbstractFlexibleItem> unfilteredItems) {
        super.filterItems(unfilteredItems);
    }

    @Override
    public void setHasStableIds(boolean hasStableIds) {
        super.setHasStableIds(hasStableIds);
    }*/
}