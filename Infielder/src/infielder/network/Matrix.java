package infielder.network;

import infielder.Tools.Utils;
import java.awt.Point;
import java.util.Arrays;

/**
 *
 * @author KingMijit
 */
public class Matrix {

    private String name;
    
    private final int sideLength;
    
    private final double[][] values;

    public Matrix(final int sideLength){
        this.sideLength = Math.max(1,sideLength);
        this.values = new double[this.sideLength][this.sideLength];
    }

    public Matrix(final Matrix m) {
        this(m.getSize());
        this.copyFrom(m);
    }

    public Matrix(final double[][] values) {
        this(values.length);
        System.arraycopy(values, 0, this.values, 0, values.length);
    }

    public void copyFrom(final Matrix m) {
        for(int r = 0; r < m.getSize(); r ++) {
            for(int c = 0; c < m.getSize(); c ++) {
                this.set(r,c,m.get(r,c));
            }
        }
    }

    public void setValues(final double[][] values) {
        for(int r = 0; r < values.length; r ++) {
            System.arraycopy(values[r],0,this.values[r],0,values[r].length);
        }
    }

    public double[][] getValues() {
        final double[][] valCops = new double[values.length][];
        for(int r = 0; r < valCops.length; r ++) {
            valCops[r] = Arrays.copyOf(values[r], values[r].length);
        }
        return valCops;
    }

    public final void addByElement(final Matrix x) {
        final boolean sizeWinner = this.getSize() >= x.getSize();
        final int maxSize = Math.max(this.getSize(), x.getSize());
        final int offset = Math.abs((this.getSize() - x.getSize()) / 2);
        for(int r = offset; r < this.getSize() - offset; r ++) {
            for(int c = offset; c < maxSize - offset; c ++) {
                if(sizeWinner) {
                    this.values[r][c] += x.get(r-offset, c-offset);
                }
                else {
                    this.values[r-offset][c-offset] += x.get(r,c);
                }
            }
        }
    }

    public final void addedOverlap(final Matrix x) {
        final boolean sizeWinner = this.getSize() >= x.getSize();
        final int maxSize = Math.max(this.getSize(), x.getSize());
        final int offset = Math.abs((this.getSize() - x.getSize()) / 2);
        for(int r = offset; r < maxSize - offset; r ++) {
            Arrays.fill(this.values[sizeWinner ? r : r - offset], 0d);
            for(int c = offset; c < maxSize - offset; c ++) {
                if(sizeWinner) {
                    this.values[r][c] += x.get(r-offset, c-offset);
                }
                else {
                    this.values[r-offset][c-offset] += x.get(r,c);
                }
            }
        }
    }

    /*public final void addByABSElement(final Matrix x) {
        for(int r = 0; r < this.getSize(); r ++) {
            for(int c = 0; c < this.getSize(); c ++) {
                this.values[r][c] += Math.abs(x.get(r, c));
            }
        }
    }

    public final void addAbsoluteElements(final Matrix x) {
        for(int r = 0; r < x.getSize(); r ++) {
            for(int c = 0; c < x.getSize(); c ++) {
                this.values[r][c] = Math.abs(this.values[r][c])
                    + Math.abs(x.get(r, c));
            }
        }
    }*/

    public final void elementMultiply(final Matrix b) {
        final boolean sizeWinner = this.getSize() >= b.getSize();
        final int maxSize = Math.max(this.getSize(), b.getSize());
        final int offset = Math.abs((this.getSize() - b.getSize()) / 2);
        for(int r = offset; r < maxSize - offset; r ++) {
            for(int c = offset; c < maxSize - offset; c ++) {
                if(sizeWinner) {
                    this.values[r][c] *= b.get(r-offset, c-offset);
                }
                else {
                    this.values[r-offset][c-offset] *= b.get(r,c);
                }
            }
        }
    }

    public final Matrix padOut(final int pad) {
        if(pad == 0) {
            return new Matrix(this);
        }
        final int newHeight = values.length+2*pad;
        final double[][] newSpace = new double[newHeight][];
        for(int r = 0; r < newSpace.length; r ++) {
            newSpace[r] = new double[newHeight];
        }
        final Matrix m = new Matrix(newSpace);
        m.addByElement(this);
        return m;
    }

    public final void addInternal(final Matrix x, final Point startPoint) {
        final double[][] v = x.getValues();
        final int encapsulation = this.values.length - v.length;
        for(int r = encapsulation; r < values.length - encapsulation; r ++) {
            for(int c = encapsulation; c < v[r].length - encapsulation; c ++) {
                this.values[r + encapsulation][c + encapsulation] += v[r][c];
            }
        }
    }

    public final void addInternal(final double[][] v, final Point startPoint) {
        final int encapsulation = this.values.length - v.length;
        for(int r = encapsulation; r < values.length - encapsulation; r ++) {
            for(int c = encapsulation; c < v[r].length - encapsulation; c ++) {
                this.values[r + encapsulation][c + encapsulation] += v[r][c];
            }
        }
        //this.addInternal(new Matrix(v), startPoint);
    }

    /*public final Matrix descale() {
        final Matrix response = new Matrix((this.getSize() + 1)/2);
            for(int r = 0; r < values.length; r += 2 ) {
                for(int c = r % 2 == 0 ? 0 : 1; c < values[r].length; c += 2) {
                    response.set(r/2, (c - (r % 2 == 0 ? 0 : 1)) / 2,
                        this.get(r,c));
                }
            }
        return response;
    }*/

    public final int getSize() {
        return this.sideLength;
    }

    public void jumble() {
        Utils.jumble(this.values);
    }

    public void fill(final double value){
        Utils.fill(this.values, value);
    }

    public void scale(final double scalar) {
        for(int r = 0; r < values.length; r ++) {
            for(int c = 0; c < values[r].length; c ++) {
                this.values[r][c] *= scalar;
            }
        }
    }

    public int getElementCount() {
        return sideLength*sideLength;
    }

    public void set(final int row, final int col, final double value) {
        this.values[row][col] = value;
    }

    public void set(final Point p, final double value) {
        this.set(p.y,p.x, value);
    }

    public double get(final int row, final int col){
        return this.values[row][col];
    }

    public double get(final Point p) {
        return this.values[p.y][p.x];
    }

    public double internalSum() {
        double sum = 0;
        for(int r = 0; r < values.length; r ++) {
            for(int c = 0; c < values[r].length; c ++) {
                sum += values[r][c];
            }
        }
        return sum;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    public void print() {
        System.out.println(this.toString());
    }

    @Override
    public String toString() {
        final StringBuilder builder
            = new StringBuilder("");

        if(this.name!=null) {
            builder.append("-- ").append(name).append(" --\n");
        }

        for(int r = 0; r < sideLength; r ++) {
            builder.append("[ ");
            for(int c = 0; c < sideLength; c ++) {
                builder.append((Math.round(values[r][c]*100d)/100d));
                builder.append(c < sideLength - 1 ? " , " : "");
            }
            builder.append(" ]").append(r < sideLength - 1 ? "\n" : "");
        }

        return builder.toString();
    }

}
