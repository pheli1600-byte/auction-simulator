package com.helipatel.auctions.sim;

/**
 * Summary of many simulated auctions.
 *
 * @param meanRevenue        average price paid (0 counted when unsold)
 * @param revenueStdError    standard error of meanRevenue
 * @param efficiency         share of auctions where the highest-value bidder won
 * @param sellRate           share of auctions where the item sold
 * @param meanWinnerSurplus  average (value - price) for winners, over all auctions
 */
public record SimulationStats(String auction, double meanRevenue, double revenueStdError,
                              double efficiency, double sellRate, double meanWinnerSurplus) {
}
