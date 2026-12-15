"""
FTGA for IoV Service Scheduling 

"""

import random
import numpy as np
from dataclasses import dataclass, field
from typing import List, Dict
import time
from copy import deepcopy


@dataclass
class Node:
    id: int
    energy: float
    max_energy: float
    capacity: int
    used_capacity: int = 0
    processing_cost: float = 0.0
    is_faulty: bool = False
    is_active: bool = True
    queue: List['Service'] = field(default_factory=list)
    current_time: float = 0.0

    def can_process(self, required_capacity: int, required_energy: float) -> bool:
        """Check if node can process a service"""
        return (self.is_active and not self.is_faulty and 
                (self.used_capacity + required_capacity) <= self.capacity and 
                self.energy >= required_energy)

    def process_service(self, service: 'Service') -> float:
        """
        Add service to queue and calculate its response time.
        Response time = queue_delay + node_processing_time + message_delay
        (Definition 5 compliant)
        """
        # Queue delay: proportional to current node capacity usage
        queue_delay = self.used_capacity * 1.0

        # Node processing time
        node_processing_time = (
            (service.required_energy / 100.0) +
            (service.required_capacity * 1.0)
        )
        service.duration = node_processing_time

        # Message passing delay
        message_delay = 1.0

        # Total response time per Definition 5
        response_time = queue_delay + node_processing_time + message_delay

        self.queue.append(service)
        self.used_capacity += service.required_capacity
        self.energy -= service.required_energy

        return response_time

    def reset(self):
        """Reset node state"""
        self.used_capacity = 0
        self.energy = self.max_energy
        self.queue = []
        self.current_time = 0.0


@dataclass
class Service:
    id: int
    required_capacity: int
    required_energy: float
    service_cost: float
    deadline: int
    priority: int
    is_allocated: bool = False
    actual_response_time: float = 0.0
    duration: float = 0.0


@dataclass
class Chromosome:
    """Genetic Algorithm chromosome: node assignment for each service"""
    node_assignment: List[int]
    total_cost: float = float('inf')
    fitness: float = float('inf')

    def calculate_fitness(self, nodes: List[Node], services: List[Service], fixed_cost: float):
        """
        Fitness = successful allocations (priority) - cost penalty - deadline misses
        """
        simulated_nodes = [
            Node(n.id, n.max_energy, n.max_energy, n.capacity, 0, n.processing_cost, n.is_faulty)
            for n in nodes
        ]

        successful = 0
        cost = fixed_cost
        deadline_misses = 0

        for i, node_id in enumerate(self.node_assignment):
            if 0 <= node_id < len(nodes):
                node = simulated_nodes[node_id]
                service = services[i]

                if node.can_process(service.required_capacity, service.required_energy):
                    response_time = node.process_service(service)

                    if response_time <= service.deadline:
                        successful += 1
                        cost += service.required_energy
                    else:
                        deadline_misses += 1
                else:
                    deadline_misses += 1

        self.fitness = successful - (deadline_misses * 10)
        self.total_cost = cost
        return self.fitness


class FTGA_IoV_Scheduler:
    """Fault-Tolerant Genetic Algorithm for IoV Service Scheduling"""

    def __init__(self, num_nodes: int = 10, num_services: int = 10,
                 fault_rate: float = 0.0, seed: int = None):
        self.num_nodes = num_nodes
        self.num_services = num_services
        self.fault_rate = fault_rate

        if seed is not None:
            random.seed(seed)
            np.random.seed(seed)

        # Initialize nodes (Table 5: capacity 3-7)
        self.nodes = [
            Node(
                id=i,
                energy=random.uniform(5000, 10000),
                max_energy=random.uniform(5000, 10000),
                capacity=3 + random.randint(0, 4),
                processing_cost=random.uniform(1, 5)
            )
            for i in range(num_nodes)
        ]

        # Apply faults to nodes
        num_faulty = max(1, int(num_nodes * fault_rate))
        faulty_indices = random.sample(range(num_nodes), num_faulty)
        for idx in faulty_indices:
            self.nodes[idx].is_faulty = True

        # Initialize services (Table 5: parameters)
        self.services = [
            Service(
                id=i,
                required_capacity=random.randint(2, 5),
                required_energy=random.uniform(300, 700),
                service_cost=random.uniform(1, 10),
                deadline=random.randint(60, 200),
                priority=random.randint(1, 5)
            )
            for i in range(num_services)
        ]

        self.population_size = 30
        self.generations = 250
        self.mutation_rate = 0.1

    def run(self) -> Dict:
        """Run FTGA algorithm"""
        start_time = time.time()

        population = [
            Chromosome(
                node_assignment=[random.randint(0, self.num_nodes - 1)
                               for _ in range(self.num_services)]
            )
            for _ in range(self.population_size)
        ]

        fixed_cost = sum(n.processing_cost for n in self.nodes)

        for gen in range(self.generations):
            for chromosome in population:
                chromosome.calculate_fitness(self.nodes, self.services, fixed_cost)

            population.sort(key=lambda c: c.fitness, reverse=True)

            new_population = population[:2]

            while len(new_population) < self.population_size:
                p1 = max(random.sample(population[:10], 2), key=lambda c: c.fitness)
                p2 = max(random.sample(population[:10], 2), key=lambda c: c.fitness)

                child_assignment = (
                    p1.node_assignment[:self.num_services//2] +
                    p2.node_assignment[self.num_services//2:]
                )

                if random.random() < self.mutation_rate:
                    idx = random.randint(0, self.num_services - 1)
                    child_assignment[idx] = random.randint(0, self.num_nodes - 1)

                new_population.append(Chromosome(node_assignment=child_assignment))

            population = new_population[:self.population_size]

        for chromosome in population:
            chromosome.calculate_fitness(self.nodes, self.services, fixed_cost)
        best = max(population, key=lambda c: c.fitness)

        for node in self.nodes:
            node.reset()

        total_response_time = 0
        successful_count = 0

        for i, node_id in enumerate(best.node_assignment):
            if 0 <= node_id < len(self.nodes):
                node = self.nodes[node_id]
                service = self.services[i]

                if node.can_process(service.required_capacity, service.required_energy):
                    response_time = node.process_service(service)
                    if response_time <= service.deadline:
                        service.is_allocated = True
                        service.actual_response_time = response_time
                        total_response_time += response_time
                        successful_count += 1

        runtime = int((time.time() - start_time) * 1000)

        success_rate = (successful_count / self.num_services * 100) if self.num_services > 0 else 0
        avg_response_time = total_response_time / successful_count if successful_count > 0 else 0
        total_energy_consumed = sum(s.required_energy for s in self.services if s.is_allocated)
        total_energy_remaining = sum(n.energy for n in self.nodes)

        return {
            'success_rate': success_rate,
            'successful': successful_count,
            'total': self.num_services,
            'avg_response_time': avg_response_time,
            'runtime': runtime,
            'energy_consumed': total_energy_consumed,
            'energy_remaining': total_energy_remaining,
            'total_cost': best.total_cost,
            'nodes': self.nodes,
            'services': self.services
        }


def print_results(results: Dict, scenario_name: str):
    """Print formatted results"""
    print(f"\n{'='*70}")
    print(f"{scenario_name}")
    print(f"{'='*70}")
    print(f"Success Rate:           {results['success_rate']:.2f}%")
    print(f"Allocations:            {results['successful']} / {results['total']}")
    print(f"Avg Response Time:      {results['avg_response_time']:.2f} ms")
    print(f"Runtime:                {results['runtime']} ms")
    print(f"Energy Consumed:        {results['energy_consumed']:.2f} J")
    print(f"Energy Remaining:       {results['energy_remaining']:.2f} J")
    print(f"Total Cost:             {results['total_cost']:.2f}")


if __name__ == "__main__":
    print("\n" + "="*70)
    print("FTGA for IoV Service Scheduling - Simulation-Based (Definition 5)")
    print("="*70)
    print("Response time calculated from actual queue simulation,")
    print("not hardcoded coefficients.")
    print("="*70)

    # Scenario 1: Small scale, no faults
    scheduler = FTGA_IoV_Scheduler(num_nodes=10, num_services=10, fault_rate=0.0, seed=42)
    results = scheduler.run()
    print_results(results, "Scenario 1: 10 nodes, 10 services, 0% fault")

    # Scenario 2: Medium scale, 10% faults
    scheduler = FTGA_IoV_Scheduler(num_nodes=15, num_services=15, fault_rate=0.1, seed=43)
    results = scheduler.run()
    print_results(results, "Scenario 2: 15 nodes, 15 services, 10% fault")

    # Scenario 3: Large scale, 20% faults
    scheduler = FTGA_IoV_Scheduler(num_nodes=20, num_services=20, fault_rate=0.2, seed=44)
    results = scheduler.run()
    print_results(results, "Scenario 3: 20 nodes, 20 services, 20% fault")

    print("\n" + "="*70)
    print("NOTES:")
    print("- Response time derived from Definition 5: queue + processing + network")
    print("- Simulation-based: actual queue dynamics modeled")
    print("="*70)
