package org.cloudbus.cloudsim.examples;

import java.util.List;

import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Vm;

/**
 * Part 2, policy 2: BEST-FIT.
 * Places the VM on the suitable host that leaves the LEAST free CPU
 * capacity after the placement (tightest fit - bin packing style).
 * Expected strength: packs VMs tightly, so few hosts are switched on
 * (good energy behavior).
 * Expected weakness: leaves only small holes everywhere, so larger VMs
 * may not fit later; slower (scans all hosts) and load is very concentrated.
 */
public class BestFit extends VmAllocationPolicyBase {

	public BestFit(List<? extends Host> list) {
		super(list);
	}

	@Override
	protected Host selectHostFor(Vm vm) {
		Host best = null;
		double bestLeftover = Double.MAX_VALUE;
		for (Host host : getHostList()) {
			if (!host.isSuitableForVm(vm)) {
				continue;
			}
			double leftover = host.getAvailableMips() - vm.getCurrentRequestedTotalMips();
			if (leftover >= 0 && leftover < bestLeftover) {
				bestLeftover = leftover;
				best = host;
			}
		}
		return best;
	}
}
