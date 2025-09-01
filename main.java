import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import org.json.JSONObject;
import java.util.*;

public class PolynomialFromJSON {

    // Build polynomial coefficients from points
    public static double[] interpolatePolynomial(double[] x, double[] y) {
        int n = x.length;
        double[] poly = new double[n]; // coefficients of result

        for (int j = 0; j < n; j++) {
            double[] basis = {1.0}; // start with [1]
            double denom = 1.0;

            for (int m = 0; m < n; m++) {
                if (m != j) {
                    basis = multiplyPoly(basis, new double[]{-x[m], 1.0});
                    denom *= (x[j] - x[m]);
                }
            }

            for (int k = 0; k < basis.length; k++) {
                basis[k] *= y[j] / denom;
            }

            poly = addPoly(poly, basis);
        }
        return poly;
    }

    // Multiply two polynomials
    private static double[] multiplyPoly(double[] a, double[] b) {
        double[] result = new double[a.length + b.length - 1];
        for (int i = 0; i < a.length; i++) {
            for (int j = 0; j < b.length; j++) {
                result[i + j] += a[i] * b[j];
            }
        }
        return result;
    }

    // Add two polynomials
    private static double[] addPoly(double[] a, double[] b) {
        int n = Math.max(a.length, b.length);
        double[] result = new double[n];
        for (int i = 0; i < n; i++) {
            if (i < a.length) result[i] += a[i];
            if (i < b.length) result[i] += b[i];
        }
        return result;
    }

    public static void main(String[] args) throws IOException {
        // 1. Read JSON file
        String content = Files.readString(Paths.get("testcase.json"));
        JSONObject obj = new JSONObject(content);

        JSONObject keys = obj.getJSONObject("keys");
        int n = keys.getInt("n");
        int k = keys.getInt("k");
        System.out.println("n = " + n + ", k = " + k);

        List<Double> xs = new ArrayList<>();
        List<Double> ys = new ArrayList<>();

        // 2. Extract x and y values
        for (String key : obj.keySet()) {
            if (key.equals("keys")) continue; // skip meta

            double x = Double.parseDouble(key);

            JSONObject point = obj.getJSONObject(key);
            int base = Integer.parseInt(point.getString("base"));
            String valueStr = point.getString("value");

            // parse y using the given base
            double y = Integer.parseInt(valueStr, base);

            xs.add(x);
            ys.add(y);
        }

        double[] x = xs.stream().mapToDouble(Double::doubleValue).toArray();
        double[] y = ys.stream().mapToDouble(Double::doubleValue).toArray();

        // 3. Construct polynomial
        double[] coeffs = interpolatePolynomial(x, y);

        // Print result
        System.out.println("Polynomial coefficients:");
        for (int i = 0; i < coeffs.length; i++) {
            System.out.printf("a[%d] = %.2f\n", i, coeffs[i]);
        }

        System.out.print("P(x) = ");
        for (int i = coeffs.length - 1; i >= 0; i--) {
            if (Math.abs(coeffs[i]) > 1e-9) {
                System.out.printf("%.2f*x^%d ", coeffs[i], i);
                if (i > 0) System.out.print("+ ");
            }
        }
        System.out.println();
    }
}
