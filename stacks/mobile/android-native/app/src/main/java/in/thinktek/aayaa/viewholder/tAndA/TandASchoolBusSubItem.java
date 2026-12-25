package in.thinktek.aayaa.viewholder.tAndA;

import static in.thinktek.aayaa.tools.AppConstants.USER_LAT;
import static in.thinktek.aayaa.tools.AppConstants.USER_LON;
import static in.thinktek.aayaa.tools.AppConstants.USER_SUB_ACCOUNT_TYPE;

import android.Manifest;
import android.animation.Animator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.location.Criteria;
import android.location.Location;
import android.location.LocationManager;
import android.net.Uri;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.RelativeLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.transition.Transition;
import com.google.android.gms.maps.CameraUpdate;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapView;
import com.google.android.gms.maps.MapsInitializer;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.BitmapDescriptor;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.LatLngBounds;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import in.thinktek.aayaa.tools.firebase.AyaRealtimeNode;
import in.thinktek.aayaa.tools.firebase.FirebaseRealtimeAdapter;
import com.google.firebase.database.ValueEventListener;

import java.util.List;

import eu.davidea.flexibleadapter.FlexibleAdapter;
import eu.davidea.flexibleadapter.helpers.AnimatorHelper;
import eu.davidea.flexibleadapter.items.IFilterable;
import eu.davidea.flexibleadapter.items.IFlexible;
import eu.davidea.flexibleadapter.items.IHeader;
import eu.davidea.flexibleadapter.items.ISectionable;
import eu.davidea.viewholders.FlexibleViewHolder;
import in.thinktek.aayaa.R;
import in.thinktek.aayaa.tools.ColorProvider;
import in.thinktek.aayaa.tools.General;
import in.thinktek.aayaa.tools.SquareLayout;

/**
 * Created by shamik on 20-07-2016.
 */

public class TandASchoolBusSubItem extends TandASchoolBusAbstractModelItem<TandASchoolBusSubItem.ChildViewHolder>
        implements ISectionable<TandASchoolBusSubItem.ChildViewHolder, IHeader>, IFilterable<String> {

    public static final String TAG = TandASchoolBusSubItem.class.getSimpleName();

    /**
     * The header of this item
     */
    private IHeader header;
    private double schoolBusLat, schoolBusLon;
    private AyaRealtimeNode databaseReferenceMain, databaseReferenceSchoolBus,
            databaseReferenceSchoolBusLocation;

    private GoogleMap googleMapMain;

    public TandASchoolBusSubItem(String id) {
        super(id);
        setDraggable(false);
        setSwipeable(false);
    }

    @Override
    public IHeader getHeader() {
        return header;
    }

    @Override
    public void setHeader(IHeader header) {
        this.header = header;
    }

    @Override
    public int getLayoutRes() {
        return R.layout.list_item_t_and_a_school_bus;
    }

    @Override
    public ChildViewHolder createViewHolder(View view, FlexibleAdapter adapter) {
        return new ChildViewHolder(view, adapter);
    }

    @SuppressLint("WrongConstant")
    @Override
    public void bindViewHolder(FlexibleAdapter<IFlexible> adapter, ChildViewHolder holder,
                               int position, List<Object> payloads) {
        try {
            holder.rootLayout.setVisibility(getRootLayout());
        } catch (Exception e) {
            Log.d(TAG, "Unable to set UI");
        }

        if (holder.rootLayout.getVisibility() == View.VISIBLE) {
            final ChildViewHolder childViewHolder = holder;

            holder.rootLayout.setBackgroundColor(ContextCompat.getColor(
                    holder.rootLayout.getContext(), ColorProvider.ColorBackground()));

            databaseReferenceMain = FirebaseRealtimeAdapter.getReference();
            databaseReferenceSchoolBus = databaseReferenceMain.
                    child("guest_school_id_" + String.valueOf(getGuestSchoolId()))
                    .child("school_bus")
                    .child("school_bus_id_" + String.valueOf(getSchoolBusId()));

            databaseReferenceSchoolBusLocation = databaseReferenceSchoolBus.child("location");
            databaseReferenceSchoolBusLocation.addValueEventListener(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot dataSnapshot) {
                    schoolBusLat = (double) dataSnapshot.child("lat").getValue();
                    schoolBusLon = (double) dataSnapshot.child("lon").getValue();
                    setMapLocation(childViewHolder.mapViewMap.getContext(),
                            getSchoolBusHasImage(),
                            getSchoolBusImageLink(),
                            getSchoolBusTitle());
                }

                @Override
                public void onCancelled(@NonNull DatabaseError databaseError) {
                    Log.w(TAG, "Failed to read value.", databaseError.toException());
                }
            });

            if (holder.mapViewMap != null) {
                // Set the map ready callback to receive the GoogleMap object
                holder.mapViewMap.onCreate(null);
                holder.mapViewMap.getMapAsync(new OnMapReadyCallback() {
                    @Override
                    public void onMapReady(GoogleMap googleMap) {
                        View coordinatorLayout = getCoordinatorLayout();
                        MapsInitializer.initialize(childViewHolder.mapViewMap.getContext());
                        googleMapMain = googleMap;
                        googleMapMain.getUiSettings().setMyLocationButtonEnabled(true);

                        // Get LocationManager object
                        LocationManager locationManager = (LocationManager) childViewHolder.mapViewMap.getContext().getSystemService(
                                Context.LOCATION_SERVICE);
                        // Create a criteria object to retrieve provider
                        Criteria criteria = new Criteria();
                        // Get the name of the best provider
                        String provider = null;
                        if (locationManager != null) {
                            // Get Current Location
                            if (ActivityCompat.checkSelfPermission(childViewHolder.mapViewMap.getContext(),
                                    Manifest.permission.ACCESS_FINE_LOCATION)
                                    != PackageManager.PERMISSION_GRANTED
                                    && ActivityCompat.checkSelfPermission(childViewHolder.mapViewMap.getContext(),
                                    Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                                // TODO: Consider calling
                                //    ActivityCompat#requestPermissions
                                // here to request the missing permissions, and then overriding
                                //   public void onRequestPermissionsResult(int requestCode, String[] permissions,
                                //                                          int[] grantResults)
                                // to handle the case where the user grants the permission. See the documentation
                                // for ActivityCompat#requestPermissions for more details.
                                return;
                            } else {
                                setSnackbar(coordinatorLayout, "Location access required to send attendance ... ", "info");
                            }

                            provider = locationManager.getBestProvider(criteria, true);
                            Location myLocation = locationManager.getLastKnownLocation(provider);
                            //latitude of location
                            USER_LAT = myLocation.getLatitude();

                            //longitude og location
                            USER_LON = myLocation.getLongitude();

                            googleMapMain.setMyLocationEnabled(true);
                            googleMapMain.getUiSettings().setZoomControlsEnabled(true);

                            if(USER_LAT != 0 ||
                                    USER_LON != 0 ){
                                setMapLocation(childViewHolder.mapViewMap.getContext(),
                                        getSchoolBusHasImage(),
                                        getSchoolBusImageLink(),
                                        getSchoolBusTitle());
                            }
                        }
                    }
                });
            }

            holder.buttonSchoolBus.setVisibility(View.GONE);

            holder.fabDirections.setBackgroundColor(ContextCompat.getColor(holder.fabDirections.getContext(),
                    ColorProvider.ColorAccent(USER_SUB_ACCOUNT_TYPE)));
            holder.fabDirections.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Uri gmmIntentUri = Uri.parse("google.navigation:q=" + String.valueOf(schoolBusLat) + ","
                            + String.valueOf(schoolBusLon)); // "google.navigation:q=28.5675,77.3260"
                    Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                    mapIntent.setPackage("com.google.android.apps.maps");
                    view.getContext().startActivity(mapIntent);
                }
            });
        }
    }

    public void setSnackbar(final View coordinatorLayout, final String message, String type) {
        Snackbar snackbar;
        switch (type) {
            case "alert":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.alert(snackbar).show();
                break;
            case "info":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.info(snackbar).show();
                break;
            case "warning":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.warning(snackbar).show();
                break;
            case "confirm":
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.confirm(snackbar).show();
                break;
            case "undo":
                Snackbar snackbarLeaveApplied = Snackbar
                        .make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("UNDO", new View.OnClickListener() {
                            @Override
                            public void onClick(View view) {
                                Snackbar snackbarLeaveCancelled = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_SHORT);
                                General.ColoredSnackbar.alert(snackbarLeaveCancelled).show();
                            }
                        });
                General.ColoredSnackbar.confirm(snackbarLeaveApplied).show();
                break;
            default:
                snackbar = Snackbar.make(coordinatorLayout, message, Snackbar.LENGTH_LONG)
                        .setAction("Action", null);
                General.ColoredSnackbar.info(snackbar).show();
                break;
        }
    }

    private void setMapLocation(final Context context,
                                int schoolBusHasImage,
                                String schoolBusImageLink,
                                final String schoolBusTitle) {
        int marker = 0;
        final String reachingInTimeDistance = "";
        if (schoolBusHasImage == 0) {
            marker = R.mipmap.ic_marker_bus;
            Marker locationMarker = googleMapMain.addMarker(new MarkerOptions()
                    .position(new LatLng(schoolBusLat, schoolBusLon))
                    .icon(BitmapDescriptorFactory.fromResource(marker))
                    .snippet(reachingInTimeDistance)
                    .title(schoolBusTitle));

            locationMarker.showInfoWindow();
        } else {
            Glide.with(context)
                    .asBitmap()
                    .load(schoolBusImageLink)
                    .apply(new RequestOptions()
                            .dontTransform())
                    .into(new SimpleTarget<Bitmap>() {
                        @Override
                        public void onResourceReady(@NonNull Bitmap resource, @Nullable Transition<? super Bitmap> transition) {
                            final float scale = context.getResources().getDisplayMetrics().density;
                            int pixels = (int) (25 * scale + 0.5f);
                            Bitmap bitmap = Bitmap.createScaledBitmap(resource, pixels, pixels, true);
                            BitmapDescriptor icon = BitmapDescriptorFactory.fromBitmap(bitmap);
                            Marker locationMarker = googleMapMain.addMarker(new MarkerOptions()
                                    .position(new LatLng(schoolBusLat, schoolBusLon))
                                    .icon(icon)
                                    .snippet(reachingInTimeDistance)
                                    .title(schoolBusTitle));
                            locationMarker.showInfoWindow();
                        }
                    });
        }

        LatLngBounds.Builder builder = new LatLngBounds.Builder();
        builder.include(new LatLng(schoolBusLat, schoolBusLon));
        LatLngBounds bounds = builder.build();
        int padding = 0;
        // Updates the location and zoom of the MapView
        CameraUpdate cameraUpdate = CameraUpdateFactory.newLatLngBounds(bounds, padding);
        googleMapMain.moveCamera(cameraUpdate);
    }


    @Override
    public boolean filter(String constraint) {
        String name = "";
        return false;
    }


    /**
     * Provide a reference to the views for each data item.
     * Complex data labels may need more than one view per item, and
     * you provide access to all the views for a data item in a view holder.
     */
    static final class ChildViewHolder extends FlexibleViewHolder {

        private RelativeLayout rootLayout;
        private CardView cardViewLocation;
        private Button buttonSchoolBus;
        private SquareLayout squareLayout;
        private MapView mapViewMap;
        private FloatingActionButton fabDirections;

        private ChildViewHolder(View view, FlexibleAdapter adapter) {
            super(view, adapter);

            this.rootLayout = view.findViewById(R.id.root_layout);
            this.cardViewLocation = view.findViewById(R.id.card_view_location);
            this.buttonSchoolBus = view.findViewById(R.id.button_school_bus);

            this.squareLayout = view.findViewById(R.id.square_layout);
            this.mapViewMap = view.findViewById(R.id.map_view_map);

            this.fabDirections = view.findViewById(R.id.fab_directions);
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
        return "VacanciesMessagesSubItem[" + super.toString() + "]";
    }

}