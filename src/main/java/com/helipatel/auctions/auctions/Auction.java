package com.helipatel.auctions.auctions;

import com.helipatel.auctions.model.AuctionContext;
import com.helipatel.auctions.model.AuctionResult;
import com.helipatel.auctions.model.Bidder;
import com.helipatel.auctions.strategies.BiddingStrategy;

import java.util.List;
import java.util.Random;

/** An auction format: the rules for who wins and what they pay. */
public interface Auction {

    String name();

    AuctionResult run(List<Bidder> bidders, AuctionContext context, Random rng);

    /** The equilibrium strategy bidders use in this format. */
    BiddingStrategy equilibriumStrategy(double riskAversion);

    /** Highest private value among the bidders (used to judge efficiency). */
    static double highestValue(List<Bidder> bidders) {
        return bidders.stream().mapToDouble(Bidder::value).max().orElse(0.0);
    }
}
