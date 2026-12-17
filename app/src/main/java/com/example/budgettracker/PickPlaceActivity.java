/*
 * PickPlaceActivity.java
 * ------------------------------------------------------------
 * WHAT:  A full-screen map for choosing WHERE money was spent.
 *        Long-press drops a pin, "Use this place" sends the
 *        latitude / longitude back to the Add / Edit form.
 * OPENED BY: AddExpenseActivity, with registerForActivityResult
 *            (the screen RETURNS an answer, like a question & reply).
 * LAYOUT: activity_pick_place.xml
 * CHECKLIST: Google Map, Intent with constant (KEY_LAT / KEY_LNG)
 */
package com.example.budgettracker;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class PickPlaceActivity extends AppCompatActivity implements OnMapReadyCallback {

    // keys for the coordinates (going in AND coming back)
    public static final String KEY_LAT = "lat";
    public static final String KEY_LNG = "lng";

    GoogleMap map;
    LatLng picked = null;   // null = nothing picked yet

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pick_place);

        // Editing an expense that already has a place? Start with that pin.
        if (getIntent().hasExtra(KEY_LAT)) {
            picked = new LatLng(getIntent().getDoubleExtra(KEY_LAT, 0),
                    getIntent().getDoubleExtra(KEY_LNG, 0));
        }

        SupportMapFragment mapFragment = (SupportMapFragment)
                getSupportFragmentManager().findFragmentById(R.id.mapPick);
        mapFragment.getMapAsync(this);

        Button buttonUsePlace = findViewById(R.id.buttonUsePlace);
        buttonUsePlace.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // no pin yet: tell the user instead of sending back nothing
                if (picked == null) {
                    Toast.makeText(PickPlaceActivity.this,
                            "Long-press the map first", Toast.LENGTH_SHORT).show();
                    return;
                }
                // put the answer in an Intent and hand it back to the form
                Intent result = new Intent();
                result.putExtra(KEY_LAT, picked.latitude);
                result.putExtra(KEY_LNG, picked.longitude);
                setResult(RESULT_OK, result);   // RESULT_OK = "the user picked something"
                finish();                       // close, back to the form
            }
        });
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        map = googleMap;
        map.getUiSettings().setZoomControlsEnabled(true);

        // start in Nicosia, or on the old pin when editing an expense
        LatLng start = MapTabFragment.NICOSIA;
        if (picked != null) {
            start = picked;
            map.addMarker(new MarkerOptions().position(picked).title("Here"));
        }
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(start, 13));

        // long-press = move the pin there
        map.setOnMapLongClickListener(new GoogleMap.OnMapLongClickListener() {
            @Override
            public void onMapLongClick(@NonNull LatLng latLng) {
                picked = latLng;   // remember the spot for "Use this place"
                map.clear();       // only ONE pin at a time
                map.addMarker(new MarkerOptions().position(latLng).title("Here"));
            }
        });
    }
}