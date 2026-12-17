"""Optional: turn the CSVs in results/ into the charts used in the README.

Run after the Java program:  python scripts/plot_results.py   (needs pandas + matplotlib)
"""

from pathlib import Path

import matplotlib

matplotlib.use("Agg")
import matplotlib.pyplot as plt
import pandas as pd

ROOT = Path(__file__).resolve().parent.parent
RES, DOCS = ROOT / "results", ROOT / "docs"

rev = pd.read_csv(RES / "revenue_by_bidders.csv")
res = pd.read_csv(RES / "reserve_price_sweep.csv")
risk = pd.read_csv(RES / "risk_aversion.csv")

fig, axes = plt.subplots(1, 3, figsize=(13, 3.8))

ax = axes[0]
theory = rev.drop_duplicates("bidders")
ax.plot(theory["bidders"], theory["theory"], color="black", lw=1, label="Theory: (n-1)/(n+1)")
for k, (fmt, g) in enumerate(rev.groupby("format")):
    # nudge each format sideways so overlapping points stay visible
    ax.scatter(g["bidders"] + (k - 1.5) * 0.15, g["mean_revenue"], s=18, label=fmt)
ax.set_title("1. Same expected revenue in every format")
ax.set_xlabel("Number of bidders")
ax.set_ylabel("Seller revenue")
ax.legend(fontsize=7)

ax = axes[1]
ax.plot(res["reserve"], res["theory"], color="black", lw=1, label="Theory")
ax.scatter(res["reserve"], res["mean_revenue"], s=18, color="#2563eb", label="Simulated")
ax.axvline(0.5, ls=":", color="gray")
ax.set_title("2. Revenue peaks at a reserve of 0.5")
ax.set_xlabel("Reserve price (3 bidders)")
ax.legend(fontsize=8)

ax = axes[2]
for fmt, g in risk.groupby("format"):
    ax.plot(g["risk_aversion_r"], g["mean_revenue"], marker="o", label=fmt)
ax.invert_xaxis()
ax.set_title("3. Risk aversion favors first-price")
ax.set_xlabel("CRRA r (1 = risk-neutral, lower = more averse)")
ax.legend(fontsize=8)

for a in axes:
    a.grid(alpha=0.3)
fig.tight_layout()
DOCS.mkdir(exist_ok=True)
fig.savefig(DOCS / "results.png", dpi=150)
print("Saved", DOCS / "results.png")
