package infielder.network;

import static infielder.network.ExtractionTrait.*;
import infielder.Tools.Utils;
import java.awt.Point;

/**
 *
 * @author KingMijit
 */
public class NeuralLayer {

    private String name;

    private final Field[][] sensors;

    private final Point[][] fieldPositions;

    private final int[] sensorCounts, fieldInputSizes;
    private final int myDepth, myResultWidth, inputDepth, inputWidth;

    private final Tensor myResults;

    private double error;

    private long parameterCount, outputVolume;

    private boolean hetero;

    private final ExtractionTrait featureMapTrait;

    public NeuralLayer (final int[] featureSizes, final int inputWidth,
        final int inputDepth, final ExtractionTrait trait)
    {

        this.myDepth = featureSizes.length;
        this.inputWidth = inputWidth;
        this.featureMapTrait = trait;

        hetero = false;
        for(int i = 0; i < featureSizes.length - 1; i ++) {
            if(featureSizes[i] % 2 != featureSizes[i+1] % 2) {
                hetero = true;
                break;
            }
        }

        final int minScanSize = Utils.minValue(featureSizes);;
        if(hetero) {
            myResultWidth = 2*(inputWidth - minScanSize + 1) - 1;
        }
        else {
            myResultWidth = (inputWidth - minScanSize + 1);
        }

        System.out.println("New neural output: (" + myResultWidth + "X" + myResultWidth + ")X" + featureSizes.length + " (" + inputWidth + "->C->" + minScanSize + ")");

        this.inputDepth = inputDepth;

        fieldInputSizes = new int[myDepth];
        System.arraycopy(featureSizes, 0, fieldInputSizes, 0, featureSizes.length);

        sensors = new Field[myDepth][];
        fieldPositions = new Point[myDepth][];
        sensorCounts = new int[myDepth];

        for(int s = 0; s < sensors.length; s ++) {
            final int instances = inputWidth - fieldInputSizes[s] + 1;
            sensorCounts[s] = instances * instances;
            fieldPositions[s] = new Point[sensorCounts[s]];
            sensors[s] = new Field[fieldPositions[s].length];
            for(int c = 0; c < sensorCounts[s]; c ++) {
                fieldPositions[s][c] = Utils.transform(c, instances, myResultWidth, hetero);
                final int x = c % instances;
                final int y = (int) Math.floor(c / (double) instances);
                sensors[s][c] = new Field(
                    new Point(x, y),
                    /*inputWidth*/
                    fieldInputSizes[s], inputDepth,
                    featureMapTrait, sensorCounts[s]);
                
            }
            sensors[s][0].jumble();
            for(int c = 1; c < sensorCounts[s]; c ++) {
                sensors[s][c].copyWeights(sensors[s][c-1].getValues());
            }
        }

        myResults = new Tensor(myDepth);
        myResults.setName("Results");

    }

    public int getResultWidth() {
        return myResultWidth;
    }

    public boolean isHetero() {
        return hetero;
    }

    /*public NeuralLayer(final Point[][] fieldPositions, final int[][] fieldSizes, final int inputDepth) {
        this.myDepth = fieldSizes.length;
        this.sensorCounts = new int[fieldSizes.length];
        this.fieldPositions = new Point[this.myDepth][];
        this.fieldInputSizes = new int[myDepth];
        this.inputDepth = inputDepth;

        this.sensors = new Field[this.myDepth][];

        int maxDensity = 0;
        int minScanWidth = Integer.MAX_VALUE,
            maxScanWidth = Integer.MIN_VALUE,
            maxDensityIndex = Integer.MIN_VALUE;

        System.out.println("Field sizes: "+ fieldSizes.length);

        for(int kernel = 0; kernel < fieldSizes.length; kernel ++) {
                System.out.println("Field sizes: " );
                System.out.println(fieldSizes[kernel][0]);
                fieldInputSizes[kernel] = fieldSizes[kernel][0];
                //All values at fieldSizes[kenel] should be equal
                if((fieldSizes[kernel][0]) < minScanWidth) {
                    minScanWidth = fieldSizes[kernel][0];
                    maxDensityIndex = kernel;//(int)Math.sqrt(fieldSizes[kernel].length) - 1 + minScanWidth;
                }
                if((fieldSizes[kernel][0] > maxScanWidth)) {
                    maxScanWidth = fieldSizes[kernel][0];
                }
            sensorCounts[kernel] = fieldSizes[kernel].length;//(int); Math.pow(maxDensityIndex-fieldSizes[kernel][0]+1,2);
        }

        //final int impliedResultSize = ;//4;// - minScanWidth + 1 + (maxDensityIndex);

        //myResultWidth = (2 * (maxDensityIndex - impliedResultSize + 1) - 1);
        System.out.println(sensorCounts[maxDensityIndex] + " sC");
        myResultWidth = 2*(minScanWidth - 1 + (int)Math.sqrt(sensorCounts[maxDensityIndex])) - 1;//;maxDensity
        myResults = new Tensor(myDepth);

        System.out.println("Creating feature layer with " + myDepth + " layered filters" +
            " outputting a " + myResultWidth + "-wide tensor");
         
        for(int d = 0; d < myDepth; d ++) {

            outputVolume += fieldSizes[d].length*inputDepth;

            sensors[d] = new Field[fieldSizes[d].length];
            this.fieldPositions[d] = new Point[sensors[d].length];

            for(int index = 0; index < sensors[d].length; index ++) {
                final int instanceFieldWidth = fieldSizes[d][index];
                //System.out.println(maxDensityIndex + " " + sensorCounts[d] + " " + fieldPositions.length + " " + fieldPositions[d].length + " " + sensors[d].length);

                parameterCount += instanceFieldWidth*instanceFieldWidth*fieldSizes[d].length*inputDepth;
                
                    //System.out.println(fieldPositions[d][index]);
                
                sensors[d][index] = new Field(
                    new Point(fieldPositions[d][index]),
                    fieldSizes[d][index],
                    inputDepth
                );

                this.fieldPositions[d][index] =
                    (Utils.transform(index, fieldSizes[d][index], /*maxDensityIndex,*/
        /*            minScanWidth));


                if(this.fieldPositions[d][index].y >= myResultWidth) {
                    System.out.println("Field count " + index + " failed with " + this.fieldPositions[d][index]);
                }

                sensors[d][index].jumble();
            }
        }
    }*/

    public long getParameterCount() {
        return this.parameterCount;
    }

    public long getOutputVolume() {
        return this.outputVolume;
    }

    /*public void init() {
        for(int z = 0; z < sensors.length; z ++) {
            for(int i = 0; i < sensors[z].length; i ++) {
                sensors[z][i].jumble();
            }
        }
    }*/

    public void fill(final double value) {
        for(int z = 0; z < sensors.length; z ++) {
            for(int i = 0; i < sensors[z].length; i ++) {
                sensors[z][i].fill(value);
            }
        }
    }

    public Tensor scan(final Tensor t) {
        final Tensor result = new Tensor(sensors.length);
        final double[][][] inputValues = t.getValues();

        for(int z = 0; z < sensors.length; z ++) {
            final Matrix resultMap = new Matrix(myResultWidth);
            int i = 0;
            try {
                for( ; i < sensors[z].length; i ++) {
                    final double scanResult =
                        sensors[z][i].read(inputValues);
                    resultMap.set(fieldPositions[z][i], scanResult);
                }
            }
            catch(ArrayIndexOutOfBoundsException e) {
                System.out.println("Sensor Group " + z + " index : " + i);
                System.out.println("mapping " + sensors[z].length + " to " + fieldPositions[z].length);
                final StackTraceElement[] s = e.getStackTrace();
                for(final StackTraceElement ste : s) {
                    System.out.println(ste.toString());
                }
                e.printStackTrace();
                System.exit(1);
            }

            result.copyToElement(z, resultMap);
            myResults.copyToElement(z, resultMap);
        }

        //myResults.print();

        return result;
    }

    public Tensor backPaint(final Tensor errorTensor) {
        final Tensor result = new Tensor(inputDepth);
        final double[][][] errors = errorTensor.getValues();

        final Matrix erMat = errorTensor.flatten();
        final double[][] errorMatrix = erMat.getValues();

        //System.out.println("ErrorTensor depth: " + errorTensor.getDepth());

        final int smallestScan = Utils.minValue(fieldInputSizes);
        final int inputSize = inputWidth;//(this.myResultWidth + 1) / 2 - 1 + smallestScan;

        for(int d = 0; d < inputDepth; d ++) {
            result.init(d, inputSize);
        }

        for(int z = 0; z < sensors.length; z ++) {
            final Field[] indexedElement = sensors[z];
            
            //final double[][] errorMatrix = errors[z];
            for(int fieldNum = 0; fieldNum < indexedElement.length; fieldNum ++) {
                final Field field = indexedElement[fieldNum];
                //System.out.println(z + " " + fieldNum + " " + fieldPositions[z][fieldNum].y + " " + fieldPositions[z][fieldNum].x);
                final double fieldErr = errors[z][fieldPositions[z][fieldNum].y][fieldPositions[z][fieldNum].x];

                final double[][][] thruPass =
                    field.calcVelocs(fieldErr);

                for(int id = 0; id < inputDepth; id ++) {
                    result.element(id).addInternal(thruPass[id], field.getStart());
                }

            }
        }

        /*final Tensor pushBack
            = new Tensor(result.getDepth());

        for(int z = 0; z < pushBack.getDepth(); z ++) {
            System.out.println("===================");
            result.element(z).print();
            System.out.println("@@@@@@@@@@@@@");
            result.element(z).descale().print();
            System.out.println("===================");
            pushBack.copyToElement(z, result.element(z).descale());
        }*/

        //System.out.println(result);

        return result;
    }

    public final void updateWeights() {
        if(featureMapTrait == Local) {
            for(int z = 0; z < sensors.length; z ++) {
                for(int fieldNum = 0; fieldNum < sensors[z].length; fieldNum ++) {
                    sensors[z][fieldNum].updateWeights(null, 0d);
                }
            }
        }
        else {
            for(int d = 0; d < sensors.length; d ++) {
                final double[][][] gradValues = sensors[d][0].getGradVals();
                double avgBiasGrad = 0d;
                final int numSensors = sensors[d].length;
                for(int fieldNum = 1; fieldNum < numSensors; fieldNum ++) {
                    final double[][][] nextValues = sensors[d][fieldNum].getGradVals();
                    for(int z = 0; z < nextValues.length; z ++) {
                        for(int r = 0; r < nextValues[z].length; r ++) {
                            for(int c = 0; c < nextValues[z].length; c ++) {
                                gradValues[z][r][c] +=
                                    nextValues[z][r][c];
                            }
                        }
                    }
                    avgBiasGrad += sensors[d][fieldNum].getBiasGrad() / (double) numSensors;
                }
                for(int fieldNum = 0; fieldNum < numSensors; fieldNum ++) {
                    sensors[d][fieldNum].updateWeights(gradValues, avgBiasGrad);
                }
            }

        }
    }
    
    public String string(final int decimalCount) {
        final StringBuilder self
            = new StringBuilder("");

        self.append("-- ").append(this.name).append(" --\n");

        for(int z = 0; z < sensors.length; z ++) {
            self.append("\nViewDepth: ").append(z).append("\n");

            for(int f = 0; f < sensors[z].length; f ++) {
                self.append("--> ").append(
                    Utils.reformPoint(sensors[z][f].getStart()))
                    .append("\n");
                self.append(sensors[z][f].string(decimalCount))
                    .append(f < sensors[z].length - 1 ? "\n" : "");
            }
        }

        return self.toString();
    }

    protected int getDepth() {
        return this.myDepth;
    }

    public void print() {
        this.print(-1);
    }

    public void print(final int decimalCount) {
        System.out.println(this.string(decimalCount));
    }

    @Override
    public String toString() {
        return this.string(2);
    }

    public void setName(final String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

}
