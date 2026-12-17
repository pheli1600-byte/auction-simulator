package com.helipatel.auctions.strategies;

import com.helipatel.auctions.model.AuctionContext;

/**
 * Bid exactly your value.
 *
 * This is a dominant strategy in second-price and English auctions: your bid
 * only decides WHETHER you win, not what you pay, so bidding your true value
 * is best no matter what anyone else does (and no matter your risk attitude).
 */
public final class TruthfulStrategy implements BiddingStrategy {

    @Override
    public double bid(double value, AuctionContext context) {
        return value;
    }
}
