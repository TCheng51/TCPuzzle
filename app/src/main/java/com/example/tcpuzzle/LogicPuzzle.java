package com.example.tcpuzzle;

/** Holds the logic-grid puzzle data for Level 4 (two puzzles, chosen at random). */
public class LogicPuzzle {

    public static final class Puzzle {
        public final int storyRes;
        public final int[] clueResIds;
        public final int[] itemResIds;
        public final int[] solutionResIds;
        public final String[] hints;

        public Puzzle(int storyRes, int[] clueResIds, int[] itemResIds, int[] solutionResIds, String[] hints) {
            this.storyRes = storyRes;
            this.clueResIds = clueResIds;
            this.itemResIds = itemResIds;
            this.solutionResIds = solutionResIds;
            this.hints = hints;
        }
    }

    private static final Puzzle[] PUZZLES = {
        new Puzzle(R.string.logic_grid_story,
                new int[]{R.string.clue_1, R.string.clue_2, R.string.clue_3, R.string.clue_4},
                new int[]{R.string.robot, R.string.console, R.string.bike, R.string.doll},
                // Solution: Amy=Bike, Ben=Doll, Cody=Robot, Dana=Console
                new int[]{R.string.bike, R.string.doll, R.string.robot, R.string.console},
                new String[]{
                        "Every kid got a different toy.",
                        "Ben has the Doll.",
                        "The kid with the Console is Dana.",
                        "Amy does not have the Robot or the Console.",
                        "Cody\'s toy is not the Bike."
                }),
        new Puzzle(R.string.lunch_story,
                new int[]{R.string.lunch_clue_1, R.string.lunch_clue_2, R.string.lunch_clue_3, R.string.lunch_clue_4},
                new int[]{R.string.taco, R.string.sushi, R.string.salad, R.string.pizza},
                // Solution: Amy=Salad, Ben=Pizza, Cody=Sushi, Dana=Taco
                new int[]{R.string.salad, R.string.pizza, R.string.sushi, R.string.taco},
                new String[]{
                        "Each friend ordered a different lunch.",
                        "Ben ordered the Pizza.",
                        "Cody ordered the Sushi.",
                        "Amy did not order the Taco.",
                        "Dana did not order the Salad."
                })
    };

    public static Puzzle randomPuzzle() {
        int index = (int) (Math.random() * PUZZLES.length);
        return PUZZLES[index];
    }

    public static Puzzle getPuzzle(int index) {
        return PUZZLES[index];
    }
}
