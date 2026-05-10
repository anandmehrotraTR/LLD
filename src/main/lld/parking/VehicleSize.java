package main.lld.parking;

public enum VehicleSize {
    Regular, Motorcycle,  Large;
    private VehicleSize next;

    VehicleSize() {
        buildRelationships();
    }

    private void buildRelationships() {
        Motorcycle.next = Regular;
        Regular.next = Large;
    }

    public VehicleSize getNextSize() {
        return this.next;
    }
}
