# Exe2Cloud — CloudSim Assignment (Exercise 2: VM Placement)

All scenario sizes are derived from S :  last 4 digits of my student ID automatically
(`Hosts = 10+(S%6)*2`, `VMs = Hosts*(2+(S%3))`, `Cloudlets = VMs*(5+(S%4))`,
`Seed = S`). With `S=8047`: 12 hosts, 36 VMs, 288 cloudlets, seeds 8047–8051.

**Power model given in the problem statement** (heterogeneous hosts):

- 8-core / 32 GB hosts: P_idle = 200 W, P_max = 400 W
- 16-core / 64 GB hosts: P_idle = 300 W, P_max = 800 W
- Linear model: P = P_idle + (P_max − P_idle)·U

**Other assumptions**:
- VM types: small = 1 PE/1024 MB, medium = 2 PEs/2048 MB, large = 4 PEs/4096 MB, all 1000 MIPS/PE
- Cloudlet length: uniform random in [1000, 21000] MI with `new Random(seed)`
- Hosts: half 8-core/32GB, half 16-core/64GB, **alternating** in the host list (2-PE @2000 MIPS each)
- Utilization U for energy is the constant allocated share of the host CPU during the makespan

## Requirements

- Java 17+ (JDK). Linux/macOS use `bash` + `run.sh`; Windows use `cmd`/PowerShell + `run.bat`.
  Maven is optional (a `pom.xml` is included for IDE users); the scripts do everything without it.
- Python 3 + `matplotlib` for the charts (`pip install matplotlib`).

## How to run each part

**Windows:** use `run.bat` instead of `./run.sh` (same arguments), and capture logs
from **PowerShell** with `Tee-Object` instead of `tee`, e.g.
`.\run.bat Part1 time | Tee-Object logs\part1_time.log`. Keep the project in a
folder path without spaces.

```bash
chmod +x run.sh        # once, Linux/macOS only

# Original example (the ready project, unchanged) — good warm-up / screenshot
./run.sh Exe2

# Part 1 (20 marks): 2 Host / 4 VM / 8 Cloudlet, TimeShared  →  logs/part1_time.log
./run.sh Part1 time
# Part 1: same scenario, VmScheduler + CloudletScheduler switched to SpaceShared
./run.sh Part1 space
# Part 1: the personalized datacenter (your S parameters)
./run.sh Part1 personal

# Part 2 (25 marks): FirstFit / BestFit / WorstFit demo, shows every
# "VM #x has been allocated to host #y" decision + final VM→Host table
./run.sh Part2

# Part 3 (25 marks): all policies x 5 seeds (S..S+4) → results/part3_results.csv,
# results/part3_summary.csv, then the 2 charts:
./run.sh Part3
python3 scripts/make_charts.py     # → results/chart_energy.png, results/chart_load.png

# Part 4 (20 marks): the extra run for the "double the VMs" analytical question
# → results/part4_results.csv (x1 = normal, x2 = doubled)
./run.sh Part4
```

Part 4's analytical questions (energy/response-time trade-off, bin packing,
CloudSim limitations, VM vs containers) are answered in the report from the
numbers these runs produce — no extra code is needed.

Alternative with Maven (loads the same code, for IntelliJ/Eclipse users):

```bash
mvn compile exec:java -Dexec.mainClass=org.cloudbus.cloudsim.examples.Part3
```

## Project structure

```
Exe2Cloud/
├── run.sh                          # compile + run any part (Linux/macOS, no Maven needed)
├── run.bat                         # compile + run any part (Windows, no Maven needed)
├── pom.xml                         # same project for Maven/IDE users
├── lib/                            # cloudsim-3.0.3.jar, commons-math3-3.5.jar
├── src/main/java/org/cloudbus/cloudsim/examples/
│   ├── Exe2.java                   # ORIGINAL example, untouched (the "ready project")
│   ├── Params.java                 # ★ SET YOUR STUDENT-ID DIGITS HERE (S)
│   ├── PersonalScenario.java       # builds hosts/VMs/cloudlets from Params
│   ├── Metrics.java                # active hosts, CPU/RAM util, makespan, resp. time, energy
│   ├── VmAllocationPolicyBase.java # shared bookkeeping for the policies (extends VmAllocationPolicy)
│   ├── FirstFit.java               # Part 2, policy 1
│   ├── BestFit.java                # Part 2, policy 2
│   ├── WorstFit.java               # Part 2, policy 3
│   ├── DefaultFit.java             # baseline mimicking VmAllocationPolicySimple
│   ├── Part1.java                  # Part 1  (arg: time | space | personal)
│   ├── Part2.java                  # Part 2  (policy demo)
│   ├── Part3.java                  # Part 3  (evaluation, CSV)
│   ├── Part4.java                  # Part 4  (doubled VMs run)
│   └── Output.java                 # console formatting helpers
├── scripts/make_charts.py          # the 2 charts for Part 3
├── logs/                           # run logs (create with tee, see CHECKLIST.md)
└── results/                        # CSVs and chart PNGs
```

## Notes / simplifications to mention in the report

- Response time = cloudlet finish time − submission time (submission is at t=0).
- Makespan is identical across policies in this workload because each VM's total
  assigned work is the same regardless of where the VM is placed — placement
  affects energy/utilization, not per-VM speed (no over-subscription occurs).
- Metrics are read from persistent allocation records because CloudSim destroys
  all VMs at simulation shutdown.
