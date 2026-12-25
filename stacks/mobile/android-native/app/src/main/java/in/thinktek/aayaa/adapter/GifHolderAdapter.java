package in.thinktek.aayaa.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;

import java.util.List;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.model.Image;

/**
 * Created by Shamik on 30-08-2016.
 */

public class GifHolderAdapter extends RecyclerView.Adapter<GifHolderAdapter.MyViewHolder> {

    private List<Image> images;
    private Context mContext;

    public class MyViewHolder extends RecyclerView.ViewHolder {
        public ImageView thumbnail;

        public MyViewHolder(View view) {
            super(view);
            thumbnail = view.findViewById(R.id.thumbnail);
        }
    }


    public GifHolderAdapter(Context context, List<Image> images) {
        mContext = context;
        this.images = images;
    }

    @Override
    public MyViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View itemView = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.gallery_thumbnail, parent, false);

        return new MyViewHolder(itemView);
    }

    @Override
    public void onBindViewHolder(MyViewHolder holder, int position) {
        Image image = images.get(position);
        /*
        Glide.with(mContext).load(image.getMedium())
                .thumbnail(0.5f)
                .crossFade()
                .diskCacheStrategy(DiskCacheStrategy.ALL)
                .into(holder.thumbnail);
                */
        /*Glide.with(mContext)
                .load(image.getMedium())
                .asBitmap()
                .centerCrop()
                //.diskCacheStrategy(DiskCacheStrategy.ALL)
                .placeholder(R.mipmap.ic_app_main)
                .into(holder.thumbnail);*/

        if (image.getMedium().endsWith("gif")) {
            Glide.with(mContext)
                    .load(image.getMedium())
                    .apply(new RequestOptions()
                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                            .diskCacheStrategy(DiskCacheStrategy.ALL)
                            .fitCenter())
                    .thumbnail(Glide.with(mContext)
                    .load(R.drawable.gif_loading))
                    .into(holder.thumbnail);
        } else {
            Glide.with(mContext)
                    .asBitmap()
                    .load(image.getMedium())
                    .apply(new RequestOptions()
                            .placeholder(R.drawable.ic_account_box_grey_800_24dp)
                            .fitCenter())
                    .into(holder.thumbnail);
        }
    }

    @Override
    public int getItemCount() {
        return images.size();
    }
}
