package org.cloudbus.cloudsim.examples;

import java.util.List;

import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Vm;

/**
 * Part 2, policy 1: FIRST-FIT.
 * Places the VM on the first host (in list order) that has enough free
 * resources. Expected strength: fast and simple (O(n) scan).
 * Expected weakness: fills early hosts first, leaving them packed while
 * later hosts stay idle -> uneven load / fragmentation over time.
 */
public class FirstFit extends VmAllocationPolicyBase {

	public FirstFit(List<? extends Host> list) {
		super(list);
	}

	@Override
	protected Host selectHostFor(Vm vm) {
		for (Host host : getHostList()) {
			if (host.isSuitableForVm(vm)) {
				return host;
			}
		}
		return null;
	}
}
