
package infielder.network;

import static infielder.network.NeuralConstants.*;
import infielder.Tools.Utils;
import java.util.Arrays;

/**
 *
 * @author KingMijit
 */
public class Node {

    private String name;

    private final double[] space, spaceDeltas, spaceVelocities, lastNestTemp;

    private final double[] inputMem, weightMem;

    private double bias, biasVeloc, biasGrad, prevNestBiasTemp;

    final int length;

    private long trainingPass, updatePass;

    protected Node(final int inputSize) {
        this.space = new double[inputSize];
        this.inputMem = new double[inputSize];
        this.weightMem = new double[inputSize];
        this.spaceDeltas = new double[inputSize];
        this.spaceVelocities = new double[inputSize];
        this.lastNestTemp = new double[inputSize];

        this.length = inputSize;
    }

    public void init() {
        Utils.jumble(space);
        this.bias = Utils.jumble(this.length);
        bias -= Utils.center(space, bias);
    }

    public void fill(final double v) {
        Arrays.fill(space, v);
    }

    public double element(final int index) {
        return space[index];
    }

    public void set(final int index, final double value) {
        space[index] = value;
    }

    public void scale(final double scalar) {
        for(int i = 0; i < space.length; i ++) {
            space[i] *= scalar;
        }
    }

    public void elementAdd(final Vector vector) {
        for(int i = 0; i < space.length; i ++) {
            space[i] += vector.element(i);
        }
    }

    public double dot(final Vector input) {
        double sum = 0d;
        //Max function to cause method to be fail-fast
        for(int i = 0; i < Math.max(input.length, space.length); i ++) {
            sum += space[i] * input.element(i);
            inputMem[i] = input.element(i);
            weightMem[i] = space[i];
        }
        return sum + bias;
    }

    public Vector calcBack(final double error) {
        for(int i = 0; i < space.length; i ++) {
            spaceDeltas[i] += ((inputMem[i]) * (error));
        }
        biasGrad += (error);
        final Vector thruPass = new Vector(weightMem);
        thruPass.scale(error);
        return thruPass;
    }

    protected void updateWeights() {

        trainingPass ++;

        if(trainingPass % NeuralConstants.BATCH_SIZE == 0) {

            updatePass ++;
            
            /*for(int i = 0; i < spaceDeltas.length; i ++) {
                lastNestTemp[i] = spaceVelocities[i];
                spaceVelocities[i] = -1d * ETA * spaceDeltas[i] + MOMENTUM * spaceVelocities[i];

                space[i] += (1d+MOMENTUM) * spaceVelocities[i] + MOMENTUM*(lastNestTemp[i]);
            }
            prevNestBiasTemp = biasVeloc;
            biasVeloc = biasVeloc * MOMENTUM - 1d * ETA * biasGrad;
            bias += (1d + MOMENTUM) * biasVeloc + MOMENTUM * (prevNestBiasTemp);*/

            for(int i = 0; i < space.length; i ++) {
                spaceDeltas[i] /= NeuralConstants.BATCH_SIZE;
                //spaceVelocities[i] = -1d * ETA * spaceDeltas[i] + MOMENTUM * spaceVelocities[i];
                //space[i] += spaceVelocities[i];

                final double x = space[i] - ETA * spaceDeltas[i];
                space[i] = x + (updatePass == 1l ? 0d : MOMENTUM) * (x - lastNestTemp[i]);
                lastNestTemp[i] = x;
                
                spaceDeltas[i] = 0d;
            }

            biasGrad /= NeuralConstants.BATCH_SIZE;
            //biasVeloc = -1d * ETA * biasGrad + MOMENTUM * biasVeloc;
            //bias += biasVeloc;

            final double x = bias - ETA * biasGrad;
            bias = x + (updatePass == 1l ? 0d : MOMENTUM) * (x - prevNestBiasTemp);
            prevNestBiasTemp = x;

            biasGrad = 0d;

            //bias -= Utils.center(space, bias);

            /*for(int i = 0; i < space.length; i ++) {
                spaceVelocities[i] = MOMENTUM * (spaceVelocities[i] - ETA * spaceDeltas[i]) - ETA * spaceDeltas[i];
                space[i] += spaceVelocities[i];
                spaceVelocities[i] += ETA * spaceDeltas[i];
            }

            Utils.center(space);

            biasVeloc = MOMENTUM * (biasVeloc - ETA * biasGrad) - ETA * biasGrad;
            bias += biasVeloc;
            biasVeloc += ETA * biasGrad;*/

        }
    }

    @Override
    public String toString() {
        return Arrays.toString(space);
    }

}
