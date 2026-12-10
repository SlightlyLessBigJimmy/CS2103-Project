package frontend;

import java.util.*;
import java.awt.event.*;
import java.util.concurrent.ConcurrentLinkedQueue;

//This class handles the inputs by probing each listener
public class InputManager extends KeyAdapter{
    //a record is like a class that only holds data its a shorthand form of creating a data 'record'
    private record Event(int keyCode, boolean isPressed) {}
    //this holds all the events pressed since the last frame
    private final Queue<Event> pendingQueue = new ConcurrentLinkedQueue<>();
    //all the bindings via their int keycode and the action associated; CANT DOUBLE BIND
    private final Map<Integer, String> bindings = new HashMap<>();
    //All actions that have not been released since last frame
    private final Set<String> heldActions = new HashSet<>();
    //This list of listeners to probe
    private final List<InputListener> listeners = new ArrayList<>();

    //inits all keybinds
    public InputManager() {
        bind(KeyEvent.VK_W, "drive");
        bind(KeyEvent.VK_S, "brake");
        bind(KeyEvent.VK_A, "left");
        bind(KeyEvent.VK_D, "right");
        bind(KeyEvent.VK_ESCAPE, "esc");
        bind(KeyEvent.VK_H, "honk");
        //for testing purposes
        bind(KeyEvent.VK_DELETE, "die");
    }

    //This adds binds to the list of bindings
    public void bind(int keyCode, String action){
        bindings.put(keyCode,action);//it shouldnt collide but may be good to check
        //todo consider hash collisions?
    }

    //registers listeners
    public void addListener(InputListener listener){
        listeners.add(listener);
    }

    //checks if a button is being held or not
    public boolean isHeld(String action) {
        return heldActions.contains(action);
    }

    //overrieds the keyAdapter class for when keys are pressed
    @Override
    public  void keyPressed(KeyEvent e){
        pendingQueue.add(new Event(e.getKeyCode(),true));
    }

    //tells the queue that it is released
    @Override
    public void keyReleased(KeyEvent e) {
        pendingQueue.add(new Event(e.getKeyCode(), false));
    }

    //we will go through every input given since the last frame and run it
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