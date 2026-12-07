package org.firstinspires.ftc.teamcode.Util;

/**
 * Ordinary least-squares polynomial regression (e.g. degree 2 or 3)
 * using Gaussian elimination with partial pivoting.
 */
public class PolynomialFitter {
    private final double[] coeffs;

    public PolynomialFitter(double[] x, double[] y, int degree) {
        int deg = Math.min(degree, Math.max(0, x.length - 1));
        this.coeffs = fit(x, y, deg);
    }

    public double evaluate(double x) {
        double result = 0.0;
        for (int i = coeffs.length - 1; i >= 0; i--) {
            result = result * x + coeffs[i];
        }
        return result;
    }

    private static double[] fit(double[] x, double[] y, int degree) {
        int m = degree + 1;
        int n = x.length;
        double[][] a = new double[m][m + 1];

        // Center x around mean for numerical stability
        double xMean = 0.0;
        for (double v : x) {
            xMean += v;
        }
        xMean /= n;

        double[] xc = new double[n];
        for (int i = 0; i < n; i++) {
            xc[i] = x[i] - xMean;
        }

        for (int row = 0; row < m; row++) {
            for (int col = 0; col < m; col++) {
                double sum = 0.0;
                for (int i = 0; i < n; i++) {
                    sum += Math.pow(xc[i], row + col);
                }
                a[row][col] = sum;
            }
            double rhs = 0.0;
            for (int i = 0; i < n; i++) {
                rhs += y[i] * Math.pow(xc[i], row);
            }
            a[row][m] = rhs;
        }

        double[] centeredCoeffs = solveGaussian(a, m);
        return shiftPolynomial(centeredCoeffs, xMean);
    }

    private static double[] solveGaussian(double[][] a, int m) {
        for (int i = 0; i < m; i++) {
            int maxRow = i;
            for (int k = i + 1; k < m; k++) {
                if (Math.abs(a[k][i]) > Math.abs(a[maxRow][i])) {
                    maxRow = k;
                }
            }
            double[] tmp = a[i];
            a[i] = a[maxRow];
            a[maxRow] = tmp;

            double pivot = a[i][i];
            if (Math.abs(pivot) < 1e-12) {
                continue;
            }
            for (int k = i + 1; k < m; k++) {
                double factor = a[k][i] / pivot;
                for (int j = i; j <= m; j++) {
                    a[k][j] -= factor * a[i][j];
                }
            }
        }

        double[] sol = new double[m];
        for (int i = m - 1; i >= 0; i--) {
            double sum = a[i][m];
            for (int j = i + 1; j < m; j++) {
                sum -= a[i][j] * sol[j];
            }
            if (Math.abs(a[i][i]) >= 1e-12) {
                sol[i] = sum / a[i][i];
            }
        }
        return sol;
    }

    // Expand sum_k c_k * (x - xMean)^k into standard basis sum_j b_j * x^j
    private static double[] shiftPolynomial(double[] c, double xMean) {
        int m = c.length;
        double[] out = new double[m];
        for (int k = 0; k < m; k++) {
            double[] binom = new double[k + 1];
            binom[0] = 1.0;
            for (int step = 1; step <= k; step++) {
                for (int j = step; j >= 1; j--) {
                    binom[j] = binom[j - 1] - xMean * binom[j];
                }
                binom[0] = -xMean * binom[0];
            }
            for (int j = 0; j <= k; j++) {
                out[j] += c[k] * binom[j];
            }
        }
        return out;
    }
}
