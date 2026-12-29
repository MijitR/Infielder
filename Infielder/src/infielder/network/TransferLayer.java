package infielder.network;

import infielder.LightsOut.State;
import infielder.Tools.Utils;
import java.awt.Point;
import java.util.LinkedList;
import java.util.List;

/**
 *
 * @author KingMijit
 */
public class TransferLayer {

    public static final int DEPTH_OF_TRANSFER;

    static {
        DEPTH_OF_TRANSFER = 1;
    }

    private final int[] sideLengths;
    
    private final int myDepth;

    private final Tensor passMemory;

    private boolean printed, hetero;
    
    public TransferLayer(final int depth, final boolean hetero) {
        myDepth = depth;

        sideLengths = new int[myDepth];

        passMemory = new Tensor(myDepth);

        printed = false;

        this.hetero = hetero;
    }

    public Vector feed(final Tensor input) {
        return vectorize(input);
    }

    public Tensor feedBack(final Vector backput) {
        return deVect(backput);
    }

    /*public Vector feedFlat(final Tensor input) {
        for(int i = 0; i < myDepth; i ++) {
            sideLengths[i] = input.element(i).getSize();
            passMemory.copyToElement(i,
                input.element(i).padOut(input.getCurrentMaxWidth()
                - input.element(i).getSize()));
        }
        final Matrix inQuestion = input.flatten();
        final List<Double> valueList = new LinkedList<Double>();

        for(int r = 0; r < inQuestion.getSize(); r ++) {
            for(int c = r % 2 == 0 ? 0 : 1; c < inQuestion.getSize(); c += 2) {
                valueList.add(inQuestion.get(r,c));
            }
        }

        if(!printed) {
            System.out.println(valueList.size() + " transfer Vector size");
            printed = true;
        }

        input.setName("Input");
        inQuestion.setName("Flattened");
        //inQuestion.print();

        return new Vector(valueList);
    }

    public final Tensor expand(final Vector ev) {
        //final Matrix errMat = ev.squareOut();
        //System.out.println("ErrVect: "+ ev);
        int index = 0;
        final Matrix errMat = new Matrix(Utils.maxValue(sideLengths));
        for(int r = 0; r < errMat.getSize(); r ++) {
            for(int c = r % 2 == 0 ? 0 : 1; c < errMat.getSize(); c += 2) {
                errMat.set(r,c, ev.element(index));
                index ++;
            }
        }
        final Tensor response = new Tensor(myDepth);
        errMat.setName("Errmat");
        //errMat.print();
        for(int d = 0; d < myDepth; d ++) {
            response.copyToElement(d, errMat);
            //response.element(d).elementMultiply(passMemory.element(d));
        }

        return response;
    }*/

    
    /*public Tensor backProp(final Vector desiredVector) {

        final Matrix desiredResults = new Matrix(myResultWidth);

        error = 0d;

        final int numOutputs = myResultWidth*myResultWidth*myDepth;
        final int resultSize = Math.max(desiredResults.getSize(), myResultWidth);

        final Tensor errTensor = new Tensor(myDepth);

        for(int d = 0; d < myDepth; d ++) {
            final Matrix errMatrix = new Matrix(desiredResults.getSize());
            final Matrix myLastOutput = myResults.element(d);
            for(int r = 0; r < resultSize; r ++) {
                for(int c = 0; c < resultSize; c ++) {
                    final double linDiff = myLastOutput.get(r,c) - desiredResults.get(r,c);
                    this.error += 0.5d * (linDiff*linDiff);
                    errMatrix.set(r, c, linDiff / numOutputs);
                }
            }


            errTensor.copyToElement(d, errMatrix);
        }

        this.error /= numOutputs;

        return errTensor;

    }*/

    private Vector vectorize(final Tensor tensor) {
        final List<Double> valueList = new LinkedList<Double>();
        for(int d = 0; d < tensor.getDepth(); d ++) {
            final Matrix inQuestion = new Matrix(tensor.element(d));
            for(int r = 0; r < inQuestion.getSize(); r ++) {
                if(hetero) {
                    for(int c = r % 2 == 0 ? 0 : 1; c < inQuestion.getSize(); c += 2) {
                    //for(int c = 0; c < inQuestion.getSize(); c ++) {
                        valueList.add(inQuestion.get(r,c));
                    }
                }
                else {
                    for(int c = 0; c < inQuestion.getSize(); c ++) {
                        valueList.add(inQuestion.get(r,c));
                    }
                }
            }
            sideLengths[d] = inQuestion.getSize();
        }

        if(!printed) {
            System.out.println("TransferVectorSize: " + valueList.size());
            printed = true;
        }

        final Vector myVector = new Vector(valueList);
        //System.out.println(myVector);

        //System.out.println("length: " + valueList.size());

        return myVector;// new Vector(valueList);
    }

    private Tensor deVect(final Vector vector) {
        final Tensor backput = new Tensor(myDepth);
        int index = 0;
        for(int d = 0; d < myDepth; d ++) {
            final Matrix backingMatrix = new Matrix(sideLengths[d]);
            //backingMatrix.fill(State.EMPTY_VALUE);
            backingMatrix.fill(0d);
            for(int r = 0; r < backingMatrix.getSize(); r ++) {
                if(hetero) {
                    for(int c = r % 2 == 0 ? 0 : 1; c < sideLengths[d]; c += 2) {
                    //for(int c = 0; c < backingMatrix.getSize(); c ++) {
                        backingMatrix.set(r, c, vector.element(index));
                        index ++;
                    }
                }
                else {
                    for(int c = 0; c < backingMatrix.getSize(); c ++) {
                        backingMatrix.set(r, c, vector.element(index));
                        index ++;
                    }
                }
            }
            backput.copyToElement(d, backingMatrix);
        }

        return backput;
    }

    /*public Tensor moldToPercentages(final Tensor input){
        final Matrix runner = new Matrix(input.getCurrentMaxWidth());
        for(int d = 0; d < input.getDepth(); d ++) {
            runner.addAbsoluteElements(input.element(d));
        }
        final Tensor memoryTens = new Tensor(input.getDepth());

        for(int d = 0; d < input.getDepth(); d ++) {
            memoryTens.copyToElement(d, input.element(d));
            final Matrix depthSlice = memoryTens.element(d);
            for(int r = 0; r < depthSlice.getSize(); r ++) {
                for(int c = 0; c < depthSlice.getSize(); c ++) {
                    depthSlice.set(r,c, Math.abs(depthSlice.get(r,c)
                        / Math.max(runner.get(r,c), 0.000000006)));
                }
            }
        }
        return memoryTens;
    }*/

}
