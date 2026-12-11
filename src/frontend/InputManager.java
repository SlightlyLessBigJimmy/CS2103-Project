package frontend;

import java.util.*;
import java.awt.event.*;

//This class handles the inputs by probing each listener
public class InputManager extends KeyAdapter{
    //a record is like a class that only holds data its a shorthand form of creating a data 'record'
    private record Event(int keyCode, boolean isPressed) {}
    //this holds all the events pressed since the last frame
    private final GenericQueue<Event> pendingQueue = new GenericQueue<Event>();
    //all the bindings via their int keycode and the action associated; CANT DOUBLE BIND
    private final Map<Integer, String> bindings = new HashMap<>();
    //All actions that have not been released since last frame
    private final Set<String> heldActions = new HashSet<>();
    //This list of listeners to probe
    private static final List<InputListener> listeners = new ArrayList<>();

    /**
     * initializes all keybinds to their default settings
     */
    public InputManager() {
        bind(KeyEvent.VK_W, "w");
        bind(KeyEvent.VK_S, "s");
        bind(KeyEvent.VK_A, "a");
        bind(KeyEvent.VK_D, "d");
        bind(KeyEvent.VK_ESCAPE, "esc");
        bind(KeyEvent.VK_H, "h");
        bind(KeyEvent.VK_UP, "0");
        bind(KeyEvent.VK_DOWN, "1");
        bind(KeyEvent.VK_LEFT, "2");
        bind(KeyEvent.VK_RIGHT, "3");
    }

    /**
     * links a particular key with a string representing what effect that key should have
     * @param keyCode an int representing a key on the keyboard
     * @param action a String representing what the key should do when pressed (e.g. "drive", "honk")
     */
    public void bind(int keyCode, String action){
        bindings.put(keyCode,action);//it shouldn't collide but may be good to check
        //todo consider hash collisions?
    }

    /**
     * adds an InputListener to listeners so its onAction() method will be called whenever the
     * player presses a key that has an action associated with it
     * @param listener the InputListener to be added
     */
    public static void addListener(InputListener listener){
        listeners.add(listener);
    }

    /**
     * checks if a button is being held or not
     * @param action a String representing an action the player could be taking (e.g. "drive", "honk)
     * @return boolean whether the action has been pressed and not yet released
     */
    public boolean isHeld(String action) {
        return heldActions.contains(action);
    }

    /**
     * adds each KeyPressed Event to the list of events to be processed
     */
    @Override
    public  void keyPressed(KeyEvent e){
        pendingQueue.add(new Event(e.getKeyCode(),true));
    }

    /**
     * adds each KeyReleased Event to the list of events to be processed
     */
    @Override
    public void keyReleased(KeyEvent e) {
        pendingQueue.add(new Event(e.getKeyCode(), false));
    }

    /**
     * processes each key event, keeping track of which actions are held, which are not, and
     * calling each InputListener's onAction method for every event
     */
    public void runActions(){
        Event event = pendingQueue.poll();
        while (event != null){
            String action = bindings.get(event.keyCode());
            if (action != null){//the binding is there and we want to do something
                boolean changed;

                if(event.isPressed()){//if this action was a pressed action add to holding
                    changed = heldActions.add(action);//adds if not already present
                }else{
                    changed = heldActions.remove(action);//it is no longer held
                }

                if(changed){//if something changed we want to let each listener know, else leave it be
                    //we dont know who is listening for this event so we send it out to every listener and they will handle the action
                    for(InputListener listener: listeners){
                        listener.onAction(action, event.isPressed());
                    }
                }

            }
            event = pendingQueue.poll();
        }
    }



}