package Model;
import java.util.Date;

public class ProductLog {
    private int id;
    private String actionType;
    private String productName;
    private String description;
    private String performedBy;
    private Date logDate;

    public ProductLog() {}
    public ProductLog(int id, String actionType, String productName, String description, String performedBy, Date logDate) {
        this.id = id;
        this.actionType = actionType;
        this.productName = productName;
        this.description = description;
        this.performedBy = performedBy;
        this.logDate = logDate;
    }
    // Getter & Setter
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getActionType() { return actionType; }
    public void setActionType(String actionType) { this.actionType = actionType; }
    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getPerformedBy() { return performedBy; }
    public void setPerformedBy(String performedBy) { this.performedBy = performedBy; }
    public Date getLogDate() { return logDate; }
    public void setLogDate(Date logDate) { this.logDate = logDate; }
}