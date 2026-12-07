package frontend;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.File;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;

public class Sound {

    private short[] samples; //short is a primitive data type holding 2 bytes or 16 bits of info AI suggested this cange to represent the wav as numbers
    private float sourceRate;     // sample rate of the original file
    private boolean loops; // does the sound loop

    private double playbackPosition = 0;//the start
    private double trim = 0;

    private float currentVolume = 0; //default volume
    private float currentPitch = 0; //default pitch
    private float targetVolume = currentVolume;
    private float targetPitch = currentPitch;





    public Sound(String filePath, boolean loops){
        this.loops = loops;
        try{
            loadWavAsMono16bit(filePath);
        } catch (Exception e) {
            System.err.println("Error loading file: " + e.getMessage());
        }


    }
    public Sound(String filePath, boolean loops, double trim){
        this.loops = loops;
        this.trim = trim;
        try{
            loadWavAsMono16bit(filePath);
        } catch (Exception e) {
            System.err.println("Error loading file: " + e.getMessage());
        }

    }

    //This takes the file converts each sample into 2 bytes or 16bits and averages the audio into mono
    //Using 2 bytes for more range in audio which is better quality so its not choppy or grainy
    private void loadWavAsMono16bit(String filePath) throws Exception{
        //What I am about to do is super cryptic and lowlevel using help from AI(for helping me understand docs and for some math) and the docs for SourceDataLine I will attempt to create a smaller buffer to get "seamless" audio changes
        AudioInputStream engineSoundFile = AudioSystem.getAudioInputStream(new File(filePath)); //grabs the file path
        sourceRate = engineSoundFile.getFormat().getSampleRate(); //sample rate measures how many times a second a sound wave is measured
        int channels = engineSoundFile.getFormat().getChannels(); // how many channels are in this file, we will convert to mono

        //This is the uncompressed format we want for the audio that is 16bits per sample. this is just numbers representing the sound
        AudioFormat pulseCodeModulation = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, sourceRate,16,channels,channels*2,sourceRate,false);
        byte[] bytes = AudioSystem.getAudioInputStream(pulseCodeModulation,engineSoundFile).readAllBytes();
        //This actually takes the format and the file and converts it into our bytes that we will read
        short[] everySample = new short[bytes.length/2]; //Every 2 bytes is one sample so we combine the 2bytes into one sample

        //This converts the raw byte array into a short containg the samples as one entry
        //It also sorts by lowest byte first since thats what wav uses
        ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN).asShortBuffer().get(everySample);

        //stereo is too complicated so we will use mono sampling
        //Takes all the samples and divides by channels 1 for mono or 2 for stereo and converts to correct size
        if (channels > 1){//if not already mono convert to mono
            samples = convertToMono(everySample, channels);
        }else{
            samples = everySample;
        }

        if (trim != 0) {//if there is a trim then trim
            int trimSamples = (int) (sourceRate * trim); //add a trim
            if (samples.length > trimSamples * 2 + 1) { // only if the clip is long enough meaning if the trim leaves samples left to use
                samples = java.util.Arrays.copyOfRange(samples, trimSamples, samples.length - trimSamples);
                                            //copy samples from the start of the trim and end early

            }
        }

    }

    private short[] convertToMono( short[] everySample, int channels){
        //takes the length of every sample and divides by channels to get the length of the new samples if it was mono
        short[] samples = new short[everySample.length/ channels];
        for (int i = 0; i <samples.length ; i++) {
            int amplitudeSum = 0;//sum of each channels amplitude
            for(int channel = 0; channel < channels; channel++){ //loop through every channel
                amplitudeSum += everySample[i * channels + channel];//this finds the sample and checks all channels i.e L and R channel
                //this adds amplitude of each sample
            }
            samples[i] = (short)(amplitudeSum/channels); //The average of the samples so it sounds coherent
        }
        return samples;
    }


}
