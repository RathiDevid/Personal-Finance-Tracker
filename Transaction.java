public abstract class Transaction {

    protected double amount;
    protected String category;
    protected String date;

    public Transaction(double amount, String category, String date) {
        this.amount = amount;
        this.category = category;
        this.date = date;
    }

    public double getAmount() {
        return amount;
    }
}

