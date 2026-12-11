package org.cloudbus.cloudsim.examples;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import org.cloudbus.cloudsim.Host;

/**
 * PART 3 - Evaluation and comparison of the placement policies (25 marks).
 *
 * Runs each policy (FirstFit, BestFit, WorstFit, plus a Default baseline that
 * mimics CloudSim's VmAllocationPolicySimple) on the personalized scenario with
 * 5 different seeds (Params.S, S+1 .. S+4), collects the required metrics
 * and writes:
 *   results/part3_results.csv   - one row per (policy, seed) run
 *   results/part3_summary.csv   - mean and std of every metric over the 5 seeds
 *
 * Usage: ./run.sh Part3   (then: python3 scripts/make_charts.py)
 */
public class Part3 {

	static final String[][] POLICIES = {
			// name, lambda is created in main() (host list dependent)
			{ "FirstFit" }, { "BestFit" }, { "WorstFit" }, { "Default(Simple)" }
	};

	public static void main(String[] args) {
		int[] seeds = Params.seeds();
		System.out.println("=== Part 3: evaluation of placement policies ===");
		System.out.println("Scenario per seed: " + Params.numHosts() + " hosts, " + Params.numVms()
				+ " VMs, " + Params.numCloudlets() + " cloudlets; seeds: S..S+4 = "
				+ seeds[0] + ".." + seeds[seeds.length - 1]);
		System.out.println();

		List<Metrics> results = new ArrayList<Metrics>();

		for (int p = 0; p < POLICIES.length; p++) {
			String name = POLICIES[p][0];
			Function<List<Host>, VmAllocationPolicyBase> factory = policyFactory(name);
			for (int seed : seeds) {
				Metrics m = Evaluator.run(name, factory, seed, 1, true);
				results.add(m);
				m.print();
			}
		}

		writeResultsCsv(results);
		writeSummaryCsv(results);

		System.out.println();
		System.out.println("Wrote results/part3_results.csv and results/part3_summary.csv");
		System.out.println("Now run: python3 scripts/make_charts.py  (to create the charts)");
	}

	static Function<List<Host>, VmAllocationPolicyBase> policyFactory(String name) {
		switch (name) {
			case "FirstFit":
				return hosts -> new FirstFit(hosts);
			case "BestFit":
				return hosts -> new BestFit(hosts);
			case "WorstFit":
				return hosts -> new WorstFit(hosts);
			default:
				return hosts -> new DefaultFit(hosts);
		}
	}

	private static void writeResultsCsv(List<Metrics> results) {
		try (PrintWriter out = new PrintWriter(new FileWriter("results/part3_results.csv"))) {
			out.println(Metrics.csvHeader());
			for (Metrics m : results) {
				out.println(m.toCsvRow());
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/** Aggregates the 5 seeds of every policy: mean and (sample) std per metric. */
	private static void writeSummaryCsv(List<Metrics> results) {
		try (PrintWriter out = new PrintWriter(new FileWriter("results/part3_summary.csv"))) {
			out.println("policy,activeHostsMean,activeHostsStd,cpuUtilMean,cpuUtilStd,"
					+ "ramUtilMean,ramUtilStd,makespanMean,makespanStd,"
					+ "avgResponseTimeMean,avgResponseTimeStd,energyMean,energyStd");
			for (int p = 0; p < POLICIES.length; p++) {
				String name = POLICIES[p][0];
				List<Metrics> rs = new ArrayList<Metrics>();
				for (Metrics m : results) {
					if (m.policy.equals(name)) {
						rs.add(m);
					}
				}
				out.println(String.format(
						"%s,%.2f,%.2f,%.4f,%.4f,%.4f,%.4f,%.2f,%.2f,%.2f,%.2f,%.1f,%.1f",
						name,
						mean(rs, "active"), std(rs, "active"),
						mean(rs, "cpu"), std(rs, "cpu"),
						mean(rs, "ram"), std(rs, "ram"),
						mean(rs, "makespan"), std(rs, "makespan"),
						mean(rs, "resp"), std(rs, "resp"),
						mean(rs, "energy"), std(rs, "energy")));
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	private static double[] values(List<Metrics> rs, String metric) {
		double[] v = new double[rs.size()];
		for (int i = 0; i < rs.size(); i++) {
			Metrics m = rs.get(i);
			switch (metric) {
				case "active":
					v[i] = m.activeHosts;
					break;
				case "cpu":
					v[i] = m.cpuUtilMean;
					break;
				case "ram":
					v[i] = m.ramUtilMean;
					break;
				case "makespan":
					v[i] = m.makespan;
					break;
				case "resp":
					v[i] = m.avgResponseTime;
					break;
				default:
					v[i] = m.energy;
			}
		}
		return v;
	}

	private static double mean(List<Metrics> rs, String metric) {
		double[] v = values(rs, metric);
		double sum = 0;
		for (double x : v) {
			sum += x;
		}
		return v.length == 0 ? 0 : sum / v.length;
	}

	private static double std(List<Metrics> rs, String metric) {
		double[] v = values(rs, metric);
		if (v.length < 2) {
			return 0;
		}
		double m = mean(rs, metric);
		double sq = 0;
		for (double x : v) {
			sq += (x - m) * (x - m);
		}
		return Math.sqrt(sq / (v.length - 1));
	}
}
