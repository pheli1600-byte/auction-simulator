package com.helipatel.auctions.auctions;

import com.helipatel.auctions.model.AuctionContext;
import com.helipatel.auctions.model.AuctionResult;
import com.helipatel.auctions.model.Bidder;
import com.helipatel.auctions.strategies.BiddingStrategy;
import com.helipatel.auctions.strategies.TruthfulStrategy;

import java.util.List;
import java.util.Random;

/**
 * Sealed bids; the highest bidder wins but pays the SECOND-highest bid
 * (or the reserve price, if that is higher). Also called a Vickrey auction.
 */
public final class SecondPriceAuction implements Auction {

    @Override
    public String name() {
        return "Second-price sealed bid";
    }

    @Override
    public AuctionResult run(List<Bidder> bidders, AuctionContext context, Random rng) {
        double top = Auction.highestValue(bidders);
        List<SealedBids.RankedBid> bids = SealedBids.rank(bidders, context, rng);
        if (bids.isEmpty()) {
            return AuctionResult.unsold(top);
        }
        SealedBids.RankedBid winner = bids.get(0);
        double secondBid = bids.size() > 1 ? bids.get(1).amount() : 0.0;
        double price = Math.max(secondBid, context.reservePrice());
        return new AuctionResult(true, winner.bidder().id(), price, winner.bidder().value(), top);
    }

    @Override
    public BiddingStrategy equilibriumStrategy(double riskAversion) {
        return new TruthfulStrategy(); // dominant strategy regardless of risk attitude
    }
}
