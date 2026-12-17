/*
 * ExpenseDao.java
 * ------------------------------------------------------------
 * WHAT:  DAO = Data Access Object. The list of everything we can do
 *        with the "expenses" table. We only write the method + an
 *        annotation; Room generates the SQL code behind it.
 * USED BY: AddExpenseActivity (insert/update), DetailsActivity (delete),
 *          ExpensesFragment (getAll), MainActivity (deleteMonth, deleteAll, import).
 * CHECKLIST: Data Persistency
 */
package com.example.budgettracker;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ExpenseDao {

    // Add one expense. Gives back the new id Room picked for it.
    // REPLACE = if a row with the same id already exists, overwrite it
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Expense e);

    // Save changes to an expense that's already in the table (Edit).
    // Room finds the row by its id.
    @Update
    void update(Expense e);

    // Remove one expense (Delete button on the Details screen).
    @Delete
    void delete(Expense e);

    // Read every row (the app then filters by month itself)
    @Query("SELECT * FROM expenses")
    List<Expense> getAll();

    // Remove only one month's rows (menu → Clear this month), e.g. month = "12/2026".
    // substr(date, 4) cuts "05/12/2026" to "12/2026", same as Expense.getMonth().
    @Query("DELETE FROM expenses WHERE substr(date, 4) = :month")
    void deleteMonth(String month);

    // Remove every row (menu → Clear all).
    @Query("DELETE FROM expenses")
    void deleteAll();
}
