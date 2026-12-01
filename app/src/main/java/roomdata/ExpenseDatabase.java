
package roomdata;

import android.content.Context;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
@Database(
        entities = {Category.class, Expense.class}, version = 1, exportSchema = false)
public abstract class ExpenseDatabase extends RoomDatabase {
    private static volatile ExpenseDatabase INSTANCE;
    public abstract CategoryDao categoryDao();
    public abstract ExpenseDao expenseDao();
    public static ExpenseDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (ExpenseDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            ExpenseDatabase.class,
                            "db.expenses"
                    ).build();
                }
            }
        }
        return INSTANCE;
    }
}
