package infielder.network;

import java.awt.Point;

/**
 *
 * @author KingMijit
 */
public class InputLayer {
    
    public static final int INPUT_DEPTH;

    static {
        INPUT_DEPTH = 1;
    }

    final Tensor feed(final double[][] i) {
        return new Tensor(new Matrix(i));
    }

    final double[][] backFeed(final Tensor t) {
        return t.element(0).getValues();
    }

}
