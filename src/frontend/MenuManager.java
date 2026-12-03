package frontend;

import javax.swing.*;

public class MenuManager {
    /*
    whether a menu is/should be displayed.
    0 = no menu
    1 = main menu
    2 = game paused menu
    3 = settings?
     */
    private static int menu = 0;
    private final JButton play;
    private final JButton otherButton;

    public static int getMenuStatus() {
        return menu;
    }

    public MenuManager(JFrame frame) {
        play = new JButton("Play");
        play.setVerticalTextPosition(AbstractButton.CENTER);
        play.setHorizontalTextPosition(AbstractButton.CENTER);
        JPanel panel = (JPanel) frame.getContentPane();
        panel.add(play);
        play.setEnabled(true);
        play.setLocation(panel.getWidth()/2 - 100,panel.getHeight()/2 - 15);
        play.setSize(200, 30);
        play.addActionListener(e -> {
            menu = 0;
            play.setVisible(false);
            play.setEnabled(false);
            //Main.Main.startGameLoop();
        });

        otherButton = new JButton("other");
        panel.add(otherButton);
        otherButton.setLocation(panel.getWidth()/2 - 100,panel.getHeight()/2 - 75);
        otherButton.setEnabled(true);
        otherButton.setVisible(true);
        otherButton.setSize(200, 30);
        otherButton.addActionListener(e -> {
            otherButton.setSize(100,100);
             });

    }

    public void showMainMenu() {
        menu = 1;
        play.setVisible(true);
        play.setEnabled(true);
    }

    public void pressPlay() {
        play.doClick();
    }
}
