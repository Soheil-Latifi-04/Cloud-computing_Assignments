package org.cloudbus.cloudsim.examples;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedList;
import java.util.List;

import org.cloudbus.cloudsim.Cloudlet;
import org.cloudbus.cloudsim.CloudletSchedulerSpaceShared;
import org.cloudbus.cloudsim.CloudletSchedulerTimeShared;
import org.cloudbus.cloudsim.Datacenter;
import org.cloudbus.cloudsim.DatacenterBroker;
import org.cloudbus.cloudsim.DatacenterCharacteristics;
import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Log;
import org.cloudbus.cloudsim.Pe;
import org.cloudbus.cloudsim.Storage;
import org.cloudbus.cloudsim.UtilizationModel;
import org.cloudbus.cloudsim.UtilizationModelFull;
import org.cloudbus.cloudsim.Vm;
import org.cloudbus.cloudsim.VmAllocationPolicySimple;
import org.cloudbus.cloudsim.VmSchedulerSpaceShared;
import org.cloudbus.cloudsim.VmSchedulerTimeShared;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.provisioners.BwProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.PeProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.RamProvisionerSimple;

/**
 * PART 1 - Familiarization and basic modeling (20 marks).
 *
 * Three runs, selected by the first program argument:
 *   time      : simple scenario (2 Host, 4 VM, 8 Cloudlet) with the original
 *               TimeShared schedulers (VmSchedulerTimeShared + CloudletSchedulerTimeShared)
 *   space     : the SAME scenario, only VmScheduler and CloudletScheduler
 *               changed to SpaceShared
 *   personal  : the datacenter built from YOUR personalized parameters (Params.S):
 *               heterogeneous hosts, 3 VM types, random cloudlet lengths
 *
 * Usage: ./run.sh Part1 [time|space|personal]
 */
public class Part1 {

	/** The cloudlet list. */
	private static List<Cloudlet> cloudletList;

	/** The vmlist. */
	private static List<Vm> vmlist;

	public static void main(String[] args) {
		String mode = args.length > 0 ? args[0] : "time";

		if ("space".equals(mode)) {
			Log.printLine("=== Part 1: simple scenario (2 Host, 4 VM, 8 Cloudlet) - SPACE-SHARED schedulers ===");
			runSimpleScenario(true);
		} else if ("personal".equals(mode)) {
			Log.printLine("=== Part 1: personalized scenario (" + Params.numHosts() + " Host, "
					+ Params.numVms() + " VM, " + Params.numCloudlets() + " Cloudlet, seed="
					+ Params.S + ") - default policy ===");
			runPersonalScenario();
		} else {
			Log.printLine("=== Part 1: simple scenario (2 Host, 4 VM, 8 Cloudlet) - TIME-SHARED schedulers ===");
			runSimpleScenario(false);
		}
	}

	/**
	 * The simple 2 Host / 4 VM / 8 Cloudlet scenario of Part 1.
	 * Only the schedulers change between the two modes.
	 */
	private static void runSimpleScenario(boolean spaceShared) {
		Log.printLine("Starting Part1...");

		try {
			// First step: Initialize the CloudSim package. It should be called
			// before creating any entities.
			int num_user = 1;   // number of grid users
			Calendar calendar = Calendar.getInstance();
			boolean trace_flag = false;  // mean trace events

			// Initialize the CloudSim library
			CloudSim.init(num_user, calendar, trace_flag);

			// Second step: Create Datacenters (2 Hosts)
			Datacenter datacenter0 = createSimpleDatacenter("Datacenter_0", spaceShared);

			// Third step: Create Broker
			DatacenterBroker broker = createBroker();
			int brokerId = broker.getId();

			// Fourth step: Create VMs and Cloudlets and send them to broker
			vmlist = createVM(brokerId, 4, spaceShared);        // creating 4 vms
			cloudletList = createCloudlet(brokerId, 8);         // creating 8 cloudlets

			broker.submitVmList(vmlist);
			broker.submitCloudletList(cloudletList);

			// Fifth step: Starts the simulation
			CloudSim.startSimulation();

			// Final step: Print results when simulation is over
			List<Cloudlet> newList = broker.getCloudletReceivedList();

			CloudSim.stopSimulation();

			Output.printCloudletList(newList);

			Log.printLine("Part1 finished!");
		} catch (Exception e) {
			e.printStackTrace();
			Log.printLine("The simulation has been terminated due to an unexpected error");
		}
	}

	/**
	 * Personalized datacenter (hosts / VMs / cloudlets from Params) with the
	 * default placement policy, cloudlet lengths generated with the personal seed.
	 */
	private static void runPersonalScenario() {
		Log.printLine("Starting Part1 (personal)...");
		try {
			PersonalScenario.initCloudSim();

			Datacenter datacenter0 = PersonalScenario.createDatacenter("Datacenter_0");

			DatacenterBroker broker = Evaluator.createBroker();
			int brokerId = broker.getId();

			vmlist = PersonalScenario.createVms(brokerId, Params.numVms());
			cloudletList = PersonalScenario.createCloudlets(brokerId, Params.numCloudlets(), Params.S);

			broker.submitVmList(vmlist);
			broker.submitCloudletList(cloudletList);

			CloudSim.startSimulation();
			List<Cloudlet> newList = broker.getCloudletReceivedList();
			CloudSim.stopSimulation();

			Output.printCloudletList(newList);

			Log.printLine("Part1 (personal) finished!");
		} catch (Exception e) {
			e.printStackTrace();
			Log.printLine("The simulation has been terminated due to an unexpected error");
		}
	}

	private static List<Vm> createVM(int userId, int vms, boolean spaceShared) {

		//Creates a container to store VMs. This list is passed to the broker later
		LinkedList<Vm> list = new LinkedList<Vm>();

		//VM Parameters
		long size = 1000; //image size (MB)
		int ram = 512; //vm memory (MB)
		int mips = 1000;
		long bw = 1000;
		int pesNumber = 1; //number of cpus
		String vmm = "Xen"; //VMM name

		//create VMs
		Vm[] vm = new Vm[vms];

		for (int i = 0; i < vms; i++) {
			//the CloudletScheduler (per VM) is selected by the mode:
			vm[i] = spaceShared
					? new Vm(i, userId, mips, pesNumber, ram, bw, size, vmm, new CloudletSchedulerSpaceShared())
					: new Vm(i, userId, mips, pesNumber, ram, bw, size, vmm, new CloudletSchedulerTimeShared());

			list.add(vm[i]);
		}

		return list;
	}

	private static List<Cloudlet> createCloudlet(int userId, int cloudlets) {
		// Creates a container to store Cloudlets
		LinkedList<Cloudlet> list = new LinkedList<Cloudlet>();

		//cloudlet parameters
		long length = 4000;
		long fileSize = 300;
		long outputSize = 300;
		int pesNumber = 1;
		UtilizationModel utilizationModel = new UtilizationModelFull();

		Cloudlet[] cloudlet = new Cloudlet[cloudlets];

		for (int i = 0; i < cloudlets; i++) {
			cloudlet[i] = new Cloudlet(i, length, pesNumber, fileSize, outputSize,
					utilizationModel, utilizationModel, utilizationModel);
			// setting the owner of these Cloudlets
			cloudlet[i].setUserId(userId);
			list.add(cloudlet[i]);
		}

		return list;
	}

	/**
	 * The simple datacenter of Part 1: 2 Hosts (one quad-core, one dual-core).
	 * The VmScheduler (per Host) is selected by the mode.
	 */
	private static Datacenter createSimpleDatacenter(String name, boolean spaceShared) {

		List<Host> hostList = new ArrayList<Host>();

		List<Pe> peList1 = new ArrayList<Pe>();
		int mips = 1000;

		peList1.add(new Pe(0, new PeProvisionerSimple(mips)));
		peList1.add(new Pe(1, new PeProvisionerSimple(mips)));
		peList1.add(new Pe(2, new PeProvisionerSimple(mips)));
		peList1.add(new Pe(3, new PeProvisionerSimple(mips)));

		//Another list, for a dual-core machine
		List<Pe> peList2 = new ArrayList<Pe>();

		peList2.add(new Pe(0, new PeProvisionerSimple(mips)));
		peList2.add(new Pe(1, new PeProvisionerSimple(mips)));

		int hostId = 0;
		int ram = 2048; //host memory (MB)
		long storage = 1000000; //host storage
		int bw = 10000;

		//the VmScheduler (per Host) is selected by the mode:
		hostList.add(
				new Host(
						hostId,
						new RamProvisionerSimple(ram),
						new BwProvisionerSimple(bw),
						storage,
						peList1,
						spaceShared ? new VmSchedulerSpaceShared(peList1) : new VmSchedulerTimeShared(peList1)
				)
		); // This is our first machine

		hostId++;

		hostList.add(
				new Host(
						hostId,
						new RamProvisionerSimple(ram),
						new BwProvisionerSimple(bw),
						storage,
						peList2,
						spaceShared ? new VmSchedulerSpaceShared(peList2) : new VmSchedulerTimeShared(peList2)
				)
		); // Second machine

		String arch = "x86";
		String os = "Linux";
		String vmm = "Xen";
		double time_zone = 10.0;
		double cost = 3.0;
		double costPerMem = 0.05;
		double costPerStorage = 0.1;
		double costPerBw = 0.1;
		LinkedList<Storage> storageList = new LinkedList<Storage>();

		DatacenterCharacteristics characteristics = new DatacenterCharacteristics(
				arch, os, vmm, hostList, time_zone, cost, costPerMem, costPerStorage, costPerBw);

		Datacenter datacenter = null;
		try {
			datacenter = new Datacenter(name, characteristics,
					new VmAllocationPolicySimple(hostList), storageList, 0);
		} catch (Exception e) {
			e.printStackTrace();
		}

		return datacenter;
	}

	private static DatacenterBroker createBroker() {
		return Evaluator.createBroker();
	}
}
