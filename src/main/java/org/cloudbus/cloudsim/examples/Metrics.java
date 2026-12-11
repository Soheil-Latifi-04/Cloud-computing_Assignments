package org.cloudbus.cloudsim.examples;

import java.util.ArrayList;
import java.util.List;

import org.cloudbus.cloudsim.Cloudlet;
import org.cloudbus.cloudsim.Datacenter;
import org.cloudbus.cloudsim.Host;

/**
 * Collects the metrics required by Part 3 for one finished simulation run:
 * active hosts, CPU/RAM utilization (mean and std over active hosts),
 * makespan, average response time and total energy (linear power model).
 */
public class Metrics {


	public final String policy;
	public final int seed;
	public final int totalHosts;
	public final int activeHosts;
	public final double cpuUtilMean;
	public final double cpuUtilStd;
	public final double ramUtilMean;
	public final double ramUtilStd;
	public final double makespan;
	public final double avgResponseTime;
	/** Total energy in Joules (P = P_idle + (P_max - P_idle) * U, U constant over makespan). */
	public final double energy;

	public Metrics(String policy, int seed, int totalHosts, int activeHosts,
			double cpuUtilMean, double cpuUtilStd, double ramUtilMean, double ramUtilStd,
			double makespan, double avgResponseTime, double energy) {
		this.policy = policy;
		this.seed = seed;
		this.totalHosts = totalHosts;
		this.activeHosts = activeHosts;
		this.cpuUtilMean = cpuUtilMean;
		this.cpuUtilStd = cpuUtilStd;
		this.ramUtilMean = ramUtilMean;
		this.ramUtilStd = ramUtilStd;
		this.makespan = makespan;
		this.avgResponseTime = avgResponseTime;
		this.energy = energy;
	}

	/**
	 * Collects all metrics (call before/after CloudSim.stopSimulation() -
	 * it uses the persistent allocation records, not live host state).
	 * @param policy     the policy instance that ran the simulation (VmAllocationPolicyBase)
	 * @param policyName policy name for the CSV row
	 * @param seed       the workload seed of this run
	 * @param datacenter the datacenter of this run
	 * @param cloudlets  the received (finished) cloudlet list from the broker
	 */
	public static Metrics collect(VmAllocationPolicyBase policy, String policyName, int seed,
			Datacenter datacenter, List<Cloudlet> cloudlets) {
		List<Host> hosts = datacenter.getHostList();
		List<Integer> activeHostIds = new ArrayList<Integer>();

		for (Host host : hosts) {
			if (policy.getAllocatedMips().getOrDefault(host.getId(), 0.0) > 0) {
				activeHostIds.add(host.getId());
			}
		}

		// per-active-host utilization from the persistent allocation records
		int n = activeHostIds.size();
		double[] cpuUtils = new double[n];
		double[] ramUtils = new double[n];
		for (int i = 0; i < n; i++) {
			Host host = hosts.get(activeHostIds.get(i));
			cpuUtils[i] = policy.getAllocatedMips().getOrDefault(host.getId(), 0.0) / host.getTotalMips();
			ramUtils[i] = policy.getAllocatedRam().getOrDefault(host.getId(), 0.0) / host.getRam();
		}

		// makespan and response time from finished cloudlets
		double makespan = 0;
		double responseSum = 0;
		int success = 0;
		for (Cloudlet cloudlet : cloudlets) {
			if (cloudlet.getCloudletStatus() == Cloudlet.SUCCESS) {
				success++;
				if (cloudlet.getFinishTime() > makespan) {
					makespan = cloudlet.getFinishTime();
				}
				responseSum += cloudlet.getFinishTime() - cloudlet.getSubmissionTime();
			}
		}
		double avgResponse = success == 0 ? 0 : responseSum / success;

		// energy with the linear power model: each active host draws its power
		// during the whole makespan. U is the (constant) allocated share of
		// the host CPU - a documented simplification of the linear model.
		double energy = 0;
		for (int i = 0; i < n; i++) {
			Host host = hosts.get(activeHostIds.get(i));
			boolean small = host.getNumberOfPes() == Params.CORES_SMALL_HOST;
			double pIdle = small ? Params.P_IDLE_8CORE : Params.P_IDLE_16CORE;
			double pMax = small ? Params.P_MAX_8CORE : Params.P_MAX_16CORE;
			double power = pIdle + (pMax - pIdle) * cpuUtils[i];
			energy += power * makespan;
		}

		return new Metrics(policyName, seed, hosts.size(), n,
				mean(cpuUtils, n), std(cpuUtils, n),
				mean(ramUtils, n), std(ramUtils, n),
				makespan, avgResponse, energy);
	}

	private static double mean(double[] values, int n) {
		if (n == 0) {
			return 0;
		}
		double sum = 0;
		for (int i = 0; i < n; i++) {
			sum += values[i];
		}
		return sum / n;
	}

	private static double std(double[] values, int n) {
		if (n < 2) {
			return 0;
		}
		double m = mean(values, n);
		double sqSum = 0;
		for (int i = 0; i < n; i++) {
			sqSum += (values[i] - m) * (values[i] - m);
		}
		return Math.sqrt(sqSum / n);
	}

	public static String csvHeader() {
		return "policy,seed,totalHosts,activeHosts,cpuUtilMean,cpuUtilStd,ramUtilMean,ramUtilStd,makespan,avgResponseTime,energyJ";
	}

	public String toCsvRow() {
		return String.format("%s,%d,%d,%d,%.4f,%.4f,%.4f,%.4f,%.2f,%.2f,%.1f",
				policy, seed, totalHosts, activeHosts,
				cpuUtilMean, cpuUtilStd, ramUtilMean, ramUtilStd,
				makespan, avgResponseTime, energy);
	}

	public void print() {
		System.out.printf(
				"  %-10s seed=%-6d activeHosts=%2d/%-3d cpuUtil=%.3f (std %.3f) ramUtil=%.3f (std %.3f) makespan=%.2f avgResp=%.2f energy=%.0f J%n",
				policy, seed, activeHosts, totalHosts, cpuUtilMean, cpuUtilStd,
				ramUtilMean, ramUtilStd, makespan, avgResponseTime, energy);
	}
}
