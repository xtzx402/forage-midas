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

private static int findNextLargestContainer(List<Integer> containerSizes, int requirement) {
    // Use binary search to find the next largest container
    int left = 0;
    int right = containerSizes.size() - 1;
    int result = -1;
    
    while (left <= right) {
        int mid = left + (right - left) / 2;
        int currentSize = containerSizes.get(mid);
        
        if (currentSize >= requirement) {
            result = currentSize;
            right = mid - 1; // Try to find a smaller one that still works
        } else {
            left = mid + 1;
        }
    }
    
    return result;
}