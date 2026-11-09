class Solution {
    public String solution(String str, int[] idx) {
        String answer = "";
        
        for ( int i = 0; i < idx.length; i++ ) {
            answer += str.charAt(idx[i]);
        }
        
        return answer; 
    }
}