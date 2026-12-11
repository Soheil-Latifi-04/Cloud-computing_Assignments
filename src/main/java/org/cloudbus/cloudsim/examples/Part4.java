package org.cloudbus.cloudsim.examples;

import java.io.FileWriter;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

/**
 * PART 4 - extra run for the analytical question "what if the number of VMs
 * is doubled? does the ranking of the policies change?"
 *
 * Runs every policy once with seed = Params.S, first with the normal number
 * of VMs (x1) and then with twice as many VMs (x2), and writes both result
 * sets to results/part4_results.csv.
 *
 * Usage: ./run.sh Part4
 */
public class Part4 {

	public static void main(String[] args) {
		System.out.println("=== Part 4: doubling the number of VMs (seed=" + Params.S + ") ===");
		System.out.println("Normal run: " + Params.numVms() + " VMs | doubled run: "
				+ Params.numVms() * 2 + " VMs (" + Params.numCloudlets() + " cloudlets in both)");
		System.out.println();

		List<Metrics> results = new ArrayList<Metrics>();

		String[][] policies = {
				{ "FirstFit" }, { "BestFit" }, { "WorstFit" }, { "Default(Simple)" }
		};
		for (String[] p : policies) {
			String name = p[0];
			var factory = Part3.policyFactory(name);
			results.add(Evaluator.run(name, factory, Params.S, 1, true)); // normal
			results.add(Evaluator.run(name + " x2", factory, Params.S, 2, true)); // doubled VMs
		}

		try (PrintWriter out = new PrintWriter(new FileWriter("results/part4_results.csv"))) {
			out.println("vmMultiplier," + Metrics.csvHeader());
			for (Metrics m : results) {
				int multiplier = m.policy.endsWith(" x2") ? 2 : 1;
				out.println(multiplier + "," + m.toCsvRow());
			}
		} catch (Exception e) {
			e.printStackTrace();
		}

		System.out.println("Results (x1 = normal, x2 = doubled VMs):");
		for (Metrics m : results) {
			m.print();
		}
		System.out.println();
		System.out.println("Wrote results/part4_results.csv");
	}
}
