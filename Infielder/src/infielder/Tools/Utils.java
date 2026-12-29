package infielder.Tools;

import static infielder.network.NeuralConstants.*;
import java.awt.Point;
import java.util.List;
import java.util.Random;

/**
 *
 * @author KingMijit
 */
public class Utils {

    private static final Random RAND;
    private static final double INIT_SCALE;

    static {
        RAND = new Random();

        INIT_SCALE = 50d;
    }

    public static final double jumble(final int numInputs) {
        return limit(
                -1d*MAX_INIT,
                (RAND.nextGaussian() / (numInputs)) / INIT_SCALE,
                MAX_INIT
            );
    }
    
    public static final void jumble(final double[] field) {
        for(int c = 0; c < field.length; c ++) {
            field[c] = limit(
                -1d*MAX_INIT,
                RAND.nextGaussian() / (field.length*field.length) / INIT_SCALE,
                MAX_INIT
            );
            //field[c] = 1d;
        }
    }

    public static final void jumble(final double[][] field) {
        final int height = field.length;
        for(int r = 0; r < height; r ++) {
            final int width = field[r].length;
            for(int c = 0; c < width; c ++) {
                field[r][c] = limit(
                    -1d*MAX_INIT,
                    RAND.nextGaussian() / (height*width) / INIT_SCALE,
                    MAX_INIT
                );
                //field[r][c] = 1d;
            }
        }
    }

    public static final void jumble(final double[][][] field) {
        final int depth = field.length;
        for(int d = 0; d < depth; d ++) {
            final int height = field[d].length;
            for(int r = 0; r < height; r ++) {
                final int width = field[d][r].length;
                for(int c = 0; c < width; c ++) {
                    field[d][r][c] = limit(
                        -1d*MAX_INIT,
                        RAND.nextGaussian() / (height*width) / INIT_SCALE,
                        MAX_INIT
                    );
                    //field[d][r][c] = 1d;
                }
            }
        }
    }

    /*public static final void jumbleConv(final double[][][] field) {
        final double[][] depthSlice = new double[field[0].length][field[0][0].length];
        jumble(depthSlice);
        for(int d = 0; d < field.length; d ++) {
            for(int r = 0; r < field[d].length; r ++) {
                System.arraycopy(depthSlice[r], 0, field[d][r], 0, depthSlice[r].length);
            }
        }
    }*/

    public static final void fill(final double[][] field, final double val) {
        for(int r = 0; r < field.length; r ++) {
            for(int c = 0; c < field[r].length; c ++) {
                field[r][c] = val;
            }
        }
    }

    public static final void fill(final double[][][] field, final double val) {
        for(int d = 0; d < field.length; d ++) {
            for(int r = 0; r < field[d].length; r ++) {
                for(int c = 0; c < field[d][r].length; c ++) {
                    field[d][r][c] = val;
                }
            }
        }
    }

    public static final double center(final double[] values, final double bias) {
        double average = bias;
        long iterator = 0l;
        for(final double val : values) {
            average += val;
            iterator ++;
        }
        average /= (double) (iterator + 1);

        for(int c = 0; c < values.length; c ++) {
            values[c] -= 2d*average;
        }

        return average;
    }

    public static final double center(final double[][][] values) {
        double average = 0d;
        long iterator = 0l;
        for(final double[][] matrix : values) {
            for(final double[] row : matrix) {
                for(final double val : row) {
                    average += val;
                    iterator ++;
                }
            }
        }
        average /= (double) (iterator+1);

        for(final double[][] matrix : values) {
            for(final double[] row : matrix) {
                for(int c = 0; c < row.length; c ++) {
                    row[c] -= 2d*average;
                }
            }
        }

        return average;
    }

    public static final void center(final double[][] values) {
        double average = 0d;
        long iterator = 0l;
        for(final double[] col : values) {
            for(final double val : col) {
                average += val;
                iterator ++;
            }
        }
        average /= (double) iterator;

        for(int r = 0; r < values.length; r ++) {
            for(int c = 0; c < values[r].length; c ++) {
                values[r][c] -= average;
            }
        }
    }

    public static final String reformPoint(final Point p) {
        return new String("(" + p.x + ", " + p.y + ")");
    }

    public static final Point transform(final int instance, final int sideLength, final int fullSize,
        final boolean hetero)
    {

        if(hetero) {

        final int expandedSize = sideLength * 2 - 1;
        
        final int tempX, tempY, newX, newY,
            diff = ((fullSize) - expandedSize);// - 1)/2 + 1);

        final int instances = 2 * sideLength - 1;

        tempX = instance % (sideLength);
        tempY = (int) Math.floor(instance / (double) (sideLength));

        newX = 2 * tempX + diff / 2;
        newY = 2 * tempY + diff / 2;

        return new Point(newX, newY);

        }

        else {
            final int diff = fullSize - sideLength;
            return new Point(instance % sideLength + diff / 2
                , (int) Math.floor(instance/(double)sideLength) + diff / 2);
        }

    }

    public static final Point rectify(final Point rel, final int maxWidth) {
        final int width = maxWidth % 2 == 0 ? maxWidth : maxWidth-1;
        final Point abs = new Point((width)/2,(width)/2);
        abs.x += rel.x;
        abs.y += rel.y;

        return abs;
    }

    public static final double limit(final double low, final double mid,
        final double high)
    {
        return Math.min(Math.max(low,mid),high);
    }

    public static final int maxIndex(final double[] inputs) {
        double maxVal = Double.NEGATIVE_INFINITY;
        int maxIndex = -1;
        for(int d = 0; d < inputs.length; d ++) {
            if(inputs[d] > maxVal) {
                maxVal = inputs[d];
                maxIndex = d;
            }
        }
        return maxIndex;
    }

    public static final int maxIndex(final double[] inputs,
        final List<Integer> exclusions)
    {
        double maxVal = Double.NEGATIVE_INFINITY;
        int maxIndex = -1;
        for(int d = 0; d < inputs.length; d ++) {
            if(!exclusions.contains(d) && inputs[d] > maxVal) {
                maxVal = inputs[d];
                maxIndex = d;
            }
        }
        return maxIndex;
    }

    public static final int maxValue(final int[] inputs) {
        int maxVal = Integer.MIN_VALUE;
        int maxIndex = -1;
        for(int d = 0; d < inputs.length; d ++) {
            if(inputs[d] > maxVal) {
                maxVal = inputs[d];
                maxIndex = d;
            }
        }
        return maxVal;
    }

    public static final int maxIndex(final int[] inputs) {
        int maxVal = Integer.MIN_VALUE;
        int maxIndex = -1;
        for(int d = 0; d < inputs.length; d ++) {
            if(inputs[d] > maxVal) {
                maxVal = inputs[d];
                maxIndex = d;
            }
        }
        return maxIndex;
    }

    public static final int minIndex(final int[] inputs) {
        int maxVal = Integer.MAX_VALUE;
        int maxIndex = -1;
        for(int d = 0; d < inputs.length; d ++) {
            if(inputs[d] < maxVal) {
                maxVal = inputs[d];
                maxIndex = d;
            }
        }
        return maxIndex;
    }

    public static final int minValue(final int[] inputs) {
        int minVal = Integer.MAX_VALUE;
        int maxIndex = -1;
        for(int d = 0; d < inputs.length; d ++) {
            if(inputs[d] < minVal) {
                minVal = inputs[d];
                maxIndex = d;
            }
        }
        return minVal;
    }

}
