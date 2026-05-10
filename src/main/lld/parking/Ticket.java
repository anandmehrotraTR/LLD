package main.lld.parking;

import java.io.*;
import java.util.StringTokenizer;

//does it have a relation to the parking spot it was assigned
public class Ticket {
    private String id;
    private long entryTime;
    //use spot id or spot object? Id only keeps what is needed here while avoiding hierarchical dependence on the object.
    // It also prevents us from accidentally invoking methods on the spot object, but we will need to also track the vehicle size,
    // if we went with another approach of using Spot id. This can be a good point to discuss during interviews
    private ParkingSpot spot;

    public Ticket(String id, ParkingSpot spot) {
        this.id = id;
        this.spot = spot;
        this.entryTime = System.currentTimeMillis();
    }

    public String getId() {
        return id;
    }

    public long getEntryTime() {
        return entryTime;
    }

}
