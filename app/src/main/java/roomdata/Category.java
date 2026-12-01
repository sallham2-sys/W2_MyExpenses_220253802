package roomdata;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
@Entity(tableName = "categories")
public class Category {
        @PrimaryKey(autoGenerate = true)
        private int id;

        private String name;

        private double budget;

        public Category(String name, double budget) {
            this.name = name;
            this.budget = budget;
        }

        public int getId() {
            return id;
        }

        public void setId(int id) {
            this.id = id;
        }

        public String getName() {
            return name;
        }

        public double getBudget() {
            return budget;
        }
    }


