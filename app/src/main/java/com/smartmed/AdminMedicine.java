package com.smartmed;

public class AdminMedicine {
    private String id;
    private String name;
    private String productionDate;
    private String expiryDate;
    private String ownerName;
    private String userId;
    private String familyMemberId;

    public AdminMedicine(String id, String name, String productionDate, String expiryDate, String ownerName, String userId, String familyMemberId) {
        this.id = id;
        this.name = name;
        this.productionDate = productionDate;
        this.expiryDate = expiryDate;
        this.ownerName = ownerName;
        this.userId = userId;
        this.familyMemberId = familyMemberId;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getProductionDate() { return productionDate; }
    public String getExpiryDate() { return expiryDate; }
    public String getOwnerName() { return ownerName; }
    public String getUserId() { return userId; }
    public String getFamilyMemberId() { return familyMemberId; }
}