package com.smartmed;

public class Medicine {
    private String id;
    private String name;
    private String expiryDate;
    private String productionDate;
    private long timestamp;

    public Medicine() {
    }

    public Medicine(String id, String name, String productionDate, String expiryDate, long timestamp) {
        this.id = id;
        this.name = name;
        this.productionDate = productionDate;
        this.expiryDate = expiryDate;
        this.timestamp = timestamp;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getProductionDate() { return productionDate; }
    public void setProductionDate(String productionDate) { this.productionDate = productionDate; }

    public String getExpiryDate() { return expiryDate; }
    public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

}
