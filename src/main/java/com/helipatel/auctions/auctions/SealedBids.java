package com.helipatel.auctions.auctions;

import com.helipatel.auctions.model.AuctionContext;
import com.helipatel.auctions.model.Bidder;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/** Shared logic for sealed-bid auctions: collect bids and rank them. */
final class SealedBids {

    record RankedBid(Bidder bidder, double amount) { }

    private SealedBids() { }

    /** Bids at or above the reserve, highest first. Exact ties are broken at random. */
    static List<RankedBid> rank(List<Bidder> bidders, AuctionContext context, Random rng) {
        List<RankedBid> bids = new ArrayList<>();
        for (Bidder b : bidders) {
            double amount = b.bid(context);
            if (amount >= context.reservePrice() && amount > 0) {
                bids.add(new RankedBid(b, amount));
            }
        }
        java.util.Collections.shuffle(bids, rng);               // random order first...
        bids.sort(Comparator.comparingDouble(RankedBid::amount).reversed()); // ...stable sort keeps ties random
        return bids;
    }
}
