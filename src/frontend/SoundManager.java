package frontend;

import backend.Player;

import javax.sound.sampled.*;
import java.io.File;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class SoundManager {

    private final Player PLAYER;

    private static final int BYTES_PER_SAMPLE = 2;            // 16-bit audio = 2 bytes per sample
    private static final int BUFFER_SIZE_BYTES = 8192;        // ~93 ms at 44.1 kHz mono. More margin for hitches; drop to 4096 for less delay.
    private static final float TRIM_SECONDS = 0.05f;


    private short[] samples; //short is a primitive data type holding 2 bytes or 16 bits of info AI suggested this cange to represent the wav as numbers
    private float sampleRate;
    private SourceDataLine soundCardLine;// the line we will be running the data through
    private byte[] outputBytes;            // reusable scratch buffer, sized to the line buffer


    private static final float VOLUME_RISE_RATE = 20f;        // volume up: fast, feels responsive
    private static final float VOLUME_FALL_RATE = 5f;         // volume down: slow wind-down
    private static final float REVVING_VOLUME = 0.8f;
    private static final float REVVING_PITCH = 1.6f;
    private static final float PITCH_RISE_RATE = 4f;    // rev up: how fast pitch climbs
    private static final float PITCH_FALL_RATE = 2f;    // let go of w  : slower, so the engine winds down
    private static final float IDLE_VOLUME = 0.25f;           // engine at rest
    private static final float IDLE_PITCH = 0.8f;             // 1.0 = original clip speed

    private double playbackPosition = 0;   // current spot in the clip (can be a fraction)
    private float currentVolume = IDLE_VOLUME;
    private float currentPitch = IDLE_PITCH;
    private float targetVolume = IDLE_VOLUME;
    private float targetPitch = IDLE_PITCH;


    public SoundManager(Player player) {
        //This function will start the engine audio loop and the brake audio loop
        this.PLAYER = player;
        this.start();

    }

    private void start(){
        //What I am about to do is super cryptic and lowlevel using help from AI and the docs for SourceDataLine I will attempt to create a smaller buffer to get "seamless" audio changes
        try {
            loadWavAsMono16bit();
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

    private void loadWavAsMono16bit() throws Exception{
        AudioInputStream engineSoundFile = AudioSystem.getAudioInputStream(new File("sounds/engine.wav")); //grabs the file path
        sampleRate = engineSoundFile.getFormat().getSampleRate(); //sample rate measures how many times a second a sound wave is measured
        int channels = engineSoundFile.getFormat().getChannels(); // how many channels to play through mono is 1 stereo is 2 and more

        //This is the uncompressed format we want for the audio that is 16bits per sample. this is just numbers representing the sound
        AudioFormat pulseCodeModulation = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, sampleRate,16,channels,channels*2,sampleRate,false);
        byte[] bytes = AudioSystem.getAudioInputStream(pulseCodeModulation,engineSoundFile).readAllBytes();
        //This actually takes the format and the file and converts it into our bytes that we will read
        short[] everySample = new short[bytes.length/2]; //Every 2 bytes is one sample so we combine the 2bytes into one sample

        //This converts the raw byte array into a short containg the samples as one entry
        //It also sorts by lowest byte first since thats what wav uses
        ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(everySample);

        //stereo is too complicated so we will use mono sampling
        samples = new short[everySample.length/ channels];//if its already mno its fine but we want to chop down to one source
        for (int i = 0; i <samples.length ; i++) {
            int sum = 0;//sum of each channels sample
            for(int channel = 0; channel < channels; channel++){ //loop through every channel
                sum += everySample[i * channels + channel];//this finds the sample and checks all channels i.e L and R channel
            }
            samples[i] = (short)(sum/channels); //The average of the two samples so it sounds coherent
        }

        // Trim 0.05 s off each end (e.g. silence or padding that causes a gap when looping).
        int trimSamples = (int) (sampleRate * TRIM_SECONDS);            // 0.05 * 44100 = 2205 samples

        if (samples.length > trimSamples * 2 + 1) { // only if the clip is long enough meaning if the trim leaves samples left to use
            samples = java.util.Arrays.copyOfRange(samples, trimSamples, samples.length - trimSamples);
        }

    }
    //updates audio to match what is happening in game i.e accelerating or braking
    public void update(){
        if(soundCardLine == null) return;

        updateSoundTargets();
        fillSoundCardBuffer();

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

    private void updateSoundTargets(){
        targetVolume = PLAYER.isAccelerating() ? REVVING_VOLUME : IDLE_VOLUME;
        targetPitch  = PLAYER.isAccelerating() ? REVVING_PITCH  : IDLE_PITCH;
    }

    //this fills the sound card buffer with the audio we want to play.
    private void fillSoundCardBuffer(){
        int bytesFree = soundCardLine.available();// how much left can we write to the buffer
        bytesFree -= bytesFree % BYTES_PER_SAMPLE; //We only want to write full samples since a sample is 2 bytes we dont want only half a sample

        if(bytesFree <= 0) return;//The buffer is too full lets wait till next frame

        //These lines tell each step/sample how much to increase or decrease by its a very small number that adds overtime
        float volumeRiseStep = 1f - (float) Math.exp(-VOLUME_RISE_RATE / sampleRate);
        float volumeFallStep = 1f - (float) Math.exp(-VOLUME_FALL_RATE / sampleRate);
        float pitchRiseStep  = 1f - (float) Math.exp(-PITCH_RISE_RATE / sampleRate);
        float pitchFallStep  = 1f - (float) Math.exp(-PITCH_FALL_RATE / sampleRate);

        for( int byteIndex = 0; byteIndex < bytesFree; byteIndex += BYTES_PER_SAMPLE) { //for every sample

            //do we want to go to a different volume because we are slower or keep increasing
            float volumeStep = targetVolume > currentVolume ? volumeRiseStep : volumeFallStep;
            currentVolume += (targetVolume - currentVolume) * volumeStep;

            //againm if we are going slower lower pitch else raise it
            float pitchStep = targetPitch > currentPitch ? pitchRiseStep : pitchFallStep;
            currentPitch += (targetPitch - currentPitch) * pitchStep;

            int lowerIndex = (int) playbackPosition;//drops sample to start of the sample
            int upperIndex = (lowerIndex +1) % samples.length; //wraps the sample if lowerIndex is the last but gets next
            double fraction = playbackPosition - lowerIndex; //how far between are we from samples

            //now we lerp it
            double blended = samples[lowerIndex] * (1 - fraction) + samples[upperIndex] * fraction;

            short outputSample = (short) (blended * currentVolume); //sets volume since i.e 50% halves the waves amplitude
            outputBytes[byteIndex] = (byte) outputSample;//spilts the sample into 2 bytes since one sample is two bites
            outputBytes[byteIndex + 1] = (byte) (outputSample >> 8);//only want the latter half of the 2 bytes so if the bit >8 take those

            playbackPosition += currentPitch;//advance through the sound since pitch == speed
            if (playbackPosition >= samples.length) {
                playbackPosition -= samples.length;
            }
        }

            //We write to the buffer sound card line with the bytes we want the offset and the length
            soundCardLine.write(outputBytes, 0, bytesFree);
        }

}


