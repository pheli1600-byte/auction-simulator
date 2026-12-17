package com.helipatel.auctions.model;

import com.helipatel.auctions.strategies.BiddingStrategy;

/**
 * A bidder with a private value: the most the item is worth to them.
 * Nobody else knows this value; others only know the distribution it comes from.
 */
public record Bidder(int id, double value, BiddingStrategy strategy) {

    /** The bid this bidder submits (sealed-bid) or the price at which they act (clock auctions). */
    public double bid(AuctionContext context) {
        return strategy.bid(value, context);
    }
}
