package com.helipatel.auctions.sim;

/**
 * Settings for one Monte Carlo experiment.
 *
 * @param numBidders   bidders per auction
 * @param reservePrice the seller's minimum acceptable price
 * @param riskAversion 1 = risk-neutral; below 1 = risk-averse (CRRA)
 * @param trials       how many auctions to simulate
 * @param seed         random seed, so results are reproducible
 */
public record SimulationConfig(int numBidders, double reservePrice, double riskAversion, int trials, long seed) {

    public static SimulationConfig of(int numBidders) {
        return new SimulationConfig(numBidders, 0.0, 1.0, 20_000, 42L);
    }

    public SimulationConfig withReserve(double reserve) {
        return new SimulationConfig(numBidders, reserve, riskAversion, trials, seed);
    }

    public SimulationConfig withRiskAversion(double r) {
        return new SimulationConfig(numBidders, reservePrice, r, trials, seed);
    }

    public SimulationConfig withTrials(int t) {
        return new SimulationConfig(numBidders, reservePrice, riskAversion, t, seed);
    }
}
