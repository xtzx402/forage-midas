import java.util.*;

public class WasteReduction {
    
    public static int chooseContainers(List<Integer> requirements, int numContainerSets, List<List<Integer>> containers) {
        // Pre-process containers into a map for efficient lookup
        Map<Integer, List<Integer>> containerSets = new HashMap<>();
        
        for (List<Integer> container : containers) {
            int setId = container.get(0);
            int size = container.get(1);
            
            containerSets.computeIfAbsent(setId, k -> new ArrayList<>()).add(size);
        }
        
        long minTotalWaste = Long.MAX_VALUE;
        int bestSetIndex = -1;
        
        // Check each container set
        for (int setIndex = 0; setIndex < numContainerSets; setIndex++) {
            List<Integer> currentSet = containerSets.get(setIndex);
            
            if (currentSet == null) {
                continue; // Skip if this set doesn't exist
            }
            
            long currentTotalWaste = 0;
            boolean isValidSet = true;
            
            // Check if this set can satisfy all requirements
            for (int requirement : requirements) {
                // Find the smallest container that can hold this requirement
                int containerSize = findNextLargestContainer(currentSet, requirement);
                
                if (containerSize == -1) {
                    // No container is large enough for this requirement
                    isValidSet = false;
                    break;
                }
                
                // Calculate waste for this requirement
                currentTotalWaste += (long) containerSize - requirement;
            }
            
            // If this set is valid and has less waste, update the best result
            if (isValidSet && currentTotalWaste < minTotalWaste) {
                minTotalWaste = currentTotalWaste;
                bestSetIndex = setIndex;
            }
        }
        
        return bestSetIndex;
    }
    
    // Helper method to find the next largest container size using binary search
    private static int findNextLargestContainer(List<Integer> containerSizes, int requirement) {
        int left = 0;
        int right = containerSizes.size() - 1;
        int result = -1;
        
        while (left <= right) {
            int mid = left + (right - left) / 2;
            int currentSize = containerSizes.get(mid);
            
            if (currentSize >= requirement) {
                result = currentSize;
                right = mid - 1; // Try to find a smaller one that still satisfies
            } else {
                left = mid + 1;
            }
        }
        
        return result;
    }
    
    // Test method to verify the solution
    public static void main(String[] args) {
        // Test case from the example
        List<Integer> requirements = Arrays.asList(4, 6, 6, 7);
        int numContainerSets = 3;
        
        // Set 0: {3, 5, 7}, Set 1: {6, 8, 9}, Set 2: {3, 5, 6}
        List<List<Integer>> containers = Arrays.asList(
            Arrays.asList(0, 3),
            Arrays.asList(0, 5),
            Arrays.asList(0, 7),
            Arrays.asList(1, 6),
            Arrays.asList(1, 8),
            Arrays.asList(1, 9),
            Arrays.asList(2, 3),
            Arrays.asList(2, 5),
            Arrays.asList(2, 6)
        );
        
        int result = chooseContainers(requirements, numContainerSets, containers);
        System.out.println("Best container set index: " + result);
        
        // Expected output: 0
        // Verification:
        // Set 0: 4->5(waste=1), 6->7(waste=1), 6->7(waste=1), 7->7(waste=0) = total waste = 3
        // Set 1: 4->6(waste=2), 6->6(waste=0), 6->6(waste=0), 7->8(waste=1) = total waste = 3
        // Set 2: 4->5(waste=1), 6->6(waste=0), 6->6(waste=0), 7->(no container) = invalid
        // Set 0 has the lowest index among sets with minimum waste
    }
}