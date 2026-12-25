package in.thinktek.aayaa.adapter.customSpinnerAdapter;

/**
 * Created by Shamik on 17-01-2017.
 */

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import in.thinktek.aayaa.R;

public class CustomSpinnerBloodGroupAdapter extends BaseAdapter {

    Context context;
    int level[];
    LayoutInflater inflter;

    public CustomSpinnerBloodGroupAdapter(Context applicationContext, int[] level) {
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
        TextView names = (TextView) view.findViewById(R.id.textView);
        switch(level[i]){
            case 0:{
                names.setText("NA");
            }break;
            case 1:{
                names.setText("O +");
            }break;

            case 2:{
                names.setText("O -");
            }break;

            case 3:{
                names.setText("A +");
            }break;

            case 4:{
                names.setText("A -");
            }break;

            case 5:{
                names.setText("B +");
            }break;

            case 6:{
                names.setText("B -");
            }break;

            case 7:{
                names.setText("AB +");
            }break;

            case 8:{
                names.setText("AB -");
            }break;

            default:{
                names.setText("AB -");
            }break;
        }
        names.setBackgroundResource(R.drawable.circle_blood_group);
        return view;
    }
}

