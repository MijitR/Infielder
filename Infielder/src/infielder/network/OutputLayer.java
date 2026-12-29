package infielder.network;

import static infielder.network.NeuralConstants.LIGHT_WEIGHTING;
import java.util.Arrays;

/**
 *
 * @author KingMijit
 */
public class OutputLayer {

    public static final boolean
        PROBABILIZE;

    static {
        PROBABILIZE = false;
    }

    private double error;

    private double[] lastResults, probabilities;

    public double[] feed(final Vector input) {
        final double[] result = new double[input.length];
        lastResults = new double[result.length];
        double lowVal = Double.POSITIVE_INFINITY;
        double highVal = Double.NEGATIVE_INFINITY;
        for(int i = 0; i < input.length; i ++) {
            result[i] = input.element(i);
            lastResults[i] = result[i];
            if(input.element(i) > highVal) {
                highVal = input.element(i);
            }
            if(input.element(i) < lowVal) {
                lowVal = input.element(i);
            }
        }
        if(PROBABILIZE) {
            probabilities = Arrays.copyOf(result, result.length);
            probabilize(probabilities, highVal, (highVal-lowVal));
        }
        return result;
    }

    protected Vector backFeed(final double[] desired)  {
        error = 0d;
        final Vector backFeed = new Vector(desired.length);
        for(int i = 0; i < desired.length; i ++) {
            final double linDiff = (lastResults[i]-desired[i]);
            error += 0.5d * (linDiff*linDiff);// / (double) lastResults.length;
            backFeed.set(i, linDiff  * (desired[i] == 1d && lastResults[i] < desired[i] ? LIGHT_WEIGHTING : 1d));// / (double) lastResults.length);
        }
        error /= (double) desired.length;
        error = Math.sqrt(error);

        return backFeed;
    }

    public double getError() {
        return this.error;
    }

    public double[] getProbabilities() {
        return Arrays.copyOf(probabilities, probabilities.length);
    }

    public void probabilize(final double[] results, final double high, final double dif) {
        for(int i = 0; i < results.length; i ++) {
            results[i] = 1d - ((high - results[i]) / (dif));
        }
    }

}
