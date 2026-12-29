package infielder.LightsOut;

import infielder.Tools.Utils;
import infielder.network.Activation;
import static infielder.network.Activation.*;
import infielder.network.ExtractionTrait;
import static infielder.network.ExtractionTrait.*;
import infielder.network.Infielder;
import java.awt.Point;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 *
 * @author KingMijit
 */
public class LightsOut {

    private static final Random RAND;

    public static final int TRAINING_SAMPLES,
        TESTING_SAMPLES, PADDING, GENERATED_DEPTH,
        REDUNDANT_CORRECTION_CHANCE;

    public static final boolean TRAIN_ON_CORRECT;

    private static final List<Integer> memoryList;

    static {
        TRAINING_SAMPLES = 100;
        TESTING_SAMPLES = 10;
        PADDING = 0;

        TRAIN_ON_CORRECT = false;
        REDUNDANT_CORRECTION_CHANCE = 0;

        GENERATED_DEPTH = 1;

        RAND = new Random();

        memoryList = new ArrayList<Integer>(State.WIDTH*State.HEIGHT);
    }


    public static final void main(final String[] args) {
        final LightsOut work = new LightsOut();
        //work.runTesting();
        final Infielder fielder = work.buildNetwork();
        
        //work.testEncoder(fielder);
        work.trainToPlay(fielder, GENERATED_DEPTH);
    }
    
    private void testEncoder(final Infielder network) {
        final State s = State.generateBoard(State.generateDeepPath(1), true);
        
        final double[][] input = new double[5][5];
        
        for(int r = 0; r < 5; r ++) {
            for(int c = 0; c < 5; c ++) {
                input[r][c] = 1d;
            }
        }
        
        
        
        System.out.println(Arrays.toString(network.play(input)));
    }


    public final void runTesting() {
/*
        final double[][][] statesArray
            = new double[TRAINING_SAMPLES][][];
        final double[][] solutionsArray
            = new double[TRAINING_SAMPLES][];
        final List<Integer> trainingIndices
            = new LinkedList<Integer>();

        for(int s = 0; s < TRAINING_SAMPLES; s ++) {
            final Point[] path = State.generatePath();
            statesArray[s] = State.generateBoard(path).getPadding(1);
            solutionsArray[s] = State.generateIndices(path);
            trainingIndices.add(s);
        }

        final double[][][] testingStatesArray
            = new double[TESTING_SAMPLES][][];
        final double[][] testingSolutionsArray
            = new double[TESTING_SAMPLES][];
        final List<Integer> testingIndices
            = new LinkedList<Integer>();

        for(int s = 0; s < TESTING_SAMPLES; s ++) {
            final Point[] path = State.generatePath();
            testingStatesArray[s] = State.generateBoard(path).getPadding(PADDING);
            testingSolutionsArray[s] = State.generateIndices(path);
            testingIndices.add(s);
        }

        final Infielder fielder
            = this.buildNetwork();

        double err = 0d;
        long epocs = 0l;

        do {
            Collections.shuffle(trainingIndices);
            int instances = 0;

            for(final Integer index : trainingIndices) {
                final double[] results
                    = fielder.play(new Matrix(statesArray[index])).space();
                final double[][] affectMap
                    = fielder.train(solutionsArray[index]);
                final double instanceErr
                    = fielder.getError();

                //final double[] probabilities
                //    = fielder.getProbabilities();

                err *= ((double)epocs) / ((double)epocs + 1d);
                err += instanceErr / ((double)epocs + 1d);
                instances ++;

                if(index % 3 == 0) {
                    //System.out.println(Arrays.toString(probabilities));
                    System.out.println(Arrays.toString(results));
                    System.out.println(Arrays.toString(solutionsArray[index]));
                    System.out.println(err + " (" + instanceErr + ")");
                    System.out.println("Epoc     : " + epocs);
                    System.out.println("ETA      : " + NeuralConstants.ETA);
                    System.out.println("Momentum : " + NeuralConstants.MOMENTUM);
                    System.out.println("==================");
                }
            }

            epocs ++;

            if(epocs > 160) {
                break;
            }

            if(epocs % (int) Math.floor(((300d-TRAINING_SAMPLES) / (double) (State.WIDTH*State.HEIGHT) + 12d) * 2d) == 0) {
                NeuralConstants.ETA *= .75d;
                NeuralConstants.MOMENTUM *= 1.05;
                NeuralConstants.MOMENTUM = Math.min(.989, NeuralConstants.MOMENTUM);
                NeuralConstants.ETA = Math.max(NeuralConstants.ETA, 0.0007);
            }
        } while(err > 0.017d);

        int clicks = 0;
        final double[][] testState = testingStatesArray[0];
        for(; !State.isSolved(testState) && clicks < 30; clicks ++) {
            final double[] results = fielder.play(new Matrix(testState)).space();
            final int maxIndex
                = Utils.maxIndex(results);
            System.out.println("Clicking: " + clicks + " " +
                State.getPoint(maxIndex) + " on: ");
            State.printSigns(testState);
            State.doClick(testState, maxIndex);
        }

        System.out.println("final state: ");
        State.print(testState);
        System.out.println("----------------");
        System.out.println("Epocs: " + epocs);*/

    }

    public final void trainToPlay(final Infielder fielder, final int lineDepth) {

        if(lineDepth > 3) {
            return;
        }

        boolean solved = false;
        long solves = 0l, inneficientSolves = 0l;
        long totalClicks = 0l;
        final long solveLimit = 1000l;
        double err = 0d;
        long epoc = 0l;

        do {
            final Point[] startPoints = State.generateDeepPath(lineDepth);
            final int solveDepth = startPoints.length;
            final State initState = State.generateBoard(startPoints, true);
            epoc ++;
            if(epoc % 1000 == 0) {
            System.out.println(epoc + ": (" + err + ") Current Progress: " + (((double)solves)/(double)solveLimit) + " D=" + lineDepth);
            System.out.println("Inneficient Solves: " + inneficientSolves);
            System.out.println("======================");
            }
            final double[] correctionValues = State.generateIndices(startPoints);

            long clicks = 0l;

            boolean solveDelay = false;

            memoryList.clear();

            for(int a = 0; a < 25; a ++) {
            //for(;clicks < 2*State.WIDTH*GENERATED_DEPTH;) {
                final double[][] inState = initState.getPadding(PADDING);
                final double[] resultBins = fielder.play(inState);
                fielder.train(correctionValues);
                final int maxIndex = Utils.maxIndex(resultBins, memoryList);
                final Point clicked = State.getPoint(maxIndex);
                //if(clicks > 0) {
                    if(maxIndex == -1) {
                        System.out.println(Arrays.toString(resultBins));
                        System.out.println("Failed");
                        break;
                    }

                    if((inState[clicked.y][clicked.x] < 1d) || (correctionValues[maxIndex] <= 0 || TRAIN_ON_CORRECT
                        || RAND.nextInt(100) < REDUNDANT_CORRECTION_CHANCE)) {
                        err = fielder.getError();
                        //System.out.println("Trained");
                        //System.out.println(err);
                        //State.printSigns(inState);
                        //System.out.println(Arrays.toString(correctionValues));
                        //System.out.println("Wrong at: " + maxIndex);
                        //System.out.println("<><><><><><><><><><><>");
                    }
                    else{
                        //System.out.println("Right at: " + maxIndex);
                        //System.out.println(clicked);
                        //System.out.println("<><><><><><><><><><><>");
                    }
                //}
                if(solveDelay) {
                    break;
                }

                if(correctionValues[maxIndex] > 0d || TRAIN_ON_CORRECT) {
                    memoryList.add(maxIndex);
                }

                //memoryList.add(maxIndex);

                clicks ++;
                totalClicks ++;


                //if(inState[clicked.y][clicked.x] != State.USED_VALUE) {
                    State.doClick(initState, clicked);
                    correctionValues[maxIndex] = swapIndexVal(correctionValues[maxIndex]);
                ////}
                //else {
                //}

                if(initState.isSolved()) {
                    if(clicks == solveDepth) {
                        solves ++;
                        System.out.println("SOLVED " + solves + " in "+ clicks + "/" + solveDepth + " clicks "
                            + totalClicks + " clicks to date)");
                        solveDelay = true;
                        //clicks --;
                    }
                    else if(clicks < solveDepth) {
                        System.out.println("MAGIC SOLVE");
                        solves ++;
                        solveDelay = true;
                        //clicks --;
                    }
                    else {
                        //System.out.println("Inefficient Solve: " + clicks + "/" + solveDepth);
                        inneficientSolves ++;
                        solveDelay = true;
                        //clicks --;
                        //if(RAND.nextBoolean()) {
                        //    break;
                        //}
                    }
                }

                //if(totalClicks % 191 == 0) {
                //    System.out.println(err);
                    //System.out.println("===============");
                    //System.out.println(Utils.reformPoint(clicked));
                    //initState.print();
                //}

                    //System.out.println("===============");
                    //System.out.println(Utils.reformPoint(clicked));
                    //initState.print();
                    
             //  if(clicks > 100) break;

                /*if(true || clicks % 105 == 0) {
                    //State.printSigns(initState.copyState());
                    System.out.println(err);
                    System.out.println(Arrays.toString(correctionValues));
                    System.out.println(clicked);
                    System.out.println("<><><><><><><><><><><>");
                //    System.out.println(Arrays.toString(resultBins));
                //    System.out.println("--- " + clicks + " ---");
                //    System.out.println("=== " + solves + " ===");
                }*/

            }

        } while(solves < solveLimit);

        System.out.println("---Intermission---");

        final Point[] testPath = State.generateDeepPath(lineDepth);
        final State testState = State.generateBoard(testPath, true);

        memoryList.clear();
        for(int click = 0; click < State.WIDTH*State.HEIGHT + 2; click ++) {
            final double[] resultBins = fielder.play(testState.getPadding(PADDING));
            final int maxIndex = Utils.maxIndex(resultBins, memoryList);
            if(maxIndex < 0) {
                System.out.println("Failed test");
                break;
            }
            final Point clicked = State.getPoint(maxIndex);
            State.printSigns(testState.copyState());
            State.doClick(testState, clicked);
            //memoryList.add(maxIndex);
            System.out.println(Utils.reformPoint(clicked) + " --->");
            testState.print();
            if(testState.isSolved()) {
                System.out.println("TEST PASSED!");
                break;
            }
        }

        System.out.println("InefficientSolves: " + inneficientSolves);

        this.trainToPlay(fielder, lineDepth + 1);

    }

    private double swapIndexVal (final double val) {
        return val > 0d ? State.INDEX_VECTOR_VALUE : 1d;
    }

    /////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////
    /////////////////////////////////////////////////////////

    private Infielder buildNetwork() {
        final int inputSideLength = 5 + 2 * PADDING;

        final int[][] featureSizes = new int[][]{
            /*new int[] {
                5,5,5,5,
                5,5,5,5,
                5,5,5,5,
                5,5,5,5,
                5,5,5,5,
                5,5,5,5,
                5,
                5,5,5,5,
                5,5,5,5,
                5,5,5,5,
                5,5,5,5,
                5,5,5,5,
                5,5,5,5,
                5
            }*/
          /*  new int[] {
                2,2,2,2,
                2,2,2,2,
                3,3,3,3,
                3,3,3,3,
                4,4,4,4,
                4,4,4,4,
                5,5,5,5,
                5,5,5,5,
                2,3,4,5,
                2,3,4,5,/*3,
                3,3,3,3,
                3,3,3,3,3,
                3,3,3,3,
                3,3,3,3,
                3,3,3,3,3,
                3,3,3,3,
                3,3,3,3,
                3,3,3,3,3,
                3,3,3,3,
                3,3,3,3,
                3,/*3,3,3,
                3,3,3,3,
                3,3,3,3,
                3,
                
                3,3,3,3,
                3,3,3,3,
                3,3,3,3,
                3,3,3,3,
                3,3,3,3,
                3,3,3,3,
                3,
            },
            new int[] {
                7,7,7,7,
                7,7,7,7,
                7,7,7,7,
                7,7,7,7,
                7,7,7,7,
                7,7,7,7,7,
                7,7,7,/*3,
                3,3,3,3,3,3,3,3,
                3,3,3,3,
                3,3,3,3,
                3,3,3,3,3,
                3,3,3,3,
                3,3,3,3,
            },*/
            new int[] {
                1,2,3,4,5,
                2,3,4,5,
                2,3,4,5,
                2,3,4,5,
                2,3,4,5,
                3,3,3,1,/*3,
                3,3,3,3,3,3,3,3,
                3,3,3,3,
                3,3,3,3,
                3,3,3,3,3,
                3,3,3,3,
                3,3,3,3,*/
            },
            /*new int[] {
                2,2,2,2,
                2,2,2,2,
                2,2,2,2,
                2,2,2,2,
                2,2,2,2,
                2,2,2,2,
                2,2,2,2,
            },
            new int[] {
                2,2,2,2,
                2,2,2,2,
                2,2,2,2,
                2,2,2,2,
                2,2,2,2,
                2,2,2,2,
                2,2,2,2,
            },/*
                2, 2, 2, 2,
                2, 2, 2, 2,
                2, 2, 2, 2,
                2, 2, 2, 2,/*
                2, 2, 2, 2,
                2, 2, 2, 2,
                2, 
                2, 2, 2, 2,
                2, 2, 2, 2,
                2, 2, 2, 2,
                2, 2, 2, 2,
                2, 2, 2, 2,
                2, 2, 2, 2,
                2,*/
            /*},
            new int[] {
                2, 2, 2, 2,
                2, 2, 2, 2,
                2, 2, 2, 2,
                2, 2, 2, 2,
                2, 2, 2, 2,
                2, 2, 2, 2,/*
                2,
                2, 2, 2, 2,
                2, 2, 2, 2,
                2, 2, 2, 2,
                2, 2, 2, 2,
                2, 2, 2, 2,
                2, 2, 2, 2,
                2,*/
            //}
            new int[] {
                9,9,9,9,9,9,9,9,9,
                9,9,9,9,9,9,9,9,9,
                9,9,9,9,9,/*7,7,
                7,7,7,7,7,7,7,7,7,
                7,7,7,7,7,7,7,7,7,
                7,7,7,7,7,7,7,
                7,7,7,7,7,7,7,7,7,
                7,7,7,7,7,7,7,7,7,
                7,7,7,7,7,7,7*/
            }
        };


        final Activation[][] featureActivations = new Activation[][]{
            /*new Activation[]{
                RelU,RelU,RelU,
                RelU,RelU,RelU,
                RelU,RelU,RelU,
                RelU,RelU,RelU,
                RelU,RelU,RelU,
                RelU,RelU,RelU,
                RelU,RelU,RelU,
                RelU,RelU,RelU,
                RelU,
                Gaussian,Gaussian,Gaussian,
                Gaussian,Gaussian,Gaussian,
                Gaussian,Gaussian,Gaussian,
                Gaussian,Gaussian,Gaussian,
                Gaussian,Gaussian,Gaussian,
                Gaussian,Gaussian,Gaussian,
                Gaussian,Gaussian,Gaussian,
                Gaussian,Gaussian,Gaussian,
                Gaussian/*,
                Gaussian,Gaussian,Gaussian,
                RelU,RelU,RelU,
                Gaussian,Gaussian,RelU,
                RelU,RelU,Sinc,
                Gaussian,Gaussian,Gaussian,
                RelU,RelU,RelU,
                Gaussian,Gaussian,Gaussian,
                RelU,RelU,Sinusoid,
                Gaussian
            }*/
            new Activation[] {
                ELU,ELU,ELU,ELU,
                ELU,ELU,ELU,ELU,
                ELU,ELU,ELU,ELU,
                ELU,ELU,ELU,ELU,ELU,
                ELU,ELU,ELU,
                ELU,ELU,ELU,ELU,
                ELU,ELU,ELU,ELU,
                ELU,ELU,ELU,ELU,
                ELU,ELU,ELU,ELU,ELU,
                ELU,ELU,ELU/*RelU,ELU,RelU,
                ELU,RelU,ELU,ELU,
                ELU,RelU,ELU,RelU,
                ELU,ELU,RelU,ELU,RelU,
                ELU,RelU,ELU,RelU,
                ELU,RelU,ELU,RelU,
                ELU,RelU,ELU,RelU,
                ELU,RelU,ELU,ELU,
                ELU,RelU,ELU,RelU,
                ELU,*/
            },
            new Activation[] {
                ELU,ELU,ELU,ELU,
                ELU,ELU,ELU,ELU,
                ELU,ELU,ELU,ELU,
                ELU,ELU,ELU,ELU,
                ELU,ELU,ELU,ELU,
                ELU,ELU,ELU,/*ELU,
                ELU,ELU,ELU,ELU,
                /*
                ELU,SiLU,ELU,SiLU,
                ELU,SiLU,ELU,SiLU,ELU,
                SiLU,ELU,ELU,SiLU,
                ELU,SiLU,ELU,SiLU,
                ELU,SiLU,ELU,SiLU,
                ELU,SiLU,ELU,SiLU,
                ELU,SiLU,ELU,SiLU,
                ELU,*/
            },/*
            new Activation[] {
                ELU,ELU,ELU,ELU,
                ELU,ELU,ELU,ELU,
                ELU,ELU,ELU,ELU,
                ELU,ELU,ELU,ELU,
                ELU,ELU,ELU,ELU,
                ELU,ELU,ELU,ELU,
                ELU,ELU,ELU,ELU,
                /*
                ELU,SiLU,ELU,SiLU,
                ELU,SiLU,ELU,SiLU,ELU,
                SiLU,ELU,ELU,SiLU,
                ELU,SiLU,ELU,SiLU,
                ELU,SiLU,ELU,SiLU,
                ELU,SiLU,ELU,SiLU,
                ELU,SiLU,ELU,SiLU,
                ELU,
            },*/
           /* new Activation[] {
                SiLU,SiLU,SiLU,SiLU,
                SiLU,SiLU,SiLU,SiLU,
                SiLU,SiLU,SiLU,SiLU,
                SiLU,SiLU,SiLU,SiLU,
                SiLU,SiLU,SiLU,SiLU,
                SiLU,SiLU,SiLU,SiLU,
                SiLU,SiLU,SiLU,SiLU,
                /*
                ELU,SiLU,ELU,SiLU,
                ELU,SiLU,ELU,SiLU,ELU,
                SiLU,ELU,ELU,SiLU,
                ELU,SiLU,ELU,SiLU,
                ELU,SiLU,ELU,SiLU,
                ELU,SiLU,ELU,SiLU,
                ELU,SiLU,ELU,SiLU,
                ELU,
            },
            /*new Activation[] {
                /*SoftPlus,SiLU,SiLU,ArcTan,
                ELU,TanH,Sigmoid, SoftPlus,
                Sigmoid,SiLU,TanH,SiLU,
                ELU,SiLU,ArcTan,SiLU,
                SiLU,SiLU,SiLU,SoftPlus,
                SiLU,Sigmoid,SiLU,ArcTan,
                VeryLeakyRelU,VeryLeakyRelU,VeryLeakyRelU,VeryLeakyRelU,
                VeryLeakyRelU,VeryLeakyRelU,VeryLeakyRelU,VeryLeakyRelU,
                VeryLeakyRelU,VeryLeakyRelU,VeryLeakyRelU,VeryLeakyRelU,
                VeryLeakyRelU,VeryLeakyRelU,VeryLeakyRelU,VeryLeakyRelU,
                VeryLeakyRelU,VeryLeakyRelU,VeryLeakyRelU,VeryLeakyRelU,
                VeryLeakyRelU,VeryLeakyRelU,VeryLeakyRelU,VeryLeakyRelU,
                /*SiLU,
                VeryLeakyRelU,SiLU,VeryLeakyRelU,SiLU,
                VeryLeakyRelU,SiLU,VeryLeakyRelU,SiLU,
                VeryLeakyRelU,SiLU,VeryLeakyRelU,SiLU,
                VeryLeakyRelU,SiLU,VeryLeakyRelU,SiLU,
                VeryLeakyRelU,SiLU,VeryLeakyRelU,SiLU,
                VeryLeakyRelU,SiLU,VeryLeakyRelU,SiLU,
                SiLU,*/
                /*
                RelU,RelU,RelU,RelU,RelU,RelU,RelU,RelU,RelU,
                RelU,RelU,RelU,RelU,RelU,RelU,RelU,RelU,RelU,
                RelU,RelU,RelU,RelU,RelU,RelU,RelU,
                RelU,RelU,RelU,RelU,RelU,RelU,RelU,RelU,RelU,
                RelU,RelU,RelU,RelU,RelU,RelU,RelU,RelU,RelU,
                RelU,RelU,RelU,RelU,RelU,RelU,RelU
            }*/
        };

        final ExtractionTrait[] traits = new ExtractionTrait[] {
            //Convolutional,
            //Convolutional,
            //Convolutional,
            Convolutional,
            //Convolutional,
            //Convolutional,
            Local
        };

        final int[] affineSizes = new int[]{
            //25,
            State.WIDTH*State.HEIGHT
        };

        final Activation[] affineActivations = new Activation[] {
            //RelU,
            //TanH,
            //ArcTan,
            //Sigmoid,
            //Gaussian,
            //LeakyRelU,
            //VeryLeakyRelU,
            //ELU
            Sigmoid
            //TanH
            //Sinusoid
            //Identity
            //SiLU
            //ELU
            //SoftPlus,
           // ArcTan,
            //SigCheat
        };

        final Infielder fielder
            = new Infielder(inputSideLength,
                featureSizes, featureActivations,
                    affineSizes, affineActivations,
                        traits);



        System.out.println("Hetero Network ? " + fielder.isHetero());

        return fielder;
    }

}
