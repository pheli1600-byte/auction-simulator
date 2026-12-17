package com.helipatel.auctions.model;

/**
 * Outcome of one auction.
 *
 * @param sold         false if no bid met the reserve price
 * @param winnerId     id of the winning bidder, or -1 if unsold
 * @param price        what the winner pays (0 if unsold)
 * @param winnerValue  the winner's private value (0 if unsold)
 * @param highestValue the highest private value among all bidders
 */
public record AuctionResult(boolean sold, int winnerId, double price, double winnerValue, double highestValue) {

    public static AuctionResult unsold(double highestValue) {
        return new AuctionResult(false, -1, 0.0, 0.0, highestValue);
    }

    /** True if the item went to the bidder who valued it most (the "efficient" outcome). */
    public boolean efficient() {
        return sold && winnerValue == highestValue;
    }

    /** The winner's gain: value minus price. */
    public double winnerSurplus() {
        return sold ? winnerValue - price : 0.0;
    }
}
