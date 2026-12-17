package com.helipatel.auctions;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.helipatel.auctions.auctions.Auction;
import com.helipatel.auctions.auctions.DutchAuction;
import com.helipatel.auctions.auctions.EnglishAuction;
import com.helipatel.auctions.auctions.FirstPriceAuction;
import com.helipatel.auctions.auctions.SecondPriceAuction;
import com.helipatel.auctions.sim.MonteCarlo;
import com.helipatel.auctions.sim.SimulationConfig;
import com.helipatel.auctions.sim.SimulationStats;
import com.helipatel.auctions.sim.Theory;

import java.util.List;
import org.junit.Test;

/** The simulation should reproduce known auction-theory results. */
public class TheoryMatchesSimulationTest {

    private static final List<Auction> FORMATS = List.of(
            new FirstPriceAuction(), new SecondPriceAuction(), new EnglishAuction(), new DutchAuction());

    /** Within 4 standard errors, plus one clock step for the clock auctions. */
    private static void assertClose(double expected, SimulationStats s) {
        double tol = 4 * s.revenueStdError() + 0.002;
        assertEquals(s.auction(), expected, s.meanRevenue(), tol);
    }

    @Test
    public void revenueEquivalenceAcrossAllFormats() {
        for (int n : new int[] {2, 5}) {
            double theory = Theory.expectedRevenue(n, 0.0);
            for (Auction a : FORMATS) {
                assertClose(theory, MonteCarlo.run(a, SimulationConfig.of(n)));
            }
        }
    }

    @Test
    public void revenueWithReserveMatchesFormula() {
        for (Auction a : List.of(new FirstPriceAuction(), new SecondPriceAuction())) {
            assertClose(Theory.expectedRevenue(3, 0.5), MonteCarlo.run(a, SimulationConfig.of(3).withReserve(0.5)));
        }
    }

    @Test
    public void optimalReserveBeatsNoReserveAndTooHighReserve() {
        Auction spa = new SecondPriceAuction();
        SimulationConfig base = SimulationConfig.of(3).withTrials(50_000);
        double none = MonteCarlo.run(spa, base).meanRevenue();
        double best = MonteCarlo.run(spa, base.withReserve(0.5)).meanRevenue();
        double tooHigh = MonteCarlo.run(spa, base.withReserve(0.85)).meanRevenue();
        assertTrue(best > none);
        assertTrue(best > tooHigh);
    }

    @Test
    public void reservePriceSometimesLeavesItemUnsold() {
        SimulationStats s = MonteCarlo.run(new SecondPriceAuction(), SimulationConfig.of(3).withReserve(0.5));
        // Unsold only if all 3 values are below 0.5: probability 0.5^3 = 12.5%.
        assertEquals(0.875, s.sellRate(), 0.01);
    }

    @Test
    public void riskAversionBreaksRevenueEquivalence() {
        SimulationConfig cfg = SimulationConfig.of(4).withRiskAversion(0.5);
        SimulationStats fpa = MonteCarlo.run(new FirstPriceAuction(), cfg);
        SimulationStats spa = MonteCarlo.run(new SecondPriceAuction(), cfg);
        assertClose(Theory.expectedFirstPriceRevenueRiskAverse(4, 0.5), fpa);
        assertClose(Theory.expectedRevenue(4, 0.0), spa); // truthful bidding is unaffected
        assertTrue(fpa.meanRevenue() > spa.meanRevenue());
    }

    @Test
    public void sameSeedGivesSameResult() {
        SimulationConfig cfg = SimulationConfig.of(4);
        assertEquals(MonteCarlo.run(new FirstPriceAuction(), cfg).meanRevenue(),
                MonteCarlo.run(new FirstPriceAuction(), cfg).meanRevenue(), 0.0);
    }
}
