package main.lld.parking;

import java.util.*;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Orchestrator: One parking lot.
 * Holds all spots. Assigns an available Spot based on type AND mark it occupied. Marks a spot as free
 * Calculates the parking fee based on the ticket. Accepts payment. Provides receipt

 * Edge cases:
 * Concurrency: Race condition with one spot.
 * Fallback Spot types if exact size not available
 * Can you add new spots/remove spots for any reason?
 *  How many spots/lot => 100, 1000 more?
 * Can I fetch a user ticket with spot? No, don't make it complicated
 */
public class ParkingLot {

    // 1. Maintain a set of available spots mapped to their size;
    private Map<VehicleSize, List<ParkingSpot>> availablSizeSpotMap;
    // 2. keep it in synch, by moving objects from here to unavailable
    private Map<VehicleSize, List<ParkingSpot>> unavailableSizeSpotMap;
    private Pricing pricing;
    private ReadWriteLock readWriteLock = new ReentrantReadWriteLock();
    // 3. can also be used for fine-grained locking
    // Mistake: 1. Cannot think of this design right away. 2. Need to have a clean design, before writing code

    public ParkingLot(Set<ParkingSpot> spots) {
        availablSizeSpotMap = new HashMap<>();
        unavailableSizeSpotMap = new HashMap<>();
        for (ParkingSpot spot : spots) {
            availablSizeSpotMap.putIfAbsent(spot.getSize(), new ArrayList<>());
            availablSizeSpotMap.get(spot.getSize()).add(spot);
            unavailableSizeSpotMap.putIfAbsent(spot.getSize(), new ArrayList<>());
        }
    }

    //race condition is needed
    public Ticket assignSpot(VehicleSize size) {
        ParkingSpot spot = null;
        while (size != null && spot == null) {
            //this lock on the set of current size? what if it gives back null? If all null it will lock for each size
            //Using a RWL(read-write lock), we can get a read lock and read the unavailable spots and find first available
            // then use a write lock on availableSizeMap, do a double check AND assign the spot OR unlock and read again
            //Assigmnet=> removing from abailable and adding to unavailable should happen inide readwrite lock
            //this will prevent accidentally locking on NULL

            readWriteLock.readLock().lock();
            try {
                List<ParkingSpot> spots = availablSizeSpotMap.get(size);
                spot = spots.getFirst();
            } finally {
                readWriteLock.readLock().unlock();
            }
            if (spot != null) {
                readWriteLock.writeLock().lock();
                try {
                    if (spot.isAvailable()) {
                        availablSizeSpotMap.get(spot.getSize()).removeFirst();
                        unavailableSizeSpotMap.get(spot.getSize()).addLast(spot);
                    } else {
                        spot = null;
                    }
                } finally {
                    readWriteLock.writeLock().unlock();
                }
            } else {
                size = size.getNextSize();
            }

            // double check fine grained locking on a size. Use a read lock, so noone can modify and avoid double checking
            // then use a write lock to attempt to mark the spot as unavailable
//            if (!spots.isEmpty()) {
//                synchronized (this) {
//                    spots = availablSizeSpotMap.get(size);
//                    if (!spots.isEmpty()) {
//                        spot = spots.removeFirst();
//                        unavailableSizeSpotMap.get(spot.getSize()).add(spot);
//                    }
//                }
//            }
//            if (spot == null) {
//                size = size.getNextSize();
//            }
        }

        if (spot == null) {
            throw new RuntimeException("No spots are available");
        }

        //do I need to track tickets for validation? Why, if it is immutable?
        return new Ticket("1", spot);
    }

    private double computePrice(Ticket ticket) {
        if (ticket == null) {
            throw new RuntimeException("No ticket");
        }
        //invalid ticket? Not doing it right now, because we assume tickets will always be valid. To track, we
        return pricing.getPrice(ticket, System.currentTimeMillis());
    }


}
