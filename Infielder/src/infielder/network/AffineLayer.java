package infielder.network;

/**
 *
 * @author KingMijit
 */
public class AffineLayer {

    private String name;

    final Node[] nodes;

    final int size, inputSize;

    public AffineLayer(final int inputSize, final int layerSize) {
        this.nodes = new Node[layerSize];

        for(int i = 0; i < layerSize; i ++) {
            this.nodes[i] = new Node(inputSize);
        }

        this.size = layerSize;
        this.inputSize = inputSize;

        this.init();
    }

    public final void init() {
        for(int n = 0; n < nodes.length; n ++) {
            nodes[n].init();
        }
    }

    public final void fill(final double v) {
        for(final Node n : nodes) {
            n.fill(v);
        }
    }

    public Vector feed(final Vector inputs) {
        final Vector outputVector = new Vector(size);
        
        for(int n = 0; n < size; n ++) {
            //System.out.println("inputs: " + inputs.length);
            //System.out.println(nodes[n].length);
            outputVector.set(n, nodes[n].dot(inputs));
        }
        return outputVector;
    }

    public Vector backProp(final Vector errors) {
        final Vector playThru = new Vector(inputSize);
        for(int n = 0; n < size; n ++) {
            playThru.elementAdd(nodes[n].calcBack(errors.element(n)));
        }
        return playThru;
    }

    public final void updateWeights() {
        for(final Node n : nodes) {
            n.updateWeights();
        }
    }

    public final int getSize() {
        return this.size;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    public void print() {
        System.out.println(this);
    }

    @Override
    public String toString() {
        final StringBuilder builder
            = new StringBuilder("== ").append(name == null ? "AffineLayer"
                : name).append(" ==");

        for(int i = 0; i < size; i ++) {
            builder.append(nodes[i].toString()).append(i<size-1?"\n":"");
        }

        return builder.toString();
    }

}
