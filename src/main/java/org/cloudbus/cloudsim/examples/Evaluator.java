package org.cloudbus.cloudsim.examples;

import java.util.List;
import java.util.function.Function;

import org.cloudbus.cloudsim.Cloudlet;
import org.cloudbus.cloudsim.DatacenterBroker;
import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Log;
import org.cloudbus.cloudsim.core.CloudSim;

/**
 * Runs one complete simulation (init -> datacenter -> broker -> VMs/cloudlets
 * -> simulation -> metrics) for a given placement policy, seed and VM count.
 * Shared by Part2, Part3 and Part4.
 */
public final class Evaluator {

	private Evaluator() {
	}

	/**
	 * @param policyName   name used in printed results and the CSV
	 * @param policyFactory builds the policy on the datacenter's host list,
	 *                      e.g. {@code hosts -> new FirstFit(hosts)}
	 * @param seed         workload seed (drives the random cloudlet lengths)
	 * @param vmMultiplier multiplies the number of VMs (1 = normal, 2 = Part 4)
	 * @param quiet        true = silence the CloudSim log (bulk runs of Part3)
	 */
	public static Metrics run(String policyName, Function<List<Host>, VmAllocationPolicyBase> policyFactory,
			int seed, int vmMultiplier, boolean quiet) {
		if (quiet) {
			Log.disable();
		}

		PersonalScenario.initCloudSim();

		List<Host> hosts = PersonalScenario.createHosts();
		VmAllocationPolicyBase policy = policyFactory.apply(hosts);
		var datacenter = PersonalScenario.createDatacenter("Datacenter_0", policy, hosts);

		DatacenterBroker broker = createBroker();
		int brokerId = broker.getId();

		var vms = PersonalScenario.createVms(brokerId, Params.numVms() * vmMultiplier);
		var cloudlets = PersonalScenario.createCloudlets(brokerId, Params.numCloudlets(), seed);

		broker.submitVmList(vms);
		broker.submitCloudletList(cloudlets);

		CloudSim.startSimulation();
		var received = broker.getCloudletReceivedList();
		CloudSim.stopSimulation();

		if (quiet) {
			Log.enable();
		}
		return Metrics.collect(policy, policyName, seed, datacenter, received);
	}

	public static DatacenterBroker createBroker() {
		DatacenterBroker broker = null;
		try {
			broker = new DatacenterBroker("Broker");
		} catch (Exception e) {
			e.printStackTrace();
			return null;
		}
		return broker;
	}
}
