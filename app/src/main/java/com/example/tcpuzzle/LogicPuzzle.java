package com.example.tcpuzzle;

/** Holds the logic-grid puzzle data for Level 7 (two puzzles, chosen at random). */
public class LogicPuzzle {

    public static final class Puzzle {
        public final int storyRes;
        public final int[] clueResIds;
        public final int[] itemResIds;
        public final int[] solutionResIds;
        public final int[] hintResIds;

        public Puzzle(int storyRes, int[] clueResIds, int[] itemResIds, int[] solutionResIds, int[] hintResIds) {
            this.storyRes = storyRes;
            this.clueResIds = clueResIds;
            this.itemResIds = itemResIds;
            this.solutionResIds = solutionResIds;
            this.hintResIds = hintResIds;
        }
    }

    private static final Puzzle[] PUZZLES = {
        new Puzzle(R.string.logic_grid_story,
                new int[]{R.string.clue_1, R.string.clue_2, R.string.clue_3, R.string.clue_4},
                new int[]{R.string.robot, R.string.console, R.string.bike, R.string.doll},
                // Solution: Amy=Bike, Ben=Doll, Cody=Robot, Dana=Console
                new int[]{R.string.bike, R.string.doll, R.string.robot, R.string.console},
                new int[]{
                        R.string.hint_toys_intro,
                        R.string.hint_toys_1,
                        R.string.hint_toys_2,
                        R.string.hint_toys_3,
                        R.string.hint_toys_4
                }),
        new Puzzle(R.string.lunch_story,
                new int[]{R.string.lunch_clue_1, R.string.lunch_clue_2, R.string.lunch_clue_3, R.string.lunch_clue_4},
                new int[]{R.string.taco, R.string.sushi, R.string.salad, R.string.pizza},
                // Solution: Amy=Salad, Ben=Pizza, Cody=Sushi, Dana=Taco
                new int[]{R.string.salad, R.string.pizza, R.string.sushi, R.string.taco},
                new int[]{
                        R.string.hint_lunch_intro,
                        R.string.hint_lunch_1,
                        R.string.hint_lunch_2,
                        R.string.hint_lunch_3,
                        R.string.hint_lunch_4
                })
    };

    public static Puzzle randomPuzzle() {
        int index = (int) (Math.random() * PUZZLES.length);
        return PUZZLES[index];
    }

    public static Puzzle getPuzzle(int index) {
        return PUZZLES[index];
    }

    public static int getPuzzleCount() {
        return PUZZLES.length;
    }
}
