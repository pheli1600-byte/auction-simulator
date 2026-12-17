package com.helipatel.auctions;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.helipatel.auctions.model.AuctionContext;
import com.helipatel.auctions.strategies.FirstPriceEquilibrium;
import org.junit.Test;

public class StrategyTest {

    private static final double EPS = 1e-9;

    @Test
    public void riskNeutralBidsAreShadedByOneOverN() {
        FirstPriceEquilibrium s = FirstPriceEquilibrium.riskNeutral();
        assertEquals(0.75 * 0.8, s.bid(0.8, new AuctionContext(4, 0)), EPS);
        assertEquals(0.5 * 0.8, s.bid(0.8, new AuctionContext(2, 0)), EPS);
    }

    @Test
    public void riskAverseBiddersBidMore() {
        AuctionContext ctx = new AuctionContext(4, 0);
        double neutral = FirstPriceEquilibrium.riskNeutral().bid(0.8, ctx);
        double averse = new FirstPriceEquilibrium(0.5).bid(0.8, ctx);
        assertTrue(averse > neutral);
        assertTrue(averse < 0.8);
    }

    @Test
    public void reserveStrategyHitsReserveAtCutoffAndNoBidBelow() {
        FirstPriceEquilibrium s = FirstPriceEquilibrium.riskNeutral();
        AuctionContext ctx = new AuctionContext(3, 0.5);
        assertEquals(0.5, s.bid(0.5, ctx), EPS);   // bidder exactly at the reserve bids the reserve
        assertEquals(0.0, s.bid(0.4, ctx), EPS);   // below reserve: no bid
        assertTrue(s.bid(0.9, ctx) > 0.5 && s.bid(0.9, ctx) < 0.9);
    }

    @Test
    public void reserveStrategyMatchesNoReserveFormulaWhenReserveIsZero() {
        // v - v^n / (n v^(n-1)) = (n-1)/n * v
        FirstPriceEquilibrium s = FirstPriceEquilibrium.riskNeutral();
        assertEquals(2.0 / 3 * 0.6, s.bid(0.6, new AuctionContext(3, 0)), EPS);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void riskAversionWithReserveIsRejected() {
        new FirstPriceEquilibrium(0.5).bid(0.8, new AuctionContext(3, 0.2));
    }
}
