/*
 * TabsAdapter.java
 * ------------------------------------------------------------
 * WHAT:  Tells the ViewPager2 (in activity_main.xml) which page goes
 *        in each tab: 0 = Expenses, 1 = Map, 2 = Summary.
 * USED BY: MainActivity (pager.setAdapter(new TabsAdapter(this)))
 * CHECKLIST: Tabbed Activity (together with MainActivity + TabLayout)
 */
package com.example.budgettracker;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class TabsAdapter extends FragmentStateAdapter {

    public TabsAdapter(@NonNull FragmentActivity activity) {
        super(activity);
    }

    // called by ViewPager2 the first time a tab is shown
    @NonNull
    @Override
    public Fragment createFragment(int position) {
        // first tab (position 0) = the list of expenses
        if (position == 0) {
            return new ExpensesFragment();
        }
        // second tab (position 1) = the Google Map with pins
        if (position == 1) {
            return new MapTabFragment();
        }
        // anything else (position 2) = the Summary tab
        return new SummaryFragment();
    }

    @Override
    public int getItemCount() {
        return 3;   // 3 tabs: Expenses, Map, Summary
    }
}
