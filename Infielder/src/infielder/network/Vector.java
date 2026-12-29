package infielder.network;

import infielder.LightsOut.State;
import java.util.Arrays;
import java.util.List;

/**
 *
 * @author KingMijit
 */
public class Vector {

    private final double[] space;

    public final int length;

    protected Vector(final List<Double> values) {
        space = new double[values.size()];
        for(int x = 0; x < space.length; x ++) {
            space[x] = values.get(x);
        }
        length = space.length;
    }

    public Vector(final int size) {
        space = new double[size];
        for(int i = 0; i < space.length; i ++) {
            space[i] = State.INDEX_VECTOR_VALUE;
        }
        length = size;
    }

    public Vector(final double[] values) {
        space = new double[values.length];
        length = values.length;
        for(int i = 0; i < length; i ++) {
            space[i] = values[i];
        }
    }

    public Vector(final Vector v) {
        this(v.getValues());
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

    public void elementMultiply(final Vector vector) {
        for(int i = 0; i < space.length; i ++) {
            space[i] *= vector.element(i);
        }
    }

    public double internalSum() {
        double sum = 0d;
        for(final double d : space) {
            sum += d;
        }
        return sum;
    }

    private double[] getValues() {
        return this.space;
    }

    public double[] space() {
        return Arrays.copyOf(this.space,this.space.length);
    }

    public final void fill(final double val) {
        Arrays.fill(space, val);
    }

    public Matrix squareOut() {
        int index = 0;
        final Matrix sq = new Matrix((int)Math.sqrt(space.length));
        for(int r = 0; r < sq.getSize(); r ++) {
            for(int c = 0; c < sq.getSize(); c ++) {
                sq.set(r,c, space[index]);
                index ++;
            }
        }
        return sq;
    }

    @Override
    public String toString() {
        return ("Vector --> " + Arrays.toString(space));
    }

}
