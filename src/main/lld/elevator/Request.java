package main.lld.elevator;

import java.util.Objects;

public class Request {
    private int floor;
    /**
     * How do we use same request object to denote that it was pressed from inside the elevator. A destination state?
     * We cannot leverage elevator direction for request direction
     */
    private RequestType direction;
    Request(int floor, RequestType direction) {
        this.floor = floor;
        this.direction = direction;
    }

    public Request(RequestType direction, int floor) {
        this.direction = direction;
        this.floor = floor;
    }

    public int getFloor() {
        return floor;
    }

    public RequestType getDirection() {
        return direction;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Request request)) return false;
        return floor == request.floor && direction == request.direction;
    }

    @Override
    public int hashCode() {
        return Objects.hash(floor, direction);
    }
}