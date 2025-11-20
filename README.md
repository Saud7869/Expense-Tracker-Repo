## Expense Tracker (Swing)

Stylish desktop app to record income and expenses, categorize spending, inspect history, and view daily/monthly/yearly rollups.

### Features
- Add income or expense entries with category, date, and notes
- Inline validation plus quick reset after saving
- Live transaction table with currency formatting
- Summary cards for balance, total income, total expense
- Instant daily/monthly/yearly report cards with net calculations

### Project Structure
```
src/
 ├─ Main.java
 └─ com/expense
     ├─ model/     (Transaction, ReportSummary, etc.)
     ├─ service/   (TransactionManager, ReportGenerator)
     └─ ui/        (Swing UI classes)
```

### Run locally
1. Ensure Java 11+ is installed (`java -version`)
2. Compile:
   ```bash
   javac -d out src/Main.java src/com/expense/model/*.java src/com/expense/service/*.java src/com/expense/ui/*.java
   ```
3. Run:
   ```bash
   java -cp out Main
   ```

### Next ideas
- Persist data to JSON/SQLite
- Export reports to CSV/PDF
- Add budgeting goals and alerts

