package org.cloudbus.cloudsim.examples;

import java.util.List;

import org.cloudbus.cloudsim.Host;
import org.cloudbus.cloudsim.Vm;

/**
 * Part 2, policy 3: WORST-FIT.
 * Places the VM on the suitable host with the MOST free CPU capacity.
 * Expected strength: keeps plenty of headroom on every host, so later
 * (possibly large) VMs almost always fit; spreads load evenly.
 * Expected weakness: opens/uses many hosts at low utilization -> more
 * active hosts and higher energy consumption.
 */
public class WorstFit extends VmAllocationPolicyBase {

	public WorstFit(List<? extends Host> list) {
		super(list);
	}

	@Override
	protected Host selectHostFor(Vm vm) {
		Host worst = null;
		double mostAvailable = -1;
		for (Host host : getHostList()) {
			if (!host.isSuitableForVm(vm)) {
				continue;
			}
			double available = host.getAvailableMips();
			if (available > mostAvailable) {
				mostAvailable = available;
				worst = host;
			}
		}
		return worst;
	}
}
