package com.helipatel.auctions;

import com.helipatel.auctions.auctions.Auction;
import com.helipatel.auctions.auctions.DutchAuction;
import com.helipatel.auctions.auctions.EnglishAuction;
import com.helipatel.auctions.auctions.FirstPriceAuction;
import com.helipatel.auctions.auctions.SecondPriceAuction;
import com.helipatel.auctions.sim.MonteCarlo;
import com.helipatel.auctions.sim.SimulationConfig;
import com.helipatel.auctions.sim.SimulationStats;
import com.helipatel.auctions.sim.Theory;

import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * Runs three experiments and prints the results (CSV copies go to results/).
 *
 *   1. Revenue equivalence: four formats, 2 to 10 bidders.
 *   2. Reserve prices: what minimum price maximizes the seller's revenue?
 *   3. Risk aversion: the case where revenue equivalence breaks.
 */
public final class Main {

    private static final List<Auction> FORMATS = List.of(
            new FirstPriceAuction(), new SecondPriceAuction(), new EnglishAuction(), new DutchAuction());

    public static void main(String[] args) throws IOException {
        Locale.setDefault(Locale.US);
        Path out = Path.of("results");
        Files.createDirectories(out);
        revenueEquivalence(out.resolve("revenue_by_bidders.csv"));
        reservePrices(out.resolve("reserve_price_sweep.csv"));
        riskAversion(out.resolve("risk_aversion.csv"));
        System.out.println("\nCSV files written to " + out.toAbsolutePath());
    }

    private static void revenueEquivalence(Path csv) throws IOException {
        System.out.println("EXPERIMENT 1: Revenue equivalence (risk-neutral bidders, no reserve)");
        System.out.printf("%-8s %-28s %10s %10s %10s%n", "Bidders", "Format", "Revenue", "Theory", "Efficient");
        try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(csv))) {
            w.println("bidders,format,mean_revenue,std_error,theory,efficiency");
            for (int n = 2; n <= 10; n += 2) {
                double theory = Theory.expectedRevenue(n, 0.0);
                for (Auction a : FORMATS) {
                    SimulationStats s = MonteCarlo.run(a, SimulationConfig.of(n));
                    System.out.printf("%-8d %-28s %10.4f %10.4f %9.1f%%%n",
                            n, a.name(), s.meanRevenue(), theory, 100 * s.efficiency());
                    w.printf("%d,%s,%.6f,%.6f,%.6f,%.4f%n",
                            n, a.name(), s.meanRevenue(), s.revenueStdError(), theory, s.efficiency());
                }
            }
        }
    }

    private static void reservePrices(Path csv) throws IOException {
        int n = 3;
        System.out.println("\nEXPERIMENT 2: Reserve price sweep (" + n + " bidders, second-price auction)");
        System.out.printf("%-8s %10s %10s %10s %10s%n", "Reserve", "Revenue", "Theory", "Sold", "Efficient");
        Auction spa = new SecondPriceAuction();
        try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(csv))) {
            w.println("reserve,mean_revenue,theory,sell_rate,efficiency");
            for (int i = 0; i <= 18; i++) {
                double r = i * 0.05;
                SimulationStats s = MonteCarlo.run(spa, SimulationConfig.of(n).withReserve(r));
                double theory = Theory.expectedRevenue(n, r);
                System.out.printf("%-8.2f %10.4f %10.4f %9.1f%% %9.1f%%%n",
                        r, s.meanRevenue(), theory, 100 * s.sellRate(), 100 * s.efficiency());
                w.printf("%.2f,%.6f,%.6f,%.4f,%.4f%n", r, s.meanRevenue(), theory, s.sellRate(), s.efficiency());
            }
        }
        System.out.printf("Theory: the optimal reserve is %.2f for any number of bidders.%n", Theory.optimalReserve());
    }

    private static void riskAversion(Path csv) throws IOException {
        int n = 4;
        System.out.println("\nEXPERIMENT 3: Risk-averse bidders (" + n + " bidders, no reserve)");
        System.out.printf("%-14s %-28s %10s%n", "Risk aversion", "Format", "Revenue");
        try (PrintWriter w = new PrintWriter(Files.newBufferedWriter(csv))) {
            w.println("risk_aversion_r,format,mean_revenue,theory_first_price");
            for (double r : new double[] {1.0, 0.75, 0.5, 0.25}) {
                for (Auction a : List.of(new FirstPriceAuction(), new SecondPriceAuction())) {
                    SimulationStats s = MonteCarlo.run(a, SimulationConfig.of(n).withRiskAversion(r));
                    System.out.printf("%-14.2f %-28s %10.4f%n", r, a.name(), s.meanRevenue());
                    w.printf("%.2f,%s,%.6f,%.6f%n", r, a.name(), s.meanRevenue(),
                            Theory.expectedFirstPriceRevenueRiskAverse(n, r));
                }
            }
        }
        System.out.println("Risk-averse bidders shade first-price bids less, so first-price beats second-price.");
    }
}
