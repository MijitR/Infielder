package infielder;

import static infielder.network.Activation.*;
import infielder.network.ActivationLayer;
import infielder.network.AffineLayer;
import infielder.network.OutputLayer;
import infielder.network.Vector;
import java.util.Arrays;

/**
 *
 * @author KingMijit
 */
public class AffineLayerTest {


    static final Vector inputs1, inputs2, inputs3,
        desired1, desired2, desired3, classifyTest1,
        classifyTest2, classifyTest3;
    
    static {
        inputs1
        = new Vector(new double[]
            {
                0,
                1,
                2,
                3,
                4,
                5,
                6,
                7,
                8,
                9
            }
        );
        inputs2
        = new Vector(new double[]
            {
                -9,
                -8,
                -7,
                -6,
                -5,
                -4,
                -3,
                -2,
                -1,
                -0
            }
        );
        inputs3
        = new Vector(new double[]
            {
                /*0,
                -9,
                1,
                -8,
                2,
                -7,
                3,
                -6,
                4,
                -5*/
                -1,
                -1,
                -1,
                -1,
                -1,
                -1,
                -1,
                -1,
                -1,
                -1
            }
        );
        classifyTest1
        = new Vector(new double[]
            {
                9,
                8,
                7,
                6,
                5,
                4,
                3,
                2,
                1,
                0
            }
        );
        classifyTest2
        = new Vector(new double[]
            {
                -0,
                -1,
                -2,
                -3,
                -4,
                -5,
                -6,
                -7,
                -8,
                -9
            }
        );
        classifyTest3
        = new Vector(new double[]
            {
                9,
                -0,
                8,
                -1,
                7,
                -2,
                6,
                -3,
                5,
                -4
            }
        );
        desired1
        = new Vector(new double[]{
                1d,
                -1d,
                -1d
            }
        );
        desired2
        = new Vector(new double[]{
                -1d,
                1d,
                -1d
            }
        );
        desired3
        = new Vector(new double[]{
                -1d,
                -1d,
                1d
            }
        );
    }
    
    private AffineLayerTest() {
    }

    public static void main(String[] args) {

        final AffineLayer dense1
            = new AffineLayer(inputs1.length, 6);

        dense1.init();

        final AffineLayer dense2
            = new AffineLayer(dense1.getSize(), 3);

        dense2.init();

        final Vector errVect = new Vector(dense2.getSize());
        final Vector errVect2 = new Vector(dense2.getSize());
        final Vector errVect3 = new Vector(dense2.getSize());

        final ActivationLayer seive1
            = new ActivationLayer(null, ELU, dense1.getSize());

        final ActivationLayer seive2
            = new ActivationLayer(null, ELU, dense2.getSize());

        final OutputLayer outputLayer
            = new OutputLayer();
        
        for(int i = 0; i < 550; i ++) {
            
            final Vector pass1 = dense1.feed(inputs1);
            seive1.activate(pass1);
            final Vector answer
                = dense2.feed(pass1);
            seive2.activate(answer);

            errVect.set(0, answer.element(0) - desired1.element(0));
            errVect.set(1, answer.element(1) - desired1.element(1));
            errVect.set(2, answer.element(2) - desired1.element(2));

            final double[] probSet1 = outputLayer.feed(answer);

            final Vector bakFin;
            seive2.scale(errVect);
            bakFin = dense2.backProp(errVect);
            //System.out.println("BakFin: " + bakFin.length);
            seive1.scale(bakFin);
            dense1.backProp(bakFin);

            dense1.updateWeights();
            dense2.updateWeights();

            final Vector pass12 = dense1.feed(inputs2);
            seive1.activate(pass12);
            final Vector answer2
                = dense2.feed(pass12);
            seive2.activate(answer2);

            errVect2.set(0, answer2.element(0) - desired2.element(0));
            errVect2.set(1, answer2.element(1) - desired2.element(1));
            errVect2.set(2, answer2.element(2) - desired2.element(2));

            final double[] probSet2 = outputLayer.feed(answer2);

            final Vector bakFin2;
            seive2.scale(errVect2);
            bakFin2 = dense2.backProp(errVect2);
            //System.out.println("BakFin: " + bakFin2.length);
            seive1.scale(bakFin2);
            dense1.backProp(bakFin2);

            dense1.updateWeights();
            dense2.updateWeights();

            final Vector pass13 = dense1.feed(inputs3);
            seive1.activate(pass13);
            final Vector answer3
                = dense2.feed(pass13);
            seive2.activate(answer3);

            errVect3.set(0, answer3.element(0) - desired3.element(0));
            errVect3.set(1, answer3.element(1) - desired3.element(1));
            errVect3.set(2, answer3.element(2) - desired3.element(2));

            final double[] probSet3 = outputLayer.feed(answer3);

            final Vector bakFin3;
            seive2.scale(errVect3);
            bakFin3 = dense2.backProp(errVect3);
            //System.out.println("BakFin: " + bakFin2.length);
            seive1.scale(bakFin3);
            dense1.backProp(bakFin3);

            dense1.updateWeights();
            dense2.updateWeights();

            System.out.println("1)");
            System.out.println(desired1);
            System.out.println(Arrays.toString(probSet1));
            System.out.println("2)");
            System.out.println(desired2);
            System.out.println(Arrays.toString(probSet2));
            System.out.println("3)");
            System.out.println(desired3);
            System.out.println(Arrays.toString(probSet3));

        }

        final Vector pass1;
        seive1.activate(pass1 = dense1.feed(classifyTest1));
        final Vector answer
            = dense2.feed(pass1);
        seive2.activate(answer);

        final double[] probSet1 = outputLayer.feed(answer);

        System.out.println(classifyTest1 + "\n classified as:");
        System.out.println(Arrays.toString(probSet1));
        //System.out.println(answer);

        final Vector pass2;
        seive1.activate(pass2 = (dense1.feed(classifyTest2)));
        final Vector answer2
            = dense2.feed(pass2);
        seive2.activate(answer2);

        final double[] probSet2 = outputLayer.feed(answer2);

        System.out.println(classifyTest2 + "\n classified as:");
        System.out.println(Arrays.toString(probSet2));
        //System.out.println(answer2);

        final Vector pass3;
        seive1.activate(pass3 = (dense1.feed(classifyTest3)));
        final Vector answer3
            = dense2.feed(pass3);
        seive2.activate(answer3);

        final double[] probSet3 = outputLayer.feed(answer3);

        System.out.println(classifyTest3 + "\n classified as:");
        System.out.println(Arrays.toString(probSet3));
        //System.out.println(answer2);

    }



}
