class Solution {
    public int solution(String[] order) {
        int totalsum = 0;
        
        for (String coffee : order) {
            
            totalsum += (coffee.contains("cafelatte")) ? 5000 : 4500;
            
        }
        
        return totalsum;
        
    }
}