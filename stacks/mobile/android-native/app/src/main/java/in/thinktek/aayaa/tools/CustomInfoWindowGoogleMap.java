package in.thinktek.aayaa.tools;

import static in.thinktek.aayaa.tools.AppConstants.mTypefaceHeading;
import static in.thinktek.aayaa.tools.AppConstants.mTypefaceSubHeading;

import android.app.Activity;
import android.content.Context;
import android.view.View;
import android.widget.TextView;

import androidx.constraintlayout.widget.ConstraintLayout;

import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.model.Marker;

import in.thinktek.aayaa.R;

public class CustomInfoWindowGoogleMap implements GoogleMap.InfoWindowAdapter {

    private Context context;

    public CustomInfoWindowGoogleMap(Context ctx){
        context = ctx;
    }

    @Override
    public View getInfoWindow(Marker marker) {
        return null;
    }

    @Override
    public View getInfoContents(Marker marker) {
        View view = ((Activity)context).getLayoutInflater()
                .inflate(R.layout.vacancy_info_window, null);

        ConstraintLayout constraintLayoutInfoWindow = view.findViewById(R.id.root_layout_info_window);
        TextView textViewTitle = view.findViewById(R.id.text_view_title);
        TextView textViewSubTitle = view.findViewById(R.id.text_view_sub_title);

        textViewTitle.setText(marker.getTitle());
        textViewSubTitle.setText(marker.getSnippet());

        textViewTitle.setTypeface(mTypefaceHeading);
        textViewSubTitle.setTypeface(mTypefaceSubHeading);

        return view;
    }
}
