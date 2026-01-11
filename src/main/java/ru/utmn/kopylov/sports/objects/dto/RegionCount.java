package ru.utmn.kopylov.sports.objects.dto;

public class RegionCount {
    private String region;
    private long count;

    public RegionCount() {}

    public RegionCount(String region, long count) {
        this.region = region;
        this.count = count;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public long getCount() {
        return count;
    }

    public void setCount(long count) {
        this.count = count;
    }
}
