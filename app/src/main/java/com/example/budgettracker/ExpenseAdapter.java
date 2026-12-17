/*
 * ExpenseAdapter.java
 * ------------------------------------------------------------
 * WHAT:  Turns the list of Expense objects into rows on screen.
 *        Like a normal ArrayAdapter, but every row uses OUR layout
 *        row_expense.xml (round icon, note, date line, amount)
 *        instead of the plain android.R.layout.simple_list_item_1.
 * USED BY: ExpensesFragment (listExpenses.setAdapter(...))
 * CHECKLIST: Constraint Layout (row_expense.xml), Image View (the icon)
 */
package com.example.budgettracker;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import java.util.List;

public class ExpenseAdapter extends ArrayAdapter<Expense> {

    public ExpenseAdapter(Context context, List<Expense> items) {
        super(context, 0, items);
    }

    // Called once for every row that appears on screen
    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        // 1. make the row from the XML (or reuse an old row that scrolled away)
        //    convertView == null means: no old row to reuse, so inflate a new one
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.row_expense, parent, false);
        }

        // 2. which expense is this row?
        Expense e = getItem(position);

        // 3. find the views inside the row
        ImageView imageRowIcon = convertView.findViewById(R.id.imageRowIcon);
        TextView textRowNote = convertView.findViewById(R.id.textRowNote);
        TextView textRowSub = convertView.findViewById(R.id.textRowSub);
        TextView textRowAmount = convertView.findViewById(R.id.textRowAmount);

        // 4. fill them in
        Categories.paint(imageRowIcon, e.category);
        textRowNote.setText(e.note);
        String sub = e.date.substring(0, 5) + " · " + e.category + " · " + e.payment;
        // only add the tag when the "Repeats every month" CheckBox was ticked
        if (e.repeats) {
            sub = sub + " · 🔁 Monthly";
        }
        textRowSub.setText(sub);
        textRowAmount.setText(String.format("€%.2f", e.amount));

        return convertView;
    }
}