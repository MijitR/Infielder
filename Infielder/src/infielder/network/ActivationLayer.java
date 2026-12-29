package infielder.network;

import static infielder.network.NeuralConstants.*;
import java.util.Arrays;

/**
 *
 * @author KingMijit
 */
public class ActivationLayer {

    private Activation types[];
    private Activation vecTypes;

    private final Tensor tensorInfluences;
    private final Vector vectorInfluences;

    public ActivationLayer(final Activation[] tensorType,
        final Activation vectorType, final Integer vectorLength)
    {
        if(tensorType != null) {
            this.types = Arrays.copyOf(tensorType, tensorType.length);
            this.vecTypes = null;
            tensorInfluences = new Tensor(types.length);
            vectorInfluences = null;
        }
        else{
            this.types = null;
            this.vecTypes = vectorType;
            tensorInfluences = null;
            vectorInfluences = new Vector(vectorLength);
        }
    }

    protected final void activate(final Tensor thruput) {
        for(int d = 0; d < thruput.getDepth(); d ++) {
            //thruput.element(d).setName("Before");
            //thruput.element(d).print();
            tensorInfluences.copyToElement(d,activate(thruput.element(d), types[d]));
            //tensorInfluences.element(d).setName("After");
            //tensorInfluences.element(d).print();
        }
    }

    protected final void scale(final Tensor backput) {
        backput.elementMultiply(tensorInfluences);
    }

    public final void activate(final Vector thruput) {
        for(int z = 0; z < vectorInfluences.length; z ++) {
            final double input = thruput.element(z);
            final double result;
            switch(vecTypes) {
                case Identity:
                    vectorInfluences.set(z, 1d);
                    break;
                case RelU:
                    vectorInfluences.set(z, input > 0d ? 1d : 0d);
                    thruput.set(z, input > 0d ? input : 0d);
                    break;
                case TanH:
                    //System.out.println(input);
                    result = Math.tanh(input);
                    //System.out.println("--> " + result);
                    vectorInfluences.set(z, 1d-result*result);
                    thruput.set(z, result);
                    break;
                case ELU:
                    result = input > 0d ? input : ELU_CONST*(Math.exp(input) - 1d);
                    vectorInfluences.set(z, input > 0d ? 1d : result + ELU_CONST);
                    thruput.set(z, result);
                    break;
                case LeakyRelU:
                    result = Math.max(LEAK*input, input);
                    vectorInfluences.set(z, input >= 0d ? 1d : LEAK);
                    thruput.set(z, result);
                    break;
                case VeryLeakyRelU:
                    result = Math.max(VERY_LEAK*input, input);
                    vectorInfluences.set(z, input >= 0d ? 1d : VERY_LEAK);
                    thruput.set(z, result);
                    break;
                case Gaussian:
                    result = Math.exp(-1d*input*input);
                    vectorInfluences.set(z, -2d*input*result);
                    thruput.set(z, result);
                    break;
                case SoftPlus:
                    result = Math.log(1d + Math.exp(input));
                    vectorInfluences.set(z, 1d / (1d + Math.exp(-1d*input)));
                    thruput.set(z, result);
                    break;
                case SiLU:
                    final double temp = 1d / (1d + Math.exp(-1d*input));
                    result = input*temp;
                    vectorInfluences.set(z, result + temp*(1d-result));
                    thruput.set(z, result);
                    break;
                case Sinc:
                    final boolean safetied = Double.compare(Math.abs(input), 0.07d) <= 0;
                    result =  safetied ? 1d : Math.sin(input) / input;
                    vectorInfluences.set(z, safetied ? 0d : Math.cos(input) / input
                        - Math.sin(input) / (input*input));
                    thruput.set(z, result);
                    break;
                case SoftSign:
                    result = input / (1d + Math.abs(input));
                    vectorInfluences.set(z, input / Math.pow(1+Math.abs(input), 2d));
                    thruput.set(z, result);
                    break;
                case ArcTan:
                    result = Math.atan(input);
                    vectorInfluences.set(z, 1d / (1d + input*input));
                    thruput.set(z, result);
                    break;
                case SigCheat:
                    result = 1d / (1d + Math.exp(-1d*input));
                    vectorInfluences.set(z, 1d);
                    thruput.set(z, result);
                    break;
                case Sinusoid:
                    result = Math.sin(input);
                    vectorInfluences.set(z, Math.cos(input));
                    thruput.set(z, result);
                    break;
                case Cosinusoid:
                    result = Math.cos(input);
                    vectorInfluences.set(z, -1d*Math.sin(input));
                    thruput.set(z, result);
                    break;
                /**
                     * result = (Math.sqrt(input*input+1d) - 1d)/2d + input;
                this.influence = input/(2d*Math.sqrt(input*input+1d)) + 1d;
                     */
                case BentIdentity:
                    result = (Math.sqrt(input*input+1d) - 1d)/2d + input;
                    vectorInfluences.set(z, input/(2d*Math.sqrt(input*input+1d)) + 1d);
                    thruput.set(z, result);
                    break;
                case Sigmoid:
                    result = 1d / (1d + Math.exp(-1d*input));
                    vectorInfluences.set(z, result*(1d - result));
                    thruput.set(z, result);
                    break;
            }
        }
    }

    public final void scale(final Vector backput) {
        backput.elementMultiply(vectorInfluences);
    }

    private final Matrix activate(final Matrix inputs, final Activation act) {
        final int size;
        final Matrix influenceMatrix = new Matrix(size = inputs.getSize());
        for(int r = 0; r < size; r ++) {
            for(int c = r % 2 == 0 ? 0 : 1; c < size; c += 2) {
                final double input = inputs.get(r,c);
                final double result;
                switch(act) {
                    case Identity:
                        influenceMatrix.set(r,c, 1d);
                        break;
                    case RelU:
                        influenceMatrix.set(r,c, input > 0d ? 1d : 0d);
                        inputs.set(r,c, input > 0d ? input : 0d);
                        break;
                    case TanH:
                        result = Math.tanh(input);
                        influenceMatrix.set(r,c, 1d-result*result);
                        inputs.set(r,c, result);
                        break;
                    case ELU:
                        result = input > 0d ? input : ELU_CONST*(Math.exp(input) - 1d);
                        influenceMatrix.set(r,c, input > 0d ? 1d : result + ELU_CONST);
                        inputs.set(r,c, result);
                        break;
                    case LeakyRelU:
                        result = Math.max(LEAK*input, input);
                        influenceMatrix.set(r,c, input >= 0d ? 1d : LEAK);
                        inputs.set(r,c, result);
                        break;
                    case VeryLeakyRelU:
                        result = Math.max(VERY_LEAK*input, input);
                        influenceMatrix.set(r,c, input >= 0d ? 1d : VERY_LEAK);
                        inputs.set(r,c, result);
                        break;
                    case Gaussian:
                        result = Math.exp(-1d*input*input);
                        influenceMatrix.set(r,c, -2d*input*result);
                        inputs.set(r,c, result);
                        break;
                    case SoftPlus:
                        result = Math.log(1d + Math.exp(input));
                        influenceMatrix.set(r,c, 1d / (1d + Math.exp(-1d*input)));
                        inputs.set(r,c, result);
                        break;
                    case SiLU:
                        final double temp = 1d / (1d + Math.exp(-1d*input));
                        result = input*temp;
                        influenceMatrix.set(r,c, result + temp*(1d-result));
                        inputs.set(r,c, result);
                        break;
                    case Sinc:
                        result = input == 0d ? 1d : Math.sin(input) / input;
                        influenceMatrix.set(r,c, input == 0d ? 0d : Math.cos(input) / input
                            - Math.sin(input) / (input*input));
                        inputs.set(r,c, result);
                        break;
                    case SoftSign:
                        result = input / (1d + Math.abs(input));
                        influenceMatrix.set(r,c, input / Math.pow(1+Math.abs(input), 2d));
                        inputs.set(r,c, result);
                        break;
                    case ArcTan:
                        result = Math.atan(input);
                        influenceMatrix.set(r,c, 1d / (1d + input*input));
                        inputs.set(r,c, result);
                        break;
                    case SigCheat:
                        result = 1d / (1d + Math.exp(-1d*input));
                        influenceMatrix.set(r,c, 1d);
                        inputs.set(r,c, result);
                        break;
                    case Sinusoid:
                        result = Math.sin(input);
                        influenceMatrix.set(r,c, Math.cos(input));
                        inputs.set(r,c, result);
                        break;
                    case Cosinusoid:
                        result = Math.cos(input);
                        influenceMatrix.set(r,c, -1d*Math.sin(input));
                        inputs.set(r,c, result);
                        break;
                    case BentIdentity:
                        result = (Math.sqrt(input*input+1d) - 1d)/2d + input;
                        influenceMatrix.set(r,c, input/(2d*Math.sqrt(input*input+1d)) + 1d);
                        break;
                    case Sigmoid:
                        result = 1d / (1d + Math.exp(-1d*input));
                        influenceMatrix.set(r,c, result*(1d - result));
                        inputs.set(r,c, result);
                        break;
                }
            }
        }
        return influenceMatrix;
    }

}
