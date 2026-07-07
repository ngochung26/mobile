package com.iiitnr.libraryapp;

import android.content.Context;
import android.os.Bundle;
import android.preference.PreferenceManager;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.util.ArrayList;

public class MapsActivity extends AppCompatActivity {

    private MapView map = null;
    private FirebaseFirestore db;
    private MyLocationNewOverlay mLocationOverlay;
    private TextView mapInfoText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Load/Initialize the osmdroid configuration, very important
        Context ctx = getApplicationContext();
        Configuration.getInstance().setUserAgentValue(getPackageName());
        Configuration.getInstance().load(ctx, PreferenceManager.getDefaultSharedPreferences(ctx));
        
        setContentView(R.layout.activity_maps);

        db = FirebaseFirestore.getInstance();
        map = findViewById(R.id.mapview);
        mapInfoText = findViewById(R.id.mapInfoText);
        
        findViewById(R.id.backBtnMap).setOnClickListener(v -> finish());
        map.setTileSource(TileSourceFactory.MAPNIK);
        map.setMultiTouchControls(true);

        IMapController mapController = map.getController();
        mapController.setZoom(18.0); // Zoom in closer
        
        // Default location (Ho Chi Minh City, Vietnam)
        GeoPoint startPoint = new GeoPoint(10.7769, 106.7009);
        mapController.setCenter(startPoint);
        
        // Setup My Location overlay
        this.mLocationOverlay = new MyLocationNewOverlay(new GpsMyLocationProvider(ctx), map);
        this.mLocationOverlay.enableMyLocation();
        
        // Automatically move to user's location once it's fixed
        this.mLocationOverlay.runOnFirstFix(new Runnable() {
            @Override
            public void run() {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        mapController.setCenter(mLocationOverlay.getMyLocation());
                        mapController.setZoom(18.0);
                    }
                });
            }
        });

        map.getOverlays().add(this.mLocationOverlay);

        loadBooksFromFirestore();
    }

    private void loadBooksFromFirestore() {
        db.collection("Book")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        int count = 0;
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Book book = document.toObject(Book.class);
                            if (book.getLatitude() != 0 && book.getLongitude() != 0) {
                                GeoPoint bookLoc = new GeoPoint(book.getLatitude(), book.getLongitude());
                                Marker startMarker = new Marker(map);
                                startMarker.setPosition(bookLoc);
                                startMarker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
                                startMarker.setTitle(book.getTitle());
                                startMarker.setSnippet("Người sở hữu: " + book.getOwnerId());
                                map.getOverlays().add(startMarker);
                                count++;
                            }
                        }
                        map.invalidate(); // Refresh map
                        mapInfoText.setText("Tìm thấy " + count + " vị trí có sách");
                        Toast.makeText(MapsActivity.this, "Tìm thấy " + count + " cuốn sách", Toast.LENGTH_LONG).show();
                    } else {
                        mapInfoText.setText("Lỗi kết nối dữ liệu");
                        Toast.makeText(MapsActivity.this, "Lỗi tải dữ liệu sách", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onResume() {
        super.onResume();
        if (map != null) map.onResume();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (map != null) map.onPause();
    }
}
