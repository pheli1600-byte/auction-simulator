# How this project works (plain-English walkthrough)

## The setup
Each bidder has a private value between 0 and 1 (how much the item is worth to them). Nobody knows
anyone else's value. The seller wants to know which auction rules earn the most.

## The code, piece by piece
- **`Bidder`** (a Java `record`): id, private value, and a strategy.
- **`BiddingStrategy`** (interface): turns a value into a bid.
  - `TruthfulStrategy`: bid your value.
  - `FirstPriceEquilibrium`: bid less than your value ("shade").
- **`Auction`** (interface): `run(bidders, context, rng)` returns an `AuctionResult`.
  Four classes implement it. Each also says which strategy rational bidders use in it.
- **`MonteCarlo`**: draws random values, runs the auction 20,000 times, averages revenue,
  efficiency, and sell rate. Uses a fixed seed so results are reproducible.
- **`Theory`**: the textbook formulas. Tests check the simulation against them.

## Why bidders bid what they bid
- **Second-price:** your bid decides *whether* you win, but not *what you pay* (you pay the next
  bid). Bidding above your value risks paying more than it's worth; below risks losing an item you'd
  have profited from. So bidding exactly your value is always best: a *dominant strategy*.
- **First-price:** you pay your bid, so bidding your value guarantees zero profit. You shade down.
  With n bidders and uniform values, the equilibrium bid is `(n−1)/n × value`. More bidders = more
  competition = less shading.
- **English** works like second-price (you drop out at your value; the winner pays roughly where the
  second-to-last bidder quit). **Dutch** works like first-price (you decide in advance at what price
  you'll jump in).

## The three experiments
1. **Revenue equivalence theorem:** under these assumptions, every format gives the same expected
   revenue: the expected second-highest value, `(n−1)/(n+1)`. First-price bidders shade by exactly
   enough to cancel out paying their own bid.
2. **Reserve price:** a minimum price of 0.5 raises revenue (bidders with high values must pay at
   least 0.5 even with weak competition), but the item is unsold whenever everyone's value is below
   0.5. That's lost efficiency: someone valued it, and it wasn't sold.
3. **Risk aversion:** a risk-averse bidder in a first-price auction shades less to avoid losing.
   In second-price, truthful bidding is still best. So first-price earns more. This is one reason
   real sellers often prefer sealed first-price formats.

## Questions an interviewer might ask
1. *Why is truthful bidding dominant in a second-price auction?* See above: your bid doesn't set your price.
2. *If revenue is the same, why do formats differ in practice?* Risk aversion, collusion (easier in
   open auctions where bidders can signal), correlated values, asymmetric bidders.
3. *What's the winner's curse?* In common-value auctions (e.g. oil rights), winning means you were
   the most optimistic, so you probably overestimated. Not modeled here.
4. *Why is the optimal reserve 0.5 regardless of the number of bidders?* It's where the "marginal
   revenue" of a bidder (`2v − 1` for uniform values) equals the seller's own value of 0.
5. *Why Java interfaces here?* Adding a new format or strategy means writing one class; the
   simulator and tests don't change.
6. *How do you know the simulation is right?* Hand-built examples for each rule, plus simulated
   averages within 4 standard errors of the theory.
7. *Real-world link?* FCC spectrum auctions, Google ad auctions (a generalized second-price
   auction), Treasury auctions, eBay (a proxy-bid English auction).
