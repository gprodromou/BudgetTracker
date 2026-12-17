/*
 * Expense.java
 * ------------------------------------------------------------
 * WHAT:  The data model. One Expense object = one spending, and
 *        thanks to @Entity also one row in the Room table "expenses".
 * FIELDS: one variable per field of the Add form (amount, date, note,
 *         category, payment, essential, repeats) + the optional place.
 * USED BY: almost every file: the form creates it, Room saves it,
 *          the list / map / summary read it.
 * CHECKLIST: Data Persistency
 */
package com.example.budgettracker;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

// One expense = one row in the "expenses" table.
@Entity(tableName = "expenses")
public class Expense {

    // Room gives every row its own number: 1, 2, 3...
    @PrimaryKey(autoGenerate = true)
    int id;

    // What every expense remembers: one variable per form field
    double amount;
    String date;        // always "dd/mm/yyyy", e.g. "05/11/2026"
    String note;
    String category;    // "Food", "Transport", "Fun", "Uni" or "Other"
    String payment;     // "Cash" or "Card"
    boolean essential;  // the "Essential?" Switch
    boolean repeats;    // the "Repeats every month" CheckBox

    // The place on the map (which is optional: hasPlace stays false if none was picked)
    boolean hasPlace = false;
    double lat;
    double lng;

    // The constructor runs when you write  new Expense(...)
    public Expense(double amount, String date, String note,
                   String category, String payment, boolean essential,
                   boolean repeats) {
        this.amount = amount;
        this.date = date;
        this.note = note;
        this.category = category;
        this.payment = payment;
        this.essential = essential;
        this.repeats = repeats;
    }

    // "05/11/2026" → "11/2026"  (used to group expenses by month)
    String getMonth() {
        return date.substring(3);
    }

    // Text version of one expense: "05/11 · Coffee · €3.50"
    @Override
    public String toString() {
        return date.substring(0, 5) + " · " + note + " · " + String.format("€%.2f", amount);
    }
}
