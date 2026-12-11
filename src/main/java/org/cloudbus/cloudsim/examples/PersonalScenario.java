package org.cloudbus.cloudsim.examples;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

import org.cloudbus.cloudsim.Datacenter;
import org.cloudbus.cloudsim.DatacenterCharacteristics;
import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Pe;
import org.cloudbus.cloudsim.Storage;
import org.cloudbus.cloudsim.UtilizationModel;
import org.cloudbus.cloudsim.UtilizationModelFull;
import org.cloudbus.cloudsim.Vm;
import org.cloudbus.cloudsim.VmAllocationPolicy;
import org.cloudbus.cloudsim.VmAllocationPolicySimple;
import org.cloudbus.cloudsim.VmSchedulerTimeShared;
import org.cloudbus.cloudsim.CloudletSchedulerTimeShared;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.provisioners.BwProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.PeProvisionerSimple;
import org.cloudbus.cloudsim.provisioners.RamProvisionerSimple;

/**
 * Builds the personalized datacenter (hosts / VMs / cloudlets) defined by {@link Params}.
 * Used by Part1 (personal scenario), Part2, Part3 and Part4.
 */
public final class PersonalScenario {

	private PersonalScenario() {
	}

	/**
	 * Heterogeneous host list: exactly half of the hosts are 8-core / 32 GB
	 * and half are 16-core / 64 GB. The two types ALTERNATE in the list
	 * (even ids = 8-core, odd ids = 16-core), so the placement policies make
	 * visibly different choices (time-shared VM scheduler on every host).
	 */
	public static List<Host> createHosts() {
		List<Host> hostList = new ArrayList<Host>();
		for (int h = 0; h < Params.numHosts(); h++) {
			boolean small = h % 2 == 0; // alternating 8-core / 16-core hosts
			int cores = small ? Params.CORES_SMALL_HOST : Params.CORES_LARGE_HOST;
			int ram = small ? Params.RAM_SMALL_HOST : Params.RAM_LARGE_HOST;

			List<Pe> peList = new ArrayList<Pe>();
			for (int p = 0; p < cores; p++) {
				peList.add(new Pe(p, new PeProvisionerSimple(Params.HOST_PE_MIPS)));
			}

			hostList.add(new Host(
					h,
					new RamProvisionerSimple(ram),
					new BwProvisionerSimple(Params.HOST_BW),
					Params.HOST_STORAGE,
					peList,
					new VmSchedulerTimeShared(peList)));
		}
		return hostList;
	}

	/**
	 * Personal datacenter using the given VM placement policy.
	 * IMPORTANT: the policy must be built on the SAME host list that the
	 * datacenter is built on (pass them together, see Evaluator).
	 */
	public static Datacenter createDatacenter(String name, VmAllocationPolicy policy, List<Host> hostList) {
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
			datacenter = new Datacenter(name, characteristics, policy, storageList, 0);
		} catch (Exception e) {
			e.printStackTrace();
		}
		return datacenter;
	}

	/** Personal datacenter with the default CloudSim placement policy (VmAllocationPolicySimple). */
	public static Datacenter createDatacenter(String name) {
		List<Host> hostList = createHosts();
		return createDatacenter(name, new VmAllocationPolicySimple(hostList), hostList);
	}

	/**
	 * VMs of three types (small / medium / large), assigned round-robin:
	 * i%3==0 small (1 PE), i%3==1 medium (2 PEs), i%3==2 large (4 PEs).
	 */
	public static List<Vm> createVms(int userId, int vms) {
		LinkedList<Vm> list = new LinkedList<Vm>();
		for (int i = 0; i < vms; i++) {
			int type = i % 3;
			list.add(new Vm(
					i,
					userId,
					Params.VM_MIPS,
					Params.VM_PES[type],
					Params.VM_RAM[type],
					Params.VM_BW,
					Params.VM_IMAGE_SIZE,
					Params.VMM,
					new CloudletSchedulerTimeShared()));
		}
		return list;
	}

	/**
	 * Cloudlets with random lengths (uniform distribution in
	 * [CLOUDLET_MIN_LENGTH, CLOUDLET_MAX_LENGTH]) driven by the given seed,
	 * so every policy evaluated with the same seed gets the same workload.
	 */
	public static List<org.cloudbus.cloudsim.Cloudlet> createCloudlets(int userId, int cloudlets, int seed) {
		LinkedList<org.cloudbus.cloudsim.Cloudlet> list = new LinkedList<org.cloudbus.cloudsim.Cloudlet>();
		Random random = new Random(seed);
		UtilizationModel utilizationModel = new UtilizationModelFull();

		for (int i = 0; i < cloudlets; i++) {
			long length = Params.CLOUDLET_MIN_LENGTH
					+ (long) (random.nextDouble()
							* (Params.CLOUDLET_MAX_LENGTH - Params.CLOUDLET_MIN_LENGTH));
			org.cloudbus.cloudsim.Cloudlet cloudlet = new org.cloudbus.cloudsim.Cloudlet(
					i, length, 1, Params.CLOUDLET_FILE_SIZE, Params.CLOUDLET_OUTPUT_SIZE,
					utilizationModel, utilizationModel, utilizationModel);
			cloudlet.setUserId(userId);
			list.add(cloudlet);
		}
		return list;
	}

	/** Initializes CloudSim for one independent simulation run. */
	public static void initCloudSim() {
		int num_user = 1;
		Calendar calendar = Calendar.getInstance();
		boolean trace_flag = false;
		CloudSim.init(num_user, calendar, trace_flag);
	}
}
