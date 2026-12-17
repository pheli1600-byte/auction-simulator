package com.helipatel.auctions.strategies;

import com.helipatel.auctions.model.AuctionContext;

/**
 * Equilibrium bidding in a first-price (or Dutch) auction, values uniform on [0, 1].
 *
 * In a first-price auction you pay your own bid, so you "shade" it below your
 * value: bidding lower means a smaller chance of winning but more profit if
 * you do. The equilibrium balances those two forces.
 *
 * Risk-neutral, no reserve:   b(v) = (n - 1) / n * v
 * Risk-neutral, reserve R:    b(v) = v - (v^n - R^n) / (n * v^(n-1))   for v >= R
 * Risk-averse (CRRA, u = x^r with 0 < r <= 1), no reserve:
 *                             b(v) = (n - 1) / (n - 1 + r) * v
 *
 * Risk-averse bidders shade less (bid closer to their value) because losing
 * hurts more than overpaying a little. That breaks revenue equivalence.
 */
public final class FirstPriceEquilibrium implements BiddingStrategy {

    private final double riskAversion;

    /** @param riskAversion r in (0, 1]; 1 = risk-neutral, smaller = more risk-averse */
    public FirstPriceEquilibrium(double riskAversion) {
        if (riskAversion <= 0 || riskAversion > 1) {
            throw new IllegalArgumentException("riskAversion must be in (0, 1]");
        }
        this.riskAversion = riskAversion;
    }

    public static FirstPriceEquilibrium riskNeutral() {
        return new FirstPriceEquilibrium(1.0);
    }

    @Override
    public double bid(double value, AuctionContext context) {
        int n = context.numBidders();
        double reserve = context.reservePrice();
        if (reserve > 0 && riskAversion < 1) {
            throw new UnsupportedOperationException(
                "Closed-form equilibrium with both risk aversion and a reserve price is not implemented");
        }
        if (value < reserve) {
            return 0.0; // cannot profitably win, so effectively do not bid
        }
        if (n == 1) {
            return reserve; // no competition: bid the minimum
        }
        if (reserve > 0) {
            return value - (Math.pow(value, n) - Math.pow(reserve, n)) / (n * Math.pow(value, n - 1));
        }
        return (n - 1) / (n - 1 + riskAversion) * value;
    }
}
