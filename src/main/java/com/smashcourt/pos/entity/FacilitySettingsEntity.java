package com.smashcourt.pos.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "facility_settings")
public class FacilitySettingsEntity {
    @Id
    private Long id = 1L;

    @Column(nullable = false)
    private String facilityName = "SmashCourt Pickleball";

    @Column(nullable = false)
    private int courtCount = 4;

    @Column(nullable = false)
    private String upiId = "smashcourt@okaxis";

    @Column(nullable = false)
    private int lowStockThreshold = 10;

    @Column(nullable = false)
    private boolean allowQuickEntry = true;

    public Long getId() { return id; }
    public String getFacilityName() { return facilityName; }
    public void setFacilityName(String facilityName) { this.facilityName = facilityName; }
    public int getCourtCount() { return courtCount; }
    public void setCourtCount(int courtCount) { this.courtCount = courtCount; }
    public String getUpiId() { return upiId; }
    public void setUpiId(String upiId) { this.upiId = upiId; }
    public int getLowStockThreshold() { return lowStockThreshold; }
    public void setLowStockThreshold(int lowStockThreshold) { this.lowStockThreshold = lowStockThreshold; }
    public boolean isAllowQuickEntry() { return allowQuickEntry; }
    public void setAllowQuickEntry(boolean allowQuickEntry) { this.allowQuickEntry = allowQuickEntry; }
}
