package com.helipatel.auctions.sim;

/**
 * Closed-form benchmarks for independent private values drawn from Uniform[0, 1].
 * The simulation results are checked against these.
 */
public final class Theory {

    private Theory() { }

    /**
     * Expected revenue with n risk-neutral bidders and reserve price R, which is the
     * SAME for first-price, second-price, English and Dutch auctions
     * (the Revenue Equivalence Theorem):
     *
     *   E[revenue] = 2n(1 - R^(n+1)) / (n + 1) - (1 - R^n)
     *
     * With no reserve this is (n - 1) / (n + 1): the expected second-highest value.
     */
    public static double expectedRevenue(int n, double reserve) {
        return 2.0 * n * (1 - Math.pow(reserve, n + 1)) / (n + 1) - (1 - Math.pow(reserve, n));
    }

    /**
     * Revenue-maximizing reserve price (Myerson, 1981). For Uniform[0, 1] it is 0.5,
     * whatever the number of bidders: set the reserve where "marginal revenue"
     * 2v - 1 crosses zero, i.e. treat the seller's own value (0) as a bidder.
     */
    public static double optimalReserve() {
        return 0.5;
    }

    /** Expected first-price revenue when bidders have CRRA risk aversion r (no reserve). */
    public static double expectedFirstPriceRevenueRiskAverse(int n, double r) {
        // Bid is a constant fraction of value: (n-1)/(n-1+r) * v; E[max value] = n/(n+1).
        return (n - 1) / (n - 1 + r) * n / (n + 1.0);
    }
}
