package frontend;
import Main.Main;
import backend.Transform;
import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.util.ArrayList;

/**
 * a custom JPanel that holds the settings menu. Currently, there are no settings.
 */
public class SettingsMenu extends Screen {
    private final JButton exit;
    private final ArrayList<JButton> buttons = new ArrayList<>();
    private final JSlider masterVolumeSlider;
    private final JLabel textForVolume;
    private final Color bgColor = new Color(255, 251, 118);

    /**
     * An instance of the settings menu, which contains only a button to exit back to the main menu right now
     * @param frame the custom JFrame that is the game's window
     */
    public SettingsMenu(Renderer frame) {
        frame.add(this);
        setSize(frame.getSize());
        setLayout(null);



        masterVolumeSlider = new JSlider(0,100);
        masterVolumeSlider.setBounds( 25, getHeight()/2, 100,50);
        masterVolumeSlider.setVisible(false);
        masterVolumeSlider.setBackground(bgColor);
        masterVolumeSlider.setSnapToTicks(true);
        masterVolumeSlider.setMajorTickSpacing(25);
        masterVolumeSlider.setMinorTickSpacing(1);
        masterVolumeSlider.setPaintTicks(true);
        masterVolumeSlider.setPaintLabels(true);
        masterVolumeSlider.addChangeListener(e ->{
            if(Main.soundManager != null) {
                Main.soundManager.setMasterVolume((float) masterVolumeSlider.getValue() / masterVolumeSlider.getMaximum());
            }
        });




        textForVolume = new JLabel("Master Volume");
        textForVolume.setFont(new Font(Font.SANS_SERIF,Font.BOLD,12));
        textForVolume.setVisible(false);
        textForVolume.setOpaque(false);
        Dimension d = textForVolume.getPreferredSize();
        textForVolume.setBounds(masterVolumeSlider.getWidth()/2 + masterVolumeSlider.getX() -42,masterVolumeSlider.getHeight()/2 + masterVolumeSlider.getY()- 50, d.width, d.height);

        add(textForVolume);
        add(masterVolumeSlider);

        exit = new JButton("Exit");
        add(exit);
        exit.setVerticalTextPosition(AbstractButton.CENTER);
        exit.setHorizontalTextPosition(AbstractButton.CENTER);
        exit.setEnabled(false);
        exit.setVisible(false);
        exit.setLocation(getWidth() / 2 - 100, getHeight()/2 - 15);
        exit.setSize(200, 30);
        exit.addActionListener(e -> {
            frame.setGameState(Renderer.GameState.MAINMENU);
        });
        buttons.add(exit);





    }

    /**
     * Gets the master volume from the slider if not null
     * @return volume from master volume slider
     */
    public float getMasterVolumeFromSlider(){
        if(masterVolumeSlider != null){
            return (float) masterVolumeSlider.getValue() / masterVolumeSlider.getMaximum();
        }else{
           return  0.0f;
        }

    }


    /**
     * Makes this menu and its components visible
     */
    @Override
    public void display() {
        setVisible(true);
        for (JButton b : buttons) {
            b.setEnabled(true);
            b.setVisible(true);
        }
        masterVolumeSlider.setVisible(true);
        textForVolume.setVisible(true);
    }

    /**
     * Hides this menu
     */
    @Override
    public void dismiss() {
        for (JButton b : buttons) {
            b.setEnabled(false);
            b.setVisible(false);
        }
        masterVolumeSlider.setVisible(false);
        textForVolume.setVisible(false);
    }

    /**
     * displays the next animation frame for this menu
     * (currently empty because this menu doesn't have any animation)
     * @param renderableSprites a list of all the sprites to be rendered this frame
     * @param camera a vector that represents the relates the positions of the sprites to their
     * positions on the screen
     */
    @Override
    public void renderNextFrame(ArrayList<Sprite> renderableSprites, Transform camera) {
        repaint();
    }

    /**
     * Overrides the default rendering operation to include drawing a yellow background.
     * @param g the <code>Graphics</code> object to protect
     */
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(bgColor);
        g.fillRect(0,0,getWidth(),getHeight());
    }
}
