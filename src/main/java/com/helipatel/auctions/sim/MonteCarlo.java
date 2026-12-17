package com.helipatel.auctions.sim;

import com.helipatel.auctions.auctions.Auction;
import com.helipatel.auctions.model.AuctionContext;
import com.helipatel.auctions.model.AuctionResult;
import com.helipatel.auctions.model.Bidder;
import com.helipatel.auctions.strategies.BiddingStrategy;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Runs an auction format many times with random private values and averages
 * the results. Values are drawn independently from Uniform[0, 1].
 *
 * The same seed gives every format the same sequence of bidder values, so
 * differences between formats come from the rules, not from luck
 * ("common random numbers").
 */
public final class MonteCarlo {

    private MonteCarlo() { }

    public static SimulationStats run(Auction auction, SimulationConfig config) {
        Random valueRng = new Random(config.seed());
        Random tieRng = new Random(config.seed() + 1);
        AuctionContext context = new AuctionContext(config.numBidders(), config.reservePrice());
        BiddingStrategy strategy = auction.equilibriumStrategy(config.riskAversion());

        double sum = 0;
        double sumSq = 0;
        int efficient = 0;
        int sold = 0;
        double surplus = 0;

        for (int t = 0; t < config.trials(); t++) {
            List<Bidder> bidders = new ArrayList<>(config.numBidders());
            for (int i = 0; i < config.numBidders(); i++) {
                bidders.add(new Bidder(i, valueRng.nextDouble(), strategy));
            }
            AuctionResult r = auction.run(bidders, context, tieRng);
            sum += r.price();
            sumSq += r.price() * r.price();
            if (r.efficient()) {
                efficient++;
            }
            if (r.sold()) {
                sold++;
            }
            surplus += r.winnerSurplus();
        }

        int n = config.trials();
        double mean = sum / n;
        double variance = (sumSq - n * mean * mean) / (n - 1);
        return new SimulationStats(auction.name(), mean, Math.sqrt(variance / n),
                (double) efficient / n, (double) sold / n, surplus / n);
    }
}
