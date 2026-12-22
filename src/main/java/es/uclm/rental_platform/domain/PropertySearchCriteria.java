package es.uclm.rental_platform.domain;

import java.time.LocalDate;

public class PropertySearchCriteria {
    private String city;
    private Double maxPrice;
    private Integer minRooms;
    private Integer minSurface;
    private Boolean pool;
    private Boolean wifi;
    private Boolean garage;
    private Boolean terrace;
    private Boolean airCon;
    private Boolean petsAllowed;
    private Boolean canSmoke;
    private Boolean onlyGirls;
    private Boolean onlyBoys;
    private LocalDate checkIn;
    private LocalDate checkOut;

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public Double getMaxPrice() { return maxPrice; }
    public void setMaxPrice(Double maxPrice) { this.maxPrice = maxPrice; }
    public Integer getMinRooms() { return minRooms; }
    public void setMinRooms(Integer minRooms) { this.minRooms = minRooms; }
    public Integer getMinSurface() { return minSurface; }
    public void setMinSurface(Integer minSurface) { this.minSurface = minSurface; }
    public Boolean getPool() { return pool; }
    public void setPool(Boolean pool) { this.pool = pool; }
    public Boolean getWifi() { return wifi; }
    public void setWifi(Boolean wifi) { this.wifi = wifi; }
    public Boolean getGarage() { return garage; }
    public void setGarage(Boolean garage) { this.garage = garage; }
    public Boolean getTerrace() { return terrace; }
    public void setTerrace(Boolean terrace) { this.terrace = terrace; }
    public Boolean getAirCon() { return airCon; }
    public void setAirCon(Boolean airCon) { this.airCon = airCon; }
    public Boolean getPetsAllowed() { return petsAllowed; }
    public void setPetsAllowed(Boolean petsAllowed) { this.petsAllowed = petsAllowed; }
    public Boolean getCanSmoke() { return canSmoke; }
    public void setCanSmoke(Boolean canSmoke) { this.canSmoke = canSmoke; }
    public Boolean getOnlyGirls() { return onlyGirls; }
    public void setOnlyGirls(Boolean onlyGirls) { this.onlyGirls = onlyGirls; }
    public Boolean getOnlyBoys() { return onlyBoys; }
    public void setOnlyBoys(Boolean onlyBoys) { this.onlyBoys = onlyBoys; }
    public LocalDate getCheckIn() { return checkIn; }
    public void setCheckIn(LocalDate checkIn) { this.checkIn = checkIn; }
    public LocalDate getCheckOut() { return checkOut; }
    public void setCheckOut(LocalDate checkOut) { this.checkOut = checkOut; }
}
