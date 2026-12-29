package infielder;

import infielder.LightsOut.State;
import infielder.network.*;
import static infielder.network.Activation.*;

/**
 *
 * @author KingMijit
 */
public class NetworkTest {

    public static final void main(final String[] args) {
        final Matrix input = new Matrix(6);

        input.fill(1d);
        final Matrix input2 = new Matrix(input);
        input2.set(2,2, input2.get(2,2) + 1d);

        System.out.println(input);
        

        final Infielder network = buildNetwork();

        final Vector results = network.play(input);
        
        System.out.println(results);

        final Vector trainer = new Vector(results.length);
        trainer.fill(1d);
        //trainer.set(trainer.length-1, trainer.element(trainer.length-1) + 1d);

        /*final Matrix trainRes =
            network.train(trainer);
        
        trainRes.setName("TrainRes");

        System.out.println("=============");
        System.out.println("=============");
        trainRes.print(); 
        System.out.println("=============");
        System.out.println("=============");*/
        
        final Vector results2 = network.play(input2);
        
        System.out.println(input2);
        
        System.out.println(results2);
        
        final Vector trainer2 = new Vector(results2.length);
        trainer2.fill(0d);
        //trainer.scale(0.5d);
        //trainer.set(trainer.length-1, trainer.element(trainer.length-1) + 1d);

        final Matrix trainRes2 =
            network.train(trainer2);
        
        trainRes2.setName("TrainRes2");

        System.out.println("=============");
        System.out.println("=============");
        trainRes2.print(); 
        System.out.println("=============");
        System.out.println("=============");
        
    }

    private static Infielder buildNetwork() {
        final int inputSideLength = 5;

        final int[][] featureSizes = new int[][]{
            new int[] {
                2, 2, 2, 2, 2,
                3, 3, 3, 3, 3,
                4, 4, 4, 4, 4,
                5, 5, 5, 5, 5,
            },
            new int[] {
                7, 7, 7, 7, 7
            }
        };


        final Activation[][] featureActivations = new Activation[][]{
            new Activation[]{
                ELU, SiLU, LeakyRelU, Activation.Sinc, TanH,
                ELU, SiLU, LeakyRelU, Activation.Sinc, TanH,
                ELU, SiLU, LeakyRelU, Activation.Sinc, TanH,
                ELU, SiLU, LeakyRelU, Activation.Sinc, TanH,
            },
            new Activation[] {
                ELU, ELU, ELU, ELU, ELU
            }
        };

        final int[] affineSizes = new int[]{
            State.WIDTH*State.HEIGHT
        };

        final Activation[] affineActivations = new Activation[] {
            SigCheat
        };

        final Infielder fielder
            = new Infielder(inputSideLength,
                featureSizes, featureActivations,
                    affineSizes, affineActivations,
                    new ExtractionTrait[] {ExtractionTrait.Convolutional, ExtractionTrait.Local});

        return fielder;
    }

}
