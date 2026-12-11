package org.cloudbus.cloudsim.examples;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Vm;
import org.cloudbus.cloudsim.VmAllocationPolicy;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.Log;

/**
 * Shared bookkeeping for the placement policies of Part 2 (and the default
 * baseline). Each concrete policy only has to decide WHICH host to pick;
 * this base class handles the VM->host mapping, deallocation and the
 * persistent placement records used for the Part 3 metrics.
 *
 * Why persistent records? At the end of a CloudSim run the broker destroys
 * all VMs (so live host state is wiped before startSimulation() returns).
 * The allocation records below are written at allocation time and never
 * removed, which makes the metrics collection independent of the shutdown
 * order.
 */
public abstract class VmAllocationPolicyBase extends VmAllocationPolicy {

	/** VM uid -> host it was allocated to (never cleared, see class comment). */
	private final Map<String, Host> vmPlacement = new HashMap<String, Host>();

	/** host id -> MIPS allocated to VMs placed on it (persistent). */
	private final Map<Integer, Double> allocatedMips = new HashMap<Integer, Double>();

	/** host id -> RAM allocated to VMs placed on it (persistent, MB). */
	private final Map<Integer, Double> allocatedRam = new HashMap<Integer, Double>();

	/** host id -> number of VMs currently placed on it (for selection heuristics). */
	protected final Map<Integer, Integer> hostVmCount = new HashMap<Integer, Integer>();

	public VmAllocationPolicyBase(List<? extends Host> list) {
		super(list);
	}

	/**
	 * Selection rule of the concrete policy: return the host that should
	 * run this VM, or null if none of the hosts is suitable.
	 */
	protected abstract Host selectHostFor(Vm vm);

	@Override
	public boolean allocateHostForVm(Vm vm) {
		if (vmPlacement.containsKey(vm.getUid())) {
			return true; // this VM was already created
		}
		Host host = selectHostFor(vm);
		return host != null && allocateHostForVm(vm, host);
	}

	@Override
	public boolean allocateHostForVm(Vm vm, Host host) {
		if (host.vmCreate(vm)) { // if vm has been successfully created in the host
			vmPlacement.put(vm.getUid(), host);
			int pes = vm.getNumberOfPes();
			double mips = pes * vm.getMips();
			allocatedMips.put(host.getId(), allocatedMips.getOrDefault(host.getId(), 0.0) + mips);
			allocatedRam.put(host.getId(), allocatedRam.getOrDefault(host.getId(), 0.0) + vm.getRam());
			hostVmCount.put(host.getId(), hostVmCount.getOrDefault(host.getId(), 0) + 1);
			Log.formatLine(
					"%.2f: VM #" + vm.getId() + " has been allocated to the host #" + host.getId(),
					CloudSim.clock());
			return true;
		}
		return false;
	}

	@Override
	public void deallocateHostForVm(Vm vm) {
		Host host = vmPlacement.get(vm.getUid());
		if (host != null) {
			host.vmDestroy(vm); // frees the live resources; the placement record stays
		}
	}

	@Override
	public Host getHost(Vm vm) {
		return vmPlacement.get(vm.getUid());
	}

	@Override
	public Host getHost(int vmId, int userId) {
		return vmPlacement.get(Vm.getUid(userId, vmId));
	}

	@Override
	public List<Map<String, Object>> optimizeAllocation(List<? extends Vm> vmList) {
		return null; // no dynamic optimization in this assignment
	}

	/** Host that runs the VM with the given id, null if it could not be placed. */
	public Host hostOf(int vmId, int userId) {
		return getHost(vmId, userId);
	}

	/** host id -> total MIPS allocated to VMs on that host (persistent records). */
	public Map<Integer, Double> getAllocatedMips() {
		return allocatedMips;
	}

	/** host id -> total RAM allocated to VMs on that host, in MB (persistent records). */
	public Map<Integer, Double> getAllocatedRam() {
		return allocatedRam;
	}
}
