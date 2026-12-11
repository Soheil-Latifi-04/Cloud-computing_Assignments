package org.cloudbus.cloudsim.examples;

/**
 * Personalized parameters of the assignment (exe2Cloud.docx, section 3).
 *
 * S = last 4 digits of YOUR student ID.
 *
 * !!! TODO: change S to your own value BEFORE running / submitting !!!
 * Everything else is derived automatically from it:
 *   Hosts      = 10 + (S mod 6) * 2
 *   VMs        = Hosts * (2 + (S mod 3))
 *   Cloudlets  = VMs   * (5 + (S mod 4))
 *   Seed       = S   (plus S+1..S+4 for the 5-seed evaluation)
 */
public final class Params {

	/** TODO: replace with the last 4 digits of your student ID. */
	public static final int S = 8047;

	private Params() {
	}

	// ---- Formulas from the assignment sheet -------------------------------
	public static int numHosts() {
		return 10 + (S % 6) * 2;
	}

	public static int numVms() {
		return numHosts() * (2 + (S % 3));
	}

	public static int numCloudlets() {
		return numVms() * (5 + (S % 4));
	}

	/** The 5 evaluation seeds: the personal seed plus 4 more values. */
	public static int[] seeds() {
		return new int[] { S, S + 1, S + 2, S + 3, S + 4 };
	}

	// ---- Datacenter (heterogeneous hosts: half small, half large) ---------
	public static final int HOST_PE_MIPS = 2000;
	public static final int HOST_BW = 10000;
	public static final long HOST_STORAGE = 1000000;
	/** Half of the hosts: 8 cores / 32 GB. */
	public static final int CORES_SMALL_HOST = 8;
	public static final int RAM_SMALL_HOST = 32768;
	/** Other half: 16 cores / 64 GB. */
	public static final int CORES_LARGE_HOST = 16;
	public static final int RAM_LARGE_HOST = 65536;

	// ---- VMs: three types (small / medium / large) ------------------------
	// NOTE: the assignment sheet says exact VM-type specs are in the provided
	// project file, which was not included in the upload - these values are
	// reasonable assumptions (document them in your report).
	public static final int VM_MIPS = 1000;
	public static final long VM_IMAGE_SIZE = 1000;
	public static final int VM_BW = 1000;
	public static final String VMM = "Xen";
	/** i % 3 == 0 -> small, 1 -> medium, 2 -> large. */
	public static final int[] VM_PES = { 1, 2, 4 };
	public static final int[] VM_RAM = { 1024, 2048, 4096 };

	// ---- Cloudlets: random lengths, uniform distribution, per-seed RNG ----
	public static final long CLOUDLET_MIN_LENGTH = 1000;
	public static final long CLOUDLET_MAX_LENGTH = 21000;
	public static final long CLOUDLET_FILE_SIZE = 300;
	public static final long CLOUDLET_OUTPUT_SIZE = 300;

	// ---- Linear power model (Watts): P = P_IDLE + (P_MAX - P_IDLE) * U ----
	// Values given in the problem statement (heterogeneous hosts):
	// 8-core/32GB: idle 200 W / max 400 W; 16-core/64GB: idle 300 W / max 800 W.
	public static final double P_IDLE_8CORE = 200.0;
	public static final double P_MAX_8CORE = 400.0;
	public static final double P_IDLE_16CORE = 300.0;
	public static final double P_MAX_16CORE = 800.0;
}
