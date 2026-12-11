#!/usr/bin/env python3
"""Creates the two charts required by Part 3 from the Part 3 CSV results.

Input : results/part3_results.csv   (produced by: ./run.sh Part3)
Output: results/chart_energy.png    (energy comparison, mean +/- std over 5 seeds)
        results/chart_load.png      (CPU / RAM utilization distribution per policy)

Requires: pip install matplotlib
"""
import csv
import os

import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt

HERE = os.path.dirname(os.path.abspath(__file__))
RESULTS = os.path.join(HERE, "..", "results")

# 1) read the per-run CSV
rows = []
with open(os.path.join(RESULTS, "part3_results.csv")) as f:
    for r in csv.DictReader(f):
        rows.append(r)

policies = []
for r in rows:
    if r["policy"] not in policies:
        policies.append(r["policy"])


def series(policy, field):
    return [float(r[field]) for r in rows if r["policy"] == policy]


def mean(xs):
    return sum(xs) / len(xs)


def std(xs):
    m = mean(xs)
    return (sum((x - m) ** 2 for x in xs) / (len(xs) - 1)) ** 0.5


energy_mean = [mean(series(p, "energyJ")) for p in policies]
energy_std = [std(series(p, "energyJ")) for p in policies]
cpu_mean = [mean(series(p, "cpuUtilMean")) for p in policies]
ram_mean = [mean(series(p, "ramUtilMean")) for p in policies]

# 2) chart 1: total energy per policy (with std over the 5 seeds)
fig, ax = plt.subplots(figsize=(7, 4.2), constrained_layout=True)
bars = ax.bar(policies, energy_mean, yerr=energy_std, capsize=5,
              color=["#4C72B0", "#55A868", "#C44E52", "#8172B2"])
ax.bar_label(bars, fmt="%.0f J", padding=3, fontsize=9)
ax.set_ylabel("Total energy (Joules)")
ax.set_title("Energy consumption per placement policy\n(mean ± std over 5 seeds)")
ax.grid(axis="y", alpha=0.3)
fig.savefig(os.path.join(RESULTS, "chart_energy.png"), dpi=150)

# 3) chart 2: load distribution - CPU vs RAM utilization per policy
fig, ax = plt.subplots(figsize=(7, 4.2), constrained_layout=True)
x = range(len(policies))
w = 0.38
b1 = ax.bar([i - w / 2 for i in x], cpu_mean, w, label="CPU utilization")
b2 = ax.bar([i + w / 2 for i in x], ram_mean, w, label="RAM utilization")
ax.bar_label(b1, fmt="%.2f", padding=3, fontsize=9)
ax.bar_label(b2, fmt="%.2f", padding=3, fontsize=9)
ax.set_xticks(list(x))
ax.set_xticklabels(policies)
ax.set_ylabel("Utilization fraction (0-1)")
ax.set_title("Load distribution per placement policy\n(mean CPU and RAM utilization over 5 seeds)")
ax.legend()
ax.grid(axis="y", alpha=0.3)
fig.savefig(os.path.join(RESULTS, "chart_load.png"), dpi=150)

print("Wrote results/chart_energy.png and results/chart_load.png")
