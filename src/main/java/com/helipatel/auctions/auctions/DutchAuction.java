package com.helipatel.auctions.auctions;

import com.helipatel.auctions.model.AuctionContext;
import com.helipatel.auctions.model.AuctionResult;
import com.helipatel.auctions.model.Bidder;
import com.helipatel.auctions.strategies.BiddingStrategy;
import com.helipatel.auctions.strategies.FirstPriceEquilibrium;

import java.util.List;
import java.util.Random;

/**
 * Descending clock auction (used for Dutch flowers and U.S. Treasury-style
 * sales): the price starts high and falls until someone accepts it.
 *
 * Deciding when to shout "mine!" is the same decision as choosing a sealed
 * first-price bid, so bidders use the first-price equilibrium strategy.
 */
public final class DutchAuction implements Auction {

    private final double decrement;

    public DutchAuction(double decrement) {
        if (decrement <= 0) {
            throw new IllegalArgumentException("decrement must be positive");
        }
        this.decrement = decrement;
    }

    public DutchAuction() {
        this(0.001);
    }

    @Override
    public String name() {
        return "Dutch (descending clock)";
    }

    @Override
    public AuctionResult run(List<Bidder> bidders, AuctionContext context, Random rng) {
        double top = Auction.highestValue(bidders);
        List<SealedBids.RankedBid> bids = SealedBids.rank(bidders, context, rng);
        if (bids.isEmpty()) {
            return AuctionResult.unsold(top);
        }
        // Walk the clock down from 1.0 (the top of the value range) until it reaches the highest bid.
        double highestBid = bids.get(0).amount();
        double price = 1.0;
        while (price > highestBid) {
            price -= decrement;
        }
        price = Math.max(price, context.reservePrice());
        SealedBids.RankedBid winner = bids.get(0);
        return new AuctionResult(true, winner.bidder().id(), price, winner.bidder().value(), top);
    }

    @Override
    public BiddingStrategy equilibriumStrategy(double riskAversion) {
        return new FirstPriceEquilibrium(riskAversion);
    }
}
