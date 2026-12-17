package com.helipatel.auctions.strategies;

import com.helipatel.auctions.model.AuctionContext;

/** How a bidder turns their private value into a bid. */
@FunctionalInterface
public interface BiddingStrategy {
    double bid(double value, AuctionContext context);
}
