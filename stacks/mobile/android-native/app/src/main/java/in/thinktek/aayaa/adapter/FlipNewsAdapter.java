package in.thinktek.aayaa.adapter;

/**
 * Created by Shamik on 02-09-2016.
 */

import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.View.OnClickListener;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.lists.social.NewsPagesListModel;

public class FlipNewsAdapter extends BaseAdapter implements OnClickListener {

    public interface Callback{
        public void onPageRequested(int page);
    }

    static class Item {
        static long id = 0;

        long mId;

        public Item() {
            mId = id++;
        }

        long getId(){
            return mId;
        }
    }

    private LayoutInflater inflater;
    private Callback callback;
    private FloatingActionButton fabStart,fabEnd;
    private List<NewsPagesListModel> listOfNewsPagesListModel;
    private NewsPagesListModel newsPagesListModel;

    private List<Item> items = new ArrayList<Item>();

    public FlipNewsAdapter(Context context,
                           List<NewsPagesListModel> listOfNewsPagesListModel,
                           FloatingActionButton mFabStart,
                           FloatingActionButton mFabEnd) {
        inflater = LayoutInflater.from(context);
        this.fabStart = mFabStart;
        this.fabEnd = mFabEnd;
        this.listOfNewsPagesListModel = listOfNewsPagesListModel;

        for(int i = 0 ; i < listOfNewsPagesListModel.size() ; i++){
            items.add(new Item());
        }
    }

    public void setCallback(Callback callback) {
        this.callback = callback;
    }

    @Override
    public int getCount() {
        return items.size();
    }

    @Override
    public Object getItem(int position) {
        return position;
    }

    @Override
    public long getItemId(int position) {
        return items.get(position).getId();
    }

    @Override
    public boolean hasStableIds() {
        return true;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if(convertView == null){
            holder = new ViewHolder();
            convertView = inflater.inflate(R.layout.flip_page, parent, false);

            holder.textContent = convertView.findViewById(R.id.text_view_news_content);
            holder.imageViewNewsImage = convertView.findViewById(R.id.image_view_news_pic);

            convertView.setTag(holder);
        }else{
            holder = (ViewHolder) convertView.getTag();
        }

        newsPagesListModel = listOfNewsPagesListModel.get(position);

        int hasImage = newsPagesListModel.getHasImage();
        String imageLink = newsPagesListModel.getImageLink();
        int hasText = newsPagesListModel.getHasText();
        String text = newsPagesListModel.getText();

        if(hasText > 0){
            holder.textContent.setVisibility(View.VISIBLE);
            holder.textContent.setText(text);
            holder.textContent.setTypeface(mTypefaceHeading);
        }else{
            holder.textContent.setVisibility(View.GONE);
        }

        if(hasImage > 0){
            holder.imageViewNewsImage.setVisibility(View.VISIBLE);
            if (imageLink != null) {
                if (imageLink.endsWith("gif")) {
                    Glide.with(holder.imageViewNewsImage.getContext())
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.imageViewNewsImage);
                } else {
                    Glide.with(holder.imageViewNewsImage.getContext())
                            .asBitmap()
                            .load(imageLink)
                            .apply(new RequestOptions()
                                    .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                                    .fitCenter())
                            .into(holder.imageViewNewsImage);
                }
            } else {
                // make sure Glide doesn't load anything into this view until told otherwise
                Glide.with(holder.imageViewNewsImage.getContext()).clear(
                        holder.imageViewNewsImage.getRootView());
                // remove the placeholder (optional); read comments below
                holder.imageViewNewsImage.setImageResource(R.drawable.ic_account_circle_grey_400_24dp);
            }
        }else{
            holder.imageViewNewsImage.setVisibility(View.GONE);
        }

        fabStart.setOnClickListener(this);
        fabEnd.setOnClickListener(this);

        return convertView;
    }

    static class ViewHolder{
        TextView textContent;
        ImageView imageViewNewsImage;
    }

    @Override
    public void onClick(View v) {
        switch(v.getId()){
            case R.id.fab_start:
                if(callback != null){
                    callback.onPageRequested(0);
                }
                break;
            case R.id.fab_end:
                if(callback != null){
                    callback.onPageRequested(getCount()-1);
                }
                break;
        }
    }

    public void addItems(int amount) {
        for(int i = 0 ; i<amount ; i++){
            items.add(new Item());
        }
        notifyDataSetChanged();
    }

    public void addItemsBefore(int amount) {
        for(int i = 0 ; i<amount ; i++){
            items.add(0, new Item());
        }
        notifyDataSetChanged();
    }

}
