import java.util.ArrayList;

public class Account {

    private ArrayList<Transaction> transactions = new ArrayList<>();

    public void addTransaction(Transaction t) {
        transactions.add(t);
    }

    public double getBalance() {
        double balance = 0;

        for (Transaction t : transactions) {
            if (t instanceof Income)
                balance += t.getAmount();
            else if (t instanceof Expense)
                balance -= t.getAmount();
        }
        return balance;
    }


    public double getTotalIncome() {
        double total = 0;
        for (Transaction t : transactions) {
            if (t instanceof Income)
                total += t.getAmount();
        }
        return total;
    }

    public double getTotalExpense() {
        double total = 0;
        for (Transaction t : transactions) {
            if (t instanceof Expense)
                total += t.getAmount();
        }
        return total;
    }
}
