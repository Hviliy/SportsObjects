package ru.utmn.kopylov.sports.objects.model;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "sports_object")
public class SportsObject {

    @Id
    Integer id;

    @Column(length = 2048)
    String name;

    @Column(length = 255)
    String region;

    @Column(name = "full_address", length = 2048)
    String fullAddress;

    @Column(name = "registry_date")
    LocalDate registryDate;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getFullAddress() {
        return fullAddress;
    }

    public void setFullAddress(String fullAddress) {
        this.fullAddress = fullAddress;
    }

    public LocalDate getRegistryDate() {
        return registryDate;
    }

    public void setRegistryDate(LocalDate registryDate) {
        this.registryDate = registryDate;
    }
}