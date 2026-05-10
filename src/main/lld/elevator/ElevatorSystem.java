package main.lld.elevator;

import java.io.*;
import java.util.StringTokenizer;
import java.util.function.Predicate;

public class ElevatorSystem {
    private final Elevator[] elevators;
    private final int totalFloors;
    public ElevatorSystem(int totalElevators, int totalFloors) {
        //get elevator counts to assign instead of actual elevator, to keep interface simple
        this.elevators = new Elevator[totalElevators];
        for (int i = 0; i < elevators.length; i++) {
            this.elevators[i] = new Elevator();
        }
        this.totalFloors = totalFloors;
    }

    private void tick() { // is it in own thread? Need to explicitly handle stop
        for (Elevator elevator : elevators) {
            elevator.move();
        }
    }

    private Elevator findNearest(Request request, Predicate<Elevator> additionalPredicate) {
        Elevator bestElevator = null;
        for (Elevator elevator : elevators) {
            if (additionalPredicate.test(elevator)) {
                if (bestElevator == null
                        || Math.abs(bestElevator.getCurrentFloor() - request.getFloor()) > Math.abs(elevator.getCurrentFloor() - request.getFloor())) {
                    bestElevator = elevator;
                }
            }
        }
        return bestElevator;
    }

    public boolean addRequest(Direction direction, int floor) {
        if (direction == Direction.UP && floor == 0) {
            return false;
        }
        if (direction == Direction.DOWN && floor >= totalFloors) {
            return false;
        }

        Request request = new Request(direction == Direction.UP ? RequestType.GOING_UP : RequestType.GOING_DOWN, floor);
        Elevator bestElevator = findNearest(request, elevator -> elevator.isMovingTowards(request));

        //find nearest and idle
        if (bestElevator == null) {
            bestElevator = findNearest(request, Elevator::isStopped);
        }
        //find nearest
        if (bestElevator == null) {
            bestElevator = findNearest(request, elevator -> true);
        }


        return bestElevator.addRequest(request);
    }
}
