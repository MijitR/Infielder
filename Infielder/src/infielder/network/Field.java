package infielder.network;

import infielder.Tools.Utils;
import static infielder.network.ExtractionTrait.*;
import static infielder.network.NeuralConstants.*;
import java.awt.Point;

/**
 *
 * @author KingMijit
 */
public class Field {

    private final double[][][] values, gradValues,
        weightMem, inputMem, valueVelocs, lastNestTemp;//,
        //biases, biasGrads, biasVelocs, lastNestBiasTemps;

    private final int numInputs, numTwins;

    private final Point cornerStart;

    private double bias, biasVeloc, biasGrad, prevNestBiasTemp;

    private long trainingPass, updatePass;

    private final ExtractionTrait biasType;

    protected Field(final Point cornerStart, final int inputSquareSize,
        final int inputDepth, final ExtractionTrait biasType, final int numTwins)
    {

        this.biasType = biasType;
        this.numTwins = numTwins;

        this.numInputs = inputSquareSize*inputSquareSize;

        this.values = new double[inputDepth][inputSquareSize][inputSquareSize];
        this.weightMem = new double[inputDepth][inputSquareSize][inputSquareSize];
        this.inputMem = new double[inputDepth][inputSquareSize][inputSquareSize];
        this.valueVelocs = new double[inputDepth][inputSquareSize][inputSquareSize];
        this.gradValues = new double[inputDepth][inputSquareSize][inputSquareSize];
        this.lastNestTemp = new double[inputDepth][inputSquareSize][inputSquareSize];
        //this.biases = new double[inputDepth][inputSquareSize][inputSquareSize];
        //this.biasGrads = new double[inputDepth][inputSquareSize][inputSquareSize];
        //this.biasVelocs = new double[inputDepth][inputSquareSize][inputSquareSize];
        //this.lastNestBiasTemps = new double[inputDepth][inputSquareSize][inputSquareSize];

        this.cornerStart = new Point(cornerStart);

        this.bias = 0d;

    }

    final double read(final Tensor input) {
        return this.read(input.getValues());
    }

    final double read(final double[][][] inputs) {
        double thruput = 0d;

        for(int d = 0; d < values.length; d ++) {
            for(int r = 0; r < values[d].length; r ++) {
                for(int c = 0; c < values[d][r].length; c ++) {
                    final int indexWRTInputsY
                        = (cornerStart.y+r) % values[d].length;
                    final int indexWRTInputsX
                        = (cornerStart.x+c) % values[d][r].length;
                    thruput += values[d][r][c]
                        * inputs[d][indexWRTInputsY][indexWRTInputsX];
                    weightMem[d][r][c] = this.values[d][r][c];
                    inputMem[d][r][c] = inputs[d][indexWRTInputsY][indexWRTInputsX];

                    //if(biasType == Local) {
                    //    thruput += biases[d][r][c];
                    //}
                }
            }
        }

        return thruput + (biasType == Local ? bias : bias / (double) numTwins);
    }

    final double[][][] calcVelocs(final double dervs) {
        final double[][][] thrupass
           = new double[weightMem.length][][];

        for(int d = 0; d < thrupass.length; d ++) {
            thrupass[d] = new double[weightMem[d].length][];
            for(int r = 0; r < thrupass[d].length; r ++) {
                thrupass[d][r] = new double[weightMem[d][r].length];
                for(int c = 0; c < thrupass[d][r].length; c ++) {
                    thrupass[d][r][c] = weightMem[d][r][c] * dervs;
                    //this.valueVelocs[d][r][c] = -1d * inputMem[d][r][c] * (dervs) * ETA
                    //    + valueVelocs[d][r][c] * MOMENTUM;
                    this.gradValues[d][r][c] += (inputMem[d][r][c]) * (dervs);
                    //this.biasGrads[d][r][c] += dervs;
                }
            }
        }

        //biasVeloc = -1d * (dervs) * ETA + biasVeloc * MOMENTUM;
        biasGrad += dervs;

        return thrupass;
    }

    protected void updateWeights(final double[][][] averageGrads, final double avgBiasGrad) {
        //if(this.numInputs <= 1) {
        //    return;
        //}

        if(averageGrads != null) {
            this.copyWeights(averageGrads);
            this.biasGrad = avgBiasGrad;
        }

        trainingPass ++;

        if(trainingPass % NeuralConstants.BATCH_SIZE == 0) {

            updatePass ++;

            final double summedBias = 0d;

            for(int d = 0; d < values.length; d ++) {
                for(int r = 0; r < values[d].length; r ++) {
                    for(int c = 0; c < values[d][r].length; c ++) {
                        this.gradValues[d][r][c] /= NeuralConstants.BATCH_SIZE;
                        /*lastNestTemp[d][r][c] = valueVelocs[d][r][c];*/
                        valueVelocs[d][r][c] = MOMENTUM * valueVelocs[d][r][c] - (1d-MOMENTUM) * this.gradValues[d][r][c];
                        values[d][r][c] += valueVelocs[d][r][c]; // * (1d + MOMENTUM) + MOMENTUM*(valueVelocs[d][r][c] - lastNestTemp[d][r][c]);
                        
                        //this.biasGrads[d][r][c] /= NeuralConstants.BATCH_SIZE;

                        /*valueVelocs[d][r][c] = -1d * ETA * gradValues[d][r][c] + MOMENTUM * valueVelocs[d][r][c];
                        values[d][r][c] += valueVelocs[d][r][c];*/
                //        final double x = values[d][r][c] - ETA * gradValues[d][r][c];
                //        values[d][r][c] = x + (updatePass == 1l ? 0d : MOMENTUM) * (x - lastNestTemp[d][r][c]);
                //        lastNestTemp[d][r][c] = x;
                        
                        

                        //final double y = biases[d][r][c] - ETA * biasGrads[d][r][c];
                        //biases[d][r][c] = y + (updatePass == 1l ? 0d : MOMENTUM) * (y - lastNestBiasTemps[d][r][c]);
                        //lastNestBiasTemps[d][r][c] = y;

                        this.gradValues[d][r][c] = 0d;
                        //this.biasGrads[d][r][c] = 0d;

                    }
                }
            }

            this.biasGrad /= NeuralConstants.BATCH_SIZE;

            //final double x = bias - ETA * biasGrad;
            //bias = x + (updatePass == 1l ? 0d : MOMENTUM) * (x - prevNestBiasTemp);
            //prevNestBiasTemp = x;

            this.biasGrad = 0d;

            //prevNestBiasTemp = biasVeloc;
            //biasVeloc = biasVeloc * MOMENTUM - 1d *  ETA * this.biasGrad;
            //bias += (MOMENTUM + 1d) * biasVeloc + MOMENTUM * (biasVeloc - prevNestBiasTemp);

            //this.biasGrad /= NeuralConstants.BATCH_SIZE;

            //biasVeloc = -1d * ETA * this.biasGrad + MOMENTUM * biasVeloc;
            //bias += biasVeloc;

            /*for(int d = 0; d < values.length; d ++) {
                for(int r = 0; r < values[d].length; r ++) {
                    for(int c = 0; c < values[d][r].length; c ++) {
                        valueVelocs[d][r][c] = MOMENTUM * (valueVelocs[d][r][c] - ETA * gradValues[d][r][c]) - ETA * gradValues[d][r][c];
                        values[d][r][c] += valueVelocs[d][r][c];
                        valueVelocs[d][r][c] += ETA * gradValues[d][r][c];
                    }
                }
            }

            Utils.center(values);

            biasVeloc = MOMENTUM * (biasVeloc - ETA * biasGrad) - ETA * biasGrad;
            bias += biasVeloc;
            biasVeloc += ETA * biasGrad;*/

        }
    }

    protected void copyWeights(final double[][][] totalGrads) {
        for(int d = 0; d < totalGrads.length; d ++) {
            for(int r = 0; r < totalGrads[d].length; r ++) {
                //System.arraycopy(totalGrads[d][r], 0, gradValues[d][r], 0, totalGrads[d][r].length);
                for(int c = 0; c < totalGrads[d][r].length; c ++) {
                    this.gradValues[d][r][c] = totalGrads[d][r][c] / (double) numTwins;
                }
            }
        }
    }

    protected double[][][] getGradVals() {
        return this.gradValues;
    }

    protected double getBiasGrad() {
        return this.biasGrad;
    }

    protected void setValue(final int depth, final int row, final int column, final double value) {
        this.values[depth][row][column] = value;
    }

    final Point getStart() {
        return new Point(this.cornerStart);
    }

    final int getSize() {
        return this.values[0].length;
    }

    final void jumble() {
        //Utils.fill(values, 1d);
        //for(int a = 0; a < values.length; a ++) {
        //for(int r = 0; r < values[a].length; r ++) {
            //for(int c = 0; c < values[a][r].length; c ++) {
            //    values[a][r][c] = Math.random()*0.001d;
            //}\
        //    values[a][r] = Utils.jumble
        //}
        //}
        //if(this.numInputs > 1) {
            Utils.jumble(this.values);
            //Utils.jumble(this.biases);

            Utils.center(this.values);
            //Utils.center(this.biases);
            //Utils.center(this.values);
        //}
        //else {
        //    this.fill(1d);
        //}
    }

    final void fill(final double val) {

        Utils.fill(this.values, val);

    }

    final double[][][] getValues() {

        final double[][][] valCops
            = new double[values.length][][];

        for(int d = 0; d < valCops.length; d ++) {
            valCops[d] = new double[values[d].length][];
            for(int r = 0; r < valCops[d].length; r ++) {
                valCops[d][r] = new double[values[d][r].length];

                System.arraycopy(values[d][r],0,valCops[d][r],0,values[d][r].length);
            }
        }

        return valCops;

    }
    
    public final String string(int decimalCount) {
        final StringBuilder builder
            = new StringBuilder("");

        if(decimalCount < 0) {
            decimalCount = 4;
        }

        final double mult = Math.pow(10d,decimalCount);

        for(int d = 0; d < values.length; d ++) {
            builder.append("Input Channel ").append(d).append(" -->\n");
            for(int r = 0; r < values[d].length; r ++) {
                builder.append("[ ");
                for(int c = 0; c < values[d][r].length; c ++) {
                    builder.append(Math.round(values[d][r][c]*mult)/mult).append(c < values[d][r].length - 1 ? ", " : " ]");
                }
                builder.append(r < values[d].length - 1 ? "\n" : "");
            }
        }

        return builder.toString();
    }

    @Override
    public final String toString() {
        return this.string(4);
    }

    public final void print() {
        System.out.println(this.string(4));
    }

}
