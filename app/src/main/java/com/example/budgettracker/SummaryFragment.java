/*
 * SummaryFragment.java
 * ------------------------------------------------------------
 * WHAT:  The 3rd tab (Summary). For the chosen month it shows:
 *          - the month total
 *          - BONUS: a donut (pie) chart, one slice per category
 *          - one row per category: name, €, % and a coloured ProgressBar
 *            (this is the spec's "bar chart")
 *          - Essential vs Non-essential split
 * SHARED: uses ExpensesFragment.month / year, and its ‹ › arrows change them.
 * LIBRARY: MPAndroidChart (Philipp Jahoda, Apache 2.0) draws the donut.
 * LAYOUT: fragment_summary.xml
 * CHECKLIST: Tabbed Activity (one of the 3 tabs), TextViews
 */
package com.example.budgettracker;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.graphics.Typeface;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.util.ArrayList;

public class SummaryFragment extends Fragment {

    TextView textSummaryBarMonth, textSummaryMonth, textSummaryTotal;
    TextView textFood, textTransport, textFun, textUni, textOther, textEssential, textNonEssential;
    TextView textFoodPercent, textTransportPercent, textFunPercent, textUniPercent, textOtherPercent, textEssentialPercent, textNonEssentialPercent;
    ProgressBar barFood, barTransport, barFun, barUni, barOther, barEssential, barNonEssential;
    PieChart chartCategories;   // BONUS: the real chart (a donut chart)

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_summary, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        textSummaryBarMonth = view.findViewById(R.id.textSummaryBarMonth);
        textSummaryMonth = view.findViewById(R.id.textSummaryMonth);

        // ‹ › arrows: they change the SAME static month the Expenses tab uses,
        // so when you swipe back to Expenses it shows the same month
        Button buttonSummaryPrev = view.findViewById(R.id.buttonSummaryPrev);
        buttonSummaryPrev.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ExpensesFragment.month = ExpensesFragment.month - 1;
                // before January -> December of the year before
                if (ExpensesFragment.month == 0) {
                    ExpensesFragment.month = 12;
                    ExpensesFragment.year = ExpensesFragment.year - 1;
                }
                showSummary();
            }
        });

        Button buttonSummaryNext = view.findViewById(R.id.buttonSummaryNext);
        buttonSummaryNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                ExpensesFragment.month = ExpensesFragment.month + 1;
                // after December -> January of the next year
                if (ExpensesFragment.month == 13) {
                    ExpensesFragment.month = 1;
                    ExpensesFragment.year = ExpensesFragment.year + 1;
                }
                showSummary();
            }
        });

        textSummaryTotal = view.findViewById(R.id.textSummaryTotal);

        textFood = view.findViewById(R.id.textFood);
        textTransport = view.findViewById(R.id.textTransport);
        textFun = view.findViewById(R.id.textFun);
        textUni = view.findViewById(R.id.textUni);
        textOther = view.findViewById(R.id.textOther);
        textEssential = view.findViewById(R.id.textEssential);
        textNonEssential = view.findViewById(R.id.textNonEssential);

        textFoodPercent = view.findViewById(R.id.textFoodPercent);
        textTransportPercent = view.findViewById(R.id.textTransportPercent);
        textFunPercent = view.findViewById(R.id.textFunPercent);
        textUniPercent = view.findViewById(R.id.textUniPercent);
        textOtherPercent = view.findViewById(R.id.textOtherPercent);
        textEssentialPercent = view.findViewById(R.id.textEssentialPercent);
        textNonEssentialPercent = view.findViewById(R.id.textNonEssentialPercent);

        barFood = view.findViewById(R.id.barFood);
        barTransport = view.findViewById(R.id.barTransport);
        barFun = view.findViewById(R.id.barFun);
        barUni = view.findViewById(R.id.barUni);
        barOther = view.findViewById(R.id.barOther);
        barEssential = view.findViewById(R.id.barEssential);
        barNonEssential = view.findViewById(R.id.barNonEssential);
        chartCategories = view.findViewById(R.id.chartCategories);
    }

    // runs every time this tab comes on screen, so it's always up to date
    @Override
    public void onResume() {
        super.onResume();
        showSummary();
    }

    void showSummary() {
        if (ExpensesFragment.month == 0) return;   // Expenses tab hasn't set the month yet
        int month = ExpensesFragment.month;
        int year = ExpensesFragment.year;
        String key = String.format("%02d/%d", month, year);

        double food = 0, transport = 0, fun = 0, uni = 0, other = 0, essential = 0;

        // go through ALL expenses once and add each amount to its category's total
        for (Expense e : ExpenseStore.expenses) {
            if (!e.getMonth().equals(key)) {
                continue;   // not this month: skip
            }
            // which category? (compare Strings with .equals, never ==)
            if (e.category.equals("Food")) {
                food += e.amount;
            } else if (e.category.equals("Transport")) {
                transport += e.amount;
            } else if (e.category.equals("Fun")) {
                fun += e.amount;
            } else if (e.category.equals("Uni")) {
                uni += e.amount;
            } else {
                other += e.amount;   // "Other" (or any unknown category from an import)
            }
            // the Switch on the form: essential or not
            if (e.essential) {
                essential += e.amount;
            }
        }
        double total = food + transport + fun + uni + other;

        // MONTH_NAMES starts at 0, months start at 1, so "month - 1"

        textSummaryBarMonth.setText(ExpensesFragment.MONTH_NAMES[month - 1] + " " + year);
        textSummaryMonth.setText("Spent in " + ExpensesFragment.MONTH_NAMES[month - 1]);
        textSummaryTotal.setText(String.format("€%.2f", total));

        showRow("Food", food, total, textFood, textFoodPercent, barFood);
        showRow("Transport", transport, total, textTransport, textTransportPercent, barTransport);
        showRow("Fun", fun, total, textFun, textFunPercent, barFun);
        showRow("Uni", uni, total, textUni, textUniPercent, barUni);
        showRow("Other", other, total, textOther, textOtherPercent, barOther);
        showRow("Essential", essential, total, textEssential, textEssentialPercent, barEssential);
        // non-essential = everything that is not essential
        showRow("Non-essential", total - essential, total, textNonEssential, textNonEssentialPercent, barNonEssential);

        showChart(food, transport, fun, uni, other);
    }

    // BONUS: real pie (donut) chart with MPAndroidChart. One slice per category,
    // in its category colour, with the % inside and the month total in the middle.
    void showChart(double food, double transport, double fun, double uni, double other) {
        String[] names = {"Food", "Transport", "Fun", "Uni", "Other"};
        double[] amounts = {food, transport, fun, uni, other};
        int ink = ContextCompat.getColor(requireContext(), R.color.ink);

        // 1. one PieEntry (slice) per category that has money in it
        ArrayList<PieEntry> entries = new ArrayList<>();
        ArrayList<Integer> colors = new ArrayList<>();
        double total = 0;
        for (int i = 0; i < names.length; i++) {
            if (amounts[i] > 0) {   // skip empty categories, a 0% slice is invisible anyway
                entries.add(new PieEntry((float) amounts[i], names[i]));
                colors.add(ContextCompat.getColor(requireContext(), Categories.colorFor(names[i])));
                total += amounts[i];
            }
        }

        // empty month: one grey ring, so the card never looks broken
        boolean empty = entries.isEmpty();
        if (empty) {   // nothing spent this month
            entries.add(new PieEntry(1f, ""));
            colors.add(ContextCompat.getColor(requireContext(), R.color.grey_track));
        }

        // 2. the data set = the slices + how they look
        PieDataSet set = new PieDataSet(entries, "");
        set.setColors(colors);
        set.setSliceSpace(2f);                    // thin white gap between slices
        set.setValueTextSize(13f);
        set.setValueTextColor(Color.WHITE);
        set.setValueTypeface(Typeface.DEFAULT_BOLD);
        set.setValueFormatter(new ValueFormatter() {
            @Override
            public String getFormattedValue(float value) {
                // tiny slices (under 6%) have no room for text: the rows below show their %
                if (value < 6) {
                    return "";
                }
                return Math.round(value) + "%";   // "39%", same as the rows below
            }
        });

        set.setDrawValues(!empty);   // no "100%" on the grey ring
        chartCategories.setUsePercentValues(true);   // slices show % instead of €
        // every slice gets at least 15 degrees, so a €3 coffee next to a €150
        // guitar pedal is still a visible slice (the % numbers stay the real ones)
        chartCategories.setMinAngleForSlices(15f);
        chartCategories.setData(new PieData(set));

        // 3. the hole in the middle shows the month total
        chartCategories.setDrawHoleEnabled(true);
        chartCategories.setHoleRadius(55f);
        // the hole is white by default: paint it like the card, so it also works in dark mode
        chartCategories.setHoleColor(ContextCompat.getColor(requireContext(), R.color.paper));
        chartCategories.setTransparentCircleAlpha(0);
        // middle text: "€0.00 no expenses" or "€35.00 spent"
        if (empty) {
            chartCategories.setCenterText("€0.00\nno expenses");
        } else {
            chartCategories.setCenterText(String.format("€%.2f", total) + "\nspent");
        }
        chartCategories.setCenterTextSize(20f);
        chartCategories.setCenterTextTypeface(Typeface.DEFAULT_BOLD);
        chartCategories.setCenterTextColor(ink);

        // 4. names: our own centered legend in the XML, so the chart's own is off
        chartCategories.setDrawEntryLabels(false);
        chartCategories.getLegend().setEnabled(false);

        chartCategories.getDescription().setEnabled(false);
        chartCategories.setExtraOffsets(8f, 8f, 8f, 8f);   // breathing room inside the card
        chartCategories.setRotationEnabled(false);
        chartCategories.setTouchEnabled(false);   // just a picture, so the page scrolls normally

        chartCategories.animateY(700);   // slices sweep in when the tab opens
        chartCategories.invalidate();    // redraw
    }

    // fills one row: "Food · €10.00", "74%", and the bar 74% full
    void showRow(String name, double amount, double total,
                 TextView label, TextView percentText, ProgressBar bar) {
        int percent = 0;
        // only divide when total is not 0 (dividing by 0 would give NaN)
        if (total > 0) {
            percent = (int) Math.round(amount * 100 / total);
        }
        label.setText(name + " · " + String.format("€%.2f", amount));
        percentText.setText(percent + "%");
        bar.setProgress(percent);
    }
}
