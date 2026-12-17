package com.helipatel.auctions.model;

/** Public information every bidder knows before bidding. */
public record AuctionContext(int numBidders, double reservePrice) {

    public AuctionContext {
        if (numBidders < 1) {
            throw new IllegalArgumentException("Need at least one bidder");
        }
        if (reservePrice < 0 || reservePrice >= 1) {
            throw new IllegalArgumentException("Reserve price must be in [0, 1)");
        }
    }
}
