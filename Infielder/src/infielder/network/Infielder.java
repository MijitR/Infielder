package infielder.network;

import infielder.Tools.Utils;

/**
 *
 * @author KingMijit
 */
public class Infielder {

    private final InputLayer inputLayer;
    private final TransferLayer transferLayer;
    private final OutputLayer outputLayer;

    private final NeuralLayer[] featureLayers;
    private final AffineLayer[] affineLayers;

    private final ActivationLayer[] featureActivators;
    private final ActivationLayer[] affineActivators;

    private final int inputSideLength;

    private boolean hetero;

    public Infielder(final int inputSideLength,
        final int[][] featureSizes, final Activation[][] featureActivations,
        final int[] affineSizes, final Activation[] affineActivations,
        final ExtractionTrait[] featureTraits)
    {

        this.inputSideLength = inputSideLength;

        this.inputLayer = new InputLayer();
        this.outputLayer = new OutputLayer();

        this.featureLayers = new NeuralLayer[featureSizes.length];
        this.featureActivators = new ActivationLayer[featureActivations.length];


        int transferVectorLength = 2;
        int runningInputWidth = inputSideLength;
        int runningInputDepth = 1;
        hetero = false;
        for(int layerNum = 0; layerNum < Math.max(featureSizes.length, featureActivators.length); layerNum ++) {
            System.out.println("Constructing feature layer #" + layerNum);
            this.featureLayers[layerNum] = new NeuralLayer(
                featureSizes[layerNum], runningInputWidth, runningInputDepth, featureTraits[layerNum]
            );
            this.featureActivators[layerNum] = new ActivationLayer(
                featureActivations[layerNum], null, null
            );
            final int smallestScan = Utils.minValue(featureSizes[layerNum]);
            runningInputWidth = this.featureLayers[layerNum].isHetero()
                ? 2*(runningInputWidth - smallestScan + 1) - 1
                : runningInputWidth - smallestScan + 1;
            if(runningInputWidth != featureLayers[layerNum].getResultWidth()) {
                System.out.println("Mismatch in layer construction in Infielder init");
            }
            runningInputDepth = featureSizes[layerNum].length;
            //Length of vector that only sees used boxes;
            transferVectorLength = runningInputWidth * runningInputDepth * runningInputWidth; //(runningInputWidth*runningInputWidth - 1) / 2 + 1;
            //hetero = hetero || featureLayers[layerNum].isHetero();
        }
        hetero = featureLayers[featureLayers.length-1].isHetero();

        transferLayer = new TransferLayer(runningInputDepth, hetero);

        this.affineLayers = new AffineLayer[affineSizes.length];
        this.affineActivators = new ActivationLayer[affineActivations.length];

        System.out.println("Hand carried transit vector size " + transferVectorLength);

        int runningAffineSizes = transferVectorLength;
        for(int affNum = 0; affNum < Math.max(affineLayers.length, affineActivators.length); affNum ++) {
            this.affineLayers[affNum] = new AffineLayer(runningAffineSizes, affineSizes[affNum]);
            this.affineActivators[affNum] = new ActivationLayer(null, affineActivations[affNum], affineSizes[affNum]);
            runningAffineSizes = affineSizes[affNum];
        }

    }

    public boolean isHetero() {
        return hetero;
    }
    
/*
        this.inputSideLength = inputSideLength;

        long paramCount = 0l;

        inputLayer = new InputLayer();

        featureLayers = new NeuralLayer[featureSizes.length];
        featureActivators = new ActivationLayer[featureLayers.length];

        int runningWidth = inputSideLength;
        long runningDepth = 1;
        long runningVolume = inputSideLength * inputSideLength;
        long transferVectorSize = runningVolume;
        for(int featDex = 0; featDex < featureLayers.length; featDex ++) {
            int maxWidth = 0;
            final int fieldSizes[][] = new int[featureSizes[featDex].length][];
            final Point[][] fieldPoints = new Point[featureSizes[featDex].length][];
            for(int l = 0; l < featureSizes[featDex].length; l ++) {
                final int filterSizes = featureSizes[featDex][l];
                final int instances = runningWidth - filterSizes + 1;
                fieldSizes[l] = new int[instances*instances];
                fieldPoints[l] = new Point[instances*instances];
                for(int f = 0; f < fieldSizes[l].length; f ++) {
                    fieldSizes[l][f] = filterSizes;
                    System.out.println(featDex + " "+ f + " "+ filterSizes);
                    fieldPoints[l][f] = new Point(f % instances, (int) Math.floor(f / (double) instances));
                }
                if(instances * 2 - 1 > maxWidth) {
                    maxWidth = instances * 2 - 1;
                }
            System.out.println(featureSizes[featDex][l] + " " +instances);
            }
            //System.out.println("Made feature layer: " + )
            featureLayers[featDex] = new NeuralLayer(fieldPoints, fieldSizes, (int)runningDepth);
            //featureLayers[featDex].init();
            paramCount += featureLayers[featDex].getParameterCount();
            runningDepth = featureSizes[featDex].length;
            runningVolume = featureLayers[featDex].getOutputVolume();
            featureActivators[featDex] = new ActivationLayer(featureActivations[featDex], null, null);
            runningWidth = maxWidth;
            transferVectorSize = runningWidth * runningWidth * featureSizes[featDex].length;
        }

        transferLayer = new TransferLayer(featureSizes[featureSizes.length-1].length);//((int)runningDepth);
        
        affineLayers = new AffineLayer[affineSizes.length];
        affineActivators = new ActivationLayer[affineLayers.length];

        System.out.println("Feature Parameter Count: " + paramCount);
        //System.out.println("Transfer Vector Length : " +  transferVectorSize);

        for(int a = 0; a < affineLayers.length; a ++) {
            affineLayers[a] = new AffineLayer(a == 0 ? 234/*(int) transferVectorSize*/
        /*: affineSizes[a-1]/*(int)runningVolume*/
        /*, affineSizes[a]);
            //affineLayers[a].init();
            runningVolume = affineSizes[a];
            affineActivators[a] = new ActivationLayer(null, affineActivations[a], (int)runningVolume);
        }

        outputLayer = new OutputLayer();
        
    }*/

    public final Vector play(final Matrix input) {
        return new Vector(this.play(input.
            padOut((inputSideLength-input.getSize())/2).getValues()
            ));
    }
    
    public final double[] play(final double[][] input) {

        Tensor runner = inputLayer.feed(input);
        //runner.print();
        for(int f = 0; f < featureLayers.length; f ++) {
            runner = featureLayers[f].scan(runner);
            //runner.print();
            featureActivators[f].activate(runner);
        }

        Vector lineRunner = transferLayer.feed(runner);
        //System.out.println("LineRunner Flat Size: " + lineRunner.length);
        //System.out.println(lineRunner);

        for(int a = 0; a < affineLayers.length; a ++) {
             lineRunner = affineLayers[a].feed(lineRunner);
            affineActivators[a].activate(lineRunner);
        }

        return outputLayer.feed(lineRunner);
    }

    public final Matrix train(final Vector desired) {
        return new Matrix(this.train(desired.space()));
    }

    public final double[][] train(final double[] desired) {
        Vector lineRunner = outputLayer.backFeed(desired);

        for(int a = affineLayers.length - 1; a >= 0; a --) {
            affineActivators[a].scale(lineRunner);
            lineRunner = affineLayers[a].backProp(lineRunner);
        }

        Tensor runner = transferLayer.feedBack(lineRunner);

        for(int f = featureLayers.length - 1; f >= 0; f --) {
            featureActivators[f].scale(runner);
            runner = featureLayers[f].backPaint(runner);
        }

        final Matrix m = new Matrix(inputLayer.backFeed(runner));

        for(int a = affineLayers.length - 1; a >= 0; a --) {
            affineLayers[a].updateWeights();
        }

        for(int a = featureLayers.length - 1; a >= 0; a --) {
            featureLayers[a].updateWeights();
        }

        return m.getValues();
    }

    public final double getError() {
        return outputLayer.getError();
    }

    public final double[] getProbabilities() {
        return outputLayer.getProbabilities();
    }

}
