package strivers.recursionbacktracking.basics;

public class Palindrome {
    public static void main(String[] args) {
        String str = "madam";
        String cleaned = str.replaceAll("[^a-zA-Z0-9]", "").toLowerCase();
        System.out.println(palindrome(0,cleaned,cleaned
                .length()));
    }

    private static boolean palindrome(int index, String str,int n){
        if(index >= n/2) return true;
        if(str.charAt(index) != str.charAt(n-index-1)) return false;
        return palindrome(index+1,str,n);
    }

    public boolean isPalindrome(String s) {
        if(s.isEmpty()){
            return true;
        }
        int left =0, right = s.length()-1;
        while (left < right){
            while(left < right && !Character.isLetterOrDigit(s.charAt(left))){
                left++;
            }
            while(left < right && !Character.isLetterOrDigit(s.charAt(right))){
                right--;
            }
            if(Character.toLowerCase(s.charAt(left)) != Character.toLowerCase(s.charAt(right))){
                return false;
            }
            left++;
            right--;
        }
        return true;
    }
}
