// Violation of KISS: a simple check is written in a complicated way.
public class Violation {

    static boolean isPalindrome(String text) {
        char[] characters = text.toCharArray();
        boolean result = true;
        int left = 0;
        int right = characters.length - 1;
        while (left < right) {
            if (characters[left] != characters[right]) {
                result = false;
                break;
            } else {
                result = result && true;
            }
            left++;
            right--;
        }
        if (result == true) {
            return true;
        } else {
            return false;
        }
    }

    public static void main(String[] args) {
        System.out.println(isPalindrome("level"));
        System.out.println(isPalindrome("hello"));
    }
}
