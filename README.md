# Infielder
A Single Layer Convolution -- Defeating Layer-wise reductive processes.


Currently Trains on Simple Lights Out Boards getting into more complexity per thousand efficient solves.


(I have a bunch of errant stuff going on subaudibly in my head and a tenuous understanding of my situation.
However, if it is the case that anybody I have ever dated has wound up with this work, I want to make it plainly evident
that I DID NOT voluntarily give her this work. It was one of my favorite projects. We were in a relationship that went south
in 'secret.' If there was litigation, I should have been involved. You cannot do things like this.

I hope you the best in your own endeavors, but you may not say I gave this (OR ANY OTHER WORK) to you prior to posting it here.

I have been accused of horrible things, but not to my face. It is thus difficult to tell what is honestly being said, and
even more difficult to right the wrongs being spoken.

I have no interest in furthering a relationship, nor were or are we married.

I was never abusive to anything but my work, like robocode robots, hopechess, and others as I worked diligently on them. Never abusive to a person. It pains me to hear that allegations like this have come across other peoples radar.

I have documented libel. I will not allow you to ruin my life further.

I have also suffered physical assault and battery from this relationship ending.

I was not made aware of any problems in the relationship until I arrived home from out of town to an empty place.

If anybody can reach out and inform me as to what has taken place, please do.

I have never been given an answer. I have text messages and more.

I encourage a subpoena to the phone carriers.
)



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
