package at.fhj.msd.game;

import java.util.Random;

import javafx.scene.control.Button;

public class EasyMove implements MoveStrategy {

    @Override
    public void makeMove(Button[][] btnArray) {

        boolean status = true;
        Random random = new Random();

        int freeFields = 0;

        System.out.println("Checking how many fields are empty");

        for (int r = 0; r < btnArray.length; r++) {
            for (int c = 0; c < btnArray[r].length; c++) {
                if (btnArray[r][c].getText().isEmpty()) {
                    freeFields++;
                }
            }
        }

        if (freeFields == 0) {
            System.out.println("0 Freefields are empty");
            return;
        }

        System.out.println(freeFields + " are empty");

        while (status) {

            int i = random.nextInt(3);
            int j = random.nextInt(3);
            if (btnArray[i][j].getText().isEmpty()) {
                System.out.println("writing symbol into button");
                status = false;
                System.out.println(btnArray[i][j].isDisable());
                btnArray[i][j].fire();

            }

        }
        System.out.println("Escaped while loop");

    }

}
