/*
 * RobMan
 */

package infielder;

import static infielder.network.ExtractionTrait.*;
import static infielder.network.Activation.*;
import infielder.network.Infielder;
import infielder.network.Activation;
import infielder.network.ExtractionTrait;
import infielder.network.Matrix;
import infielder.network.NeuralLayer;
import infielder.network.Tensor;
import java.util.Arrays;
import java.util.Random;

/**
 *
 * @author King.Mijit@mijitr.xyz
 */
public class FeatureLayerTest {

    static final Random RAND;

    static {
        RAND = new Random();
    }

    /**
     * @param args the command line arguments
     */
    public static final void main(final String[] args) {

        final FeatureLayerTest tester
            = new FeatureLayerTest();

        tester.initTesting();

        if(true) {
            System.exit(0);
        }

        final int INPUT_TYPES = 10;
        final int inputSideLength = 5;

        final int[][] featureSizes = new int[][]{
            new int[]{
                2,
                2,
                2,
                3,
                3,
                3,
                4,
                4,
                4,
                2,
                2,
                2,
                3,
                3,
                3,
                4,
                4,
                4,
                2,
                2,
                2,
                3,
                3,
                3,
                4,
                4,
                4
            }
        };

        final Activation[][] featureActivations = new Activation[][]{
            new Activation[]{
                ELU,
                ELU,
                ELU,
                ELU,
                ELU,
                ELU,
                ELU,
                ELU,
                ELU,
                ELU,
                ELU,
                ELU,
                ELU,
                ELU,
                ELU,
                ELU,
                ELU,
                ELU,
                ELU,
                ELU,
                ELU,
                ELU,
                ELU,
                ELU,
                ELU,
                ELU,
                ELU
            }
        };

        final int[] affineSizes = new int[]{
            INPUT_TYPES,
            INPUT_TYPES
        };

        final Activation[] affineActivations = new Activation[]{
            SiLU,
            Sigmoid
        };

        final Infielder fielder
            = new Infielder(inputSideLength,
                featureSizes, featureActivations,
                    affineSizes, affineActivations,
                    new ExtractionTrait[] {Local});

        final double[][][] inputs = new double[INPUT_TYPES][inputSideLength][inputSideLength];
        for(int t = 0; t < INPUT_TYPES; t ++) {
            for(int r = 0; r < inputs[t].length; r ++) {
                for(int c = 0; c < inputs[t][r].length; c ++) {
                    inputs[t][r][c] = RAND.nextDouble()*(double)(INPUT_TYPES) - ((double)INPUT_TYPES-1d)/2d;
                    inputs[t][r][c] /= ((double)INPUT_TYPES) / 2d;
                }
            }
        }

        final double[][] aimVals = new double[INPUT_TYPES][affineSizes[affineSizes.length-1]];
        for(int t = 0; t < INPUT_TYPES; t ++) {
            for(int i = 0; i < aimVals.length; i ++) {
                aimVals[t][i] = t == i ? 1d : 0d;
            }
        }

        final int limit = 298*20;

        double error = 1d;

        int epoc = 0;

        for(; error > 0.00005; epoc ++) {

            final int index = epoc % INPUT_TYPES;

            final double[] result = fielder.play(inputs[index]);

            final double[][] effectsMap
                = fielder.train(aimVals[index]);

            final double err = fielder.getError();

            if(index == 0) {
                System.out.println("Error: " + err);
                System.out.println(Arrays.toString(result));
                System.out.println(Arrays.toString(aimVals[index]));
            }

            error *= (index) / (index + 1d);
            error += err / (index + 1d);

        }

        System.out.println("/////////////////////");
        System.out.println("/////////////////////");
        System.out.println("/////////////////////");
        System.out.println("/////////////////////");
        System.out.println("/////////////////////");

        for(int poc = 0; poc < INPUT_TYPES; poc ++) {

            final double[] result = fielder.play(inputs[poc%INPUT_TYPES]);

            final Matrix m = new Matrix(inputs[poc%INPUT_TYPES]);
            
            System.out.println("=====================");
            m.print();
            System.out.println("=====================");
            System.out.println(Arrays.toString(result));
            System.out.println("Aiming at " + Arrays.toString(aimVals[poc%INPUT_TYPES]));

        }

        System.out.println("Epoc: " + epoc);

    }

    public FeatureLayerTest() {

    }

    ///////////////////////////////////////////////////////////
    ///////////////////////////////////////////////////////////
    ///////////////////////////////////////////////////////////
    ///////////////////////////////////////////////////////////
    ///////////////////////////////////////////////////////////
    ///////////////////////////////////////////////////////////
    ///////////////////////////////////////////////////////////
    ///////////////////////////////////////////////////////////
    ///////////////////////////////////////////////////////////
    ///////////////////////////////////////////////////////////
    ///////////////////////////////////////////////////////////
    ///////////////////////////////////////////////////////////
    ///////////////////////////////////////////////////////////
    ///////////////////////////////////////////////////////////
    ///////////////////////////////////////////////////////////
    ///////////////////////////////////////////////////////////
    ///////////////////////////////////////////////////////////

    void initTesting() {

        /*final int[][] fieldSizes = new int[][]
        {
            new int[]{
                2,
                2,
                2,
                2,
                2,
                2,
                2,
                2,
                2,
                2,
                2,
                2,
                2,
                2,
                2,
                2
            },
            new int[] {
                3,
                3,
                3,
                3,
                3,
                3,
                3,
                3,
                3
            },
            new int[] {
                4,
                4,
                4,
                4
            },
            new int[] {
                5
            }
        };

        final Point[][] startPoints = new Point[][]
        {
            new Point[]{
                new Point(0,0),
                new Point(1,0),
                new Point(2,0),
                new Point(3,0),
                //new Point(4,0),
                //new Point(5,0),
                new Point(0,1),
                new Point(1,1),
                new Point(2,1),
                new Point(3,1),
                //new Point(4,1),
               // new Point(5,1),
                new Point(0,2),
                new Point(1,2),
                new Point(2,2),
                new Point(3,2),
                //new Point(4,2),
               //new Point(5,2),
                new Point(0,3),
                new Point(1,3),
                new Point(2,3),
                new Point(3,3),
                //new Point(4,3),
                //new Point(5,3),
                //new Point(0,4),
                //new Point(1,4),
                //new Point(2,4),
                //new Point(3,4),
                //new Point(4,4)
            },
            new Point[] {
                new Point(0,0),
                new Point(1,0),
                new Point(2,0),
                //new Point(3,0),

                new Point(0,1),
                new Point(1,1),
                new Point(2,1),
                //new Point(3,1),

                new Point(0,2),
                new Point(1,2),
                new Point(2,2),
                //new Point(3,2),

                //new Point(0,3),
                //new Point(1,3),
                //new Point(2,3),
                //new Point(3,3)
            },
            new Point[] {
                new Point(0,0),
                new Point(1,0),
                //new Point(2,0),

                new Point(0,1),
                new Point(1,1),
                //new Point(2,1),

                //new Point(0,2),
                //new Point(1,2),
                //new Point(2,2)
            },
            new Point[] {
                new Point(0,0),
                //new Point(1,0),

                //new Point(0,1),
                //new Point(1,1)
            }
        };*/

        final int[] fieldSizes =
            new int[] {

                //1,2,3,4,5
                1,3,5

            };

        final NeuralLayer scanner
            = //new NeuralLayer(startPoints, fieldSizes, 1);
            new NeuralLayer(fieldSizes, 5, 1, Local);

        scanner.setName("Founder's Edition");

        scanner.print();

        final Tensor inputs = new Tensor(1);
        inputs.init(0,5);
        inputs.element(0).fill(1d);

        inputs.setName("Inputs");
        inputs.print();

        /*final Tensor layerResult = scanner.scan(inputs);
        layerResult.setName("Scan Results");
        layerResult.print();

        final Matrix layerResultMatrix = layerResult.flatten();
        layerResultMatrix.setName("Flattened");
        layerResultMatrix.print();*/

        //final Matrix errMatrix = new Matrix(9);

        /*for(int r = 0; r < errMatrix.getSize(); r ++) {
            for(int c = r % 2 == 0 ? 0 : 1; c < errMatrix.getSize(); c += 2) {
                errMatrix.set(r,c, layerResultMatrix.get(r,c) - 1d);
            }
        }*/

        //errMatrix.setName("Err Matrix");

        //errMatrix.print();

        final Tensor errTensor = new Tensor(fieldSizes.length);

        /*for(int td = 0; td < errTensor.getDepth(); td ++) {
            errTensor.init(td, errMatrix.getSize());
            errTensor.element(td).fill((double)td+1);
        }*/

        /*errTensor.addToElement(0, errMatrix);
        errTensor.addToElement(1, errMatrix);
        errTensor.addToElement(2, errMatrix);
        errTensor.addToElement(3, errMatrix);
        errTensor.addToElement(4, errMatrix);*/

        /*errTensor.element(0).elementMultiply(errMatrix);
        errTensor.element(1).elementMultiply(errMatrix);
        errTensor.element(2).elementMultiply(errMatrix);
        errTensor.element(3).elementMultiply(errMatrix);
        errTensor.element(4).elementMultiply(errMatrix);*/

        //errTensor.setName("Error Tensor");
        //errTensor.print();

        for(int i = 0; i < 1900; i ++) {
            final Tensor result = scanner.scan(inputs);
            final Matrix output = result.flatten();
            final Matrix target = new Matrix(output.getSize());
            final Matrix errMatrix = new Matrix(output.getSize());
            errMatrix.setName("Err Matrix");
            target.setName("Target");
            output.setName("My output");
            int index = 0;
            for(int r = 0; r < output.getSize(); r ++) {
                if(scanner.isHetero()) {
                    for(int c = r % 2 == 0 ? 0 : 1; c < output.getSize(); c += 2) {
                        errMatrix.set(r,c, output.get(r,c) - (r + c));
                        target.set(r,c, (r+c));
                        index ++;
                    }
                }
                else {
                    for(int c = 0; c < output.getSize(); c ++) {
                        errMatrix.set(r,c, output.get(r,c) - (r + c));
                        target.set(r,c, (r+c));
                        index ++;
                    }
                }
            }
            for(int z = 0; z < errTensor.getDepth(); z ++) {
                errTensor.copyToElement(z, errMatrix);
            }
            errTensor.setName("Error tensor");
            if(i % 50 == 0) {
                target.print();
                errMatrix.print();
                output.print();
                System.out.println();
            }
            final Tensor effectTense =
            scanner.backPaint(errTensor);
            scanner.updateWeights();

            //effectTense.setName("effects");
            //effectTense.print();

        }

        if(true) {
            System.exit(0);
        }
        /*
        final Tensor passTensor = scanner.backPaint(errTensor);

        passTensor.setName("PassTensor");

        System.out.println(passTensor);

        final double firstResult;

        System.out.println("Internal sum: " + (firstResult = layerResultMatrix.internalSum()));

        final Point adjustPoint = new Point(3,4);

        inputs.element(0).set(adjustPoint, inputs.element(0).get(adjustPoint) + 1d);

        inputs.setName("Modified Inputs");

        inputs.print();

        final Tensor adjustedResult = scanner.scan(inputs);

        final Matrix adjustedErrorMatrix = scanner.scan(inputs).flatten();

        adjustedErrorMatrix.setName("IntegerModifiedAt " + adjustPoint);

        final double secondResult;

        System.out.println((secondResult=adjustedErrorMatrix.internalSum()) + " ::--> " + (secondResult - firstResult));
        */
    }

}
