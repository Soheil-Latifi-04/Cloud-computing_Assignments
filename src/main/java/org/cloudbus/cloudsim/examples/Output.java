package org.cloudbus.cloudsim.examples;

import java.text.DecimalFormat;
import java.util.List;

import org.cloudbus.cloudsim.Cloudlet;
import org.cloudbus.cloudsim.Log;
import org.cloudbus.cloudsim.Vm;

/**
 * Console output helpers shared by the part classes.
 */
public final class Output {

	private Output() {
	}

	/** Same output format as the original Exe2 example. */
	public static void printCloudletList(List<Cloudlet> list) {
		int size = list.size();
		Cloudlet cloudlet;

		String indent = "    ";
		Log.printLine();
		Log.printLine("========== OUTPUT ==========");
		Log.printLine("Cloudlet ID" + indent + "STATUS" + indent +
				"Data center ID" + indent + "VM ID" + indent + indent + "Time" + indent +
				"Start Time" + indent + "Finish Time");

		DecimalFormat dft = new DecimalFormat("###.##");
		for (int i = 0; i < size; i++) {
			cloudlet = list.get(i);
			Log.print(indent + cloudlet.getCloudletId() + indent + indent);

			if (cloudlet.getCloudletStatus() == Cloudlet.SUCCESS) {
				Log.print("SUCCESS");

				Log.printLine(indent + indent + cloudlet.getResourceId() + indent + indent
						+ indent + cloudlet.getVmId() + indent + indent + indent
						+ dft.format(cloudlet.getActualCPUTime())
						+ indent + indent + dft.format(cloudlet.getExecStartTime())
						+ indent + indent + indent + dft.format(cloudlet.getFinishTime()));
			}
		}
	}

	/** VM -> Host placement table for one finished run (used by Part2). */
	public static void printPlacement(String policyName, VmAllocationPolicyBase policy,
			int brokerId, List<Vm> vms) {
		Log.printLine();
		Log.printLine("========== PLACEMENT (" + policyName + ") ==========");
		Log.printLine("VM ID" + "    " + "VM Type" + "    " + "Host ID" + "    " + "Host Cores");
		for (Vm vm : vms) {
			var host = policy.hostOf(vm.getId(), brokerId);
			if (host != null) {
				Log.printLine(vm.getId() + "    " + vmType(vm.getId())
						+ "    " + host.getId() + "    " + host.getNumberOfPes());
			} else {
				Log.printLine(vm.getId() + "    " + vmType(vm.getId()) + "    FAILED");
			}
		}
	}

	private static String vmType(int vmId) {
		switch (vmId % 3) {
			case 0:
				return "small ";
			case 1:
				return "medium";
			default:
				return "large ";
		}
	}
}
