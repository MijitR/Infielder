package infielder.network;

import java.awt.Point;

/**
 *
 * @author KingMijit
 */
public class Tensor {

    private String name;

    private final Matrix[] space;

    private int maxWidth;

    public Tensor(final int depth) {
        space = new Matrix[depth];
        maxWidth = 0;
    }

    public Tensor(final Matrix m) {
        space = new Matrix[]{m};
        maxWidth = m.getSize();
    }

    public Tensor(final Matrix[] m) {
        space = new Matrix[m.length];
        maxWidth = 0;
        for(int i = 0; i < m.length; i ++) {
            space[i] = new Matrix(m[i]);
            if(m[i].getSize() > maxWidth) {
                maxWidth = m[i].getSize();
            }
        }
    }

    public final void copyToElement(final int index, final double[][] v) {
        this.copyToElement(index, new Matrix(v));
    }

    public final void copyToElement(final int index, final Matrix m) {
        space[index] = new Matrix(m);
        if(m.getSize() > maxWidth) {
            maxWidth = m.getSize();
        }

    }

    public final void addToElement(final int index, final Matrix m) {
        //if(space[index] == null) {
        //    this.copyToElement(index, m);
        //    return;
        //}
        space[index].addByElement(m);
    }

    public final Matrix elementRef(final int index) {
        return new Matrix(space[index]);
    }

    public final Matrix element(final int index) {
        return space[index];
    }

    public final Matrix flatten() {
        for(int z = 0; z < space.length; z ++) {
            if(space[z].getSize() > maxWidth) {
                maxWidth = space[z].getSize();
            }
        }
        final Matrix runningMatrix = new Matrix(maxWidth);
        runningMatrix.setName("runner");
        //System.out.println("Flat width: " + maxWidth);
        for(int z = 0; z < space.length; z ++) {
            /*System.out.println("================");
            space[z].setName("Adding: " + space[z].getSize());
            runningMatrix.print();
            space[z].print();*/
            runningMatrix.addByElement(space[z]);
        }

        return runningMatrix;
    }

    /*public final Matrix absFlatten() {
        final Matrix runningMatrix = new Matrix(maxWidth);

        for(int z = 0; z < space.length; z ++) {
            if(space[z].getSize() > maxWidth) {
                maxWidth = space[z].getSize();
            }
            runningMatrix.addByABSElement(space[z]);
        }
        
        return runningMatrix;
    }*/

    public final void init(final int depth, final int size) {
        space[depth] = new Matrix(size);
    }

    public final int getDepth() {
        return this.space.length;
    }

    public final int getCurrentMaxWidth() {
        return this.maxWidth;
    }

    public final void elementMultiply(final Tensor b) {
        for(int d = 0; d < space.length; d ++) {
            space[d].elementMultiply(b.element(d));
        }
    }

    public final double[][][] getValues() {
        final double[][][] vals =
            new double[space.length][][];

        for(int z = 0; z < space.length; z ++) {
            //if(space[z] != null) {
            //System.out.println("Copying " + z);
                vals[z] = space[z].getValues();
            //}
            //else {
            //    System.out.println("this is hard");
            //    vals[z] = new double[][]{
                    
            //    };
            //}
        }

        return vals;
    }

    public final void addInternal(final double[][][] adds, final Point startPoint) {
        for(int z = 0; z < space.length; z ++) {
            //if(space[z] != null) {
                space[z].addInternal(adds[z], startPoint);
            //}
            //else {
            //    this.copyToElement(z, adds[z]);
            //}
        }
    }

    public final void setName(final String name) {
        this.name = name;
    }

    public final String getName() {
        return this.name;
    }

    public final void print() {
        System.out.println(this);
    }

    @Override
    public String toString() {
        final StringBuilder builder
            = new StringBuilder("");

        if(this.name!=null){
            builder.append("== " + this.name + " ==\n");
        }
        else {
            builder.append("== TENSOR ==\n");
        }

        for(int z = 0; z < space.length; z ++) {
            if(space[z] != null) {
                final String appendage = "Layer: " + (z+1) + "^^\n";
                builder.append(space[z].toString()).
                    append(z < space.length - 1 ? "\n".concat(appendage) : "");
            }
        }

        return builder.toString();
    }

}
