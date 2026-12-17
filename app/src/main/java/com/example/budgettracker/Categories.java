/*
 * Categories.java
 * ------------------------------------------------------------
 * WHAT:  A small helper so every screen uses the SAME look per category:
 *          iconFor()   -> which drawable (ic_food, ic_transport, ...)
 *          colorFor()  -> which colour from colors.xml
 *          pinHueFor() -> which colour the map pin gets
 *          paint()     -> puts icon + coloured circle into an ImageView
 * USED BY: ExpenseAdapter (list rows), DetailsActivity, MapTabFragment,
 *          SummaryFragment (donut slice colours).
 * CHECKLIST: Image View (paint() fills the ImageViews)
 */
package com.example.budgettracker;

import android.content.res.ColorStateList;
import android.widget.ImageView;

import androidx.core.content.ContextCompat;

import com.google.android.gms.maps.model.BitmapDescriptorFactory;

public class Categories {

    // category name -> icon file (an if / else-if chain, one branch per category)
    static int iconFor(String category) {
        if (category.equals("Food")) {
            return R.drawable.ic_food;
        } else if (category.equals("Transport")) {
            return R.drawable.ic_transport;
        } else if (category.equals("Fun")) {
            return R.drawable.ic_fun;
        } else if (category.equals("Uni")) {
            return R.drawable.ic_uni;
        } else {
            return R.drawable.ic_other;   // Any "Other" expense (and anything unknown from an imported file)
        }
    }

    // category name -> colour from colors.xml (same order as iconFor)
    static int colorFor(String category) {
        if (category.equals("Food")) {
            return R.color.category_food;
        } else if (category.equals("Transport")) {
            return R.color.category_transport;
        } else if (category.equals("Fun")) {
            return R.color.category_fun;
        } else if (category.equals("Uni")) {
            return R.color.category_uni;
        } else {
            return R.color.category_other;
        }
    }

    // colour of the pin on the map
    static float pinHueFor(String category) {
        if (category.equals("Food")) {
            return BitmapDescriptorFactory.HUE_ORANGE;
        } else if (category.equals("Transport")) {
            return BitmapDescriptorFactory.HUE_AZURE;
        } else if (category.equals("Fun")) {
            return BitmapDescriptorFactory.HUE_ROSE;
        } else if (category.equals("Uni")) {
            return BitmapDescriptorFactory.HUE_VIOLET;
        } else {
            return BitmapDescriptorFactory.HUE_CYAN;
        }
    }

    // Puts the right icon in the ImageView and paints its circle
    static void paint(ImageView image, String category) {
        image.setImageResource(iconFor(category));   // the white icon
        int color = ContextCompat.getColor(image.getContext(), colorFor(category));
        image.setBackgroundTintList(ColorStateList.valueOf(color));   // paints bg_circle in the category colour
    }
}