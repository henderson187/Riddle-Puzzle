package com.schoolkitug.riddlegame;

import android.content.Context;
import java.util.ArrayList;
import java.util.List;

public class RiddleData {
    private List<Riddle> riddles;
    private Context context;

    public RiddleData(Context context) {
        this.context = context;
        initializeRiddles();
    }

    private void initializeRiddles() {
        riddles = new ArrayList<>();

        riddles.add(new Riddle(
                "I speak without a mouth and hear without ears. I have no body, but come alive with wind. What am I?",
                "An echo"
        ));

        riddles.add(new Riddle(
                "The more you take, the more you leave behind. What am I?",
                "Footsteps"
        ));

        riddles.add(new Riddle(
                "I have cities, but no houses. I have mountains, but no trees. I have water, but no fish. What am I?",
                "A map"
        ));

        riddles.add(new Riddle(
                "What can travel around the world while staying in a corner?",
                "A stamp"
        ));

        riddles.add(new Riddle(
                "I'm tall when I'm young, and short when I'm old. What am I?",
                "A candle"
        ));

        riddles.add(new Riddle(
                "What has keys but no locks, space but no room, and you can enter but not go in?",
                "A keyboard"
        ));

        riddles.add(new Riddle(
                "What gets wet while drying?",
                "A towel"
        ));

        riddles.add(new Riddle(
                "I have a head and a tail, but no body. What am I?",
                "A coin"
        ));

        riddles.add(new Riddle(
                "What goes up but never comes down?",
                "Your age"
        ));

        riddles.add(new Riddle(
                "I'm light as a feather, yet the strongest person can't hold me for five minutes. What am I?",
                "Your breath"
        ));

        riddles.add(new Riddle(
                "What has many teeth but cannot bite?",
                "A zipper"
        ));

        riddles.add(new Riddle(
                "What gets bigger the more you take away from it?",
                "A hole"
        ));

        riddles.add(new Riddle(
                "I am always hungry and will die if not fed, but whatever I touch will soon turn red. What am I?",
                "Fire"
        ));

        riddles.add(new Riddle(
                "What can you hold in your right hand but never in your left hand?",
                "Your left hand"
        ));

        riddles.add(new Riddle(
                "What has one eye but cannot see?",
                "A needle"
        ));
    }

    public List<Riddle> getRiddles() {
        return riddles;
    }

    public Riddle getRandomRiddle() {
        int randomIndex = (int) (Math.random() * riddles.size());
        return riddles.get(randomIndex);
    }

    public Riddle getRiddleByIndex(int index) {
        if (index >= 0 && index < riddles.size()) {
            return riddles.get(index);
        }
        return riddles.get(0); // Return first riddle as fallback
    }
}
