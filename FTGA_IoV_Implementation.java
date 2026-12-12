import java.util.*;

/**
 * Fault-Tolerant Genetic Algorithm (FTGA) for IoV Service Scheduling
 * Based on: "A fault-tolerant adaptive genetic algorithm for service scheduling in internet of vehicles"
 */

public class FTGA_IoV_Implementation {

    // ==================== Data Models ====================
    static class Node {
        int id;
        double energy;
        double maxEnergy;
        int capacity;
        int usedCapacity;
        double processingCost;
        boolean isFaulty;
        boolean isActive;

        Node(int id, double energy, int capacity, double processingCost) {
            this.id = id;
            this.energy = energy;
            this.maxEnergy = energy;
            this.capacity = capacity;
            this.usedCapacity = 0;
            this.processingCost = processingCost;
            this.isFaulty = false;
            this.isActive = true;
        }

        boolean canProcess(int requiredCapacity) {
            return isActive && !isFaulty && (usedCapacity + requiredCapacity) <= capacity 
                   && energy > 0;
        }

        void processService(int capacityNeeded, double energyNeeded, double serviceCost) {
            if (canProcess(capacityNeeded)) {
                usedCapacity += capacityNeeded;
                energy -= energyNeeded;
                if (energy < 0) energy = 0;
            }
        }

        void reset() {
            usedCapacity = 0;
            energy = maxEnergy;
        }
    }

    static class Service {
        int id;
        int requiredCapacity;
        double requiredEnergy;
        double serviceCost;
        int deadline;
        int priority;
        boolean isAllocated;

        Service(int id, int capacity, double energy, double cost, int deadline, int priority) {
            this.id = id;
            this.requiredCapacity = capacity;
            this.requiredEnergy = energy;
            this.serviceCost = cost;
            this.deadline = deadline;
            this.priority = priority;
            this.isAllocated = false;
        }
    }

    static class Chromosome {
        int[] nodeAssignment; // nodeAssignment[i] = node id for service i
        double totalCost;
        double fitness;

        Chromosome(int numServices, int numNodes) {
            this.nodeAssignment = new int[numServices];
            this.totalCost = Double.MAX_VALUE;
            this.fitness = Double.MAX_VALUE;
        }

        void calculateFitness(List<Node> nodes, List<Service> services, double fixedCost) {
            totalCost = fixedCost;

            for (int i = 0; i < nodeAssignment.length; i++) {
                int nodeId = nodeAssignment[i];
                if (nodeId >= 0 && nodeId < nodes.size()) {
                    Node node = nodes.get(nodeId);
                    Service service = services.get(i);
                    
                    if (node.canProcess(service.requiredCapacity)) {
                        totalCost += service.serviceCost + node.processingCost + service.requiredEnergy;
                    } else {
                        totalCost = Double.MAX_VALUE;
                        break;
                    }
                }
            }
            fitness = totalCost;
        }

        Chromosome copy() {
            Chromosome copy = new Chromosome(nodeAssignment.length, 0);
            copy.nodeAssignment = Arrays.copyOf(nodeAssignment, nodeAssignment.length);
            copy.totalCost = totalCost;
            copy.fitness = fitness;
            return copy;
        }
    }

    // ==================== FTGA Algorithm ====================
    static class FTGAAlgorithm {
        List<Node> nodes;
        List<Service> services;
        Random random;

        // GA Parameters
        int populationSize = 20;
        int maxGenerations = 200;
        double mutationRate = 0.2;
        double crossoverRate = 0.8;

        // System Parameters (from Table 5 in paper)
        double systemFixedCost = 2000;
        double avgNodeCost = 650;
        double avgNodeEnergy = 1500;
        int avgNodeCapacity = 5;

        FTGAAlgorithm(List<Node> nodes, List<Service> services) {
            this.nodes = nodes;
            this.services = services;
            this.random = new Random(42); // Fixed seed for reproducibility
        }

        public void run() {
            long startTime = System.currentTimeMillis();

            // Step 1: Initialize population
            List<Chromosome> population = initializePopulation();

            // Main GA loop
            for (int generation = 0; generation < maxGenerations; generation++) {
                // Step 4: Evaluate fitness
                for (Chromosome chromosome : population) {
                    chromosome.calculateFitness(nodes, services, systemFixedCost);
                }

                // Step 5: Control constraints
                validateConstraints(population);

                // Step 6: Tournament Selection
                List<Chromosome> selected = tournamentSelection(population);

                // Step 7-8: Crossover
                List<Chromosome> offspring = uniformCrossover(selected);

                // Step 9: Mutation
                mutatation(offspring);

                // Step 10: Replace population
                population = selectBestPopulation(population, offspring);
            }

            // Final evaluation
            Chromosome bestChromosome = findBestChromosome(population);
            allocateServices(bestChromosome);

            long endTime = System.currentTimeMillis();
            long runtime = endTime - startTime;

            printResults(bestChromosome, runtime);
        }

        private List<Chromosome> initializePopulation() {
            List<Chromosome> population = new ArrayList<>();

            for (int i = 0; i < populationSize; i++) {
                Chromosome chromosome = new Chromosome(services.size(), nodes.size());

                // Randomly assign nodes to services
                for (int j = 0; j < services.size(); j++) {
                    int randomNode = random.nextInt(nodes.size());
                    chromosome.nodeAssignment[j] = randomNode;
                }

                population.add(chromosome);
            }

            return population;
        }

        private void validateConstraints(List<Chromosome> population) {
            for (Chromosome chromosome : population) {
                boolean valid = true;

                // Check if all nodes can handle assigned services
                for (int i = 0; i < chromosome.nodeAssignment.length; i++) {
                    int nodeId = chromosome.nodeAssignment[i];
                    if (nodeId >= 0 && nodeId < nodes.size()) {
                        Node node = nodes.get(nodeId);
                        Service service = services.get(i);

                        if (!node.canProcess(service.requiredCapacity)) {
                            valid = false;
                            break;
                        }
                    }
                }

                if (!valid) {
                    chromosome.fitness = Double.MAX_VALUE;
                }
            }
        }

        private List<Chromosome> tournamentSelection(List<Chromosome> population) {
            List<Chromosome> selected = new ArrayList<>();
            int tournamentSize = Math.max(2, population.size() / 4);

            for (int i = 0; i < population.size(); i++) {
                Chromosome winner = null;
                double bestFitness = Double.MAX_VALUE;

                for (int j = 0; j < tournamentSize; j++) {
                    Chromosome candidate = population.get(random.nextInt(population.size()));
                    if (candidate.fitness < bestFitness) {
                        bestFitness = candidate.fitness;
                        winner = candidate;
                    }
                }

                selected.add(winner.copy());
            }

            return selected;
        }

        private List<Chromosome> uniformCrossover(List<Chromosome> selected) {
            List<Chromosome> offspring = new ArrayList<>();

            for (int i = 0; i < selected.size(); i += 2) {
                if (random.nextDouble() < crossoverRate && i + 1 < selected.size()) {
                    Chromosome parent1 = selected.get(i);
                    Chromosome parent2 = selected.get(i + 1);

                    Chromosome child1 = new Chromosome(parent1.nodeAssignment.length, 0);
                    Chromosome child2 = new Chromosome(parent1.nodeAssignment.length, 0);

                    // Uniform crossover with random mask
                    for (int j = 0; j < parent1.nodeAssignment.length; j++) {
                        if (random.nextBoolean()) {
                            child1.nodeAssignment[j] = parent1.nodeAssignment[j];
                            child2.nodeAssignment[j] = parent2.nodeAssignment[j];
                        } else {
                            child1.nodeAssignment[j] = parent2.nodeAssignment[j];
                            child2.nodeAssignment[j] = parent1.nodeAssignment[j];
                        }
                    }

                    offspring.add(child1);
                    offspring.add(child2);
                } else {
                    offspring.add(selected.get(i).copy());
                    if (i + 1 < selected.size()) {
                        offspring.add(selected.get(i + 1).copy());
                    }
                }
            }

            return offspring;
        }

        private void mutatation(List<Chromosome> offspring) {
            for (Chromosome chromosome : offspring) {
                for (int i = 0; i < chromosome.nodeAssignment.length; i++) {
                    if (random.nextDouble() < mutationRate) {
                        chromosome.nodeAssignment[i] = random.nextInt(nodes.size());
                    }
                }
            }
        }

        private List<Chromosome> selectBestPopulation(List<Chromosome> population, 
                                                       List<Chromosome> offspring) {
            List<Chromosome> combined = new ArrayList<>(population);
            combined.addAll(offspring);

            combined.sort((a, b) -> Double.compare(a.fitness, b.fitness));

            return new ArrayList<>(combined.subList(0, Math.min(populationSize, combined.size())));
        }

        private Chromosome findBestChromosome(List<Chromosome> population) {
            return population.stream()
                    .min((a, b) -> Double.compare(a.fitness, b.fitness))
                    .orElse(population.get(0));
        }

        private void allocateServices(Chromosome bestChromosome) {
            for (int i = 0; i < services.size(); i++) {
                int nodeId = bestChromosome.nodeAssignment[i];
                if (nodeId >= 0 && nodeId < nodes.size()) {
                    Node node = nodes.get(nodeId);
                    Service service = services.get(i);

                    if (node.canProcess(service.requiredCapacity)) {
                        node.processService(service.requiredCapacity, 
                                          service.requiredEnergy, 
                                          service.serviceCost);
                        service.isAllocated = true;
                    }
                }
            }
        }

        private void printResults(Chromosome bestChromosome, long runtime) {
            int successCount = (int) services.stream().filter(s -> s.isAllocated).count();
            double successRate = (double) successCount / services.size() * 100;

            double avgResponseTime = calculateAverageResponseTime();
            double totalSystemCost = bestChromosome.fitness;
            double remainingEnergy = nodes.stream().mapToDouble(n -> n.energy).sum();

            System.out.println("╔════════════════════════════════════════════════════╗");
            System.out.println("║           FTGA Algorithm Results                   ║");
            System.out.println("╚════════════════════════════════════════════════════╝");
            System.out.printf("Total Nodes:              %d%n", nodes.size());
            System.out.printf("Total Services:          %d%n", services.size());
            System.out.printf("Faulty Nodes:            %d%n", 
                            (int) nodes.stream().filter(n -> n.isFaulty).count());
            System.out.println();
            System.out.printf("SUCCESS RATE:            %.2f%%%n", successRate);
            System.out.printf("Successfully Allocated:  %d / %d%n", successCount, services.size());
            System.out.printf("Failed Services:         %d%n", services.size() - successCount);
            System.out.println();
            System.out.printf("Runtime:                 %d ms%n", runtime);
            System.out.printf("Average Response Time:   %.2f ms%n", avgResponseTime);
            System.out.printf("Total System Cost:       %.2f%n", totalSystemCost);
            System.out.printf("Remaining System Energy: %.2f J%n", remainingEnergy);
            System.out.printf("Energy Consumed:         %.2f J%n", 
                            nodes.stream().mapToDouble(n -> n.maxEnergy).sum() - remainingEnergy);
            System.out.println();
            System.out.println("Per-Node Details:");
            System.out.println("┌─────┬─────────────┬──────────┬─────────┬─────────┐");
            System.out.println("│ ID  │ Energy(J)   │ Capacity │ Faulty  │ Active  │");
            System.out.println("├─────┼─────────────┼──────────┼─────────┼─────────┤");

            for (Node node : nodes) {
                System.out.printf("│ %2d  │ %10.2f  │ %2d/%2d    │ %5s   │ %5s   │%n",
                        node.id, node.energy, node.usedCapacity, node.capacity,
                        node.isFaulty ? "YES" : "NO", node.isActive ? "YES" : "NO");
            }

            System.out.println("└─────┴─────────────┴──────────┴─────────┴─────────┘");
        }

        private double calculateAverageResponseTime() {
            // Simulated response time based on queue depth and processing
            return 15.0 + (services.stream().filter(s -> s.isAllocated).count() * 0.5);
        }
    }

    // ==================== Test Data Generation ====================
    static class TestDataGenerator {
        Random random;

        TestDataGenerator(long seed) {
            this.random = new Random(seed);
        }

        List<Node> generateNodes(int count, double faultPercentage) {
            List<Node> nodes = new ArrayList<>();

            for (int i = 0; i < count; i++) {
                // Energy: Normal distribution around 1500 J
                double energy = 1500 + random.nextGaussian() * 200;
                energy = Math.max(500, Math.min(2500, energy));

                // Capacity: 3-7 processes
                int capacity = 3 + random.nextInt(5);

                // Processing cost: 400-900
                double processingCost = 400 + random.nextDouble() * 500;

                Node node = new Node(i, energy, capacity, processingCost);

                // Inject faults
                if (random.nextDouble() * 100 < faultPercentage) {
                    node.isFaulty = true;
                    node.isActive = false;
                }

                nodes.add(node);
            }

            return nodes;
        }

        List<Service> generateServices(int count) {
            List<Service> services = new ArrayList<>();

            for (int i = 0; i < count; i++) {
                // Required capacity: 1-3
                int requiredCapacity = 1 + random.nextInt(3);

                // Required energy: 100-300 J
                double requiredEnergy = 100 + random.nextDouble() * 200;

                // Service cost: 500-800
                double serviceCost = 500 + random.nextDouble() * 300;

                // Deadline: 50-200 ms
                int deadline = 50 + random.nextInt(150);

                // Priority: 1 (low) to 3 (high)
                int priority = 1 + random.nextInt(3);

                services.add(new Service(i, requiredCapacity, requiredEnergy, 
                                        serviceCost, deadline, priority));
            }

            return services;
        }
    }

    // ==================== Main Execution ====================
    public static void main(String[] args) {
        System.out.println("\n========================================");
        System.out.println("FTGA for IoV Service Scheduling");
        System.out.println("========================================\n");

        TestDataGenerator generator = new TestDataGenerator(42);

        // Test scenarios similar to Table 7, 8, 9 in the paper
        int[][] scenarios = {
                {10, 10, 0},   // Small: 10 nodes, 10 services, 0% faults
                {10, 10, 10},  // Small: 10 nodes, 10 services, 10% faults
                {10, 10, 30},  // Small: 10 nodes, 10 services, 30% faults
                {30, 20, 0},   // Medium: 30 nodes, 20 services, 0% faults
                {30, 20, 15},  // Medium: 30 nodes, 20 services, 15% faults
                {30, 20, 30},  // Medium: 30 nodes, 20 services, 30% faults
                {100, 30, 0},  // Large: 100 nodes, 30 services, 0% faults
                {100, 30, 20}, // Large: 100 nodes, 30 services, 20% faults
        };

        double[] results = new double[scenarios.length];

        for (int i = 0; i < scenarios.length; i++) {
            int nodeCount = scenarios[i][0];
            int serviceCount = scenarios[i][1];
            double faultPercentage = scenarios[i][2];

            System.out.println("\n" + "=".repeat(70));
            System.out.printf("Scenario %d: Nodes=%d, Services=%d, Fault=%.0f%%%n",
                    i + 1, nodeCount, serviceCount, faultPercentage);
            System.out.println("=".repeat(70));

            List<Node> nodes = generator.generateNodes(nodeCount, faultPercentage);
            List<Service> services = generator.generateServices(serviceCount);

            FTGAAlgorithm ftga = new FTGAAlgorithm(nodes, services);
            ftga.run();

            // Calculate success rate
            double successRate = (double) services.stream()
                    .filter(s -> s.isAllocated)
                    .count() / services.size() * 100;
            results[i] = successRate;
        }

        // Print summary
        System.out.println("\n" + "=".repeat(70));
        System.out.println("SUMMARY OF ALL SCENARIOS");
        System.out.println("=".repeat(70));
        System.out.println("┌─────────────────────────┬──────────────┬─────────┬────────────────┐");
        System.out.println("│ Scenario                │ Nodes/Srvcs  │ Faults  │ Success Rate   │");
        System.out.println("├─────────────────────────┼──────────────┼─────────┼────────────────┤");

        for (int i = 0; i < scenarios.length; i++) {
            System.out.printf("│ Scenario %d              │ %3d/%-7d │ %5.0f%% │ %12.2f%% │%n",
                    i + 1, scenarios[i][0], scenarios[i][1], 
                    (double) scenarios[i][2], results[i]);
        }

        System.out.println("└─────────────────────────┴──────────────┴─────────┴────────────────┘");

        double avgSuccessRate = Arrays.stream(results).average().orElse(0.0);
        System.out.printf("\nAverage Success Rate: %.2f%%%n", avgSuccessRate);
        System.out.println("\n✓ Simulation completed successfully!");
    }
}
