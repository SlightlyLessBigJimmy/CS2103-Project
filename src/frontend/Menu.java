package frontend;

import javax.swing.*;

public class Menu {
    /*
    whether a menu is/should be displayed.
    0 = no menu
    1 = main menu
    2 = game paused menu?
     */
    private static int menu = 0;
    private final JButton play;
    private final JPanel panel;

    public static int getMenuStatus() {
        return menu;
    }

    public Menu(JFrame frame) {
        play = new JButton("Play");
        play.setVerticalTextPosition(AbstractButton.CENTER);
        play.setHorizontalTextPosition(AbstractButton.CENTER);
        this.panel = (JPanel) frame.getContentPane();
        panel.add(play);
        play.setEnabled(true);
        play.setLocation(panel.getWidth()/2 - 100,panel.getHeight()/2 - 15);
        play.setSize(200, 30);
        play.addActionListener(e -> {menu = 0;});
        //TODO: make this button actually start the game
    }

    public void showMainMenu() {
        menu = 1;
        play.setVisible(true);
        play.addActionListener(e -> {menu = 0;});
    }
}
