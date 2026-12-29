package infielder;

import infielder.network.Matrix;
import infielder.network.Tensor;
import infielder.network.TransferLayer;

/**
 *
 * @author KingMijit
 */
public class TransferLayerTest {

    public static final void main(final String[] args) {

        final TransferLayer layer = new TransferLayer(2, true);

        final Tensor inputTensor
            = new Tensor(new Matrix[]{
        
            new Matrix(new double[][]
            {
                new double[] {1,1,1,1},//{4,3,3,4},
                new double[] {1,1,1,1},//{10,9,9,10},
                new double[] {1,1,1,1},//{1,2,2,1},
                new double[] {1,1,1,1}//{9,8,8,9}
            }),/*
            new Matrix(new double[][]
            {
                new double[] {-1,-2,-3},//,-4,-5,-6},
                new double[] {-7,-8,-9},//,-10,-11,-12},
                new double[] {-1,-2,-3},//,-4,-5,-6}
            }),*/
            new Matrix(new double[][]{
                new double[]{0,1},//,0,1,0,1},
                new double[]{-1,0}//,-1,0,-1,0}
            })/*,
            new Matrix(new double[][]
            {
                new double[]{13}//,17,23,23,17,13}
            }),*/
            
        });

        inputTensor.setName("Inputs");
        inputTensor.print();

        //24, 18, 12, 6 == 50
        /*final Vector inputTensorVector
            = layer.feedFlat(inputTensor);

        System.out.println(inputTensorVector);
        System.out.println(inputTensorVector.internalSum());

        inputTensor.element(0).set(1,1, inputTensor.element(0).get(1,1) - 1d);
        final Vector inputTensorVector2
            = layer.feedFlat(inputTensor);
        
        System.out.println(inputTensorVector2);
        System.out.println(inputTensorVector2.internalSum());

        final Tensor backput = layer.expand(inputTensorVector2);
        backput.setName("Backput");
        backput.print();

        //final Tensor recreation
        //    = layer.feedBack(inputTensorVector);

        //recreation.setName("Recreation");
        //recreation.print();

        //final Tensor expansion
        //    = layer.expandFlat(inputTensorVector);

        //expansion.setName("Recreation");
        //System.out.println(expansion);
        */
    }

    private TransferLayerTest() {}

}
