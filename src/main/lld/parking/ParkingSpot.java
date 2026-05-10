package main.lld.parking;

import java.util.Comparator;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.function.ToDoubleFunction;

public class ParkingSpot {
    private String id;
    private VehicleSize size;
    private boolean isAvailable;

    public ParkingSpot(String id, VehicleSize size) {
        this.id = id;
        this.size = size;
        this.isAvailable = true;
    }

    public VehicleSize getSize() {
        return size;
    }

    public boolean isAvailable() {
        return isAvailable;
    }

    public void setAvailable(boolean available) {
        isAvailable = available;
    }

    public static void main(String[] args) {
        Queue<Double> heap = new PriorityQueue<>((a, b) -> Double.compare(b, a));
        heap.add(91 * 1.0);
        heap.add(9 * 1.0);
        System.out.println(heap.size());
    }
}
