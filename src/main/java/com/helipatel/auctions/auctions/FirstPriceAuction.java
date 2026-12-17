package com.helipatel.auctions.auctions;

import com.helipatel.auctions.model.AuctionContext;
import com.helipatel.auctions.model.AuctionResult;
import com.helipatel.auctions.model.Bidder;
import com.helipatel.auctions.strategies.BiddingStrategy;
import com.helipatel.auctions.strategies.FirstPriceEquilibrium;

import java.util.List;
import java.util.Random;

/** Sealed bids; the highest bidder wins and pays their own bid. */
public final class FirstPriceAuction implements Auction {

    @Override
    public String name() {
        return "First-price sealed bid";
    }

    @Override
    public AuctionResult run(List<Bidder> bidders, AuctionContext context, Random rng) {
        double top = Auction.highestValue(bidders);
        List<SealedBids.RankedBid> bids = SealedBids.rank(bidders, context, rng);
        if (bids.isEmpty()) {
            return AuctionResult.unsold(top);
        }
        SealedBids.RankedBid winner = bids.get(0);
        return new AuctionResult(true, winner.bidder().id(), winner.amount(), winner.bidder().value(), top);
    }

    @Override
    public BiddingStrategy equilibriumStrategy(double riskAversion) {
        return new FirstPriceEquilibrium(riskAversion);
    }
}
