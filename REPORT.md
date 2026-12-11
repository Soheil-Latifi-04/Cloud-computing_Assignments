# Assignment 2 Report — Simulation of Virtualization and Virtual Machine Placement with CloudSim

`Soheil Latifi`
`1401012268047`

**Course:** Fundamentals of Distributed Computing — Virtualization Chapter  
**Personal parameter:** S = 8047  
**Personalized scenario (according to the assignment formulas):** Hosts = 10 + (8047 % 6) × 2 = **12**; VMs = 12 × (2 + 8047 % 3) = **36**; Cloudlets = 36 × (5 + 8047 % 4) = **288**; seeds = **8047 through 8051**.

**Datacenter specifications:** Half of the hosts have 8 cores and 32 GB of RAM, with power consumption ranging from 200 to 400 W. The other half have 16 cores and 64 GB of RAM, with power consumption ranging from 300 to 800 W. The two host types are arranged alternately in the host list. The linear power model is:

`P = P_idle + (P_max − P_idle) × U`

**VM model:** There are three VM types: small (1 core / 1 GB), medium (2 cores / 2 GB), and large (4 cores / 4 GB). Each core provides 1,000 MIPS. Cloudlet lengths are uniformly distributed over the interval [1,000, 21,000] MI, using `new Random(seed)`.

---

## Part 1: Introduction and Basic Modeling

### A. Explanation of the simulation model components

**Datacenter:** The highest-level entity in the simulation. It contains a collection of hosts and provides their architectural specifications (Xen), bandwidth, and storage capacity, together with a `DatacenterCharacteristics` object, in response to VM creation requests. In our simulation, `Datacenter_0` contains 12 heterogeneous hosts. Its allocation policy is set to one of the policies described in Part 2 for each run. Whenever the Broker requests VM creation, the request reaches the Datacenter, and the selected policy decides which host will run the VM.

**Host:** A physical machine containing several PEs (processing elements, or logical cores, each with a specified MIPS capacity), RAM, bandwidth, and a `VmScheduler`. The scheduler determines how the host's physical PEs are shared among the VMs running on it (TimeShared or SpaceShared). Our scenario contains six 8-core/32-GB hosts and six 16-core/64-GB hosts. Each core provides 2,000 MIPS, giving the datacenter a total CPU capacity of 288,000 MIPS and a total RAM capacity of **576 GB**. Each host's power model also depends on its size (200/400 W or 300/800 W).

**VM (Virtual Machine):** A virtual processing unit placed on a host and allocated a share of that host's resources, including the number of PEs, MIPS per PE, RAM, disk image, and bandwidth. Each VM in CloudSim has its own `CloudletScheduler`, which manages the queue and sharing of the cloudlets running inside that VM. We created 36 VMs in three types: small, medium, and large, requiring 1, 2, and 4 cores, respectively.

**Cloudlet:** A unit of user work or a submitted task. It has a length (MI — million instructions), input/output file sizes, and a required number of PEs. A cloudlet is assigned to a VM, and its execution time is determined by its length divided by the effective processing capacity allocated to it. In our scenario, 288 cloudlets are generated using a seed. Because the seed is fixed, each run uses exactly the same tasks; therefore, differences between policy results are caused by VM placement rather than random changes in the workload.

**Broker:** The intermediary between the user and the datacenter. It receives the lists of VMs and cloudlets, obtains the resource list from the Datacenter, submits VM creation requests, assigns cloudlets to VMs, and finally returns the list of completed cloudlets. All metrics in Part 3 (makespan and response time) are calculated from the completed-cloudlet list returned by the Broker.

### B. Simple scenario: 2 Hosts / 4 VMs / 8 Cloudlets — TimeShared vs. SpaceShared

The prepared project scenario (`Exe2.java`), which is the original `CloudSimExample6` with no modifications, was run first (`logs/exe2_original.log`). All 40 cloudlets completed with `SUCCESS`, and the log ended with `CloudSimExample6 finished!`.

The same 2-host / 4-VM / 8-cloudlet scenario was then run with two configurations. The only changes were the types of `VmScheduler` and `CloudletScheduler`. The outputs of both runs are available in `logs/part1_time.log` and `logs/part1_space.log`.

**TimeShared** — two cloudlets execute concurrently on each VM:

| Cloudlet | VM | Execution time | Start time | Finish time |
|---|---|---:|---:|---:|
| 0 and 4 | VM 0 | 8 | 0.1 | 8.1 |
| 1 and 5 | VM 1 | 8 | 0.1 | 8.1 |
| 2 and 6 | VM 2 | 8 | 0.1 | 8.1 |
| 3 and 7 | VM 3 | 8 | 0.1 | 8.1 |

**SpaceShared** — cloudlets execute sequentially in two batches:

| Cloudlet | VM | Execution time | Start time | Finish time |
|---|---|---:|---:|---:|
| 0–3 | VM 0–3 | 4 | 0.1 | 4.1 |
| 4–7 | VM 0–3 | 4 | 4.1 | 8.1 |

**Interpretation:** Each cloudlet has a length of 4,000 MI, and each VM provides 1,000 MIPS. Therefore, a cloudlet running alone takes 4 seconds to complete, as shown in the SpaceShared table. With TimeShared, the two cloudlets on each VM share its processing capacity. Each receives half of the capacity, so both start at 0.1 and finish at 8.1 (8 seconds of wall-clock execution time each). With SpaceShared, each cloudlet gets exclusive use of the core: the first batch finishes at 4.1, and the second batch starts immediately afterward.

The important point is that **the overall completion time is the same in both cases (8.1 seconds)**. The two scheduling policies change how processing capacity is shared, not the total available capacity. However, individual completion times differ: with TimeShared, all tasks finish at 8.1; with SpaceShared, the first batch finishes earlier, while the second batch has to wait.

### C. Personalized datacenter

The datacenter was created using the `PersonalScenario` class and the `Params` parameters (S = 8047): 12 alternating hosts (8 cores/32 GB and 16 cores/64 GB), 36 VMs of three types, and 288 cloudlets generated with seed 8047.

The command `./run.sh Part1 personal` (log: `logs/part1_personal.log`) runs this scenario using the default policy. The log header displays the personalized values together:

```text
=== Part 1: personalized scenario (12 Host, 36 VM, 288 Cloudlet, seed=8047) - default policy ===
```

The following are the first few rows of the output table. All 288 cloudlets completed with `SUCCESS`; the complete table is available in `logs/part1_personal.log`.

```text
Cloudlet ID    STATUS    Data center ID    VM ID        Time    Start Time    Finish Time
    143        SUCCESS        2            35            2.42        0.1            2.52
    266        SUCCESS        2            14            3.28        0.1            3.38
    110        SUCCESS        2             2            3.89        0.1            3.99
```

---

## Part 2: VM Placement Policies

All three policies were implemented as separate classes extending `VmAllocationPolicy`. A shared base class (`VmAllocationPolicyBase`) handles common operations, including VM-to-host mapping, resource release, and placement-record collection. Each policy only defines its host-selection rule in the `selectHostFor(vm)` method:

```text
allocateHostForVm(vm):
    if vm already placed: return true
    host ← selectHostFor(vm)          // policy-specific selection rule
    if host = null: return false
    ok ← host.vmCreate(vm)
    if ok: record vm→host, allocatedMips, allocatedRam, vmCount
    return ok
```

### Policy 1: First-Fit

```text
selectHostFor(vm):
    for host in hostList (in list order):
        if host.isSuitableForVm(vm):     // sufficient CPU and RAM
            return host                  // first suitable host
    return null                          // no suitable host found
```

**Expected strengths and weaknesses (before examining the results):** First-Fit is simple and fast (an O(n) scan with early termination). However, because it always fills hosts from the beginning of the list, the first hosts may become densely packed while the remaining hosts stay unused, resulting in an uneven distribution of load.

### Policy 2: Best-Fit

```text
selectHostFor(vm):
    best ← null;  bestLeftover ← +∞
    for host in hostList:
        if not host.isSuitableForVm(vm): continue
        leftover ← host.availableMips − vm.requestedMips
        if leftover ≥ 0 and leftover < bestLeftover:
            bestLeftover ← leftover;  best ← host   // tightest fit
    return best
```

**Expected strengths and weaknesses:** Best-Fit uses a dense, Bin-Packing-style placement strategy. It aims to leave the least unused capacity on the selected host, which may reduce the number of active hosts and therefore energy consumption. However, it can leave small unusable gaps, potentially preventing larger VMs from fitting later. It also concentrates the workload on fewer machines.

### Policy 3: Worst-Fit

```text
selectHostFor(vm):
    worst ← null;  mostAvailable ← −1
    for host in hostList:
        if not host.isSuitableForVm(vm): continue
        if host.availableMips > mostAvailable:
            mostAvailable ← host.availableMips;  worst ← host   // most available capacity
    return worst
```

**Expected strengths and weaknesses:** Worst-Fit preserves free capacity across hosts and spreads the workload, which can improve load balancing. However, it may keep many hosts active, each consuming at least its idle power. Therefore, higher energy consumption is expected.

In addition to these three policies, a `DefaultFit` baseline was implemented to reproduce the behavior of CloudSim's default `VmAllocationPolicySimple`, which selects the host with the fewest VMs. This provides a baseline for comparison with the three main policies.

### Actual policy demonstration results (log: `logs/part2.log`)

For each policy, the log prints a line of the form `VM #x has been allocated to the host #y` for all 36 VMs. For example, under First-Fit, `VM #0 has been allocated to the host #0`, followed by VMs #1 through #6 also being placed on host #0. At the end of each run, the log prints the final `PLACEMENT` table for that policy, followed by the message `288 cloudlets finished`.

Summary of the placement tables:

| Policy | Hosts used | Number of VMs on each host |
|---|---|---|
| First-Fit | 0, 1, 2, 3 (the first four hosts only) | 8, 10, 8, 10 |
| Best-Fit | 0, 2, 4, 6, 8, 10 (all six 8-core hosts) | 8, 7, 7, 6, 7, 1 |
| Worst-Fit | 1, 3, 5, 7, 9, 11 (all six 16-core hosts) | 7, 5, 6, 7, 7, 4 |

This table makes the behavior of each policy visible. First-Fit fills hosts from the beginning of the list, as expected, using hosts 0 through 3 and leaving the rest unused. Best-Fit places VMs across the six smaller hosts, with only one VM placed on the last used host (host 10). Worst-Fit selects the host with the most available capacity for each VM; in this scenario, those are the larger 16-core hosts.

---

## Part 3: Evaluation and Comparison
### Experimental setup

Each policy was run with five seeds (8047–8051) on the personalized scenario, for a total of 20 runs. Six metrics were collected for each run from the placement records and the Broker's completed-cloudlet list.

Energy is calculated using the linear power model, with power proportional to host size. Each active host consumes `P_idle + (P_max − P_idle) × U` throughout the makespan (8-core hosts: 200–400 W; 16-core hosts: 300–800 W; U is the allocated share of CPU capacity).

### Results — mean ± standard deviation over five seeds

| Policy | Active hosts | CPU utilization (mean ± across-seed SD) | RAM utilization (mean ± across-seed SD) | Makespan (s) | Response time (s) | Energy (kJ) |
|---|---:|---:|---:|---:|---:|---:|
| **First-Fit** | **4.0 ± 0.0** | **0.906 ± 0.000** | 0.453 ± 0.000 | 115.6 ± 9.1 | 38.7 ± 1.8 | **255.8 ± 20.1** |
| **Best-Fit** | 6.0 ± 0.0 | 0.875 ± 0.000 | 0.438 ± 0.000 | 115.6 ± 9.1 | 38.7 ± 1.8 | 260.1 ± 20.4 |
| **Worst-Fit** | 6.0 ± 0.0 | 0.438 ± 0.000 | 0.219 ± 0.000 | 115.6 ± 9.1 | 38.7 ± 1.8 | 359.9 ± 28.3 |
| Default (Simple) | 12.0 ± 0.0 | 0.328 ± 0.000 | 0.164 ± 0.000 | 115.6 ± 9.1 | 38.7 ± 1.8 | 483.4 ± 38.0 |

**Note on utilization standard deviations:** The `± 0.000` values in the CPU and RAM columns represent variation across the five seeds. They do not measure how unevenly utilization is distributed among hosts. The raw results also report within-run, host-to-host standard deviations (`cpuUtilStd` and `ramUtilStd`). Their CPU values are 0.0938 for First-Fit, 0.2795 for Best-Fit, 0.0403 for Worst-Fit, and 0.2148 for Default. The corresponding RAM values are 0.0469, 0.1398, 0.0202, and 0.1074. These values are constant across the five seeds for each policy.

### Energy results by seed (joules)

| Policy | 8047 | 8048 | 8049 | 8050 | 8051 |
|---|---:|---:|---:|---:|---:|
| First-Fit | 224206 | 263863 | 253314 | 258694 | 278959 |
| Best-Fit | 228006 | 268335 | 257607 | 263079 | 283687 |
| Worst-Fit | 315408 | 371197 | 356356 | 363926 | 392433 |
| Default | 423711 | 498656 | 478720 | 488888 | 527185 |

### Charts

![Energy comparison between policies](results/chart_energy.png)

![Load and utilization comparison](results/chart_load.png)

*Raw data: `results/part3_results.csv` and `results/part3_summary.csv`. Charts generated using `python3 scripts/make_charts.py`.*

### Analysis of the results

1. **The energy ranking is consistent with the power model:** First-Fit (255.8 kJ) < Best-Fit (260.1 kJ) < Worst-Fit (359.9 kJ) < Default (483.4 kJ). In this model, every active host consumes at least its idle power (200 or 300 W). Therefore, keeping a host inactive avoids that idle-power cost. First-Fit uses only 4 of the 12 hosts and consequently has the lowest idle-power contribution. Default, which activates all 12 hosts, consumes about **89% more energy** than First-Fit.

2. **Utilization and the number of active hosts are related:** The total workload is fixed (the 36 VMs request a total of 84,000 MIPS), and only its distribution across hosts changes. The same demand results in a CPU utilization of 0.906 when packed onto 4 hosts, compared with 0.328 when distributed across 12 hosts.

3. **Makespan and response time are identical across all policies (115.6 s and 38.7 s, respectively).** This is because each VM receives the same processing capacity regardless of which host it is placed on, and none of the policies causes CPU over-subscription. Therefore, cloudlet execution speed does not change. The variation comes from the randomized cloudlet lengths across seeds (±9.1 s), not from the placement policy. For a given seed, all four policies receive exactly the same workload and produce the same execution times. This consistency supports the correctness of the model.

4. **The differences in host-level utilization are consistent with the Part 2 placement table.** The `PLACEMENT` table in the Part 2 log shows that Best-Fit uses only the six 8-core hosts (even IDs 0–10), while Worst-Fit uses only the six 16-core hosts (odd IDs 1–11). The within-run host-to-host CPU utilization standard deviations in the raw results are σ = 0.0938 for First-Fit, 0.2795 for Best-Fit, 0.0403 for Worst-Fit, and 0.2148 for Default. Thus, Worst-Fit has the most even CPU utilization distribution among the active hosts, while Best-Fit has the least even distribution. Default also has a relatively uneven distribution across differently sized hosts. These are within-run host-to-host standard deviations, not the across-seed standard deviations shown in the summary table. Worst-Fit achieves a more even distribution at the cost of keeping six large hosts active even though they are not fully utilized.

---

## Part 4: Analytical Questions

### 1. Which policy consumed the least energy? Was it also the best in terms of response time? Is there a trade-off between the two metrics?

**First-Fit** consumed the least energy (255.8 kJ, approximately 89% less than Default). This is because it packs VMs onto the smallest number of hosts (4 out of 12), minimizing the total idle-power cost.

However, it was not uniquely the best in terms of response time: all policies had the same response time (38.7 ± 1.8 s). In this model, placement does not change VM processing speed, and as long as CPU over-subscription does not occur, timing metrics are not sensitive to the placement policy.

The energy/performance trade-off appears in a different way here. Dense placement reduces energy consumption but leaves less spare capacity. The raw results show a within-run, host-to-host CPU utilization standard deviation of σ = 0.2795 for Best-Fit, the highest among the four policies. This indicates a less even distribution of utilization across its active hosts; it should not be confused with the across-seed standard deviation of 0.000 in the summary table. If actual VM demand exceeded the reserved capacity, or if neighboring VMs interfered with one another, dense placement could cause slower execution and SLA violations. In other words, the policy with the lowest energy consumption may be more sensitive to workload changes. Worst-Fit takes the opposite approach: it consumes more energy in exchange for spare capacity and a more balanced load.

### 2. Would the ranking change if the number of VMs doubled?

Yes. The additional `Part4` experiment (36 → 72 VMs, with the same 12 hosts and seed = 8047) demonstrates this:

| Policy | x1: active hosts / energy (kJ) | x2: active hosts / energy (kJ) |
|---|---:|---:|
| First-Fit | 4 / 224.2 | 8 / 251.9 |
| Best-Fit | 6 / 228.0 | 9 / 251.9 |
| Worst-Fit | 6 / 315.4 | 12 / 313.4 |
| Default | 12 / 423.7 | 12 / **306.0** |

Two changes occur. First, when the number of VMs doubles, all policies reduce the makespan (approximately 101.3 → 56.9 s) and response time (39.1 → 21.4 s), because each VM receives half as much work.

Second, **Default changes from the worst policy in terms of energy (423.7 kJ) to a better result than Worst-Fit (306.0 vs. 313.4 kJ)**. When demand increases, the hosts activated by Default become more fully utilized, and its CPU utilization rises from 0.328 to 0.646. Since the execution period is shorter, its total energy consumption (power × time) decreases relative to the lower-load case. By contrast, Worst-Fit now requires all 12 hosts, which are still less densely utilized.

The result is that, under heavier load, the simplicity of the default policy becomes less costly and the gap between policies narrows. The packing policies remain the most energy-efficient (First-Fit and Best-Fit at approximately 251.9 kJ, around 18% better than the other two), but their relative advantage is smaller.

### 3. Why is this problem a type of Bin Packing, why is finding an optimal solution difficult, and what kinds of solutions are these policies?

The problem resembles the classic Bin Packing problem: hosts are containers with limited capacities (CPU cores and RAM), while VMs are items with different resource requirements. The goal is to place the items into the fewest or most suitable containers.

The decision version of Bin Packing — “Can these items fit into k bins?” — is NP-complete. No polynomial-time exact algorithm is known for the general problem. As the problem grows (12 hosts × 36 VMs in this experiment, and potentially thousands of hosts and VMs in real systems), the number of possible placements grows rapidly (up to `k^n` assignments). Additional factors, such as heterogeneous host capacities (8-core and 16-core hosts) and simultaneous resource constraints, make the problem more difficult.

First-Fit, Best-Fit, and Worst-Fit are **greedy heuristics**. Each VM is placed once, based only on the current state of the hosts when that VM arrives. The algorithms do not backtrack or consider all future VM requests. They produce a solution in polynomial time, but do not guarantee a globally optimal placement. For example, in the Part 2 demonstration, Best-Fit selected the tightest available fit for each VM but ultimately used six hosts, while First-Fit placed the same 36 VMs on four hosts. This illustrates that a locally optimal decision at each step does not necessarily produce the best overall placement. The order in which VMs arrive also affects the result.

### 4. What does CloudSim not model, and how could those omissions affect the results?

CloudSim is a discrete-event simulation framework that uses an abstract model of a cloud environment. In this experiment, it does not model several real-world factors in detail, including **virtualization and isolation overhead** (hypervisor background processing), **noisy-neighbor effects** (cache, memory, and I/O interference between VMs on the same host), **VM boot time** (VMs start immediately in our model), **hardware failures and real-world performance variability**, detailed network topology, or dynamic power-management mechanisms such as DVFS and sleep states.

These omissions can affect the results in several ways. Real VM boot times (potentially tens of seconds per VM) would penalize policies that activate more hosts and spread VMs across them. This could make the energy and time advantage of packing policies such as First-Fit even larger, while making Default and Worst-Fit less attractive.

Noisy-neighbor effects could have the opposite impact. Dense placement — such as First-Fit's CPU utilization of 0.906 — may reduce per-VM performance in a real system. Therefore, First-Fit's actual response time could be worse than the simulated 38.7 seconds, even though the simulation reports identical response times for all policies.

Hardware failures would also reduce the repeatability of results. In addition, the linear power model with a fixed utilization value may overestimate or underestimate real energy consumption, which changes dynamically with workload fluctuations.

**In summary, these results indicate the relative behavior of the placement policies under the assumptions of this simulation; they should not be treated as absolute predictions for a production environment.**

### 5. Hardware virtualization (VMs) vs. container-based virtualization

In hardware virtualization, a hypervisor virtualizes the underlying hardware, and each VM runs a complete guest operating system with its own kernel. This provides strong isolation, but requires more memory and has higher startup overhead.

In container-based virtualization (Docker/LXC), all containers **share the host operating system's kernel**. Only their user spaces and resource views are isolated using mechanisms such as namespaces and cgroups. As a result, containers can start in milliseconds, have very low overhead, and achieve much higher density. However, their isolation is generally weaker than that of hardware VMs, and all containers depend on the same host kernel.

---

## Appendix: Running the Project and Generating the Results

All results in this report can be reproduced with one command per part, without Maven. Use `run.sh` on Linux/macOS or `run.bat` on Windows:

```bash
./run.sh Exe2            # Prepared project example (unmodified)
./run.sh Part1 time      # Part 1: 2/4/8 scenario with TimeShared
./run.sh Part1 space     # Part 1: same scenario with SpaceShared
./run.sh Part1 personal  # Part 1: personalized datacenter (S=8047)
./run.sh Part2           # Part 2: demonstration of the three policies + placement table
./run.sh Part3           # Part 3: 4 policies × 5 seeds → CSV files
python3 scripts/make_charts.py   # Generate the two Part 3 charts
./run.sh Part4           # Part 4: additional run with twice as many VMs
```

The complete logs are in `logs/`, numerical results are in `results/`, and the chart images are `results/chart_energy.png` and `results/chart_load.png`.
