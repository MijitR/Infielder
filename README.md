# Infielder
A Single Layer Convolution -- Defeating Layer-wise reductive processes.


Currently Trains on Simple Lights Out Boards getting into more complexity per thousand efficient solves.

I hope you the best in your own endeavors, but you may not say I gave this (OR ANY OTHER WORK) to you prior to posting it here.

Will update with a training regimen from a different approach soon. Probably as I posted on medium at [https://medium.com/how-to-play-lights-out-with-a-neural-network-in-java](https://medium.com/@rwhildreth/how-to-play-lights-out-with-a-neural-network-in-java-e934d83ee1fb?sharedUserId=rwhildreth)





<code>

      final int PADDING = 0;
      final int inputSideLength = 5 + 2 * PADDING;
        
      final int[][] featureSizes = new int[][]{
        new int[] {
                1,2,3,4,5,
                2,3,4,5,
                2,3,4,5,
                2,3,4,5,
                2,3,4,5,
                3,3,3,1,
            },
            new int[] {
                9,9,9,9,9,9,9,9,9,
                9,9,9,9,9,9,9,9,9,
                9,9,9,9,9,
            }
        };

        final Activation[][] featureActivations = new Activation[][]{
            new Activation[] {
                ELU,ELU,ELU,ELU,
                ELU,ELU,ELU,ELU,
                ELU,ELU,ELU,ELU,
                ELU,ELU,ELU,ELU,
                ELU,ELU,ELU,ELU,ELU
            },
            new Activation[] {
                ELU,ELU,ELU,ELU,
                ELU,ELU,ELU,ELU,
                ELU,ELU,ELU,ELU,
                ELU,ELU,ELU,ELU,
                ELU,ELU,ELU,ELU,
                ELU,ELU,ELU,
            },
        };

        final ExtractionTrait[] traits = new ExtractionTrait[] {
            Convolutional,
            Local
        };

        final int[] affineSizes = new int[] {
            State.WIDTH*State.HEIGHT
        };

        final Activation[] affineActivations = new Activation[] {
            Sigmoid
        };
  
        final Infielder fielder
            = new Infielder(inputSideLength,
                featureSizes, featureActivations,
                    affineSizes, affineActivations,
                        traits);


</code>



P.S. --> This project is old. I'm sorry for the delays in knowing how to get myself out there.
The project was built on and is compatible with Java 6.
