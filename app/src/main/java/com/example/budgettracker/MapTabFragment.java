/*
 * MapTabFragment.java
 * ------------------------------------------------------------
 * WHAT:  The 2nd tab. A Google Map with one coloured pin for every
 *        expense of the shown month that has a place picked.
 * LAYOUT: fragment_map_tab.xml (TextView + SupportMapFragment)
 * MONTH:  reads ExpensesFragment.month / year, so it always shows the
 *         same month as the Expenses and Summary tabs.
 * CHECKLIST: Google Map
 */
package com.example.budgettracker;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

public class MapTabFragment extends Fragment implements OnMapReadyCallback {

    // where the map starts when there are no pins yet (Nicosia)
    static final LatLng NICOSIA = new LatLng(35.1856, 33.3823);

    GoogleMap map;          // null until Google says the map is ready
    TextView textMapInfo;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_map_tab, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        textMapInfo = view.findViewById(R.id.textMapInfo);

        // the map lives in a fragment INSIDE this fragment, so we use getChildFragmentManager()
        SupportMapFragment mapFragment = (SupportMapFragment)
                getChildFragmentManager().findFragmentById(R.id.mapExpenses);
        mapFragment.getMapAsync(this);   // calls onMapReady when it's loaded
    }

    @Override
    public void onMapReady(@NonNull GoogleMap googleMap) {
        map = googleMap;                                   // now we can draw on it
        map.getUiSettings().setZoomControlsEnabled(true);  // + / - buttons
        showPins();
    }

    // runs every time the Map tab comes on screen
    @Override
    public void onResume() {
        super.onResume();
        showPins();
    }

    void showPins() {
        // stop if the map hasn't loaded yet, or the Expenses tab hasn't set a month
        if (map == null || ExpensesFragment.month == 0) return;

        map.clear();   // remove the old pins before drawing this month's
        String key = String.format("%02d/%d", ExpensesFragment.month, ExpensesFragment.year);
        int count = 0;
        LatLng last = null;

        // go through every saved expense and pin only the right ones
        for (Expense e : ExpenseStore.expenses) {
            // skip it if it's from another month, or no place was picked
            if (!e.getMonth().equals(key) || !e.hasPlace) {
                continue;
            }
            LatLng where = new LatLng(e.lat, e.lng);
            map.addMarker(new MarkerOptions()
                    .position(where)
                    .title(e.note)
                    .snippet(String.format("€%.2f", e.amount) + " · " + e.category)
                    .icon(BitmapDescriptorFactory.defaultMarker(Categories.pinHueFor(e.category))));   // pin colour = category colour
            last = where;
            count++;
        }

        String monthName = ExpensesFragment.MONTH_NAMES[ExpensesFragment.month - 1];
        // "1 place" but "3 places"
        String word = count == 1 ? " place in " : " places in ";
        textMapInfo.setText(count + word + monthName + " " + ExpensesFragment.year);

        // look at the last pin, or at Nicosia when there are none
        // (last is still null when the loop found no pins)
        if (last == null) {
            last = NICOSIA;
        }
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(last, 12));
    }
}