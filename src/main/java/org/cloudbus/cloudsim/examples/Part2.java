package org.cloudbus.cloudsim.examples;

import java.util.List;

import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Log;
import org.cloudbus.cloudsim.Vm;
import org.cloudbus.cloudsim.core.CloudSim;

/**
 * PART 2 - Implementation of the placement policies (25 marks).
 *
 * Runs the personalized scenario ONCE per policy (seed = Params.S) with the
 * full CloudSim log enabled, so you can see every VM allocation decision
 * ("VM #x has been allocated to the host #y") and the final VM->Host placement.
 *
 * Usage: ./run.sh Part2
 */
public class Part2 {

	public static void main(String[] args) {
		Log.printLine("=== Part 2: placement policies demo (seed=" + Params.S + ") ===");
		Log.printLine("Scenario: " + Params.numHosts() + " hosts, " + Params.numVms()
				+ " VMs, " + Params.numCloudlets() + " cloudlets");
		Log.printLine();

		demoPolicy("FirstFit", hosts -> new FirstFit(hosts));
		demoPolicy("BestFit", hosts -> new BestFit(hosts));
		demoPolicy("WorstFit", hosts -> new WorstFit(hosts));
	}

	private static void demoPolicy(String name,
			java.util.function.Function<List<Host>, VmAllocationPolicyBase> factory) {
		Log.printLine("=================================================================");
		Log.printLine(">>> Policy: " + name);
		Log.printLine("=================================================================");

		PersonalScenario.initCloudSim();

		// policy and datacenter must be built on the SAME host list
		List<Host> hosts = PersonalScenario.createHosts();
		VmAllocationPolicyBase policy = factory.apply(hosts);
		PersonalScenario.createDatacenter("Datacenter_0", policy, hosts);

		var broker = Evaluator.createBroker();
		int brokerId = broker.getId();

		List<Vm> vms = PersonalScenario.createVms(brokerId, Params.numVms());
		var cloudlets = PersonalScenario.createCloudlets(brokerId, Params.numCloudlets(), Params.S);

		broker.submitVmList(vms);
		broker.submitCloudletList(cloudlets);

		CloudSim.startSimulation();
		var received = broker.getCloudletReceivedList();
		CloudSim.stopSimulation();

		// VM -> Host placement of this policy
		Output.printPlacement(name, policy, brokerId, vms);

		Log.printLine();
		Log.printLine(">>> " + name + ": " + received.size() + " cloudlets finished");
		Log.printLine();
	}
}
