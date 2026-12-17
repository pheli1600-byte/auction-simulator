# Auction Simulator

[![CI](https://github.com/pheli1600-byte/auction-simulator/actions/workflows/ci.yml/badge.svg)](https://github.com/pheli1600-byte/auction-simulator/actions/workflows/ci.yml)

Should a seller use a sealed-bid auction or an open auction? Should they set a minimum price? This
Java project simulates four classic auction formats with thousands of rational bidders and checks
the results against auction theory, including the case where theory says the formats stop being
equivalent.

![Results](docs/results.png)

## The four formats

| Format | Rules | How bidders bid in equilibrium |
|---|---|---|
| **First-price sealed bid** | Highest bid wins, pays own bid | Shade below value: `(n−1)/n × value` |
| **Second-price sealed bid** (Vickrey) | Highest bid wins, pays 2nd-highest bid | Bid true value (dominant strategy) |
| **English** (ascending clock) | Price rises until one bidder is left | Stay in until price reaches your value |
| **Dutch** (descending clock) | Price falls until someone accepts | Same as first-price |

Bidders have independent private values drawn from Uniform[0, 1].

## Findings

1. **Revenue equivalence.** With risk-neutral bidders, all four formats earn the seller the same
   expected revenue, `(n−1)/(n+1)`: 0.600 with 4 bidders, 0.818 with 10. Every simulated value is
   within a few thousandths of theory, and every format gives the item to the bidder who values it
   most.
2. **Reserve prices raise revenue, at a cost.** With 3 bidders, a reserve price of 0.5 raises
   expected revenue from 0.500 to 0.531 (+6%), matching Myerson's optimal-auction result. But the
   item goes unsold 12.5% of the time, so the seller gains by sometimes destroying value: a real
   revenue vs. efficiency trade-off.
3. **Risk aversion breaks equivalence.** Risk-averse bidders shade first-price bids less (losing
   hurts more than overpaying a little), while second-price bidding doesn't change. With 4 bidders
   and CRRA r = 0.5, first-price revenue is 0.687 vs 0.600 for second-price.

## Run it

```bash
mvn test                       # 18 JUnit tests
mvn compile exec:java          # runs the 3 experiments, writes results/*.csv
python scripts/plot_results.py # optional: rebuild docs/results.png from the CSVs
```

Requires Java 17+ and Maven.

## Design

```
src/main/java/com/helipatel/auctions/
  model/        Bidder, AuctionContext (public info), AuctionResult
  strategies/   BiddingStrategy interface; TruthfulStrategy, FirstPriceEquilibrium
  auctions/     Auction interface + FirstPrice, SecondPrice, English, Dutch
  sim/          MonteCarlo runner, SimulationConfig/Stats, closed-form Theory
  Main.java     the three experiments
```

- Each `Auction` knows its own equilibrium strategy, so the simulator never special-cases formats.
- The clock auctions are simulated step by step (0.001 increments), not shortcut, so the
  English ≈ second-price and Dutch ≈ first-price equivalences are shown, not assumed.
- **Common random numbers:** every format sees the same random bidder values (same seed), so
  differences come from the rules, not luck.
- Tests check each format's rules on hand-built examples, the strategy formulas, and that simulated
  revenue matches theory within 4 standard errors.

## Limitations and extensions

- Values are independent and uniform; real bidders' values are often correlated (common-value
  auctions, the "winner's curse").
- Bidders are symmetric and perfectly rational.
- Extensions: asymmetric bidders, common values, collusion between bidders, multi-unit auctions.

## License

MIT
