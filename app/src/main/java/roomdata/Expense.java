
package roomdata;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ColumnInfo;
import androidx.room.ForeignKey;
import androidx.room.Index;
@Entity(
        tableName = "expenses",
        foreignKeys = @ForeignKey(entity = Category.class, parentColumns = "id", childColumns = "category_id",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("category_id")}
)
public class Expense {
    @PrimaryKey(autoGenerate = true)
    private int id;
    @ColumnInfo(name = "category_id")
    private int categoryId;
    private String title;
    private double amount;
    private long createdAt;
    public Expense(int categoryId, String title,
                   double amount, long createdAt) {
        this.categoryId = categoryId;
        this.title = title;
        this.amount = amount;
        this.createdAt = createdAt;
    }
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public String getTitle() {
        return title;
    }

    public double getAmount() {
        return amount;
    }

    public long getCreatedAt() {
        return createdAt;
    }
}
