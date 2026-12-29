package infielder.LightsOut;

import java.awt.Point;
import java.util.Arrays;
import java.util.LinkedList;
import java.util.List;
import java.util.Random;

/**
 *
 * @author KingMijit
 */
public class StateOld {

    public static final int WIDTH, HEIGHT,
        EMPTY_VALUE, SKIP_CHANCE, INDEX_VECTOR_VALUE,
        PADDING_VALUE, USED_VALUE;

    private static final Random RAND;

    static {
        WIDTH = HEIGHT = 5;

        EMPTY_VALUE = -1;

        USED_VALUE = -1;

        PADDING_VALUE = 0;

        INDEX_VECTOR_VALUE = 0;

        SKIP_CHANCE = 0;

        RAND = new Random();
    }

    private final double[][] state;

    private StateOld() {
        state = new double[HEIGHT][WIDTH];
        for(int r = 0; r < state.length; r ++) {
            Arrays.fill(state[r], EMPTY_VALUE);
        }
    }

    public final void doClick(final Point p) {
        StateOld.doClick(this, p);
    }

    public double[][] copyState() {
        final double[][] copy
            = new double[state.length][];
        for(int r = 0; r < copy.length; r ++) {
            copy[r] = new double[state[r].length];
            System.arraycopy(state[r],0,copy[r],0,state[r].length);
        }
        return copy;
    }

    private double[][] getStateRef() {
        return state;
    }

    public double[][] getPadding(final int padding) {
        if(padding == 0) {
            return copyState();
        }
        final double[][] resp = new double[HEIGHT+2*padding][];
        for(int r = 0; r < resp.length; r ++) {
            resp[r] = new double[WIDTH+2*padding];
            for(int c = 0; c < resp[r].length; c ++) {
                resp[r][c] = (r < padding || r >= HEIGHT + padding || c < padding || c >= WIDTH + padding)
                    ? PADDING_VALUE : state[r-padding][c-padding];
            }
        }
        return resp;
    }

    @Override
    public final String toString() {
        final StringBuilder builder
            = new StringBuilder();

        builder.append("== StateOld ==\n");
        for(int r = 0; r < HEIGHT; r ++) {
            builder.append(Arrays.toString(this.getStateRef()[r])).
                append(r < HEIGHT - 1 ? "\n" : "");
        }

        return builder.toString();
    }

    public final void print() {
        System.out.println(this.toString());
    }

    public final boolean isSolved() {
        for(int r = 0; r < HEIGHT; r ++) {
            for(int c = 0; c < WIDTH; c ++) {
                if(state[r][c] > 0d) {
                    return false;
                }
            }
        }
        return true;
    }

    //////////////////////////////////////
    //////////////////////////////////////
    //////////////////////////////////////
    //////////////////////////////////////
    //////////////////////////////////////
    //////////////////////////////////////
    //////////////////////////////////////
    //////////////////////////////////////
    //////////////////////////////////////
    //////////////////////////////////////
    //////////////////////////////////////

    public static final int getIndex(final int x, final int y) {
        return y * WIDTH + x;
    }

    public static final int getIndex(final Point p) {
        return getIndex(p.x, p.y);
    }

    public static final Point getPoint(final int index) {
        return new Point(index%WIDTH, (int) Math.floor(index / (double) WIDTH));
    }

    public static final void doClick(final StateOld wrapper, final Point p) {
        final double[][] state = wrapper.getStateRef();
        state[p.y][p.x] = state[p.y][p.x] != USED_VALUE ? USED_VALUE : flip(state[p.y][p.x]);
        if(p.y > 0) {
            state[p.y-1][p.x] = flip(state[p.y-1][p.x]);
        }
        if(p.y < HEIGHT - 1) {
            state[p.y+1][p.x] = flip(state[p.y+1][p.x]);
        }
        if(p.x > 0) {
            state[p.y][p.x-1] = flip(state[p.y][p.x-1]);
        }
        if(p.x < WIDTH - 1) {
            state[p.y][p.x+1] = flip(state[p.y][p.x+1]);
        }
    }

    public static final void doClick(final StateOld wrapper, final int index) {
        doClick(wrapper, getPoint(index));
    }

    public static final void doClick(final double[][] state, final Point p) {
        //state[p.y][p.x] = flip(state[p.y][p.x]);
        state[p.y][p.x] = state[p.y][p.x] != USED_VALUE ? USED_VALUE : flip(state[p.y][p.x]);
        if(p.y > 0) {
            state[p.y-1][p.x] = flip(state[p.y-1][p.x]);
        }
        if(p.y < HEIGHT - 1) {
            state[p.y+1][p.x] = flip(state[p.y+1][p.x]);
        }
        if(p.x > 0) {
            state[p.y][p.x-1] = flip(state[p.y][p.x-1]);
        }
        if(p.x < WIDTH - 1) {
            state[p.y][p.x+1] = flip(state[p.y][p.x+1]);
        }
    }

    public static final void doSafeClick(final StateOld s, final Point p) {
        StateOld.doSafeClick(s.getStateRef(), p);
    }

    public static final void doSafeClick(final double[][] state, final Point p) {
        state[p.y][p.x] = flip(state[p.y][p.x]);
        if(p.y > 0) {
            state[p.y-1][p.x] = flip(state[p.y-1][p.x]);
        }
        if(p.y < HEIGHT - 1) {
            state[p.y+1][p.x] = flip(state[p.y+1][p.x]);
        }
        if(p.x > 0) {
            state[p.y][p.x-1] = flip(state[p.y][p.x-1]);
        }
        if(p.x < WIDTH - 1) {
            state[p.y][p.x+1] = flip(state[p.y][p.x+1]);
        }
    }

    public static final void doClick(final double[][] state, final int index) {
        doClick(state, getPoint(index));
    }

    private static final double flip(final double val){
        return val <= EMPTY_VALUE ? 1d : EMPTY_VALUE;
        //return val == USED_VALUE ? USED_VALUE : val > EMPTY_VALUE ? EMPTY_VALUE: 1d;
    }

    public static final Point[] generatePath() {
        final List<Point> path = new LinkedList<Point>();
        final boolean left2Right = RAND.nextBoolean();

        int index = 0;
        if(left2Right) {
            for(int c = 0; c < WIDTH; c ++) {
                if(RAND.nextInt(100) >= SKIP_CHANCE) {
                    path.add(new Point(c, RAND.nextInt(HEIGHT)));
                }
            }
        }
        else {
            for(int r = 0; r < HEIGHT; r ++) {
                if(RAND.nextInt(100) >= SKIP_CHANCE) {
                    path.add(new Point(RAND.nextInt(WIDTH), r));
                }
            }
        }

        return path.toArray(new Point[0]);
    }

    public static final Point[] generateDeepPath(final int depth) {
        final List<Point> path = new LinkedList<Point>();
        boolean left2Right = RAND.nextBoolean();

        for(int i = 0; i < depth; i ++) {
            //left2Right = !left2Right ;
            do {
                int index = 0;
                if(left2Right) {
                    for(int c = 0; c < WIDTH; c ++) {
                        if(RAND.nextInt(100) >= SKIP_CHANCE) {
                            final Point prospect = (new Point(c, RAND.nextInt(HEIGHT)));
                            if(!path.contains(prospect)) {
                                path.add(prospect);
                            }
                        }
                    }
                }
                else {
                    for(int r = 0; r < HEIGHT; r ++) {
                        if(RAND.nextInt(100) >= SKIP_CHANCE) {
                            final Point prospect = (new Point(RAND.nextInt(WIDTH), r));
                            if(!path.contains(prospect)) {
                                path.add(prospect);
                            }
                        }
                    }
                }
            } while(path.isEmpty());
        }

        return path.toArray(new Point[0]);
    }

    public static final StateOld generateBoard(final Point[] path) {
        final StateOld s = new StateOld();
        for(final Point p : path) {
            StateOld.doSafeClick(s, p);
        }
        return s;
    }

    public static final double[] generateIndices(final Point[] path) {
        final double[] binList = new double[WIDTH*HEIGHT];
        Arrays.fill(binList, INDEX_VECTOR_VALUE);
        for(final Point p : path) {
            binList[StateOld.getIndex(p)] = 1d;
        }
        return binList;
    }

    public static final boolean isSolved(final double[][] state) {
        for(int r = 0; r < HEIGHT; r ++) {
            for(int c = 0; c < WIDTH; c ++) {
                if(state[r][c] == 1d) {
                    return false;
                }
            }
        }
        return true;
    }

    public static final void print(final double[][] state) {
        final StringBuilder builder
            = new StringBuilder();

        builder.append("== StateOld ==\n");
        for(int r = 0; r < state.length; r ++) {
            builder.append(Arrays.toString(state[r])).
                append(r < state.length - 1 ? "\n" : "");
        }

        System.out.println(builder.toString());
    }

    public static final void printSigns(final double[][] state) {
        final StringBuilder builder
            = new StringBuilder();

        builder.append("== StateOld ==\n");
        for(int r = 0; r < state.length; r ++) {
            builder.append(toSignString(state[r])).
                append(r < state.length - 1 ? "\n" : "");
        }

        System.out.println(builder.toString());
    }

    public static final StringBuilder toSignString(final double[] vect) {
        final StringBuilder builder = new StringBuilder("[");
        for(int i = 0; i < vect.length; i ++) {
            builder.append(vect[i] > 0 ? " + " : " - ");
        }
        builder.append("]");
        return builder;
    }

}
