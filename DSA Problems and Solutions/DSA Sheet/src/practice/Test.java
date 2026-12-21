package practice;


public class Test {

    public boolean validPalindrome(String s) {
        int left=0,right=s.length()-1;
        while (left < right){
            if(s.charAt(left) != s.charAt(right)){
                return isStrictPalindrome(s,left+1,right) || isStrictPalindrome(s,left,right-1);
            }
            left++;
            right--;
        }
        return true;
    }

    private boolean isStrictPalindrome(String s, int left, int right) {
        while (left < right){
            if(s.charAt(left) != s.charAt(right)){
                return false;
            }
            left++;
            right--;
        }
        return true;
    }

}