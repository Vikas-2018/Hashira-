import java.io.*;
import java.math.BigInteger;
import java.util.*;

class Main {

    // Convert a string in given base to BigInteger
    static BigInteger toDecimal(String value, int base) {
        return new BigInteger(value, base);
    }

    // Multiply current polynomial by (x - r)
    static List<BigInteger> multiply(List<BigInteger> coeff, BigInteger r) {
        int n = coeff.size();
        List<BigInteger> next = new ArrayList<>(Collections.nCopies(n + 1, BigInteger.ZERO));
        for (int i = 0; i < n; i++) {
            next.set(i, next.get(i).add(coeff.get(i))); // copy current coeff
            next.set(i + 1, next.get(i + 1).subtract(coeff.get(i).multiply(r))); // -r*coeff
        }
        return next;
    }

    public static void main(String[] args) throws Exception {
        // Read entire input from stdin
        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new InputStreamReader(System.in))) {
            String line;
            while ((line = br.readLine()) != null) {
                sb.append(line);
            }
        }

        String input = sb.toString();

        // Parse n and k
        int n = Integer.parseInt(extractValue(input, "\"n\""));
        int k = Integer.parseInt(extractValue(input, "\"k\""));

        // Parse roots
        List<BigInteger> roots = new ArrayList<>();
        int index = 1;
        while (true) {
            String key = "\"" + index + "\"";
            if (!input.contains(key)) break;

            String baseStr = extractValue(input, key + "\\s*:\\s*\\{[^}]*\"base\"");
            String valueStr = extractValue(input, key + "\\s*:\\s*\\{[^}]*\"value\"");

            if (baseStr != null && valueStr != null) {
                int base = Integer.parseInt(baseStr);
                BigInteger val = toDecimal(valueStr, base);
                roots.add(val);
            }
            index++;
        }

        if (roots.size() < k) {
            System.err.println("Not enough roots");
            return;
        }

        // Build polynomial coefficients
        List<BigInteger> coeff = new ArrayList<>();
        coeff.add(BigInteger.ONE); // start with 1

        for (int i = 0; i < k; i++) {
            coeff = multiply(coeff, roots.get(i));
        }

        // Print coefficients
        System.out.println("Coefficients (highest power first):");
        for (int i = 0; i < coeff.size(); i++) {
            System.out.print(coeff.get(i));
            if (i < coeff.size() - 1) System.out.print(" ");
        }
        System.out.println();
    }

    // Extract the value for a given JSON key (simple parser for this format)
    static String extractValue(String input, String key) {
        int pos = input.indexOf(key);
        if (pos == -1) return null;
        int colon = input.indexOf(":", pos);
        if (colon == -1) return null;

        int start = colon + 1;
        while (start < input.length() && (input.charAt(start) == ' ' || input.charAt(start) == '\"')) start++;
        int end = start;
        while (end < input.length() && (Character.isDigit(input.charAt(end)) ||
                (input.charAt(end) >= 'a' && input.charAt(end) <= 'f') ||
                (input.charAt(end) >= 'A' && input.charAt(end) <= 'F'))) end++;

        return input.substring(start, end);
    }
}

