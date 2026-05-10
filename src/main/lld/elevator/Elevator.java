package main.lld.elevator;


import java.util.HashSet;
import java.util.Set;

// no door opening simulation or waiting for passengers to get on,

//let users request floor from here? HOW?
public class Elevator {
    enum ElevatorStatus { // we can just use direction, instead of elevator status to simplify
        MOVING, STOPPED
    }

    private int currentFloor;
    private Direction direction;
    private ElevatorStatus status;
    private Set<Request> requests;

    public Elevator() {
        requests = new HashSet<>(); // to avoid duplicate queuing
        status = ElevatorStatus.STOPPED;
        currentFloor = 0;
        direction = Direction.UP;
    }

    public boolean isStopped() {
        return this.status == ElevatorStatus.STOPPED;
    }

    public boolean isMovingTowards(Request request) {
        //what if it is a destination?
        if (this.direction == Direction.UP && this.currentFloor <= request.getFloor()) {
            for (Request currentRequest : requests) {
                return  currentRequest.getDirection() == RequestType.GOING_UP ||
                        currentRequest.getDirection() == RequestType.DESTINATION;
            }
        } else if (this.direction == Direction.DOWN && this.currentFloor >= request.getFloor()) {
            for (Request currentRequest : requests) {
                return  currentRequest.getDirection() == RequestType.GOING_DOWN ||
                        currentRequest.getDirection() == RequestType.DESTINATION;
            }
        }
        return false;
    }

    public boolean addRequest(Request request) {
        // do checks for safety
        return requests.add(request);
    }

    private boolean hasRequestInDirection(Direction direction) {
        for (Request queuedRequest : requests) {
            if (queuedRequest.getFloor() > this.currentFloor && direction == Direction.UP
                    || (queuedRequest.getFloor() < this.currentFloor && direction == Direction.DOWN)) {
                return true;
            }
        }
        return false;
    }
    /**
     * Does 2 things: Figures out which way to go AND manipulates currentFloor structure
     */
    public void move() {

        if (this.isStopped()) { // if elevator is stopped, check if it has any requests. Pick the closest. Otherwise stay in IDLE state.(NULL)
            Request nearestRequest = null;
            for (Request queuedRequest : requests) {
                if (nearestRequest == null || Math.abs(nearestRequest.getFloor() - this.currentFloor) < Math.abs(queuedRequest.getFloor() - this.currentFloor)) {
                    nearestRequest = queuedRequest;
                } else if (Math.abs(nearestRequest.getFloor() - this.currentFloor) == Math.abs(queuedRequest.getFloor() - this.currentFloor)) {
                    nearestRequest = queuedRequest.getFloor() < nearestRequest.getFloor() ? queuedRequest : nearestRequest;
                }
            }
            // find the first request to go to or stay idle
            this.direction = nearestRequest != null ? nearestRequest.getFloor() > this.currentFloor ? Direction.UP : Direction.DOWN : Direction.IDLE;
        }

        // if no requests exist, then the 3 lines below will be no-op. Direction will be IDLE
        RequestType direction = this.direction == Direction.UP ? RequestType.GOING_UP : RequestType.GOING_DOWN;
        //remove all requests that are for this floor, either destination or direction
        requests.remove(new Request(currentFloor, direction));
        requests.remove(new Request(currentFloor, RequestType.DESTINATION));

        if (requests.isEmpty()) { // if requests are empty, stop at current floor and change to idle
            this.status = ElevatorStatus.STOPPED;
            this.direction = Direction.IDLE;
            return; // this simulates stop. Wait for next tick to move
        }

        if (!hasRequestInDirection(this.direction)) { //reverse, if all this direction exhausted, but have requests in opposite direction
            this.direction = this.direction == Direction.UP ? Direction.DOWN : Direction.UP;
            return; // this to simulate. Stop
        }

        if (this.direction == Direction.UP) {
            this.status = ElevatorStatus.MOVING;
            this.currentFloor++;
        } else if (this.direction == Direction.DOWN) {
            this.status = ElevatorStatus.MOVING;
            this.currentFloor--;
        }
    }

    public int getCurrentFloor() {
        return currentFloor;
    }
}