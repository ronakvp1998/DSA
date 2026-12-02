package practice;

public class Test {
    public static void main(String[] args) {

    }

    public String largestOddNumber(String num) {
        for(int i = num.length()-1;i>=0;i--){
            char c = num.charAt(i);
            if((int) c % 2 != 0){
                return num.substring(0,i+1);
            }
        }
        return "";
    }

    public String reverseWords(String s) {
        StringBuilder sb = new StringBuilder();
        int i = s.length() - 1;
        while (i >= 0){
            while (i >= 0  && s.charAt(i) == ' '){
                i--;
            }
            if(i < 0){
                break;
            }
            int right = i;
            while (i >= 0 && s.charAt(i) != ' ') {
                i--;
            }
            if(sb.length() > 0){
                sb.append(" ");
            }
            sb.append(s.substring(i+1,right+1));
        }
        return sb.toString();
    }

    public String removeOuterParentheses(String s) {
        int dept = 0;
        StringBuilder sb = new StringBuilder();
        for(char c : s.toCharArray()){
            if(c == '('){
                if(dept > 0){
                    sb.append(c);
                }
                dept++;
            }else{
                dept--;
                if(dept > 0){
                    sb.append(c);
                }
            }
        }
        return sb.toString();
    }
}
