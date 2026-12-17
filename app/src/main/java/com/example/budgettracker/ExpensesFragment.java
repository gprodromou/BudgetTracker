/*
 * ExpensesFragment.java
 * ------------------------------------------------------------
 * WHAT:  The 1st tab (the home screen of the app):
 *          - ‹ December 2026 › month bar (arrows change the month)
 *          - black card: month total, count, "more/less than last month",
 *            and the BONUS monthly budget bar
 *          - the list of this month's expenses (ExpenseAdapter rows)
 *          - the + button (FAB) that opens the Add form
 * DATA:  loadExpenses() reads Room on the worker every time the tab
 *        comes back (onResume), so new / edited / deleted items show at once.
 * SHARED: month / year are static, so the Map and Summary tabs use the same month.
 * LAYOUT: fragment_expenses.xml
 * CHECKLIST: Basic Activity with FAB, Intent with constant (to Details),
 *            TextViews, Data Persistency
 */
package com.example.budgettracker;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class ExpensesFragment extends Fragment {

    ListView listExpenses;
    TextView textMonthTotal, textMonth, textMonthLabel, textMonthCompare, textBudget;
    ProgressBar barBudget;
    Button buttonBudget;
    ArrayList<Expense> shown = new ArrayList<>();

    // static = shared, so the Map and Summary tabs can read which month is shown
    static int month = 0;   // 1 to 12 (0 = not set yet)
    static int year;
    static final String[] MONTH_NAMES = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};

    // BONUS budget: EACH month has its own budget, kept in SharedPreferences
    // (a tiny key-value file on the phone, so it survives closing the app).
    // The key includes the month, e.g. "budget_12_2026", so December and
    // November never mix. A month with no key = no budget yet (0).
    static final String PREFS = "budget_prefs";

    static String budgetKey() {
        return "budget_" + month + "_" + year;
    }

    static float getBudget(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        return prefs.getFloat(budgetKey(), 0);   // 0 = no budget for this month
    }

    static void saveBudget(Context context, float budget) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        // 0 means "Remove", any other amount is saved for this month
        if (budget <= 0) {
            prefs.edit().remove(budgetKey()).apply();   // Remove: forget this month's budget
        } else {
            prefs.edit().putFloat(budgetKey(), budget).apply();
        }
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_expenses, container, false);
    }

    // runs right after the XML is on screen: a fragment's "onCreate" for views
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // connect the Java variables to the XML views by id
        listExpenses = view.findViewById(R.id.listExpenses);
        textMonthTotal = view.findViewById(R.id.textMonthTotal);
        textMonth = view.findViewById(R.id.textMonth);
        textMonthLabel = view.findViewById(R.id.textMonthLabel);
        textMonthCompare = view.findViewById(R.id.textMonthCompare);
        textBudget = view.findViewById(R.id.textBudget);
        barBudget = view.findViewById(R.id.barBudget);
        buttonBudget = view.findViewById(R.id.buttonBudget);
        buttonBudget.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showBudgetDialog();
            }
        });

        // when the month has no expenses, show the "No expenses" text instead
        listExpenses.setEmptyView(view.findViewById(R.id.textEmpty));

        // first time only (month is still 0): start on today's month
        if (month == 0) {
            Calendar today = Calendar.getInstance();
            month = today.get(Calendar.MONTH) + 1;
            year = today.get(Calendar.YEAR);
        }

        FloatingActionButton fabAdd = view.findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(requireContext(), AddExpenseActivity.class);
                startActivity(intent);
            }
        });

        Button buttonPrevMonth = view.findViewById(R.id.buttonPrevMonth);
        buttonPrevMonth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                month = month - 1;
                // went before January? wrap to December of the year before
                if (month == 0) {
                    month = 12;
                    year = year - 1;
                }
                showExpenses();
            }
        });

        Button buttonNextMonth = view.findViewById(R.id.buttonNextMonth);
        buttonNextMonth.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                month = month + 1;
                // went past December? wrap to January of the next year
                if (month == 13) {
                    month = 1;
                    year = year + 1;
                }
                showExpenses();
            }
        });

        listExpenses.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View v, int position, long id) {
                // the row number is in the SHOWN (this month) list, so find
                // the same expense in the FULL list and send that position
                Expense picked = shown.get(position);
                int index = ExpenseStore.expenses.indexOf(picked);
                Intent intent = new Intent(requireContext(), DetailsActivity.class);
                intent.putExtra(DetailsActivity.KEY_INDEX, index);   // Intent with constant
                startActivity(intent);
            }
        });
    }

    // runs every time this tab is shown again (e.g. after Save or Delete)
    @Override
    public void onResume() {
        super.onResume();
        loadExpenses();
    }

    // Read every row from Room, then show them
    private void loadExpenses() {
        ExpenseDb db = ExpenseStore.get(requireContext());
        ExpenseStore.IO.execute(() -> {
            // 1. on the worker: read the table
            List<Expense> rows = db.expenses().getAll();

            // 2. back on the screen thread: fill the list and redraw
            // safety checks: the user may have left the screen while we were reading
            if (getActivity() == null) return;
            getActivity().runOnUiThread(() -> {
                if (!isAdded()) return;
                ExpenseStore.expenses.clear();
                ExpenseStore.expenses.addAll(rows);
                showExpenses();
            });
        });
    }

    String monthKey() {
        return String.format("%02d/%d", month, year);
    }

    // total of ANY month, e.g. totalFor("11/2026")
    double totalFor(String key) {
        double sum = 0;
        // add up only the expenses whose month matches
        for (Expense e : ExpenseStore.expenses) {
            if (e.getMonth().equals(key)) {
                sum += e.amount;
            }
        }
        return sum;
    }

    void showExpenses() {
        textMonth.setText(MONTH_NAMES[month - 1] + " " + year);

        // keep only this month's expenses in "shown" and add up their total
        shown.clear();
        double total = 0;
        for (Expense e : ExpenseStore.expenses) {
            if (!e.getMonth().equals(monthKey())) {
                continue;   // another month: skip it
            }
            shown.add(e);
            total += e.amount;
        }

        // our own adapter: each row = row_expense.xml (icon, note, date, amount)
        ExpenseAdapter adapter = new ExpenseAdapter(requireContext(), shown);
        listExpenses.setAdapter(adapter);

        // HERO card: "Spent in December" / "€25.50" / "€5.00 more than November"
        // "1 expense" but "4 expenses" (short if/else: condition ? yes : no)
        String count = shown.size() == 1 ? "1 expense" : shown.size() + " expenses";
        textMonthLabel.setText("Spent in " + MONTH_NAMES[month - 1] + " · " + count);
        textMonthTotal.setText(String.format("€%.2f", total));

        // which month was "last month"? (January -> December of last year)
        int prevMonth = month - 1;
        int prevYear = year;
        if (prevMonth == 0) {
            prevMonth = 12;
            prevYear = year - 1;
        }
        double prevTotal = totalFor(String.format("%02d/%d", prevMonth, prevYear));
        double diff = total - prevTotal;
        String prevName = MONTH_NAMES[prevMonth - 1];

        // compare with last month: spent more, less, or exactly the same
        if (diff > 0) {
            textMonthCompare.setText(String.format("€%.2f", diff) + " more than " + prevName);
        } else if (diff < 0) {
            textMonthCompare.setText(String.format("€%.2f", -diff) + " less than " + prevName);
        } else {
            textMonthCompare.setText("Same as " + prevName);
        }

        showBudget(total);
    }

    // BONUS: the budget bar in the black card. Amber while under, RED when over.
    void showBudget(double total) {
        float budget = getBudget(requireContext());

        if (budget <= 0) {   // no budget set: hide the bar and the text
            buttonBudget.setText("Add budget");
            barBudget.setVisibility(View.GONE);
            textBudget.setVisibility(View.GONE);
            return;
        }
        buttonBudget.setText("Edit budget");
        barBudget.setVisibility(View.VISIBLE);
        textBudget.setVisibility(View.VISIBLE);

        int percent = (int) Math.round(total * 100 / budget);
        barBudget.setProgress(Math.min(percent, 100));   // the bar can't go past full

        // over budget -> red bar + warning, otherwise amber bar + "€x left"
        if (total > budget) {
            int red = ContextCompat.getColor(requireContext(), R.color.danger);
            barBudget.setProgressTintList(ColorStateList.valueOf(red));
            textBudget.setTextColor(red);
            textBudget.setText("⚠ " + String.format("€%.2f", total - budget)
                    + " over your " + String.format("€%.2f", budget) + " budget!");
        } else {
            int amber = ContextCompat.getColor(requireContext(), R.color.amber);
            int grey = ContextCompat.getColor(requireContext(), R.color.hero_sub);
            barBudget.setProgressTintList(ColorStateList.valueOf(amber));
            textBudget.setTextColor(grey);
            textBudget.setText(String.format("€%.2f", total) + " of " + String.format("€%.2f", budget)
                    + " · " + String.format("€%.2f", budget - total) + " left");
        }
    }

    // BONUS: pop-up to type THIS month's budget. It opens with the current
    // amount filled in, so the user can raise it or lower it.
    void showBudgetDialog() {
        EditText input = new EditText(requireContext());
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint("e.g. 300");
        float current = getBudget(requireContext());
        // editing? show the current budget in the box
        if (current > 0) {
            input.setText(String.format(java.util.Locale.US, "%.2f", current));
        }

        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext())
                .setTitle("Budget for " + MONTH_NAMES[month - 1] + " " + year + " (€)")
                .setView(input)
                .setPositiveButton("Save", (dialog, which) -> {
                    String text = input.getText().toString().trim();
                    if (text.isEmpty()) {   // nothing typed
                        Toast.makeText(requireContext(), "Type an amount first", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    float newBudget;
                    try {
                        newBudget = Float.parseFloat(text);   // "." would crash without try
                    } catch (NumberFormatException ex) {
                        Toast.makeText(requireContext(), "Enter a valid amount", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    saveBudget(requireContext(), newBudget);
                    showExpenses();   // redraw the card with the new budget
                })
                .setNegativeButton("Cancel", null);

        // "Remove" only makes sense when this month already has a budget
        if (current > 0) {
            builder.setNeutralButton("Remove", (dialog, which) -> {
                saveBudget(requireContext(), 0);   // forget it, bar hides, button says "Add budget"
                showExpenses();
            });
        }
        builder.show();
    }
}
