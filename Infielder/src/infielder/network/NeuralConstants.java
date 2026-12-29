package infielder.network;

import static infielder.LightsOut.LightsOut.GENERATED_DEPTH;
import infielder.LightsOut.State;
import java.util.Random;

/**
 *
 * @author KingMijit
 */
public abstract class NeuralConstants {

    public static double ETA, MOMENTUM;

    public static final double
        ELU_CONST, LEAK, BATCH_SIZE,
        MAX_INIT, LIGHT_WEIGHTING, VERY_LEAK;

    private static final Random RAND;

    static {
        BATCH_SIZE = 1;//State.WIDTH*GENERATED_DEPTH;

        //ETA = 0.17375719337d;//0.0070127d;
        //MOMENTUM = -0.31393479d;//0.9318d;//0.9057d;//0.9d;
        ETA = 0.001d;//613161316d;//0.00001;//15d;
        MOMENTUM = 0.9d;//0.49d;//0.9d;//0.618d;//0.918d;//0.93d;//.9d;//0.9318d;//0.9057d;//0.9d;

        ELU_CONST = 1d;
        LEAK = 0.01d;
        VERY_LEAK = 0.4d;

        MAX_INIT = 1.7d;

        LIGHT_WEIGHTING = 1d;

        RAND = new Random();
    }

    private NeuralConstants() {
        
    }

}
