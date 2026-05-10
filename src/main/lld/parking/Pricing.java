package main.lld.parking;

public interface Pricing {

    double getPrice(Ticket ticket, long exitTime);
}
