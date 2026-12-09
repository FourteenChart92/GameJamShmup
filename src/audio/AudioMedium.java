package audio;

import org.lwjgl.openal.*;

import org.lwjgl.system.*;
import org.lwjgl.system.libc.LibCStdlib;

import java.nio.*;

import static org.lwjgl.openal.AL10.*;
import static org.lwjgl.openal.ALC10.*;

import static org.lwjgl.system.MemoryStack.*;
import static org.lwjgl.system.MemoryUtil.*;

import static org.lwjgl.stb.STBVorbis.*;

public class AudioMedium {
	
	ALCCapabilities alcCap;
	ALCapabilities alCap;
	long device, context;
	
	ShortBuffer rawBuffer;
	
	int channels;
	int sampleRate;
	
	int[] buffers;
	int[] sources;
	
	public AudioMedium() {
		
		buffers = new int[0];
		sources = new int[0];
		
		device = alcOpenDevice(alcGetString(0, ALC_DEFAULT_DEVICE_SPECIFIER));
		context = alcCreateContext(device, new int[] {0});
		
		alcMakeContextCurrent(context);
		
		alcCap = ALC.createCapabilities(device);
		alCap = AL.createCapabilities(alcCap);
		
	}
	
	public int loadSound(String file) {
		
		// Load the file
		try (MemoryStack mstack = stackPush()) {
			
			IntBuffer chaBuffer = mstack.mallocInt(1);
			IntBuffer srBuffer = mstack.mallocInt(1);
			
			rawBuffer = stb_vorbis_decode_filename("./data/audio/" + file, chaBuffer, srBuffer);
			
			channels = chaBuffer.get(0);
			sampleRate = srBuffer.get(0);
			
		}
		
		// Set OpenAL format (stereo / mono)
		int format;
		switch (channels) {
			case 1:
				format = AL_FORMAT_MONO16;
				break;
			case 2:
				format = AL_FORMAT_STEREO16;
				break;
			default:
				format = -1;
		}
		
		// Allocate space for the buffer (audio sample), then send it to OpenAL, then free the STB buffer since we've used it
		int bufferP = alGenBuffers();
		alBufferData(bufferP, format, rawBuffer, sampleRate);
		memFree(rawBuffer);
		
		int sourceP = alGenSources();
		
		addSound(bufferP, sourceP);
		
		return sourceP;
		
	}
	
	public void unloadSound(int sourceP) throws IllegalArgumentException {
		
		for (int i = 0; i < sources.length; i++) {
			if (sources[i] == sourceP) {
				removeSound(i);
				return;
			}
		}
		
		throw new IllegalArgumentException("Source sound pointer does not exist in this AudioMedium instance");
		
	}
	
	public void playSound(int sourceP) {
		
		alSourcePlay(sourceP);
		
	}
	
	public void close() {
		
		for (int i = 0; i < sources.length; i++) {
			removeSound(0);
		}
		
		alcDestroyContext(context);
		alcCloseDevice(device);
		
	}
	
	private void addSound(int buffer, int source) {
		
		alSourcei(source, AL_BUFFER, buffer);
		
		int[] tempB = new int[buffers.length + 1];
		int[] tempS = new int[sources.length + 1];
		
		for (int i = 0; i < sources.length; i++) {
			tempB[i] = buffers[i];
			tempS[i] = sources[i];
		}
		
		tempB[tempB.length - 1] = buffer;
		tempS[tempS.length - 1] = source;
		
		buffers = tempB;
		sources = tempS;
	}
	
	private void removeSound(int index) {
		
		alDeleteBuffers(buffers[index]);
		alDeleteSources(sources[index]);
		
		int[] tempB = new int[buffers.length - 1];
		int[] tempS = new int[sources.length - 1];
		boolean skipped = false;
		
		for (int i = 0; i < sources.length; i++) {
			if (sources[i] == sources[index]) {skipped = true; continue;}
			
			tempB[i - (skipped ? 1 : 0)] = buffers[i];
			tempS[i - (skipped ? 1 : 0)] = sources[i];
		}
		
		buffers = tempB;
		sources = tempS;
		
	}
	
}