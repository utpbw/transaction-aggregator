package aggregator;

/** Represents a single financial transaction returned by a remote data server. */
public class Transaction {
    private String id;
    private String serverId;
    private String account;
    private String amount;
    private String timestamp;

    public Transaction() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getServerId() { return serverId; }
    public void setServerId(String serverId) { this.serverId = serverId; }

    public String getAccount() { return account; }
    public void setAccount(String account) { this.account = account; }

    public String getAmount() { return amount; }
    public void setAmount(String amount) { this.amount = amount; }

    public String getTimestamp() { return timestamp; }
    public void setTimestamp(String timestamp) { this.timestamp = timestamp; }
}
