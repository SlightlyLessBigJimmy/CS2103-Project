package frontend;

import backend.Player;

import javax.sound.sampled.*;
import java.io.File;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Objects;

public class SoundManager {

    private final Player PLAYER;

    private static final int BYTES_PER_SAMPLE = 2;            // 16-bit audio = 2 bytes per sample
    private static final int BUFFER_SIZE_BYTES = 8192;        // ~93 ms at 44.1 kHz mono. More margin for hitches; drop to 4096 for less delay.


    private static final float sampleRate = 44100f;
    private SourceDataLine soundCardLine;// the line we will be running the data through
    private byte[] outputBytes;            // reusable scratch buffer, sized to the line buffer

    private float masterVolume;

    private ArrayList<Sound> sounds;


    public SoundManager(Player player) {
        //This function will start the engine audio loop and the brake audio loop
        this.PLAYER = player;
        this.start();
        this.sounds = new ArrayList<Sound>();
        this.masterVolume = 0.5f;
    }

    public void addSound(Sound sound){
        sounds.add(sound);
    }

    private void checkSounds(){
        sounds.removeIf(sound -> !sound.isPlaying());//remove sound if it is not playing
    }

    /**
     *
     * @param name the filename of the sound
     * @return the sound or null if not there
     */
    public Sound getSound(String name){
        name = name+".wav";
        for(Sound sound: sounds){
            if(Objects.equals(sound.name, name)){
                return sound;
            }
        }
        return null;
    }

    private void start(){
        try {
            //Now that we have a mono 16 bit short array we can open up the line to play audio through
            AudioFormat out = new AudioFormat(sampleRate,16,1,true,false);
            soundCardLine = AudioSystem.getSourceDataLine(out);
            soundCardLine.open(out, BUFFER_SIZE_BYTES);
            soundCardLine.start();
            outputBytes = new byte[soundCardLine.getBufferSize()];

            //Old way of doing things backup if things fail
//            engine.open(engineSoundFile);//opens the audio to play on the clop
//
//            float rate = engine.getFormat().getFrameRate();
//            int trim = (int) (rate * 0.05); // cut the first and end of the clip to avoid gaps in audio
//            int start = trim;
//            int end = engine.getFrameLength() -1 - trim;
//
//            gain = (FloatControl) engine.getControl(FloatControl.Type.MASTER_GAIN);
//            gain.setValue(20f * (float) Math.log10(engineVolIdle));//25% volume to start should be controlled by players settings though
//
//            engine.setLoopPoints(start,end);
//            engine.setFramePosition(start);
//            engine.loop(Clip.LOOP_CONTINUOUSLY);

        } catch (Exception e) {
            System.err.println("Sound Disabled: "  + e.getMessage());
            soundCardLine = null;
        }
    }


    //updates audio to match what is happening in game i.e accelerating or braking
    public void update(){
        if(soundCardLine == null) return;

        //updateSoundTargets();
       // long t0 = System.nanoTime();
        engineSoundVolumeChange(PLAYER);
        engineSoundPitchChange(PLAYER);
        fillSoundCardBuffer();
        //long t1 = System.nanoTime();

        //System.out.println("Time to fill sound card buffer: " + (t1-t0)/1000);

        //checkSounds();

        //old way of doing things
//        float throttleTarget = PLAYER.isAccelerating()? 1f : 0f;
//        float throttleSpeedMag = throttleTarget > throttle ? 6f: 3f;
//
//        throttle += (throttleTarget-throttle) * (1f - (float) Math.exp(-throttleSpeedMag * Timing.deltaTime()));
//        float targetVolume = (float)(engineVolIdle + throttle) * 0.75f;
//
//        float volSpeedMag = targetVolume > engineVol ? 8: 4f;
//       // engineVol += ( targetVolume - engineVol) * (1f - (float) Math.exp(-volSpeedMag * Timing.deltaTime()));
//        engineVol = targetVolume;
//        gain.setValue(20f * (float) Math.log10(engineVol));
//        //float db = engineVol <= 0.0001f ? gain.getMinimum() : 15f * (float) Math.log10(engineVol);
//       // gain.setValue(Math.clamp(db, gain.getMinimum(),gain.getMaximum()));
    }

//    private void updateSoundTargets(){
//        targetVolume = PLAYER.isAccelerating() ? REVVING_VOLUME : IDLE_VOLUME;
//        targetPitch  = PLAYER.isAccelerating() ? REVVING_PITCH  : IDLE_PITCH;
//    }

    //this fills the sound card buffer with the audio we want to play.
    private void fillSoundCardBuffer(){

        int bytesFree = soundCardLine.available();// how much left can we write to the buffer

        bytesFree -= bytesFree % BYTES_PER_SAMPLE; //We only want to write full samples since a sample is 2 bytes we dont want only half a sample

        if(bytesFree <= 0) return;//The buffer is too full lets wait till next frame

        //These lines tell each step/sample how much to increase or decrease by its a very small number that adds overtime
//        float volumeRiseStep = 1f - (float) Math.exp(-VOLUME_RISE_RATE / sampleRate);
//        float volumeFallStep = 1f - (float) Math.exp(-VOLUME_FALL_RATE / sampleRate);
//        float pitchRiseStep  = 1f - (float) Math.exp(-PITCH_RISE_RATE / sampleRate);
//        float pitchFallStep  = 1f - (float) Math.exp(-PITCH_FALL_RATE / sampleRate);

        for( int byteIndex = 0; byteIndex < bytesFree; byteIndex += BYTES_PER_SAMPLE) { //for every sample


//            //do we want to go to a different volume because we are slower or keep increasing
//            float volumeStep = targetVolume > currentVolume ? volumeRiseStep : volumeFallStep;
//            currentVolume += (targetVolume - currentVolume) * volumeStep;
//
//            //againm if we are going slower lower pitch else raise it
//            float pitchStep = targetPitch > currentPitch ? pitchRiseStep : pitchFallStep;
//            currentPitch += (targetPitch - currentPitch) * pitchStep;

            double mixedAmplitudes = 0;
            for (int i = 0; i < sounds.size(); i++){
                mixedAmplitudes += sounds.get(i).nextSample(sampleRate);
            }

            mixedAmplitudes *= masterVolume;//sets master volume
            short outputSample = (short) (Math.clamp(mixedAmplitudes, -32768, 32767)); //sets master volume since i.e 50% halves the waves amplitude
                                    //clamps it so we dont ever overflow that will make the sound super off

            outputBytes[byteIndex] = (byte) outputSample;//spilts the sample into 2 bytes since one sample is two bites
            outputBytes[byteIndex + 1] = (byte) (outputSample >> 8);//only want the latter half of the 2 bytes so if the bit >8 take those

        }

            //We write to the buffer sound card line with the bytes we want the offset and the length
            soundCardLine.write(outputBytes, 0, bytesFree);
    }

    public void engineSoundPitchChange(Player player){
        Sound engine = getSound("engine");
        if (engine==null) return;

        double speed = player.rigidBody.getMagnitude();
        double maxSpeed = 250;//pre-calculated
        double speedRatio = Math.min(speed/maxSpeed, 1.0);

        double inGear = 0;
        float startingPitch = 0;

            if (speedRatio <= 0.25) {//how far in gear are we?
                inGear =  (speedRatio) /0.25;
                startingPitch = 1.0f;
            } else if (speedRatio <= 0.5) {
                inGear = (speedRatio - 0.25) /0.25;
                startingPitch = 1.20f;
            } else if (speedRatio <= 0.75) {
                inGear =(speedRatio - 0.5) /0.25;
                startingPitch = 1.35f;
            } else {
                inGear =(speedRatio - 0.75) /0.25;
                startingPitch = 1.50f;
            }

        float pitch = (float)(startingPitch +(2.0f -startingPitch) * inGear);

        engine.setTargetPitch(pitch);
    }
    public void engineSoundVolumeChange(Player player){
        Sound engine = getSound("engine");
        if (engine==null) return;

        double speed = player.rigidBody.getMagnitude();
        double maxSpeed = 250;//pre-calculated
        double speedRatio = Math.min(speed/maxSpeed, 1.0);

        float volume = 0;

        //I created these functions for the speed curve in desmos

        if(speedRatio > 0 ){
            if (speedRatio <= 0.25 ){
                volume = (float) (((double) 1 /12) * Math.exp(4*speedRatio));
            } else if (speedRatio <= 0.5) {
                volume = (float) (((double) 1 /12) * Math.exp(3*speedRatio));
            } else if (speedRatio <= 0.75) {
                volume = (float) (((double) 1 /8) * Math.exp(2*speedRatio));
            }else{
                volume = (float) (((double) 1 /4) * Math.exp(speedRatio));
            }
        }
        engine.setTargetVolume(volume);
    }

}


