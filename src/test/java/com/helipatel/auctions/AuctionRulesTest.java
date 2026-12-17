package com.helipatel.auctions;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.helipatel.auctions.auctions.DutchAuction;
import com.helipatel.auctions.auctions.EnglishAuction;
import com.helipatel.auctions.auctions.FirstPriceAuction;
import com.helipatel.auctions.auctions.SecondPriceAuction;
import com.helipatel.auctions.model.AuctionContext;
import com.helipatel.auctions.model.AuctionResult;
import com.helipatel.auctions.model.Bidder;
import com.helipatel.auctions.strategies.TruthfulStrategy;

import java.util.List;
import java.util.Random;
import org.junit.Test;

/** Checks each format's rules on small hand-built examples. */
public class AuctionRulesTest {

    private static final double EPS = 1e-9;
    private final Random rng = new Random(0);
    private final TruthfulStrategy truthful = new TruthfulStrategy();

    private List<Bidder> bidders(double... values) {
        Bidder[] out = new Bidder[values.length];
        for (int i = 0; i < values.length; i++) {
            out[i] = new Bidder(i, values[i], truthful);
        }
        return List.of(out);
    }

    @Test
    public void firstPriceWinnerPaysOwnBid() {
        AuctionResult r = new FirstPriceAuction().run(bidders(0.3, 0.9, 0.6), new AuctionContext(3, 0), rng);
        assertEquals(1, r.winnerId());
        assertEquals(0.9, r.price(), EPS);
    }

    @Test
    public void secondPriceWinnerPaysSecondHighestBid() {
        AuctionResult r = new SecondPriceAuction().run(bidders(0.3, 0.9, 0.6), new AuctionContext(3, 0), rng);
        assertEquals(1, r.winnerId());
        assertEquals(0.6, r.price(), EPS);
        assertEquals(0.3, r.winnerSurplus(), EPS);
    }

    @Test
    public void secondPricePaysReserveWhenOnlyOneBidQualifies() {
        AuctionResult r = new SecondPriceAuction().run(bidders(0.3, 0.9, 0.6), new AuctionContext(3, 0.7), rng);
        assertEquals(0.7, r.price(), EPS);
    }

    @Test
    public void unsoldWhenNoBidMeetsReserve() {
        AuctionResult r = new SecondPriceAuction().run(bidders(0.3, 0.4), new AuctionContext(2, 0.5), rng);
        assertFalse(r.sold());
        assertEquals(0.0, r.price(), EPS);
        assertFalse(new EnglishAuction().run(bidders(0.3, 0.4), new AuctionContext(2, 0.5), rng).sold());
    }

    @Test
    public void englishAuctionEndsNearSecondHighestValue() {
        double inc = 0.001;
        AuctionResult r = new EnglishAuction(inc).run(bidders(0.3, 0.9, 0.6), new AuctionContext(3, 0), rng);
        assertEquals(1, r.winnerId());
        assertTrue("price should be within one step of 0.6", Math.abs(r.price() - 0.6) <= inc + EPS);
    }

    @Test
    public void dutchAuctionStopsAtHighestBid() {
        double dec = 0.001;
        AuctionResult r = new DutchAuction(dec).run(bidders(0.3, 0.9, 0.6), new AuctionContext(3, 0), rng);
        assertEquals(1, r.winnerId());
        assertTrue(r.price() <= 0.9 + EPS && r.price() > 0.9 - dec - EPS);
    }

    @Test
    public void highestValueBidderWinsSoAuctionIsEfficient() {
        AuctionResult r = new SecondPriceAuction().run(bidders(0.5, 0.2, 0.8), new AuctionContext(3, 0), rng);
        assertTrue(r.efficient());
    }
}
