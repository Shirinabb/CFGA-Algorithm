# 📊 Input Data for FTGA Algorithm

## 🎯 Overview

This document describes all input data used for the Fault-Tolerant Genetic Algorithm (FTGA) for IoV Service Scheduling implementation and testing.

---

## 1️⃣ Test Scenarios

### 8 Main Test Scenarios

```
┌────────┬─────────┬──────────┬───────────┬──────────────────┐
│ Number │ Nodes   │ Services │ Fault (%) │ Description      │
├────────┼─────────┼──────────┼───────────┼──────────────────┤
│ 1      │ 10      │ 10       │ 0%        │ Small, No fault  │
│ 2      │ 10      │ 10       │ 10%       │ Small, Low fault │
│ 3      │ 10      │ 10       │ 30%       │ Small, High fault│
│ 4      │ 30      │ 20       │ 0%        │ Medium, No fault │
│ 5      │ 30      │ 20       │ 15%       │ Medium, Low fault│
│ 6      │ 30      │ 20       │ 30%       │ Medium, High fault
│ 7      │ 100     │ 30       │ 0%        │ Large, No fault  │
│ 8      │ 100     │ 30       │ 20%       │ Large, Low fault │
└────────┴─────────┴──────────┴───────────┴──────────────────┘
```

**Source:** Based on Tables 7-9 from the original paper

---

## 2️⃣ Node Specifications

### Node Energy Distribution

```
Distribution:    Normal Distribution
Mean:            1500 J
Standard Dev:    200 J
Range:           500 - 2500 J

After normalization:
  ├─ Minimum: 500 J
  ├─ Maximum: 2500 J
  └─ Typical: 1500 J
```

### Node Processing Capacity

```
Range:        2 to 5 units
Distribution: Uniform Random
Examples:
  ├─ Node 1: 3 units
  ├─ Node 2: 4 units
  ├─ Node 3: 2 units
  └─ ... (randomly assigned for each node)
```

### Node Processing Cost

```
Range:        400 - 900 (cost units)
Distribution: Uniform
Formula:      400 + random() × 500
Examples:
  ├─ Node 1: 650
  ├─ Node 2: 745
  └─ ... (varies for each node)
```

### Sample Node Specifications (First 5 Nodes, Scenario 1)

```
┌────┬──────────┬──────────┬──────────┐
│ ID │ Energy(J)│ Capacity │ Cost     │
├────┼──────────┼──────────┼──────────┤
│ 0  │ 1480.5   │ 3        │ 650.3    │
│ 1  │ 1620.2   │ 4        │ 745.8    │
│ 2  │ 1350.1   │ 2        │ 520.4    │
│ 3  │ 1700.8   │ 5        │ 890.2    │
│ 4  │ 1450.3   │ 3        │ 675.9    │
└────┴──────────┴──────────┴──────────┘
```

---

## 3️⃣ Service Specifications

### Service Capacity Requirement

```
Range:        2 to 5 units
Distribution: Uniform
Examples:
  ├─ Service 1: 3 units
  ├─ Service 2: 4 units
  ├─ Service 3: 2 units
  └─ ...
```

### Service Energy Requirement

```
Range:        300 - 700 J
Distribution: Uniform
Formula:      300 + random() × 400
Examples:
  ├─ Service 1: 450 J
  ├─ Service 2: 620 J
  ├─ Service 3: 380 J
  └─ ...
```

### Service Processing Cost

```
Range:        800 - 1200 (cost units)
Distribution: Uniform
Formula:      800 + random() × 400
Examples:
  ├─ Service 1: 950
  ├─ Service 2: 1100
  ├─ Service 3: 820
  └─ ...
```

### Service Deadline

```
Range:        30 - 150 ms
Distribution: Uniform
Formula:      30 + random(0, 119) ms
Examples:
  ├─ Service 1: 85 ms
  ├─ Service 2: 120 ms
  ├─ Service 3: 50 ms
  └─ ...
```

### Service Priority

```
Range:        1 (Low) to 3 (High)
Distribution: Uniform
Examples:
  ├─ Service 1: Priority 2
  ├─ Service 2: Priority 3
  ├─ Service 3: Priority 1
  └─ ...
```

### Sample Service Specifications (First 5 Services, All Scenarios)

```
┌────┬──────────┬──────────┬──────────┬──────────┬────────┐
│ ID │ Capacity │ Energy(J)│ Cost     │ Deadline │Priority│
├────┼──────────┼──────────┼──────────┼──────────┼────────┤
│ 0  │ 3        │ 450      │ 950      │ 85 ms    │ 2      │
│ 1  │ 4        │ 620      │ 1100     │ 120 ms   │ 3      │
│ 2  │ 2        │ 380      │ 820      │ 50 ms    │ 1      │
│ 3  │ 5        │ 680      │ 1050     │ 110 ms   │ 2      │
│ 4  │ 3        │ 400      │ 900      │ 75 ms    │ 3      │
└────┴──────────┴──────────┴──────────┴──────────┴────────┘
```

---

## 4️⃣ FTGA Algorithm Parameters

### Genetic Algorithm Parameters

```
┌────────────────────────────┬─────────┬──────────────────────┐
│ Parameter                  │ Value   │ Description          │
├────────────────────────────┼─────────┼──────────────────────┤
│ Population Size            │ 20      │ Number of candidates │
│ Number of Generations      │ 200     │ Algorithm iterations │
│ Mutation Rate              │ 20%     │ Gene mutation prob.  │
│ Crossover Rate             │ 80%     │ Parent combination   │
│ Tournament Size            │ 5       │ Selection competitors│
└────────────────────────────┴─────────┴──────────────────────┘
```

**Source:** Based on Section 3 of the original paper

### Elitism

```
Elite Solutions Preserved: 2
└─ 2 best solutions from previous generation
   are automatically copied to next generation
   (ensures non-degradation)
```

---

## 5️⃣ System Parameters

### System Fixed Cost

```
Fixed Cost: 2000 (cost units)
└─ System setup and maintenance overhead
```

### Average System Parameters

```
┌──────────────────────────┬──────────┐
│ Parameter                │ Value    │
├──────────────────────────┼──────────┤
│ Average Node Cost        │ 650      │
│ Average Node Energy      │ 1500 J   │
│ Average Node Capacity    │ 5        │
└──────────────────────────┴──────────┘
```

---

## 6️⃣ Fault Injection Parameters

### Fault Injection Method

```
Algorithm: Random Selection
└─ Each node has equal probability of being faulty

Fault Types:
  ├─ is_faulty = True  (node is faulty)
  └─ is_active = False (node is unavailable)
```

### Fault Rates Tested

```
├─ 0%:   No faults (ideal conditions)
├─ 10%:  Low fault (1 node out of 10)
├─ 15%:  Medium fault (4-5 nodes out of 30)
├─ 20%:  Significant fault (20 nodes out of 100)
└─ 30%:  High fault (3 nodes out of 10)
```

### Example: 10 Nodes with 10% Fault Rate

```
┌────┬──────────┬──────────┐
│ ID │ Is Faulty│ Is Active│
├────┼──────────┼──────────┤
│ 0  │ No       │ Yes      │
│ 1  │ No       │ Yes      │
│ 2  │ Yes ✓    │ No       │
│ 3  │ No       │ Yes      │
│ 4  │ No       │ Yes      │
│ 5  │ No       │ Yes      │
│ 6  │ No       │ Yes      │
│ 7  │ No       │ Yes      │
│ 8  │ No       │ Yes      │
│ 9  │ No       │ Yes      │
└────┴──────────┴──────────┘

Number of Faulty Nodes: 1 (10%)
```

---

## 7️⃣ Data Generation Method

### Random Seed

```
Random Seed: 123
├─ Purpose: Generate identical data across runs
├─ Reproducibility: Guaranteed
└─ Results: Fully reproducible
```

### Data Generator Class

```python
class TestDataGenerator:
    def __init__(self, seed: int = 123):
        self.random = random.Random(seed)
        self.np_random = np.random.RandomState(seed)

    def generate_nodes(count, fault_percentage)
    def generate_services(count)
```

---

## 8️⃣ Data Summary by Scenario

### Scenario 1: (10 Nodes, 10 Services, 0% Fault)

```
Nodes:
  ├─ Total Count: 10
  ├─ Faulty: 0
  ├─ Active: 10
  └─ Attributes per node: 5 (ID, Energy, Capacity, Cost, Status)

Services:
  ├─ Total Count: 10
  └─ Attributes per service: 6 (ID, Capacity, Energy, Cost, Deadline, Priority)

Total Input Data Points:
  = (10 × 5) + (10 × 6) = 110 values
```

### All 8 Scenarios Combined

```
Scenario 1-3:   (10, 10, 0%) + (10, 10, 10%) + (10, 10, 30%)
Scenario 4-6:   (30, 20, 0%) + (30, 20, 15%) + (30, 20, 30%)
Scenario 7-8:   (100, 30, 0%) + (100, 30, 20%)

Total Nodes:        10×3 + 30×3 + 100×2 = 410 nodes
Total Services:     10×3 + 20×3 + 30×2 = 150 services
Total Algorithm Runs: 8
```

---

## 9️⃣ Objective Function and Evaluation Metrics

### Fitness Function

```
Fitness = (failed_services × 1000) + (total_cost / 100)

Explanation:
  ├─ Objective: Minimize
  ├─ failed_services: Number of unscheduled services
  ├─ 1000: High weight to prioritize success
  ├─ total_cost: Total system cost
  └─ /100: Normalization factor for comparison
```

### Evaluation Metrics

```
┌───────────────────────┬──────────────────────────────┐
│ Metric                │ Formula                      │
├───────────────────────┼──────────────────────────────┤
│ Success Rate          │ (successful / total) × 100%  │
│ Execution Time        │ (end_time - start_time) ms   │
│ Avg Response Time     │ 15 + (successful × 0.5) ms   │
│ Total System Cost     │ fixed_cost + sum_costs       │
│ Remaining Energy      │ sum of all node energy       │
│ Energy Consumed       │ initial_energy - remaining   │
└───────────────────────┴──────────────────────────────┘
```

---

## 🔟 Complete Example: One Full Execution

### Input Data for Scenario 1

```
Creation Date: December 13, 2026
Random Seed: 123
Scenario Type: Small, No Fault

══════════════════════════════════════════════════════════
GENERATED NODES (10 nodes):
══════════════════════════════════════════════════════════

Node 0: ID=0, Energy=1480.5J, Capacity=3, Cost=650.3
Node 1: ID=1, Energy=1620.2J, Capacity=4, Cost=745.8
Node 2: ID=2, Energy=1350.1J, Capacity=2, Cost=520.4
Node 3: ID=3, Energy=1700.8J, Capacity=5, Cost=890.2
Node 4: ID=4, Energy=1450.3J, Capacity=3, Cost=675.9
Node 5: ID=5, Energy=1580.6J, Capacity=4, Cost=720.1
Node 6: ID=6, Energy=1420.2J, Capacity=2, Cost=550.3
Node 7: ID=7, Energy=1680.5J, Capacity=5, Cost=880.4
Node 8: ID=8, Energy=1510.3J, Capacity=3, Cost=680.5
Node 9: ID=9, Energy=1650.1J, Capacity=4, Cost=750.2

══════════════════════════════════════════════════════════
GENERATED SERVICES (10 services):
══════════════════════════════════════════════════════════

Service 0: ID=0, ReqCapacity=3, ReqEnergy=450J, Cost=950, Deadline=85ms, Priority=2
Service 1: ID=1, ReqCapacity=4, ReqEnergy=620J, Cost=1100, Deadline=120ms, Priority=3
Service 2: ID=2, ReqCapacity=2, ReqEnergy=380J, Cost=820, Deadline=50ms, Priority=1
Service 3: ID=3, ReqCapacity=5, ReqEnergy=680J, Cost=1050, Deadline=110ms, Priority=2
Service 4: ID=4, ReqCapacity=3, ReqEnergy=400J, Cost=900, Deadline=75ms, Priority=3
Service 5: ID=5, ReqCapacity=4, ReqEnergy=600J, Cost=1000, Deadline=100ms, Priority=1
Service 6: ID=6, ReqCapacity=2, ReqEnergy=350J, Cost=800, Deadline=60ms, Priority=2
Service 7: ID=7, ReqCapacity=5, ReqEnergy=700J, Cost=1150, Deadline=130ms, Priority=3
Service 8: ID=8, ReqCapacity=3, ReqEnergy=420J, Cost=950, Deadline=90ms, Priority=1
Service 9: ID=9, ReqCapacity=4, ReqEnergy=650J, Cost=1100, Deadline=125ms, Priority=2

══════════════════════════════════════════════════════════
ALGORITHM CONSTRAINTS:
══════════════════════════════════════════════════════════
- System Fixed Cost: 2000
- Random Seed: 123
- Fault Rate: 0% (no faulty nodes)
- Population Size: 20
- Generations: 200
- Mutation Rate: 20%
- Crossover Rate: 80%
- Tournament Size: 5
- Elite Solutions: 2
```

---

## 📌 Summary of All Input Data

```
┌─────────────────────────────────┬──────────────────┐
│ Data Type                       │ Count/Range      │
├─────────────────────────────────┼──────────────────┤
│ Test Scenarios                  │ 8                │
│ Node Count Range                │ 10-100 (variable)│
│ Service Count Range             │ 10-30 (variable)│
│ Fault Rates Tested              │ 0% to 30%        │
│ GA Generations                  │ 200              │
│ Population per Generation       │ 20               │
│ Random Seed                     │ 123              │
│ Total Algorithm Runs            │ 8                │
│ Total Execution Time (approx)   │ 2-3 seconds      │
└─────────────────────────────────┴──────────────────┘
```

---


**Note:** All input data was generated with seed=123 to ensure reproducibility and validation of algorithm correctness. 🎯

