package com.helipatel.auctions.auctions;

import com.helipatel.auctions.model.AuctionContext;
import com.helipatel.auctions.model.AuctionResult;
import com.helipatel.auctions.model.Bidder;
import com.helipatel.auctions.strategies.BiddingStrategy;
import com.helipatel.auctions.strategies.TruthfulStrategy;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/**
 * Ascending clock auction (like an auction house): the price rises step by
 * step and bidders drop out when it passes the most they will pay. The last
 * bidder standing wins at the current price.
 *
 * With truthful drop-out points, the winner pays (about) the second-highest
 * value, the same as a second-price auction.
 */
public final class EnglishAuction implements Auction {

    private final double increment;

    public EnglishAuction(double increment) {
        if (increment <= 0) {
            throw new IllegalArgumentException("increment must be positive");
        }
        this.increment = increment;
    }

    public EnglishAuction() {
        this(0.001);
    }

    @Override
    public String name() {
        return "English (ascending clock)";
    }

    @Override
    public AuctionResult run(List<Bidder> bidders, AuctionContext context, Random rng) {
        double top = Auction.highestValue(bidders);

        // Each bidder's drop-out price, sorted from highest to lowest.
        List<Bidder> active = new ArrayList<>(bidders);
        java.util.Collections.shuffle(active, rng); // random tie-breaking
        active.sort(Comparator.comparingDouble((Bidder b) -> b.bid(context)).reversed());

        double price = context.reservePrice();
        int stillIn = countAtOrAbove(active, context, price);
        if (stillIn == 0) {
            return AuctionResult.unsold(top);
        }
        while (stillIn > 1) {
            double next = price + increment;
            int nextIn = countAtOrAbove(active, context, next);
            if (nextIn == 0) {
                break; // everyone left quit at the same step: tied bidders, first in random order wins
            }
            price = next;
            stillIn = nextIn;
        }
        Bidder winner = active.get(0);
        return new AuctionResult(true, winner.id(), price, winner.value(), top);
    }

    private static int countAtOrAbove(List<Bidder> sortedDesc, AuctionContext context, double price) {
        int count = 0;
        for (Bidder b : sortedDesc) {
            if (b.bid(context) >= price) {
                count++;
            } else {
                break;
            }
        }
        return count;
    }

    @Override
    public BiddingStrategy equilibriumStrategy(double riskAversion) {
        return new TruthfulStrategy(); // stay in until the price reaches your value
    }
}
