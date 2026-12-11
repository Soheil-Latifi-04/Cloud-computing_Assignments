package org.cloudbus.cloudsim.examples;

import java.util.List;

import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Vm;

/**
 * Baseline: the default CloudSim behavior (VmAllocationPolicySimple).
 * Places the VM on the suitable host with the FEWEST VMs currently placed.
 * Used as a comparison baseline in Part 3 - the three assignment policies
 * (FirstFit / BestFit / WorstFit) are the actual subject of the exercise.
 */
public class DefaultFit extends VmAllocationPolicyBase {

	public DefaultFit(List<? extends Host> list) {
		super(list);
	}

	@Override
	protected Host selectHostFor(Vm vm) {
		Host selected = null;
		int fewestVms = Integer.MAX_VALUE;
		for (Host host : getHostList()) {
			if (!host.isSuitableForVm(vm)) {
				continue;
			}
			int vms = hostVmCount.getOrDefault(host.getId(), 0);
			if (vms < fewestVms) {
				fewestVms = vms;
				selected = host;
			}
		}
		return selected;
	}
}
