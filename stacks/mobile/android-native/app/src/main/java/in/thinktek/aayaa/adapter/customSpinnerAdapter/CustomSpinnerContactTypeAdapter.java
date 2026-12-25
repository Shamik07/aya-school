package in.thinktek.aayaa.adapter.customSpinnerAdapter;

/**
 * Created by Shamik on 17-01-2017.
 */

import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.CircleProvider;

public class CustomSpinnerContactTypeAdapter extends BaseAdapter {

    Context context;
    int level[];
    LayoutInflater inflter;

    public CustomSpinnerContactTypeAdapter(Context applicationContext, int[] level) {
        this.context = applicationContext;
        this.level = level;
        inflter = (LayoutInflater.from(applicationContext));
    }

    @Override
    public int getCount() {
        return level.length;
    }

    @Override
    public Object getItem(int i) {
        return null;
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        view = inflter.inflate(R.layout.custom_spinner_items, null);
        TextView names = view.findViewById(R.id.textView);
        switch(level[i]){
            case 0:{
                names.setText("phone");
                names.setBackground(ContextCompat.getDrawable(view.getContext(), CircleProvider.BubbleChat(USER_SUB_ACCOUNT_TYPE)));
            }break;

            case 1:{
                names.setText("website");
                names.setBackground(ContextCompat.getDrawable(view.getContext(), CircleProvider.BubbleChat(USER_SUB_ACCOUNT_TYPE)));
            }break;

            case 2:{
                names.setText("email");
                names.setBackground(ContextCompat.getDrawable(view.getContext(), CircleProvider.BubbleChat(USER_SUB_ACCOUNT_TYPE)));
            }break;

            case 3:{
                names.setText("twitter");
                names.setBackground(ContextCompat.getDrawable(view.getContext(), CircleProvider.BubbleChat(USER_SUB_ACCOUNT_TYPE)));
            }break;

            case 4:{
                names.setText("facebook");
                names.setBackground(ContextCompat.getDrawable(view.getContext(), CircleProvider.BubbleChat(USER_SUB_ACCOUNT_TYPE)));
            }break;

            case 5:{
                names.setText("whatsapp");
                names.setBackground(ContextCompat.getDrawable(view.getContext(), CircleProvider.BubbleChat(USER_SUB_ACCOUNT_TYPE)));
            }break;

            case 6:{
                names.setText("share");
                names.setBackground(ContextCompat.getDrawable(view.getContext(), CircleProvider.BubbleChat(USER_SUB_ACCOUNT_TYPE)));
            }break;
        }
        return view;
    }
}

